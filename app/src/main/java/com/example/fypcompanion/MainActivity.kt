package com.example.fypcompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fypcompanion.ui.navigation.AppNavigation
import com.example.fypcompanion.ui.theme.FYPCompanionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FYPCompanionTheme {
                AppNavigation()
            }
        }
    }
}
