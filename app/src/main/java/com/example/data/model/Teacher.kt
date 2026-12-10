package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "teachers",
    indices = [Index(value = ["mobileNumber"], unique = true)]
)
data class Teacher(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val mobileNumber: String, // 10 digits - username and password for Teacher login
    val assignedSubjectId: String, // e.g. "maths_10", "science_10", "physics_12"
    val assignedSubjectName: String, // e.g. "गणित (Mathematics)"
    val assignedClasses: String, // e.g. "कक्षा 9, कक्षा 10" or "कक्षा 11, कक्षा 12"
    val qualification: String, // e.g. "M.Sc, B.Ed"
    val employeeCode: String = "",
    val registrationDate: Long = System.currentTimeMillis()
)
