package com.example.shopapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.shopapp.data.Temperatures
import com.example.shopapp.data.TemperatureSet

@Composable
fun TemperatureSection(
    temperatures: Temperatures,
    onUpdate: (Temperatures) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TimeSlotSection("Morning reading", temperatures.am) { updatedSet ->
            onUpdate(temperatures.copy(am = updatedSet))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TimeSlotSection("Noon Readings", temperatures.noon) { updatedSet ->
            onUpdate(temperatures.copy(noon = updatedSet))
        }

        Spacer(modifier = Modifier.height(16.dp))

        TimeSlotSection("Evening Readings", temperatures.evening) { updatedSet ->
            onUpdate(temperatures.copy(evening = updatedSet))
        }
    }
}

@Composable
fun TimeSlotSection(
    title: String,
    tempSet: TemperatureSet,
    onUpdate: (TemperatureSet) -> Unit
) {
    androidx.compose.material3.OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.outlinedCardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(12.dp))
            
            TempInput("Freezer 1", tempSet.freezer1) { onUpdate(tempSet.copy(freezer1 = it)) }
            TempInput("Freezer 2", tempSet.freezer2) { onUpdate(tempSet.copy(freezer2 = it)) }
            TempInput("Chiller", tempSet.chiller) { onUpdate(tempSet.copy(chiller = it)) }
            TempInput("Drinks Fridge", tempSet.fridge1) { onUpdate(tempSet.copy(fridge1 = it)) }
            TempInput("Alcohol Fridge", tempSet.fridge2) { onUpdate(tempSet.copy(fridge2 = it)) }
        }
    }
}

@Composable
fun TempInput(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        trailingIcon = { Text("°C", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        singleLine = true
    )
}
