package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GroceryCatalog
import com.example.data.GroceryRepository
import com.example.model.CartItem
import com.example.model.FREE_DELIVERY_THRESHOLD_CENTS
import com.example.model.GroceryCategory
import com.example.model.GroceryListItem
import com.example.model.GroceryOrder
import com.example.model.GroceryProduct
import com.example.model.STANDARD_DELIVERY_FEE_CENTS
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CartSummary(
    val items: List<CartItem> = emptyList(),
    val totalUnits: Int = 0,
    val subtotalCents: Long = 0L,
    val deliveryFeeCents: Long = 0L,
    val totalCents: Long = 0L,
    val amountToFreeDeliveryCents: Long = FREE_DELIVERY_THRESHOLD_CENTS
) {
    val freeDeliveryProgress: Float
        get() = (subtotalCents.toFloat() / FREE_DELIVERY_THRESHOLD_CENTS.toFloat()).coerceIn(0f, 1f)
}

enum class ListFilter(val label: String) {
    ALL("All"),
    TO_BUY("To Buy"),
    CHECKED("Checked")
}

class GroceryViewModel(
    private val repository: GroceryRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<GroceryCategory?>(null)
    val selectedCategory: StateFlow<GroceryCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedListFilter = MutableStateFlow(ListFilter.ALL)
    val selectedListFilter: StateFlow<ListFilter> = _selectedListFilter.asStateFlow()

    private val _selectedDeliverySlot = MutableStateFlow(GroceryCatalog.deliverySlots.first())
    val selectedDeliverySlot: StateFlow<String> = _selectedDeliverySlot.asStateFlow()

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder: StateFlow<Boolean> = _isPlacingOrder.asStateFlow()

    private val _lastPlacedOrderNumber = MutableStateFlow<String?>(null)
    val lastPlacedOrderNumber: StateFlow<String?> = _lastPlacedOrderNumber.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError("profile", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val cartState: StateFlow<UiState<List<CartItem>>> = repository.observeCart(currentUserId)
        .map<List<CartItem>, UiState<List<CartItem>>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError("cart", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val groceryListState: StateFlow<UiState<List<GroceryListItem>>> = repository.observeGroceryList(currentUserId)
        .map<List<GroceryListItem>, UiState<List<GroceryListItem>>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError("grocery list", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val ordersState: StateFlow<UiState<List<GroceryOrder>>> = repository.observeOrders(currentUserId)
        .map<List<GroceryOrder>, UiState<List<GroceryOrder>>> { UiState.Success(it) }
        .catch { error -> emit(handleStreamError("orders", error)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, userDisplayName)
        }
    }

    private fun <T> handleStreamError(label: String, error: Throwable): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        return UiState.Error(rootError.localizedMessage ?: "Failed to load $label.")
    }

    fun selectCategory(category: GroceryCategory?) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectListFilter(filter: ListFilter) {
        _selectedListFilter.value = filter
    }

    fun selectDeliverySlot(slot: String) {
        _selectedDeliverySlot.value = slot
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrderNumber.value = null
    }

    fun computeCartSummary(items: List<CartItem>): CartSummary {
        val totalUnits = items.sumOf { it.quantity }.toInt()
        val subtotal = items.sumOf { (it.priceCents * it.quantity).coerceAtLeast(0L) }
        val fee = if (subtotal == 0L || subtotal >= FREE_DELIVERY_THRESHOLD_CENTS) 0L else STANDARD_DELIVERY_FEE_CENTS
        val remaining = (FREE_DELIVERY_THRESHOLD_CENTS - subtotal).coerceAtLeast(0L)
        return CartSummary(
            items = items,
            totalUnits = totalUnits,
            subtotalCents = subtotal,
            deliveryFeeCents = fee,
            totalCents = subtotal + fee,
            amountToFreeDeliveryCents = remaining
        )
    }

    fun setCartQuantity(product: GroceryProduct, quantity: Long) {
        viewModelScope.launch {
            val result = repository.setCartQuantity(currentUserId, product, quantity)
            result.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not update cart.")
            }
        }
    }

    fun addProductToCart(product: GroceryProduct, currentQty: Long, delta: Long = 1L) {
        val target = (currentQty + delta).coerceIn(0L, 99L)
        viewModelScope.launch {
            val result = repository.setCartQuantity(currentUserId, product, target)
            result.onSuccess {
                if (currentQty == 0L && delta > 0L) {
                    _snackbarEvents.tryEmit("Added ${product.name} to cart")
                }
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not add item to cart.")
            }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeCartItem(currentUserId, productId)
                .onFailure { _snackbarEvents.tryEmit("Could not remove item.") }
        }
    }

    fun toggleFavorite(product: GroceryProduct, currentFavorites: List<String>) {
        viewModelScope.launch {
            repository.toggleFavorite(
                userId = currentUserId,
                productId = product.id,
                currentFavorites = currentFavorites,
                displayNameFallback = userDisplayName
            ).onSuccess { added ->
                _snackbarEvents.tryEmit(
                    if (added) "Saved ${product.name}" else "Removed from Saved"
                )
            }.onFailure {
                _snackbarEvents.tryEmit("Could not update favorites.")
            }
        }
    }

    fun saveDeliveryAddress(address: String, note: String) {
        viewModelScope.launch {
            repository.updateDeliveryAddress(
                userId = currentUserId,
                address = address,
                note = note,
                displayNameFallback = userDisplayName
            ).onSuccess {
                _snackbarEvents.tryEmit("Delivery address saved")
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not save address.")
            }
        }
    }

    fun addGroceryListItem(
        name: String,
        category: GroceryCategory,
        quantityLabel: String,
        catalogProductId: String? = null
    ) {
        viewModelScope.launch {
            repository.addGroceryListItem(
                userId = currentUserId,
                name = name,
                category = category,
                quantityLabel = quantityLabel,
                catalogProductId = catalogProductId
            ).onSuccess {
                _snackbarEvents.tryEmit("Added \"${name.trim()}\" to list")
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Could not add list item.")
            }
        }
    }

    fun toggleGroceryListItem(item: GroceryListItem) {
        viewModelScope.launch {
            repository.toggleGroceryListItem(currentUserId, item.id, !item.checked)
                .onFailure { _snackbarEvents.tryEmit("Could not update list item.") }
        }
    }

    fun deleteGroceryListItem(item: GroceryListItem) {
        viewModelScope.launch {
            repository.deleteGroceryListItem(currentUserId, item.id)
                .onFailure { _snackbarEvents.tryEmit("Could not delete list item.") }
        }
    }

    fun clearCheckedItems(items: List<GroceryListItem>) {
        viewModelScope.launch {
            repository.clearCheckedListItems(currentUserId, items)
                .onSuccess { _snackbarEvents.tryEmit("Cleared checked items") }
                .onFailure { _snackbarEvents.tryEmit("Could not clear checked items.") }
        }
    }

    fun placeOrder(cartItems: List<CartItem>, deliveryAddress: String) {
        if (_isPlacingOrder.value) return
        val cleanAddress = deliveryAddress.trim()
        if (cleanAddress.isEmpty()) {
            _snackbarEvents.tryEmit("Add a delivery address before placing your order.")
            return
        }
        _isPlacingOrder.value = true
        viewModelScope.launch {
            // Persist the latest address if entered on checkout
            repository.updateDeliveryAddress(
                userId = currentUserId,
                address = cleanAddress,
                note = (profileState.value as? UiState.Success)?.data?.deliveryNote.orEmpty(),
                displayNameFallback = userDisplayName
            )
            val result = repository.placeOrder(
                userId = currentUserId,
                cartItems = cartItems,
                deliverySlot = _selectedDeliverySlot.value,
                deliveryAddress = cleanAddress
            )
            _isPlacingOrder.value = false
            result.onSuccess { orderNum ->
                _lastPlacedOrderNumber.value = orderNum
                _snackbarEvents.tryEmit("Order $orderNum confirmed!")
            }.onFailure {
                _snackbarEvents.tryEmit(it.localizedMessage ?: "Checkout failed. Please try again.")
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            repository.cancelOrder(currentUserId, orderId)
                .onSuccess { _snackbarEvents.tryEmit("Order cancelled") }
                .onFailure { _snackbarEvents.tryEmit("Could not cancel this order.") }
        }
    }

    fun reorder(order: GroceryOrder) {
        viewModelScope.launch {
            repository.reorderToCart(currentUserId, order)
                .onSuccess { count ->
                    _snackbarEvents.tryEmit("Added $count item(s) back to your cart")
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Could not reorder items.")
                }
        }
    }

    private companion object {
        const val TAG = "GroceryVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
