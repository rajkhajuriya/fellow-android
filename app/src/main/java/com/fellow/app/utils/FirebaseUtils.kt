package com.fellow.app.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseUtils {

    // Firebase instances
    val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    val firestore: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    // Collection references
    val usersCollection get() = firestore.collection("users")
    val tripsCollection get() = firestore.collection("trips")
    val joinRequestsCollection get() = firestore.collection("joinRequests")

    // Current user
    val currentUser: FirebaseUser? get() = auth.currentUser
    val currentUserId: String? get() = currentUser?.uid

    fun isLoggedIn(): Boolean = currentUser != null

    fun signOut() {
        auth.signOut()
    }
}
