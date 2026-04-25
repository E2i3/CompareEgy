package com.compareegy

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.compareegy.databinding.ActivityMainBinding
import com.google.android.material.slider.RangeSlider
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = OfferAdapter()
    private var mode = Mode.SEARCH
    private var currentRange = 0f to 100000f
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.offersRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.offersRecyclerView.adapter = adapter

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Search"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Explore Brand"))

        binding.tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                mode = if (tab?.position == 0) Mode.SEARCH else Mode.BRAND
                refresh()
            }

            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) = Unit
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) = Unit
        })

        binding.searchEditText.doAfterTextChanged { refresh() }
        binding.priceRangeSlider.addOnChangeListener(RangeSlider.OnChangeListener { _, _, _ ->
            val values = binding.priceRangeSlider.values
            currentRange = values.first() to values.last()
            updateRangeSummary()
            refresh()
        })

        binding.refreshButton.setOnClickListener {
            val updatedAt = OfferRepository.refreshDailyPricesAndAvailability()
            updateLastUpdated(updatedAt)
            refresh()
        }

        scheduleDailySync()
        updateRangeSummary()
        updateLastUpdated(LocalDateTime.now())
        refresh()
    }

    private fun scheduleDailySync() {
        val initialDelay = Duration.between(LocalDateTime.now(), LocalDateTime.now().plusDays(1)).toMinutes()
            .coerceAtLeast(15)
        val request = PeriodicWorkRequestBuilder<DailySyncWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork("compareegy-daily-sync", ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    private fun updateRangeSummary() {
        binding.filterSummaryText.text = "Price: ${currentRange.first.toInt()} to ${currentRange.second.toInt()} EGP"
    }

    private fun updateLastUpdated(updatedAt: LocalDateTime) {
        binding.lastUpdatedText.text = "Last price update: ${updatedAt.format(timeFormatter)}"
    }

    private fun refresh() {
        val query = binding.searchEditText.text?.toString().orEmpty().trim().lowercase()
        val filtered = OfferRepository.offers
            .asSequence()
            .filter { it.currentPriceEgp in currentRange.first.toInt()..currentRange.second.toInt() }
            .filter {
                if (query.isBlank()) {
                    true
                } else {
                    val haystack = listOf(it.productName, it.normalizedName, it.brand, it.category, it.sizeOrSpec, it.storeName).joinToString(" ").lowercase()
                    haystack.contains(query)
                }
            }
            .sortedWith(
                compareBy<Offer> { if (it.availability) 0 else 1 }
                    .thenBy { it.currentPriceEgp }
                    .thenBy { it.distanceKm }
                    .thenBy { it.etaHours }
                    .thenByDescending { it.rating }
            )
            .toList()

        val display = when (mode) {
            Mode.SEARCH -> filtered
            Mode.BRAND -> filtered.groupBy { it.normalizedName }.values.map { offersForProduct ->
                offersForProduct.minBy { it.currentPriceEgp }
            }
        }

        val promoText = OfferRepository.getActivePromoCodes(query)
            .joinToString(separator = "\n") { promo ->
                "${promo.code} (${promo.storeName}) • ${promo.discountLabel} • expires ${promo.expiresAt.format(timeFormatter)}"
            }
            .ifBlank { "No active promo codes for this search." }

        binding.promoCodesText.text = promoText
        adapter.submitData(display)
    }
}

enum class Mode {
    SEARCH,
    BRAND
}
