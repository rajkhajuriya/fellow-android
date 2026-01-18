package com.fellow.app.trip

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fellow.app.databinding.ActivityRequestsBinding
import com.fellow.app.databinding.ItemJoinRequestBinding
import com.fellow.app.models.JoinRequest
import com.fellow.app.models.Trip
import com.fellow.app.utils.FirebaseUtils
import com.google.firebase.firestore.FieldValue

class RequestsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRequestsBinding
    private lateinit var tripId: String
    private val requests = mutableListOf<JoinRequest>()
    private lateinit var requestsAdapter: RequestsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Join Requests"

        tripId = intent.getStringExtra("tripId") ?: run {
            Toast.makeText(this, "Trip ID missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        loadRequests()
    }

    private fun setupRecyclerView() {
        requestsAdapter = RequestsAdapter(
            requests,
            onAccept = { request -> acceptRequest(request) },
            onReject = { request -> rejectRequest(request) }
        )

        binding.recyclerViewRequests.apply {
            layoutManager = LinearLayoutManager(this@RequestsActivity)
            adapter = requestsAdapter
        }
    }

    private fun loadRequests() {
        binding.progressBar.visibility = android.view.View.VISIBLE

        FirebaseUtils.joinRequestsCollection
            .whereEqualTo("tripId", tripId)
            .whereEqualTo("status", "pending")
            .get()
            .addOnSuccessListener { documents ->
                binding.progressBar.visibility = android.view.View.GONE
                requests.clear()

                for (document in documents) {
                    val request = document.toObject(JoinRequest::class.java)
                    requests.add(request)
                }

                requestsAdapter.notifyDataSetChanged()

                // Show/hide empty state
                if (requests.isEmpty()) {
                    binding.tvEmptyState.visibility = android.view.View.VISIBLE
                    binding.recyclerViewRequests.visibility = android.view.View.GONE
                } else {
                    binding.tvEmptyState.visibility = android.view.View.GONE
                    binding.recyclerViewRequests.visibility = android.view.View.VISIBLE
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                Log.e(TAG, "Error loading requests", e)
                Toast.makeText(this, "Failed to load requests", Toast.LENGTH_SHORT).show()
            }
    }

    private fun acceptRequest(request: JoinRequest) {
        // First, get the trip to check if it's full
        FirebaseUtils.tripsCollection.document(tripId)
            .get()
            .addOnSuccessListener { tripDoc ->
                val trip = tripDoc.toObject(Trip::class.java)
                if (trip == null) {
                    Toast.makeText(this, "Trip not found", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                if (trip.isFull()) {
                    Toast.makeText(this, "Trip is already full", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                // Update request status
                FirebaseUtils.joinRequestsCollection.document(request.id)
                    .update("status", "accepted")
                    .addOnSuccessListener {
                        // Increment trip travelers
                        val updates = hashMapOf<String, Any>(
                            "currentTravelers" to FieldValue.increment(1)
                        )

                        // If this acceptance fills the trip, update status
                        if (trip.currentTravelers + 1 >= trip.maxTravelers) {
                            updates["status"] = "full"
                        }

                        FirebaseUtils.tripsCollection.document(tripId)
                            .update(updates)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Request accepted!", Toast.LENGTH_SHORT).show()
                                loadRequests() // Refresh list
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "Error updating trip", e)
                                Toast.makeText(this, "Error updating trip", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Error accepting request", e)
                        Toast.makeText(this, "Failed to accept request", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error loading trip", e)
                Toast.makeText(this, "Failed to load trip", Toast.LENGTH_SHORT).show()
            }
    }

    private fun rejectRequest(request: JoinRequest) {
        FirebaseUtils.joinRequestsCollection.document(request.id)
            .update("status", "rejected")
            .addOnSuccessListener {
                Toast.makeText(this, "Request rejected", Toast.LENGTH_SHORT).show()
                loadRequests() // Refresh list
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error rejecting request", e)
                Toast.makeText(this, "Failed to reject request", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "RequestsActivity"
    }

    // Adapter
    inner class RequestsAdapter(
        private val requests: List<JoinRequest>,
        private val onAccept: (JoinRequest) -> Unit,
        private val onReject: (JoinRequest) -> Unit
    ) : RecyclerView.Adapter<RequestsAdapter.RequestViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
            val binding = ItemJoinRequestBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return RequestViewHolder(binding)
        }

        override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
            holder.bind(requests[position])
        }

        override fun getItemCount(): Int = requests.size

        inner class RequestViewHolder(
            private val binding: ItemJoinRequestBinding
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(request: JoinRequest) {
                binding.tvUserName.text = request.userName
                binding.tvRequestDate.text = "Requested: ${android.text.format.DateUtils.getRelativeTimeSpanString(request.requestedAt.toDate().time)}"

                binding.btnAccept.setOnClickListener {
                    onAccept(request)
                }

                binding.btnReject.setOnClickListener {
                    onReject(request)
                }
            }
        }
    }
}
