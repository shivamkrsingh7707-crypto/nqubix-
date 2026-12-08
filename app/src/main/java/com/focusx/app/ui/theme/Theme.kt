package com.focusx.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.focusx.app.data.model.ThemeMode

@Immutable
data class FocusXExtendedColors(
    val background: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val dotColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val mint: Color,
    val yellow: Color,
    val cyan: Color,
    val coral: Color,
    val isDark: Boolean
)

val LocalFocusXColors = staticCompositionLocalOf {
    FocusXExtendedColors(
        background = CharcoalDeep,
        cardSurface = CharcoalSurface,
        cardElevated = CharcoalElevated,
        cardBorder = CharcoalBorder,
        dotColor = CharcoalDot,
        textPrimary = TextPrimaryDark,
        textSecondary = TextSecondaryDark,
        textMuted = TextMutedDark,
        mint = MintAccent,
        yellow = WarmYellow,
        cyan = CyanAccent,
        coral = CoralAccent,
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = MintAccent,
    onPrimary = CharcoalDeep,
    secondary = CyanAccent,
    onSecondary = CharcoalDeep,
    tertiary = WarmYellow,
    error = CoralAccent,
    background = CharcoalDeep,
    onBackground = TextPrimaryDark,
    surface = CharcoalSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = CharcoalBorder
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF16A34A),
    onPrimary = Color.White,
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    tertiary = Color(0xFFCA8A04),
    error = Color(0xFFE11D48),
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightElevated,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder
)

@Composable
fun FocusXTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val extendedColors = if (useDark) {
        FocusXExtendedColors(
            background = CharcoalDeep,
            cardSurface = CharcoalSurface,
            cardElevated = CharcoalElevated,
            cardBorder = CharcoalBorder,
            dotColor = CharcoalDot,
            textPrimary = TextPrimaryDark,
            textSecondary = TextSecondaryDark,
            textMuted = TextMutedDark,
            mint = MintAccent,
            yellow = WarmYellow,
            cyan = CyanAccent,
            coral = CoralAccent,
            isDark = true
        )
    } else {
        FocusXExtendedColors(
            background = LightBackground,
            cardSurface = LightSurface,
            cardElevated = LightElevated,
            cardBorder = LightBorder,
            dotColor = LightDot,
            textPrimary = TextPrimaryLight,
            textSecondary = TextSecondaryLight,
            textMuted = TextMutedLight,
            mint = Color(0xFF16A34A),
            yellow = Color(0xFFEAB308),
            cyan = Color(0xFF06B6D4),
            coral = Color(0xFFF43F5E),
            isDark = false
        )
    }

    CompositionLocalProvider(LocalFocusXColors provides extendedColors) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
            typography = FocusXTypography,
            content = content
        )
    }
}

object FocusXThemeColors {
    val current: FocusXExtendedColors
        @Composable get() = LocalFocusXColors.current
}
