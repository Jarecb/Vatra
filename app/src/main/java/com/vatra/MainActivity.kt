package com.vatra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.vatra.composables.CourseScreen
import com.vatra.ui.theme.VatraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VatraTheme {
                CourseScreen()
            }
        }
    }
}
