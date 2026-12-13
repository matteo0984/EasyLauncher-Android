package com.easylauncher.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

var easyDarkTheme by mutableStateOf(true)

val EasyBg: Color
    get() = if (easyDarkTheme) Color(0xFF10131A) else Color(0xFFF2F4F8)

val EasySurface: Color
    get() = if (easyDarkTheme) Color(0xFF191E29) else Color(0xFFFFFFFF)

val EasySurfaceVariant: Color
    get() = if (easyDarkTheme) Color(0xFF232A3A) else Color(0xFFE6EAF2)

val EasyHeaderBg: Color
    get() = if (easyDarkTheme) Color(0xFF141822) else Color(0xFFE8ECF4)

val EasyAccent = Color(0xFFF58A1F)

val EasyTextPrimary: Color
    get() = if (easyDarkTheme) Color(0xFFEEF1F7) else Color(0xFF141822)

val EasyTextSecondary: Color
    get() = if (easyDarkTheme) Color(0xFFB5BFD4) else Color(0xFF535D73)

private val EasyDarkScheme = darkColorScheme(
    primary = EasyAccent,
    onPrimary = Color(0xFF10131A),
    primaryContainer = Color(0xFF3A2714),
    onPrimaryContainer = EasyAccent,
    secondary = Color(0xFF6BA4FF),
    background = Color(0xFF10131A),
    onBackground = Color(0xFFEEF1F7),
    surface = Color(0xFF191E29),
    onSurface = Color(0xFFEEF1F7),
    surfaceVariant = Color(0xFF232A3A),
    onSurfaceVariant = Color(0xFFB5BFD4),
)

private val EasyLightScheme = lightColorScheme(
    primary = EasyAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5CC),
    onPrimaryContainer = Color(0xFF6B3700),
    secondary = Color(0xFF2D66B8),
    background = Color(0xFFF2F4F8),
    onBackground = Color(0xFF141822),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141822),
    surfaceVariant = Color(0xFFE6EAF2),
    onSurfaceVariant = Color(0xFF535D73),
)

@Composable
fun EasyLauncherTheme(
    darkTheme: Boolean = easyDarkTheme,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EasyDarkScheme else EasyLightScheme,
        typography = Typography,
        content = content
    )
}
