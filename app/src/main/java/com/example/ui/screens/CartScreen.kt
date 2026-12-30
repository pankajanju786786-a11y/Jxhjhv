package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GroceryCatalog
import com.example.model.CartItem
import com.example.model.GroceryCategory
import com.example.model.GroceryProduct
import com.example.model.formatCents
import com.example.ui.components.CategoryPill
import com.example.ui.components.CompactQuantityPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FreshAsyncImage
import com.example.ui.components.categoryTint
import com.example.ui.state.CartSummary
import com.example.ui.state.UiState
import com.example.ui.theme.DeliveredBg
import com.example.ui.theme.DeliveredGreen

@Composable
fun CartScreen(
    cartState: UiState<List<CartItem>>,
    summary: CartSummary,
    savedAddress: String,
    selectedSlot: String,
    isPlacingOrder: Boolean,
    lastPlacedOrderNumber: String?,
    onSlotSelected: (String) -> Unit,
    onUpdateQuantity: (GroceryProduct, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    onPlaceOrder: (List<CartItem>, String) -> Unit,
    onBrowseShop: () -> Unit,
    onViewOrders: () -> Unit,
    onDismissConfirmation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var addressInput by remember(savedAddress) { mutableStateOf(savedAddress) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Your Basket",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (summary.totalUnits > 0) "${summary.totalUnits} item(s) ready for checkout" else "Fill your basket with fresh market picks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Order confirmation banner
        item {
            AnimatedVisibility(visible = lastPlacedOrderNumber != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DeliveredBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DeliveredGreen,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = "Order ${lastPlacedOrderNumber.orEmpty()} placed!",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DeliveredGreen
                                )
                                Text(
                                    text = "Our shoppers are hand-picking your groceries now.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeliveredGreen
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onDismissConfirmation()
                                    onViewOrders()
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("track_order_btn")
                            ) {
                                Text("View Orders")
                            }
                        }
                    }
                }
            }
        }

        when (cartState) {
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
                        icon = Icons.Outlined.ShoppingBasket,
                        title = "Couldn't load basket",
                        subtitle = cartState.message
                    )
                }
            }

            is UiState.Success -> {
                val items = cartState.data
                if (items.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.ShoppingBasket,
                            title = "Your basket is waiting",
                            subtitle = "Explore seasonal produce, bakery loaves, and pantry staples to start an order.",
                            actionLabel = "Browse Groceries",
                            onAction = onBrowseShop
                        )
                    }
                } else {
                    // Free delivery progress bar
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    val msg = if (summary.amountToFreeDeliveryCents == 0L) {
                                        "You unlocked FREE delivery!"
                                    } else {
                                        "Add ${formatCents(summary.amountToFreeDeliveryCents)} more for FREE delivery"
                                    }
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { summary.freeDeliveryProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Line items
                    items(items, key = { it.productId }) { cartItem ->
                        CartItemRow(
                            item = cartItem,
                            onUpdateQuantity = { nextQty ->
                                val product = GroceryCatalog.findById(cartItem.productId)
                                    ?: GroceryProduct(
                                        id = cartItem.productId,
                                        name = cartItem.name,
                                        category = GroceryCategory.fromLabel(cartItem.category),
                                        unit = cartItem.unit,
                                        priceCents = cartItem.priceCents,
                                        origin = "",
                                        description = "",
                                        rating = 4.8
                                    )
                                onUpdateQuantity(product, nextQty)
                            },
                            onRemove = { onRemoveItem(cartItem.productId) }
                        )
                    }

                    // Delivery Window selector
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Delivery Window",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(GroceryCatalog.deliverySlots) { slot ->
                                        CategoryPill(
                                            label = slot,
                                            selected = selectedSlot == slot,
                                            onClick = { onSlotSelected(slot) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = addressInput,
                                    onValueChange = { if (it.length <= 200) addressInput = it },
                                    label = { Text("Delivery address") },
                                    placeholder = { Text("Enter street address & apt") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.LocationOn, contentDescription = null)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("checkout_address_input")
                                )
                            }
                        }
                    }

                    // Order Summary + Place Order
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryRow("Subtotal", formatCents(summary.subtotalCents))
                                SummaryRow(
                                    "Delivery",
                                    if (summary.deliveryFeeCents == 0L) "FREE" else formatCents(summary.deliveryFeeCents)
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = formatCents(summary.totalCents),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onPlaceOrder(items, addressInput) },
                                    enabled = !isPlacingOrder && addressInput.isNotBlank(),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("place_order_button")
                                ) {
                                    if (isPlacingOrder) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("Placing Order…")
                                    } else {
                                        Text("Place Order • ${formatCents(summary.totalCents)}")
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

@Composable
private fun CartItemRow(
    item: CartItem,
    onUpdateQuantity: (Long) -> Unit,
    onRemove: () -> Unit
) {
    val product = remember(item.productId) { GroceryCatalog.findById(item.productId) }
    val cat = GroceryCategory.fromLabel(item.category)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_row_${item.productId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(categoryTint(cat))
            ) {
                if (product?.imageRes != null) {
                    FreshAsyncImage(
                        resId = product.imageRes,
                        contentDescription = item.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.unit,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatCents(item.priceCents * item.quantity),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("cart_remove_${item.productId}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove ${item.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                CompactQuantityPill(
                    quantity = item.quantity,
                    productName = item.name,
                    onDecrement = { onUpdateQuantity(item.quantity - 1L) },
                    onIncrement = { onUpdateQuantity(item.quantity + 1L) },
                    testTagPrefix = "cart_qty_${item.productId}"
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (value == "FREE") DeliveredGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}
