package com.peplog.app.core.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * A vibrant, colorful system designed for maximum user engagement and readability.
 *
 * PepLog uses a striking modern palette featuring deep indigos and vibrant teals,
 * standing out clearly from competitors. It strictly prioritizes WCAG contrast guidelines
 * to ensure all text remains highly legible.
 */
class PepLogColors(
    background: Color,
    surface: Color,
    surfaceHigh: Color,
    surfaceDim: Color,
    primary: Color,
    primaryVariant: Color,
    secondary: Color,
    accent: Color,
    warning: Color,
    textPrimary: Color,
    textSecondary: Color,
    success: Color,
    isDark: Boolean,
) {
    var background by mutableStateOf(background)
        private set
    var surface by mutableStateOf(surface)
        private set
    var surfaceHigh by mutableStateOf(surfaceHigh)
        private set
    var surfaceDim by mutableStateOf(surfaceDim)
        private set
    var primary by mutableStateOf(primary)
        private set
    var primaryVariant by mutableStateOf(primaryVariant)
        private set
    var secondary by mutableStateOf(secondary)
        private set
    var accent by mutableStateOf(accent)
        private set
    var warning by mutableStateOf(warning)
        private set
    var textPrimary by mutableStateOf(textPrimary)
        private set
    var textSecondary by mutableStateOf(textSecondary)
        private set
    var success by mutableStateOf(success)
        private set
    var isDark by mutableStateOf(isDark)
        private set

    fun copy(
        background: Color = this.background,
        surface: Color = this.surface,
        surfaceHigh: Color = this.surfaceHigh,
        surfaceDim: Color = this.surfaceDim,
        primary: Color = this.primary,
        primaryVariant: Color = this.primaryVariant,
        secondary: Color = this.secondary,
        accent: Color = this.accent,
        warning: Color = this.warning,
        textPrimary: Color = this.textPrimary,
        textSecondary: Color = this.textSecondary,
        success: Color = this.success,
        isDark: Boolean = this.isDark,
    ): PepLogColors = PepLogColors(
        background = background,
        surface = surface,
        surfaceHigh = surfaceHigh,
        surfaceDim = surfaceDim,
        primary = primary,
        primaryVariant = primaryVariant,
        secondary = secondary,
        accent = accent,
        warning = warning,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        success = success,
        isDark = isDark,
    )

    fun updateColorsFrom(other: PepLogColors) {
        background = other.background
        surface = other.surface
        surfaceHigh = other.surfaceHigh
        surfaceDim = other.surfaceDim
        primary = other.primary
        primaryVariant = other.primaryVariant
        secondary = other.secondary
        accent = other.accent
        warning = other.warning
        textPrimary = other.textPrimary
        textSecondary = other.textSecondary
        success = other.success
        isDark = other.isDark
    }
}

val DarkColors = PepLogColors(
    background = Color(0xFF171C18),
    surface = Color(0xFF202721),
    surfaceHigh = Color(0xFF2C352C),
    surfaceDim = Color(0xFF39443A),
    primary = Color(0xFFB8D3B2),
    primaryVariant = Color(0xFF93B28E),
    secondary = Color(0xFFC1C7B5),
    accent = Color(0xFFE2A084),
    warning = Color(0xFFFFC18F),
    textPrimary = Color(0xFFF1EEE5),
    textSecondary = Color(0xFFBFC7BA),
    success = Color(0xFFB8D3B2),
    isDark = true,
)

val LightColors = PepLogColors(
    background = Color(0xFFF7F3EA),
    surface = Color(0xFFFCF9F2),
    surfaceHigh = Color(0xFFECE5D8),
    surfaceDim = Color(0xFFDED7C9),
    primary = Color(0xFF294B32),
    primaryVariant = Color(0xFF1C3824),
    secondary = Color(0xFF5B6957),
    accent = Color(0xFF994A31),
    warning = Color(0xFF8A482C),
    textPrimary = Color(0xFF1D2920),
    textSecondary = Color(0xFF5C625A),
    success = Color(0xFF426B48),
    isDark = false,
)

val LocalPepLogColors = staticCompositionLocalOf { DarkColors }
