package com.felipepalma14.tap2transfer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.felipepalma14.tap2transfer.ui.navigation.NavGraph
import com.felipepalma14.tap2transfer.ui.theme.Tap2TransferTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tap2TransferTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
