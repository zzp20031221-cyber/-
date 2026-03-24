package com.zhizpeng.mobileaudioassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.zhizpeng.mobileaudioassistant.ui.theme.AudioAssistantTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AudioAssistantTheme {
                AudioAssistantApp()
            }
        }
    }
}
