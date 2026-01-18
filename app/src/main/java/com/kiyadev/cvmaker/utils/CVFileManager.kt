package com.kiyadev.cvmaker.utils

import android.content.Context
import com.kiyadev.cvmaker.model.CVInfo
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class CVFileManager(private val context: Context) {

    companion object {
        private const val CV_LIST_FILE = "cv_list.json"
    }

    fun saveCVInfo(cvInfo: CVInfo) {
        val cvList = getAllCVInfos().toMutableList()
        // Check if CV with same ID already exists, replace it
        val existingIndex = cvList.indexOfFirst { it.id == cvInfo.id }
        if (existingIndex != -1) {
            cvList[existingIndex] = cvInfo
        } else {
            cvList.add(cvInfo)
        }
        writeCVListToFile(cvList)
    }

    fun getAllCVInfos(): List<CVInfo> {
        val file = getFile()
        if (!file.exists()) {
            return emptyList()
        }

        return try {
            val content = file.readText()
            if (content.isBlank()) {
                return emptyList()
            }

            val jsonArray = JSONArray(content)
            val cvList = mutableListOf<CVInfo>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val cvInfo = CVInfo(
                    id = jsonObject.optString("id"),
                    fileName = jsonObject.optString("fileName"),
                    fullName = jsonObject.optString("fullName"),
                    jobTitle = jsonObject.optString("jobTitle"),
                    createdDate = jsonObject.optLong("createdDate", 0),
                    filePath = jsonObject.optString("filePath")
                )
                cvList.add(cvInfo)
            }
            cvList
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun deleteCVInfo(cvId: String) {
        val cvList = getAllCVInfos().filter { it.id != cvId }.toMutableList()
        writeCVListToFile(cvList)
    }

    private fun writeCVListToFile(cvList: List<CVInfo>) {
        val jsonArray = JSONArray()
        cvList.forEach { cvInfo ->
            val jsonObject = JSONObject().apply {
                put("id", cvInfo.id)
                put("fileName", cvInfo.fileName)
                put("fullName", cvInfo.fullName)
                put("jobTitle", cvInfo.jobTitle)
                put("createdDate", cvInfo.createdDate)
                put("filePath", cvInfo.filePath)
            }
            jsonArray.put(jsonObject)
        }
        getFile().writeText(jsonArray.toString())
    }

    private fun getFile(): File {
        return File(context.filesDir, CV_LIST_FILE)
    }

    fun getCVDirectory(): File {
        return File(context.getExternalFilesDir(null), "CV")
    }
}