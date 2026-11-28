package com.yourssohail.composemechanicalkeyboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yourssohail.composemechanicalkeyboard.ui.theme.ComposeMechanicalKeyboardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeMechanicalKeyboardTheme(darkTheme = true, dynamicColor = false) {
                KeyboardLabScreen()
            }
        }
    }
}
