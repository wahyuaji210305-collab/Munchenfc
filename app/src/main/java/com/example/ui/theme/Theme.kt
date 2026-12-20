package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MidnightGoldColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = DeepBlack,
    primaryContainer = GoldWash,
    onPrimaryContainer = SoftGold,
    secondary = SoftGold,
    onSecondary = DeepBlack,
    secondaryContainer = NavySurfaceHigh,
    onSecondaryContainer = OffWhite,
    tertiary = JadeSuccess,
    onTertiary = DeepBlack,
    tertiaryContainer = JadeContainer,
    onTertiaryContainer = JadeSuccess,
    background = DeepBlack,
    onBackground = OffWhite,
    surface = MidnightNavy,
    onSurface = OffWhite,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = MutedGray,
    surfaceContainerLowest = DeepBlack,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = NavyElevated,
    surfaceContainerHigh = NavyCard,
    surfaceContainerHighest = NavySurfaceHigh,
    outline = HairlineBorder,
    outlineVariant = GoldBorder,
    error = CrimsonError,
    onError = DeepBlack,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

val NihonverseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NihonverseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MidnightGoldColorScheme,
        typography = NihonverseTypography,
        shapes = NihonverseShapes,
        content = content
    )
}
