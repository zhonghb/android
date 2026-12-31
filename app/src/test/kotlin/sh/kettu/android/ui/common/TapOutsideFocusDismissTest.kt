package sh.kettu.android.ui.common

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TapOutsideFocusDismissTest {

    @Test
    fun `short tap outside preserved regions dismisses focus`() {
        val guard = TapOutsideFocusGuard()
        guard.beginPointerDown(pointerId = 1L)

        assertTrue(
            guard.shouldDismissOnTapUp(
                pointerId = 1L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 80L,
                longPressTimeoutMs = 400L,
            ),
        )
    }

    @Test
    fun `tap landing inside preserved input region keeps focus`() {
        val guard = TapOutsideFocusGuard()
        guard.beginPointerDown(pointerId = 2L)
        guard.markPreserved(pointerId = 2L)

        assertFalse(
            guard.shouldDismissOnTapUp(
                pointerId = 2L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 60L,
                longPressTimeoutMs = 400L,
            ),
        )

        // Preserved state must reset so a subsequent tap outside still dismisses.
        guard.beginPointerDown(pointerId = 3L)
        assertTrue(
            guard.shouldDismissOnTapUp(
                pointerId = 3L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 50L,
                longPressTimeoutMs = 400L,
            ),
        )
    }

    @Test
    fun `scroll drag, long press, multi-touch, and cancelled pointer do not dismiss focus`() {
        val guard = TapOutsideFocusGuard()

        // Drag / scroll beyond touch slop
        guard.beginPointerDown(pointerId = 10L)
        assertFalse(
            guard.shouldDismissOnTapUp(
                pointerId = 10L,
                movedBeyondTouchSlop = true,
                multiTouch = false,
                elapsedMs = 90L,
                longPressTimeoutMs = 400L,
            ),
        )

        // Long press (e.g., text selection or message context menu)
        guard.beginPointerDown(pointerId = 11L)
        assertFalse(
            guard.shouldDismissOnTapUp(
                pointerId = 11L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 400L,
                longPressTimeoutMs = 400L,
            ),
        )

        // Multi-touch gesture
        guard.beginPointerDown(pointerId = 12L)
        assertFalse(
            guard.shouldDismissOnTapUp(
                pointerId = 12L,
                movedBeyondTouchSlop = false,
                multiTouch = true,
                elapsedMs = 100L,
                longPressTimeoutMs = 400L,
            ),
        )

        // Cancelled pointer cannot dismiss later
        guard.beginPointerDown(pointerId = 13L)
        guard.cancelPointer(pointerId = 13L)
        assertFalse(
            guard.shouldDismissOnTapUp(
                pointerId = 13L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 50L,
                longPressTimeoutMs = 400L,
            ),
        )
    }

    @Test
    fun `stale or foreign pointer id cannot clear active tap or dismiss focus`() {
        val guard = TapOutsideFocusGuard()
        guard.beginPointerDown(pointerId = 20L)
        guard.markPreserved(pointerId = 99L)

        // Mismatched pointer up is ignored without resetting pointer 20.
        assertFalse(
            guard.shouldDismissOnTapUp(
                pointerId = 99L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 40L,
                longPressTimeoutMs = 400L,
            ),
        )

        // Active pointer 20 was not preserved by pointer 99 and still dismisses on release.
        assertTrue(
            guard.shouldDismissOnTapUp(
                pointerId = 20L,
                movedBeyondTouchSlop = false,
                multiTouch = false,
                elapsedMs = 40L,
                longPressTimeoutMs = 400L,
            ),
        )
    }

    @Test
    fun `slop boundary treats small finger jitter as tap and larger movement as drag`() {
        assertTrue(isWithinTapSlop(dx = 6f, dy = 8f, touchSlop = 10f))
        assertFalse(isWithinTapSlop(dx = 6f, dy = 8.1f, touchSlop = 10f))
    }
}
