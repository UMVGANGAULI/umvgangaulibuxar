package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    indices = [Index(value = ["mobileNumber"], unique = true)]
)
data class Student(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val fatherName: String,
    val motherName: String,
    val studentClass: String, // "कक्षा 9", "कक्षा 10", "कक्षा 11", "कक्षा 12"
    val stream: String, // "सामान्य (General)", "विज्ञान (Science)", "कला (Arts)", "वाणिज्य (Commerce)"
    val section: String, // "A", "B", "C"
    val rollNumber: String,
    val gender: String, // "छात्र (Male)", "छात्रा (Female)", "अन्य"
    val dob: String, // DD/MM/YYYY
    val mobileNumber: String, // 10-digit registered mobile number (Username & Password)
    val villageAddress: String, // e.g. "गंगौली, सिमरी, बक्सर, बिहार"
    val category: String, // "सामान्य (General)", "पिछड़ा वर्ग (BC)", "अत्यंत पिछड़ा वर्ग (EBC)", "अनुसूचित जाति (SC)", "अनुसूचित जनजाति (ST)"
    val bloodGroup: String = "O+",
    val aadharNumber: String = "",
    val admissionNumber: String = "",
    val academicSession: String = "2025-2026",
    val admissionType: String = "नवीन नामांकन (New Admission)",
    val religion: String = "हिन्दू (Hindu)",
    val nationality: String = "भारतीय (Indian)",
    val isDifferentlyAbled: String = "नहीं (No)",
    val identificationMark: String = "",
    val apaaRId: String = "",
    val previousSchoolName: String = "",
    val previousClassPassed: String = "",
    val tcNumber: String = "",
    val tcDate: String = "",
    val bankAccountNo: String = "",
    val bankIfscCode: String = "",
    val photoUriString: String = "",
    val registrationDate: Long = System.currentTimeMillis()
)
