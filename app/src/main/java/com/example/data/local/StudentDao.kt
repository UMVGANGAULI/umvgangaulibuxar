package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AttendanceRecord
import com.example.data.model.LeaveApplication
import com.example.data.model.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT * FROM students WHERE mobileNumber = :mobile LIMIT 1")
    suspend fun getStudentByMobile(mobile: String): Student?

    @Query("SELECT * FROM students ORDER BY studentClass ASC, rollNumber ASC")
    fun getAllStudentsFlow(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE studentClass = :className ORDER BY rollNumber ASC")
    fun getStudentsByClass(className: String): Flow<List<Student>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getStudentCount(): Int

    // Attendance
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord): Long

    @Update
    suspend fun updateAttendance(record: AttendanceRecord)

    @Delete
    suspend fun deleteAttendance(record: AttendanceRecord)

    @Query("SELECT * FROM attendance_records WHERE studentMobile = :mobile ORDER BY dateString DESC")
    fun getAttendanceForStudent(mobile: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records ORDER BY timestamp DESC")
    fun getAllAttendanceFlow(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentMobile = :mobile AND dateString = :date LIMIT 1")
    suspend fun getTodayAttendance(mobile: String, date: String): AttendanceRecord?

    // Leaves
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeave(leave: LeaveApplication): Long

    @Update
    suspend fun updateLeave(leave: LeaveApplication)

    @Delete
    suspend fun deleteLeave(leave: LeaveApplication)

    @Query("SELECT * FROM leave_applications WHERE studentMobile = :mobile ORDER BY timestamp DESC")
    fun getLeavesForStudent(mobile: String): Flow<List<LeaveApplication>>

    @Query("SELECT * FROM leave_applications ORDER BY timestamp DESC")
    fun getAllLeavesFlow(): Flow<List<LeaveApplication>>

    // MCQ Test Results
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMcqResult(result: com.example.data.model.McqTestResult): Long

    @Delete
    suspend fun deleteMcqResult(result: com.example.data.model.McqTestResult)

    @Query("SELECT * FROM mcq_test_results WHERE studentMobile = :mobile ORDER BY timestamp DESC")
    fun getMcqResultsForStudent(mobile: String): Flow<List<com.example.data.model.McqTestResult>>

    @Query("SELECT * FROM mcq_test_results ORDER BY timestamp DESC")
    fun getAllMcqResultsFlow(): Flow<List<com.example.data.model.McqTestResult>>

    // Teachers
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: com.example.data.model.Teacher): Long

    @Update
    suspend fun updateTeacher(teacher: com.example.data.model.Teacher)

    @Query("SELECT * FROM teachers WHERE mobileNumber = :mobile LIMIT 1")
    suspend fun getTeacherByMobile(mobile: String): com.example.data.model.Teacher?

    @Query("SELECT * FROM teachers ORDER BY assignedSubjectName ASC")
    fun getAllTeachersFlow(): Flow<List<com.example.data.model.Teacher>>

    @Delete
    suspend fun deleteTeacher(teacher: com.example.data.model.Teacher)

    @Query("SELECT COUNT(*) FROM teachers")
    suspend fun getTeacherCount(): Int

    // Appreciation Certificates (Staff & Students)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: com.example.data.model.AppreciationCertificate): Long

    @Delete
    suspend fun deleteCertificate(certificate: com.example.data.model.AppreciationCertificate)

    @Query("SELECT * FROM appreciation_certificates ORDER BY timestamp DESC")
    fun getAllCertificatesFlow(): Flow<List<com.example.data.model.AppreciationCertificate>>

    @Query("SELECT COUNT(*) FROM appreciation_certificates")
    suspend fun getCertificateCount(): Int

    // Student Marksheets
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarksheet(marksheet: com.example.data.model.StudentMarksheet): Long

    @Update
    suspend fun updateMarksheet(marksheet: com.example.data.model.StudentMarksheet)

    @Delete
    suspend fun deleteMarksheet(marksheet: com.example.data.model.StudentMarksheet)

    @Query("SELECT * FROM student_marksheets ORDER BY timestamp DESC")
    fun getAllMarksheetsFlow(): Flow<List<com.example.data.model.StudentMarksheet>>

    @Query("SELECT * FROM student_marksheets WHERE isPublished = 1 ORDER BY studentClass ASC, rollNumber ASC")
    fun getPublishedMarksheetsFlow(): Flow<List<com.example.data.model.StudentMarksheet>>

    @Query("SELECT COUNT(*) FROM student_marksheets")
    suspend fun getMarksheetCount(): Int

    // School Notices
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: com.example.data.model.SchoolNotice): Long

    @Update
    suspend fun updateNotice(notice: com.example.data.model.SchoolNotice)

    @Delete
    suspend fun deleteNotice(notice: com.example.data.model.SchoolNotice)

    @Query("SELECT * FROM school_notices ORDER BY timestamp DESC")
    fun getAllNoticesFlow(): Flow<List<com.example.data.model.SchoolNotice>>

    @Query("SELECT * FROM school_notices WHERE isPublished = 1 ORDER BY timestamp DESC")
    fun getPublishedNoticesFlow(): Flow<List<com.example.data.model.SchoolNotice>>

    @Query("SELECT COUNT(*) FROM school_notices")
    suspend fun getNoticeCount(): Int

    // App Control Settings (Admin Master Controls)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertControlSettings(settings: com.example.data.model.AppControlSettings)

    @Query("SELECT * FROM app_control_settings WHERE id = 1 LIMIT 1")
    fun getControlSettingsFlow(): Flow<com.example.data.model.AppControlSettings?>

    @Query("SELECT * FROM app_control_settings WHERE id = 1 LIMIT 1")
    suspend fun getControlSettingsOnce(): com.example.data.model.AppControlSettings?
}
