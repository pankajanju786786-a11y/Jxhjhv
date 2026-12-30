package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.GroceryRepository
import com.example.model.GroceryCategory
import com.example.model.GroceryProduct
import com.example.ui.components.ProductDetailSheet
import com.example.ui.components.ProfileAddressSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.GroceryListScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.state.GroceryViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.FreshCartTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class FreshCartTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    SHOP("shop", "Shop", Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    LIST("list", "List", Icons.Rounded.Checklist, Icons.Outlined.Checklist, "nav_list"),
    CART("cart", "Cart", Icons.Rounded.ShoppingBasket, Icons.Outlined.ShoppingBasket, "nav_cart"),
    ORDERS("orders", "Orders", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreshCartTheme {
                FreshCartAppRoot()
            }
        }
    }
}

@Composable
fun FreshCartAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            FreshCartAuthenticatedShell(
                userId = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty()
            )
        }
    }
}

@Composable
fun FreshCartAuthenticatedShell(
    userId: String,
    displayName: String,
    email: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GroceryViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GroceryViewModel(
                    repository = GroceryRepository(db),
                    currentUserId = userId,
                    userDisplayName = displayName,
                    userEmail = email
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val listState by viewModel.groceryListState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val listFilter by viewModel.selectedListFilter.collectAsStateWithLifecycle()
    val selectedSlot by viewModel.selectedDeliverySlot.collectAsStateWithLifecycle()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsStateWithLifecycle()
    val lastPlacedOrderNumber by viewModel.lastPlacedOrderNumber.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by remember { mutableStateOf(FreshCartTab.SHOP) }
    var inspectedProduct by remember { mutableStateOf<GroceryProduct?>(null) }
    var showProfileSheet by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val cartItems = (cartState as? UiState.Success)?.data.orEmpty()
    val favoriteIds = profile?.favoriteProductIds.orEmpty()
    val deliveryAddress = profile?.deliveryAddress.orEmpty()
    val deliveryNote = profile?.deliveryNote.orEmpty()
    val cartSummary = remember(cartItems) { viewModel.computeCartSummary(cartItems) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        FreshCartTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = cartSummary.totalUnits
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        FreshCartTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = cartSummary.totalUnits
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                when (currentTab) {
                    FreshCartTab.SHOP -> ShopScreen(
                        displayName = displayName,
                        deliveryAddress = deliveryAddress,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        cartItems = cartItems,
                        favoriteIds = favoriteIds,
                        onCategorySelected = viewModel::selectCategory,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onProductClick = { inspectedProduct = it },
                        onAddOrUpdateCart = viewModel::setCartQuantity,
                        onToggleFavorite = { viewModel.toggleFavorite(it, favoriteIds) },
                        onOpenProfileSheet = { showProfileSheet = true },
                        modifier = Modifier.weight(1f)
                    )

                    FreshCartTab.LIST -> GroceryListScreen(
                        listState = listState,
                        selectedFilter = listFilter,
                        onFilterSelected = viewModel::selectListFilter,
                        onAddItem = { name, cat, qty ->
                            viewModel.addGroceryListItem(name, cat, qty)
                        },
                        onToggleItem = viewModel::toggleGroceryListItem,
                        onDeleteItem = viewModel::deleteGroceryListItem,
                        onClearChecked = viewModel::clearCheckedItems,
                        onQuickAddCatalogToCart = { product ->
                            val existingQty = cartItems.firstOrNull { it.productId == product.id }?.quantity ?: 0L
                            viewModel.addProductToCart(product, existingQty, 1L)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    FreshCartTab.CART -> CartScreen(
                        cartState = cartState,
                        summary = cartSummary,
                        savedAddress = deliveryAddress,
                        selectedSlot = selectedSlot,
                        isPlacingOrder = isPlacingOrder,
                        lastPlacedOrderNumber = lastPlacedOrderNumber,
                        onSlotSelected = viewModel::selectDeliverySlot,
                        onUpdateQuantity = viewModel::setCartQuantity,
                        onRemoveItem = viewModel::removeFromCart,
                        onPlaceOrder = viewModel::placeOrder,
                        onBrowseShop = { currentTab = FreshCartTab.SHOP },
                        onViewOrders = { currentTab = FreshCartTab.ORDERS },
                        onDismissConfirmation = viewModel::clearLastPlacedOrder,
                        modifier = Modifier.weight(1f)
                    )

                    FreshCartTab.ORDERS -> OrdersScreen(
                        ordersState = ordersState,
                        favoriteIds = favoriteIds,
                        cartItems = cartItems,
                        onReorder = { order ->
                            viewModel.reorder(order)
                            currentTab = FreshCartTab.CART
                        },
                        onCancelOrder = viewModel::cancelOrder,
                        onProductClick = { inspectedProduct = it },
                        onAddOrUpdateCart = viewModel::setCartQuantity,
                        onToggleFavorite = { viewModel.toggleFavorite(it, favoriteIds) },
                        onBrowseShop = { currentTab = FreshCartTab.SHOP },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    val product = inspectedProduct
    if (product != null) {
        val currentQty = cartItems.firstOrNull { it.productId == product.id }?.quantity ?: 0L
        ProductDetailSheet(
            product = product,
            cartQuantity = currentQty,
            isFavorite = favoriteIds.contains(product.id),
            onDismiss = { inspectedProduct = null },
            onAddToCart = { qty -> viewModel.setCartQuantity(product, qty) },
            onToggleFavorite = { viewModel.toggleFavorite(product, favoriteIds) },
            onAddToList = {
                viewModel.addGroceryListItem(
                    name = product.name,
                    category = product.category,
                    quantityLabel = product.unit,
                    catalogProductId = product.id
                )
            }
        )
    }

    if (showProfileSheet) {
        ProfileAddressSheet(
            displayName = displayName,
            email = email,
            currentAddress = deliveryAddress,
            currentNote = deliveryNote,
            onDismiss = { showProfileSheet = false },
            onSaveAddress = viewModel::saveDeliveryAddress,
            onSignOut = {
                signOut(credentialManager = credentialManager, scope = scope)
            }
        )
    }
}

@Composable
private fun TabIconWithBadge(
    tab: FreshCartTab,
    selected: Boolean,
    cartCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (tab == FreshCartTab.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(if (cartCount > 99) "99+" else cartCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
