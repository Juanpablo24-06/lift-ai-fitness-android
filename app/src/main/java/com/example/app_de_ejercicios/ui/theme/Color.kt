package com.example.app_de_ejercicios.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

val EthosBackground = Color(0xFFF7F4EC)
val EthosSurface = Color(0xFFFFFCF6)
val EthosSurfaceSoft = Color(0xFFEDE9DF)
val EthosPrimary = Color(0xFF1FAA59)
val EthosPrimaryDark = Color(0xFF0F5A33)
val EthosPrimarySoft = Color(0xFF173A29)
val EthosTextPrimary = Color(0xFF15161A)
val EthosTextSecondary = Color(0xFF696C72)
val EthosMuted = Color(0xFFDCD8CF)
val EthosDividerSoft = Color(0xFFE6E1D7)
val EthosError = Color(0xFFBA1A1A)
val EthosErrorContainer = Color(0xFFFFDAD6)
val EthosOnError = Color(0xFFFFFFFF)
val EthosOnErrorContainer = Color(0xFF410002)

val EthosAccentGreen = Color(0xFF22C767)
val EthosAccentOrange = Color(0xFFFF6A2A)
val EthosAccentViolet = Color(0xFF5C56A5)
val EthosAccentBlue = Color(0xFF4EA3FF)
val EthosAccentMint = Color(0xFF6FB99A)

val EthosSage = Color(0xFF173A29)
val EthosSageDeep = Color(0xFF7BDCA0)
val EthosSand = Color(0xFF24241F)
val EthosAmber = Color(0xFF3F2F1B)
val EthosTerracotta = Color(0xFF452515)
val EthosTerracottaSoft = Color(0xFF36241E)
val EthosMineralBlue = Color(0xFF182D3D)
val EthosMineralBlueDeep = Color(0xFF236AAE)
val EthosOlive = Color(0xFF879C6C)
val EthosLavender = Color(0xFF282541)
val EthosLavenderDeep = Color(0xFF6B5C7D)
val EthosCoralSoft = Color(0xFF3A251F)
val EthosCalendarDot = Color(0xFF24252A)

val EthosDarkBackground = Color(0xFF000000)
val EthosDarkSurface = Color(0xFF15161A)
val EthosDarkSurfaceAlt = Color(0xFF18191D)
val EthosDarkSurfaceSoft = Color(0xFF202126)
val EthosDarkPrimary = EthosAccentGreen
val EthosDarkPrimaryContainer = Color(0xFF17472C)
val EthosDarkTextPrimary = Color(0xFFF7F7F8)
val EthosDarkTextSecondary = Color(0xFFA0A0A7)
val EthosDarkMuted = Color(0xFF2B2C31)
val EthosDarkDividerSoft = Color(0xFF26272C)
val EthosHealthOrange = EthosAccentOrange

// Map to Material Scheme equivalent
val Primary = EthosPrimary
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFDDF4E6)
val OnPrimaryContainer = EthosPrimaryDark
val Secondary = EthosTextSecondary
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = EthosSurfaceSoft
val OnSecondaryContainer = EthosTextPrimary
val Tertiary = EthosAccentBlue
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFFBCEBEF)
val OnTertiaryContainer = Color(0xFF002022)
val Error = EthosError
val OnError = EthosOnError
val ErrorContainer = EthosErrorContainer
val OnErrorContainer = EthosOnErrorContainer
val Background = EthosBackground
val OnBackground = EthosTextPrimary
val Surface = EthosSurface
val OnSurface = EthosTextPrimary
val SurfaceVariant = EthosSurfaceSoft
val OnSurfaceVariant = EthosTextSecondary
val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFFBFCF8)
val SurfaceContainer = Color(0xFFF2F5ED)
val SurfaceContainerHigh = Color(0xFFE7ECE3)
val SurfaceContainerHighest = Color(0xFFDDE5D8)
val Outline = EthosDividerSoft
val OutlineVariant = EthosMuted

val DarkPrimary = EthosDarkPrimary
val DarkOnPrimary = Color(0xFFFFFFFF)
val DarkPrimaryContainer = EthosDarkPrimaryContainer
val DarkOnPrimaryContainer = Color(0xFFDCEFD5)
val DarkSecondary = EthosHealthOrange
val DarkOnSecondary = Color(0xFF2B0B00)
val DarkSecondaryContainer = Color(0xFF4D2412)
val DarkOnSecondaryContainer = Color(0xFFFFDBCC)
val DarkTertiary = EthosAccentBlue
val DarkOnTertiary = Color(0xFF0D3337)
val DarkTertiaryContainer = Color(0xFF244B50)
val DarkOnTertiaryContainer = Color(0xFFC3EBEF)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = EthosDarkBackground
val DarkOnBackground = EthosDarkTextPrimary
val DarkSurface = EthosDarkSurface
val DarkOnSurface = EthosDarkTextPrimary
val DarkSurfaceVariant = EthosDarkSurfaceSoft
val DarkOnSurfaceVariant = EthosDarkTextSecondary
val DarkSurfaceContainerLowest = Color(0xFF000000)
val DarkSurfaceContainerLow = EthosDarkSurface
val DarkSurfaceContainer = EthosDarkSurfaceAlt
val DarkSurfaceContainerHigh = EthosDarkSurfaceSoft
val DarkSurfaceContainerHighest = Color(0xFF28292F)
val DarkOutline = EthosDarkDividerSoft
val DarkOutlineVariant = EthosDarkMuted

// Extra Semantics
val PainColor = EthosError
val SkippedColor = EthosTextSecondary
val DoneColor = EthosAccentGreen
val StreakGold = Color(0xFFF5B041)

@Composable
fun ethosIsDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.35f

@Composable
fun ethosTintedSurface(accent: Color, darkAlpha: Float = 0.16f, lightAlpha: Float = 0.1f): Color {
    val base = MaterialTheme.colorScheme.surfaceContainerLow
    val alpha = if (ethosIsDark()) darkAlpha else lightAlpha
    return accent.copy(alpha = alpha).compositeOver(base)
}

@Composable
fun ethosBlueSurface(): Color {
    return if (ethosIsDark()) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surfaceContainerLow)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surfaceContainer)
    }
}

@Composable
fun ethosSoftSurface(): Color {
    return if (ethosIsDark()) ethosBlueSurface() else MaterialTheme.colorScheme.surfaceContainerLow
}
