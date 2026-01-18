package com.fellow.app.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.fellow.app.R
import com.fellow.app.auth.LoginActivity
import com.fellow.app.databinding.ActivityHomeBinding
import com.fellow.app.models.Trip
import com.fellow.app.trip.PostTripActivity
import com.fellow.app.trip.TripDetailActivity
import com.fellow.app.utils.FirebaseUtils
import com.google.firebase.firestore.Query
import java.util.Locale

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var tripAdapter: TripAdapter
    private val trips = mutableListOf<Trip>()
    private val allTrips = mutableListOf<Trip>()
    private var selectedCategory = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Fellow Trips"

        setupRecyclerView()
        setupClickListeners()
        setupSearchAndFilter()
        loadTrips()
    }

    private fun setupSearchAndFilter() {
        // Search text listener
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterTrips(s?.toString() ?: "", selectedCategory)
            }
        })

        // Category chip listeners
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener

            selectedCategory = when (checkedIds[0]) {
                R.id.chipAll -> "All"
                R.id.chipAdventure -> "Adventure"
                R.id.chipLeisure -> "Leisure"
                R.id.chipBusiness -> "Business"
                R.id.chipCultural -> "Cultural"
                R.id.chipBeach -> "Beach"
                R.id.chipMountain -> "Mountain"
                else -> "All"
            }

            val searchQuery = binding.etSearch.text?.toString() ?: ""
            filterTrips(searchQuery, selectedCategory)
        }
    }

    private fun filterTrips(searchQuery: String, category: String) {
        val query = searchQuery.lowercase(Locale.getDefault()).trim()

        val filtered = allTrips.filter { trip ->
            // Category filter
            val matchesCategory = category == "All" || trip.category.equals(category, ignoreCase = true)

            // Search filter (title, destination, or description)
            val matchesSearch = query.isEmpty() ||
                    trip.title.lowercase(Locale.getDefault()).contains(query) ||
                    trip.destination.lowercase(Locale.getDefault()).contains(query) ||
                    trip.description.lowercase(Locale.getDefault()).contains(query)

            matchesCategory && matchesSearch
        }

        trips.clear()
        trips.addAll(filtered)
        tripAdapter.notifyDataSetChanged()

        // Update empty state
        if (trips.isEmpty()) {
            binding.tvEmptyState.text = if (query.isNotEmpty() || category != "All") {
                "No trips found matching your filters."
            } else {
                "No trips available.\nBe the first to post one!"
            }
            binding.tvEmptyState.visibility = android.view.View.VISIBLE
            binding.recyclerViewTrips.visibility = android.view.View.GONE
        } else {
            binding.tvEmptyState.visibility = android.view.View.GONE
            binding.recyclerViewTrips.visibility = android.view.View.VISIBLE
        }
    }

    private fun setupRecyclerView() {
        tripAdapter = TripAdapter(trips) { trip ->
            // Trip clicked - navigate to detail
            val intent = Intent(this, TripDetailActivity::class.java)
            intent.putExtra("tripId", trip.id)
            startActivity(intent)
        }

        binding.recyclerViewTrips.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = tripAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabPostTrip.setOnClickListener {
            startActivity(Intent(this, PostTripActivity::class.java))
        }

        binding.swipeRefresh.setOnRefreshListener {
            loadTrips()
        }
    }

    private fun loadTrips() {
        binding.swipeRefresh.isRefreshing = true

        FirebaseUtils.tripsCollection
            .whereEqualTo("status", "open")
            .limit(50)
            .get()
            .addOnSuccessListener { documents ->
                allTrips.clear()
                trips.clear()
                for (document in documents) {
                    val trip = document.toObject(Trip::class.java)
                    allTrips.add(trip)
                }

                // Apply current filters
                val searchQuery = binding.etSearch.text?.toString() ?: ""
                filterTrips(searchQuery, selectedCategory)

                binding.swipeRefresh.isRefreshing = false
            }
            .addOnFailureListener { e ->
                binding.swipeRefresh.isRefreshing = false
                Log.e(TAG, "Error loading trips", e)
                Toast.makeText(this, "Failed to load trips", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        // Refresh trips when returning to this screen
        loadTrips()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_my_trips -> {
                // TODO: Navigate to My Trips screen (if time permits)
                Toast.makeText(this, "My Trips - Coming soon", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_logout -> {
                // Sign out from Firebase
                FirebaseUtils.signOut()

                // Also sign out from Google to prevent auto-login
                val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                    com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken("61073932808-h8qh3ju4msutqugji6bq4gimvmbrm7j6.apps.googleusercontent.com")
                    .requestEmail()
                    .build()
                val googleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this, gso)
                googleSignInClient.signOut()

                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        private const val TAG = "HomeActivity"
    }
}
