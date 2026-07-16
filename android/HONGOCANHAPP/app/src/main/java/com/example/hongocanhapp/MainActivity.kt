package com.example.hongocanhapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.hongocanhapp.data.ble.BleViewModel
import com.example.hongocanhapp.ui.SmartHomeApp
import com.example.hongocanhapp.ui.theme.HONGOCANHAPPTheme

class MainActivity : ComponentActivity() {
    private val bleViewModel: BleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HONGOCANHAPPTheme(dynamicColor = false) {
                SmartHomeApp(bleViewModel)
            }
        }
    }
}
