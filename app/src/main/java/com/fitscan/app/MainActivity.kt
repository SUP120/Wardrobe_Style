package com.fitscan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.fitscan.app.ui.navigation.FitScanNavGraph
import com.fitscan.app.ui.theme.FitScanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitScanTheme(darkTheme = true) {
                val navController = rememberNavController()
                FitScanNavGraph(navController = navController)
            }
        }
    }
}
