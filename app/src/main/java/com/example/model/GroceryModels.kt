package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class GroceryCategory(val label: String) {
    PRODUCE("Produce"),
    DAIRY("Dairy"),
    BAKERY("Bakery"),
    PANTRY("Pantry"),
    BEVERAGES("Beverages"),
    SNACKS("Snacks"),
    OTHER("Other");

    companion object {
        val storefrontTabs = listOf(PRODUCE, DAIRY, BAKERY, PANTRY, BEVERAGES, SNACKS)
        fun fromLabel(raw: String?): GroceryCategory =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) } ?: OTHER
    }
}

enum class OrderStatus(val raw: String, val displayLabel: String) {
    PREPARING("PREPARING", "Preparing"),
    OUT_FOR_DELIVERY("OUT_FOR_DELIVERY", "On the way"),
    DELIVERED("DELIVERED", "Delivered"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.raw == raw } ?: PREPARING
    }
}

data class GroceryProduct(
    val id: String,
    val name: String,
    val category: GroceryCategory,
    val unit: String,
    val priceCents: Long,
    val originalPriceCents: Long? = null,
    val badge: String? = null,
    val origin: String,
    val description: String,
    val rating: Double,
    val inStock: Boolean = true,
    val organic: Boolean = false,
    @DrawableRes val imageRes: Int? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val deliveryAddress: String = "",
    val deliveryNote: String = "",
    val favoriteProductIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val name: String = "",
    val unit: String = "",
    val category: String = GroceryCategory.PRODUCE.label,
    val priceCents: Long = 0L,
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GroceryListItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = GroceryCategory.PRODUCE.label,
    val quantityLabel: String = "",
    val checked: Boolean = false,
    val catalogProductId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val name: String = "",
    val unit: String = "",
    val category: String = GroceryCategory.PRODUCE.label,
    val priceCents: Long = 0L,
    val quantity: Long = 1L
)

@Keep
@IgnoreExtraProperties
data class GroceryOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val status: String = OrderStatus.PREPARING.raw,
    val deliverySlot: String = "",
    val deliveryAddress: String = "",
    val itemSummary: String = "",
    val itemCount: Long = 0L,
    val subtotalCents: Long = 0L,
    val deliveryFeeCents: Long = 0L,
    val totalCents: Long = 0L,
    val items: List<OrderLineItem> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: OrderStatus
        get() = OrderStatus.fromRaw(status)
}

fun formatCents(cents: Long): String {
    val dollars = cents / 100.0
    return String.format(Locale.US, "$%.2f", dollars)
}

const val FREE_DELIVERY_THRESHOLD_CENTS = 3500L
const val STANDARD_DELIVERY_FEE_CENTS = 499L
