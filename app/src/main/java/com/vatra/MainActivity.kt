package com.vatra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.vatra.navigation.NavGraph
import com.vatra.ui.theme.VatraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        setContent {
            VatraTheme {
                val navController = rememberNavController()
                NavGraph.Build(navController)

                intent?.getStringExtra("destination")?.let {
                    navController.navigate(it)
                }
            }
        }
    }
}
