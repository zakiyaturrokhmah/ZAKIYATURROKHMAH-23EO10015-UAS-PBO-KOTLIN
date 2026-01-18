package com.kiyadev.cvmaker.model

import java.util.Date

data class CVInfo(
    val id: String = java.util.UUID.randomUUID().toString(),
    val fileName: String,
    val fullName: String,
    val jobTitle: String,
    val createdDate: Long = System.currentTimeMillis(),
    val filePath: String
)