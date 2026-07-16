package com.example.hongocanhapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.hongocanhapp.ui.SmartHomeApp
import com.example.hongocanhapp.ui.theme.HONGOCANHAPPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HONGOCANHAPPTheme(dynamicColor = false) {
                SmartHomeApp()
            }
        }
    }
}
