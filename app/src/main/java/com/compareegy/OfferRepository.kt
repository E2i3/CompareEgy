package com.compareegy

import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

object OfferRepository {

    private val random = Random(42)

    private val mutableOffers = ConcurrentHashMap<String, Offer>()

    private val promoCodes = listOf(
        PromoCode("NNOON10", "Noon", "10% off up to 500 EGP", LocalDateTime.now().plusDays(5), true),
        PromoCode("BTECH300", "B.TECH", "300 EGP off above 10,000 EGP", LocalDateTime.now().plusDays(7), true),
        PromoCode("AMZ-EG5", "Amazon Egypt", "5% off electronics", LocalDateTime.now().plusDays(3), true),
        PromoCode("LOCAL150", "Local Shops", "150 EGP cash discount", LocalDateTime.now().plusDays(2), true)
    )

    init {
        seedOffers().forEach { offer -> mutableOffers[offer.id] = offer }
    }

    val offers: List<Offer>
        get() = mutableOffers.values.sortedBy { it.currentPriceEgp }

    fun getActivePromoCodes(query: String): List<PromoCode> {
        val now = LocalDateTime.now()
        return promoCodes
            .asSequence()
            .filter { it.isActive && it.expiresAt.isAfter(now) }
            .filter {
                query.isBlank() || it.storeName.lowercase().contains(query.lowercase()) || it.code.lowercase().contains(query.lowercase())
            }
            .sortedBy { it.expiresAt }
            .toList()
    }

    fun refreshDailyPricesAndAvailability(): LocalDateTime {
        val refreshedAt = LocalDateTime.now()
        mutableOffers.forEach { (id, offer) ->
            val priceShift = random.nextInt(-250, 401)
            val candidatePrice = (offer.currentPriceEgp + priceShift).coerceAtLeast((offer.basePriceEgp * 0.75).toInt())
            val availabilityFlip = random.nextInt(0, 10) == 0
            mutableOffers[id] = offer.copy(
                currentPriceEgp = candidatePrice,
                availability = if (availabilityFlip) !offer.availability else offer.availability,
                lastUpdatedAt = refreshedAt
            )
        }
        return refreshedAt
    }

    private fun seedOffers(): List<Offer> {
        val now = LocalDateTime.now()
        return listOf(
            Offer("1", "Apple iPhone 13 128GB", "iphone 13 128gb", "Apple", "Phones", "128GB", "Amazon Egypt", SourceType.ONLINE, 22999, 21500, 48, true, 12.0, 4.5, now),
            Offer("2", "iPhone 13 - 128 GB", "iphone 13 128gb", "Apple", "Phones", "128GB", "Noon", SourceType.ONLINE, 22999, 21999, 24, true, 10.0, 4.4, now),
            Offer("3", "Apple iPhone 13 128GB Blue", "iphone 13 128gb", "Apple", "Phones", "128GB", "B.TECH", SourceType.ONLINE, 22999, 22350, 72, true, 15.0, 4.3, now),
            Offer("4", "Nike Air Zoom Pegasus", "nike air zoom pegasus", "Nike", "Shoes", "Size 42", "Downtown Sports", SourceType.LOCAL, 4500, 4200, 2, true, 2.3, 4.8, now),
            Offer("5", "Nike Pegasus Running Shoes", "nike air zoom pegasus", "Nike", "Shoes", "Size 42", "Noon", SourceType.ONLINE, 4899, 4699, 24, true, 10.0, 4.6, now),
            Offer("6", "Samsung Galaxy A55 256GB", "samsung galaxy a55 256gb", "Samsung", "Phones", "256GB", "Amazon Egypt", SourceType.ONLINE, 18500, 17990, 24, true, 11.5, 4.2, now),
            Offer("7", "Samsung A55 256", "samsung galaxy a55 256gb", "Samsung", "Phones", "256GB", "Nasr City Mobile Hub", SourceType.LOCAL, 17800, 17200, 1, true, 1.7, 4.7, now)
        )
    }
}
