package com.example.findit

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

object ReportRepository {

    private val reportsList = mutableListOf<Report>()
    private var firestore: FirebaseFirestore? = null
    private var storage: FirebaseStorage? = null

    init {
        try {
            firestore = FirebaseFirestore.getInstance()
            storage = FirebaseStorage.getInstance()
        } catch (_: Exception) {
            // Firebase not initialized with google-services.json yet; fallback gracefully
        }

        // Pre-populate sample campus reports for Sekolah Vokasi UGM
        if (reportsList.isEmpty()) {
            reportsList.addAll(
                listOf(
                    Report(
                        reportId = "rep_1",
                        reportType = "LOST",
                        itemName = "Kunci Motor Honda Vario",
                        category = "Kunci Motor / Rumah",
                        description = "Gantungan kunci akrilik logo UGM, hilang di sekitar Parkiran TILC SV UGM.",
                        imageUri = null,
                        imageUrl = null,
                        reportDate = "14/05/2025 10:30 WIB",
                        latitude = -7.7749,
                        longitude = 110.3744,
                        locationName = "Gedung TILC SV UGM",
                        status = "Dilaporkan",
                        reporterName = "Budi Santoso",
                        reporterEmail = "budi.santoso@mail.ugm.ac.id",
                        createdAt = System.currentTimeMillis() - 86400000
                    ),
                    Report(
                        reportId = "rep_2",
                        reportType = "FOUND",
                        itemName = "Dompet Kulit Cokelat",
                        category = "Dompet & Uang",
                        description = "Ditemukan dompet berisi KTM atas nama Mahasiswa SV UGM dan SIM C di meja Perpustakaan.",
                        imageUri = null,
                        imageUrl = null,
                        reportDate = "14/05/2025 14:15 WIB",
                        latitude = -7.7755,
                        longitude = 110.3751,
                        locationName = "Perpustakaan SV UGM",
                        status = "Ditemukan / Dititipkan",
                        reporterName = "Siti Rahmawati",
                        reporterEmail = "siti.rahmawati@mail.ugm.ac.id",
                        createdAt = System.currentTimeMillis() - 43200000
                    ),
                    Report(
                        reportId = "rep_3",
                        reportType = "LOST",
                        itemName = "KTM UGM D4 SIG",
                        category = "Dokumen & Kartu Identitas",
                        description = "Kartu Tanda Mahasiswa UGM angkatan 2023, terjatuh di sekitar Kantin SV UGM.",
                        imageUri = null,
                        imageUrl = null,
                        reportDate = "15/05/2025 08:00 WIB",
                        latitude = -7.7742,
                        longitude = 110.3740,
                        locationName = "Kantin Sekolah Vokasi UGM",
                        status = "Dalam proses pencarian",
                        reporterName = "Budi Santoso",
                        reporterEmail = "budi.santoso@mail.ugm.ac.id",
                        createdAt = System.currentTimeMillis() - 3600000
                    )
                )
            )
        }
    }

    fun getAllReports(): List<Report> {
        return reportsList.toList()
    }

    fun getReportById(id: String): Report? {
        return reportsList.find { it.reportId == id }
    }

    fun addReport(report: Report, onComplete: (Boolean) -> Unit) {
        reportsList.add(0, report)

        firestore?.let { db ->
            db.collection("reports")
                .document(report.reportId)
                .set(reportToMap(report))
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(true) }
        } ?: run {
            onComplete(true)
        }
    }

    fun updateReportStatus(reportId: String, newStatus: String, onComplete: (Boolean) -> Unit) {
        val index = reportsList.indexOfFirst { it.reportId == reportId }
        if (index != -1) {
            val updated = reportsList[index].copy(status = newStatus)
            reportsList[index] = updated

            firestore?.let { db ->
                db.collection("reports")
                    .document(reportId)
                    .update("status", newStatus)
                    .addOnSuccessListener { onComplete(true) }
                    .addOnFailureListener { onComplete(true) }
            } ?: run {
                onComplete(true)
            }
        } else {
            onComplete(false)
        }
    }

    fun deleteReport(reportId: String, onComplete: (Boolean) -> Unit) {
        val removed = reportsList.removeAll { it.reportId == reportId }

        firestore?.let { db ->
            db.collection("reports")
                .document(reportId)
                .delete()
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(removed) }
        } ?: run {
            onComplete(removed)
        }
    }

    fun searchReports(query: String, typeFilter: String? = null): List<Report> {
        val q = query.trim().lowercase()
        return reportsList.filter { report ->
            val matchesQuery = q.isEmpty() ||
                    report.itemName.lowercase().contains(q) ||
                    report.category.lowercase().contains(q) ||
                    report.description.lowercase().contains(q) ||
                    report.locationName.lowercase().contains(q)

            val matchesType = typeFilter == null || typeFilter == "ALL" || report.reportType == typeFilter
            matchesQuery && matchesType
        }
    }

    private fun reportToMap(report: Report): Map<String, Any?> {
        return mapOf(
            "reportId" to report.reportId,
            "reportType" to report.reportType,
            "itemName" to report.itemName,
            "category" to report.category,
            "description" to report.description,
            "imageUrl" to report.imageUrl,
            "reportDate" to report.reportDate,
            "latitude" to report.latitude,
            "longitude" to report.longitude,
            "locationName" to report.locationName,
            "status" to report.status,
            "reporterName" to report.reporterName,
            "reporterEmail" to report.reporterEmail,
            "createdAt" to report.createdAt
        )
    }
}