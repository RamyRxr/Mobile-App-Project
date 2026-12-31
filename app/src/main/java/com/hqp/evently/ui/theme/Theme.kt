package com.hqp.evently.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** True when the dark palette is active; lets custom-drawn components pick matching tones. */
val LocalDarkTheme = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = Green700,
    onPrimary = Color.White,
    primaryContainer = Green100,
    onPrimaryContainer = Green900,
    secondary = Saffron,
    onSecondary = SaffronInk,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = SaffronInk,
    tertiary = Green900,
    onTertiary = Color.White,
    background = PaperLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = SurfaceRaisedLight,
    onSurfaceVariant = InkMutedLight,
    surfaceTint = Green700,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = SurfaceLight,
    surfaceContainerHighest = SurfaceRaisedLight,
    outline = OutlineLight,
    outlineVariant = OutlineSoftLight,
    inverseSurface = Green900,
    inverseOnSurface = Color.White,
    inversePrimary = Saffron,
    error = DangerLight,
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF8C1D18)
)

private val DarkColors = darkColorScheme(
    primary = Green300,
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF14493B),
    onPrimaryContainer = Green100,
    secondary = Saffron,
    onSecondary = SaffronInk,
    secondaryContainer = Color(0xFF5A4205),
    onSecondaryContainer = SaffronSoft,
    tertiary = Green100,
    onTertiary = Green900,
    background = PaperDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceRaisedDark,
    onSurfaceVariant = InkMutedDark,
    surfaceTint = Green300,
    surfaceContainerLowest = PaperDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceRaisedDark,
    surfaceContainerHighest = Color(0xFF34423C),
    outline = OutlineDark,
    outlineVariant = OutlineSoftDark,
    inverseSurface = Green100,
    inverseOnSurface = Green900,
    inversePrimary = Green700,
    error = DangerDark,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF6B1712),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val CondensedName = DeviceFontFamilyName("sans-serif-condensed")

/** Condensed system face: evokes printed tickets, ships with Android, so no font file is bundled. */
val DisplayFamily = FontFamily(
    Font(CondensedName, FontWeight.Medium),
    Font(CondensedName, FontWeight.Bold)
)

private fun display(size: Int, line: Int) = TextStyle(
    fontFamily = DisplayFamily,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp
)

private val AppTypography = Typography().let { base ->
    base.copy(
        displayMedium = display(48, 50),
        displaySmall = display(40, 42),
        headlineLarge = display(34, 38),
        headlineMedium = display(30, 34),
        headlineSmall = display(26, 30),
        titleLarge = display(22, 26),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        bodyLarge = base.bodyLarge.copy(letterSpacing = 0.sp),
        bodyMedium = base.bodyMedium.copy(letterSpacing = 0.sp),
        bodySmall = base.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        labelMedium = base.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        labelSmall = base.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    )
}

@Composable
fun EventlyTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
