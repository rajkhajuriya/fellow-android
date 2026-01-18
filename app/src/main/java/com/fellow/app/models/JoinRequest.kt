package com.fellow.app.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class JoinRequest(
    @DocumentId
    val id: String = "",
    val tripId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String? = null,
    val status: String = "pending", // "pending", "accepted", "rejected"
    val requestedAt: Timestamp = Timestamp.now()
) {
    // No-arg constructor for Firestore
    constructor() : this("", "", "", "", null, "pending", Timestamp.now())

    fun toMap(): Map<String, Any?> {
        return hashMapOf(
            "tripId" to tripId,
            "userId" to userId,
            "userName" to userName,
            "userPhotoUrl" to userPhotoUrl,
            "status" to status,
            "requestedAt" to requestedAt
        )
    }

    fun isPending(): Boolean = status == "pending"
    fun isAccepted(): Boolean = status == "accepted"
    fun isRejected(): Boolean = status == "rejected"
}
