package com.example.kumbukilani.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColors = lightColorScheme(

    primary = UniBlue,

    onPrimary = Color.White,

    secondary = UniBlueDark,

    background = ScreenBackground,

    surface = CardBackground,

    onSurface = TextPrimary
)

@Composable
fun KumbukilaniTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = Typography(),
        content = content
    )
}