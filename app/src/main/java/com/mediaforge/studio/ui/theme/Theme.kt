package com.mediaforge.studio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mediaforge.studio.data.ThemeMode
import com.mediaforge.studio.data.UiStyle

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val uiStyle: UiStyle = UiStyle.LIQUID_GLASS,
    val bg: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val cardFill: Color,
    val cardFillSubtle: Color,
    val navFill: Color,
    val stroke: Color,
    val cyan: Color,
    val emerald: Color,
    val indigo: Color,
    val amber: Color,
    val danger: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDim: Color
)

/** Zero-Blur Crystal Clear Liquid Glass — Dark Mode (Color lives ONLY in the aurora backdrop). */
val DarkGlassPalette = GlassPalette(
    isDark = true,
    bg = Color(0xFF070B14),
    surface = Color(0xFF0E1525),
    surfaceContainer = Color(0xFF141E33),
    cardFill = Color.White.copy(alpha = 0.065f),
    cardFillSubtle = Color.White.copy(alpha = 0.045f),
    navFill = Color.White.copy(alpha = 0.055f),
    stroke = Color.White.copy(alpha = 0.24f),
    cyan = Color(0xFF38BDF8),
    emerald = Color(0xFF34D399),
    indigo = Color(0xFF818CF8),
    amber = Color(0xFFFBBF24),
    danger = Color(0xFFFB7185),
    onAccent = Color(0xFF070B14),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFDCE6F2),
    textDim = Color(0xFFB4C3D6)
)

/** Zero-Blur Crystal Clear Liquid Glass — Light Mode (Color lives ONLY in the daylight aurora backdrop). */
val LightGlassPalette = GlassPalette(
    isDark = false,
    uiStyle = UiStyle.LIQUID_GLASS,
    bg = Color(0xFFEAF2FB),
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFE2ECF7),
    cardFill = Color.White.copy(alpha = 0.34f),
    cardFillSubtle = Color.White.copy(alpha = 0.22f),
    navFill = Color.White.copy(alpha = 0.28f),
    stroke = Color.White.copy(alpha = 0.86f),
    cyan = Color(0xFF1D4ED8),
    emerald = Color(0xFF047857),
    indigo = Color(0xFF4338CA),
    amber = Color(0xFFB45309),
    danger = Color(0xFFBE123C),
    onAccent = Color.White,
    textPrimary = Color(0xFF0B1324),
    textSecondary = Color(0xFF283548),
    textDim = Color(0xFF475569)
)

/** Non-Glass Theme 1: Crisp Material 3 Solid — Dark Mode. */
val DarkMaterialPalette = GlassPalette(
    isDark = true,
    uiStyle = UiStyle.MATERIAL_SOLID,
    bg = Color(0xFF0E131C),
    surface = Color(0xFF161D2B),
    surfaceContainer = Color(0xFF1F293B),
    cardFill = Color(0xFF171F2E),
    cardFillSubtle = Color(0xFF1F2A3D),
    navFill = Color(0xFF151C29),
    stroke = Color(0xFF2D3A52),
    cyan = Color(0xFF60A5FA),
    emerald = Color(0xFF34D399),
    indigo = Color(0xFF818CF8),
    amber = Color(0xFFFBBF24),
    danger = Color(0xFFFB7185),
    onAccent = Color(0xFF081226),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1),
    textDim = Color(0xFF94A3B8)
)

/** Non-Glass Theme 1: Crisp Material 3 Solid — Light Mode. */
val LightMaterialPalette = GlassPalette(
    isDark = false,
    uiStyle = UiStyle.MATERIAL_SOLID,
    bg = Color(0xFFF1F5FA),
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFE6EDF7),
    cardFill = Color(0xFFFFFFFF),
    cardFillSubtle = Color(0xFFEFF4FB),
    navFill = Color(0xFFFFFFFF),
    stroke = Color(0xFFD5DFEE),
    cyan = Color(0xFF2563EB),
    emerald = Color(0xFF059669),
    indigo = Color(0xFF4F46E5),
    amber = Color(0xFFD97706),
    danger = Color(0xFFE11D48),
    onAccent = Color.White,
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155),
    textDim = Color(0xFF64748B)
)

/** Non-Glass Theme 2: Warm Editorial Paper — Dark Mode. */
val DarkEditorialPalette = GlassPalette(
    isDark = true,
    uiStyle = UiStyle.EDITORIAL_PAPER,
    bg = Color(0xFF15120F),
    surface = Color(0xFF211C17),
    surfaceContainer = Color(0xFF2C251F),
    cardFill = Color(0xFF201B16),
    cardFillSubtle = Color(0xFF2B241E),
    navFill = Color(0xFF1E1915),
    stroke = Color(0xFF3F352B),
    cyan = Color(0xFFF59E0B),
    emerald = Color(0xFF4ADE80),
    indigo = Color(0xFFE879F9),
    amber = Color(0xFFFBBF24),
    danger = Color(0xFFF87171),
    onAccent = Color(0xFF1A1106),
    textPrimary = Color(0xFFF7F1E7),
    textSecondary = Color(0xFFD8CCBA),
    textDim = Color(0xFFA89984)
)

/** Non-Glass Theme 2: Warm Editorial Paper — Light Mode. */
val LightEditorialPalette = GlassPalette(
    isDark = false,
    uiStyle = UiStyle.EDITORIAL_PAPER,
    bg = Color(0xFFF5EFE4),
    surface = Color(0xFFFFFDF8),
    surfaceContainer = Color(0xFFECE3D3),
    cardFill = Color(0xFFFFFDF8),
    cardFillSubtle = Color(0xFFF2E9DA),
    navFill = Color(0xFFFFFDF8),
    stroke = Color(0xFFDCD0BC),
    cyan = Color(0xFFC2590A),
    emerald = Color(0xFF15803D),
    indigo = Color(0xFF7C3AED),
    amber = Color(0xFFB45309),
    danger = Color(0xFFDC2626),
    onAccent = Color.White,
    textPrimary = Color(0xFF1F1912),
    textSecondary = Color(0xFF4C4134),
    textDim = Color(0xFF7B6D5C)
)

fun paletteFor(dark: Boolean, uiStyle: UiStyle): GlassPalette = when (uiStyle) {
    UiStyle.LIQUID_GLASS -> if (dark) DarkGlassPalette else LightGlassPalette
    UiStyle.MATERIAL_SOLID -> if (dark) DarkMaterialPalette else LightMaterialPalette
    UiStyle.EDITORIAL_PAPER -> if (dark) DarkEditorialPalette else LightEditorialPalette
}

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }

/** Pure Colorless Crystal Clear Liquid Glass design tokens across Light & Dark themes. */
object Glass {
    val current: GlassPalette
        @Composable @ReadOnlyComposable get() = LocalGlassPalette.current

    val IsDark: Boolean @Composable @ReadOnlyComposable get() = current.isDark
    val Style: UiStyle @Composable @ReadOnlyComposable get() = current.uiStyle
    val IsGlass: Boolean @Composable @ReadOnlyComposable get() = current.uiStyle == UiStyle.LIQUID_GLASS
    val Bg: Color @Composable @ReadOnlyComposable get() = current.bg
    val Surface: Color @Composable @ReadOnlyComposable get() = current.surface
    val SurfaceContainer: Color @Composable @ReadOnlyComposable get() = current.surfaceContainer
    val CardFill: Color @Composable @ReadOnlyComposable get() = current.cardFill
    val CardFillSubtle: Color @Composable @ReadOnlyComposable get() = current.cardFillSubtle
    val NavFill: Color @Composable @ReadOnlyComposable get() = current.navFill
    val Stroke: Color @Composable @ReadOnlyComposable get() = current.stroke
    val Cyan: Color @Composable @ReadOnlyComposable get() = current.cyan
    val Emerald: Color @Composable @ReadOnlyComposable get() = current.emerald
    val Indigo: Color @Composable @ReadOnlyComposable get() = current.indigo
    val Amber: Color @Composable @ReadOnlyComposable get() = current.amber
    val Danger: Color @Composable @ReadOnlyComposable get() = current.danger
    val OnAccent: Color @Composable @ReadOnlyComposable get() = current.onAccent
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = current.textSecondary
    val TextDim: Color @Composable @ReadOnlyComposable get() = current.textDim

    /** Tabular monospaced telemetry style for storage savings and hero metrics. */
    val MonoLarge: TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    )

    /** Tabular monospaced technical style for file sizes, timestamps, page counts, and key masks. */
    val MonoSmall: TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    )
}

private val DarkScheme = darkColorScheme(
    primary = DarkGlassPalette.textPrimary,
    onPrimary = DarkGlassPalette.onAccent,
    secondary = DarkGlassPalette.emerald,
    onSecondary = DarkGlassPalette.onAccent,
    tertiary = DarkGlassPalette.indigo,
    background = DarkGlassPalette.bg,
    onBackground = DarkGlassPalette.textPrimary,
    surface = DarkGlassPalette.surface,
    onSurface = DarkGlassPalette.textPrimary,
    surfaceVariant = DarkGlassPalette.surfaceContainer,
    onSurfaceVariant = DarkGlassPalette.textSecondary,
    outline = DarkGlassPalette.stroke,
    error = DarkGlassPalette.danger
)

private val LightScheme = lightColorScheme(
    primary = LightGlassPalette.textPrimary,
    onPrimary = LightGlassPalette.onAccent,
    secondary = LightGlassPalette.emerald,
    onSecondary = LightGlassPalette.onAccent,
    tertiary = LightGlassPalette.indigo,
    background = LightGlassPalette.bg,
    onBackground = LightGlassPalette.textPrimary,
    surface = LightGlassPalette.surface,
    onSurface = LightGlassPalette.textPrimary,
    surfaceVariant = LightGlassPalette.surfaceContainer,
    onSurfaceVariant = LightGlassPalette.textSecondary,
    outline = LightGlassPalette.stroke,
    error = LightGlassPalette.danger
)

private val Type = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.6).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.45).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.15).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.85.sp
    )
)

private fun colorSchemeFor(palette: GlassPalette) = if (palette.isDark) {
    darkColorScheme(
        primary = if (palette.uiStyle == UiStyle.LIQUID_GLASS) palette.textPrimary else palette.cyan,
        onPrimary = palette.onAccent,
        secondary = palette.emerald,
        onSecondary = palette.onAccent,
        tertiary = palette.indigo,
        background = palette.bg,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceContainer,
        onSurfaceVariant = palette.textSecondary,
        outline = palette.stroke,
        error = palette.danger
    )
} else {
    lightColorScheme(
        primary = if (palette.uiStyle == UiStyle.LIQUID_GLASS) palette.textPrimary else palette.cyan,
        onPrimary = palette.onAccent,
        secondary = palette.emerald,
        onSecondary = palette.onAccent,
        tertiary = palette.indigo,
        background = palette.bg,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceContainer,
        onSurfaceVariant = palette.textSecondary,
        outline = palette.stroke,
        error = palette.danger
    )
}

@Composable
fun isThemeDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun MediaForgeTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    uiStyle: UiStyle = UiStyle.LIQUID_GLASS,
    content: @Composable () -> Unit
) {
    val dark = isThemeDark(themeMode)
    val palette = paletteFor(dark = dark, uiStyle = uiStyle)
    val scheme = colorSchemeFor(palette)
    CompositionLocalProvider(LocalGlassPalette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = Type, content = content)
    }
}
