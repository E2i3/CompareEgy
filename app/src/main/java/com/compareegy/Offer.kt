package com.compareegy

import java.time.LocalDateTime

data class Offer(
    val id: String,
    val productName: String,
    val normalizedName: String,
    val brand: String,
    val category: String,
    val sizeOrSpec: String,
    val storeName: String,
    val sourceType: SourceType,
    val basePriceEgp: Int,
    val currentPriceEgp: Int,
    val etaHours: Int,
    val availability: Boolean,
    val distanceKm: Double,
    val rating: Double,
    val lastUpdatedAt: LocalDateTime
)

enum class SourceType {
    ONLINE,
    LOCAL
}

data class PromoCode(
    val code: String,
    val storeName: String,
    val discountLabel: String,
    val expiresAt: LocalDateTime,
    val isActive: Boolean
)
