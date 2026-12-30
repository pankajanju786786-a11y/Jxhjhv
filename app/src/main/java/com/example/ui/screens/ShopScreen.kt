package com.example.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GroceryCatalog
import com.example.model.CartItem
import com.example.model.GroceryCategory
import com.example.model.GroceryProduct
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FreshAsyncImage
import com.example.ui.components.ProductCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.DealBadgeAmber

@Composable
fun ShopScreen(
    displayName: String,
    deliveryAddress: String,
    selectedCategory: GroceryCategory?,
    searchQuery: String,
    cartItems: List<CartItem>,
    favoriteIds: List<String>,
    onCategorySelected: (GroceryCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onProductClick: (GroceryProduct) -> Unit,
    onAddOrUpdateCart: (GroceryProduct, Long) -> Unit,
    onToggleFavorite: (GroceryProduct) -> Unit,
    onOpenProfileSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartQtyById = remember(cartItems) {
        cartItems.associate { it.productId to it.quantity }
    }

    val filteredProducts by remember(selectedCategory, searchQuery) {
        derivedStateOf {
            GroceryCatalog.products.filter { product ->
                val matchesCat = selectedCategory == null || product.category == selectedCategory
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    product.name.contains(q, ignoreCase = true) ||
                    product.category.label.contains(q, ignoreCase = true) ||
                    product.origin.contains(q, ignoreCase = true)
                matchesCat && matchesQuery
            }
        }
    }

    val firstName = displayName.trim().substringBefore(" ").ifBlank { "there" }
    val showingBrowseOverview = searchQuery.isBlank() && selectedCategory == null

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header row
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FreshCart",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenProfileSheet)
                            .testTag("delivery_address_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = deliveryAddress.ifBlank { "Set delivery address" },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Change address",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenProfileSheet,
                    modifier = Modifier.testTag("profile_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Account and delivery settings",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Search input
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search produce, bakery, pantry…",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        // Editorial Hero Harvest Banner
        if (showingBrowseOverview) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onCategorySelected(GroceryCategory.PRODUCE) }
                        .testTag("hero_harvest_banner")
                ) {
                    FreshAsyncImage(
                        resId = R.drawable.img_hero_harvest_1798629641837,
                        contentDescription = "Weekly harvest banner",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF132D22).copy(alpha = 0.88f),
                                        Color(0xFF132D22).copy(alpha = 0.45f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp)
                            .fillMaxWidth(0.7f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = DealBadgeAmber,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "FREE DELIVERY $35+",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Good morning, $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFAF7F1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Peak-season produce & warm sourdough picked fresh today.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE5EEE8)
                        )
                    }
                }
            }
        }

        // Category pills horizontal strip
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    CategoryPill(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = { onCategorySelected(null) },
                        modifier = Modifier.testTag("cat_chip_all")
                    )
                }
                items(GroceryCategory.storefrontTabs) { cat ->
                    CategoryPill(
                        label = cat.label,
                        selected = selectedCategory == cat,
                        icon = categoryIcon(cat),
                        onClick = { onCategorySelected(cat) },
                        modifier = Modifier.testTag("cat_chip_${cat.name.lowercase()}")
                    )
                }
            }
        }

        // Visual Aisle Showcase cards
        if (showingBrowseOverview) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Shop by Aisle",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            AisleShowcaseCard(
                                title = "Farm Produce",
                                subtitle = "6 organic picks",
                                imageRes = R.drawable.img_cat_produce_1798629643088,
                                onClick = { onCategorySelected(GroceryCategory.PRODUCE) }
                            )
                        }
                        item {
                            AisleShowcaseCard(
                                title = "Dairy & Bakery",
                                subtitle = "Fresh this morning",
                                imageRes = R.drawable.img_cat_dairy_bakery_1798629641387,
                                onClick = { onCategorySelected(GroceryCategory.BAKERY) }
                            )
                        }
                        item {
                            AisleShowcaseCard(
                                title = "Pantry Staples",
                                subtitle = "Oils, honey & pasta",
                                imageRes = R.drawable.img_cat_pantry_essentials_1798629642922,
                                onClick = { onCategorySelected(GroceryCategory.PANTRY) }
                            )
                        }
                    }
                }
            }
        }

        // Section heading
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        searchQuery.isNotBlank() -> "Results for \"${searchQuery.trim()}\""
                        selectedCategory != null -> selectedCategory.label
                        else -> "Market Favorites"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${filteredProducts.size} items",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (filteredProducts.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching groceries",
                    subtitle = "Try clearing your search or switching to another aisle.",
                    actionLabel = "Show All Items",
                    onAction = {
                        onSearchQueryChange("")
                        onCategorySelected(null)
                    }
                )
            }
        } else {
            items(filteredProducts, key = { it.id }) { product ->
                val qty = cartQtyById[product.id] ?: 0L
                ProductCard(
                    product = product,
                    cartQuantity = qty,
                    isFavorite = favoriteIds.contains(product.id),
                    onCardClick = { onProductClick(product) },
                    onIncrement = { onAddOrUpdateCart(product, qty + 1L) },
                    onDecrement = { onAddOrUpdateCart(product, qty - 1L) },
                    onToggleFavorite = { onToggleFavorite(product) }
                )
            }
        }
    }
}

@Composable
private fun AisleShowcaseCard(
    title: String,
    subtitle: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(172.dp)
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        FreshAsyncImage(
            resId = imageRes,
            contentDescription = title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF10281E).copy(alpha = 0.84f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD9EAE0),
                maxLines = 1
            )
        }
    }
}
