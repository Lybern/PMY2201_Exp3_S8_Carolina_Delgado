package com.example.appveterinaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.appveterinaria.view.VeterinariaMainScreen
import com.example.appveterinaria.view.theme.AppVeterinariaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppVeterinariaTheme {
                VeterinariaMainScreen()
            }
        }
    }
}
