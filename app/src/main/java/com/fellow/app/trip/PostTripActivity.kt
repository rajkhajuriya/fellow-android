package com.fellow.app.trip

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fellow.app.databinding.ActivityPostTripBinding
import com.fellow.app.models.Trip
import com.fellow.app.utils.FirebaseUtils
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

class PostTripActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostTripBinding
    private var startDate: Date? = null
    private var endDate: Date? = null
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostTripBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Post a Trip"

        setupCategoryDropdown()
        setupClickListeners()
    }

    private fun setupCategoryDropdown() {
        val categories = arrayOf("Adventure", "Leisure", "Business", "Cultural", "Beach", "Mountain")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        binding.btnSelectStartDate.setOnClickListener {
            showDatePicker(isStartDate = true)
        }

        binding.btnSelectEndDate.setOnClickListener {
            showDatePicker(isStartDate = false)
        }

        binding.btnPostTrip.setOnClickListener {
            if (validateInputs()) {
                postTrip()
            }
        }
    }

    private fun showDatePicker(isStartDate: Boolean) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val picker = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                val selectedDate = selectedCalendar.time

                if (isStartDate) {
                    startDate = selectedDate
                    binding.tvStartDate.text = dateFormat.format(selectedDate)
                } else {
                    endDate = selectedDate
                    binding.tvEndDate.text = dateFormat.format(selectedDate)
                }
            },
            year, month, day
        )

        // Set minimum date to today
        picker.datePicker.minDate = System.currentTimeMillis()
        picker.show()
    }

    private fun validateInputs(): Boolean {
        val title = binding.etTitle.text.toString().trim()
        val destination = binding.etDestination.text.toString().trim()
        val maxTravelers = binding.etMaxTravelers.text.toString().trim()

        if (title.isEmpty()) {
            binding.etTitle.error = "Title is required"
            return false
        }

        if (destination.isEmpty()) {
            binding.etDestination.error = "Destination is required"
            return false
        }

        if (startDate == null) {
            Toast.makeText(this, "Please select start date", Toast.LENGTH_SHORT).show()
            return false
        }

        if (endDate == null) {
            Toast.makeText(this, "Please select end date", Toast.LENGTH_SHORT).show()
            return false
        }

        if (endDate!!.before(startDate)) {
            Toast.makeText(this, "End date must be after start date", Toast.LENGTH_SHORT).show()
            return false
        }

        if (maxTravelers.isEmpty()) {
            binding.etMaxTravelers.error = "Max travelers is required"
            return false
        }

        val max = maxTravelers.toIntOrNull()
        if (max == null || max < 2) {
            binding.etMaxTravelers.error = "Must be at least 2"
            return false
        }

        return true
    }

    private fun postTrip() {
        val currentUser = FirebaseUtils.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.btnPostTrip.isEnabled = false

        // Get user data from Firestore
        FirebaseUtils.usersCollection.document(currentUser.uid)
            .get()
            .addOnSuccessListener { userDoc ->
                val userName = userDoc.getString("name") ?: "Anonymous"
                val userPhotoUrl = userDoc.getString("photoUrl")

                val trip = Trip(
                    ownerId = currentUser.uid,
                    ownerName = userName,
                    ownerPhotoUrl = userPhotoUrl,
                    title = binding.etTitle.text.toString().trim(),
                    destination = binding.etDestination.text.toString().trim(),
                    description = binding.etDescription.text.toString().trim(),
                    category = binding.actvCategory.text.toString(),
                    startDate = Timestamp(startDate!!),
                    endDate = Timestamp(endDate!!),
                    maxTravelers = binding.etMaxTravelers.text.toString().toInt(),
                    currentTravelers = 1,
                    status = "open"
                )

                FirebaseUtils.tripsCollection.add(trip.toMap())
                    .addOnSuccessListener {
                        binding.progressBar.visibility = android.view.View.GONE
                        Toast.makeText(this, "Trip posted successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        binding.progressBar.visibility = android.view.View.GONE
                        binding.btnPostTrip.isEnabled = true
                        Log.e(TAG, "Error posting trip", e)
                        Toast.makeText(this, "Failed to post trip", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                binding.btnPostTrip.isEnabled = true
                Log.e(TAG, "Error getting user", e)
                Toast.makeText(this, "Failed to get user data", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val TAG = "PostTripActivity"
    }
}
