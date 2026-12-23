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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mediaforge.studio.ui.theme.Glass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

/**
 * Native GPU RenderEffect frosted glass blur is available on Android 12+ (API 31+).
 * Earlier Android versions (API 26–30) automatically fall back to a lightweight translucent
 * monochrome surface without expensive CPU blur passes.
 */
fun supportsNativeLiquidGlassBlur(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
    sdkInt >= Build.VERSION_CODES.S

/** Primary Haze state carrying ambient backdrop + scrolling content for floating navigation chrome only (API 31+). */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/** Retained for compatibility; static content cards intentionally avoid backdrop blur overdraw. */
val LocalBackdropHazeState = compositionLocalOf<HazeState?> { null }

@Composable
fun plainGlassSheetColor(isDark: Boolean = Glass.IsDark): Color =
    if (isDark) Color(0xE011192B) else Color(0xECF4F8FD)

@Composable
fun plainGlassBorderColor(isDark: Boolean = Glass.IsDark, strong: Boolean = false): Color =
    if (isDark) Color.White.copy(alpha = if (strong) 0.34f else 0.22f)
    else Color(0xFF0F172A).copy(alpha = if (strong) 0.14f else 0.10f)

/**
 * Liquid Glass 2.0 Clear Translucent vertical sheen fill:
 * Dark Mode: `0.068f` white top -> `0.022f` white bottom over Obsidian Aurora canvas.
 * Light Mode: `0.78f` white top -> `0.48f` white bottom floating over Daylight Glass Atelier.
 */
@Composable
fun clearGlassFillBrush(isDark: Boolean = Glass.IsDark): Brush = remember(isDark) {
    if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.068f),
                Color.White.copy(alpha = 0.022f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.78f),
                Color.White.copy(alpha = 0.48f)
            )
        )
    }
}

/**
 * Diagonal Specular Rim Highlight (`1.dp` border):
 * Dark Mode: crisp white top-left highlight (`0.34f`) fading to subtle `0.07f` bottom-right.
 * Light Mode: luminous pure-white top-left highlight (`0.96f`) blending into crisp slate hairline (`0.12f`) bottom-right.
 */
@Composable
fun diagonalGlassBorder(isDark: Boolean = Glass.IsDark, strong: Boolean = false): Brush =
    remember(isDark, strong) {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (strong) 0.40f else 0.32f),
                    Color.White.copy(alpha = if (strong) 0.18f else 0.14f),
                    Color.White.copy(alpha = 0.06f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (strong) 0.98f else 0.94f),
                    Color(0xFF0F172A).copy(alpha = if (strong) 0.12f else 0.09f),
                    Color(0xFF0F172A).copy(alpha = if (strong) 0.16f else 0.11f)
                )
            )
        }
    }

// ------------------------------------------------------------------ Obsidian Aurora & Daylight Glass Atelier Backdrop

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    backdropHaze: HazeState? = LocalBackdropHazeState.current,
    chromeHaze: HazeState? = LocalHazeState.current,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = Glass.IsDark
    val activeChromeHaze = if (supportsNativeLiquidGlassBlur()) chromeHaze else null

    val baseTop = if (isDark) Color(0xFF0E1629) else Color(0xFFF8FBFF)
    val baseMid = if (isDark) Color(0xFF0B111E) else Color(0xFFF3F7FC)
    val baseBot = if (isDark) Color(0xFF090E18) else Color(0xFFEBF1F8)

    // Restrained Stitch Liquid Glass 2.0 ambient blooms anchored in corners & lower center.
    val orbPrimary = if (isDark) Color(0xFF06B6D4).copy(alpha = 0.22f) else Color(0xFF60A5FA).copy(alpha = 0.30f)
    val orbSecondary = if (isDark) Color(0xFF2563EB).copy(alpha = 0.24f) else Color(0xFF34D399).copy(alpha = 0.22f)
    val orbTertiary = if (isDark) Color(0xFF6366F1).copy(alpha = 0.18f) else Color(0xFFA78BFA).copy(alpha = 0.24f)
    val beamPrimary = if (isDark) Color.White.copy(alpha = 0.045f) else Color.White.copy(alpha = 0.42f)
    val beamTint = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.04f) else Color(0xFF93C5FD).copy(alpha = 0.12f)
    val dotColor = if (isDark) Color.White.copy(alpha = 0.055f) else Color(0xFF0F172A).copy(alpha = 0.055f)

    // Static GPU-cached architectural canvas (zero per-frame invalidation, 60/120fps locked).
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .let { if (activeChromeHaze != null) it.hazeSource(activeChromeHaze, zIndex = 0f) else it }
                .drawWithCache {
                    val w = size.width
                    val h = size.height

                    val baseWash = Brush.verticalGradient(
                        colors = listOf(baseTop, baseMid, baseBot),
                        startY = 0f,
                        endY = h
                    )

                    val centerPrimary = Offset(w * 0.12f, h * 0.09f)
                    val radiusPrimary = (w * 0.88f).coerceAtLeast(1f)
                    val brushPrimary = Brush.radialGradient(
                        colors = listOf(orbPrimary, orbPrimary.copy(alpha = orbPrimary.alpha * 0.34f), Color.Transparent),
                        center = centerPrimary,
                        radius = radiusPrimary
                    )

                    val centerSecondary = Offset(w * 0.88f, h * 0.22f)
                    val radiusSecondary = (w * 0.86f).coerceAtLeast(1f)
                    val brushSecondary = Brush.radialGradient(
                        colors = listOf(orbSecondary, orbSecondary.copy(alpha = orbSecondary.alpha * 0.30f), Color.Transparent),
                        center = centerSecondary,
                        radius = radiusSecondary
                    )

                    val centerTertiary = Offset(w * 0.48f, h * 0.86f)
                    val radiusTertiary = (w * 0.94f).coerceAtLeast(1f)
                    val brushTertiary = Brush.radialGradient(
                        colors = listOf(orbTertiary, orbTertiary.copy(alpha = orbTertiary.alpha * 0.28f), Color.Transparent),
                        center = centerTertiary,
                        radius = radiusTertiary
                    )

                    val diagonalBeam = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.36f to Color.Transparent,
                            0.48f to beamPrimary,
                            0.55f to beamTint,
                            0.67f to Color.Transparent,
                            1.00f to Color.Transparent
                        ),
                        start = Offset(0f, h * 0.08f),
                        end = Offset(w, h * 0.72f)
                    )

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
                        drawCircle(brush = brushPrimary, center = centerPrimary, radius = radiusPrimary)
                        drawCircle(brush = brushSecondary, center = centerSecondary, radius = radiusSecondary)
                        drawCircle(brush = brushTertiary, center = centerTertiary, radius = radiusTertiary)
                        drawRect(brush = diagonalBeam)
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

// ------------------------------------------------------------------ Liquid Glass 2.0 Chrome & Docks

/**
 * Applies clear frosted Liquid Glass 2.0 chrome to floating navigation bars & dialogs:
 * - Light `14.dp`–`18.dp` GPU RenderEffect Haze blur on Android 12+ (API 31+) with editorial slate/white tint
 * - Diagonal specular rim highlight
 * - Lightweight non-blur translucent fallback on Android 8–11 (API 26–30)
 */
@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape = RoundedCornerShape(28.dp),
    hazeState: HazeState? = LocalHazeState.current,
    blurRadius: Dp = 16.dp,
    shadowElevation: Dp = 12.dp,
    tintColor: Color = Glass.NavFill,
    strongBorder: Boolean = false
): Modifier {
    val isDark = Glass.IsDark
    val fallbackBg = Glass.Bg
    val fallbackSheet = plainGlassSheetColor(isDark = isDark)
    val glassFill = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(Color(0xD611192B), Color(0xC70B111E))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.86f), Color.White.copy(alpha = 0.68f))
            )
        }
    }
    val borderBrush = diagonalGlassBorder(isDark = isDark, strong = strongBorder)
    val activeHaze = if (supportsNativeLiquidGlassBlur()) hazeState else null

    val base = this
        .shadow(
            elevation = if (isDark) shadowElevation else (shadowElevation * 0.45f),
            shape = shape,
            ambientColor = Color.Black.copy(alpha = if (isDark) 0.36f else 0.08f),
            spotColor = Color.Black.copy(alpha = if (isDark) 0.36f else 0.07f)
        )
        .clip(shape)

    val frosted = if (activeHaze != null) {
        val hazeStyle = remember(fallbackBg, tintColor, blurRadius) {
            HazeStyle(
                backgroundColor = fallbackBg,
                tint = HazeTint(tintColor),
                blurRadius = blurRadius,
                noiseFactor = 0.018f
            )
        }
        base
            .hazeEffect(state = activeHaze, style = hazeStyle)
            .background(glassFill)
    } else {
        base
            .background(fallbackSheet)
            .background(glassFill)
    }
    return frosted.border(1.dp, borderBrush, shape)
}

/**
 * Floating frosted glass top header matching the Stitch Liquid Glass 2.0 specification.
 * Automatically accents a leading "DocPix" brand prefix in Precision Cyan while keeping a single
 * semantic text node for accessibility and UI tests.
 */
@Composable
fun LiquidGlassTopHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = LocalHazeState.current,
    trailing: @Composable (() -> Unit)? = null
) {
    val accentColor = Glass.Cyan
    val primaryText = Glass.TextPrimary
    val styledTitle = remember(title, accentColor, primaryText) {
        buildAnnotatedString {
            if (title.startsWith("DocPix")) {
                withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                    append("DocPix")
                }
                withStyle(SpanStyle(color = primaryText, fontWeight = FontWeight.Bold)) {
                    append(title.removePrefix("DocPix"))
                }
            } else {
                withStyle(SpanStyle(color = primaryText, fontWeight = FontWeight.Bold)) {
                    append(title)
                }
            }
        }
    }

    Row(
        modifier
            .fillMaxWidth()
            .liquidGlassChrome(
                shape = RoundedCornerShape(24.dp),
                hazeState = hazeState,
                blurRadius = 16.dp,
                shadowElevation = 8.dp
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = styledTitle,
                style = MaterialTheme.typography.titleLarge,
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

/** Spring-animated sliding liquid pill segmented bar with real frosted Haze blur. */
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
    val pillShape = RoundedCornerShape(18.dp)
    val isDark = Glass.IsDark
    val selectedIndex = items.indexOf(selected).coerceAtLeast(0)

    val pillFill = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.08f))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White, Color.White.copy(alpha = 0.94f))
            )
        }
    }
    val pillBorder = remember(isDark) {
        if (isDark) {
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.10f))
            )
        } else {
            Brush.linearGradient(
                listOf(Color(0xFF0F172A).copy(alpha = 0.08f), Color(0xFF0F172A).copy(alpha = 0.12f))
            )
        }
    }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .liquidGlassChrome(
                shape = shape,
                hazeState = hazeState,
                blurRadius = 14.dp,
                shadowElevation = 6.dp
            )
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
            label = "segmentSlide"
        )

        Box(Modifier.fillMaxWidth().height(40.dp)) {
            Box(
                Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .then(
                        if (!isDark) Modifier.shadow(3.dp, pillShape, ambientColor = Color.Black.copy(alpha = 0.08f))
                        else Modifier
                    )
                    .clip(pillShape)
                    .background(pillFill)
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
                            .clickable(interactionSource = interaction, indication = null) { onSelect(item) }
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon(item),
                            null,
                            tint = if (isSelected) Glass.Cyan else Glass.TextSecondary,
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

// ------------------------------------------------------------------ Clear Translucent Content Cards (Zero Blur Overdraw)

/**
 * Liquid Glass 2.0 translucent content card:
 * - Dark Mode: `0.068f -> 0.022f` white vertical sheen + diagonal specular rim.
 * - Light Mode: `0.78f -> 0.48f` white vertical sheen + luminous white-to-slate hairline border.
 * - Optional [accent] adds a restrained top-left radial glass glaze and subtle tinted rim for hero/spotlight cards.
 * Avoids GPU blur overdraw on scrolling content and only allocates press-scale state when clickable.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    accent: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val isDark = Glass.IsDark
    val glassFill = clearGlassFillBrush(isDark = isDark)
    val baseBorder = diagonalGlassBorder(isDark = isDark, strong = accent != null)
    val borderBrush = remember(isDark, accent, baseBorder) {
        if (accent == null) {
            baseBorder
        } else if (isDark) {
            Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.07f)
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.96f),
                    accent.copy(alpha = 0.24f),
                    Color(0xFF0F172A).copy(alpha = 0.11f)
                )
            )
        }
    }

    val surfaceModifier = modifier
        .clip(shape)
        .background(glassFill)
        .then(
            if (accent != null) {
                Modifier.drawWithCache {
                    val glaze = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isDark) 0.115f else 0.085f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.20f, 0f),
                        radius = (size.width * 0.78f).coerceAtLeast(1f)
                    )
                    onDrawBehind { drawRect(glaze) }
                }
            } else {
                Modifier
            }
        )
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
