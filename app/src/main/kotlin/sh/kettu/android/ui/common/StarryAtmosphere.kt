package sh.kettu.android.ui.common

import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import sh.kettu.android.R
import sh.kettu.android.theme.LocalProtectedSurface
import sh.kettu.android.theme.Palette
import sh.kettu.android.theme.ThemeBackgroundLayer
import sh.kettu.kit.model.KettuThemeBackgroundRegion
import java.util.concurrent.FutureTask
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Shared visual tokens for Kettu Android's dark atmospheric glassmorphism & starry launcher theme.
 */
object StarryTokens {
    val DeepSpaceGround = Color(0xFF07090F)
    val WarmGoldRim = Color(0xFFE3BA96)
    val WarmGoldRimMid = Color(0xFFC89872)
    val WarmGoldGlow = Color(0xFFE3BA96)

    val DarkGlassCardTint = Color(0xFF101522)
    val DarkGlassPillTint = Color(0xFF141A29)

    val StarryHairlineBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.19f),
            Color.White.copy(alpha = 0.06f),
        ),
    )

    val WarmFocusRimBrush = Brush.linearGradient(
        0.0f to WarmGoldRim.copy(alpha = 0.78f),
        0.38f to WarmGoldRimMid.copy(alpha = 0.34f),
        0.72f to WarmGoldRim.copy(alpha = 0.56f),
        1.0f to WarmGoldRimMid.copy(alpha = 0.44f),
    )

    val WarmCardRimBrush = Brush.linearGradient(
        0.0f to WarmGoldRim.copy(alpha = 0.62f),
        0.5f to WarmGoldRimMid.copy(alpha = 0.24f),
        1.0f to WarmGoldRim.copy(alpha = 0.45f),
    )
}

/**
 * The Milky Way artwork, decoded once for every screen that shows it. [preload] decodes it off the
 * main thread as the activity starts, where decoding it took a good part of the first frame.
 */
internal object GalaxyArtwork {
    private val lock = Any()
    private var decoding: FutureTask<ImageBitmap>? = null

    private fun task(context: Context): Pair<FutureTask<ImageBitmap>, Boolean> = synchronized(lock) {
        decoding?.let { return it to false }
        val resources = context.applicationContext.resources
        val task = FutureTask { ImageBitmap.imageResource(resources, R.drawable.bg_launcher_galaxy) }
        decoding = task
        task to true
    }

    fun preload(context: Context) {
        val (task, isNew) = task(context)
        if (isNew) thread(name = "kettu-galaxy") { task.run() }
    }

    /** Waits for a decoding under way; one not begun runs here. */
    fun bitmap(context: Context): ImageBitmap {
        val (task, isNew) = task(context)
        if (isNew) task.run()
        return task.get()
    }
}

/**
 * Full-bleed starry Milky Way galaxy backdrop for the Centered Launcher Home & Bot Focused Launcher.
 * Renders the warm-stardust Milky Way artwork fading seamlessly into deep-space obsidian at the
 * lower half in dark mode, and uses Kettu's clean original native light ground ([KettuColors.app]
 * plus any active theme's window background layer) in light mode.
 */
@Composable
fun StarryGalaxyBackdrop(
    modifier: Modifier = Modifier,
    bottomDarkenStart: Float = 0.48f,
    imageAlpha: Float = 1.0f,
) {
    val colors = Palette.colors
    if (LocalProtectedSurface.current) {
        Box(modifier = modifier.fillMaxSize().background(colors.app))
        return
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.app),
    ) {
        if (colors.isDark) {
            Image(
                bitmap = GalaxyArtwork.bitmap(LocalContext.current),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                alpha = imageAlpha,
                modifier = Modifier.fillMaxSize(),
            )
            // Seamless vertical atmospheric vignette so the upper Milky Way shines vividly
            // while the lower half stays rich deep obsidian for card readability and composer focus.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.00f to colors.app.copy(alpha = 0.06f),
                            0.20f to Color.Transparent,
                            bottomDarkenStart to colors.app.copy(alpha = 0.24f),
                            0.78f to colors.app.copy(alpha = 0.86f),
                            1.00f to colors.app,
                        ),
                    ),
            )
        } else {
            // Preserve Kettu's original clean native light background (`colors.app`, #FFFFFF by
            // default) and layer any custom light theme package window backdrop cleanly on top.
            ThemeBackgroundLayer(region = KettuThemeBackgroundRegion.WINDOW)
        }
    }
}

/**
 * Restrained starry galaxy crown + warm champagne-gold upper ambient wash over deep-space obsidian
 * for Option A secondary screens (You/Settings, Projects tree, Artifacts, Routines, Usage,
 * Overview, Session chat, Bot chat), keeping dense reading/code surfaces distraction-free while
 * carrying the unmistakable warm-stardust Milky Way theme across every screen.
 */
@Composable
fun DeepSpaceAmbientBackdrop(
    modifier: Modifier = Modifier,
    starryAlpha: Float = 0.42f,
) {
    val colors = Palette.colors
    if (!colors.isDark || LocalProtectedSurface.current) return
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            bitmap = GalaxyArtwork.bitmap(LocalContext.current),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            alpha = starryAlpha,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to colors.app.copy(alpha = 0.14f),
                        0.22f to colors.app.copy(alpha = 0.36f),
                        0.46f to colors.app.copy(alpha = 0.90f),
                        0.62f to colors.app,
                        1.00f to colors.app,
                    ),
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            0.0f to StarryTokens.WarmGoldGlow.copy(alpha = 0.14f),
                            0.52f to Color(0xFF1D2944).copy(alpha = 0.09f),
                            1.0f to Color.Transparent,
                            center = Offset(size.width * 0.5f, -size.height * 0.04f),
                            radius = size.width * 0.95f,
                        ),
                    )
                },
        )
    }
}

/**
 * Dark frosted glass inset-grouped card with `0.75.dp` hairline specular border (or warm-gold focus
 * border when [warmFocusBorder] is enabled). Automatically uses live Haze backdrop blur when
 * [hazeState] is provided and falls back cleanly on Android < 12 or light mode.
 */
@Composable
fun StarryGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    warmFocusBorder: Boolean = false,
    hazeState: HazeState? = LocalKettuHazeState.current,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = Palette.colors
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val surfaceMod = if (colors.isDark) {
        val cardTint = StarryTokens.DarkGlassCardTint.copy(alpha = if (warmFocusBorder) 0.52f else 0.44f)
        val warmOverlayMod = if (warmFocusBorder) {
            Modifier.border(0.9.dp, StarryTokens.WarmCardRimBrush, shape)
        } else {
            Modifier
        }
        Modifier
            .kettuGlass(
                shape = shape,
                style = KettuGlassStyle.Surface,
                hazeState = hazeState,
                tint = cardTint,
                borderWidth = if (warmFocusBorder) 0.dp else 0.75.dp,
                showBorder = !warmFocusBorder,
                shadowElevation = if (warmFocusBorder) 10.dp else 6.dp,
            )
            .then(warmOverlayMod)
    } else {
        // Native light Kettu raised card: clean hairline ring and calibrated soft shadow on white ground.
        Modifier.kettuRaised(
            raise = KettuRaise.Card,
            shape = shape,
            fill = colors.card,
            borderColor = if (warmFocusBorder) colors.attRing else colors.line,
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(surfaceMod)
            .then(clickMod)
            .padding(contentPadding),
        content = content,
    )
}

/**
 * Modifier adding Kettu's warm champagne-gold outer focus halo + gradient rim border around
 * floating dark-glass composer cards.
 */
@Composable
fun Modifier.warmFocusRim(
    shape: Shape,
    cornerRadius: Dp = 25.dp,
    enabled: Boolean = true,
): Modifier {
    val colors = Palette.colors
    if (!enabled || !colors.isDark) return this
    return this
        .drawBehind {
            val radiusPx = cornerRadius.toPx()
            // Subtle warm atmospheric halo just outside the hairline focus rim.
            drawRoundRect(
                color = StarryTokens.WarmGoldGlow.copy(alpha = 0.14f),
                topLeft = Offset(-2.5.dp.toPx(), -2.5.dp.toPx()),
                size = Size(size.width + 5.dp.toPx(), size.height + 5.dp.toPx()),
                cornerRadius = CornerRadius(radiusPx + 2.5.dp.toPx()),
                style = Stroke(width = 3.5.dp.toPx()),
            )
        }
        .border(1.dp, StarryTokens.WarmFocusRimBrush, shape)
}

/** One stroll: left, a slip, back up, and right again. */
private const val CLAWD_STROLL_MS = 9_600L

/** How long Clawd stands between strolls. Nothing is drawn meanwhile, so an open page can idle. */
private const val CLAWD_REST_MS = 10_000L

/** Plenty for a pixel mascot. Every frame of it has the whole window drawn. */
private const val CLAWD_FRAME_MS = 33L

private class ClawdPose(
    val xDp: Float = 0f,
    val yDp: Float = 0f,
    val rotDeg: Float = 0f,
    val facingRight: Boolean = false,
    val legStep: Int = 0,
    val slipped: Boolean = false,
    val sparkAlpha: Float = 0f,
)

/**
 * Where Clawd is at [progress] of a stroll:
 * [0.00..0.44]: stroll left (offsetX 0 -> -44dp)
 * [0.44..0.52]: slip & fall forward flat onto the rim (rot 0 -> -84 deg, brief hop then drop)
 * [0.52..0.63]: lie flat with tiny dazed wiggle + spark pixels
 * [0.63..0.71]: spring upright back onto feet (rot -84 -> 0 deg + tiny bounce)
 * [0.71..1.00]: stroll right back to starting perch (offsetX -44 -> 0dp)
 */
private fun clawdPose(progress: Float): ClawdPose {
    val travelDp = 44f
    val pi = PI.toFloat()
    return when {
        progress <= 0f || progress >= 1f -> ClawdPose()
        progress < 0.44f -> {
            val u = progress / 0.44f
            val stepWave = sin(u * 12f * pi)
            ClawdPose(xDp = -travelDp * u, yDp = -abs(stepWave) * 1.4f, legStep = if (stepWave >= 0f) 1 else 2)
        }
        progress < 0.52f -> {
            val u = (progress - 0.44f) / 0.08f
            val eased = 1f - (1f - u) * (1f - u)
            ClawdPose(
                xDp = -travelDp - 4f * eased,
                // Little slip-hop before landing flat on the border.
                yDp = if (u < 0.45f) -2.8f * sin((u / 0.45f) * pi) else 3.2f * ((u - 0.45f) / 0.55f),
                rotDeg = -84f * eased,
                slipped = u > 0.35f,
                sparkAlpha = if (u > 0.4f) ((u - 0.4f) / 0.6f).coerceIn(0f, 1f) else 0f,
            )
        }
        progress < 0.63f -> {
            val u = (progress - 0.52f) / 0.11f
            ClawdPose(
                xDp = -travelDp - 4f,
                yDp = 3.2f + sin(u * 4f * pi) * 0.35f,
                rotDeg = -84f + sin(u * 4f * pi) * 2.5f,
                slipped = true,
                sparkAlpha = (1f - u * 0.85f).coerceIn(0f, 1f),
            )
        }
        progress < 0.71f -> {
            val u = (progress - 0.63f) / 0.08f
            val eased = u * u * (3f - 2f * u)
            ClawdPose(
                xDp = -travelDp - 4f * (1f - eased),
                // Spring back upright with a tiny recovery hop.
                yDp = 3.2f * (1f - eased) - sin(u * pi) * 3.0f,
                rotDeg = -84f * (1f - eased),
                facingRight = u > 0.5f,
                slipped = u < 0.4f,
            )
        }
        else -> {
            val u = (progress - 0.71f) / 0.29f
            val stepWave = sin(u * 9f * pi)
            ClawdPose(
                xDp = -travelDp * (1f - u),
                yDp = -abs(stepWave) * 1.4f,
                facingRight = true,
                legStep = if (stepWave >= 0f) 1 else 2,
            )
        }
    }
}

/**
 * 8-bit terracotta-coral pixel Claude mascot (Clawd) perched along the top-right border of
 * floating composers:
 * - Strolls left with alternating pixel legs
 * - Suddenly slips and tumbles flat onto the warm-gold border (squinted eyes + tiny pixel sparks)
 * - Pauses briefly, springs upright with a gentle bounce, strolls right, and rests before the next
 *
 * The pose is read only while drawing, so a stroll recomposes nothing. Honors the device's system
 * animation setting: renders calmly standing when reduced motion is on.
 */
@Composable
fun ClawdStrollingMascot(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val animationsEnabled = remember(context) { isSystemAnimationEnabled(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val pose = remember { mutableStateOf(ClawdPose()) }

    if (animationsEnabled) {
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    val startMs = SystemClock.uptimeMillis()
                    while (true) {
                        val elapsed = SystemClock.uptimeMillis() - startMs
                        pose.value = clawdPose(elapsed.toFloat() / CLAWD_STROLL_MS)
                        if (elapsed >= CLAWD_STROLL_MS) break
                        delay(CLAWD_FRAME_MS)
                    }
                    delay(CLAWD_REST_MS)
                }
            }
        }
    }

    // Track width: 72dp along the top-right composer border; mascot canvas: 26dp x 22dp.
    Box(
        modifier = modifier.size(width = 76.dp, height = 24.dp),
        contentAlignment = Alignment.BottomEnd,
    ) {
        Canvas(
            modifier = Modifier
                .size(width = 28.dp, height = 22.dp)
                .graphicsLayer {
                    val now = pose.value
                    translationX = now.xDp.dp.toPx()
                    translationY = now.yDp.dp.toPx()
                    rotationZ = now.rotDeg
                    scaleX = if (now.facingRight) -1f else 1f
                },
        ) {
            val now = pose.value
            drawClawdPixels(legStep = now.legStep, slipped = now.slipped, sparkAlpha = now.sparkAlpha)
        }
    }
}

private val ClawdBodyColor = Color(0xFFD97757)
private val ClawdHighlightColor = Color(0xFFE69173)
private val ClawdShadowColor = Color(0xFFB85C3E)
private val ClawdEyeColor = Color(0xFF151212)
private val ClawdSparkColor = Color(0xFFF3CFA7)

private fun DrawScope.drawClawdPixels(
    legStep: Int,
    slipped: Boolean,
    sparkAlpha: Float,
) {
    // 14x11 virtual pixel grid centered in the 28dp x 22dp canvas (2dp per logical pixel).
    val px = size.width / 14f
    val py = size.height / 11f

    fun rect(x: Int, y: Int, w: Int = 1, h: Int = 1, color: Color = ClawdBodyColor) {
        drawRect(
            color = color,
            topLeft = Offset(x * px, y * py),
            size = Size(w * px + 0.4f, h * py + 0.4f),
        )
    }

    // Top highlight rim of Clawd's boxy pixel silhouette
    rect(3, 2, w = 8, h = 1, color = ClawdHighlightColor)
    // Main terracotta body block
    rect(2, 3, w = 10, h = 4, color = ClawdBodyColor)
    // Little pixel side ears / arms sticking out left & right
    rect(1, 4, w = 1, h = 2, color = ClawdBodyColor)
    rect(12, 4, w = 1, h = 2, color = ClawdBodyColor)
    // Subtle belly shadow band
    rect(2, 7, w = 10, h = 1, color = ClawdShadowColor)

    // Eyes: normal crisp square eyes vs squinted "><" pixel eyes when slipped
    if (slipped) {
        rect(4, 4, w = 2, h = 1, color = ClawdEyeColor)
        rect(8, 4, w = 2, h = 1, color = ClawdEyeColor)
    } else {
        rect(4, 4, w = 1, h = 2, color = ClawdEyeColor)
        rect(9, 4, w = 1, h = 2, color = ClawdEyeColor)
    }

    // 4 pixel legs with alternating walk cycle
    when (legStep) {
        1 -> {
            rect(3, 8, w = 1, h = 2, color = ClawdBodyColor)
            rect(5, 8, w = 1, h = 1, color = ClawdShadowColor)
            rect(8, 8, w = 1, h = 2, color = ClawdBodyColor)
            rect(10, 8, w = 1, h = 1, color = ClawdShadowColor)
        }
        2 -> {
            rect(3, 8, w = 1, h = 1, color = ClawdShadowColor)
            rect(5, 8, w = 1, h = 2, color = ClawdBodyColor)
            rect(8, 8, w = 1, h = 1, color = ClawdShadowColor)
            rect(10, 8, w = 1, h = 2, color = ClawdBodyColor)
        }
        else -> {
            rect(3, 8, w = 1, h = 2, color = ClawdBodyColor)
            rect(5, 8, w = 1, h = 2, color = ClawdBodyColor)
            rect(8, 8, w = 1, h = 2, color = ClawdBodyColor)
            rect(10, 8, w = 1, h = 2, color = ClawdBodyColor)
        }
    }

    // Cute warm-gold pixel sparks popping off when Clawd slips
    if (sparkAlpha > 0.05f) {
        val spark = ClawdSparkColor.copy(alpha = sparkAlpha)
        rect(0, 1, w = 1, h = 1, color = spark)
        rect(2, 0, w = 1, h = 1, color = spark)
        rect(12, 1, w = 1, h = 1, color = spark)
    }
}
