package com.kiyadev.cvmaker.model

data class CVData(
    val photoUri: String = "",
    val fullName: String = "",
    val jobTitle: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val linkedin: String = "",
    val summary: String = "",
    val workExperience: MutableList<WorkExperience> = mutableListOf(),
    val education: MutableList<Education> = mutableListOf(),
    val skills: MutableList<String> = mutableListOf(),
    val certifications: MutableList<String> = mutableListOf()
)

data class WorkExperience(
    val position: String,
    val company: String,
    val location: String,
    val startDate: String,
    val endDate: String,
    val responsibilities: MutableList<String>
)

data class Education(
    val degree: String,
    val institution: String,
    val location: String,
    val graduationYear: String
)