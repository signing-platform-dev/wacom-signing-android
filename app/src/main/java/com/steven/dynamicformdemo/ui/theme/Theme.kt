package com.steven.dynamicformdemo.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = EnterpriseBlue700,
    onPrimary = EnterpriseWhite,
    primaryContainer = EnterpriseBlue100,
    onPrimaryContainer = EnterpriseBlue900,

    secondary = EnterpriseSlate700,
    onSecondary = EnterpriseWhite,
    secondaryContainer = EnterpriseSlate100,
    onSecondaryContainer = EnterpriseSlate900,

    tertiary = EnterpriseGreen700,
    onTertiary = EnterpriseWhite,
    tertiaryContainer = EnterpriseGreen100,
    onTertiaryContainer = EnterpriseGreen900,

    background = EnterpriseSlate50,
    onBackground = EnterpriseSlate950,

    surface = EnterpriseWhite,
    onSurface = EnterpriseSlate950,

    surfaceVariant = EnterpriseSlate100,
    onSurfaceVariant = EnterpriseSlate700,

    outline = EnterpriseSlate300,
    outlineVariant = EnterpriseSlate200,

    error = EnterpriseRed700,
    onError = EnterpriseWhite,
    errorContainer = EnterpriseRed100,
    onErrorContainer = EnterpriseRed900
)

private val DarkColorScheme = darkColorScheme(
    primary = EnterpriseBlue500,
    onPrimary = EnterpriseNavy950,
    primaryContainer = EnterpriseBlue900,
    onPrimaryContainer = EnterpriseBlue50,

    secondary = EnterpriseSlate300,
    onSecondary = EnterpriseNavy950,
    secondaryContainer = EnterpriseNavy800,
    onSecondaryContainer = EnterpriseSlate100,

    tertiary = EnterpriseGreen600,
    onTertiary = EnterpriseWhite,
    tertiaryContainer = EnterpriseGreen900,
    onTertiaryContainer = EnterpriseGreen100,

    background = EnterpriseNavy950,
    onBackground = EnterpriseSlate100,

    surface = EnterpriseNavy900,
    onSurface = EnterpriseSlate100,

    surfaceVariant = EnterpriseNavy800,
    onSurfaceVariant = EnterpriseSlate300,

    outline = EnterpriseSlate600,
    outlineVariant = EnterpriseSlate700,

    error = EnterpriseRed100,
    onError = EnterpriseRed900,
    errorContainer = EnterpriseRed900,
    onErrorContainer = EnterpriseRed100
)

private val EnterpriseShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun DynamicFormDemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            window.statusBarColor = colorScheme.primary.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()

            WindowCompat.getInsetsController(
                window,
                view
            ).isAppearanceLightStatusBars = false

            WindowCompat.getInsetsController(
                window,
                view
            ).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = EnterpriseShapes,
        content = content
    )
}