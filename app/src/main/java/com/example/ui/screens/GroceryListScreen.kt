package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GroceryCatalog
import com.example.model.GroceryCategory
import com.example.model.GroceryListItem
import com.example.model.GroceryProduct
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.categoryTint
import com.example.ui.state.ListFilter
import com.example.ui.state.UiState

@Composable
fun GroceryListScreen(
    listState: UiState<List<GroceryListItem>>,
    selectedFilter: ListFilter,
    onFilterSelected: (ListFilter) -> Unit,
    onAddItem: (name: String, category: GroceryCategory, qtyLabel: String) -> Unit,
    onToggleItem: (GroceryListItem) -> Unit,
    onDeleteItem: (GroceryListItem) -> Unit,
    onClearChecked: (List<GroceryListItem>) -> Unit,
    onQuickAddCatalogToCart: (GroceryProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    var itemName by remember { mutableStateOf("") }
    var qtyLabel by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GroceryCategory.PRODUCE) }

    val allItems = (listState as? UiState.Success)?.data.orEmpty()
    val checkedCount = allItems.count { it.checked }
    val filteredItems = remember(allItems, selectedFilter) {
        when (selectedFilter) {
            ListFilter.ALL -> allItems
            ListFilter.TO_BUY -> allItems.filter { !it.checked }
            ListFilter.CHECKED -> allItems.filter { it.checked }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Grocery List",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Synced across all your devices",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (checkedCount > 0) {
                    TextButton(
                        onClick = { onClearChecked(allItems) },
                        modifier = Modifier.testTag("clear_checked_btn")
                    ) {
                        Text("Clear ($checkedCount)")
                    }
                }
            }
        }

        // Progress card when items exist
        if (allItems.isNotEmpty()) {
            item {
                val progress = checkedCount.toFloat() / allItems.size.toFloat()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$checkedCount of ${allItems.size} picked up",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Quick Add Form Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Add to your list",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = { if (it.length <= 100) itemName = it },
                            placeholder = { Text("Item (e.g., Avocados)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("list_item_name_input")
                        )
                        OutlinedTextField(
                            value = qtyLabel,
                            onValueChange = { if (it.length <= 40) qtyLabel = it },
                            placeholder = { Text("Qty") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("list_item_qty_input")
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(GroceryCategory.storefrontTabs) { cat ->
                            CategoryPill(
                                label = cat.label,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (itemName.isNotBlank()) {
                                onAddItem(itemName, selectedCategory, qtyLabel)
                                itemName = ""
                                qtyLabel = ""
                            }
                        },
                        enabled = itemName.isNotBlank(),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_list_item_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Item")
                    }
                }
            }
        }

        // Filter row
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ListFilter.entries.forEach { filter ->
                    CategoryPill(
                        label = filter.label,
                        selected = selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        modifier = Modifier.testTag("list_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        when (listState) {
            UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Checklist,
                        title = "Couldn't load list",
                        subtitle = listState.message
                    )
                }
            }

            is UiState.Success -> {
                if (filteredItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Checklist,
                            title = if (allItems.isEmpty()) "Your list is empty" else "Nothing in ${selectedFilter.label}",
                            subtitle = if (allItems.isEmpty()) {
                                "Add weekly staples above or save items straight from the Shop tab."
                            } else {
                                "Switch filters to see the rest of your grocery list."
                            }
                        )
                    }
                } else {
                    items(filteredItems, key = { it.id }) { item ->
                        GroceryChecklistRow(
                            item = item,
                            onToggle = { onToggleItem(item) },
                            onDelete = { onDeleteItem(item) },
                            onQuickAddToCart = {
                                val matched = if (item.catalogProductId.isNotBlank()) {
                                    GroceryCatalog.findById(item.catalogProductId)
                                } else {
                                    GroceryCatalog.findMatchingCatalogProduct(item.name)
                                }
                                if (matched != null) onQuickAddCatalogToCart(matched)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroceryChecklistRow(
    item: GroceryListItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onQuickAddToCart: () -> Unit
) {
    val category = GroceryCategory.fromLabel(item.category)
    val matchedProduct = remember(item.catalogProductId, item.name) {
        if (item.catalogProductId.isNotBlank()) {
            GroceryCatalog.findById(item.catalogProductId)
        } else {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (item.checked) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = if (item.checked) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("list_row_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.testTag("list_toggle_${item.id}")
            ) {
                Icon(
                    imageVector = if (item.checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (item.checked) "Mark ${item.name} not done" else "Mark ${item.name} picked up",
                    tint = if (item.checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (item.checked) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(categoryTint(category), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (item.quantityLabel.isNotBlank()) {
                        Text(
                            text = item.quantityLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedVisibility(visible = matchedProduct != null && !item.checked) {
                IconButton(
                    onClick = onQuickAddToCart,
                    modifier = Modifier.testTag("list_add_cart_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddShoppingCart,
                        contentDescription = "Add ${item.name} to cart",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("list_delete_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete ${item.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
