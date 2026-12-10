package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentMobile: String,
    val dateString: String, // "YYYY-MM-DD"
    val status: String, // "उपस्थित (Present)", "अनुपस्थित (Absent)", "अवकाश (Leave)"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "leave_applications")
data class LeaveApplication(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentMobile: String,
    val studentName: String,
    val studentClass: String,
    val fromDate: String,
    val toDate: String,
    val reason: String,
    val status: String = "स्वीकृत (Approved)",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "school_notices")
data class SchoolNotice(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String, // "परीक्षा (Exams)", "योजना (Scholarship)", "अवकाश (Holiday)", "सामान्य (General)"
    val date: String,
    val description: String,
    val isImportant: Boolean = false,
    val isPublished: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_control_settings")
data class AppControlSettings(
    @PrimaryKey
    val id: Int = 1,
    val allowStudentRegistration: Boolean = true,
    val allowTeacherRegistration: Boolean = true,
    val allowStudentSelfAttendance: Boolean = true,
    val allowLeaveApplication: Boolean = true,
    val allowMcqPortal: Boolean = true,
    val allowPublicResults: Boolean = true,
    val allowStudentIdCardDownload: Boolean = true
)
