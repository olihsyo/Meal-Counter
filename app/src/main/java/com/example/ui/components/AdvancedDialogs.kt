package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Member
import com.example.engine.CalculationEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGuestMealDialog(
    members: List<Member>,
    onDismiss: () -> Unit,
    onSave: (guestName: String, hostMember: Member, dateStr: String, count: Double, note: String) -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var guestName by remember { mutableStateOf("") }
    var selectedHostMember by remember { mutableStateOf(members.firstOrNull()) }
    var memberDropdownExpanded by remember { mutableStateOf(false) }
    var dateStr by remember { mutableStateOf(today) }
    var mealCount by remember { mutableDoubleStateOf(1.0) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Guest Meal (মেহমান মিল)") },
        text = {
            Column {
                OutlinedTextField(
                    value = guestName,
                    onValueChange = { guestName = it },
                    label = { Text("Guest Name / Relation") },
                    placeholder = { Text("e.g. Uncle Faruk, Friend Tanvir") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = memberDropdownExpanded,
                    onExpandedChange = { memberDropdownExpanded = !memberDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedHostMember?.name ?: "Select Host Member",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Host Member (কার মেহমান)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = memberDropdownExpanded,
                        onDismissRequest = { memberDropdownExpanded = false }
                    ) {
                        members.forEach { mem ->
                            DropdownMenuItem(
                                text = { Text(mem.name) },
                                onClick = {
                                    selectedHostMember = mem
                                    memberDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Guest Meal Count: ${CalculationEngine.formatMeals(mealCount)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5, 1.0, 1.5, 2.0, 3.0).forEach { cnt ->
                        val isSelected = mealCount == cnt
                        Surface(
                            onClick = { mealCount = cnt },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = CalculationEngine.formatMeals(cnt),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val host = selectedHostMember ?: return@Button
                    if (guestName.isNotBlank()) {
                        onSave(guestName.trim(), host, dateStr, mealCount, note.trim())
                    }
                }
            ) {
                Text("Add Guest Meal")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun MealOffOnQuickDialog(
    currentMemberName: String,
    onDismiss: () -> Unit,
    onSubmitRequest: (mealType: String, isEating: Boolean, dateStr: String) -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var dateStr by remember { mutableStateOf(today) }

    var breakfastEating by remember { mutableStateOf(true) }
    var lunchEating by remember { mutableStateOf(true) }
    var dinnerEating by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Meal Off / On Request") },
        text = {
            Column {
                Text(
                    text = "Adjust your daily meals. (Cutoff: Lunch at 10 AM, Dinner at 6 PM)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                MealSwitchRow(
                    label = "Breakfast (সকাল)",
                    isChecked = breakfastEating,
                    onCheckedChange = { breakfastEating = it }
                )
                Spacer(modifier = Modifier.height(8.dp))

                MealSwitchRow(
                    label = "Lunch (দুপুর)",
                    isChecked = lunchEating,
                    onCheckedChange = { lunchEating = it }
                )
                Spacer(modifier = Modifier.height(8.dp))

                MealSwitchRow(
                    label = "Dinner (রাত)",
                    isChecked = dinnerEating,
                    onCheckedChange = { dinnerEating = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmitRequest("BREAKFAST", breakfastEating, dateStr)
                    onSubmitRequest("LUNCH", lunchEating, dateStr)
                    onSubmitRequest("DINNER", dinnerEating, dateStr)
                    onDismiss()
                }
            ) {
                Text("Update My Meals")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun MealSwitchRow(
    label: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
            Text(
                text = if (isChecked) "Meal is ON (Taking meal)" else "Meal is OFF (Skipped)",
                style = MaterialTheme.typography.labelSmall,
                color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
    }
}
