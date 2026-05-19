package com.juan.lift.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

val LiftBackground = Color(0xFFF7F4EC)
val LiftSurface = Color(0xFFFFFCF6)
val LiftSurfaceSoft = Color(0xFFEDE9DF)
val LiftPrimary = Color(0xFF1FAA59)
val LiftPrimaryDark = Color(0xFF0F5A33)
val LiftPrimarySoft = Color(0xFF173A29)
val LiftTextPrimary = Color(0xFF15161A)
val LiftTextSecondary = Color(0xFF696C72)
val LiftMuted = Color(0xFFDCD8CF)
val LiftDividerSoft = Color(0xFFE6E1D7)
val LiftError = Color(0xFFBA1A1A)
val LiftErrorContainer = Color(0xFFFFDAD6)
val LiftOnError = Color(0xFFFFFFFF)
val LiftOnErrorContainer = Color(0xFF410002)

val LiftAccentGreen = Color(0xFF22C767)
val LiftAccentOrange = Color(0xFFFF6A2A)
val LiftAccentViolet = Color(0xFF5C56A5)
val LiftAccentBlue = Color(0xFF4EA3FF)
val LiftAccentMint = Color(0xFF6FB99A)

val LiftSage = Color(0xFF173A29)
val LiftSageDeep = Color(0xFF7BDCA0)
val LiftSand = Color(0xFF24241F)
val LiftAmber = Color(0xFF3F2F1B)
val LiftTerracotta = Color(0xFF452515)
val LiftTerracottaSoft = Color(0xFF36241E)
val LiftMineralBlue = Color(0xFF182D3D)
val LiftMineralBlueDeep = Color(0xFF236AAE)
val LiftOlive = Color(0xFF879C6C)
val LiftLavender = Color(0xFF282541)
val LiftLavenderDeep = Color(0xFF6B5C7D)
val LiftCoralSoft = Color(0xFF3A251F)
val LiftCalendarDot = Color(0xFF24252A)

val LiftDarkBackground = Color(0xFF000000)
val LiftDarkSurface = Color(0xFF15161A)
val LiftDarkSurfaceAlt = Color(0xFF18191D)
val LiftDarkSurfaceSoft = Color(0xFF202126)
val LiftDarkPrimary = LiftAccentGreen
val LiftDarkPrimaryContainer = Color(0xFF17472C)
val LiftDarkTextPrimary = Color(0xFFF7F7F8)
val LiftDarkTextSecondary = Color(0xFFA0A0A7)
val LiftDarkMuted = Color(0xFF2B2C31)
val LiftDarkDividerSoft = Color(0xFF26272C)
val LiftHealthOrange = LiftAccentOrange

// Map to Material Scheme equivalent
val Primary = LiftPrimary
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFDDF4E6)
val OnPrimaryContainer = LiftPrimaryDark
val Secondary = LiftTextSecondary
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = LiftSurfaceSoft
val OnSecondaryContainer = LiftTextPrimary
val Tertiary = LiftAccentBlue
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFFBCEBEF)
val OnTertiaryContainer = Color(0xFF002022)
val Error = LiftError
val OnError = LiftOnError
val ErrorContainer = LiftErrorContainer
val OnErrorContainer = LiftOnErrorContainer
val Background = LiftBackground
val OnBackground = LiftTextPrimary
val Surface = LiftSurface
val OnSurface = LiftTextPrimary
val SurfaceVariant = LiftSurfaceSoft
val OnSurfaceVariant = LiftTextSecondary
val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFFBFCF8)
val SurfaceContainer = Color(0xFFF2F5ED)
val SurfaceContainerHigh = Color(0xFFE7ECE3)
val SurfaceContainerHighest = Color(0xFFDDE5D8)
val Outline = LiftDividerSoft
val OutlineVariant = LiftMuted

val DarkPrimary = LiftDarkPrimary
val DarkOnPrimary = Color(0xFFFFFFFF)
val DarkPrimaryContainer = LiftDarkPrimaryContainer
val DarkOnPrimaryContainer = Color(0xFFDCEFD5)
val DarkSecondary = LiftAccentMint
val DarkOnSecondary = Color(0xFF083727)
val DarkSecondaryContainer = Color(0xFF20362D)
val DarkOnSecondaryContainer = Color(0xFFD8F0E2)
val DarkTertiary = LiftAccentBlue
val DarkOnTertiary = Color(0xFF0D3337)
val DarkTertiaryContainer = Color(0xFF244B50)
val DarkOnTertiaryContainer = Color(0xFFC3EBEF)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = LiftDarkBackground
val DarkOnBackground = LiftDarkTextPrimary
val DarkSurface = LiftDarkSurface
val DarkOnSurface = LiftDarkTextPrimary
val DarkSurfaceVariant = LiftDarkSurfaceSoft
val DarkOnSurfaceVariant = LiftDarkTextSecondary
val DarkSurfaceContainerLowest = Color(0xFF000000)
val DarkSurfaceContainerLow = LiftDarkSurface
val DarkSurfaceContainer = LiftDarkSurfaceAlt
val DarkSurfaceContainerHigh = LiftDarkSurfaceSoft
val DarkSurfaceContainerHighest = Color(0xFF28292F)
val DarkOutline = LiftDarkDividerSoft
val DarkOutlineVariant = LiftDarkMuted

// Extra Semantics
val PainColor = LiftError
val SkippedColor = LiftTextSecondary
val DoneColor = LiftAccentGreen
val StreakGold = Color(0xFFF5B041)

@Composable
fun liftIsDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.35f

@Composable
fun liftTintedSurface(accent: Color, darkAlpha: Float = 0.16f, lightAlpha: Float = 0.1f): Color {
    val base = MaterialTheme.colorScheme.surfaceContainerLow
    val alpha = if (liftIsDark()) darkAlpha else lightAlpha
    return accent.copy(alpha = alpha).compositeOver(base)
}

@Composable
fun liftBlueSurface(): Color {
    return if (liftIsDark()) {
        Color.White.copy(alpha = 0.055f).compositeOver(MaterialTheme.colorScheme.surfaceContainerLow)
    } else {
        Color.Black.copy(alpha = 0.035f).compositeOver(MaterialTheme.colorScheme.surfaceContainerLow)
    }
}

@Composable
fun liftSoftSurface(): Color {
    return if (liftIsDark()) liftBlueSurface() else MaterialTheme.colorScheme.surfaceContainerLow
}
