package com.example.findit

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.view.View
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
import com.google.android.material.chip.Chip
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap

class MapActivity : AppCompatActivity() {

    private var mapView: MapView? = null
    private var mapLibreMap: MapLibreMap? = null
    private var currentFilter: String = "ALL"
    private var selectedReport: Report? = null

    private var incMarkerInfoCard: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize MapLibre before setContentView
        MapLibre.getInstance(this)

        enableEdgeToEdge()
        setContentView(R.layout.activity_map)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBackHeader = findViewById<ImageButton>(R.id.btnBackHeader)
        btnBackHeader?.setOnClickListener { finish() }

        incMarkerInfoCard = findViewById(R.id.incMarkerInfoCard)
        incMarkerInfoCard?.visibility = View.GONE

        // Setup MapView
        mapView = findViewById(R.id.mapView)
        mapView?.onCreate(savedInstanceState)
        mapView?.getMapAsync { map ->
            mapLibreMap = map
            setupMapStyleAndMarkers()
        }

        // Setup Filter Chips
        val chipFilterAll = findViewById<Chip>(R.id.chipFilterAll)
        val chipFilterLost = findViewById<Chip>(R.id.chipFilterLost)
        val chipFilterFound = findViewById<Chip>(R.id.chipFilterFound)

        chipFilterAll?.setOnClickListener {
            currentFilter = "ALL"
            setupMapStyleAndMarkers()
            Toast.makeText(this, "Filter: Semua Laporan", Toast.LENGTH_SHORT).show()
        }
        chipFilterLost?.setOnClickListener {
            currentFilter = "LOST"
            setupMapStyleAndMarkers()
            Toast.makeText(this, "Filter: Barang Hilang", Toast.LENGTH_SHORT).show()
        }
        chipFilterFound?.setOnClickListener {
            currentFilter = "FOUND"
            setupMapStyleAndMarkers()
            Toast.makeText(this, "Filter: Barang Temuan", Toast.LENGTH_SHORT).show()
        }

        // Card Click Handler -> Navigate to DetailActivity
        val cardReportItem = findViewById<MaterialCardView>(R.id.cardReportItem)
        cardReportItem?.setOnClickListener {
            selectedReport?.let { report ->
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("REPORT_ID", report.reportId)
                }
                startActivity(intent)
            }
        }
    }

    private fun setupMapStyleAndMarkers() {
        val map = mapLibreMap ?: return

        // OpenFreeMap Bright Style centred at Sekolah Vokasi UGM, Yogyakarta
        val styleUrl = "https://tiles.openfreemap.org/styles/bright"
        map.setStyle(styleUrl) { _ ->
            // Center camera on Sekolah Vokasi UGM (-7.7749, 110.3744)
            val ugmLocation = LatLng(-7.7749, 110.3744)
            val cameraPosition = CameraPosition.Builder()
                .target(ugmLocation)
                .zoom(16.0)
                .build()
            map.cameraPosition = cameraPosition

            // Clear old markers
            map.clear()

            // Prepare Custom Vector Icon Markers (Red Pin vs Green Pin)
            val iconFactory = IconFactory.getInstance(this)
            val lostBitmap = bitmapFromVector(R.drawable.ic_marker_lost)
            val foundBitmap = bitmapFromVector(R.drawable.ic_marker_found)
            val lostIcon = iconFactory.fromBitmap(lostBitmap)
            val foundIcon = iconFactory.fromBitmap(foundBitmap)

            // Filter & Add Markers from Database Repository
            val reports = ReportRepository.searchReports("", currentFilter)
            val markerMap = mutableMapOf<Marker, Report>()

            for (report in reports) {
                val position = LatLng(report.latitude, report.longitude)
                val typeTitle = if (report.reportType == "FOUND") "[TEMUAN] ${report.itemName}" else "[HILANG] ${report.itemName}"
                val icon = if (report.reportType == "FOUND") foundIcon else lostIcon

                val markerOptions = MarkerOptions()
                    .position(position)
                    .title(typeTitle)
                    .snippet(report.locationName)
                    .icon(icon)

                val marker = map.addMarker(markerOptions)
                if (marker != null) {
                    markerMap[marker] = report
                }
            }

            // Marker Click Listener
            map.setOnMarkerClickListener { clickedMarker ->
                val report = markerMap[clickedMarker]
                if (report != null) {
                    showMarkerInfoCard(report)
                }
                true
            }

            // Check if specific report requested via Intent
            val requestedId = intent.getStringExtra("SELECTED_REPORT_ID")
            if (requestedId != null) {
                val reqReport = ReportRepository.getReportById(requestedId)
                if (reqReport != null) {
                    showMarkerInfoCard(reqReport)
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(reqReport.latitude, reqReport.longitude))
                        .zoom(17.0)
                        .build()
                }
            } else if (reports.isNotEmpty()) {
                showMarkerInfoCard(reports.first())
            }
        }
    }

    private fun bitmapFromVector(vectorResId: Int): Bitmap {
        val drawable = ContextCompat.getDrawable(this, vectorResId)!!
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun showMarkerInfoCard(report: Report) {
        selectedReport = report
        incMarkerInfoCard?.visibility = View.VISIBLE

        val ivPhoto = findViewById<ImageView>(R.id.ivItemPhoto)
        val tvBadge = findViewById<TextView>(R.id.tvReportTypeBadge)
        val tvCategory = findViewById<TextView>(R.id.tvItemCategory)
        val tvName = findViewById<TextView>(R.id.tvItemName)
        val tvLocation = findViewById<TextView>(R.id.tvItemLocation)

        tvName?.text = report.itemName
        tvCategory?.text = report.category
        tvLocation?.text = "Lokasi: ${report.locationName}"

        if (report.reportType == "FOUND") {
            tvBadge?.text = "BARANG TEMUAN"
            tvBadge?.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_found))
        } else {
            tvBadge?.text = "BARANG HILANG"
            tvBadge?.setBackgroundColor(ContextCompat.getColor(this, R.color.badge_lost))
        }

        if (!report.imageUri.isNullOrEmpty()) {
            try {
                ivPhoto?.setImageURI(Uri.parse(report.imageUri))
            } catch (_: Exception) {
                ivPhoto?.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            ivPhoto?.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    override fun onStart() {
        super.onStart()
        mapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView?.onPause()
    }

    override fun onStop() {
        super.onStop()
        mapView?.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView?.onSaveInstanceState(outState)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView?.onLowMemory()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView?.onDestroy()
    }
}