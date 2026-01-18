package com.fellow.app.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val email: String? = null,
    val phone: String? = null,
    val photoUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now()
) {
    // No-arg constructor for Firestore
    constructor() : this("", "", null, null, null, Timestamp.now())

    fun toMap(): Map<String, Any?> {
        return hashMapOf(
            "name" to name,
            "email" to email,
            "phone" to phone,
            "photoUrl" to photoUrl,
            "createdAt" to createdAt
        )
    }
}
