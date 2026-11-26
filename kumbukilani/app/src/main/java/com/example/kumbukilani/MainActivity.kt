package com.example.kumbukilani

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.kumbukilani.navigation.AppNavigation
import com.example.kumbukilani.ui.theme.KumbukilaniTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            KumbukilaniTheme {
                AppNavigation()
            }
        }
    }
}
