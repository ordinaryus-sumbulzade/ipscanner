package com.scanip.networkscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.scanip.networkscanner.ui.screens.MainScreen
import com.scanip.networkscanner.ui.screens.ScannerScreen
import com.scanip.networkscanner.ui.theme.NetworkScannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NetworkScannerTheme {
                NetworkScannerApp()
            }
        }
    }
}

@Composable
fun NetworkScannerApp() {
    val navController = rememberNavController()
    val viewModel: NetworkScannerViewModel = viewModel()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(
                viewModel = viewModel,
                onNavigateToScanner = {
                    navController.navigate("scanner") {
                        // popUpTo ile main'e geri donusu destekliyoruz
                    }
                }
            )
        }
        composable("scanner") {
            ScannerScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}