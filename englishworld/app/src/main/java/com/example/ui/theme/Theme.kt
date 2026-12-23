package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val warning: Color,
    val warningContainer: Color
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        success = EmeraldSuccess,
        successContainer = EmeraldContainerLight,
        info = SkyInfo,
        infoContainer = SkyContainerLight,
        warning = GoldTertiary,
        warningContainer = GoldContainerLight
    )
}

val LocalReducedMotion = staticCompositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = OnTealContainerLight,
    secondary = CoralSecondary,
    onSecondary = Color.White,
    secondaryContainer = CoralSoft,
    onSecondaryContainer = OnCoralContainerLight,
    tertiary = GoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainerLight,
    onTertiaryContainer = OnGoldContainerLight,
    background = CreamBackground,
    onBackground = InkOnLight,
    surface = CreamBackground,
    onSurface = InkOnLight,
    surfaceVariant = CreamSurfaceContainer,
    onSurfaceVariant = MutedOnLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CreamSurface,
    surfaceContainer = CreamSurfaceContainer,
    surfaceContainerHigh = CreamSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE4D8C5),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE3DACB),
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = TealBright,
    onPrimary = Color(0xFF003833),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = Color(0xFFFF8F7D),
    onSecondary = Color(0xFF4D1109),
    secondaryContainer = CoralContainerDark,
    onSecondaryContainer = OnCoralContainerDark,
    tertiary = GoldBright,
    onTertiary = Color(0xFF402500),
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = LagoonBackground,
    onBackground = InkOnDark,
    surface = LagoonBackground,
    onSurface = InkOnDark,
    surfaceVariant = LagoonSurfaceContainer,
    onSurfaceVariant = MutedOnDark,
    surfaceContainerLowest = Color(0xFF081211),
    surfaceContainerLow = LagoonSurface,
    surfaceContainer = LagoonSurfaceContainer,
    surfaceContainerHigh = LagoonSurfaceHigh,
    surfaceContainerHighest = Color(0xFF284D48),
    outline = OutlineDark,
    outlineVariant = Color(0xFF233D39),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF5C0A0A),
    errorContainer = Color(0xFF6B1515),
    onErrorContainer = Color(0xFFFEE2E2)
)

val EnglishWorldShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EnglishWorldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    largeText: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semantic = if (darkTheme) {
        SemanticColors(
            success = Color(0xFF4ADE80),
            successContainer = Color(0xFF0F3D21),
            info = Color(0xFF7DD3FC),
            infoContainer = Color(0xFF0C344D),
            warning = GoldBright,
            warningContainer = GoldContainerDark
        )
    } else {
        SemanticColors(
            success = EmeraldSuccess,
            successContainer = EmeraldContainerLight,
            info = SkyInfo,
            infoContainer = SkyContainerLight,
            warning = GoldTertiary,
            warningContainer = GoldContainerLight
        )
    }
    val fontScale = if (largeText) 1.15f else 1f
    CompositionLocalProvider(
        LocalSemanticColors provides semantic,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildEnglishWorldTypography(fontScale),
            shapes = EnglishWorldShapes,
            content = content
        )
    }
}
