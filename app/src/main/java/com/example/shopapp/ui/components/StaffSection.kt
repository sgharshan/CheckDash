package com.example.shopapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier 
import androidx.compose.ui.unit.dp
import com.example.shopapp.data.StaffShift

@Composable
fun StaffSection(
    staffList: List<StaffShift>,
    onUpdateStaff: (Int, (StaffShift) -> StaffShift) -> Unit,
    onAddStaff: () -> Unit,
    onRemoveStaff: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Staffs Information", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
        
        staffList.forEachIndexed { index, staff ->
            StaffRow(
                staff = staff,
                onUpdate = { update -> onUpdateStaff(index, update) },
                onDelete = { onRemoveStaff(index) }
            )
            Spacer(modifier = Modifier.padding(4.dp))
        }

        CustomButton(
            onClick = onAddStaff,
            text = "Add Staff Member",
            icon = Icons.Default.Add
        )
    }
}

@Composable
fun StaffRow(
    staff: StaffShift,
    onUpdate: ((StaffShift) -> StaffShift) -> Unit,
    onDelete: () -> Unit
) {
    androidx.compose.material3.OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.outlinedCardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Staff Member ${staff.id}", 
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    androidx.compose.material3.Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Staff",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = staff.name,
                onValueChange = { newName -> onUpdate { it.copy(name = newName) } },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val calendar = java.util.Calendar.getInstance()
                
                fun showTimePicker(current: String, onTimeSelected: (String) -> Unit) {
                    val parts = current.split(":")
                    val hour = if (parts.size == 2) parts[0].toInt() else calendar.get(java.util.Calendar.HOUR_OF_DAY)
                    val minute = if (parts.size == 2) parts[1].toInt() else calendar.get(java.util.Calendar.MINUTE)
                    
                    android.app.TimePickerDialog(
                        context,
                        { _, h, m -> 
                            val formatted = String.format("%02d:%02d", h, m)
                            onTimeSelected(formatted)
                        },
                        hour,
                        minute,
                        true // 24 hour format
                    ).show()
                }

                // Start Time Input
                OutlinedTextField(
                    value = staff.shiftStart,
                    onValueChange = {}, 
                    label = { Text("Start") },
                    readOnly = true,
                    enabled = false, 
                    modifier = Modifier.weight(1f).clickable { 
                         showTimePicker(staff.shiftStart) { newStart -> onUpdate { it.copy(shiftStart = newStart) } }
                    },
                    trailingIcon = {
                        androidx.compose.material3.Icon(
                            Icons.Default.Info, 
                            contentDescription = "Select Time",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        disabledIndicatorColor = MaterialTheme.colorScheme.outline,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                )
                
                // End Time Input
                 OutlinedTextField(
                    value = staff.shiftEnd,
                    onValueChange = {}, 
                    label = { Text("End") },
                    readOnly = true,
                    enabled = false, 
                    modifier = Modifier.weight(1f).clickable { 
                         showTimePicker(staff.shiftEnd) { newEnd -> onUpdate { it.copy(shiftEnd = newEnd) } }
                    },
                    trailingIcon = {
                        androidx.compose.material3.Icon(
                            Icons.Default.Info,
                            contentDescription = "Select Time",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        disabledIndicatorColor = MaterialTheme.colorScheme.outline,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                )
            }
            
            if (staff.duration().isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Duration: ${staff.duration()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomButton(onClick: () -> Unit, text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    ) {
        androidx.compose.material3.Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
