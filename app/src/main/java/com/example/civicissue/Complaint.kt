package com.example.civicissue

data class Complaint(
    var id: String = "",
    val issueType: String = "",
    val description: String = "",
    val location: String = "",
    val image: String = "",
    var status: String = "Pending",
    val date: String? = null,
    val time: String? = null,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0
// 🔥 REQUIRED
)