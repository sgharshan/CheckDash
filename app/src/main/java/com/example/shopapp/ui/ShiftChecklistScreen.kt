package com.example.shopapp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.shopapp.ui.components.ScratchCardSection
import com.example.shopapp.ui.components.StaffSection
import com.example.shopapp.ui.components.SummarySection
import com.example.shopapp.ui.components.TemperatureSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftChecklistScreen(
    viewModel: ShiftViewModel,
    onSettingsClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTabIndex by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val tabs = listOf("Staffs", "Scratch cards", "Temperatures")

    Scaffold(
        topBar = {
            androidx.compose.material3.CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "CheckDash", 
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    ) 
                },
                colors = androidx.compose.material3.TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onHistoryClick) {
                         Icon(Icons.Default.DateRange, contentDescription = "History")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = { viewModel.reset() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset")
                    }
                }
            )
        },
        bottomBar = {
            androidx.compose.material3.Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.generatePdf() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(4.dp))
                        Text("Generate PDF")
                    }

                    Button(
                        onClick = { viewModel.endShift() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("End Shift & Save to History")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            androidx.compose.material3.TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    androidx.compose.material3.Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                // Summary is always visible at top or per tab? 
                // Previous code: SummarySection was only in "Notes" tab (index 3).
                // User said "manager notes section was not needed".
                // I will keep SummarySection maybe in the Staff tab or effectively as a header above all tabs?
                // The previous design had it in the last tab. Let's put it in the "Temps" tab or just make it fixed? 
                // Let's keep it consistent. Since notes tab is gone, maybe put it in Staff tab or separate?
                // Let's put it above the TabRow? Or maybe just in the Staff tab as it relates to shift summary.
                // Actually, let's put it in the "Staff" tab for now since that's the first one.
                
                when (selectedTabIndex) {
                    0 -> {
                        SummarySection(
                            totalSales = viewModel.getTotalSales(),
                            totalHours = viewModel.getTotalHours()
                        )
                        // Removed Spacer to reduce gap
                        StaffSection(
                            staffList = uiState.staff,
                            onUpdateStaff = viewModel::updateStaff,
                            onAddStaff = viewModel::addStaffMember,
                            onRemoveStaff = viewModel::removeStaffMember
                        )
                    }
                    1 -> {
                        ScratchCardSection(
                            scratchCards = uiState.scratchCards,
                            onUpdateCard = viewModel::updateScratchCard
                        )
                    }
                    2 -> {
                        TemperatureSection(
                            temperatures = uiState.temperatures,
                            onUpdate = viewModel::updateTemperatures
                        )
                    }
                }
            }
        }
    }
}
