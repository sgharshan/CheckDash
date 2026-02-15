package com.example.shopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.shopapp.ui.ShiftChecklistScreen
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.shopapp.ui.theme.ShopAppTheme

import androidx.lifecycle.ViewModelProvider
import com.example.shopapp.ui.ShiftViewModel
import com.example.shopapp.ui.HistoryScreen

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.shopapp.ui.SettingsScreen
import com.example.shopapp.ui.components.PasscodeDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge() // Commented out to debug potential crash
        
        try {
            val viewModel = ViewModelProvider(this)[ShiftViewModel::class.java]
            
            setContent {
                ShopAppTheme {
                    // Simple Navigation State: 0 = Home, 1 = Settings, 2 = History
                    var currentScreen by remember { mutableStateOf(0) }
                    
                    val appSettings by viewModel.appSettings.collectAsState()
                    var showPasscodeDialog by remember { mutableStateOf(false) }

                    if (showPasscodeDialog) {
                        PasscodeDialog(
                            onDismiss = { showPasscodeDialog = false },
                            onConfirm = { 
                                showPasscodeDialog = false
                                currentScreen = 1 
                            },
                            title = "Enter Admin Passcode",
                            validation = { input -> input == appSettings.passcode },
                            errorMessage = "Incorrect Passcode"
                        )
                    }

                    when (currentScreen) {
                        0 -> ShiftChecklistScreen(
                            viewModel = viewModel, 
                            onSettingsClick = { 
                                if (!appSettings.passcode.isNullOrEmpty()) {
                                    showPasscodeDialog = true
                                } else {
                                    currentScreen = 1 
                                }
                            },
                            onHistoryClick = { currentScreen = 2 }
                        )
                        1 -> SettingsScreen(
                            viewModel = viewModel,
                            onBack = { currentScreen = 0 }
                        )
                        2 -> HistoryScreen(
                             viewModel = viewModel,
                             onBack = { currentScreen = 0 },
                             onItemClick = { currentScreen = 0 } // Go back to home to view loaded report
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback UI in case of crash
            setContent {
                Text("Error initializing app: ${e.message}")
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ShopAppTheme {
        Greeting("Android")
    }
}