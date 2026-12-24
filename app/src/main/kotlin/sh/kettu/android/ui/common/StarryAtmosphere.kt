package sh.kettu.android.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import sh.kettu.android.R
import sh.kettu.android.theme.LocalProtectedSurface
import sh.kettu.android.theme.Palette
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
 * Full-bleed starry Milky Way galaxy backdrop for the Centered Launcher Home & Bot Focused Launcher.
 * Renders the warm-stardust Milky Way artwork fading seamlessly into deep-space obsidian at the
 * lower half in dark mode, and degrades to a soft neutral atmospheric wash in light mode.
 */
@Composable
fun StarryGalaxyBackdrop(
    modifier: Modifier = Modifier,
    bottomDarkenStart: Float = 0.42f,
    imageAlpha: Float = 0.92f,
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
                painter = painterResource(id = R.drawable.bg_launcher_galaxy),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                alpha = imageAlpha,
                modifier = Modifier.fillMaxSize(),
            )
            // Seamless vertical atmospheric vignette so the lower half stays rich deep obsidian
            // for crisp card readability and floating composer focus.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.00f to colors.app.copy(alpha = 0.22f),
                            0.24f to Color.Transparent,
                            bottomDarkenStart to colors.app.copy(alpha = 0.30f),
                            0.74f to colors.app.copy(alpha = 0.88f),
                            1.00f to colors.app,
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFFEFF3FA),
                            0.35f to colors.app,
                            1.0f to colors.app,
                        ),
                    ),
            )
        }
    }
}

/**
 * Subtle warm champagne-gold upper ambient wash over deep-space obsidian for Option A secondary
 * screens (You/Settings, Projects tree, Artifacts, Routines, Usage, Session chat, Bot chat),
 * keeping dense reading/code surfaces completely distraction-free while echoing the starry theme.
 */
@Composable
fun DeepSpaceAmbientBackdrop(
    modifier: Modifier = Modifier,
) {
    val colors = Palette.colors
    if (!colors.isDark || LocalProtectedSurface.current) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to StarryTokens.WarmGoldGlow.copy(alpha = 0.085f),
                        0.55f to Color(0xFF1D2944).copy(alpha = 0.06f),
                        1.0f to Color.Transparent,
                        center = Offset(size.width * 0.5f, -size.height * 0.04f),
                        radius = size.width * 0.95f,
                    ),
                )
            },
    )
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
    val cardTint = if (colors.isDark) {
        StarryTokens.DarkGlassCardTint.copy(alpha = if (warmFocusBorder) 0.52f else 0.44f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val warmOverlayMod = if (warmFocusBorder && colors.isDark) {
        Modifier.border(0.9.dp, StarryTokens.WarmCardRimBrush, shape)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .kettuGlass(
                shape = shape,
                style = KettuGlassStyle.Surface,
                hazeState = hazeState,
                tint = cardTint,
                borderWidth = if (warmFocusBorder && colors.isDark) 0.dp else 0.75.dp,
                showBorder = !(warmFocusBorder && colors.isDark),
                shadowElevation = if (warmFocusBorder) 10.dp else 6.dp,
            )
            .then(warmOverlayMod)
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

/**
 * 8-bit terracotta-coral pixel Claude mascot (Clawd) perched along the top-right border of
 * floating composers:
 * - Strolls left with alternating pixel legs
 * - Suddenly slips and tumbles flat onto the warm-gold border (squinted eyes + tiny pixel sparks)
 * - Pauses briefly, springs upright with a gentle bounce, and resumes strolling right
 *
 * Honors the device's system animation setting: renders calmly standing when reduced motion is on.
 */
@Composable
fun ClawdStrollingMascot(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val animationsEnabled = remember(context) { isSystemAnimationEnabled(context) }

    val progress: Float = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "clawdStroll")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "clawdCycle",
        )
        value
    } else {
        0f
    }

    // Track width: 72dp along the top-right composer border; mascot canvas: 26dp x 22dp.
    Box(
        modifier = modifier.size(width = 76.dp, height = 24.dp),
        contentAlignment = Alignment.BottomEnd,
    ) {
        // Compute motion kinematics across the 9.6s cycle:
        // [0.00..0.44]: stroll left (offsetX 0 -> -44dp)
        // [0.44..0.52]: slip & fall forward flat onto the rim (rot 0 -> -84 deg, brief hop then drop)
        // [0.52..0.63]: lie flat with tiny dazed wiggle + spark pixels
        // [0.63..0.71]: spring upright back onto feet (rot -84 -> 0 deg + tiny bounce)
        // [0.71..1.00]: stroll right back to starting perch (offsetX -44 -> 0dp)
        val travelDp = 44f
        var xDp = 0f
        var yDp = 0f
        var rotDeg = 0f
        var facingRight = false
        var legStep = 0
        var slipped = false
        var sparkAlpha = 0f

        when {
            !animationsEnabled -> {
                xDp = -8f
                yDp = 0f
                rotDeg = 0f
                facingRight = false
                legStep = 0
            }
            progress < 0.44f -> {
                val u = progress / 0.44f
                xDp = -travelDp * u
                val stepWave = sin(u * 12f * PI.toFloat())
                yDp = -abs(stepWave) * 1.4f
                legStep = if (stepWave >= 0f) 1 else 2
                facingRight = false
            }
            progress < 0.52f -> {
                val u = (progress - 0.44f) / 0.08f
                val eased = 1f - (1f - u) * (1f - u)
                xDp = -travelDp - 4f * eased
                // Little slip-hop before landing flat on the border.
                yDp = if (u < 0.45f) -2.8f * sin((u / 0.45f) * PI.toFloat()) else 3.2f * ((u - 0.45f) / 0.55f)
                rotDeg = -84f * eased
                facingRight = false
                slipped = u > 0.35f
                sparkAlpha = if (u > 0.4f) ((u - 0.4f) / 0.6f).coerceIn(0f, 1f) else 0f
            }
            progress < 0.63f -> {
                val u = (progress - 0.52f) / 0.11f
                xDp = -travelDp - 4f
                yDp = 3.2f + sin(u * 4f * PI.toFloat()) * 0.35f
                rotDeg = -84f + sin(u * 4f * PI.toFloat()) * 2.5f
                facingRight = false
                slipped = true
                sparkAlpha = (1f - u * 0.85f).coerceIn(0f, 1f)
            }
            progress < 0.71f -> {
                val u = (progress - 0.63f) / 0.08f
                val eased = u * u * (3f - 2f * u)
                xDp = -travelDp - 4f * (1f - eased)
                // Spring back upright with a tiny recovery hop.
                yDp = 3.2f * (1f - eased) - sin(u * PI.toFloat()) * 3.0f
                rotDeg = -84f * (1f - eased)
                facingRight = u > 0.5f
                slipped = u < 0.4f
                legStep = 0
            }
            else -> {
                val u = (progress - 0.71f) / 0.29f
                xDp = -travelDp * (1f - u)
                val stepWave = sin(u * 9f * PI.toFloat())
                yDp = -abs(stepWave) * 1.4f
                legStep = if (stepWave >= 0f) 1 else 2
                facingRight = true
            }
        }

        Canvas(
            modifier = Modifier
                .size(width = 28.dp, height = 22.dp)
                .graphicsLayer {
                    translationX = xDp.dp.toPx()
                    translationY = yDp.dp.toPx()
                    rotationZ = rotDeg
                    scaleX = if (facingRight) -1f else 1f
                },
        ) {
            drawClawdPixels(legStep = legStep, slipped = slipped, sparkAlpha = sparkAlpha)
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
