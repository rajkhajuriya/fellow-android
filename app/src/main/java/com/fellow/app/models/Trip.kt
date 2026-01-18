package com.fellow.app.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Trip(
    @DocumentId
    val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerPhotoUrl: String? = null,
    val title: String = "",
    val destination: String = "",
    val description: String = "",
    val category: String = "Adventure", // Adventure, Leisure, Business, Cultural, Beach, Mountain
    val startDate: Timestamp = Timestamp.now(),
    val endDate: Timestamp = Timestamp.now(),
    val maxTravelers: Int = 5,
    val currentTravelers: Int = 1,
    val status: String = "open", // "open", "full", "completed"
    val createdAt: Timestamp = Timestamp.now()
) {
    // No-arg constructor for Firestore
    constructor() : this("", "", "", null, "", "", "", "Adventure", Timestamp.now(), Timestamp.now(), 5, 1, "open", Timestamp.now())

    fun toMap(): Map<String, Any> {
        val map = hashMapOf(
            "ownerId" to ownerId,
            "ownerName" to ownerName,
            "title" to title,
            "destination" to destination,
            "description" to description,
            "category" to category,
            "startDate" to startDate,
            "endDate" to endDate,
            "maxTravelers" to maxTravelers,
            "currentTravelers" to currentTravelers,
            "status" to status,
            "createdAt" to createdAt
        )
        ownerPhotoUrl?.let { map["ownerPhotoUrl"] = it }
        return map
    }

    fun isFull(): Boolean = currentTravelers >= maxTravelers

    fun availableSlots(): Int = maxTravelers - currentTravelers
}
