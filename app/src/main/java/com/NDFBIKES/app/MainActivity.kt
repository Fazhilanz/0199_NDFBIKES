package com.ndfbikes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ndfbikes.app.ui.theme.NDFBIKESTheme
import com.ndfbikes.app.ui.screen.LoginScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            NDFBIKESTheme {
                LoginScreen()
            }
        }
    }
}
