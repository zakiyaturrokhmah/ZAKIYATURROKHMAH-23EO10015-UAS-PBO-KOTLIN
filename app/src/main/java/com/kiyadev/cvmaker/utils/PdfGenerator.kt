package com.kiyadev.cvmaker.utils

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.kiyadev.cvmaker.model.CVData
import com.kiyadev.cvmaker.model.Education
import com.kiyadev.cvmaker.model.WorkExperience
import java.io.File
import java.io.FileOutputStream

class PdfGenerator(private val context: Context) {

    companion object {
        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842
        private const val MARGIN = 72f
        private const val LINE_HEIGHT = 20f
        private const val MAX_Y = PAGE_HEIGHT - MARGIN - 20f
    }

    fun generateCV(cvData: CVData, outputFile: File): Boolean {
        return try {
            val pdf = PdfDocument()
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = pdf.startPage(pageInfo)
            var canvas = page.canvas
            var y = MARGIN

            fun checkPage(height: Float) {
                if (y + height > MAX_Y) {
                    pdf.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = pdf.startPage(pageInfo)
                    canvas = page.canvas
                    y = MARGIN
                }
            }

            // ===== HEADER =====
            y = drawHeader(canvas, cvData, y)
            y += 20f

            // ===== SUMMARY =====
            checkPage(60f)
            y = drawSection(canvas, "PROFESSIONAL SUMMARY", y)
            y = drawParagraph(canvas, cvData.summary, y)

            // ===== EXPERIENCE =====
            if (cvData.workExperience.isNotEmpty()) {
                y += 10f
                checkPage(60f)
                y = drawSection(canvas, "WORK EXPERIENCE", y)

                cvData.workExperience.forEach {
                    checkPage(80f)
                    y = drawWorkExperience(canvas, it, y)
                    y += 10f
                }
            }

            // ===== EDUCATION =====
            if (cvData.education.isNotEmpty()) {
                y += 10f
                checkPage(60f)
                y = drawSection(canvas, "EDUCATION", y)

                cvData.education.forEach {
                    checkPage(60f)
                    y = drawEducation(canvas, it, y)
                    y += 8f
                }
            }

            // ===== SKILLS =====
            if (cvData.skills.isNotEmpty()) {
                y += 10f
                checkPage(60f)
                y = drawSection(canvas, "SKILLS", y)

                cvData.skills.forEach {
                    if (it.isNotBlank()) {
                        checkPage(LINE_HEIGHT)
                        y = drawText(canvas, "- $it", y, 12f, false)
                    }
                }
            }

            // ===== CERTIFICATIONS =====
            if (cvData.certifications.isNotEmpty()) {
                y += 10f
                checkPage(60f)
                y = drawSection(canvas, "CERTIFICATIONS", y)

                cvData.certifications.forEach {
                    if (it.isNotBlank()) {
                        checkPage(LINE_HEIGHT)
                        y = drawText(canvas, "- $it", y, 12f, false)
                    }
                }
            }

            pdf.finishPage(page)
            FileOutputStream(outputFile).use { pdf.writeTo(it) }
            pdf.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ================= HEADER =================
    private fun drawHeader(canvas: Canvas, cv: CVData, y: Float): Float {
        val photoSize = 100f
        val textX = MARGIN + photoSize + 20f
        var maxY = y

        // Photo
        if (cv.photoUri.isNotBlank()) {
            try {
                val uri = Uri.parse(cv.photoUri)
                val input = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(input)
                input?.close()
                val scaled = Bitmap.createScaledBitmap(
                    bitmap,
                    photoSize.toInt(),
                    photoSize.toInt(),
                    true
                )
                canvas.drawBitmap(scaled, MARGIN, y, null)
                maxY = y + photoSize
            } catch (_: Exception) {}
        }

        // Name
        val namePaint = Paint().apply {
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText(cv.fullName.uppercase(), textX, y + 28f, namePaint)

        // Contact
        val infoPaint = Paint().apply {
            textSize = 12f
            isAntiAlias = true
        }

        val contacts = listOf(
            cv.address,
            "Phone: ${cv.phone}",
            "Email: ${cv.email}",
            cv.linkedin
        ).filter { it.isNotBlank() }

        var infoY = y + 48f
        contacts.forEach {
            canvas.drawText(it, textX, infoY, infoPaint)
            infoY += 16f
        }

        return maxOf(maxY, infoY)
    }

    // ================= SECTION =================
    private fun drawSection(canvas: Canvas, title: String, y: Float): Float {
        val paint = Paint().apply {
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText(title, MARGIN, y + 15f, paint)

        canvas.drawLine(
            MARGIN,
            y + 18f,
            PAGE_WIDTH - MARGIN,
            y + 18f,
            Paint().apply { strokeWidth = 1f }
        )
        return y + 30f
    }

    // ================= EXPERIENCE =================
    private fun drawWorkExperience(canvas: Canvas, exp: WorkExperience, y: Float): Float {
        var currentY = y

        currentY = drawText(canvas, exp.position, currentY, 13f, true)
        currentY = drawText(
            canvas,
            "${exp.company} – ${exp.location}",
            currentY,
            12f,
            false
        )

        val datePaint = Paint().apply {
            textSize = 11f
            isAntiAlias = true
        }
        val date = "${exp.startDate} – ${exp.endDate}"
        val w = datePaint.measureText(date)
        canvas.drawText(date, PAGE_WIDTH - MARGIN - w, currentY - 5f, datePaint)

        exp.responsibilities.forEach {
            if (it.isNotBlank()) {
                currentY = drawText(canvas, "- $it", currentY, 12f, false)
            }
        }
        return currentY
    }

    // ================= EDUCATION =================
    private fun drawEducation(canvas: Canvas, edu: Education, y: Float): Float {
        var currentY = y

        currentY = drawText(canvas, edu.degree, currentY, 13f, true)
        currentY = drawText(
            canvas,
            "${edu.institution}, ${edu.location}",
            currentY,
            12f,
            false
        )

        val yearPaint = Paint().apply {
            textSize = 11f
            isAntiAlias = true
        }
        val year = "Graduated ${edu.graduationYear}"
        val w = yearPaint.measureText(year)
        canvas.drawText(year, PAGE_WIDTH - MARGIN - w, currentY - 5f, yearPaint)

        return currentY
    }

    // ================= TEXT HELPERS =================
    private fun drawText(
        canvas: Canvas,
        text: String,
        y: Float,
        size: Float,
        bold: Boolean
    ): Float {
        val paint = Paint().apply {
            textSize = size
            isAntiAlias = true
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        canvas.drawText(text, MARGIN, y + size, paint)
        return y + LINE_HEIGHT
    }

    private fun drawParagraph(canvas: Canvas, text: String, y: Float): Float {
        val paint = Paint().apply {
            textSize = 12f
            isAntiAlias = true
        }
        val maxWidth = PAGE_WIDTH - MARGIN * 2
        var curY = y
        var line = ""

        text.split(" ").forEach {
            val test = if (line.isEmpty()) it else "$line $it"
            if (paint.measureText(test) > maxWidth) {
                canvas.drawText(line, MARGIN, curY + 12f, paint)
                curY += LINE_HEIGHT
                line = it
            } else line = test
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, MARGIN, curY + 12f, paint)
            curY += LINE_HEIGHT
        }
        return curY
    }
}
