package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.ItemEntity
import com.example.ui.components.CategoryIconHelper
import com.example.ui.components.HeaderControlButtons
import com.example.ui.viewmodel.ManagementViewModel
import com.example.util.ProductUnit
import com.example.util.currentStrings
import com.example.util.formatMMK

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsManagementScreen(
    viewModel: ManagementViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val strings = currentStrings

    var showAddEditDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ItemEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<ItemEntity?>(null) }

    // Dialog state
    var dialogName by remember { mutableStateOf("") }
    var dialogPrice by remember { mutableStateOf("") }
    var dialogUnit by remember { mutableStateOf("ပိဿာ") }
    var dialogCategoryId by remember { mutableStateOf<Long>(1) }

    fun openEdit(item: ItemEntity) {
        itemToEdit = item
        dialogName = item.name
        dialogPrice = if (item.lastKnownPrice > 0) item.lastKnownPrice.toInt().toString() else ""
        dialogUnit = item.unit.ifEmpty { "ပိဿာ" }
        dialogCategoryId = item.categoryId
        showAddEditDialog = true
    }

    fun openAdd() {
        itemToEdit = null
        dialogName = ""
        dialogPrice = ""
        dialogUnit = "ပိဿာ"
        dialogCategoryId = uiState.categories.firstOrNull()?.id ?: 1
        showAddEditDialog = true
    }

    // Delete Confirmation Dialog
    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text(strings.deleteItemTitle) },
            text = { Text(strings.deleteItemDesc) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteItem(item.id)
                        itemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.deleteBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    // Add / Edit Dialog
    if (showAddEditDialog) {
        AlertDialog(
            onDismissRequest = { showAddEditDialog = false },
            title = { Text(if (itemToEdit != null) strings.editItem else strings.addNewItem) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dialogName,
                        onValueChange = { dialogName = it },
                        label = { Text(strings.itemNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dialog_item_name_input")
                    )

                    OutlinedTextField(
                        value = dialogPrice,
                        onValueChange = { dialogPrice = it },
                        label = { Text(strings.defaultPriceLabel) },
                        leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dialog_item_price_input")
                    )

                    Text(
                        text = strings.unitLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ProductUnit.ALL_UNITS) { unit ->
                            val unitName = ProductUnit.getDisplayName(unit.myanmarLabel)
                            val isSelected = dialogUnit == unit.myanmarLabel || dialogUnit == unit.englishLabel || dialogUnit == unit.code
                            FilterChip(
                                selected = isSelected,
                                onClick = { dialogUnit = unit.myanmarLabel },
                                label = { Text(unitName) }
                            )
                        }
                    }

                    Text(
                        text = strings.categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.categories) { cat ->
                            val isSelected = dialogCategoryId == cat.id
                            val spec = CategoryIconHelper.getSpec(cat.iconName)
                            FilterChip(
                                selected = isSelected,
                                onClick = { dialogCategoryId = cat.id },
                                label = { Text("${spec.emoji} ${CategoryIconHelper.getDisplayName(cat.name)}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = spec.color.copy(alpha = 0.25f),
                                    selectedLabelColor = spec.color
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = dialogPrice.toDoubleOrNull() ?: 0.0
                        if (dialogName.isNotBlank()) {
                            viewModel.saveItem(dialogName, dialogCategoryId, price, dialogUnit, itemToEdit?.id ?: 0) {
                                showAddEditDialog = false
                            }
                        }
                    },
                    enabled = dialogName.isNotBlank()
                ) {
                    Text(strings.saveBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEditDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = strings.itemsManagementTitle,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        HeaderControlButtons(modifier = Modifier.padding(end = 8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                AnimatedVisibility(visible = uiState.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { openAdd() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_item_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("items_catalog_search_input")
            )

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == null,
                        onClick = { viewModel.onCategoryFilterSelect(null) },
                        label = { Text("All 🌐") }
                    )
                }
                items(uiState.categories) { cat ->
                    val isSelected = selectedCategoryFilter == cat.id
                    val spec = CategoryIconHelper.getSpec(cat.iconName)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onCategoryFilterSelect(cat.id) },
                        label = { Text("${spec.emoji} ${CategoryIconHelper.getDisplayName(cat.name)}") }
                    )
                }
            }

            // Items List
            if (uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.noTripsTitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.items) { item ->
                        val category = uiState.categories.find { it.id == item.categoryId }
                        val spec = CategoryIconHelper.getSpec(category?.iconName ?: "vegetables")
                        val catDisplayName = CategoryIconHelper.getDisplayName(category?.name ?: "Vegetables")
                        val unitDisplay = ProductUnit.getDisplayName(item.unit)

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = spec.color.copy(alpha = 0.2f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = spec.emoji, fontSize = 20.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "$catDisplayName • ",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = spec.color
                                            )
                                            Text(
                                                text = "${formatMMK(item.lastKnownPrice)} / $unitDisplay",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Row {
                                    IconButton(onClick = { openEdit(item) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { itemToDelete = item }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
