package com.example.shopapp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.shopapp.ui.components.PasscodeDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ShiftViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.appSettings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Shop Configuration", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
            
            OutlinedTextField(
                value = settings.shopName,
                onValueChange = { viewModel.updateShopName(it) },
                label = { Text("Shop Name") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            Text("Security", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
            
            var showSetPasscode by remember { mutableStateOf(false) }
            var showRemovePasscode by remember { mutableStateOf(false) }

            if (settings.passcode.isNullOrEmpty()) {
                Button(
                    onClick = { showSetPasscode = true },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Text("Set Admin Passcode")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), 
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showSetPasscode = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Change Passcode")
                    }
                    Button(
                        onClick = { showRemovePasscode = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Remove Passcode")
                    }
                }
            }

            if (showSetPasscode) {
                PasscodeDialog(
                    onDismiss = { showSetPasscode = false },
                    onConfirm = { newPasscode ->
                        viewModel.updatePasscode(newPasscode)
                        showSetPasscode = false
                    },
                    title = if (settings.passcode.isNullOrEmpty()) "Set Passcode" else "Enter New Passcode",
                    validation = { it.isNotEmpty() },
                    errorMessage = "Passcode cannot be empty"
                )
            }

            if (showRemovePasscode) {
                PasscodeDialog(
                    onDismiss = { showRemovePasscode = false },
                    onConfirm = { 
                        viewModel.updatePasscode(null)
                        showRemovePasscode = false
                    },
                    title = "Confirm Removal",
                    validation = { it == settings.passcode },
                    errorMessage = "Incorrect Passcode"
                )
            }

            Text("Scratch Card Prices", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
            
            settings.cardPrices.toSortedMap().forEach { (index, price) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("Card $index", modifier = Modifier.padding(top = 16.dp, end = 16.dp))
                    OutlinedTextField(
                        value = price.toString(),
                        onValueChange = { 
                            val newPrice = it.toIntOrNull()
                            if (newPrice != null) {
                                viewModel.updateCardPrice(index, newPrice) 
                            }
                        },
                        label = { Text("Price (£)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
