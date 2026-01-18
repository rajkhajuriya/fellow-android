package com.fellow.app.trip

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fellow.app.databinding.ActivityTripDetailBinding
import com.fellow.app.models.JoinRequest
import com.fellow.app.models.Trip
import com.fellow.app.utils.DateUtils
import com.fellow.app.utils.FirebaseUtils
import com.google.firebase.firestore.FieldValue

class TripDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTripDetailBinding
    private lateinit var tripId: String
    private var trip: Trip? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTripDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Trip Details"

        tripId = intent.getStringExtra("tripId") ?: run {
            Toast.makeText(this, "Trip ID missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadTripDetails()
        setupClickListeners()
    }

    private fun loadTripDetails() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        FirebaseUtils.tripsCollection.document(tripId)
            .get()
            .addOnSuccessListener { document ->
                binding.progressBar.visibility = android.view.View.GONE

                trip = document.toObject(Trip::class.java)
                if (trip != null) {
                    displayTripDetails(trip!!)
                    checkExistingRequest()
                } else {
                    Toast.makeText(this, "Trip not found", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                Log.e(TAG, "Error loading trip", e)
                Toast.makeText(this, "Failed to load trip", Toast.LENGTH_SHORT).show()
            }
    }

    private fun displayTripDetails(trip: Trip) {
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

        binding.tvOwnerName.text = "Posted by ${trip.ownerName}"

        // Format dates with full dates and duration
        val dateRange = DateUtils.formatFullDateRange(trip.startDate.toDate(), trip.endDate.toDate())
        val duration = DateUtils.getTripDuration(trip.startDate.toDate(), trip.endDate.toDate())
        binding.tvDates.text = "$dateRange\n${DateUtils.formatDuration(duration)}"

        binding.tvTravelers.text = "${trip.currentTravelers}/${trip.maxTravelers} travelers"
        binding.tvAvailableSlots.text = "${trip.availableSlots()} spots available"

        // Check if current user is the owner
        val currentUserId = FirebaseUtils.currentUserId
        if (trip.ownerId == currentUserId) {
            binding.btnRequestJoin.visibility = android.view.View.GONE
            binding.btnViewRequests.visibility = android.view.View.VISIBLE
            loadRequestCount()
        } else {
            binding.btnRequestJoin.visibility = android.view.View.VISIBLE
            binding.btnViewRequests.visibility = android.view.View.GONE

            // Disable button if trip is full
            if (trip.isFull()) {
                binding.btnRequestJoin.isEnabled = false
                binding.btnRequestJoin.text = "Trip Full"
            }
        }
    }

    private fun loadRequestCount() {
        FirebaseUtils.joinRequestsCollection
            .whereEqualTo("tripId", tripId)
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { documents ->
                val count = documents.size()
                binding.btnViewRequests.text = "View Requests ($count)"
            }
    }

    private fun checkExistingRequest() {
        val currentUserId = FirebaseUtils.currentUserId ?: return

        FirebaseUtils.joinRequestsCollection
            .whereEqualTo("tripId", tripId)
            .whereEqualTo("userId", currentUserId)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val request = documents.first().toObject(JoinRequest::class.java)
                    when (request.status) {
                        "pending" -> {
                            binding.btnRequestJoin.isEnabled = false
                            binding.btnRequestJoin.text = "Request Pending"
                        }
                        "accepted" -> {
                            binding.btnRequestJoin.isEnabled = false
                            binding.btnRequestJoin.text = "Request Accepted"
                        }
                        "rejected" -> {
                            binding.btnRequestJoin.isEnabled = true
                            binding.btnRequestJoin.text = "Request Again"
                        }
                    }
                }
            }
    }

    private fun setupClickListeners() {
        binding.btnRequestJoin.setOnClickListener {
            requestToJoin()
        }

        binding.btnViewRequests.setOnClickListener {
            val intent = Intent(this, RequestsActivity::class.java)
            intent.putExtra("tripId", tripId)
            startActivity(intent)
        }
    }

    private fun requestToJoin() {
        val currentUser = FirebaseUtils.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnRequestJoin.isEnabled = false

        // Get user name
        FirebaseUtils.usersCollection.document(currentUser.uid)
            .get()
            .addOnSuccessListener { userDoc ->
                val userName = userDoc.getString("name") ?: "Anonymous"
                val userPhotoUrl = userDoc.getString("photoUrl")

                val request = JoinRequest(
                    tripId = tripId,
                    userId = currentUser.uid,
                    userName = userName,
                    userPhotoUrl = userPhotoUrl,
                    status = "pending"
                )

                FirebaseUtils.joinRequestsCollection.add(request.toMap())
                    .addOnSuccessListener {
                        Toast.makeText(this, "Request sent!", Toast.LENGTH_SHORT).show()
                        binding.btnRequestJoin.text = "Request Pending"
                    }
                    .addOnFailureListener { e ->
                        binding.btnRequestJoin.isEnabled = true
                        Log.e(TAG, "Error sending request", e)
                        Toast.makeText(this, "Failed to send request", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                binding.btnRequestJoin.isEnabled = true
                Log.e(TAG, "Error getting user", e)
                Toast.makeText(this, "Failed to get user data", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        // Reload trip details when returning (in case requests were accepted)
        if (::tripId.isInitialized) {
            loadTripDetails()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "TripDetailActivity"
    }
}
