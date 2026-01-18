package com.fellow.app.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fellow.app.databinding.ActivityOtpVerificationBinding
import com.fellow.app.home.HomeActivity
import com.fellow.app.models.User
import com.fellow.app.utils.FirebaseUtils
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider

class OtpVerificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpVerificationBinding
    private var verificationId: String? = null
    private var phoneNumber: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        verificationId = intent.getStringExtra("verificationId")
        phoneNumber = intent.getStringExtra("phoneNumber")
        val autoVerified = intent.getBooleanExtra("autoVerified", false)

        if (autoVerified) {
            // Already verified, just create user profile
            createUserProfile()
            return
        }

        binding.tvPhoneNumber.text = "Enter the code sent to $phoneNumber"

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnVerify.setOnClickListener {
            val code = binding.etOtp.text.toString().trim()
            if (validateOtp(code)) {
                verifyCode(code)
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun validateOtp(code: String): Boolean {
        if (code.isEmpty()) {
            binding.etOtp.error = "OTP is required"
            return false
        }
        if (code.length != 6) {
            binding.etOtp.error = "OTP must be 6 digits"
            return false
        }
        return true
    }

    private fun verifyCode(code: String) {
        if (verificationId == null) {
            Toast.makeText(this, "Verification ID is missing", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE

        val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
        signInWithPhoneAuthCredential(credential)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        FirebaseUtils.auth.signInWithCredential(credential)
            .addOnSuccessListener {
                Log.d(TAG, "signInWithCredential:success")
                createUserProfile()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                Log.w(TAG, "signInWithCredential:failure", e)
                Toast.makeText(this, "Verification failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun createUserProfile() {
        val firebaseUser = FirebaseUtils.currentUser
        if (firebaseUser == null) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = android.view.View.VISIBLE

        // Create user in Firestore
        val user = User(
            id = firebaseUser.uid,
            name = firebaseUser.displayName ?: "User",
            phone = firebaseUser.phoneNumber,
            email = firebaseUser.email
        )

        FirebaseUtils.usersCollection.document(firebaseUser.uid)
            .set(user.toMap())
            .addOnSuccessListener {
                binding.progressBar.visibility = android.view.View.GONE
                navigateToHome()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                Log.e(TAG, "Failed to create user", e)
                Toast.makeText(this, "Failed to save user data", Toast.LENGTH_SHORT).show()
            }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }

    companion object {
        private const val TAG = "OtpVerificationActivity"
    }
}
