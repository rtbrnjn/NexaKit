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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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

/** Clean translucent sheet background for dialogs & modal sheets (no blur, readable over any content). */
@Composable
fun plainGlassSheetColor(isDark: Boolean = Glass.IsDark): Color =
    if (isDark) Color(0xE80C1220) else Color(0xF0F2F7FD)

@Composable
fun plainGlassBorderColor(isDark: Boolean = Glass.IsDark, strong: Boolean = false): Color =
    if (isDark) Color.White.copy(alpha = if (strong) 0.56f else 0.30f)
    else Color.White.copy(alpha = if (strong) 0.98f else 0.86f)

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
 * Bright, transparent iPhone iOS 26 Clear Liquid Glass active lens fill (NEVER darkened or black!).
 */
@Composable
fun clearLiquidLensBrush(isDark: Boolean = Glass.IsDark, boosted: Boolean = false): Brush =
    remember(isDark, boosted) {
        val boost = if (boosted) 1.24f else 1f
        if (isDark) {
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

/**
 * Crisp diagonal specular glass rim (`1.dp` border):
 * Pure colorless white refraction catching light from top-left to bottom-right.
 */
@Composable
fun diagonalGlassBorder(isDark: Boolean = Glass.IsDark, strong: Boolean = false): Brush =
    remember(isDark, strong) {
        if (isDark) {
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

/** Draws a razor-crisp horizontal specular highlight along the top edge of a clear glass pane. */
fun Modifier.topGlassSpecularHighlight(isDark: Boolean, strong: Boolean = false): Modifier =
    this.drawWithCache {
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
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = Glass.IsDark

    val baseTop = if (isDark) Color(0xFF070B14) else Color(0xFFEAF2FB)
    val baseMid = if (isDark) Color(0xFF070B14) else Color(0xFFEAF2FB)
    val baseBot = if (isDark) Color(0xFF050810) else Color(0xFFE4EEF9)

    // Color lives EXCLUSIVELY in this vivid static aurora canvas so every colorless 0px-blur glass layer refracts it.
    val orb1 = if (isDark) Color(0xFF06B6D4).copy(alpha = 0.30f) else Color(0xFF38BDF8).copy(alpha = 0.36f)
    val orb2 = if (isDark) Color(0xFF2563EB).copy(alpha = 0.36f) else Color(0xFF34D399).copy(alpha = 0.30f)
    val orb3 = if (isDark) Color(0xFF7C3AED).copy(alpha = 0.28f) else Color(0xFFA78BFA).copy(alpha = 0.32f)
    val orb4 = if (isDark) Color(0xFF10B981).copy(alpha = 0.22f) else Color(0xFF38BDF8).copy(alpha = 0.30f)
    val orb5 = if (isDark) Color(0xFF2563EB).copy(alpha = 0.26f) else Color(0xFF818CF8).copy(alpha = 0.28f)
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
                    .topGlassSpecularHighlight(isDark = isDark, strong = true)
                    .border(1.dp, pillBorder, pillShape)
            )

            Row(Modifier.fillMaxSize()) {
                items.forEach { item ->
                    val isSelected = item == selected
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
                            tint = if (isSelected) Glass.TextPrimary else Glass.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            label(item),
                            color = if (isSelected) Glass.TextPrimary else Glass.TextSecondary,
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
    val glassFill = clearGlassFillBrush(isDark = isDark)
    val borderBrush = diagonalGlassBorder(isDark = isDark, strong = accent != null)

    val surfaceModifier = modifier
        .clip(shape)
        .background(glassFill)
        .topGlassSpecularHighlight(isDark = isDark, strong = accent != null)
        .border(1.dp, borderBrush, shape)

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
