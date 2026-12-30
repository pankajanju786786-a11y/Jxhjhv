package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = PinePrimaryLight,
    onPrimary = OnPinePrimaryLight,
    primaryContainer = SageContainerLight,
    onPrimaryContainer = OnSageContainerLight,
    secondary = TerracottaSecondaryLight,
    onSecondary = OnTerracottaSecondaryLight,
    secondaryContainer = ApricotContainerLight,
    onSecondaryContainer = OnApricotContainerLight,
    tertiary = HerbTertiaryLight,
    onTertiary = OnHerbTertiaryLight,
    tertiaryContainer = MintContainerLight,
    onTertiaryContainer = OnMintContainerLight,
    background = CreamBackgroundLight,
    onBackground = OnCreamLight,
    surface = IvorySurfaceLight,
    onSurface = OnCreamLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = MutedOliveLight,
    surfaceContainerLowest = IvorySurfaceLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineSandLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorCrimsonLight,
    errorContainer = ErrorContainerLight
)

private val DarkColors = darkColorScheme(
    primary = PinePrimaryDark,
    onPrimary = OnPinePrimaryDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = OnSageContainerDark,
    secondary = TerracottaSecondaryDark,
    onSecondary = OnTerracottaSecondaryDark,
    secondaryContainer = ApricotContainerDark,
    onSecondaryContainer = OnApricotContainerDark,
    tertiary = HerbTertiaryDark,
    onTertiary = OnHerbTertiaryDark,
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = OnMintContainerDark,
    background = ForestBackgroundDark,
    onBackground = OnForestDark,
    surface = ForestSurfaceDark,
    onSurface = OnForestDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = MutedSageDark,
    surfaceContainerLowest = ForestBackgroundDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineMossDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorCrimsonDark,
    errorContainer = ErrorContainerDark
)

val FreshCartShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FreshCartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FreshCartShapes,
        content = content
    )
}
