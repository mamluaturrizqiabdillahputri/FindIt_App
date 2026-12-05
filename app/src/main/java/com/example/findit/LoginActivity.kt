package com.example.findit

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auto-navigate to MainActivity if already logged in
        if (UserManager.isLoggedIn(this)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginMain)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etLoginName = findViewById<TextInputEditText>(R.id.etLoginName)
        val etLoginEmail = findViewById<TextInputEditText>(R.id.etLoginEmail)
        val spLoginRole = findViewById<Spinner>(R.id.spLoginRole)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val roles = arrayOf(
            "Mahasiswa SV UGM - D4 SIG",
            "Mahasiswa UGM",
            "Dosen / Pengajar SV UGM",
            "Tenaga Kependidikan SV UGM",
            "Pengunjung / Tamu",
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spLoginRole?.adapter = adapter

        btnLogin?.setOnClickListener {
            val name = etLoginName?.text.toString().trim()
            val email = etLoginEmail?.text.toString().trim()
            val role = spLoginRole?.selectedItem.toString()

            if (name.isEmpty()) {
                etLoginName?.error = "Nama wajib diisi"
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                etLoginEmail?.error = "Email wajib diisi"
                return@setOnClickListener
            }

            UserManager.saveUser(this, name, email, role)
            Toast.makeText(this, "Selamat datang, $name!", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}