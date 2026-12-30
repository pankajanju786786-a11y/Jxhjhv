package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GroceryCatalog
import com.example.model.CartItem
import com.example.model.GroceryOrder
import com.example.model.GroceryProduct
import com.example.model.OrderStatus
import com.example.model.formatCents
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProductCard
import com.example.ui.state.UiState
import com.example.ui.theme.CancelledBg
import com.example.ui.theme.CancelledRed
import com.example.ui.theme.DeliveredBg
import com.example.ui.theme.DeliveredGreen
import com.example.ui.theme.OutForDeliveryBg
import com.example.ui.theme.OutForDeliveryBlue
import com.example.ui.theme.PreparingAmber
import com.example.ui.theme.PreparingBg
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OrdersScreen(
    ordersState: UiState<List<GroceryOrder>>,
    favoriteIds: List<String>,
    cartItems: List<CartItem>,
    onReorder: (GroceryOrder) -> Unit,
    onCancelOrder: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onAddOrUpdateCart: (GroceryProduct, Long) -> Unit,
    onToggleFavorite: (GroceryProduct) -> Unit,
    onBrowseShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val cartQtyById = remember(cartItems) { cartItems.associate { it.productId to it.quantity } }
    val favoriteProducts = remember(favoriteIds) {
        favoriteIds.mapNotNull { GroceryCatalog.findById(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Orders & Saved",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tab_orders_history")
                ) {
                    Text("Orders")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tab_saved_items")
                ) {
                    Text("Saved (${favoriteProducts.size})")
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            when (ordersState) {
                UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Error -> {
                    EmptyStateCard(
                        icon = Icons.Outlined.ReceiptLong,
                        title = "Couldn't load orders",
                        subtitle = ordersState.message
                    )
                }

                is UiState.Success -> {
                    val orders = ordersState.data
                    if (orders.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Outlined.ReceiptLong,
                            title = "No orders yet",
                            subtitle = "Once you place an order, track delivery updates and reorder in one tap.",
                            actionLabel = "Start Shopping",
                            onAction = onBrowseShop
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(orders, key = { it.id }) { order ->
                                OrderCard(
                                    order = order,
                                    onReorder = { onReorder(order) },
                                    onCancel = { onCancelOrder(order.id) }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(20.dp)) }
                        }
                    }
                }
            }
        } else {
            if (favoriteProducts.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "No saved items yet",
                    subtitle = "Tap the heart icon on any grocery item to keep it handy for quick reordering.",
                    actionLabel = "Explore Market",
                    onAction = onBrowseShop
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favoriteProducts, key = { it.id }) { product ->
                        val qty = cartQtyById[product.id] ?: 0L
                        ProductCard(
                            product = product,
                            cartQuantity = qty,
                            isFavorite = true,
                            onCardClick = { onProductClick(product) },
                            onIncrement = { onAddOrUpdateCart(product, qty + 1L) },
                            onDecrement = { onAddOrUpdateCart(product, qty - 1L) },
                            onToggleFavorite = { onToggleFavorite(product) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: GroceryOrder,
    onReorder: () -> Unit,
    onCancel: () -> Unit
) {
    val status = order.parsedStatus
    val (bg, fg) = when (status) {
        OrderStatus.PREPARING -> PreparingBg to PreparingAmber
        OrderStatus.OUT_FOR_DELIVERY -> OutForDeliveryBg to OutForDeliveryBlue
        OrderStatus.DELIVERED -> DeliveredBg to DeliveredGreen
        OrderStatus.CANCELLED -> CancelledBg to CancelledRed
    }
    val dateLabel = remember(order.createdAt) {
        val date = order.createdAt?.toDate() ?: return@remember "Just now"
        SimpleDateFormat("MMM d, h:mm a", Locale.US).format(date)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.orderNumber}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(color = bg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = status.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = order.itemSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${order.deliverySlot} • ${order.deliveryAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.itemCount} item(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCents(order.totalCents),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (status == OrderStatus.PREPARING) {
                        TextButton(
                            onClick = onCancel,
                            colors = ButtonDefaults.textButtonColors(contentColor = CancelledRed),
                            modifier = Modifier.testTag("cancel_order_${order.orderNumber}")
                        ) {
                            Text("Cancel")
                        }
                    }
                    FilledTonalButton(
                        onClick = onReorder,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("reorder_${order.orderNumber}")
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reorder")
                    }
                }
            }
        }
    }
}
