package com.fellow.app.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fellow.app.databinding.ActivityPhoneAuthBinding
import com.fellow.app.utils.FirebaseUtils
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class PhoneAuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhoneAuthBinding
    private var verificationId: String? = null
    private lateinit var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhoneAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPhoneAuthCallbacks()
        setupClickListeners()
    }

    private fun setupPhoneAuthCallbacks() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d(TAG, "onVerificationCompleted:$credential")
                // Auto-verification succeeded
                signInWithPhoneAuthCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(TAG, "onVerificationFailed", e)
                binding.progressBar.visibility = android.view.View.GONE
                Toast.makeText(this@PhoneAuthActivity, "Verification failed: ${e.message}", Toast.LENGTH_LONG).show()
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d(TAG, "onCodeSent:$verificationId")
                this@PhoneAuthActivity.verificationId = verificationId
                binding.progressBar.visibility = android.view.View.GONE

                // Navigate to OTP screen
                val intent = Intent(this@PhoneAuthActivity, OtpVerificationActivity::class.java)
                intent.putExtra("verificationId", verificationId)
                intent.putExtra("phoneNumber", binding.etPhone.text.toString())
                startActivity(intent)
                finish()
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnSendOtp.setOnClickListener {
            val phoneNumber = binding.etPhone.text.toString().trim()
            if (validatePhoneNumber(phoneNumber)) {
                sendVerificationCode(phoneNumber)
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun validatePhoneNumber(phone: String): Boolean {
        if (phone.isEmpty()) {
            binding.etPhone.error = "Phone number is required"
            return false
        }
        if (!phone.startsWith("+")) {
            binding.etPhone.error = "Phone number must start with country code (e.g., +1)"
            return false
        }
        if (phone.length < 10) {
            binding.etPhone.error = "Phone number is too short"
            return false
        }
        return true
    }

    private fun sendVerificationCode(phoneNumber: String) {
        binding.progressBar.visibility = android.view.View.VISIBLE

        val options = PhoneAuthOptions.newBuilder(FirebaseUtils.auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        binding.progressBar.visibility = android.view.View.VISIBLE

        FirebaseUtils.auth.signInWithCredential(credential)
            .addOnSuccessListener {
                // User signed in successfully, navigate to OTP screen for final setup
                val intent = Intent(this, OtpVerificationActivity::class.java)
                intent.putExtra("autoVerified", true)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                binding.progressBar.visibility = android.view.View.GONE
                Log.w(TAG, "signInWithCredential:failure", e)
                Toast.makeText(this, "Sign in failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    companion object {
        private const val TAG = "PhoneAuthActivity"
    }
}
