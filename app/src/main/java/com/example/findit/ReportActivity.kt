package com.example.findit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.util.Calendar
import java.util.Locale

class ReportActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private var tempCameraUri: Uri? = null
    private var ivPreviewPhoto: ImageView? = null
    private var svReportForm: ScrollView? = null

    // Gallery Picker Launcher
    private val selectGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            ivPreviewPhoto?.setImageURI(uri)
            Toast.makeText(this, "Foto dari galeri berhasil dipilih", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera Launcher
    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success: Boolean ->
        if (success && (tempCameraUri != null)) {
            selectedImageUri = tempCameraUri
            ivPreviewPhoto?.setImageURI(selectedImageUri)
            Toast.makeText(this, "Foto dari kamera berhasil diambil", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report)

        svReportForm = findViewById(R.id.svReportForm)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reportMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnBackHeader = findViewById<ImageButton>(R.id.btnBackHeader)
        btnBackHeader?.setOnClickListener { finish() }

        val rgReportType = findViewById<RadioGroup>(R.id.rgReportType)
        val rbLost = findViewById<RadioButton>(R.id.rbLost)
        val rbFound = findViewById<RadioButton>(R.id.rbFound)
        val etItemName = findViewById<TextInputEditText>(R.id.etItemName)
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val etDescription = findViewById<TextInputEditText>(R.id.etDescription)
        ivPreviewPhoto = findViewById(R.id.ivPreviewPhoto)
        val btnSelectPhoto = findViewById<Button>(R.id.btnSelectPhoto)
        val etDateTime = findViewById<TextInputEditText>(R.id.etDateTime)
        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val btnPickLocation = findViewById<Button>(R.id.btnPickLocation)
        val btnGpsLocation = findViewById<Button>(R.id.btnGpsLocation)
        val btnSubmitReport = findViewById<Button>(R.id.btnSubmitReport)

        // Ensure ScrollView scrolls when location field gets focus
        etLocation?.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                svReportForm?.postDelayed({
                    svReportForm?.fullScroll(ScrollView.FOCUS_DOWN)
                }, 200)
            }
        }

        etDescription?.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                svReportForm?.postDelayed({
                    svReportForm?.smoothScrollTo(0, etDescription.top)
                }, 200)
            }
        }

        // Pre-select Report Type from Intent Extra
        val initialType = intent.getStringExtra("REPORT_TYPE")
        if (initialType == "FOUND") {
            rbFound?.isChecked = true
        } else {
            rbLost?.isChecked = true
        }

        // Setup Category Spinner
        val categories = arrayOf(
            "Elektronik & Gadget",
            "Dokumen & Kartu Identitas",
            "Kunci Motor / Rumah",
            "Dompet & Uang",
            "Pakaian & Aksesoris",
            "Buku & Alat Tulis",
            "Lain-lain",
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategory?.adapter = adapter

        // Photo Action: Choose Camera or Gallery
        btnSelectPhoto?.setOnClickListener {
            showImageSourceDialog()
        }

        // Date & Time Picker Action
        etDateTime?.setOnClickListener {
            showDateTimePicker(etDateTime)
        }

        // GPS Location Simulation
        btnGpsLocation?.setOnClickListener {
            etLocation?.setText(R.string.sample_detail_location)
            Toast.makeText(this, "Lokasi GPS berhasil didapatkan!", Toast.LENGTH_SHORT).show()
        }

        // Pick Location on Map Action
        btnPickLocation?.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }

        // Submit Report Action with Validation
        btnSubmitReport?.setOnClickListener {
            if (validateForm(etItemName, etDescription, etDateTime, etLocation)) {
                val reportType = if (rgReportType?.checkedRadioButtonId == R.id.rbFound) "FOUND" else "LOST"
                val reportTypeName = if (reportType == "FOUND") "Barang Temuan" else "Barang Hilang"
                val itemName = etItemName?.text.toString().trim()
                val category = spCategory?.selectedItem.toString()
                val description = etDescription?.text.toString().trim()
                val dateTime = etDateTime?.text.toString().trim()
                val location = etLocation?.text.toString().trim()

                val newReport = Report(
                    reportId = "rep_${System.currentTimeMillis()}",
                    reportType = reportType,
                    itemName = itemName,
                    category = category,
                    description = description,
                    imageUri = selectedImageUri?.toString(),
                    reportDate = dateTime,
                    latitude = -7.7749,
                    longitude = 110.3744,
                    locationName = location,
                    status = "Dilaporkan",
                    reporterName = UserManager.getUserName(this),
                    reporterEmail = UserManager.getUserEmail(this),
                )

                ReportRepository.addReport(newReport) {
                    Toast.makeText(
                        this,
                        "Laporan $reportTypeName \"${newReport.itemName}\" berhasil disimpan!",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            }
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Ambil Foto dari Kamera", "Pilih Foto dari Galeri")
        AlertDialog.Builder(this)
            .setTitle("Pilih Sumber Foto")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> selectGalleryLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun openCamera() {
        val tempFile = File(cacheDir, "report_photo_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            this,
            "$packageName.fileprovider",
            tempFile
        )
        tempCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    private fun showDateTimePicker(targetEditText: TextInputEditText?) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
                val formattedDateTime = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%d %02d:%02d WIB",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear,
                    selectedHour,
                    selectedMinute
                )
                targetEditText?.setText(formattedDateTime)
            }, hour, minute, true)

            timePickerDialog.show()
        }, year, month, day)

        datePickerDialog.show()
    }

    private fun validateForm(
        etItemName: TextInputEditText?,
        etDescription: TextInputEditText?,
        etDateTime: TextInputEditText?,
        etLocation: TextInputEditText?
    ): Boolean {
        var isValid = true

        val itemName = etItemName?.text.toString().trim()
        val description = etDescription?.text.toString().trim()
        val dateTime = etDateTime?.text.toString().trim()
        val location = etLocation?.text.toString().trim()

        if (itemName.isEmpty()) {
            etItemName?.error = "Nama barang wajib diisi"
            isValid = false
        }

        if (description.isEmpty()) {
            etDescription?.error = "Deskripsi barang wajib diisi"
            isValid = false
        }

        if (dateTime.isEmpty()) {
            etDateTime?.error = "Tanggal & waktu kejadian wajib diisi"
            isValid = false
        }

        if (location.isEmpty()) {
            etLocation?.error = "Lokasi barang wajib diisi"
            isValid = false
        }

        if (!isValid) {
            Toast.makeText(this, "Mohon lengkapi seluruh field yang wajib diisi", Toast.LENGTH_SHORT).show()
        } else if (selectedImageUri == null) {
            Toast.makeText(this, "Catatan: Foto barang belum dipilih", Toast.LENGTH_SHORT).show()
        }

        return isValid
    }
}