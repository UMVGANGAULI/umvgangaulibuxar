package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.Student
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AdmissionFormExportHelper {

    fun exportAdmissionFormPng(
        context: Context,
        student: Student
    ): File? {
        return try {
            val bitmap = renderOfficialAdmissionBitmap(context, student)
            val outDir = File(context.filesDir, "admission_forms").apply {
                if (!exists()) mkdirs()
            }
            val safeKey = (student.admissionNumber.ifBlank { student.mobileNumber.ifBlank { "DRAFT" } })
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(outDir, "BiharGovt_AdmissionForm_${safeKey}.png")

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }

            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { dlDir ->
                if (!dlDir.exists()) dlDir.mkdirs()
                val dlFile = File(dlDir, "BiharGovt_AdmissionForm_${safeKey}.png")
                FileOutputStream(dlFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                }
            }

            bitmap.recycle()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun openAdmissionFormImage(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "image/png")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "आधिकारिक नामांकन प्रपत्र देखें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "प्रपत्र खोलने में समस्या हुई", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareAdmissionFormImage(context: Context, file: File, studentName: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "आधिकारिक नामांकन प्रपत्र - $studentName")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "बिहार सरकार शिक्षा विभाग — उच्च माध्यमिक विद्यालय (+2), गंगौली (सिमरी, बक्सर) आधिकारिक नामांकन प्रपत्र: $studentName"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "नामांकन प्रपत्र शेयर करें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "प्रपत्र साझा करने में त्रुटि", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderOfficialAdmissionBitmap(context: Context, student: Student): Bitmap {
        val w = 1240
        val h = 1754
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val maroon = Color.rgb(127, 29, 29)
        val navy = Color.rgb(13, 71, 161)
        val gold = Color.rgb(180, 83, 9)
        val ink = Color.rgb(15, 23, 42)
        val muted = Color.rgb(71, 85, 105)
        val creamPaper = Color.rgb(255, 253, 248)
        val tintBg = Color.rgb(254, 243, 199)
        val lineBorder = Color.rgb(148, 163, 184)

        canvas.drawColor(creamPaper)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = navy
        }
        canvas.drawRect(36f, 36f, w - 36f, h - 36f, borderPaint)

        borderPaint.strokeWidth = 1.5f
        borderPaint.color = maroon
        canvas.drawRect(46f, 46f, w - 46f, h - 46f, borderPaint)

        // Header Banner
        val headerRect = RectF(48f, 48f, w - 48f, 245f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = navy
        }
        canvas.drawRect(headerRect, fillPaint)

        // Maroon accent strip
        fillPaint.color = maroon
        canvas.drawRect(48f, 48f, w - 48f, 94f, fillPaint)

        val centerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 24f
        }
        canvas.drawText("बिहार सरकार • शिक्षा विभाग (GOVERNMENT OF BIHAR • DEPT. OF EDUCATION)", w / 2f, 80f, centerPaint)

        // School logo on left
        try {
            val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.ic_school_logo)
            if (logoBmp != null) {
                val logoDst = Rect(72, 108, 182, 218)
                canvas.drawBitmap(logoBmp, null, logoDst, null)
                logoBmp.recycle()
            }
        } catch (_: Exception) {
        }

        centerPaint.textSize = 32f
        canvas.drawText("उच्च माध्यमिक विद्यालय (+2), गंगौली", w / 2f + 25f, 144f, centerPaint)

        centerPaint.textSize = 21f
        centerPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("प्रखंड: सिमरी | जिला: बक्सर | राज्य: बिहार — 802130 (BSEB, पटना से संबद्ध)", w / 2f + 25f, 180f, centerPaint)

        fillPaint.color = Color.rgb(254, 240, 138)
        canvas.drawRoundRect(RectF(330f, 196f, w - 280f, 234f), 8f, 8f, fillPaint)
        centerPaint.color = maroon
        centerPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        centerPaint.textSize = 21f
        canvas.drawText("आधिकारिक नामांकन आवेदन प्रपत्र (OFFICIAL ADMISSION FORM)", w / 2f + 25f, 222f, centerPaint)

        // Meta bar + Passport Photo Box
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val formNo = student.admissionNumber.ifBlank { "UMVG/${student.academicSession.takeLast(5)}/NEW" }

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        // Meta bar box on left (x: 68 to 970)
        fillPaint.color = tintBg
        canvas.drawRoundRect(RectF(68f, 265f, 975f, 350f), 8f, 8f, fillPaint)
        borderPaint.color = gold
        borderPaint.strokeWidth = 2f
        canvas.drawRoundRect(RectF(68f, 265f, 975f, 350f), 8f, 8f, borderPaint)

        canvas.drawText("प्रपत्र / नामांकन क्र०: $formNo", 88f, 298f, labelPaint)
        canvas.drawText("शैक्षणिक सत्र: ${student.academicSession}", 550f, 298f, labelPaint)
        canvas.drawText("नामांकन प्रकार: ${student.admissionType}", 88f, 332f, valuePaint)
        canvas.drawText("दिनांक: $todayStr", 550f, 332f, valuePaint)

        // Passport Photo Box on right
        val photoBox = RectF(1000f, 260f, 1172f, 455f)
        fillPaint.color = Color.WHITE
        canvas.drawRect(photoBox, fillPaint)
        borderPaint.color = ink
        borderPaint.strokeWidth = 2f
        canvas.drawRect(photoBox, borderPaint)

        var photoDrawn = false
        if (student.photoUriString.isNotBlank()) {
            try {
                context.contentResolver.openInputStream(Uri.parse(student.photoUriString))?.use { stream ->
                    val photoBmp = BitmapFactory.decodeStream(stream)
                    if (photoBmp != null) {
                        canvas.drawBitmap(
                            photoBmp,
                            null,
                            Rect(
                                (photoBox.left + 4).toInt(),
                                (photoBox.top + 4).toInt(),
                                (photoBox.right - 4).toInt(),
                                (photoBox.bottom - 4).toInt()
                            ),
                            null
                        )
                        photoBmp.recycle()
                        photoDrawn = true
                    }
                }
            } catch (_: Exception) {
            }
        }
        if (!photoDrawn) {
            val phText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = muted
                textAlign = Paint.Align.CENTER
                textSize = 17f
            }
            canvas.drawText("पासपोर्ट साइज", photoBox.centerX(), photoBox.centerY() - 12f, phText)
            canvas.drawText("रंगीन फोटो", photoBox.centerX(), photoBox.centerY() + 12f, phText)
            canvas.drawText("(स्व-अभिप्रमाणित)", photoBox.centerX(), photoBox.centerY() + 36f, phText)
        }

        // Helper for drawing numbered section header
        var y = 370f
        fun drawSectionHeader(title: String, maxWidthRight: Float = w - 68f) {
            fillPaint.color = maroon
            canvas.drawRect(68f, y, maxWidthRight, y + 36f, fillPaint)
            val sPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 19f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(title, 82f, y + 25f, sPaint)
            y += 44f
        }

        fun drawTwoColRow(l1: String, v1: String, l2: String, v2: String, maxRight: Float = w - 68f) {
            val midX = (68f + maxRight) / 2f
            borderPaint.color = lineBorder
            borderPaint.strokeWidth = 1.2f
            canvas.drawRect(68f, y, midX, y + 40f, borderPaint)
            canvas.drawRect(midX, y, maxRight, y + 40f, borderPaint)

            canvas.drawText(l1, 78f, y + 26f, labelPaint)
            canvas.drawText(v1.ifBlank { "---" }, 240f, y + 26f, valuePaint)

            canvas.drawText(l2, midX + 10f, y + 26f, labelPaint)
            canvas.drawText(v2.ifBlank { "---" }, midX + 185f, y + 26f, valuePaint)
            y += 40f
        }

        fun drawFullRow(label: String, value: String, rowHeight: Float = 42f, maxRight: Float = w - 68f) {
            borderPaint.color = lineBorder
            borderPaint.strokeWidth = 1.2f
            canvas.drawRect(68f, y, maxRight, y + rowHeight, borderPaint)
            canvas.drawText(label, 78f, y + 27f, labelPaint)
            canvas.drawText(value.ifBlank { "---" }, 315f, y + 27f, valuePaint)
            y += rowHeight
        }

        // Section 1 (next to photo box on top)
        drawSectionHeader("1. नामांकन कक्षा एवं संकाय विवरण (Class & Academic Details)", 975f)
        drawTwoColRow("कक्षा (Class):", student.studentClass, "संकाय (Stream):", student.stream, 975f)
        drawTwoColRow("वर्ग (Section):", student.section, "रोल नं० (Roll):", student.rollNumber, 975f)

        y = maxOf(y + 12f, 472f)

        // Section 2
        drawSectionHeader("2. छात्र / छात्रा का व्यक्तिगत विवरण (Personal Details)")
        drawFullRow("छात्र/छात्रा का पूरा नाम:", student.fullName.uppercase())
        drawFullRow("पिता का नाम (Father):", student.fatherName)
        drawFullRow("माता का नाम (Mother):", student.motherName)
        drawTwoColRow("जन्मतिथि (DOB):", student.dob, "लिंग (Gender):", student.gender)
        drawTwoColRow("श्रेणी / जाति:", student.category, "धर्म (Religion):", student.religion)
        drawTwoColRow("राष्ट्रीयता:", student.nationality, "रक्त समूह:", student.bloodGroup)
        drawTwoColRow("दिव्यांगता:", student.isDifferentlyAbled, "पहचान चिह्न:", student.identificationMark)

        y += 12f

        // Section 3: Aadhar, APAAR & DBT Bank
        drawSectionHeader("3. आधार, अपार (APAAR) एवं बैंक DBT विवरण (मेधासॉफ्ट मानक)")
        drawTwoColRow("आधार संख्या:", student.aadharNumber, "APAAR / PEN ID:", student.apaaRId)
        drawTwoColRow("बैंक खाता सं०:", student.bankAccountNo, "IFSC कोड:", student.bankIfscCode)

        y += 12f

        // Section 4: Previous School & TC
        drawSectionHeader("4. पूर्व विद्यालय एवं स्थानांतरण प्रमाण-पत्र (TC / SLC) विवरण")
        drawFullRow("पूर्व विद्यालय का नाम:", student.previousSchoolName)
        drawTwoColRow("उत्तीर्ण कक्षा:", student.previousClassPassed, "TC / SLC नं०:", "${student.tcNumber} ${if (student.tcDate.isNotBlank()) "(${student.tcDate})" else ""}".trim())

        y += 12f

        // Section 5: Address & Mobile
        drawSectionHeader("5. स्थायी पता एवं संपर्क विवरण (Permanent Address & Login Mobile)")
        drawTwoColRow("मोबाइल नं० (Login):", student.mobileNumber, "पिन कोड:", "802130 (सिमरी, बक्सर)")
        drawFullRow("स्थायी पता (ग्राम/पोस्ट):", student.villageAddress)

        y += 14f

        // Section 6: Declaration
        drawSectionHeader("6. छात्र एवं माता-पिता / अभिभावक की घोषणा (Official Declaration)")
        val declBox = RectF(68f, y, w - 68f, y + 115f)
        fillPaint.color = Color.rgb(248, 250, 252)
        canvas.drawRect(declBox, fillPaint)
        borderPaint.color = lineBorder
        canvas.drawRect(declBox, borderPaint)

        val declPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 17.5f
        }
        val declText = "मैं/हम एतद्द्वारा घोषणा करते हैं कि इस नामांकन प्रपत्र में दिए गए सभी विवरण मेरी जानकारी के अनुसार पूर्णतः सत्य हैं। " +
            "बिहार सरकार (शिक्षा विभाग) के नियमानुसार विद्यालय में न्यूनतम 75% उपस्थिति एवं अनुशासन का पूर्ण पालन किया जाएगा। " +
            "यदि कोई विवरण असत्य पाया जाता है तो विद्यालय द्वारा नामांकन निरस्त किया जा सकता है।"
        val sl = StaticLayout.Builder.obtain(declText, 0, declText.length, declPaint, (w - 168)).build()
        canvas.save()
        canvas.translate(84f, y + 14f)
        sl.draw(canvas)
        canvas.restore()

        y += 165f

        // Signature row
        val sigLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            strokeWidth = 2f
        }
        canvas.drawLine(88f, y, 360f, y, sigLinePaint)
        canvas.drawLine(480f, y, 760f, y, sigLinePaint)
        canvas.drawLine(860f, y, 1152f, y, sigLinePaint)

        val sigTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textAlign = Paint.Align.CENTER
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("छात्र / छात्रा का हस्ताक्षर", 224f, y + 26f, sigTextPaint)
        canvas.drawText("माता-पिता / अभिभावक हस्ताक्षर", 620f, y + 26f, sigTextPaint)
        canvas.drawText("प्रधानाध्यापक हस्ताक्षर व मुहर", 1006f, y + 26f, sigTextPaint)

        // Footer watermark
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textAlign = Paint.Align.CENTER
            textSize = 15f
        }
        canvas.drawText(
            "उच्च माध्यमिक विद्यालय (+2), गंगौली (सिमरी, बक्सर, बिहार) • बिहार सरकार शिक्षा विभाग आधिकारिक डिजिटल नामांकन प्रपत्र",
            w / 2f,
            h - 54f,
            footerPaint
        )

        return bmp
    }
}
