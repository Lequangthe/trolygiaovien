package com.trolygiaovien.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AppColorPalette {
    PURPLE, BLUE, WHITE_MINIMAL, GRAY_MONO
}

fun getColorScheme(darkTheme: Boolean, palette: AppColorPalette): ColorScheme {
    val primaryColor = when (palette) {
        AppColorPalette.PURPLE -> PurplePrimary
        AppColorPalette.BLUE -> BluePrimary
        AppColorPalette.WHITE_MINIMAL -> WhiteMinimalPrimary
        AppColorPalette.GRAY_MONO -> GrayPrimary
    }
    val backgroundLight = when (palette) {
        AppColorPalette.PURPLE -> PurpleBackgroundLight
        AppColorPalette.BLUE -> BlueBackgroundLight
        AppColorPalette.WHITE_MINIMAL -> WhiteMinimalBackgroundLight
        AppColorPalette.GRAY_MONO -> GrayBackgroundLight
    }

    return if (darkTheme) {
        darkColorScheme(
            primary = when (palette) {
                AppColorPalette.PURPLE -> PurplePrimaryDark
                AppColorPalette.BLUE -> Color(0xFF81D4FA)
                AppColorPalette.WHITE_MINIMAL -> Color(0xFFE2E8F0)
                AppColorPalette.GRAY_MONO -> Color(0xFFCBD5E0)
            },
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF18181B),
            onPrimaryContainer = Color.White,
            secondary = primaryColor,
            background = Color(0xFF000000), // Pitch Black for OLED/AMOLED
            surface = Color(0xFF121212),
            onBackground = Color(0xFFFFFFFF), // High contrast crisp text
            onSurface = Color(0xFFFFFFFF)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = backgroundLight,
            onPrimaryContainer = primaryColor,
            secondary = primaryColor,
            background = backgroundLight,
            surface = Color.White,
            onBackground = TextPrimaryLight,
            onSurface = TextPrimaryLight
        )
    }
}

@Composable
fun TroLyGiaoVienTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    colorPalette: AppColorPalette = AppColorPalette.PURPLE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> getColorScheme(darkTheme, colorPalette)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
