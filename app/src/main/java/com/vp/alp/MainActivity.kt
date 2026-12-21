package com.vp.alp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vp.alp.di.ServiceLocator
import com.vp.alp.ui.navigation.AppNavHost
import com.vp.alp.ui.theme.AlpTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ServiceLocator.initialize(applicationContext)
        setContent {
            AlpTheme {
                AppNavHost()
            }
        }
    }
}
