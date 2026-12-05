package io.klob.imperium.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import io.klob.imperium.R
import io.klob.imperium.settings.ThemeMode

val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
)

@Immutable
data class KlobColors(
    val isDark: Boolean,
    val isRainbow: Boolean = false,
    val surface: Color,
    val surfaceElevated: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val hover: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentBorder: Color,
    val brandGreen: Color,
    val onBrandGreen: Color,
    val error: Color,
    val errorSoft: Color,
    val warning: Color,
    val warningSoft: Color,
)

private val LightKlobColors = KlobColors(
    isDark = false,
    surface = Color(0xFFFAFAF8),
    surfaceElevated = Color(0xFFF3F3EF),
    text = Color(0xFF202020),
    muted = Color(0xFF686862),
    line = Color(0xFFDEDED7),
    hover = Color(0xFFF0F0EB),
    accent = Color(0xFF007500),
    accentSoft = Color(0xFFECF8E8),
    accentBorder = Color(0xFF8BBF82),
    brandGreen = Color(0xFF00FF00),
    onBrandGreen = Color(0xFF171717),
    error = Color(0xFFB42318),
    errorSoft = Color(0xFFFBECEB),
    warning = Color(0xFF9A5B00),
    warningSoft = Color(0xFFFBF2DD),
)

private val DarkKlobColors = KlobColors(
    isDark = true,
    surface = Color(0xFF171717),
    surfaceElevated = Color(0xFF1F1F1D),
    text = Color(0xFFEEEEEE),
    muted = Color(0xFFA5A5A0),
    line = Color(0xFF363634),
    hover = Color(0xFF222220),
    accent = Color(0xFF00FF00),
    accentSoft = Color(0xFF172B15),
    accentBorder = Color(0xFF3B6434),
    brandGreen = Color(0xFF00FF00),
    onBrandGreen = Color(0xFF171717),
    error = Color(0xFFFF6B6B),
    errorSoft = Color(0xFF2E1614),
    warning = Color(0xFFF0B429),
    warningSoft = Color(0xFF2B220C),
)

private val RainbowKlobColors = KlobColors(
    isDark = false,
    isRainbow = true,
    surface = Color(0xCCFFFFFF),
    surfaceElevated = Color(0xCCFFFFFF),
    text = Color(0xFF23142D),
    muted = Color(0xFF4A3550),
    line = Color(0x5223142D),
    hover = Color(0x94FFFFFF),
    accent = Color(0xFF005E18),
    accentSoft = Color(0xFFE2F4DF),
    accentBorder = Color(0xFF64866A),
    brandGreen = Color(0xFF00FF00),
    onBrandGreen = Color(0xFF171717),
    error = Color(0xFF8F1A12),
    errorSoft = Color(0xFFFCE9E7),
    warning = Color(0xFF6F4100),
    warningSoft = Color(0xFFFBF0D6),
)

val LocalKlobColors = staticCompositionLocalOf { DarkKlobColors }

private val ImperiumTypography = Typography(
    titleLarge = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    bodyLarge = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    bodySmall = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.6.sp),
    labelMedium = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = SpaceGrotesk, fontWeight = FontWeight.Medium, fontSize = 10.sp, letterSpacing = 0.5.sp),
)

@Composable
fun ImperiumTheme(
    themeMode: ThemeMode,
    rainbow: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val klob = when {
        rainbow -> RainbowKlobColors
        useDark -> DarkKlobColors
        else -> LightKlobColors
    }
    val materialColors = if (klob.isDark) {
        darkColorScheme(
            primary = klob.brandGreen,
            onPrimary = klob.onBrandGreen,
            background = klob.surface,
            onBackground = klob.text,
            surface = klob.surface,
            onSurface = klob.text,
            surfaceVariant = klob.surfaceElevated,
            onSurfaceVariant = klob.muted,
            outline = klob.line,
            error = klob.error,
            onError = klob.onBrandGreen,
            errorContainer = klob.errorSoft,
            onErrorContainer = klob.text,
        )
    } else {
        lightColorScheme(
            primary = klob.accent,
            onPrimary = Color(0xFFFAFAF8),
            background = klob.surface,
            onBackground = klob.text,
            surface = klob.surface,
            onSurface = klob.text,
            surfaceVariant = klob.surfaceElevated,
            onSurfaceVariant = klob.muted,
            outline = klob.line,
            error = klob.error,
            onError = Color(0xFFFAFAF8),
            errorContainer = klob.errorSoft,
            onErrorContainer = klob.text,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !klob.isDark
            controller.isAppearanceLightNavigationBars = !klob.isDark
        }
    }

    CompositionLocalProvider(LocalKlobColors provides klob) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = ImperiumTypography,
            content = content,
        )
    }
}
