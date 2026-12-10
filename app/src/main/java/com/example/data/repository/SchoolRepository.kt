package com.example.data.repository

import com.example.data.local.StudentDao
import com.example.data.model.AppControlSettings
import com.example.data.model.AppreciationCertificate
import com.example.data.model.AttendanceRecord
import com.example.data.model.CertificateRecipientType
import com.example.data.model.CertificateTheme
import com.example.data.model.LeaveApplication
import com.example.data.model.McqTestResult
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.StudentMarksheet
import com.example.data.model.SubjectMarkEntry
import com.example.data.model.Teacher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class AuthResult {
    data class StudentAuth(val student: Student) : AuthResult()
    data class TeacherAuth(val teacher: Teacher) : AuthResult()
    object AdminAuth : AuthResult()
}

class SchoolRepository(private val studentDao: StudentDao) {

    companion object {
        const val ADMIN_USER_ID = "8948165666"
        const val ADMIN_PASSWORD = "18112023"
    }

    val allStudents: Flow<List<Student>> = studentDao.getAllStudentsFlow()
    val allTeachers: Flow<List<Teacher>> = studentDao.getAllTeachersFlow()
    val allCertificates: Flow<List<AppreciationCertificate>> = studentDao.getAllCertificatesFlow()
    val allMarksheets: Flow<List<StudentMarksheet>> = studentDao.getAllMarksheetsFlow()
    val publishedMarksheets: Flow<List<StudentMarksheet>> = studentDao.getPublishedMarksheetsFlow()
    val allNotices: Flow<List<SchoolNotice>> = studentDao.getAllNoticesFlow()
    val publishedNotices: Flow<List<SchoolNotice>> = studentDao.getPublishedNoticesFlow()
    val allAttendance: Flow<List<AttendanceRecord>> = studentDao.getAllAttendanceFlow()
    val allLeaves: Flow<List<LeaveApplication>> = studentDao.getAllLeavesFlow()
    val allMcqResults: Flow<List<McqTestResult>> = studentDao.getAllMcqResultsFlow()
    val controlSettings: Flow<AppControlSettings> = studentDao.getControlSettingsFlow()
        .map { it ?: AppControlSettings() }

    suspend fun registerStudent(student: Student): Result<Student> {
        val cleanMobile = student.mobileNumber.trim()
        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("कृपया सही 10 अंकों का मोबाइल नंबर दर्ज करें।"))
        }
        val existing = studentDao.getStudentByMobile(cleanMobile)
        if (existing != null) {
            return Result.failure(IllegalStateException("यह मोबाइल नंबर ($cleanMobile) पहले से पंजीकृत है। कृपया लॉगिन करें।"))
        }

        val id = studentDao.insertStudent(student.copy(mobileNumber = cleanMobile))
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        studentDao.insertAttendance(
            AttendanceRecord(
                studentMobile = cleanMobile,
                dateString = todayStr,
                status = "उपस्थित (Present)"
            )
        )
        return Result.success(student.copy(id = id, mobileNumber = cleanMobile))
    }

    suspend fun registerTeacher(teacher: Teacher): Result<Teacher> {
        val cleanMobile = teacher.mobileNumber.trim()
        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("कृपया सही 10 अंकों का मोबाइल नंबर दर्ज करें।"))
        }
        val existing = studentDao.getTeacherByMobile(cleanMobile)
        if (existing != null) {
            return Result.failure(IllegalStateException("यह मोबाइल नंबर ($cleanMobile) पहले से शिक्षक के रूप में पंजीकृत है।"))
        }

        val id = studentDao.insertTeacher(teacher.copy(mobileNumber = cleanMobile))
        return Result.success(teacher.copy(id = id, mobileNumber = cleanMobile))
    }

    suspend fun updateStudent(student: Student) {
        studentDao.updateStudent(student)
    }

    suspend fun authenticate(usernameInput: String, passwordInput: String): Result<AuthResult> {
        val username = usernameInput.trim()
        val password = passwordInput.trim()

        if (username.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("कृपया यूजरनेम और पासवर्ड दर्ज करें।"))
        }

        // 1. Check Admin Credentials (8948165666 / 18112023)
        if (username == ADMIN_USER_ID) {
            if (password == ADMIN_PASSWORD) {
                return Result.success(AuthResult.AdminAuth)
            } else {
                return Result.failure(IllegalArgumentException("प्रशासक (Admin) पासवर्ड गलत है।"))
            }
        }

        // 2. Check Teacher or Student: Both require username == password (mobile number)
        if (username != password) {
            return Result.failure(IllegalArgumentException("यूजरनेम और पासवर्ड दोनों आपका पंजीकृत 10 अंकों का मोबाइल नंबर होना चाहिए।"))
        }

        if (username.length != 10 || !username.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("कृपया मान्य 10 अंकों का मोबाइल नंबर दर्ज करें।"))
        }

        // Check if teacher
        val teacher = studentDao.getTeacherByMobile(username)
        if (teacher != null) {
            return Result.success(AuthResult.TeacherAuth(teacher))
        }

        // Check if student
        val student = studentDao.getStudentByMobile(username)
        if (student != null) {
            return Result.success(AuthResult.StudentAuth(student))
        }

        return Result.failure(NoSuchElementException("यह मोबाइल नंबर ($username) पंजीकृत नहीं है। कृपया पहले छात्र या शिक्षक पंजीकरण करें।"))
    }

    suspend fun login(usernameInput: String, passwordInput: String): Result<Student> {
        val auth = authenticate(usernameInput, passwordInput)
        return auth.mapCatching { result ->
            when (result) {
                is AuthResult.StudentAuth -> result.student
                is AuthResult.TeacherAuth -> throw IllegalStateException("शिक्षक खाता है।")
                is AuthResult.AdminAuth -> throw IllegalStateException("प्रशासक खाता है।")
            }
        }
    }

    suspend fun getStudentByMobile(mobile: String): Student? {
        return studentDao.getStudentByMobile(mobile.trim())
    }

    suspend fun getTeacherByMobile(mobile: String): Teacher? {
        return studentDao.getTeacherByMobile(mobile.trim())
    }

    suspend fun deleteStudent(student: Student) {
        studentDao.deleteStudent(student)
    }

    suspend fun deleteTeacher(teacher: Teacher) {
        studentDao.deleteTeacher(teacher)
    }

    suspend fun updateTeacher(teacher: Teacher) {
        studentDao.updateTeacher(teacher)
    }

    fun getAttendance(mobile: String): Flow<List<AttendanceRecord>> {
        return studentDao.getAttendanceForStudent(mobile)
    }

    suspend fun markAttendance(mobile: String, status: String): Boolean {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existing = studentDao.getTodayAttendance(mobile, todayStr)
        if (existing != null) {
            return false
        }
        studentDao.insertAttendance(
            AttendanceRecord(
                studentMobile = mobile,
                dateString = todayStr,
                status = status
            )
        )
        return true
    }

    suspend fun markStudentAttendanceByAdmin(mobile: String, status: String) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existing = studentDao.getTodayAttendance(mobile, todayStr)
        if (existing != null) {
            studentDao.updateAttendance(existing.copy(status = status, timestamp = System.currentTimeMillis()))
        } else {
            studentDao.insertAttendance(
                AttendanceRecord(
                    studentMobile = mobile,
                    dateString = todayStr,
                    status = status
                )
            )
        }
    }

    suspend fun deleteAttendanceRecord(record: AttendanceRecord) {
        studentDao.deleteAttendance(record)
    }

    fun getLeaves(mobile: String): Flow<List<LeaveApplication>> {
        return studentDao.getLeavesForStudent(mobile)
    }

    suspend fun applyLeave(leave: LeaveApplication): Long {
        return studentDao.insertLeave(leave)
    }

    suspend fun updateLeaveStatus(leave: LeaveApplication, newStatus: String) {
        studentDao.updateLeave(leave.copy(status = newStatus))
    }

    suspend fun deleteLeave(leave: LeaveApplication) {
        studentDao.deleteLeave(leave)
    }

    suspend fun saveMcqResult(result: McqTestResult): Long {
        return studentDao.insertMcqResult(result)
    }

    suspend fun deleteMcqResult(result: McqTestResult) {
        studentDao.deleteMcqResult(result)
    }

    fun getMcqResults(mobile: String): Flow<List<McqTestResult>> {
        return studentDao.getMcqResultsForStudent(mobile)
    }

    // Appreciation Certificates
    suspend fun saveCertificate(certificate: AppreciationCertificate): Long {
        return studentDao.insertCertificate(certificate)
    }

    suspend fun deleteCertificate(certificate: AppreciationCertificate) {
        studentDao.deleteCertificate(certificate)
    }

    // Student Marksheets
    suspend fun saveMarksheet(marksheet: StudentMarksheet): Long {
        return studentDao.insertMarksheet(marksheet)
    }

    suspend fun updateMarksheet(marksheet: StudentMarksheet) {
        studentDao.updateMarksheet(marksheet)
    }

    suspend fun deleteMarksheet(marksheet: StudentMarksheet) {
        studentDao.deleteMarksheet(marksheet)
    }

    // School Notices
    suspend fun saveNotice(notice: SchoolNotice): Long {
        return studentDao.insertNotice(notice)
    }

    suspend fun updateNotice(notice: SchoolNotice) {
        studentDao.updateNotice(notice)
    }

    suspend fun deleteNotice(notice: SchoolNotice) {
        studentDao.deleteNotice(notice)
    }

    // App Control Settings (Admin Master Controls)
    suspend fun getControlSettingsOnce(): AppControlSettings {
        return studentDao.getControlSettingsOnce() ?: AppControlSettings()
    }

    suspend fun updateControlSettings(settings: AppControlSettings) {
        studentDao.insertControlSettings(settings.copy(id = 1))
    }

    suspend fun seedDemoDataIfEmpty() {
        val count = studentDao.getStudentCount()
        if (count == 0) {
            val demoStudents = listOf(
                Student(
                    fullName = "अमित कुमार पाठक",
                    fatherName = "श्री राधेश्याम पाठक",
                    motherName = "श्रीमती कालिंदी देवी",
                    studentClass = "कक्षा 12",
                    stream = "विज्ञान (Science)",
                    section = "A",
                    rollNumber = "12",
                    gender = "छात्र (Male)",
                    dob = "15/07/2008",
                    mobileNumber = "9876543210",
                    villageAddress = "ग्राम: गंगौली, टोला: पूरब टोला, प्रखंड: सिमरी, जिला: बक्सर",
                    category = "सामान्य (General)",
                    bloodGroup = "B+",
                    aadharNumber = "XXXX-XXXX-4589"
                ),
                Student(
                    fullName = "पूजा कुमारी",
                    fatherName = "श्री विजय शंकर चौबे",
                    motherName = "श्रीमती मीना देवी",
                    studentClass = "कक्षा 10",
                    stream = "सामान्य (General)",
                    section = "B",
                    rollNumber = "05",
                    gender = "छात्रा (Female)",
                    dob = "22/11/2009",
                    mobileNumber = "9876543211",
                    villageAddress = "ग्राम: गंगौली, मुख्य बाजार, सिमरी, बक्सर",
                    category = "पिछड़ा वर्ग (BC)",
                    bloodGroup = "O+",
                    aadharNumber = "XXXX-XXXX-7812"
                )
            )
            demoStudents.forEach { student ->
                studentDao.insertStudent(student)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                studentDao.insertAttendance(
                    AttendanceRecord(
                        studentMobile = student.mobileNumber,
                        dateString = today,
                        status = "उपस्थित (Present)"
                    )
                )
            }
        }

        // Seed demo teachers
        val teacherCount = studentDao.getTeacherCount()
        if (teacherCount == 0) {
            val demoTeachers = listOf(
                Teacher(
                    fullName = "श्री मुकेश कुमार वर्मा",
                    mobileNumber = "9876500010",
                    assignedSubjectId = "maths_10",
                    assignedSubjectName = "गणित (Mathematics)",
                    assignedClasses = "कक्षा 9, कक्षा 10",
                    qualification = "M.Sc (Maths), B.Ed",
                    employeeCode = "TCH-UMVG-01"
                ),
                Teacher(
                    fullName = "श्री अभय कुमार पाठक",
                    mobileNumber = "9876500020",
                    assignedSubjectId = "science_10",
                    assignedSubjectName = "विज्ञान (Science)",
                    assignedClasses = "कक्षा 9, कक्षा 10",
                    qualification = "M.Sc (Physics), B.Ed",
                    employeeCode = "TCH-UMVG-02"
                ),
                Teacher(
                    fullName = "प्रो० आर० के० सिंह",
                    mobileNumber = "9876500030",
                    assignedSubjectId = "physics_12",
                    assignedSubjectName = "भौतिकी (Physics)",
                    assignedClasses = "कक्षा 11, कक्षा 12",
                    qualification = "M.Sc (Physics), Ph.D",
                    employeeCode = "TCH-UMVG-03"
                ),
                Teacher(
                    fullName = "डॉ० धर्मेन्द्र सिंह",
                    mobileNumber = "9876500040",
                    assignedSubjectId = "history_12",
                    assignedSubjectName = "इतिहास (History)",
                    assignedClasses = "कक्षा 11, कक्षा 12",
                    qualification = "M.A (History), Ph.D",
                    employeeCode = "TCH-UMVG-04"
                )
            )
            demoTeachers.forEach { teacher ->
                studentDao.insertTeacher(teacher)
            }
        }

        // Seed demo appreciation certificates (Staff & Students)
        if (studentDao.getCertificateCount() == 0) {
            val todayDisplay = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val demoCerts = listOf(
                AppreciationCertificate(
                    serialNumber = "UMVG-CERT-2026-101",
                    recipientType = CertificateRecipientType.STAFF.name,
                    recipientName = "श्री मुकेश कुमार वर्मा",
                    recipientMobile = "9876500010",
                    recipientSubtitle = "वरिष्ठ शिक्षक • गणित (Mathematics)",
                    achievementTitle = "सर्वश्रेष्ठ शिक्षण एवं बोर्ड परीक्षा मार्गदर्शन सम्मान",
                    citationText = "सत्र 2025-26 में कक्षा 10वीं के विद्यार्थियों को गणित विषय में 100% उत्तीर्णता एवं उत्कृष्ट मार्गदर्शन प्रदान करने हेतु यह प्रशस्ति पत्र प्रदान किया जाता है।",
                    issueDate = todayDisplay,
                    themeName = CertificateTheme.ROYAL_GOLD.name
                ),
                AppreciationCertificate(
                    serialNumber = "UMVG-CERT-2026-102",
                    recipientType = CertificateRecipientType.STUDENT.name,
                    recipientName = "अमित कुमार पाठक",
                    recipientMobile = "9876543210",
                    recipientSubtitle = "कक्षा 12 (विज्ञान) • रोल नंबर: 12",
                    achievementTitle = "प्रथम स्थान एवं मेधावी छात्र सम्मान (Merit Award)",
                    citationText = "प्री-बोर्ड परीक्षा एवं शत-प्रतिशत विद्यालय उपस्थिति में अनुकरणीय प्रदर्शन एवं अनुशासन हेतु यह सम्मान पत्र प्रदान किया जाता है।",
                    issueDate = todayDisplay,
                    themeName = CertificateTheme.NAVY_PRESTIGE.name
                ),
                AppreciationCertificate(
                    serialNumber = "UMVG-CERT-2026-103",
                    recipientType = CertificateRecipientType.STUDENT.name,
                    recipientName = "पूजा कुमारी",
                    recipientMobile = "9876543211",
                    recipientSubtitle = "कक्षा 10 (सामान्य) • रोल नंबर: 05",
                    achievementTitle = "बालिका शिक्षा एवं विज्ञान प्रदर्शनी उत्कृष्टता सम्मान",
                    citationText = "प्रखंड स्तरीय विज्ञान प्रदर्शनी एवं विद्यालय की सांस्कृतिक गतिविधियों में श्रेष्ठ योगदान के लिए सादर सम्मानित।",
                    issueDate = todayDisplay,
                    themeName = CertificateTheme.EMERALD_HONOR.name
                )
            )
            demoCerts.forEach { studentDao.insertCertificate(it) }
        }

        // Seed demo student marksheets (1 published, 1 draft)
        if (studentDao.getMarksheetCount() == 0) {
            val todayDisplay = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            val amitSubjects = listOf(
                SubjectMarkEntry("101", "हिन्दी (Hindi)", 100, 30, 86, 0),
                SubjectMarkEntry("102", "अंग्रेजी (English)", 100, 30, 82, 0),
                SubjectMarkEntry("121", "भौतिकी (Physics)", 100, 33, 62, 28),
                SubjectMarkEntry("122", "रसायन शास्त्र (Chemistry)", 100, 33, 58, 27),
                SubjectMarkEntry("123", "गणित (Mathematics)", 100, 30, 91, 0)
            )
            val (amitPct, amitDiv, amitStatus) = StudentMarksheet.computeDivisionAndStatus(amitSubjects)
            studentDao.insertMarksheet(
                StudentMarksheet(
                    marksheetCode = "UMVG-MS-2026-1201",
                    studentMobile = "9876543210",
                    studentName = "अमित कुमार पाठक",
                    fatherName = "श्री राधेश्याम पाठक",
                    motherName = "श्रीमती कालिंदी देवी",
                    studentClass = "कक्षा 12",
                    stream = "विज्ञान (Science)",
                    section = "A",
                    rollNumber = "12",
                    dob = "15/07/2008",
                    examName = "वार्षिक परीक्षा 2026 (Annual Exam)",
                    subjectsSerialized = StudentMarksheet.serializeSubjects(amitSubjects),
                    totalObtained = amitSubjects.sumOf { it.totalObtained },
                    totalMaxMarks = amitSubjects.sumOf { it.maxMarks },
                    percentage = amitPct,
                    division = amitDiv,
                    resultStatus = amitStatus,
                    remarks = "अति उत्तम एवं मेधावी प्रदर्शन। उज्ज्वल भविष्य की शुभकामनाएं!",
                    isPublished = true,
                    publishedDate = todayDisplay
                )
            )

            val poojaSubjects = listOf(
                SubjectMarkEntry("101", "हिन्दी (Hindi)", 100, 30, 84, 0),
                SubjectMarkEntry("105", "संस्कृत (Sanskrit)", 100, 30, 79, 0),
                SubjectMarkEntry("110", "गणित (Mathematics)", 100, 30, 76, 0),
                SubjectMarkEntry("112", "विज्ञान (Science)", 100, 30, 61, 18),
                SubjectMarkEntry("111", "सामाजिक विज्ञान (Social Sci.)", 100, 30, 63, 18),
                SubjectMarkEntry("113", "अंग्रेजी (English - अनिवार्य)", 100, 30, 74, 0)
            )
            val (poojaPct, poojaDiv, poojaStatus) = StudentMarksheet.computeDivisionAndStatus(poojaSubjects)
            studentDao.insertMarksheet(
                StudentMarksheet(
                    marksheetCode = "UMVG-MS-2026-1005",
                    studentMobile = "9876543211",
                    studentName = "पूजा कुमारी",
                    fatherName = "श्री विजय शंकर चौबे",
                    motherName = "श्रीमती मीना देवी",
                    studentClass = "कक्षा 10",
                    stream = "सामान्य (General)",
                    section = "B",
                    rollNumber = "05",
                    dob = "22/11/2009",
                    examName = "प्री-बोर्ड परीक्षा 2026 (Pre-Board)",
                    subjectsSerialized = StudentMarksheet.serializeSubjects(poojaSubjects),
                    totalObtained = poojaSubjects.sumOf { it.totalObtained },
                    totalMaxMarks = poojaSubjects.sumOf { it.maxMarks },
                    percentage = poojaPct,
                    division = poojaDiv,
                    resultStatus = poojaStatus,
                    remarks = "सराहनीय प्रदर्शन। बोर्ड परीक्षा में शीर्ष स्थान हेतु शुभकामनाएं!",
                    isPublished = true,
                    publishedDate = todayDisplay
                )
            )
        }

        // Seed demo school notices (5 live notices for down-to-up notice board)
        if (studentDao.getNoticeCount() == 0) {
            val now = System.currentTimeMillis()
            val demoNotices = listOf(
                SchoolNotice(
                    title = "कक्षा 9वीं एवं 11वीं वार्षिक परीक्षा 2026 समय-सारणी जारी",
                    category = "परीक्षा (Exams)",
                    date = "आज का नोटिस",
                    description = "कक्षा 9 और 11 की वार्षिक परीक्षा का कार्यक्रम विद्यालय सूचना पट्ट पर चस्पा कर दिया गया है। सभी विद्यार्थी समय से उपस्थित रहें।",
                    isImportant = true,
                    isPublished = true,
                    timestamp = now
                ),
                SchoolNotice(
                    title = "बिहार बोर्ड परीक्षा हेतु 75% उपस्थिति अनिवार्य",
                    category = "उपस्थिति (Attendance)",
                    date = "महत्वपूर्ण निर्देश",
                    description = "शिक्षा विभाग, बिहार सरकार के नियमानुसार मैट्रिक (10वीं) और इंटर (12वीं) परीक्षा में शामिल होने के लिए 75% उपस्थिति अनिवार्य है।",
                    isImportant = true,
                    isPublished = true,
                    timestamp = now - 60_000
                ),
                SchoolNotice(
                    title = "अंक-पत्र व परीक्षाफल पब्लिक पोर्टल पर घोषित",
                    category = "शैक्षणिक (Academic)",
                    date = "नया अपडेट",
                    description = "सत्र 2025-26 के प्री-बोर्ड व वार्षिक परीक्षा के अंक-पत्र पब्लिक पोर्टल पर जारी किए जा रहे हैं। विद्यार्थी अपना रोल नंबर डालकर देख सकते हैं।",
                    isImportant = true,
                    isPublished = true,
                    timestamp = now - 120_000
                ),
                SchoolNotice(
                    title = "मुख्यमंत्री बालक / बालिका प्रोत्साहन एवं पोशाक राशि सत्यापन",
                    category = "योजना (Scholarship)",
                    date = "2 दिन पूर्व",
                    description = "मेधासॉफ्ट पोर्टल पर बैंक खाता सत्यापन का कार्य पूर्ण किया जा रहा है। त्रुटि होने पर तुरंत कार्यालय से संपर्क करें।",
                    isImportant = false,
                    isPublished = true,
                    timestamp = now - 180_000
                ),
                SchoolNotice(
                    title = "प्रखंड स्तरीय विज्ञान प्रदर्शनी एवं क्विज प्रतियोगिता सूचना",
                    category = "सामान्य (General)",
                    date = "5 दिन पूर्व",
                    description = "विद्यालय के विज्ञान क्लब की ओर से मॉडल एवं क्विज प्रतियोगिता का आयोजन आगामी शनिवार को प्रातः 10 बजे किया जाएगा।",
                    isImportant = false,
                    isPublished = true,
                    timestamp = now - 240_000
                )
            )
            demoNotices.forEach { studentDao.insertNotice(it) }
        }

        if (studentDao.getControlSettingsOnce() == null) {
            studentDao.insertControlSettings(AppControlSettings(id = 1))
        }
    }
}
