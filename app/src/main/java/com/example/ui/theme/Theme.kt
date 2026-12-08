package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = NavyDeep,
    secondary = SkyBluePrimary,
    onSecondary = PureWhite,
    secondaryContainer = SkyBluePale,
    onSecondaryContainer = NavyPrimary,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    background = IceSurface,
    onBackground = TextDark,
    surface = PureWhite,
    onSurface = TextDark,
    surfaceVariant = SkyBluePale,
    onSurfaceVariant = TextMuted,
    outline = SlateBorder,
    error = CoralAlert,
    onError = PureWhite,
    errorContainer = CoralSoft,
    onErrorContainer = CoralAlert
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyElevated,
    onPrimaryContainer = SkyBlueSoft,
    secondary = SkyBluePrimary,
    onSecondary = PureWhite,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = SkyBlueBright,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SlateBorder,
    outline = DarkBorder,
    error = CoralAlert,
    onError = PureWhite,
    errorContainer = CoralSoft,
    onErrorContainer = CoralAlert
)

val AkShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AkAirconditionerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AkTypography,
        shapes = AkShapes,
        content = content
    )
}
