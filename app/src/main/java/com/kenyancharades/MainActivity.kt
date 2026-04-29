package com.kenyancharades

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Scaffold
import androidx.navigation.compose.rememberNavController
import com.kenyancharades.ui.navigation.NavGraph
import com.kenyancharades.ui.theme.KenyanCharadesTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KenyanCharadesTheme {
                val navController = rememberNavController()
                Scaffold { innerPadding ->
                    NavGraph(navController = navController)
                }
            }
        }
    }
}