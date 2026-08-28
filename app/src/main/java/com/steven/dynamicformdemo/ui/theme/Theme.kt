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
    onPrimary = Color.White,
    primaryContainer = SignyLavender,
    onPrimaryContainer = Color(0xFF303A9D),

    secondary = SignyPlumBright,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF2F3FF),
    onSecondaryContainer = Color(0xFF3F478F),

    tertiary = SignySuccess,
    onTertiary = Color.White,
    tertiaryContainer = EnterpriseGreen100,
    onTertiaryContainer = EnterpriseGreen900,

    background = Color(0xFFF7F8FB),
    onBackground = SignyInk,

    surface = Color.White,
    onSurface = Color(0xFF202124),

    surfaceVariant = Color(0xFFF2F3F7),
    onSurfaceVariant = Color(0xFF5B6472),

    outline = Color(0xFFB8BDC8),
    outlineVariant = Color(0xFFE2E4EA),

    error = SignyDanger,
    onError = Color.White,
    errorContainer = EnterpriseRed100,
    onErrorContainer = EnterpriseRed900
)

private val DarkColorScheme = darkColorScheme(
    primary = SignyPlum,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF292B38),
    onPrimaryContainer = Color(0xFFDEE1FF),

    secondary = SignyPlumBright,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2B2D3B),
    onSecondaryContainer = SignyPlumSoftOnDark,

    tertiary = Color(0xFF67C79D),
    onTertiary = Color(0xFF082A1E),
    tertiaryContainer = Color(0xFF123F31),
    onTertiaryContainer = Color(0xFFDDF4EA),

    background = Color(0xFF000000),
    onBackground = Color(0xFFFAFAFA),

    surface = Color(0xFF212121),
    onSurface = Color(0xFFFAFAFA),

    surfaceVariant = Color(0xFF262626),
    onSurfaceVariant = Color(0xFFC7C7C7),

    outline = Color(0xFF4A4A4A),
    outlineVariant = Color(0xFF343434),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5B2024),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val EnterpriseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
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

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()

            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = EnterpriseShapes,
        content = content
    )
}
