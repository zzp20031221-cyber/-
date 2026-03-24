package com.zhizpeng.mobileaudioassistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = InkBlue,
    secondary = Sunrise,
    tertiary = Ember,
    background = Sand,
    surface = Ivory,
    surfaceVariant = Mist,
)

@Composable
fun AudioAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content,
    )
}
