package com.kiyadev.cvmaker.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.kiyadev.cvmaker.R
import com.kiyadev.cvmaker.adapters.CVListAdapter
import com.kiyadev.cvmaker.model.CVInfo
import com.kiyadev.cvmaker.utils.CVFileManager
import java.io.File

class CVListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CVListAdapter
    private lateinit var cvFileManager: CVFileManager
    private val cvList = mutableListOf<CVInfo>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cv_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewCV)  // Pastikan ID ini benar
        cvFileManager = CVFileManager(requireContext())

        setupRecyclerView()
        loadCVList()
    }

    private fun setupRecyclerView() {
        adapter = CVListAdapter(
            requireContext(),
            cvList,
            onItemClick = { cvInfo ->
                openCVFile(cvInfo)
            },
            onDeleteClick = { cvInfo ->
                showDeleteConfirmation(cvInfo)
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun loadCVList() {
        val loadedList = cvFileManager.getAllCVInfos()
        cvList.clear()
        cvList.addAll(loadedList.reversed()) // Urutkan dari terbaru ke terlama
        adapter.notifyDataSetChanged()
    }

    private fun openCVFile(cvInfo: CVInfo) {
        val file = File(cvInfo.filePath)
        if (file.exists()) {
            try {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    requireContext(),
                    "${requireContext().packageName}.fileprovider",
                    file
                )

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Tidak dapat membuka file PDF", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "File CV tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteConfirmation(cvInfo: CVInfo) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus CV")
            .setMessage("Apakah Anda yakin ingin menghapus CV ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteCV(cvInfo)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteCV(cvInfo: CVInfo) {
        // Hapus file fisik
        val file = File(cvInfo.filePath)
        if (file.exists()) {
            file.delete()
        }

        // Hapus dari database
        cvFileManager.deleteCVInfo(cvInfo.id)

        // Refresh list
        loadCVList()

        Toast.makeText(requireContext(), "CV berhasil dihapus", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        // Reload list when returning to this fragment
        loadCVList()
    }
}