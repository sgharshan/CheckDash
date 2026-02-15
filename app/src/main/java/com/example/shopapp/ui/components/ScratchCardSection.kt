package com.example.shopapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.shopapp.data.ScratchCard

@Composable
fun ScratchCardSection(
    scratchCards: List<ScratchCard>,
    onUpdateCard: (Int, (ScratchCard) -> ScratchCard) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Scratch cards", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))

        scratchCards.forEach { card ->
            ScratchCardRow(card = card, onUpdate = { update -> onUpdateCard(card.index, update) })
        }
    }
}

@Composable
fun ScratchCardRow(
    card: ScratchCard,
    onUpdate: ((ScratchCard) -> ScratchCard) -> Unit
) {
    androidx.compose.material3.OutlinedCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = androidx.compose.material3.CardDefaults.outlinedCardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header: Name + Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    "Card ${card.index}", 
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                androidx.compose.material3.Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = androidx.compose.foundation.shape.CircleShape
                ) {
                    Text(
                        "£${card.price}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

            // Main Inputs
            Row(
                modifier = Modifier.fillMaxWidth(), 
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = card.opening?.toString() ?: "",
                    onValueChange = { 
                        val newVal = it.toIntOrNull()
                        onUpdate { it.copy(opening = newVal) } 
                    },
                    label = { Text("Opening") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                )
                
                // Show Closing only if not pack finished (implied logic usually, but let's keep it visible but maybe disabled if pack finished? Or just keep as is for flexibility)
                // If Pack Finished, maybe we don't need closing? User said "if slot empty add 1" which implies closing is irrelevant or 0? 
                // Let's keep it simple: Standard Inputs.
                if (!card.isPackFinished) {
                    OutlinedTextField(
                        value = card.closing?.toString() ?: "",
                        onValueChange = { 
                            val newVal = it.toIntOrNull()
                            onUpdate { it.copy(closing = newVal) } 
                        },
                        label = { Text("Closing") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    )
                } else {
                     // Placeholder for alignment
                     androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f))
                }
            }
            
            // Toggles
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                 androidx.compose.material3.FilterChip(
                     selected = card.isPackFinished,
                     onClick = { onUpdate { it.copy(isPackFinished = !card.isPackFinished) } },
                     label = { Text("Pack Empty") },
                     leadingIcon = if (card.isPackFinished) {
                         { androidx.compose.material3.Icon(Icons.Default.Check, null) }
                     } else null
                 )
                 
                 androidx.compose.material3.FilterChip(
                     selected = card.isRestocked,
                     onClick = { onUpdate { it.copy(isRestocked = !card.isRestocked) } },
                     label = { Text("Restocked") },
                     leadingIcon = if (card.isRestocked) {
                         { androidx.compose.material3.Icon(Icons.Default.Add, null) }
                     } else null
                 )
            }
            
            // Restock Input Animation
            androidx.compose.animation.AnimatedVisibility(visible = card.isRestocked) {
                 OutlinedTextField(
                    value = card.newPackOpening?.toString() ?: "",
                    onValueChange = { 
                        val newVal = it.toIntOrNull()
                        onUpdate { it.copy(newPackOpening = newVal) } 
                    },
                    label = { Text("New Pack Opening") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha=0.1f)
                    )
                )
            }

            androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Sold: ${card.sold}", 
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    "Total: £${card.total}", 
                    style = MaterialTheme.typography.titleMedium, 
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
        }
    }
}
