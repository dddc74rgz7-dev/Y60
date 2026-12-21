package com.patrolos.launcher.ui.theme

import androidx.compose.foundation.isSystemInLightTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.patrolos.launcher.data.AccentColor
import com.patrolos.launcher.data.AppTheme
import com.patrolos.launcher.data.ThemeMode

val LocalPatrolTheme = compositionLocalOf { AppTheme() }

@Composable
fun PatrolTheme(
    darkTheme: Boolean = isSystemInLightTheme().let { !it },
    appTheme: AppTheme = AppTheme(),
    content: @Composable () -> Unit
) {
    val effectiveDark = when (appTheme.mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> {
            // Auto night handled by caller; fall back to system
            darkTheme
        }
    }

    val colorScheme = if (effectiveDark) {
        ColorScheme.dark(
            surface = PatrolColors.darkSurface,
            surfaceContainer = PatrolColors.darkSurfaceContainer,
            surfaceContainerHigh = PatrolColors.darkSurfaceGlassLift,
            onSurface = PatrolColors.darkText,
            onSurfaceVariant = PatrolColors.darkTextMedium,
            outline = PatrolColors.darkBorder,
            surfaceVariant = PatrolColors.darkSurfaceGlass,
        )
    } else {
        ColorScheme.light(
            surface = PatrolColors.lightSurface,
            surfaceContainer = PatrolColors.lightSurfaceContainer,
            surfaceContainerHigh = PatrolColors.lightSurfaceGlassLift,
            onSurface = PatrolColors.lightText,
            onSurfaceVariant = PatrolColors.lightTextMedium,
            outline = PatrolColors.lightBorder,
            surfaceVariant = PatrolColors.lightSurfaceGlass,
        )
    }

    val accent = AccentColors.value(appTheme.accent)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = {
            CompositionLocalProvider(LocalPatrolTheme provides appTheme) {
                content()
            }
        }
    )
}

@Composable
fun currentPatrolTheme(): AppTheme = LocalPatrolTheme.current

// Reuse a clean sans-serif typography
private val Typography = androidx.compose.material3.Typography(
    displayLarge = androidx.compose.material3.TextStyle(
        fontSize = 40.sp, fontWeight = androidx.compose.ui.text.FontWeight.Medium,
        fontFamily = FontFamily,
        letterSpacing = (-0.25).sp
    ),
    headlineLarge = androidx.compose.material3.TextStyle(
        fontSize = 28.sp, fontWeight = androidx.compose.ui.text.FontWeight.Medium,
        fontFamily = FontFamily
    ),
    titleLarge = androidx.compose.material3.TextStyle(
        fontSize = 20.sp, fontWeight = androidx.compose.ui.text.FontWeight.Medium,
        fontFamily = FontFamily
    ),
    bodyLarge = androidx.compose.material3.TextStyle(
        fontSize = 16.sp, fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        fontFamily = FontFamily
    ),
    bodyMedium = androidx.compose.material3.TextStyle(
        fontSize = 16.sp, fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        fontFamily = FontFamily
    ),
    labelLarge = androidx.compose.material3.TextStyle(
        fontSize = 14.sp, fontWeight = androidx.compose.ui.text.FontWeight.Medium,
        fontFamily = FontFamily
    ),
    caption = androidx.compose.material3.TextStyle(
        fontSize = 12.sp, fontWeight = androidx.compose.ui.text.FontWeight.Normal,
        fontFamily = FontFamily
    )
)

private val FontFamily = androidx.compose.ui.text.FontFamily.SansSerif
