package com.patrolos.launcher.ui.theme

import androidx.compose.ui.graphics.Color
import com.patrolos.launcher.data.AccentColor
import com.patrolos.launcher.ui.theme.AccentColors

object AccentColors {
    fun value(accent: AccentColor): Color = when (accent) {
        AccentColor.AMBER -> Color(0xFFD97706)
        AccentColor.SAGE -> Color(0xFF869C7A)
        AccentColor.ICE -> Color(0xFF7DD3FC)
        AccentColor.RED -> Color(0xFFB91C1C)
        AccentColor.TITANIUM -> Color(0xFFF5F5F4)
    }

    fun onAccent(accent: AccentColor): Color = when (accent) {
        AccentColor.TITANIUM -> Color(0xFF0E1114)
        else -> Color(0xFF0E1114)
    }
}

// Surface colors for dark / light themes
object PatrolColors {
    // Dark (default)
    val darkSurface = Color(0xFF0E1114)
    val darkSurfaceGlass = Color(0xFF161A1E)
    val darkSurfaceGlassLift = Color(0xFF1E242A)
    val darkSurfaceContainer = Color(0xFF232A31)
    val darkBorder = Color(0xFF2A333A)
    val darkBorderSubtle = Color(0xFF1F272E)
    val darkText = Color(0xFFFFFFFF)
    val darkTextEmphasis = Color(0xFFFFFFFF)
    val darkTextMedium = Color(0xFFB9C2CC)
    val darkTextMuted = Color(0xFF7A858F)

    // Light
    val lightSurface = Color(0xFFF5F5F4)
    val lightSurfaceGlass = Color(0xFFE7E5E4)
    val lightSurfaceGlassLift = Color(0xFFD6D3D1)
    val lightSurfaceContainer = Color(0xFFCAC4C0)
    val lightBorder = Color(0xFFCAC4C0)
    val lightBorderSubtle = Color(0xFFD6D3D1)
    val lightText = Color(0xFF1C1B1A)
    val lightTextEmphasis = Color(0xFF1C1B1A)
    val lightTextMedium = Color(0xFF57534E)
    val lightTextMuted = Color(0xFF86827D)

    val standbyDim = Color(0xFF0A0C0E)
    val standbyClockDim = Color(0xFF4A5560)
    val standbyNissanDim = Color(0xFF2A333A)
}
