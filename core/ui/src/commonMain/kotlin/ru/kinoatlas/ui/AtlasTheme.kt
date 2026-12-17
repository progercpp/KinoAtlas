package ru.kinoatlas.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Night = darkColorScheme(
    primary = Color(0xFFC0F36B),
    onPrimary = Color(0xFF172504),
    primaryContainer = Color(0xFF2D421B),
    onPrimaryContainer = Color(0xFFD8FF9D),
    secondary = Color(0xFFCAD6BB),
    onSecondary = Color(0xFF222B18),
    secondaryContainer = Color(0xFF324123),
    onSecondaryContainer = Color(0xFFD6F6A5),
    background = Color(0xFF101114),
    onBackground = Color(0xFFF6F6F8),
    surface = Color(0xFF191B20),
    surfaceContainer = Color(0xFF202228),
    surfaceContainerHigh = Color(0xFF292C33),
    onSurface = Color(0xFFF6F6F8),
    surfaceVariant = Color(0xFF292C33),
    onSurfaceVariant = Color(0xFFADB0BD),
    outline = Color(0xFF797D89),
    outlineVariant = Color(0xFF343740),
)

private val Day = lightColorScheme(
    primary = Color(0xFF436700),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8FAA3),
    onPrimaryContainer = Color(0xFF1F3900),
    secondary = Color(0xFF536248),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F4BF),
    onSecondaryContainer = Color(0xFF263B0B),
    background = Color(0xFFF6F7F9),
    onBackground = Color(0xFF16181B),
    surface = Color.White,
    surfaceContainer = Color(0xFFF0F1F4),
    surfaceContainerHigh = Color(0xFFE8E9ED),
    onSurface = Color(0xFF16181B),
    surfaceVariant = Color(0xFFE5E6EB),
    onSurfaceVariant = Color(0xFF5A5F69),
    outline = Color(0xFF777D88),
    outlineVariant = Color(0xFFDDDFE4),
)

private val AtlasTypography = Typography(
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineSmall = TextStyle(fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
)

@Composable
fun AtlasTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Night else Day,
        typography = AtlasTypography,
        content = content,
    )
}
