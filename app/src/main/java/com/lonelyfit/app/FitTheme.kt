package com.lonelyfit.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class FitPalette(
    val background: Color,
    val panel: Color,
    val panelRaised: Color,
    val line: Color,
    val accent: Color,
    val accentContent: Color,
    val text: Color,
    val muted: Color,
    val blue: Color,
    val red: Color
)

private val walletDarkPalette = FitPalette(
    background = Color(0xFF151820),
    panel = Color(0xFF202430),
    panelRaised = Color(0xFF252B38),
    line = Color(0xFF343B4A),
    accent = Color(0xFF287FD0),
    accentContent = Color(0xFFFFFFFF),
    text = Color(0xFFE8EBF2),
    muted = Color(0xFFAAB2C0),
    blue = Color(0xFF9ECBFF),
    red = Color(0xFFE16D73)
)

private val walletLightPalette = FitPalette(
    background = Color(0xFFF4F6FA),
    panel = Color(0xFFFFFFFF),
    panelRaised = Color(0xFFEEF1F6),
    line = Color(0xFFD7DCE5),
    accent = Color(0xFF287FD0),
    accentContent = Color(0xFFFFFFFF),
    text = Color(0xFF172033),
    muted = Color(0xFF65738A),
    blue = Color(0xFF9ECBFF),
    red = Color(0xFFC94F58)
)

internal val LocalFitPalette = staticCompositionLocalOf { walletDarkPalette }

@Composable
internal fun fitPalette(): FitPalette = LocalFitPalette.current

@Composable
internal fun LonelyFitTheme(isDarkTheme: Boolean, content: @Composable () -> Unit) {
    val target = if (isDarkTheme) walletDarkPalette else walletLightPalette
    val transition = 280
    val palette = FitPalette(
        background = animateColorAsState(target.background, tween(transition), label = "theme-background").value,
        panel = animateColorAsState(target.panel, tween(transition), label = "theme-panel").value,
        panelRaised = animateColorAsState(target.panelRaised, tween(transition), label = "theme-panel-raised").value,
        line = animateColorAsState(target.line, tween(transition), label = "theme-line").value,
        accent = animateColorAsState(target.accent, tween(transition), label = "theme-accent").value,
        accentContent = animateColorAsState(target.accentContent, tween(transition), label = "theme-accent-content").value,
        text = animateColorAsState(target.text, tween(transition), label = "theme-text").value,
        muted = animateColorAsState(target.muted, tween(transition), label = "theme-muted").value,
        blue = animateColorAsState(target.blue, tween(transition), label = "theme-blue").value,
        red = animateColorAsState(target.red, tween(transition), label = "theme-red").value
    )
    val scheme = if (isDarkTheme) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.accentContent,
            secondary = palette.blue,
            error = palette.red,
            background = palette.background,
            surface = palette.panel,
            onBackground = palette.text,
            onSurface = palette.text,
            outline = palette.line
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.accentContent,
            secondary = palette.blue,
            error = palette.red,
            background = palette.background,
            surface = palette.panel,
            onBackground = palette.text,
            onSurface = palette.text,
            outline = palette.line
        )
    }
    CompositionLocalProvider(LocalFitPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
