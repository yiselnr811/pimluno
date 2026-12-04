package com.pimluno.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object PimlunoColors {
    val Purple = Color(0xFF6C4BD1)
    val Sun = Color(0xFFFFC23C)
    val Mint = Color(0xFF3CCFA0)
    val Cream = Color(0xFFFFF8EC)
    val Ink = Color(0xFF2B2250)
}

private val LightColors = lightColorScheme(
    primary = PimlunoColors.Purple,
    onPrimary = Color.White,
    secondary = PimlunoColors.Sun,
    onSecondary = PimlunoColors.Ink,
    tertiary = PimlunoColors.Mint,
    background = PimlunoColors.Cream,
    onBackground = PimlunoColors.Ink,
    surface = Color.White,
    onSurface = PimlunoColors.Ink,
)

@Composable
fun PimlunoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
