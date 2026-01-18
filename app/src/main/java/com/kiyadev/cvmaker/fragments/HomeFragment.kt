package com.kiyadev.cvmaker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.kiyadev.cvmaker.R
import com.kiyadev.cvmaker.utils.CVFileManager

class HomeFragment : Fragment() {

    private lateinit var cvFileManager: CVFileManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cvFileManager = CVFileManager(requireContext())

        // Handle system window insets
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Update statistik CV
        updateCVStatistics(view)

        // Setup click listeners
        setupClickListeners(view)
    }

    override fun onResume() {
        super.onResume()
        // Update statistik saat kembali ke fragment
        view?.let { updateCVStatistics(it) }
    }

    private fun updateCVStatistics(view: View) {
        val cvList = cvFileManager.getAllCVInfos()
        val totalCV = cvList.size
        val savedCV = cvList.size

        // Update TextViews
        val tvTotalCV = view.findViewById<TextView>(R.id.tvTotalCV)
        val tvSavedCV = view.findViewById<TextView>(R.id.tvSavedCV)

        tvTotalCV.text = totalCV.toString()
        tvSavedCV.text = savedCV.toString()
    }

    private fun setupClickListeners(view: View) {
        // Create New CV Button - ID now exists in layout
        val cardCreateNewCV = view.findViewById<MaterialCardView>(R.id.card_create_new_cv)
        cardCreateNewCV?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CreateCVFragment())
                .addToBackStack(null)
                .commit()
        }

        // View All CVs Button - ID now exists in layout
        val cardViewAllCVs = view.findViewById<MaterialCardView>(R.id.card_view_all_cvs)
        cardViewAllCVs?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CVListFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}