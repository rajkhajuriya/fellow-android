package com.fellow.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.fellow.app.auth.LoginActivity
import com.fellow.app.home.HomeActivity
import com.fellow.app.utils.FirebaseUtils

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is already logged in
        if (FirebaseUtils.isLoggedIn()) {
            // Go to home screen
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // Go to login screen
            startActivity(Intent(this, LoginActivity::class.java))
        }

        // Close splash activity
        finish()
    }
}
