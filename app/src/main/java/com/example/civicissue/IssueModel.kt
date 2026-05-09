package com.example.civicissue

data class IssueModel(

    var title: String? = "",
    var description: String? = "",
    var imageUri: String? = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var status: String? = "Pending",
    var userId: String? = "",
    var remark: String? = "",
    val date: String? = null,
    val time: String? = null
)