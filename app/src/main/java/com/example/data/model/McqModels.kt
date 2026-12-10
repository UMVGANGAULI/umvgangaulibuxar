package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class BsebQuestion(
    val id: Int,
    val questionHindi: String,
    val questionEnglish: String? = null,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: String, // "A", "B", "C", "D"
    val explanation: String
)

data class BsebYearPaper(
    val year: Int,
    val title: String,
    val shift: String, // "वार्षिक परीक्षा - Set A", "वार्षिक परीक्षा - Set B", "मॉडल पेपर"
    val questionCount: Int,
    val durationMinutes: Int = 15,
    val questions: List<BsebQuestion>
)

data class BsebSubject(
    val id: String,
    val nameHindi: String,
    val nameEnglish: String,
    val stream: String? = null, // "विज्ञान (Science)", "कला (Arts)", "वाणिज्य (Commerce)", or null
    val applicableClasses: List<String>
)

@Entity(tableName = "mcq_test_results")
data class McqTestResult(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentMobile: String,
    val studentName: String,
    val studentClass: String,
    val subjectName: String,
    val year: Int,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val scorePercentage: Int,
    val timestamp: Long = System.currentTimeMillis()
)
