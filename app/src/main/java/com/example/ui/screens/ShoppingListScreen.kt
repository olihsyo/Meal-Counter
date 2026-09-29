package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.ExpenseCategory
import com.example.data.model.Member
import com.example.data.model.ShoppingListItem
import com.example.engine.CalculationEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShoppingListScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shoppingList by viewModel.shoppingList.collectAsState()
    val members by viewModel.members.collectAsState()
    val currentMess by viewModel.currentMess.collectAsState()
    val currency = currentMess?.currency ?: "৳"

    var showAddItemDialog by remember { mutableStateOf(false) }
    var itemToConvertToExpense by remember { mutableStateOf<ShoppingListItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shared Shopping List") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAddItemDialog = true },
                        modifier = Modifier.testTag("shopping_add_top_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Item")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddItemDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("shopping_fab_add")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Check items off when bought in the bazaar. Tap 'Add Expense' to record directly to mess accounts!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (shoppingList.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.ShoppingCart,
                        title = "Shopping List is Clean",
                        description = "Add required grocery items before heading to the market.",
                        actionButtonText = "Add Item",
                        onActionClick = { showAddItemDialog = true }
                    )
                }
            } else {
                items(shoppingList) { item ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isBought,
                                onCheckedChange = { viewModel.toggleShoppingItemBought(item.id) }
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.itemName,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (item.isBought) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Qty: ${item.quantity} • Added by ${item.addedByName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = { itemToConvertToExpense = item },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("convert_expense_button_${item.id}")
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Bought", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }

    // Add Shopping Item Dialog
    if (showAddItemDialog) {
        var name by remember { mutableStateOf("") }
        var quantity by remember { mutableStateOf("1 kg") }
        var estPriceText by remember { mutableStateOf("") }

        val suggestions = listOf("Rice", "Soybean Oil", "Eggs", "Onion", "Garlic", "Potatoes", "Chicken", "Fish", "Beef", "Lentils", "Salt", "Spices")

        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text("Add Shopping List Item") },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        placeholder = { Text("e.g. Miniket Rice, Eggs, Oil") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Suggestion Chips
                    Text("Quick Picks:", style = MaterialTheme.typography.labelSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        suggestions.take(6).forEach { chip ->
                            Surface(
                                onClick = { name = chip },
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Estimated Quantity (e.g. 2 kg, 1 Liter)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = estPriceText,
                        onValueChange = { estPriceText = it },
                        label = { Text("Estimated Cost (Optional ৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val price = estPriceText.toDoubleOrNull() ?: 0.0
                            viewModel.addShoppingItem(name.trim(), quantity.trim(), price, ExpenseCategory.GROCERY)
                            showAddItemDialog = false
                        }
                    }
                ) {
                    Text("Add to List")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddItemDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Convert Shopping Item To Expense Dialog
    if (itemToConvertToExpense != null) {
        val item = itemToConvertToExpense!!
        var actualAmountText by remember { mutableStateOf(if (item.estimatedPrice > 0.0) item.estimatedPrice.toString() else "") }
        var selectedPaidBy by remember { mutableStateOf(members.firstOrNull()) }
        var paidDropdownExpanded by remember { mutableStateOf(false) }
        var paymentMethod by remember { mutableStateOf("Cash") }

        AlertDialog(
            onDismissRequest = { itemToConvertToExpense = null },
            title = { Text("Record Bought Expense") },
            text = {
                Column {
                    Text("Converting '${item.itemName}' directly to Mess Expenses.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = actualAmountText,
                        onValueChange = { actualAmountText = it },
                        label = { Text("Actual Amount Paid (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ExposedDropdownMenuBox(
                        expanded = paidDropdownExpanded,
                        onExpandedChange = { paidDropdownExpanded = !paidDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPaidBy?.name ?: "Select Member",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Paid By") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paidDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = paidDropdownExpanded,
                            onDismissRequest = { paidDropdownExpanded = false }
                        ) {
                            members.forEach { mem ->
                                DropdownMenuItem(
                                    text = { Text(mem.name) },
                                    onClick = {
                                        selectedPaidBy = mem
                                        paidDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = actualAmountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0.0) {
                            viewModel.convertShoppingItemToExpense(item, amount, selectedPaidBy, paymentMethod)
                            itemToConvertToExpense = null
                        }
                    }
                ) {
                    Text("Save to Expenses")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { itemToConvertToExpense = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
