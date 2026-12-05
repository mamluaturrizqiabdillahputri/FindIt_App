package com.example.findit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

class ProfileActivity : AppCompatActivity() {

    private var tvUserName: TextView? = null
    private var tvUserRole: TextView? = null
    private var tvUserEmail: TextView? = null
    private var tvStatTotal: TextView? = null
    private var tvStatLost: TextView? = null
    private var tvStatFound: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBackHeader = findViewById<ImageButton>(R.id.btnBackHeader)
        btnBackHeader?.setOnClickListener { finish() }

        tvUserName = findViewById(R.id.tvUserName)
        tvUserRole = findViewById(R.id.tvUserRole)
        tvUserEmail = findViewById(R.id.tvUserEmail)
        tvStatTotal = findViewById(R.id.tvStatTotal)
        tvStatLost = findViewById(R.id.tvStatLost)
        tvStatFound = findViewById(R.id.tvStatFound)

        val btnLogout = findViewById<Button>(R.id.btnLogout)
        btnLogout?.setOnClickListener {
            UserManager.logout(this)
            Toast.makeText(this, "Berhasil keluar akun", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }

        renderProfileStatsAndHistory()
    }

    override fun onResume() {
        super.onResume()
        renderProfileStatsAndHistory()
    }

    private fun renderProfileStatsAndHistory() {
        val name = UserManager.getUserName(this)
        val email = UserManager.getUserEmail(this)
        val role = UserManager.getUserRole(this)

        tvUserName?.text = name
        tvUserEmail?.text = email
        tvUserRole?.text = role

        val userReports = ReportRepository.getAllReports().filter {
            it.reporterEmail.equals(email, ignoreCase = true)
        }

        val lostCount = userReports.count { it.reportType == "LOST" }
        val foundCount = userReports.count { it.reportType == "FOUND" }

        tvStatTotal?.text = userReports.size.toString()
        tvStatLost?.text = lostCount.toString()
        tvStatFound?.text = foundCount.toString()

        val cardHistory = findViewById<MaterialCardView>(R.id.cardReportItem)
        if (userReports.isNotEmpty()) {
            val sampleReport = userReports.first()
            val tvName = findViewById<TextView>(R.id.tvItemName)
            val tvCategory = findViewById<TextView>(R.id.tvItemCategory)
            val tvLocation = findViewById<TextView>(R.id.tvItemLocation)
            val tvBadge = findViewById<TextView>(R.id.tvReportTypeBadge)
            val ivPhoto = findViewById<ImageView>(R.id.ivItemPhoto)

            tvName?.text = sampleReport.itemName
            tvCategory?.text = sampleReport.category
            tvLocation?.text = "Lokasi: ${sampleReport.locationName}"

            if (sampleReport.reportType == "FOUND") {
                tvBadge?.text = "BARANG TEMUAN"
                tvBadge?.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_found))
            } else {
                tvBadge?.text = "BARANG HILANG"
                tvBadge?.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_lost))
            }

            if (!sampleReport.imageUri.isNullOrEmpty()) {
                try {
                    ivPhoto?.setImageURI(Uri.parse(sampleReport.imageUri))
                } catch (_: Exception) {
                    ivPhoto?.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }

            cardHistory?.setOnClickListener {
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("REPORT_ID", sampleReport.reportId)
                }
                startActivity(intent)
            }
        }
    }
}