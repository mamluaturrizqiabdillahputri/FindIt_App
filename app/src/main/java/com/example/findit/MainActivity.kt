package com.example.findit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private var llReportList: LinearLayout? = null
    private var etSearch: EditText? = null
    private var tvHeaderGreeting: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        llReportList = findViewById(R.id.llReportList)
        etSearch = findViewById(R.id.etSearch)
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting)

        val cardReportLost = findViewById<MaterialCardView>(R.id.cardReportLost)
        val cardReportFound = findViewById<MaterialCardView>(R.id.cardReportFound)
        val cardOpenMap = findViewById<MaterialCardView>(R.id.cardOpenMap)
        val cardOpenProfile = findViewById<MaterialCardView>(R.id.cardOpenProfile)

        cardReportLost?.setOnClickListener {
            val intent = Intent(this, ReportActivity::class.java).apply {
                putExtra("REPORT_TYPE", "LOST")
            }
            startActivity(intent)
        }

        cardReportFound?.setOnClickListener {
            val intent = Intent(this, ReportActivity::class.java).apply {
                putExtra("REPORT_TYPE", "FOUND")
            }
            startActivity(intent)
        }

        cardOpenMap?.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }

        cardOpenProfile?.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        // Live Search Filter
        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderReportsList(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        val userName = UserManager.getUserName(this)
        tvHeaderGreeting?.text = getString(R.string.greeting_user, userName)
        renderReportsList(etSearch?.text?.toString().orEmpty())
    }

    private fun renderReportsList(query: String) {
        llReportList?.removeAllViews()
        val reports = ReportRepository.searchReports(query)

        if (reports.isEmpty()) {
            val emptyTextView = TextView(this).apply {
                text = "Tidak ada laporan yang ditemukan."
                setTextColor(ContextCompat.getColor(context, R.color.gray_text))
                textSize = 14f
                setPadding(48, 32, 48, 32)
            }
            llReportList?.addView(emptyTextView)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (report in reports) {
            val itemView = inflater.inflate(R.layout.item_report_card, llReportList, false)
            val card = itemView.findViewById<MaterialCardView>(R.id.cardReportItem)
            val ivPhoto = itemView.findViewById<ImageView>(R.id.ivItemPhoto)
            val tvBadge = itemView.findViewById<TextView>(R.id.tvReportTypeBadge)
            val tvCategory = itemView.findViewById<TextView>(R.id.tvItemCategory)
            val tvName = itemView.findViewById<TextView>(R.id.tvItemName)
            val tvLocation = itemView.findViewById<TextView>(R.id.tvItemLocation)

            tvName.text = report.itemName
            tvCategory.text = report.category
            tvLocation.text = "Lokasi: ${report.locationName}"

            if (report.reportType == "FOUND") {
                tvBadge.text = "BARANG TEMUAN"
                tvBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_found))
            } else {
                tvBadge.text = "BARANG HILANG"
                tvBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_lost))
            }

            if (!report.imageUri.isNullOrEmpty()) {
                try {
                    ivPhoto.setImageURI(Uri.parse(report.imageUri))
                } catch (_: Exception) {
                    ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } else {
                ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            card.setOnClickListener {
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("REPORT_ID", report.reportId)
                }
                startActivity(intent)
            }

            llReportList?.addView(itemView)
        }
    }
}