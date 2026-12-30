package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CartItem
import com.example.model.FREE_DELIVERY_THRESHOLD_CENTS
import com.example.model.GroceryCategory
import com.example.model.GroceryListItem
import com.example.model.GroceryOrder
import com.example.model.GroceryProduct
import com.example.model.OrderStatus
import com.example.model.STANDARD_DELIVERY_FEE_CENTS
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class GroceryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to save your groceries.")
        if (expectedUserId != null && uid != expectedUserId) {
            throw IllegalStateException("Active account changed; refusing cross-user operation.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun cartCol(uid: String) = userDoc(uid).collection("cartItems")
    private fun listCol(uid: String) = userDoc(uid).collection("groceryList")
    private fun ordersCol(uid: String) = userDoc(uid).collection("orders")

    // --- Real-time Observers ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) }
        )
    }

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/cartItems"
        emitAll(
            cartCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CartItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeGroceryList(userId: String): Flow<List<GroceryListItem>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/groceryList"
        emitAll(
            listCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroceryListItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<GroceryListItem> { it.checked }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeOrders(userId: String): Flow<List<GroceryOrder>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/orders"
        emitAll(
            ordersCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GroceryOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // --- User Profile Mutations ---

    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "deliveryAddress" to "",
                    "favoriteProductIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeliveryAddress(
        userId: String,
        address: String,
        note: String,
        displayNameFallback: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val trimmedAddress = address.trim().take(200)
            val trimmedNote = note.trim().take(200)
            val docRef = userDoc(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val createMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayNameFallback.trim().take(80),
                    "deliveryAddress" to trimmedAddress,
                    "favoriteProductIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (trimmedNote.isNotEmpty()) {
                    createMap["deliveryNote"] = trimmedNote
                }
                docRef.set(createMap).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "deliveryAddress" to trimmedAddress,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (trimmedNote.isNotEmpty()) {
                    updateMap["deliveryNote"] = trimmedNote
                } else {
                    updateMap["deliveryNote"] = ""
                }
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(
        userId: String,
        productId: String,
        currentFavorites: List<String>,
        displayNameFallback: String
    ): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val alreadyFav = currentFavorites.contains(productId)
            val updated = if (alreadyFav) {
                currentFavorites.filterNot { it == productId }
            } else {
                (currentFavorites + productId).distinct().take(60)
            }
            val docRef = userDoc(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayNameFallback.trim().take(80),
                        "deliveryAddress" to "",
                        "favoriteProductIds" to updated,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "favoriteProductIds" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(!alreadyFav)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Cart Mutations ---

    suspend fun setCartQuantity(
        userId: String,
        product: GroceryProduct,
        newQuantity: Long
    ): Result<Unit> {
        val path = "users/$userId/cartItems/${product.id}"
        return try {
            val uid = requireUserId(userId)
            val docRef = cartCol(uid).document(product.id)
            if (newQuantity <= 0L) {
                docRef.delete().await()
                return Result.success(Unit)
            }
            val clampedQty = newQuantity.coerceIn(1L, 99L)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "quantity" to clampedQty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to product.id.take(64),
                        "name" to product.name.take(100),
                        "unit" to product.unit.take(40),
                        "category" to product.category.label,
                        "priceCents" to product.priceCents.coerceIn(1L, 1_000_000L),
                        "quantity" to clampedQty,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(userId: String, productId: String): Result<Unit> {
        val path = "users/$userId/cartItems/$productId"
        return try {
            val uid = requireUserId(userId)
            cartCol(uid).document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Grocery Checklist Mutations ---

    suspend fun addGroceryListItem(
        userId: String,
        name: String,
        category: GroceryCategory,
        quantityLabel: String,
        catalogProductId: String? = null
    ): Result<Unit> {
        val trimmedName = name.trim().take(100)
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter an item name first."))
        }
        val docRef = listCol(userId).document()
        return try {
            val uid = requireUserId(userId)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "name" to trimmedName,
                "category" to category.label,
                "checked" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val trimmedQty = quantityLabel.trim().take(40)
            if (trimmedQty.isNotEmpty()) {
                payload["quantityLabel"] = trimmedQty
            }
            val matchedCatalogId = catalogProductId
                ?: GroceryCatalog.findMatchingCatalogProduct(trimmedName)?.id
            if (!matchedCatalogId.isNullOrBlank()) {
                payload["catalogProductId"] = matchedCatalogId.take(64)
            }
            listCol(uid).document(docRef.id).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleGroceryListItem(
        userId: String,
        itemId: String,
        checked: Boolean
    ): Result<Unit> {
        val path = "users/$userId/groceryList/$itemId"
        return try {
            val uid = requireUserId(userId)
            require(itemId.isNotBlank()) { "List item ID cannot be blank" }
            listCol(uid).document(itemId).update(
                mapOf(
                    "checked" to checked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGroceryListItem(userId: String, itemId: String): Result<Unit> {
        val path = "users/$userId/groceryList/$itemId"
        return try {
            val uid = requireUserId(userId)
            listCol(uid).document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearCheckedListItems(userId: String, items: List<GroceryListItem>): Result<Unit> {
        val path = "users/$userId/groceryList"
        return try {
            val uid = requireUserId(userId)
            val toDelete = items.filter { it.checked && it.id.isNotBlank() }
            if (toDelete.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            toDelete.forEach { batch.delete(listCol(uid).document(it.id)) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Checkout & Order Mutations ---

    suspend fun placeOrder(
        userId: String,
        cartItems: List<CartItem>,
        deliverySlot: String,
        deliveryAddress: String
    ): Result<String> {
        val cleanAddress = deliveryAddress.trim().take(200)
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("Your basket is empty."))
        }
        if (cleanAddress.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a delivery address."))
        }
        val orderRef = ordersCol(userId).document()
        return try {
            val uid = requireUserId(userId)
            val boundedItems = cartItems.take(50)
            val subtotalCents = boundedItems.sumOf { (it.priceCents * it.quantity).coerceAtLeast(0L) }
            val deliveryFeeCents = if (subtotalCents >= FREE_DELIVERY_THRESHOLD_CENTS) 0L else STANDARD_DELIVERY_FEE_CENTS
            val totalCents = subtotalCents + deliveryFeeCents
            val itemCount = boundedItems.sumOf { it.quantity }.coerceIn(1L, 500L)
            val orderNumber = "FC-${Random.nextInt(1000, 9999)}"
            val summary = boundedItems
                .take(3)
                .joinToString(", ") { "${it.quantity}x ${it.name}" }
                .let { base ->
                    if (boundedItems.size > 3) "$base +${boundedItems.size - 3} more" else base
                }
                .take(500)

            val itemMaps = boundedItems.map { item ->
                mapOf(
                    "productId" to item.productId.take(64),
                    "name" to item.name.take(100),
                    "unit" to item.unit.take(40),
                    "category" to item.category,
                    "priceCents" to item.priceCents,
                    "quantity" to item.quantity
                )
            }

            val orderPayload = mapOf(
                "userId" to uid,
                "orderNumber" to orderNumber,
                "status" to OrderStatus.PREPARING.raw,
                "deliverySlot" to deliverySlot.trim().take(60),
                "deliveryAddress" to cleanAddress,
                "itemSummary" to summary,
                "itemCount" to itemCount,
                "subtotalCents" to subtotalCents.coerceAtLeast(1L),
                "deliveryFeeCents" to deliveryFeeCents,
                "totalCents" to totalCents.coerceAtLeast(1L),
                "items" to itemMaps,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            // Atomic batch: create order AND clear all purchased cart items
            val batch = db.batch()
            batch.set(ordersCol(uid).document(orderRef.id), orderPayload)
            boundedItems.forEach { cartItem ->
                val docId = cartItem.id.ifBlank { cartItem.productId }
                if (docId.isNotBlank()) {
                    batch.delete(cartCol(uid).document(docId))
                }
            }
            batch.commit().await()
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, orderRef.path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(userId: String, orderId: String): Result<Unit> {
        val path = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId(userId)
            require(orderId.isNotBlank()) { "Order ID cannot be blank" }
            ordersCol(uid).document(orderId).update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.raw,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reorderToCart(userId: String, order: GroceryOrder): Result<Int> {
        val path = "users/$userId/cartItems"
        return try {
            val uid = requireUserId(userId)
            var addedCount = 0
            for (lineItem in order.items) {
                val product = GroceryCatalog.findById(lineItem.productId) ?: continue
                val docRef = cartCol(uid).document(product.id)
                val existing = docRef.get().await()
                if (existing.exists()) {
                    val currentQty = existing.getLong("quantity") ?: 0L
                    val nextQty = (currentQty + lineItem.quantity).coerceIn(1L, 99L)
                    docRef.update(
                        mapOf(
                            "quantity" to nextQty,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "productId" to product.id,
                            "name" to product.name.take(100),
                            "unit" to product.unit.take(40),
                            "category" to product.category.label,
                            "priceCents" to product.priceCents,
                            "quantity" to lineItem.quantity.coerceIn(1L, 99L),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                addedCount++
            }
            Result.success(addedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
