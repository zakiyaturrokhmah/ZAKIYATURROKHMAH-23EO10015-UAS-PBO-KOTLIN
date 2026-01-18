package com.kiyadev.cvmaker.adapters

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.kiyadev.cvmaker.R
import com.kiyadev.cvmaker.model.CVInfo
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CVListAdapter(
    private val context: Context,
    private val cvList: MutableList<CVInfo>,
    private val onItemClick: (CVInfo) -> Unit,
    private val onDeleteClick: (CVInfo) -> Unit
) : RecyclerView.Adapter<CVListAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFullName: TextView = itemView.findViewById(R.id.tvFullName)
        val tvJobTitle: TextView = itemView.findViewById(R.id.tvJobTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_cv_list, parent, false) // Pastikan ini benar
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cvInfo = cvList[position]

        holder.tvFullName.text = cvInfo.fullName
        holder.tvJobTitle.text = cvInfo.jobTitle

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.tvDate.text = dateFormat.format(Date(cvInfo.createdDate))

        holder.itemView.setOnClickListener {
            onItemClick(cvInfo)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(cvInfo)
        }
    }

    override fun getItemCount(): Int = cvList.size

    fun updateList(newList: List<CVInfo>) {
        cvList.clear()
        cvList.addAll(newList)
        notifyDataSetChanged()
    }

    private fun shareCV(cvInfo: CVInfo) {
        val file = File(cvInfo.filePath)
        if (file.exists()) {
            try {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                context.startActivity(Intent.createChooser(shareIntent, "Bagikan CV"))
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Gagal membagikan file: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "File CV tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }
}