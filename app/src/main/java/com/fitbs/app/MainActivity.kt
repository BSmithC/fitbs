package com.fitbs.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.fitbs.app.ui.navigation.FitBSAppRoot
import com.fitbs.app.ui.theme.FitBSTheme
import com.fitbs.app.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FitBSApp
        setContent {
            val themeMode by app.container.userPreferences.themeModeFlow.collectAsState(initial = ThemeMode.SYSTEM)
            FitBSTheme(themeMode = themeMode) {
                FitBSAppRoot()
            }
        }
    }
}
