package com.example.findit

data class Report(
    val reportId: String = "",
    val reportType: String = "LOST", // "LOST" or "FOUND"
    val itemName: String = "",
    val category: String = "",
    val description: String = "",
    val imageUri: String? = null,
    val imageUrl: String? = null,
    val reportDate: String = "",
    val latitude: Double = -7.7749,
    val longitude: Double = 110.3744,
    val locationName: String = "",
    val status: String = "Dilaporkan",
    val reporterName: String = "Budi Santoso",
    val reporterEmail: String = "budi.santoso@mail.ugm.ac.id",
    val createdAt: Long = System.currentTimeMillis()
)