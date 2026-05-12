package com.example.app_de_ejercicios.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.app_de_ejercicios.data.ColorThemePreference
import com.example.app_de_ejercicios.data.ThemePreference

private val EthosLightScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = Outline,
    outlineVariant = OutlineVariant,
)

private val EthosDarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

@Composable
fun EthosTheme(
    themePreference: ThemePreference = ThemePreference.LIGHT,
    colorThemePreference: ColorThemePreference = ColorThemePreference.GREEN,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val ethosScheme = ethosColorScheme(useDarkTheme, colorThemePreference)
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && useDarkTheme -> dynamicDarkColorScheme(context).withEthosMaterial(useDarkTheme, ethosScheme)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context).withEthosMaterial(useDarkTheme, ethosScheme)
        else -> ethosScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = scheme.background.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = Color.Transparent.toArgb()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !useDarkTheme
                isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

private fun ethosColorScheme(useDarkTheme: Boolean, colorThemePreference: ColorThemePreference): ColorScheme {
    val base = if (useDarkTheme) EthosDarkScheme else EthosLightScheme
    return when (colorThemePreference) {
        ColorThemePreference.GREEN -> base
        ColorThemePreference.VIOLET_ORANGE -> base.copy(
            primary = if (useDarkTheme) Color(0xFFA9A4FF) else EthosAccentViolet,
            onPrimary = if (useDarkTheme) Color(0xFF17142B) else Color.White,
            primaryContainer = if (useDarkTheme) Color(0xFF302C61) else Color(0xFFE6E2FF),
            onPrimaryContainer = if (useDarkTheme) Color(0xFFE6E2FF) else Color(0xFF332E75),
            secondary = EthosAccentOrange,
            onSecondary = if (useDarkTheme) Color(0xFF2B0B00) else Color.White,
            secondaryContainer = if (useDarkTheme) Color(0xFF4D2412) else Color(0xFFFFDBCC),
            onSecondaryContainer = if (useDarkTheme) Color(0xFFFFDBCC) else Color(0xFF4D2412),
        )
        ColorThemePreference.RED_BLUE -> base.copy(
            primary = if (useDarkTheme) Color(0xFFFF8FA3) else Color(0xFFC62845),
            onPrimary = if (useDarkTheme) Color(0xFF3E0011) else Color.White,
            primaryContainer = if (useDarkTheme) Color(0xFF6F1D31) else Color(0xFFFFD9DF),
            onPrimaryContainer = if (useDarkTheme) Color(0xFFFFD9DF) else Color(0xFF690016),
            secondary = if (useDarkTheme) Color(0xFF8AC5FF) else Color(0xFF236AAE),
            onSecondary = if (useDarkTheme) Color(0xFF003354) else Color.White,
            secondaryContainer = if (useDarkTheme) Color(0xFF183B56) else Color(0xFFD6E9FF),
            onSecondaryContainer = if (useDarkTheme) Color(0xFFD6E9FF) else Color(0xFF003354),
            tertiary = if (useDarkTheme) Color(0xFF6DD6FF) else Color(0xFF0076A8),
            onTertiary = if (useDarkTheme) Color(0xFF003548) else Color.White,
            tertiaryContainer = if (useDarkTheme) Color(0xFF15445A) else Color(0xFFC7EDFF),
            onTertiaryContainer = if (useDarkTheme) Color(0xFFC7EDFF) else Color(0xFF003548),
        )
    }
}

private fun ColorScheme.withEthosMaterial(useDarkTheme: Boolean, base: ColorScheme): ColorScheme {
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = if (useDarkTheme) base.outline else outline.copy(alpha = 0.38f),
        outlineVariant = base.outlineVariant,
    )
}
