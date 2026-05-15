package com.example.nalla_nudii

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nalla_nudii.ui.NallaNudiApp
import com.example.nalla_nudii.ui.theme.NallaNudiiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NallaNudiiTheme {
                NallaNudiApp()
            }
        }
    }
}