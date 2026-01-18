package com.kiyadev.cvmaker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.kiyadev.cvmaker.fragments.ProfileFragment

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var btnSave: MaterialButton

    private val sharedPreferences by lazy {
        getSharedPreferences(ProfileFragment.PREF_NAME, Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        initViews()
        loadCurrentData()
        setupClickListeners()
    }

    private fun initViews() {
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun loadCurrentData() {
        val savedEmail = sharedPreferences.getString(ProfileFragment.KEY_USER_EMAIL, "") // ← Harus ""
        val savedFullName = sharedPreferences.getString(ProfileFragment.KEY_FULL_NAME, null)

        val displayName = savedFullName ?: run {
            savedEmail?.takeIf { it.isNotEmpty() && it.contains("@") }
                ?.substringBefore("@")
                ?.replaceFirstChar { it.uppercase() }
                ?: "User"
        }

        etFullName.setText(displayName)
        etEmail.setText(savedEmail)
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (fullName.isEmpty()) {
                etFullName.error = "Nama tidak boleh kosong"
                etFullName.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Email tidak valid"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            // Simpan ke SharedPreferences
            with(sharedPreferences.edit()) {
                putString(ProfileFragment.KEY_FULL_NAME, fullName)
                putString(ProfileFragment.KEY_USER_EMAIL, email)
                apply() // Pastikan menggunakan apply()
            }

            setResult(RESULT_OK) // ← PENTING: Kirim RESULT_OK
            finish()             // ← Tutup activity
        }
    }
}