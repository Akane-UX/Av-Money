package com.akane.avmoney.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class AvColors(
    val isDark: Boolean,
    val base: Color,
    val radialTop: Color,
    val surface: Color,
    val surfaceHover: Color,
    val glassBg: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val pillAccentBg: Color,
    val pillAccentFg: Color,
    val inputBg: Color,
    val progressTrack: Color,
    val progressFill: Color,
    val warning: Color,
    val danger: Color,
    val success: Color
)

val DarkAvColors = AvColors(
    isDark = true,
    base = Color(0xFF000000),
    radialTop = Color(0x3827272A),
    surface = Color(0xFF0A0A0A),
    surfaceHover = Color(0xFF171717),
    glassBg = Color(0xCC0A0A0A),
    border = Color(0x16FFFFFF),
    borderStrong = Color(0xFF27272A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF71717A),
    pillAccentBg = Color(0xFFFFFFFF),
    pillAccentFg = Color(0xFF000000),
    inputBg = Color(0xFF0D0D0F),
    progressTrack = Color(0x14FFFFFF),
    progressFill = Color(0xFFFFFFFF),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    success = Color(0xFF10B981)
)

val LightAvColors = AvColors(
    isDark = false,
    base = Color(0xFFF8FAFC),
    radialTop = Color(0x66D4D4D8),
    surface = Color(0xFFFFFFFF),
    surfaceHover = Color(0xFFF1F5F9),
    glassBg = Color(0xE6FFFFFF),
    border = Color(0x14000000),
    borderStrong = Color(0xFFE2E8F0),
    textPrimary = Color(0xFF09090B),
    textSecondary = Color(0xFF52525B),
    textMuted = Color(0xFF71717A),
    pillAccentBg = Color(0xFF09090B),
    pillAccentFg = Color(0xFFFFFFFF),
    inputBg = Color(0xFFFFFFFF),
    progressTrack = Color(0x12000000),
    progressFill = Color(0xFF18181B),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626),
    success = Color(0xFF059669)
)

val LocalAvColors = staticCompositionLocalOf { DarkAvColors }

private val AvTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun AvMoneyTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val avColors = if (darkTheme) DarkAvColors else LightAvColors
    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = Color.White,
            onPrimary = Color.Black,
            background = avColors.base,
            surface = avColors.surface,
            onBackground = avColors.textPrimary,
            onSurface = avColors.textPrimary,
            outline = avColors.borderStrong
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF09090B),
            onPrimary = Color.White,
            background = avColors.base,
            surface = avColors.surface,
            onBackground = avColors.textPrimary,
            onSurface = avColors.textPrimary,
            outline = avColors.borderStrong
        )
    }

    CompositionLocalProvider(LocalAvColors provides avColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = AvTypography,
            content = content
        )
    }
}
