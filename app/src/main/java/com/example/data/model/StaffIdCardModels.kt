package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class StaffCardTheme(
    val titleHindi: String,
    val subtitle: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val accentGold: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val androidPrimaryDark: Int,
    val androidPrimaryLight: Int,
    val androidAccentGold: Int
) {
    ROYAL_NAVY(
        titleHindi = "शाही नेवी",
        subtitle = "Royal Navy",
        primaryDark = Color(0xFF0A1F44),
        primaryLight = Color(0xFF1D4ED8),
        accentGold = Color(0xFFD4AF37),
        badgeBg = Color(0xFFDBEAFE),
        badgeText = Color(0xFF1E3A8A),
        androidPrimaryDark = 0xFF0A1F44.toInt(),
        androidPrimaryLight = 0xFF1D4ED8.toInt(),
        androidAccentGold = 0xFFD4AF37.toInt()
    ),
    EMERALD_ACADEMIC(
        titleHindi = "एमराल्ड",
        subtitle = "Emerald",
        primaryDark = Color(0xFF064E3B),
        primaryLight = Color(0xFF059669),
        accentGold = Color(0xFFFBBF24),
        badgeBg = Color(0xFFD1FAE5),
        badgeText = Color(0xFF065F46),
        androidPrimaryDark = 0xFF064E3B.toInt(),
        androidPrimaryLight = 0xFF059669.toInt(),
        androidAccentGold = 0xFFFBBF24.toInt()
    ),
    CRIMSON_EXECUTIVE(
        titleHindi = "रॉयल मैरून",
        subtitle = "Executive",
        primaryDark = Color(0xFF5C0A1E),
        primaryLight = Color(0xFFB91C1C),
        accentGold = Color(0xFFF59E0B),
        badgeBg = Color(0xFFFEE2E2),
        badgeText = Color(0xFF7F1D1D),
        androidPrimaryDark = 0xFF5C0A1E.toInt(),
        androidPrimaryLight = 0xFFB91C1C.toInt(),
        androidAccentGold = 0xFFF59E0B.toInt()
    ),
    PLATINUM_SLATE(
        titleHindi = "प्लैटिनम डार्क",
        subtitle = "Platinum",
        primaryDark = Color(0xFF0F172A),
        primaryLight = Color(0xFF334155),
        accentGold = Color(0xFF38BDF8),
        badgeBg = Color(0xFFE0F2FE),
        badgeText = Color(0xFF0C4A6E),
        androidPrimaryDark = 0xFF0F172A.toInt(),
        androidPrimaryLight = 0xFF334155.toInt(),
        androidAccentGold = 0xFF38BDF8.toInt()
    )
}

enum class StaffCardOrientation(val labelHindi: String) {
    VERTICAL("वर्टिकल बैज (Vertical)"),
    HORIZONTAL("हॉरिजॉन्टल कार्ड (Landscape)")
}

data class StaffCardProfile(
    val fullName: String,
    val designation: String = "वरिष्ठ शिक्षक (Senior Teacher)",
    val department: String,
    val classesAssigned: String,
    val employeeCode: String,
    val qualification: String,
    val mobileNumber: String,
    val bloodGroup: String = "B+",
    val emergencyContact: String = "06183-224510",
    val validTill: String = "मार्च 2027 (सत्र 2025-27)",
    val joiningYear: String = "2018",
    val udiseCode: String = "10300802104"
) {
    companion object {
        fun fromTeacher(teacher: Teacher): StaffCardProfile {
            val empCode = teacher.employeeCode.ifBlank {
                "UMVG-STF-${teacher.mobileNumber.takeLast(4)}"
            }
            return StaffCardProfile(
                fullName = teacher.fullName,
                designation = if (teacher.qualification.contains("Ph.D", ignoreCase = true)) {
                    "व्याख्याता / पीजीटी (PGT Lecturer)"
                } else {
                    "सहायक शिक्षक (Assistant Teacher)"
                },
                department = teacher.assignedSubjectName,
                classesAssigned = teacher.assignedClasses,
                employeeCode = empCode,
                qualification = teacher.qualification,
                mobileNumber = teacher.mobileNumber
            )
        }

        fun defaultAdminStaff(): StaffCardProfile {
            return StaffCardProfile(
                fullName = "श्री राजीव रंजन उपाध्याय",
                designation = "प्रधानाध्यापक / प्रशासक (Principal)",
                department = "प्रशासन एवं शिक्षण विभाग",
                classesAssigned = "कक्षा 9 से 12 (समस्त संकाय)",
                employeeCode = "UMVG-ADM-001",
                qualification = "M.Sc, M.Ed, Ph.D",
                mobileNumber = "8948165666",
                bloodGroup = "O+",
                emergencyContact = "06183-224510",
                validTill = "मार्च 2027 (सत्र 2025-27)",
                joiningYear = "2014"
            )
        }
    }
}
