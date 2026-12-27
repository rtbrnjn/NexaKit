package com.mediaforge.studio.ui.components

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.data.BackdropTheme
import com.mediaforge.studio.data.UiStyle
import com.mediaforge.studio.ui.theme.Glass
import dev.chrisbanes.haze.HazeState

/**
 * Retained for API/test compatibility; Zero-Blur Crystal Clear Liquid Glass intentionally uses
 * 0dp blur across all Android versions so every floating surface stays optically crystal clear
 * at 120fps with zero GPU blur overhead.
 */
fun supportsNativeLiquidGlassBlur(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
    sdkInt >= Build.VERSION_CODES.S

/** Retained for compatibility across screens (Zero-Blur Crystal Clear Glass applies no Haze blur pass). */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/** Retained for compatibility. */
val LocalBackdropHazeState = compositionLocalOf<HazeState?> { null }

/** Active ambient aurora backdrop theme provided at app root. */
val LocalBackdropTheme = compositionLocalOf { BackdropTheme.AURORA }

/** High-legibility frosted glass or crisp solid dialog container adapted to active [UiStyle]. */
@Composable
fun Modifier.readableGlassDialog(shape: Shape = RoundedCornerShape(28.dp)): Modifier {
    val isDark = Glass.IsDark
    val isGlass = Glass.IsGlass
    if (!isGlass) {
        return this
            .clip(shape)
            .background(Glass.Surface)
            .border(1.dp, Glass.Stroke, shape)
    }
    val dialogBg = if (isDark) Color(0xF20D1422) else Color(0xF7F5F9FF)
    val dialogSheen = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.06f), Color.Transparent))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent))
        }
    }
    val dialogBorder = diagonalGlassBorder(isDark = isDark, strong = true)
    return this
        .clip(shape)
        .background(dialogBg)
        .background(dialogSheen)
        .topGlassSpecularHighlight(isDark = isDark, strong = true)
        .border(1.dp, dialogBorder, shape)
}

/** Clean translucent sheet or solid theme sheet background for dialogs & modal sheets. */
@Composable
fun plainGlassSheetColor(isDark: Boolean = Glass.IsDark): Color =
    if (!Glass.IsGlass) Glass.Surface
    else if (isDark) Color(0xE80C1220) else Color(0xF0F2F7FD)

@Composable
fun plainGlassBorderColor(isDark: Boolean = Glass.IsDark, strong: Boolean = false): Color =
    if (!Glass.IsGlass) {
        if (strong) Glass.Cyan.copy(alpha = 0.55f) else Glass.Stroke
    } else if (isDark) {
        Color.White.copy(alpha = if (strong) 0.56f else 0.30f)
    } else {
        Color.White.copy(alpha = if (strong) 0.98f else 0.86f)
    }

/**
 * Zero-Blur Pure Colorless Crystal Clear vertical glass sheen:
 * Dark Mode: `0.065f -> 0.012f` neutral white refraction (ZERO colored fills, ZERO blur).
 * Light Mode: `0.32f -> 0.09f` crystal water-glass refraction (ZERO milky fog, ZERO blur).
 */
@Composable
fun clearGlassFillBrush(isDark: Boolean = Glass.IsDark): Brush = remember(isDark) {
    if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.065f),
                Color.White.copy(alpha = 0.012f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.32f),
                Color.White.copy(alpha = 0.09f)
            )
        )
    }
}

/**
 * Active lens fill: crystal clear white refraction in Liquid Glass mode, or vibrant tonal accent
 * capsule in Material 3 & Editorial solid themes.
 */
@Composable
fun clearLiquidLensBrush(isDark: Boolean = Glass.IsDark, boosted: Boolean = false): Brush {
    val isGlass = Glass.IsGlass
    val accent = Glass.Cyan
    return remember(isDark, boosted, isGlass, accent) {
        val boost = if (boosted) 1.24f else 1f
        if (!isGlass) {
            val topA = ((if (isDark) 0.28f else 0.16f) * boost).coerceAtMost(0.40f)
            val botA = ((if (isDark) 0.18f else 0.11f) * boost).coerceAtMost(0.28f)
            Brush.verticalGradient(
                colors = listOf(accent.copy(alpha = topA), accent.copy(alpha = botA))
            )
        } else if (isDark) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = (0.22f * boost).coerceAtMost(0.36f)),
                    0.52f to Color.White.copy(alpha = (0.05f * boost).coerceAtMost(0.14f)),
                    1.00f to Color.White.copy(alpha = (0.10f * boost).coerceAtMost(0.20f))
                )
            )
        } else {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = (0.68f * boost).coerceAtMost(0.88f)),
                    0.56f to Color.White.copy(alpha = (0.24f * boost).coerceAtMost(0.42f)),
                    1.00f to Color.White.copy(alpha = (0.44f * boost).coerceAtMost(0.62f))
                )
            )
        }
    }
}

/**
 * Crisp diagonal specular glass rim in Liquid Glass mode, or crisp solid surface stroke in
 * Material 3 & Editorial themes.
 */
@Composable
fun diagonalGlassBorder(isDark: Boolean = Glass.IsDark, strong: Boolean = false): Brush {
    val isGlass = Glass.IsGlass
    val stroke = Glass.Stroke
    val accent = Glass.Cyan
    return remember(isDark, strong, isGlass, stroke, accent) {
        if (!isGlass) {
            SolidColor(if (strong) accent.copy(alpha = if (isDark) 0.55f else 0.45f) else stroke)
        } else if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (strong) 0.62f else 0.38f),
                    Color.White.copy(alpha = if (strong) 0.28f else 0.18f),
                    Color.White.copy(alpha = if (strong) 0.18f else 0.10f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (strong) 1.0f else 0.94f),
                    Color.White.copy(alpha = if (strong) 0.78f else 0.68f),
                    Color(0xFF0F172A).copy(alpha = if (strong) 0.12f else 0.08f)
                )
            )
        }
    }
}

/** Draws a razor-crisp horizontal specular highlight along the top edge of a clear glass pane. */
fun Modifier.topGlassSpecularHighlight(
    isDark: Boolean,
    strong: Boolean = false,
    enabled: Boolean = true
): Modifier {
    if (!enabled) return this
    return this.drawWithCache {
        val alpha = when {
            isDark && strong -> 0.56f
            isDark -> 0.34f
            strong -> 0.98f
            else -> 0.85f
        }
        val highlight = Brush.horizontalGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.14f to Color.White.copy(alpha = alpha),
                0.50f to Color.White.copy(alpha = (alpha * 1.15f).coerceAtMost(1f)),
                0.86f to Color.White.copy(alpha = alpha),
                1.00f to Color.Transparent
            )
        )
        val strokeH = 1.3.dp.toPx().coerceAtLeast(1.5f)
        onDrawWithContent {
            drawContent()
            drawRect(
                brush = highlight,
                topLeft = Offset(0f, 0.5f),
                size = Size(size.width, strokeH)
            )
        }
    }
}

/**
 * Subtle zero-blur vertical alpha fade at the extreme top and bottom viewport edges so scrolled
 * content glides cleanly beneath the 0px-blur clear floating header & bottom dock without visual clutter.
 */
fun Modifier.clearGlassScrollMask(
    topFade: Dp = 0.dp,
    bottomFade: Dp = 28.dp
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val h = size.height.coerceAtLeast(1f)
        val topFrac = (topFade.toPx() / h).coerceIn(0f, 0.25f)
        val botFrac = (bottomFade.toPx() / h).coerceIn(0f, 0.25f)
        if (topFrac > 0f || botFrac > 0f) {
            val stops = buildList {
                if (topFrac > 0f) {
                    add(0f to Color.Transparent)
                    add(topFrac to Color.Black)
                } else {
                    add(0f to Color.Black)
                }
                if (botFrac > 0f) {
                    add((1f - botFrac).coerceAtLeast(topFrac) to Color.Black)
                    add(1f to Color.Transparent)
                } else {
                    add(1f to Color.Black)
                }
            }.toTypedArray()
            drawRect(
                brush = Brush.verticalGradient(colorStops = stops),
                blendMode = BlendMode.DstIn
            )
        }
    }

// ------------------------------------------------------------------ Vivid Multi-Point Aurora Backdrop (ONLY Element Carrying Color)

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    backdropHaze: HazeState? = LocalBackdropHazeState.current,
    chromeHaze: HazeState? = LocalHazeState.current,
    backdropTheme: BackdropTheme = LocalBackdropTheme.current,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = Glass.IsDark
    val uiStyle = Glass.Style

    // Non-Glass Themes (Material 3 Solid & Editorial Paper): crisp matte studio canvas with ZERO aurora orbs or glass dots.
    if (uiStyle != UiStyle.LIQUID_GLASS) {
        val topTone = Glass.Bg
        val bottomTone = if (uiStyle == UiStyle.EDITORIAL_PAPER) {
            if (isDark) Color(0xFF110E0B) else Color(0xFFECE4D5)
        } else {
            if (isDark) Color(0xFF0B0F17) else Color(0xFFE9EFF8)
        }
        Box(
            modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(topTone, bottomTone)))
        ) {
            content()
        }
        return
    }

    val (baseTop, baseMid, baseBot) = when (backdropTheme) {
        BackdropTheme.AURORA -> if (isDark) Triple(Color(0xFF070B14), Color(0xFF070B14), Color(0xFF050810))
        else Triple(Color(0xFFEAF2FB), Color(0xFFEAF2FB), Color(0xFFE4EEF9))
        BackdropTheme.SUNSET -> if (isDark) Triple(Color(0xFF120912), Color(0xFF0E0814), Color(0xFF080510))
        else Triple(Color(0xFFFFF1F2), Color(0xFFFFF5F0), Color(0xFFFAEBF5))
        BackdropTheme.OCEAN -> if (isDark) Triple(Color(0xFF040D18), Color(0xFF051120), Color(0xFF030A14))
        else Triple(Color(0xFFE6F4FA), Color(0xFFE8F6FC), Color(0xFFDFEFF8))
        BackdropTheme.EMERALD -> if (isDark) Triple(Color(0xFF04120E), Color(0xFF051411), Color(0xFF030C0A))
        else Triple(Color(0xFFE9F8F2), Color(0xFFECFBF4), Color(0xFFE2F5EE))
        BackdropTheme.MONOCHROME -> if (isDark) Triple(Color(0xFF090B10), Color(0xFF0B0E14), Color(0xFF06080C))
        else Triple(Color(0xFFF1F5F9), Color(0xFFEEF2F6), Color(0xFFE6ECF2))
    }

    // Color lives EXCLUSIVELY in this vivid static aurora canvas so every colorless 0px-blur glass layer refracts it.
    val orbs: List<Color> = when (backdropTheme) {
        BackdropTheme.AURORA -> if (isDark) listOf(
            Color(0xFF06B6D4).copy(alpha = 0.30f),
            Color(0xFF2563EB).copy(alpha = 0.36f),
            Color(0xFF7C3AED).copy(alpha = 0.28f),
            Color(0xFF10B981).copy(alpha = 0.22f),
            Color(0xFF2563EB).copy(alpha = 0.26f)
        ) else listOf(
            Color(0xFF38BDF8).copy(alpha = 0.36f),
            Color(0xFF34D399).copy(alpha = 0.30f),
            Color(0xFFA78BFA).copy(alpha = 0.32f),
            Color(0xFF38BDF8).copy(alpha = 0.30f),
            Color(0xFF818CF8).copy(alpha = 0.28f)
        )
        BackdropTheme.SUNSET -> if (isDark) listOf(
            Color(0xFFF59E0B).copy(alpha = 0.28f),
            Color(0xFFEC4899).copy(alpha = 0.34f),
            Color(0xFF7C3AED).copy(alpha = 0.30f),
            Color(0xFFFB7185).copy(alpha = 0.26f),
            Color(0xFF6366F1).copy(alpha = 0.28f)
        ) else listOf(
            Color(0xFFFBBF24).copy(alpha = 0.34f),
            Color(0xFFFB7185).copy(alpha = 0.32f),
            Color(0xFFF472B6).copy(alpha = 0.30f),
            Color(0xFFFDA4AF).copy(alpha = 0.32f),
            Color(0xFFA78BFA).copy(alpha = 0.28f)
        )
        BackdropTheme.OCEAN -> if (isDark) listOf(
            Color(0xFF14B8A6).copy(alpha = 0.32f),
            Color(0xFF0284C7).copy(alpha = 0.38f),
            Color(0xFF38BDF8).copy(alpha = 0.28f),
            Color(0xFF0EA5E9).copy(alpha = 0.26f),
            Color(0xFF1D4ED8).copy(alpha = 0.32f)
        ) else listOf(
            Color(0xFF2DD4BF).copy(alpha = 0.34f),
            Color(0xFF38BDF8).copy(alpha = 0.36f),
            Color(0xFF60A5FA).copy(alpha = 0.32f),
            Color(0xFF34D399).copy(alpha = 0.28f),
            Color(0xFF38BDF8).copy(alpha = 0.30f)
        )
        BackdropTheme.EMERALD -> if (isDark) listOf(
            Color(0xFF10B981).copy(alpha = 0.34f),
            Color(0xFF14B8A6).copy(alpha = 0.32f),
            Color(0xFF059669).copy(alpha = 0.30f),
            Color(0xFF84CC16).copy(alpha = 0.20f),
            Color(0xFF06B6D4).copy(alpha = 0.26f)
        ) else listOf(
            Color(0xFF34D399).copy(alpha = 0.36f),
            Color(0xFF2DD4BF).copy(alpha = 0.32f),
            Color(0xFFA3E635).copy(alpha = 0.26f),
            Color(0xFF6EE7B7).copy(alpha = 0.34f),
            Color(0xFF38BDF8).copy(alpha = 0.26f)
        )
        BackdropTheme.MONOCHROME -> if (isDark) listOf(
            Color(0xFFCBD5E1).copy(alpha = 0.16f),
            Color(0xFF94A3B8).copy(alpha = 0.18f),
            Color(0xFF64748B).copy(alpha = 0.16f),
            Color(0xFFE2E8F0).copy(alpha = 0.12f),
            Color(0xFF94A3B8).copy(alpha = 0.15f)
        ) else listOf(
            Color(0xFF94A3B8).copy(alpha = 0.22f),
            Color(0xFFCBD5E1).copy(alpha = 0.30f),
            Color(0xFF64748B).copy(alpha = 0.16f),
            Color(0xFF94A3B8).copy(alpha = 0.20f),
            Color(0xFFCBD5E1).copy(alpha = 0.26f)
        )
    }
    val orb1 = orbs[0]
    val orb2 = orbs[1]
    val orb3 = orbs[2]
    val orb4 = orbs[3]
    val orb5 = orbs[4]
    val dotColor = if (isDark) Color.White.copy(alpha = 0.075f) else Color(0xFF0F172A).copy(alpha = 0.075f)

    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height

                    val baseWash = Brush.verticalGradient(
                        colors = listOf(baseTop, baseMid, baseBot),
                        startY = 0f,
                        endY = h
                    )

                    val c1 = Offset(w * 0.14f, h * 0.07f)
                    val r1 = (w * 0.88f).coerceAtLeast(1f)
                    val b1 = Brush.radialGradient(listOf(orb1, orb1.copy(alpha = orb1.alpha * 0.32f), Color.Transparent), c1, r1)

                    val c2 = Offset(w * 0.86f, h * 0.14f)
                    val r2 = (w * 0.90f).coerceAtLeast(1f)
                    val b2 = Brush.radialGradient(listOf(orb2, orb2.copy(alpha = orb2.alpha * 0.32f), Color.Transparent), c2, r2)

                    val c3 = Offset(w * 0.56f, h * 0.48f)
                    val r3 = (w * 0.96f).coerceAtLeast(1f)
                    val b3 = Brush.radialGradient(listOf(orb3, orb3.copy(alpha = orb3.alpha * 0.30f), Color.Transparent), c3, r3)

                    val c4 = Offset(w * 0.18f, h * 0.82f)
                    val r4 = (w * 0.86f).coerceAtLeast(1f)
                    val b4 = Brush.radialGradient(listOf(orb4, orb4.copy(alpha = orb4.alpha * 0.28f), Color.Transparent), c4, r4)

                    val c5 = Offset(w * 0.84f, h * 0.88f)
                    val r5 = (w * 0.88f).coerceAtLeast(1f)
                    val b5 = Brush.radialGradient(listOf(orb5, orb5.copy(alpha = orb5.alpha * 0.28f), Color.Transparent), c5, r5)

                    val spacingPx = 22.dp.toPx().coerceAtLeast(12f)
                    val dotSizePx = 1.4.dp.toPx().coerceAtLeast(1.5f)
                    val cols = (w / spacingPx).toInt()
                    val rows = (h / spacingPx).toInt()
                    val points = ArrayList<Offset>((cols + 1) * (rows + 1))
                    var y = spacingPx * 0.5f
                    while (y < h) {
                        var x = spacingPx * 0.5f
                        while (x < w) {
                            points.add(Offset(x, y))
                            x += spacingPx
                        }
                        y += spacingPx
                    }

                    onDrawBehind {
                        drawRect(brush = baseWash)
                        drawCircle(brush = b1, center = c1, radius = r1)
                        drawCircle(brush = b2, center = c2, radius = r2)
                        drawCircle(brush = b3, center = c3, radius = r3)
                        drawCircle(brush = b4, center = c4, radius = r4)
                        drawCircle(brush = b5, center = c5, radius = r5)
                        if (points.isNotEmpty()) {
                            drawPoints(
                                points = points,
                                pointMode = PointMode.Points,
                                color = dotColor,
                                strokeWidth = dotSizePx,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
        )
        content()
    }
}

@Composable
fun LiquidBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    LiquidGlassBackdrop(modifier = modifier, content = content)

// ------------------------------------------------------------------ Zero-Blur Crystal Clear Floating Chrome & Docks

/**
 * Applies Zero-Blur Crystal Clear Liquid Glass to floating headers, bottom dock, and composer:
 * - ZERO blur (`0dp`), ZERO dark opaque fill, ZERO colored tint
 * - Pure colorless transparent vertical glass sheen + crisp diagonal specular border + top highlight arc
 */
@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape = RoundedCornerShape(30.dp),
    hazeState: HazeState? = LocalHazeState.current,
    blurRadius: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    tintColor: Color = Glass.NavFill,
    strongBorder: Boolean = false
): Modifier {
    val isDark = Glass.IsDark
    val isGlass = Glass.IsGlass
    if (!isGlass) {
        return this
            .clip(shape)
            .background(tintColor)
            .border(1.dp, Glass.Stroke, shape)
    }
    val chromeFill = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.085f), Color.White.copy(alpha = 0.015f))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.10f))
            )
        }
    }
    val borderBrush = diagonalGlassBorder(isDark = isDark, strong = strongBorder)
    return this
        .clip(shape)
        .background(chromeFill)
        .topGlassSpecularHighlight(isDark = isDark, strong = strongBorder)
        .border(1.dp, borderBrush, shape)
}

/** Zero-Blur Crystal Clear floating top header (pure colorless glass over colorful aurora). */
@Composable
fun LiquidGlassTopHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHazeState.current,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier
            .fillMaxWidth()
            .liquidGlassChrome(
                shape = RoundedCornerShape(24.dp),
                hazeState = hazeState,
                strongBorder = false
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Glass.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Glass.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
    }
}

/**
 * Spring-animated Zero-Blur Crystal Clear segmented bar with bright transparent iPhone glass lens
 * (NEVER darkened or black) and instant tap haptic feedback.
 */
@Composable
fun <T> GlassSegmentedBar(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    icon: (T) -> ImageVector,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHazeState.current
) {
    val shape = RoundedCornerShape(24.dp)
    val pillShape = RoundedCornerShape(20.dp)
    val isDark = Glass.IsDark
    val isGlass = Glass.IsGlass
    val haptics = LocalHapticFeedback.current
    val selectedIndex = items.indexOf(selected).coerceAtLeast(0)

    val pillFill = clearLiquidLensBrush(isDark = isDark)
    val pillBorder = diagonalGlassBorder(isDark = isDark, strong = true)

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .liquidGlassChrome(shape = shape, hazeState = hazeState)
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.76f, stiffness = 420f),
            label = "segmentSlide"
        )

        Box(Modifier.fillMaxWidth().height(40.dp)) {
            Box(
                Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .background(pillFill)
                    .topGlassSpecularHighlight(isDark = isDark, strong = true, enabled = isGlass)
                    .border(1.dp, pillBorder, pillShape)
            )

            Row(Modifier.fillMaxSize()) {
                items.forEach { item ->
                    val isSelected = item == selected
                    val selectedTint = if (isGlass) Glass.TextPrimary else Glass.Cyan
                    val interaction = remember { MutableInteractionSource() }
                    Row(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .clickable(interactionSource = interaction, indication = null) {
                                if (!isSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(item)
                                }
                            }
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon(item),
                            null,
                            tint = if (isSelected) selectedTint else Glass.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            label(item),
                            color = if (isSelected) selectedTint else Glass.TextSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Zero-Blur Pure Colorless Clear Glass Content Cards

/**
 * Pure Colorless Zero-Blur Crystal Clear Liquid Glass Card:
 * - Zero blur (`0dp`), zero colored tint fills — ONLY the aurora background behind carries color.
 * - Crisp diagonal specular rim + subtle top specular reflection highlight.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    accent: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val isDark = Glass.IsDark
    val isGlass = Glass.IsGlass
    val surfaceModifier = if (!isGlass) {
        val borderColor = if (accent != null && accent != Glass.TextPrimary) {
            accent.copy(alpha = if (isDark) 0.45f else 0.35f)
        } else {
            Glass.Stroke
        }
        modifier
            .clip(shape)
            .background(Glass.CardFill)
            .border(1.dp, borderColor, shape)
    } else {
        val glassFill = clearGlassFillBrush(isDark = isDark)
        val borderBrush = diagonalGlassBorder(isDark = isDark, strong = accent != null)
        modifier
            .clip(shape)
            .background(glassFill)
            .topGlassSpecularHighlight(isDark = isDark, strong = accent != null)
            .border(1.dp, borderBrush, shape)
    }

    val interactiveModifier = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) 0.982f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
            label = "press"
        )
        Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(surfaceModifier)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        surfaceModifier
    }

    Column(interactiveModifier.padding(contentPadding), content = content)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    accent: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) = LiquidGlassCard(
    modifier = modifier,
    onClick = onClick,
    accent = accent,
    contentPadding = contentPadding,
    content = content
)
