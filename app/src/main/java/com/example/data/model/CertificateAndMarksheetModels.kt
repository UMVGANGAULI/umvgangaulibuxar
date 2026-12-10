package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CertificateRecipientType(val labelHindi: String) {
    STUDENT("छात्र-छात्रा (Student)"),
    STAFF("शिक्षक / स्टाफ (Staff)")
}

enum class CertificateTheme(
    val titleHindi: String,
    val primaryColorHex: Long,
    val accentGoldHex: Long,
    val bgTintHex: Long
) {
    ROYAL_GOLD("शाही स्वर्ण (Royal Gold)", 0xFF0A2463, 0xFFD4AF37, 0xFFFFFBEB),
    NAVY_PRESTIGE("नेवी प्रेस्टीज (Prestige)", 0xFF1E3A8A, 0xFFF59E0B, 0xFFF0F9FF),
    EMERALD_HONOR("एमराल्ड ऑनर (Emerald)", 0xFF064E3B, 0xFFEAB308, 0xFFECFDF5)
}

@Entity(tableName = "appreciation_certificates")
data class AppreciationCertificate(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val serialNumber: String, // e.g., "UMVG-CERT-2026-001"
    val recipientType: String, // "STUDENT" or "STAFF"
    val recipientName: String,
    val recipientMobile: String,
    val recipientSubtitle: String, // e.g. "कक्षा 12 (विज्ञान) • रोल: 12" or "वरिष्ठ शिक्षक • गणित"
    val achievementTitle: String, // e.g. "उत्कृष्ट शैक्षणिक प्रदर्शन सम्मान"
    val citationText: String,
    val issueDate: String, // e.g. "10/12/2026"
    val issuedBy: String = "प्रधानाध्यापक, उ० मा० वि० गंगौली",
    val themeName: String = CertificateTheme.ROYAL_GOLD.name,
    val timestamp: Long = System.currentTimeMillis()
)

data class SubjectMarkEntry(
    val subjectCode: String,
    val subjectName: String,
    val maxMarks: Int = 100,
    val passMarks: Int = 30,
    val theoryMarks: Int,
    val practicalMarks: Int = 0
) {
    val totalObtained: Int
        get() = (theoryMarks + practicalMarks).coerceIn(0, maxMarks)

    val isPassed: Boolean
        get() = totalObtained >= passMarks

    val grade: String
        get() = when {
            totalObtained >= 90 -> "A+"
            totalObtained >= 80 -> "A"
            totalObtained >= 70 -> "B+"
            totalObtained >= 60 -> "B"
            totalObtained >= 45 -> "C"
            totalObtained >= 30 -> "D"
            else -> "F"
        }

    val hasDistinction: Boolean
        get() = totalObtained >= 75
}

@Entity(tableName = "student_marksheets")
data class StudentMarksheet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val marksheetCode: String, // e.g. "UMVG-MS-2026-1201"
    val studentMobile: String,
    val studentName: String,
    val fatherName: String,
    val motherName: String,
    val studentClass: String,
    val stream: String,
    val section: String,
    val rollNumber: String,
    val dob: String,
    val examName: String, // e.g. "वार्षिक परीक्षा 2026 (Annual Exam)"
    val academicSession: String = "2025-2026",
    // Serialized pipe/semicolon string: "CODE|NAME|MAX|PASS|THEORY|PRACTICAL;..."
    val subjectsSerialized: String,
    val totalObtained: Int,
    val totalMaxMarks: Int,
    val percentage: Double,
    val division: String,
    val resultStatus: String, // "उत्तीर्ण (PASS)" or "असफल (FAIL)"
    val remarks: String = "उत्कृष्ट प्रदर्शन। भविष्य के लिए शुभकामनाएं!",
    val isPublished: Boolean = false,
    val publishedDate: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    fun parseSubjects(): List<SubjectMarkEntry> {
        if (subjectsSerialized.isBlank()) return emptyList()
        return subjectsSerialized.split(";").mapNotNull { row ->
            val parts = row.split("|")
            if (parts.size >= 6) {
                SubjectMarkEntry(
                    subjectCode = parts[0],
                    subjectName = parts[1],
                    maxMarks = parts[2].toIntOrNull() ?: 100,
                    passMarks = parts[3].toIntOrNull() ?: 30,
                    theoryMarks = parts[4].toIntOrNull() ?: 0,
                    practicalMarks = parts[5].toIntOrNull() ?: 0
                )
            } else {
                null
            }
        }
    }

    companion object {
        fun serializeSubjects(list: List<SubjectMarkEntry>): String {
            return list.joinToString(";") { s ->
                "${s.subjectCode.replace("|", " ").replace(";", " ")}|${s.subjectName.replace("|", " ").replace(";", " ")}|${s.maxMarks}|${s.passMarks}|${s.theoryMarks}|${s.practicalMarks}"
            }
        }

        fun computeDivisionAndStatus(subjects: List<SubjectMarkEntry>): Triple<Double, String, String> {
            val totalMax = subjects.sumOf { it.maxMarks }.coerceAtLeast(1)
            val totalObt = subjects.sumOf { it.totalObtained }
            val pct = (totalObt.toDouble() / totalMax.toDouble()) * 100.0
            val allPassed = subjects.isNotEmpty() && subjects.all { it.isPassed }

            val status = if (allPassed) "उत्तीर्ण (PASS)" else "असफल (FAIL)"
            val division = when {
                !allPassed -> "अनुत्तीर्ण (FAIL)"
                pct >= 75.0 -> "प्रथम श्रेणी - विशेष योग्यता (1st Div with Distinction)"
                pct >= 60.0 -> "प्रथम श्रेणी (1st Division)"
                pct >= 45.0 -> "द्वितीय श्रेणी (2nd Division)"
                pct >= 30.0 -> "तृतीय श्रेणी (3rd Division)"
                else -> "अनुत्तीर्ण (FAIL)"
            }
            return Triple(pct, division, status)
        }
    }
}
