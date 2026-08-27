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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SignyPlum,
    onPrimary = SignyCanvas,
    primaryContainer = SignyLavender,
    onPrimaryContainer = SignyPlum,

    secondary = SignyBlue,
    onSecondary = SignyCanvas,
    secondaryContainer = ColorTokens.SignyBlueSoft,
    onSecondaryContainer = SignyBlue,

    tertiary = SignySuccess,
    onTertiary = SignyCanvas,
    tertiaryContainer = EnterpriseGreen100,
    onTertiaryContainer = EnterpriseGreen900,

    background = SignyPaper,
    onBackground = SignyInk,

    surface = SignySurface,
    onSurface = SignyInk,

    surfaceVariant = SignyLavender,
    onSurfaceVariant = SignyMuted,

    outline = SignyBorder,
    outlineVariant = Color(0xFFDED9DF),

    error = SignyDanger,
    onError = SignyCanvas,
    errorContainer = EnterpriseRed100,
    onErrorContainer = EnterpriseRed900
)

private val DarkColorScheme = darkColorScheme(
    primary = SignyPlumSoftOnDark,
    onPrimary = SignyNight,
    primaryContainer = SignyPlum,
    onPrimaryContainer = SignyLavender,

    secondary = SignyCyan,
    onSecondary = SignyNight,
    secondaryContainer = Color(0xFF123D54),
    onSecondaryContainer = Color(0xFFD9F6FF),

    tertiary = SignyTeal,
    onTertiary = SignyNight,
    tertiaryContainer = Color(0xFF0F5E43),
    onTertiaryContainer = Color(0xFFDDF4EA),

    background = SignyNight,
    onBackground = Color(0xFFF7F4F7),

    surface = SignyNightSurface,
    onSurface = Color(0xFFF7F4F7),

    surfaceVariant = SignyNightSurface2,
    onSurfaceVariant = SignyNightMuted,

    outline = SignyNightBorder,
    outlineVariant = Color(0xFF4F3152),

    error = Color(0xFFFFA7C5),
    onError = Color(0xFF5A102B),
    errorContainer = Color(0xFF6D2239),
    onErrorContainer = Color(0xFFFFD9E5)
)

private object ColorTokens {
    val SignyBlueSoft = Color(0xFFDDEDF8)
}

private val EnterpriseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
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