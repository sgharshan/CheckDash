package com.example.shopapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.shopapp.ui.components.PasscodeDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: ShiftViewModel,
    onBack: () -> Unit,
    onItemClick: () -> Unit
) {
    val historyList by viewModel.historyList.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    var itemToDelete by remember { mutableStateOf<File?>(null) }
    
    if (itemToDelete != null) {
        com.example.shopapp.ui.components.PasscodeDialog(
            onDismiss = { itemToDelete = null },
            onConfirm = { 
                itemToDelete?.let { viewModel.deleteHistoryItem(it) }
                itemToDelete = null 
            },
            title = "Enter Admin Passcode",
            validation = { input -> input == appSettings.passcode },
            errorMessage = "Incorrect Passcode"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shift History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(contentPadding = innerPadding) {
            items(historyList) { file ->
                HistoryItem(
                    file = file,
                    onClick = {
                        viewModel.loadHistoryReport(file)
                        onItemClick() 
                    },
                    onDelete = {
                        if (appSettings.passcode.isNullOrEmpty()) {
                            viewModel.deleteHistoryItem(file)
                        } else {
                            itemToDelete = file
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HistoryItem(file: File, onClick: () -> Unit, onDelete: () -> Unit) {
    val date = Date(file.lastModified())
    val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(file.nameWithoutExtension, style = MaterialTheme.typography.titleMedium)
                Text(format.format(date), style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete")
            }
        }
    }
}
