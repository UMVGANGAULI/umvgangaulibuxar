package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.BsebSubject
import com.example.data.model.BsebYearPaper
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object McqPaperDownloadHelper {

    fun generatePaperText(
        className: String,
        subject: BsebSubject,
        paper: BsebYearPaper
    ): String {
        val sb = StringBuilder()
        sb.append("==============================================================\n")
        sb.append("   उच्च माध्यमिक विद्यालय, गंगौली\n")
        sb.append("   प्रखंड: सिमरी | जिला: बक्सर | राज्य: बिहार\n")
        sb.append("==============================================================\n")
        sb.append("बिहार बोर्ड (BSEB) विगत 10 वर्षों के वस्तुनिष्ठ प्रश्न पत्र\n")
        sb.append("कक्षा (Class)          : ").append(className).append("\n")
        sb.append("विषय (Subject)        : ").append(subject.nameHindi)
        if (subject.stream != null) {
            sb.append(" [").append(subject.stream).append("]")
        }
        sb.append(" (").append(subject.nameEnglish).append(")\n")
        sb.append("परीक्षा वर्ष (Exam Year): ").append(paper.year).append("\n")
        sb.append("प्रश्न पत्र प्रारूप     : ").append(paper.shift).append("\n")
        sb.append("कुल वस्तुनिष्ठ प्रश्न  : ").append(paper.questions.size).append("\n")
        sb.append("समय (Time)            : ").append(paper.durationMinutes).append(" मिनट\n")
        sb.append("अधिकतम अंक            : ").append(paper.questions.size).append(" अंक\n")
        sb.append("==============================================================\n")
        sb.append("निर्देश (Instructions):\n")
        sb.append("1. सभी प्रश्न अनिवार्य हैं। प्रत्येक प्रश्न का 1 अंक है।\n")
        sb.append("2. प्रत्येक प्रश्न में चार विकल्प (A, B, C, D) दिए गए हैं। सही विकल्प चुनें।\n")
        sb.append("3. प्रश्न पत्र के अंत में उत्तर तालिका (Answer Key & Solutions) संलग्न है।\n")
        sb.append("==============================================================\n\n")

        sb.append("                 --- खण्ड 'अ' : वस्तुनिष्ठ प्रश्न ---\n\n")

        paper.questions.forEachIndexed { index, q ->
            val num = index + 1
            sb.append("प्र. ").append(num).append(". ").append(q.questionHindi).append("\n")
            if (!q.questionEnglish.isNullOrBlank()) {
                sb.append("    [En: ").append(q.questionEnglish).append("]\n")
            }
            sb.append("   (A) ").append(q.optionA).append("\n")
            sb.append("   (B) ").append(q.optionB).append("\n")
            sb.append("   (C) ").append(q.optionC).append("\n")
            sb.append("   (D) ").append(q.optionD).append("\n\n")
        }

        sb.append("==============================================================\n")
        sb.append("        उत्तर कुंजी एवं व्याख्या (ANSWER KEY & EXPLANATIONS)\n")
        sb.append("==============================================================\n\n")

        paper.questions.forEachIndexed { index, q ->
            val num = index + 1
            val correctText = when (q.correctOption) {
                "A" -> q.optionA
                "B" -> q.optionB
                "C" -> q.optionC
                "D" -> q.optionD
                else -> ""
            }
            sb.append("प्र. ").append(num).append(" -> सही उत्तर: (").append(q.correctOption).append(") ").append(correctText).append("\n")
            if (q.explanation.isNotBlank()) {
                sb.append("   व्याख्या: ").append(q.explanation).append("\n")
            }
            sb.append("\n")
        }

        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        sb.append("==============================================================\n")
        sb.append("डाउनलोड तिथि एवं समय: ").append(dateStr).append("\n")
        sb.append("उच्च माध्यमिक विद्यालय, गंगौली (सिमरी, बक्सर, बिहार) द्वारा जारी\n")
        sb.append("==============================================================\n")

        return sb.toString()
    }

    fun downloadAndSavePaper(
        context: Context,
        className: String,
        subject: BsebSubject,
        paper: BsebYearPaper
    ): File? {
        return try {
            val sanitizedClass = className.replace(" ", "_")
            val sanitizedSubject = subject.nameEnglish.replace(" ", "_")
            val fileName = "BSEB_${sanitizedClass}_${sanitizedSubject}_${paper.year}_MCQ_Paper.txt"

            // Save to Downloads directory in app's external files directory or cache
            val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: File(context.filesDir, "mcq_papers").apply { mkdirs() }

            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }

            val file = File(downloadsDir, fileName)
            val content = generatePaperText(className, subject, paper)

            FileOutputStream(file).use { output ->
                output.write(content.toByteArray(Charsets.UTF_8))
                output.flush()
            }

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun sharePaper(
        context: Context,
        file: File,
        title: String = "बिहार बोर्ड प्रश्न पत्र साझा करें"
    ) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "उच्च माध्यमिक विद्यालय, गंगौली (सिमरी, बक्सर) - बिहार बोर्ड MCQ प्रश्न पत्र डाउनलोड किया गया।")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, title)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "प्रश्न पत्र साझा करने में त्रुटि हुई", Toast.LENGTH_SHORT).show()
        }
    }

    fun openPaper(
        context: Context,
        file: File
    ) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "text/plain")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(viewIntent, "प्रश्न पत्र देखें (Open Paper)")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "फ़ाइल खोलने के लिए उपयुक्त ऐप नहीं मिला", Toast.LENGTH_SHORT).show()
        }
    }
}
