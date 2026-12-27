package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val KidsLightColorScheme = lightColorScheme(
    primary = HeroBlue,
    onPrimary = Color.White,
    primaryContainer = SkyMiddle,
    onPrimaryContainer = DeepNavy,
    secondary = PlayOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0B2),
    onSecondaryContainer = DeepNavy,
    tertiary = MintGreen,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC8E6C9),
    onTertiaryContainer = DeepNavy,
    background = SkyBottom,
    onBackground = DeepNavy,
    surface = CardWhite,
    onSurface = DeepNavy,
    surfaceVariant = CardSoftBlue,
    onSurfaceVariant = MutedSlate,
    error = HeartRed,
    onError = Color.White,
    outline = SoftBorder
)

val KidsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MathHeroTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = KidsLightColorScheme,
            typography = Typography,
            shapes = KidsShapes,
            content = content
        )
    }
}
