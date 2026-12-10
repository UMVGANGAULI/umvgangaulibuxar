package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Environment
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.StudentMarksheet
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object MarksheetExportHelper {

    fun exportMarksheetPng(
        context: Context,
        marksheet: StudentMarksheet
    ): File? {
        return try {
            val bitmap = renderMarksheetBitmap(context, marksheet)
            val outDir = File(context.filesDir, "marksheets").apply {
                if (!exists()) mkdirs()
            }
            val safeCode = marksheet.marksheetCode.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val file = File(outDir, "Marksheet_${safeCode}.png")

            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }

            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { dlDir ->
                if (!dlDir.exists()) dlDir.mkdirs()
                val dlFile = File(dlDir, "Marksheet_${safeCode}.png")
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

    fun shareMarksheetImage(context: Context, file: File, studentName: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "अंक-पत्र (Marksheet) - $studentName")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "उच्च माध्यमिक विद्यालय, गंगौली (सिमरी, बक्सर) — छात्र अंक-पत्र: $studentName"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "अंक-पत्र शेयर करें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "अंक-पत्र साझा करने में त्रुटि", Toast.LENGTH_SHORT).show()
        }
    }

    fun openMarksheetImage(context: Context, file: File) {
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
            val chooser = Intent.createChooser(intent, "अंक-पत्र देखें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "इमेज खोलने के लिए ऐप उपलब्ध नहीं है", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderMarksheetBitmap(
        context: Context,
        ms: StudentMarksheet
    ): Bitmap {
        val subjects = ms.parseSubjects()
        val w = 1320
        val h = 1680 + (subjects.size.coerceAtLeast(5) - 5) * 62
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.parseColor("#FFFCF5"))

        val navy = Color.parseColor("#0D47A1")
        val gold = Color.parseColor("#B45309")

        // Border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navy
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawRect(28f, 28f, w - 28f, h - 28f, borderPaint)
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(42f, 42f, w - 42f, h - 42f, innerBorder)

        // Header Band
        val headerRect = RectF(44f, 44f, w - 44f, 240f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy }
        canvas.drawRect(headerRect, headerPaint)

        val logo = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_school_logo)
        } catch (_: Exception) {
            null
        }
        if (logo != null) {
            val lRect = RectF(78f, 74f, 206f, 202f)
            val save = canvas.save()
            val clip = Path().apply { addOval(lRect, Path.Direction.CW) }
            canvas.clipPath(clip)
            canvas.drawBitmap(logo, Rect(0, 0, logo.width, logo.height), lRect, null)
            canvas.restoreToCount(save)
        }

        val hTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("उच्च माध्यमिक विद्यालय, गंगौली", w / 2f + 35f, 112f, hTitle)

        val hSub = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 255, 255)
            textSize = 22f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रखंड: सिमरी, जिला: बक्सर (बिहार) - 802130 • UDISE: 10300802104", w / 2f + 35f, 152f, hSub)

        val hTag = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE047")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("अंक-पत्र सह परीक्षाफल (STATEMENT OF MARKS)", w / 2f + 35f, 198f, hTag)

        // Exam & Serial Row
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navy
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("परीक्षा: ${ms.examName}", 76f, 294f, metaPaint)
        val rightMeta = TextPaint(metaPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("सत्र: ${ms.academicSession}  |  क्रमांक: ${ms.marksheetCode}", w - 76f, 294f, rightMeta)

        // Student Details Box
        val infoBox = RectF(72f, 320f, w - 72f, 540f)
        val infoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRoundRect(infoBox, 16f, 16f, infoBg)
        val infoStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(infoBox, 16f, 16f, infoStroke)

        val lblPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val col1X = 100f
        val col2X = w / 2f + 20f
        var iy = 365f
        canvas.drawText("विद्यार्थी का नाम: ${ms.studentName}", col1X, iy, valPaint)
        canvas.drawText("कक्षा / वर्ग: ${ms.studentClass} (${ms.section})", col2X, iy, valPaint)
        iy += 46f
        canvas.drawText("पिता का नाम: ${ms.fatherName}", col1X, iy, lblPaint)
        canvas.drawText("रोल नंबर (Roll No): ${ms.rollNumber}", col2X, iy, valPaint)
        iy += 46f
        canvas.drawText("माता का नाम: ${ms.motherName}", col1X, iy, lblPaint)
        canvas.drawText("संकाय (Stream): ${ms.stream}", col2X, iy, lblPaint)
        iy += 46f
        canvas.drawText("जन्मतिथि (DOB): ${ms.dob}", col1X, iy, lblPaint)
        canvas.drawText("स्थिति (Status): ${if (ms.isPublished) "सार्वजनिक (PUBLISHED)" else "ड्राफ्ट (DRAFT)"}", col2X, iy, lblPaint)

        // Marks Table Header
        val tableTop = 576f
        val tableLeft = 72f
        val tableRight = w - 72f
        val rowH = 62f

        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy }
        canvas.drawRect(tableLeft, tableTop, tableRight, tableTop + rowH, thPaint)

        val thText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val colX = listOf(90f, 195f, 595f, 705f, 825f, 955f, 1085f)
        canvas.drawText("कोड", colX[0], tableTop + 39f, thText)
        canvas.drawText("विषय (Subject)", colX[1], tableTop + 39f, thText)
        canvas.drawText("पूर्णांक", colX[2], tableTop + 39f, thText)
        canvas.drawText("उत्तीर्ण", colX[3], tableTop + 39f, thText)
        canvas.drawText("थ्योरी", colX[4], tableTop + 39f, thText)
        canvas.drawText("प्रैक्टिकल", colX[5], tableTop + 39f, thText)
        canvas.drawText("कुल/ग्रेड", colX[6], tableTop + 39f, thText)

        // Rows
        val tdText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 21f
        }
        val tdBold = TextPaint(tdText).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val gridLine = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1.5f
        }

        var ry = tableTop + rowH
        subjects.forEachIndexed { idx, s ->
            val bgRow = Paint().apply {
                color = if (idx % 2 == 0) Color.WHITE else Color.parseColor("#F8FAFC")
            }
            canvas.drawRect(tableLeft, ry, tableRight, ry + rowH, bgRow)
            canvas.drawLine(tableLeft, ry + rowH, tableRight, ry + rowH, gridLine)

            canvas.drawText(s.subjectCode, colX[0], ry + 39f, tdText)
            val clippedSub = TextUtils.ellipsize(s.subjectName, tdBold, 380f, TextUtils.TruncateAt.END).toString()
            canvas.drawText(clippedSub, colX[1], ry + 39f, tdBold)
            canvas.drawText("${s.maxMarks}", colX[2] + 10f, ry + 39f, tdText)
            canvas.drawText("${s.passMarks}", colX[3] + 10f, ry + 39f, tdText)
            canvas.drawText("${s.theoryMarks}", colX[4] + 10f, ry + 39f, tdText)
            canvas.drawText(if (s.practicalMarks > 0) "${s.practicalMarks}" else "-", colX[5] + 22f, ry + 39f, tdText)
            val distTag = if (s.hasDistinction) " (D)" else ""
            canvas.drawText("${s.totalObtained} ${s.grade}$distTag", colX[6], ry + 39f, tdBold)

            ry += rowH
        }

        // Table Outer Border
        canvas.drawRect(tableLeft, tableTop, tableRight, ry, infoStroke)

        // Grand Total Summary Box
        val sumTop = ry + 34f
        val sumBox = RectF(tableLeft, sumTop, tableRight, sumTop + 170f)
        val isPass = ms.resultStatus.contains("PASS") || ms.resultStatus.contains("उत्तीर्ण")
        val sumBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPass) Color.parseColor("#ECFDF5") else Color.parseColor("#FEF2F2")
        }
        canvas.drawRoundRect(sumBox, 18f, 18f, sumBg)
        val sumBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPass) Color.parseColor("#059669") else Color.parseColor("#DC2626")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(sumBox, 18f, 18f, sumBorder)

        val pctStr = String.format(Locale.US, "%.2f%%", ms.percentage)
        val sumTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPass) Color.parseColor("#065F46") else Color.parseColor("#991B1B")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("महायोग (Grand Total): ${ms.totalObtained} / ${ms.totalMaxMarks}   |   प्रतिशत: $pctStr", 104f, sumTop + 56f, sumTitle)
        canvas.drawText("परिणाम (Result): ${ms.resultStatus}   |   श्रेणी (Division): ${ms.division}", 104f, sumTop + 104f, valPaint)
        canvas.drawText("टिप्पणी (Remarks): ${ms.remarks}", 104f, sumTop + 146f, lblPaint)

        // Footer Signatures
        val footY = h - 135f
        canvas.drawText("प्रकाशन तिथि: ${ms.publishedDate.ifBlank { "प्रकाशन हेतु तैयार" }}", 90f, footY + 30f, lblPaint)
        canvas.drawLine(w - 420f, footY + 12f, w - 90f, footY + 12f, borderPaint)
        val sigTxt = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navy
            textSize = 23f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("प्रधानाध्यापक के हस्ताक्षर एवं मुहर", w - 255f, footY + 46f, sigTxt)

        return bmp
    }
}
