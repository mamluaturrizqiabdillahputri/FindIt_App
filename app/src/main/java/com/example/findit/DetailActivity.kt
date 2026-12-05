package com.example.findit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetailActivity : AppCompatActivity() {

    private var currentReportId: String? = null
    private var tvBadgeStatus: TextView? = null
    private var isOwner: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBackHeader = findViewById<ImageButton>(R.id.btnBackHeader)
        btnBackHeader?.setOnClickListener { finish() }

        val ivPhoto = findViewById<ImageView>(R.id.ivDetailPhoto)
        val tvBadgeType = findViewById<TextView>(R.id.tvDetailBadgeType)
        tvBadgeStatus = findViewById(R.id.tvDetailBadgeStatus)
        val tvItemName = findViewById<TextView>(R.id.tvDetailItemName)
        val tvCategory = findViewById<TextView>(R.id.tvDetailCategory)
        val tvDateTime = findViewById<TextView>(R.id.tvDetailDateTime)
        val tvDescription = findViewById<TextView>(R.id.tvDetailDescription)
        val tvLocation = findViewById<TextView>(R.id.tvDetailLocation)
        val tvStorage = findViewById<TextView>(R.id.tvDetailStorage)
        val btnViewOnMap = findViewById<Button>(R.id.btnViewOnMap)
        val btnDeleteReport = findViewById<Button>(R.id.btnDeleteReport)

        // Get report ID from intent extra, or fallback to first report
        currentReportId = intent.getStringExtra("REPORT_ID") ?: "rep_1"
        val report = ReportRepository.getReportById(currentReportId!!) ?: ReportRepository.getAllReports().firstOrNull()

        if (report != null) {
            val loggedInEmail = UserManager.getUserEmail(this)
            isOwner = report.reporterEmail.equals(loggedInEmail, ignoreCase = true)

            tvItemName?.text = report.itemName
            tvCategory?.text = "Kategori: ${report.category}"
            tvDateTime?.text = "Waktu Kejadian: ${report.reportDate}"
            tvDescription?.text = report.description
            tvLocation?.text = "Lokasi Kejadian: ${report.locationName}"
            tvStorage?.text = "Pos Keamanan Sekolah Vokasi UGM (Pelapor: ${report.reporterName})"

            if (report.reportType == "FOUND") {
                tvBadgeType?.text = "BARANG TEMUAN"
                tvBadgeType?.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_found))
            } else {
                tvBadgeType?.text = "BARANG HILANG"
                tvBadgeType?.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_lost))
            }

            updateStatusBadgeUI(report.status)

            if (!report.imageUri.isNullOrEmpty()) {
                try {
                    ivPhoto?.setImageURI(Uri.parse(report.imageUri))
                } catch (_: Exception) {
                    ivPhoto?.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } else {
                ivPhoto?.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            // Enforce Ownership Controls
            if (isOwner) {
                btnDeleteReport?.visibility = View.VISIBLE
            } else {
                btnDeleteReport?.visibility = View.GONE
            }
        }

        // Allow changing status on status badge click
        tvBadgeStatus?.setOnClickListener {
            if (isOwner) {
                showStatusUpdateDialog()
            } else {
                Toast.makeText(this, "Hanya pelapor yang dapat mengedit status laporan ini", Toast.LENGTH_SHORT).show()
            }
        }

        btnViewOnMap?.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java).apply {
                putExtra("SELECTED_REPORT_ID", currentReportId)
            }
            startActivity(intent)
        }

        btnDeleteReport?.setOnClickListener {
            showDeleteConfirmationDialog()
        }
    }

    private fun updateStatusBadgeUI(status: String) {
        tvBadgeStatus?.text = status
        when (status) {
            "Dilaporkan" -> tvBadgeStatus?.setBackgroundColor(ContextCompat.getColor(this, R.color.status_reported))
            "Dalam proses pencarian" -> tvBadgeStatus?.setBackgroundColor(ContextCompat.getColor(this, R.color.status_in_progress))
            "Ditemukan / Dititipkan" -> tvBadgeStatus?.setBackgroundColor(ContextCompat.getColor(this, R.color.status_found))
            "Selesai" -> tvBadgeStatus?.setBackgroundColor(ContextCompat.getColor(this, R.color.status_completed))
            else -> tvBadgeStatus?.setBackgroundColor(ContextCompat.getColor(this, R.color.status_reported))
        }
    }

    private fun showStatusUpdateDialog() {
        val statuses = arrayOf(
            "Dilaporkan",
            "Dalam proses pencarian",
            "Ditemukan / Dititipkan",
            "Selesai"
        )
        AlertDialog.Builder(this)
            .setTitle("Ubah Status Laporan Saya")
            .setItems(statuses) { _, which ->
                val newStatus = statuses[which]
                currentReportId?.let { id ->
                    ReportRepository.updateReportStatus(id, newStatus) {
                        updateStatusBadgeUI(newStatus)
                        Toast.makeText(this, "Status laporan diperbarui: $newStatus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Laporan")
            .setMessage("Apakah Anda yakin ingin menghapus laporan ini secara permanen?")
            .setPositiveButton("Hapus") { _, _ ->
                currentReportId?.let { id ->
                    ReportRepository.deleteReport(id) { success ->
                        if (success) {
                            Toast.makeText(this, "Laporan berhasil dihapus", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this, "Gagal menghapus laporan", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}