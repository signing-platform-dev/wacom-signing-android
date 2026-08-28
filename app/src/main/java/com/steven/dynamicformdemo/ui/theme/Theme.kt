package com.steven.dynamicformdemo.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SignyPlum,
    onPrimary = SignyCanvas,
    primaryContainer = Color(0xFFF4EEF5),
    onPrimaryContainer = SignyPlum,

    secondary = SignyPlumBright,
    onSecondary = SignyCanvas,
    secondaryContainer = Color(0xFFF0E7F1),
    onSecondaryContainer = SignyPlum,

    tertiary = SignySuccess,
    onTertiary = SignyCanvas,
    tertiaryContainer = EnterpriseGreen100,
    onTertiaryContainer = EnterpriseGreen900,

    background = Color(0xFFF8F6F8),
    onBackground = SignyInk,

    surface = SignySurface,
    onSurface = SignyInk,

    surfaceVariant = Color(0xFFF3EFF3),
    onSurfaceVariant = SignyMuted,

    outline = Color(0xFFB9B2BA),
    outlineVariant = Color(0xFFE3DDE4),

    error = SignyDanger,
    onError = SignyCanvas,
    errorContainer = EnterpriseRed100,
    onErrorContainer = EnterpriseRed900
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFC989CE),
    onPrimary = Color(0xFF241225),
    primaryContainer = Color(0xFF4A154B),
    onPrimaryContainer = Color(0xFFF7EAF8),

    secondary = Color(0xFFB993BD),
    onSecondary = Color(0xFF211422),
    secondaryContainer = Color(0xFF3A2A3B),
    onSecondaryContainer = Color(0xFFF1E8F2),

    tertiary = Color(0xFF73C9A5),
    onTertiary = Color(0xFF0B2E21),
    tertiaryContainer = Color(0xFF123F31),
    onTertiaryContainer = Color(0xFFDDF4EA),

    background = Color(0xFF171217),
    onBackground = Color(0xFFF8F4F8),

    surface = Color(0xFF231B23),
    onSurface = Color(0xFFF8F4F8),

    surfaceVariant = Color(0xFF302630),
    onSurfaceVariant = Color(0xFFD5CBD6),

    outline = Color(0xFF8A788C),
    outlineVariant = Color(0xFF493B4A),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val EnterpriseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun DynamicFormDemoTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    ThemePreferenceManager.initialize(context.applicationContext)

    val useDarkTheme = darkTheme
        ?: (ThemePreferenceManager.currentMode == AppThemeMode.Dark)

    val colorScheme = if (useDarkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()

            WindowCompat.getInsetsController(
                window,
                view
            ).isAppearanceLightStatusBars = !useDarkTheme

            WindowCompat.getInsetsController(
                window,
                view
            ).isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = EnterpriseShapes,
        content = content
    )
}
