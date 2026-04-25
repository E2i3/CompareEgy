package com.compareegy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OfferAdapter : RecyclerView.Adapter<OfferAdapter.OfferViewHolder>() {

    private val items = mutableListOf<Offer>()

    fun submitData(data: List<Offer>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_offer, parent, false)
        return OfferViewHolder(view)
    }

    override fun onBindViewHolder(holder: OfferViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class OfferViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productName: TextView = itemView.findViewById(R.id.productNameText)
        private val store: TextView = itemView.findViewById(R.id.storeText)
        private val price: TextView = itemView.findViewById(R.id.priceText)
        private val meta: TextView = itemView.findViewById(R.id.metaText)

        fun bind(offer: Offer) {
            val availabilityLabel = if (offer.availability) "In stock" else "Out of stock"
            productName.text = "${offer.productName} • ${offer.sizeOrSpec}"
            store.text = "${offer.storeName} (${offer.sourceType.name.lowercase()}) • $availabilityLabel"
            price.text = "${offer.currentPriceEgp} EGP (was ${offer.basePriceEgp})"
            meta.text = "ETA ${offer.etaHours}h • ${"%.1f".format(offer.distanceKm)} km • ⭐ ${offer.rating}"
        }
    }
}
