package com.kiyadev.cvmaker.fragments

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textview.MaterialTextView
import com.kiyadev.cvmaker.EditProfileActivity
import com.kiyadev.cvmaker.LoginActivity
import com.kiyadev.cvmaker.R

class ProfileFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences

    private val editProfileLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            setupProfileInfo(requireView()) //
        }
    }

    companion object {
        const val PREF_NAME = "UserPrefs"
        const val KEY_IS_LOGGED_IN = "isLoggedIn"
        const val KEY_USER_EMAIL = "userEmail"
        const val KEY_FULL_NAME = "fullName"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        setupProfileInfo(view)
        setupClickListeners(view)
    }

    private fun setupProfileInfo(view: View) {
        val tvUsername = view.findViewById<MaterialTextView>(R.id.tvUsername)
        val tvEmail = view.findViewById<MaterialTextView>(R.id.tvEmail)

        val userEmail = sharedPreferences.getString(KEY_USER_EMAIL, "Email tidak ditemukan")
        tvUsername.text = userEmail?.substringBefore("@") ?: "User"
        tvEmail.text = userEmail
    }


    private fun setupClickListeners(view: View) {
        val cardLogout = view.findViewById<MaterialCardView>(R.id.card_logout)
        val btnEditProfile = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnEditProfile)

        cardLogout.setOnClickListener {
            showLogoutDialog()
        }

        btnEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            editProfileLauncher.launch(intent) // ← Gunakan launcher ini
        }
    }
    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin logout?")
            .setPositiveButton("Ya") { _, _ ->
                logout()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun logout() {
        with(sharedPreferences.edit()) {
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }

        // Navigate back to login
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        // Tutup activity utama jika ada
        activity?.finish()
    }
}