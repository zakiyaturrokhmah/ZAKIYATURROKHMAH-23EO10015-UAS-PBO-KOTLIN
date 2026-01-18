package com.kiyadev.cvmaker.fragments

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.kiyadev.cvmaker.R
import com.kiyadev.cvmaker.model.CVData
import com.kiyadev.cvmaker.model.Education
import com.kiyadev.cvmaker.model.WorkExperience
import com.kiyadev.cvmaker.utils.CVFileManager
import com.kiyadev.cvmaker.utils.PdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

class CreateCVFragment : Fragment() {

    private var ivPhoto: ImageView? = null
    private var btnUploadPhoto: MaterialButton? = null
    private var etFullName: TextInputEditText? = null
    private var etJobTitle: TextInputEditText? = null
    private var etEmail: TextInputEditText? = null
    private var etPhone: TextInputEditText? = null
    private var etAddress: TextInputEditText? = null
    private var etLinkedin: TextInputEditText? = null
    private var etSummary: TextInputEditText? = null
    private var etSkills: TextInputEditText? = null
    private var etCertifications: TextInputEditText? = null
    private var btnGenerate: MaterialButton? = null
    private var btnAddWorkExperience: MaterialButton? = null
    private var btnAddEducation: MaterialButton? = null
    private var workExperienceContainer: LinearLayout? = null
    private var educationContainer: LinearLayout? = null

    private var selectedPhotoUri: Uri? = null
    private var workExperienceCount = 0
    private var educationCount = 0

    private var skillsCount = 0
    private var certificationsCount = 0
    private var btnAddSkill: MaterialButton? = null
    private var btnAddCertification: MaterialButton? = null
    private var skillsContainer: LinearLayout? = null
    private var certificationsContainer: LinearLayout? = null

    private var cachedPhotoFile: File? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val cachedUri = copyImageToCache(it)
            if (cachedUri != null) {
                selectedPhotoUri = cachedUri
                try {
                    val inputStream = requireContext().contentResolver.openInputStream(cachedUri)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()
                    ivPhoto?.setImageBitmap(bitmap)
                } catch (e: Exception) {
                    Log.e("CreateCVFragment", "Gagal muat foto dari cache", e)
                    Toast.makeText(requireContext(), "Gagal memuat foto", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Gagal menyimpan foto sementara", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            pickImage()
        } else {
            showPermissionDeniedDialog()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_create_cv, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupListeners()

        // 🔥 RESET FORM SETIAP KALI FRAGMENT DITAMPILKAN
        resetForm()
    }

    private fun initViews(view: View) {
        ivPhoto = view.findViewById(R.id.ivPhoto)
        btnUploadPhoto = view.findViewById(R.id.btnUploadPhoto)
        etFullName = view.findViewById(R.id.etFullName)
        etJobTitle = view.findViewById(R.id.etJobTitle)
        etEmail = view.findViewById(R.id.etEmail)
        etPhone = view.findViewById(R.id.etPhone)
        etAddress = view.findViewById(R.id.etAddress)
        etLinkedin = view.findViewById(R.id.etLinkedin)
        etSummary = view.findViewById(R.id.etSummary)
        etSkills = view.findViewById(R.id.etSkill)
        etCertifications = view.findViewById(R.id.etCertification)
        btnGenerate = view.findViewById(R.id.btnGenerate)
        btnAddWorkExperience = view.findViewById(R.id.btnAddWorkExperience)
        btnAddEducation = view.findViewById(R.id.btnAddEducation)
        workExperienceContainer = view.findViewById(R.id.workExperienceContainer)
        educationContainer = view.findViewById(R.id.educationContainer)
        btnAddSkill = view.findViewById(R.id.btnAddSkill)
        btnAddCertification = view.findViewById(R.id.btnAddCertification)
        skillsContainer = view.findViewById(R.id.skillsContainer)
        certificationsContainer = view.findViewById(R.id.certificationsContainer)
    }

    private fun resetForm() {
        // Reset text fields
        etFullName?.setText("")
        etJobTitle?.setText("")
        etEmail?.setText("")
        etPhone?.setText("")
        etAddress?.setText("")
        etLinkedin?.setText("")
        etSummary?.setText("")
        etSkills?.setText("")
        etCertifications?.setText("")

        // Reset photo
        ivPhoto?.setImageResource(R.drawable.ic_user)
        selectedPhotoUri = null
        deleteCachedPhoto()

        // Reset containers
        workExperienceContainer?.removeAllViews()
        educationContainer?.removeAllViews()
        skillsContainer?.removeAllViews()
        certificationsContainer?.removeAllViews()

        // Reset counters
        workExperienceCount = 0
        educationCount = 0
        skillsCount = 0
        certificationsCount = 0
    }

    private fun addSkillField() {
        val container = skillsContainer ?: return
        val view = layoutInflater.inflate(R.layout.item_skill, container, false)
        val id = "skill_${skillsCount}"
        view.tag = id

        val etSkill = view.findViewById<TextInputEditText>(R.id.etSkill)
        val btnRemove = view.findViewById<MaterialButton>(R.id.btnRemoveSkill)

        btnRemove.setOnClickListener {
            container.removeView(view)
        }

        container.addView(view)
        skillsCount++
    }

    private fun getSkillsList(): MutableList<String> {
        val skills = mutableListOf<String>()
        val container = skillsContainer ?: return skills
        for (i in 0 until container.childCount) {
            val view = container.getChildAt(i)
            val etSkill = view.findViewById<TextInputEditText?>(R.id.etSkill)
            val skillText = etSkill?.text?.toString()?.trim()
            if (!skillText.isNullOrBlank()) {
                skills.add(skillText)
            }
        }
        return skills
    }

    private fun getCertificationsList(): MutableList<String> {
        val certifications = mutableListOf<String>()
        val container = certificationsContainer ?: return certifications
        for (i in 0 until container.childCount) {
            val view = container.getChildAt(i)
            val etCertification = view.findViewById<TextInputEditText?>(R.id.etCertification)
            val certText = etCertification?.text?.toString()?.trim()
            if (!certText.isNullOrBlank()) {
                certifications.add(certText)
            }
        }
        return certifications
    }

    private fun addCertificationField() {
        val container = certificationsContainer ?: return
        val view = layoutInflater.inflate(R.layout.item_certification, container, false)
        val id = "cert_${certificationsCount}"
        view.tag = id

        val etCertification = view.findViewById<TextInputEditText>(R.id.etCertification)
        val btnRemove = view.findViewById<MaterialButton>(R.id.btnRemoveCertification)

        btnRemove.setOnClickListener {
            container.removeView(view)
        }

        container.addView(view)
        certificationsCount++
    }

    private fun setupListeners() {
        btnAddSkill?.setOnClickListener {
            addSkillField()
        }

        btnAddCertification?.setOnClickListener {
            addCertificationField()
        }

        btnUploadPhoto?.setOnClickListener {
            checkPermissionsAndPickImage()
        }

        btnAddWorkExperience?.setOnClickListener {
            addWorkExperienceField()
        }

        btnAddEducation?.setOnClickListener {
            addEducationField()
        }

        btnGenerate?.setOnClickListener {
            if (validateForm()) {
                requireView().post {
                    generatePDF()
                }
            }
        }
    }

    private fun checkPermissionsAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                pickImage()
            } else {
                requestPermissionLauncher.launch(
                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                )
            }
        } else {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                pickImage()
            } else {
                requestPermissionLauncher.launch(
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                )
            }
        }
    }

    private fun pickImage() {
        pickImageLauncher.launch("image/*")
    }

    private fun showPermissionDeniedDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Izin Diperlukan")
            .setMessage("Aplikasi membutuhkan izin untuk mengakses media. Silakan aktifkan izin dari pengaturan.")
            .setPositiveButton("Pengaturan") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun addWorkExperienceField() {
        val container = workExperienceContainer ?: return
        val view = layoutInflater.inflate(R.layout.item_work_experience, container, false)
        val id = "work_${workExperienceCount}"
        view.tag = id

        val etPosition = view.findViewById<TextInputEditText>(R.id.etPosition)
        val etCompany = view.findViewById<TextInputEditText>(R.id.etCompany)
        val etLocation = view.findViewById<TextInputEditText>(R.id.etLocation)
        val etStartDate = view.findViewById<TextInputEditText>(R.id.etStartDate)
        val etEndDate = view.findViewById<TextInputEditText>(R.id.etEndDate)
        val etResponsibilities = view.findViewById<TextInputEditText>(R.id.etResponsibilities)

        val btnRemove = view.findViewById<Button>(R.id.btnRemove)
        btnRemove.setOnClickListener {
            container.removeView(view)
        }

        etStartDate.setOnClickListener {
            showDatePicker(etStartDate, "Pilih Tanggal Mulai", DatePickerMode.DATE_ONLY)
        }

        etEndDate.setOnClickListener {
            showDatePicker(etEndDate, "Pilih Tanggal Selesai", DatePickerMode.DATE_ONLY)
        }

        container.addView(view)
        workExperienceCount++
    }

    private fun addEducationField() {
        val container = educationContainer ?: return
        val view = layoutInflater.inflate(R.layout.item_education, container, false)
        val id = "edu_${educationCount}"
        view.tag = id

        val etDegree = view.findViewById<TextInputEditText>(R.id.etDegree)
        val etInstitution = view.findViewById<TextInputEditText>(R.id.etInstitution)
        val etLocation = view.findViewById<TextInputEditText>(R.id.etLocation)
        val etGraduationYear = view.findViewById<TextInputEditText>(R.id.etGraduationYear)

        val btnRemove = view.findViewById<Button>(R.id.btnRemove)
        btnRemove.setOnClickListener {
            container.removeView(view)
        }

        etGraduationYear.setOnClickListener {
            showDatePicker(etGraduationYear, "Pilih Tahun Lulus", DatePickerMode.YEAR_ONLY)
        }

        container.addView(view)
        educationCount++
    }

    private fun validateForm(): Boolean {
        val fullName = etFullName?.text?.toString()?.trim() ?: ""
        val jobTitle = etJobTitle?.text?.toString()?.trim() ?: ""
        val email = etEmail?.text?.toString()?.trim() ?: ""
        val phone = etPhone?.text?.toString()?.trim() ?: ""

        if (fullName.isEmpty()) {
            etFullName?.error = "Nama lengkap wajib diisi"
            etFullName?.requestFocus()
            return false
        }

        if (jobTitle.isEmpty()) {
            etJobTitle?.error = "Posisi/jabatan wajib diisi"
            etJobTitle?.requestFocus()
            return false
        }

        if (email.isEmpty()) {
            etEmail?.error = "Email wajib diisi"
            etEmail?.requestFocus()
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail?.error = "Format email tidak valid"
            etEmail?.requestFocus()
            return false
        }

        if (phone.isEmpty()) {
            etPhone?.error = "Nomor telepon wajib diisi"
            etPhone?.requestFocus()
            return false
        }

        // Validasi Work Experience
        workExperienceContainer?.let { container ->
            for (i in 0 until container.childCount) {
                val view = container.getChildAt(i)
                val etPosition = view.findViewById<TextInputEditText?>(R.id.etPosition)
                val etCompany = view.findViewById<TextInputEditText?>(R.id.etCompany)

                if (etPosition != null && etCompany != null) {
                    val position = etPosition.text?.toString()?.trim() ?: ""
                    val company = etCompany.text?.toString()?.trim() ?: ""

                    if (position.isNotEmpty() && company.isEmpty()) {
                        etCompany.error = "Nama perusahaan wajib diisi"
                        etCompany.requestFocus()
                        return false
                    }
                }
            }
        }

        // Validasi Education
        educationContainer?.let { container ->
            for (i in 0 until container.childCount) {
                val view = container.getChildAt(i)
                val etDegree = view.findViewById<TextInputEditText?>(R.id.etDegree)
                val etInstitution = view.findViewById<TextInputEditText?>(R.id.etInstitution)

                if (etDegree != null && etInstitution != null) {
                    val degree = etDegree.text?.toString()?.trim() ?: ""
                    val institution = etInstitution.text?.toString()?.trim() ?: ""

                    if (degree.isNotEmpty() && institution.isEmpty()) {
                        etInstitution.error = "Nama institusi wajib diisi"
                        etInstitution.requestFocus()
                        return false
                    }
                }
            }
        }

        return true
    }

    private fun showDatePicker(
        etDate: TextInputEditText,
        title: String = "Pilih Tanggal",
        mode: DatePickerMode = DatePickerMode.DATE_ONLY,
        minDate: Long? = null,
        maxDate: Long? = null
    ) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = when (mode) {
                    DatePickerMode.YEAR_ONLY -> selectedYear.toString()
                    DatePickerMode.DATE_ONLY -> String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                    DatePickerMode.DATE_TIME -> String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                }
                etDate.setText(formattedDate)
            },
            year, month, day
        )

        datePickerDialog.setTitle(title)

        maxDate?.let { datePickerDialog.datePicker.maxDate = it }
        minDate?.let { datePickerDialog.datePicker.minDate = it }

        if (maxDate == null) {
            datePickerDialog.datePicker.maxDate = calendar.timeInMillis
        }

        if (minDate == null) {
            val minCalendar = Calendar.getInstance()
            minCalendar.add(Calendar.YEAR, -100)
            datePickerDialog.datePicker.minDate = minCalendar.timeInMillis
        }

        datePickerDialog.show()
    }

    private fun copyImageToCache(uri: Uri): Uri? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val outputFile = File(requireContext().cacheDir, "temp_photo.jpg")
            val outputStream = outputFile.outputStream()
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            cachedPhotoFile = outputFile

            FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                outputFile
            )
        } catch (e: Exception) {
            Log.e("CreateCVFragment", "Gagal copy image to cache", e)
            null
        }
    }

    private fun deleteCachedPhoto() {
        cachedPhotoFile?.let { file ->
            if (file.exists()) {
                file.delete()
            }
            cachedPhotoFile = null
        }
    }

    private fun generatePDF() {
        val progressDialog = AlertDialog.Builder(requireContext())
            .setView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_loading, null))
            .setCancelable(false)
            .create()

        lifecycleScope.launch {
            progressDialog.show()

            try {
                withContext(Dispatchers.IO) {
                    val context = requireContext()
                    val pdfDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)?.let { File(it, "CV") }
                    if (pdfDir == null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Gagal membuat direktori penyimpanan", Toast.LENGTH_SHORT).show()
                        }
                        return@withContext
                    }

                    if (!pdfDir.exists()) {
                        pdfDir.mkdirs()
                    }

                    val name = etFullName?.text?.toString()?.trim() ?: "CV"
                    val fileName = "${name}_CV.pdf"
                    val outputFile = File(pdfDir, fileName)

                    val skills = getSkillsList()
                    val certifications = getCertificationsList()
                    val workExperiences = getWorkExperienceData()
                    val educations = getEducationData()

                    val photoUriString = selectedPhotoUri?.toString() ?: ""

                    val cvData = CVData(
                        photoUri = photoUriString,
                        fullName = etFullName?.text?.toString()?.trim() ?: "",
                        jobTitle = etJobTitle?.text?.toString()?.trim() ?: "",
                        email = etEmail?.text?.toString()?.trim() ?: "",
                        phone = etPhone?.text?.toString()?.trim() ?: "",
                        address = etAddress?.text?.toString()?.trim() ?: "",
                        linkedin = etLinkedin?.text?.toString()?.trim() ?: "",
                        summary = etSummary?.text?.toString()?.trim() ?: "",
                        workExperience = workExperiences,
                        education = educations,
                        skills = skills,
                        certifications = certifications
                    )

                    val pdfGenerator = PdfGenerator(context)
                    val success = pdfGenerator.generateCV(cvData, outputFile)

                    withContext(Dispatchers.Main) {
                        progressDialog.dismiss()
                        if (success) {
                            saveCVInfo(outputFile, cvData)
                            showSuccessDialog(outputFile)
                            deleteCachedPhoto()
                        } else {
                            Toast.makeText(context, "Gagal membuat PDF", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("CreateCVFragment", "Error generating PDF", e)
                withContext(Dispatchers.Main) {
                    progressDialog.dismiss()
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    deleteCachedPhoto()
                }
            }
        }
    }

    private fun saveCVInfo(outputFile: File, cvData: CVData) {
        val cvFileManager = CVFileManager(requireContext())
        val cvInfo = com.kiyadev.cvmaker.model.CVInfo(
            fileName = outputFile.name,
            fullName = cvData.fullName,
            jobTitle = cvData.jobTitle,
            filePath = outputFile.absolutePath
        )
        cvFileManager.saveCVInfo(cvInfo)
    }

    private fun getWorkExperienceData(): MutableList<WorkExperience> {
        val workExperiences = mutableListOf<WorkExperience>()
        val container = workExperienceContainer ?: return workExperiences
        for (i in 0 until container.childCount) {
            val view = container.getChildAt(i)
            val etPosition = view.findViewById<TextInputEditText?>(R.id.etPosition)
            val etCompany = view.findViewById<TextInputEditText?>(R.id.etCompany)
            val etLocation = view.findViewById<TextInputEditText?>(R.id.etLocation)
            val etStartDate = view.findViewById<TextInputEditText?>(R.id.etStartDate)
            val etEndDate = view.findViewById<TextInputEditText?>(R.id.etEndDate)
            val etResponsibilities = view.findViewById<TextInputEditText?>(R.id.etResponsibilities)

            if (etPosition != null && etCompany != null && etLocation != null &&
                etStartDate != null && etEndDate != null && etResponsibilities != null) {

                val position = etPosition.text?.toString()?.trim() ?: ""
                val company = etCompany.text?.toString()?.trim() ?: ""
                val location = etLocation.text?.toString()?.trim() ?: ""
                val startDate = etStartDate.text?.toString()?.trim() ?: ""
                val endDate = etEndDate.text?.toString()?.trim() ?: ""
                val responsibilitiesText = etResponsibilities.text?.toString()?.trim() ?: ""

                if (position.isNotEmpty() && company.isNotEmpty()) {
                    val responsibilities = responsibilitiesText.split("\n").map { it.trim() }.toMutableList()
                    workExperiences.add(
                        WorkExperience(
                            position = position,
                            company = company,
                            location = location,
                            startDate = startDate,
                            endDate = endDate,
                            responsibilities = responsibilities
                        )
                    )
                }
            }
        }
        return workExperiences
    }

    private fun getEducationData(): MutableList<Education> {
        val educations = mutableListOf<Education>()
        val container = educationContainer ?: return educations
        for (i in 0 until container.childCount) {
            val view = container.getChildAt(i)
            val etDegree = view.findViewById<TextInputEditText?>(R.id.etDegree)
            val etInstitution = view.findViewById<TextInputEditText?>(R.id.etInstitution)
            val etLocation = view.findViewById<TextInputEditText?>(R.id.etLocation)
            val etGraduationYear = view.findViewById<TextInputEditText?>(R.id.etGraduationYear)

            if (etDegree != null && etInstitution != null && etLocation != null && etGraduationYear != null) {
                val degree = etDegree.text?.toString()?.trim() ?: ""
                val institution = etInstitution.text?.toString()?.trim() ?: ""
                val location = etLocation.text?.toString()?.trim() ?: ""
                val graduationYear = etGraduationYear.text?.toString()?.trim() ?: ""

                if (degree.isNotEmpty() && institution.isNotEmpty()) {
                    educations.add(
                        Education(
                            degree = degree,
                            institution = institution,
                            location = location,
                            graduationYear = graduationYear
                        )
                    )
                }
            }
        }
        return educations
    }

    private fun showSuccessDialog(file: File) {
        AlertDialog.Builder(requireContext())
            .setTitle("CV Berhasil Dibuat!")
            .setMessage("File disimpan di: ${file.absolutePath}")
            .setPositiveButton("Bagikan") { _, _ ->
                sharePDF(file)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun sharePDF(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Bagikan CV"))
        } catch (e: Exception) {
            Log.e("CreateCVFragment", "Gagal bagikan PDF", e)
            Toast.makeText(requireContext(), "Gagal membagikan file", Toast.LENGTH_LONG).show()
        }
    }

    enum class DatePickerMode {
        DATE_ONLY,
        YEAR_ONLY,
        DATE_TIME
    }

    override fun onDestroyView() {
        super.onDestroyView()
        ivPhoto = null
        btnUploadPhoto = null
        etFullName = null
        etJobTitle = null
        etEmail = null
        etPhone = null
        etAddress = null
        etLinkedin = null
        etSummary = null
        etSkills = null
        etCertifications = null
        btnGenerate = null
        btnAddWorkExperience = null
        btnAddEducation = null
        workExperienceContainer = null
        educationContainer = null
        btnAddSkill = null
        btnAddCertification = null
        skillsContainer = null
        certificationsContainer = null
    }
}