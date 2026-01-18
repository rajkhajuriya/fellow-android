package com.fellow.app.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fellow.app.databinding.ItemTripBinding
import com.fellow.app.models.Trip
import com.fellow.app.utils.DateUtils

class TripAdapter(
    private val trips: List<Trip>,
    private val onTripClick: (Trip) -> Unit
) : RecyclerView.Adapter<TripAdapter.TripViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder {
        val binding = ItemTripBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TripViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        holder.bind(trips[position])
    }

    override fun getItemCount(): Int = trips.size

    inner class TripViewHolder(
        private val binding: ItemTripBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(trip: Trip) {
            binding.tvCategory.text = trip.category.uppercase()
            binding.tvTitle.text = trip.title
            binding.tvDestination.text = trip.destination

            // Show description if available
            if (trip.description.isNotEmpty()) {
                binding.tvDescription.visibility = android.view.View.VISIBLE
                binding.tvDescription.text = trip.description
            } else {
                binding.tvDescription.visibility = android.view.View.GONE
            }

            binding.tvOwnerName.text = "by ${trip.ownerName}"

            // Format dates with relative labels and duration
            val dateRange = DateUtils.formatDateRange(trip.startDate.toDate(), trip.endDate.toDate())
            val duration = DateUtils.getTripDuration(trip.startDate.toDate(), trip.endDate.toDate())
            binding.tvDates.text = "$dateRange • ${DateUtils.formatDuration(duration)}"

            binding.tvAvailableSlots.text = "${trip.availableSlots()} spots left"

            // Change color based on availability
            if (trip.availableSlots() <= 2) {
                binding.tvAvailableSlots.setTextColor(
                    binding.root.context.getColor(android.R.color.holo_red_dark)
                )
            } else {
                binding.tvAvailableSlots.setTextColor(
                    binding.root.context.getColor(android.R.color.holo_green_dark)
                )
            }

            binding.root.setOnClickListener {
                onTripClick(trip)
            }
        }
    }
}
