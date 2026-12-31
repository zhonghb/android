package sh.kettu.android.ui.common

import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

private const val INVALID_POINTER_ID = -1L

/**
 * Per-window pointer tracker coordinating tap-outside focus dismissal between a screen root
 * ([ProvideDismissFocusOnTapOutside]) and opted-in text input containers ([preserveFocusOnTap]).
 *
 * Both layers observe [PointerEventPass.Initial] without consuming pointer events, so links,
 * expandable rows, scrolling, swipe actions, and long-press text selection keep working on the
 * first touch while a short tap outside any preserved input region clears focus and hides the IME.
 */
@Stable
internal class TapOutsideFocusGuard(
    internal val hostView: View? = null,
) {
    private var activeDownPointerId: Long = INVALID_POINTER_ID
    private var preservedPointerId: Long = INVALID_POINTER_ID

    fun beginPointerDown(pointerId: Long) {
        activeDownPointerId = pointerId
        preservedPointerId = INVALID_POINTER_ID
    }

    fun markPreserved(pointerId: Long) {
        if (pointerId == activeDownPointerId) {
            preservedPointerId = pointerId
        }
    }

    fun shouldDismissOnTapUp(
        pointerId: Long,
        movedBeyondTouchSlop: Boolean,
        multiTouch: Boolean,
        elapsedMs: Long,
        longPressTimeoutMs: Long,
    ): Boolean {
        val matchesActive = activeDownPointerId == pointerId
        val isPreserved = preservedPointerId == pointerId
        if (matchesActive) {
            activeDownPointerId = INVALID_POINTER_ID
            preservedPointerId = INVALID_POINTER_ID
        }
        if (!matchesActive || isPreserved || movedBeyondTouchSlop || multiTouch) return false
        return elapsedMs in 0L until longPressTimeoutMs
    }

    fun cancelPointer(pointerId: Long) {
        if (activeDownPointerId == pointerId) {
            activeDownPointerId = INVALID_POINTER_ID
            preservedPointerId = INVALID_POINTER_ID
        }
    }
}

internal fun isWithinTapSlop(dx: Float, dy: Float, touchSlop: Float): Boolean =
    dx * dx + dy * dy <= touchSlop * touchSlop

internal val LocalTapOutsideFocusGuard = staticCompositionLocalOf<TapOutsideFocusGuard?> { null }

/**
 * Provides a window-scoped tap-outside focus dismissal modifier to [content].
 *
 * - Nested screens rendered inside the same Android [View] (for example, an embedded launcher page
 *   inside `StarryLauncherScreen`) reuse the outer guard and receive a no-op [Modifier] so child
 *   [preserveFocusOnTap] regions always report to the active window observer.
 * - Separate windows (such as `ModalBottomSheet` dialogs hosted over a screen) detect a distinct
 *   [LocalView] and install their own guard so taps inside the sheet also dismiss focus.
 */
@Composable
fun ProvideDismissFocusOnTapOutside(
    content: @Composable (dismissModifier: Modifier) -> Unit,
) {
    val existing = LocalTapOutsideFocusGuard.current
    val view = LocalView.current
    if (existing != null && existing.hostView === view) {
        content(Modifier)
        return
    }
    val guard = remember(view) { TapOutsideFocusGuard(hostView = view) }
    CompositionLocalProvider(LocalTapOutsideFocusGuard provides guard) {
        content(Modifier.dismissFocusOnTapOutside(guard))
    }
}

/**
 * Marks a composer tray or inline text-input region so taps landing inside it preserve input focus
 * and soft-keyboard visibility instead of triggering the enclosing [ProvideDismissFocusOnTapOutside].
 */
@Composable
fun Modifier.preserveFocusOnTap(enabled: Boolean = true): Modifier {
    if (!enabled) return this
    val guard = LocalTapOutsideFocusGuard.current ?: return this
    return this.pointerInput(guard) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val changes = event.changes
                for (i in changes.indices) {
                    val change = changes[i]
                    if (change.changedToDownIgnoreConsumed()) {
                        guard.markPreserved(change.id.value)
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.dismissFocusOnTapOutside(
    guard: TapOutsideFocusGuard,
): Modifier {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val latestFocusManager by rememberUpdatedState(focusManager)
    val latestKeyboardController by rememberUpdatedState(keyboardController)
    val latestView by rememberUpdatedState(view)

    return this.pointerInput(guard) {
        val touchSlop = viewConfiguration.touchSlop
        val longPressTimeoutMs = viewConfiguration.longPressTimeoutMillis
        awaitPointerEventScope {
            var trackingId = INVALID_POINTER_ID
            var downX = 0f
            var downY = 0f
            var downUptimeMs = 0L
            var movedBeyondSlop = false
            var multiTouch = false

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val changes = event.changes
                var pressedCount = 0
                for (i in changes.indices) {
                    if (changes[i].pressed) pressedCount++
                }

                if (trackingId == INVALID_POINTER_ID) {
                    if (pressedCount == 1) {
                        for (i in changes.indices) {
                            val change = changes[i]
                            if (change.changedToDownIgnoreConsumed()) {
                                trackingId = change.id.value
                                downX = change.position.x
                                downY = change.position.y
                                downUptimeMs = change.uptimeMillis
                                movedBeyondSlop = false
                                multiTouch = false
                                guard.beginPointerDown(trackingId)
                                break
                            }
                        }
                    }
                    continue
                }

                if (pressedCount > 1) {
                    multiTouch = true
                }

                var trackedChange: PointerInputChange? = null
                for (i in changes.indices) {
                    val candidate = changes[i]
                    if (candidate.id.value == trackingId) {
                        trackedChange = candidate
                        break
                    }
                }
                if (trackedChange == null) {
                    if (pressedCount == 0) {
                        guard.cancelPointer(trackingId)
                        trackingId = INVALID_POINTER_ID
                    }
                    continue
                }

                if (!trackedChange.pressed) {
                    val dx = trackedChange.position.x - downX
                    val dy = trackedChange.position.y - downY
                    val moved = movedBeyondSlop || !isWithinTapSlop(dx, dy, touchSlop)
                    val elapsedMs = trackedChange.uptimeMillis - downUptimeMs
                    val isCleanRelease = event.type == PointerEventType.Release &&
                        trackedChange.changedToUpIgnoreConsumed() &&
                        pressedCount == 0
                    val shouldDismiss = if (isCleanRelease) {
                        guard.shouldDismissOnTapUp(
                            pointerId = trackingId,
                            movedBeyondTouchSlop = moved,
                            multiTouch = multiTouch,
                            elapsedMs = elapsedMs,
                            longPressTimeoutMs = longPressTimeoutMs,
                        )
                    } else {
                        guard.cancelPointer(trackingId)
                        false
                    }
                    if (pressedCount == 0) {
                        trackingId = INVALID_POINTER_ID
                    }
                    if (shouldDismiss) {
                        latestFocusManager.clearFocus()
                        val insets = ViewCompat.getRootWindowInsets(latestView)
                        if (insets == null || insets.isVisible(WindowInsetsCompat.Type.ime())) {
                            latestKeyboardController?.hide()
                        }
                    }
                } else if (!movedBeyondSlop) {
                    val dx = trackedChange.position.x - downX
                    val dy = trackedChange.position.y - downY
                    if (!isWithinTapSlop(dx, dy, touchSlop)) {
                        movedBeyondSlop = true
                    }
                }
            }
        }
    }
}
