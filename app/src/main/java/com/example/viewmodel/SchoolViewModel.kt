package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SchoolDatabase
import com.example.data.model.AppControlSettings
import com.example.data.model.AppreciationCertificate
import com.example.data.model.AttendanceRecord
import com.example.data.model.BsebSubject
import com.example.data.model.BsebYearPaper
import com.example.data.model.LeaveApplication
import com.example.data.model.McqTestResult
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.StudentMarksheet
import com.example.data.model.SubjectMarkEntry
import com.example.data.model.Teacher
import com.example.data.repository.AuthResult
import com.example.data.repository.BsebMcqDataProvider
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UserRole {
    STUDENT,
    TEACHER,
    ADMIN
}

enum class AppScreen {
    LOGIN,
    REGISTER,
    TEACHER_REGISTER,
    DASHBOARD,
    TEACHER_DASHBOARD,
    ADMIN_DASHBOARD,
    ID_CARD,
    STAFF_ID_CARD,
    PROFILE,
    NOTICES,
    TIMETABLE,
    ATTENDANCE,
    LEAVE_APPLY,
    STUDENT_ROSTER,
    SCHOOL_INFO,
    APPRECIATION_CERTIFICATES,
    MARKSHEETS,
    MCQ_PORTAL,
    MCQ_TEST_ACTIVE,
    MCQ_RESULT
}

class SchoolViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SchoolRepository
    init {
        val db = SchoolDatabase.getDatabase(application)
        repository = SchoolRepository(db.studentDao())
        viewModelScope.launch {
            repository.seedDemoDataIfEmpty()
        }
    }

    private val _currentScreen = MutableStateFlow(AppScreen.LOGIN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _currentUserRole = MutableStateFlow<UserRole?>(null)
    val currentUserRole: StateFlow<UserRole?> = _currentUserRole.asStateFlow()

    private val _currentStudent = MutableStateFlow<Student?>(null)
    val currentStudent: StateFlow<Student?> = _currentStudent.asStateFlow()

    private val _currentTeacher = MutableStateFlow<Teacher?>(null)
    val currentTeacher: StateFlow<Teacher?> = _currentTeacher.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Student Registration
    private val _registrationMessage = MutableStateFlow<String?>(null)
    val registrationMessage: StateFlow<String?> = _registrationMessage.asStateFlow()

    private val _isRegisterSuccess = MutableStateFlow(false)
    val isRegisterSuccess: StateFlow<Boolean> = _isRegisterSuccess.asStateFlow()

    private val _lastRegisteredMobile = MutableStateFlow<String?>(null)
    val lastRegisteredMobile: StateFlow<String?> = _lastRegisteredMobile.asStateFlow()

    private val _lastRegisteredStudent = MutableStateFlow<Student?>(null)
    val lastRegisteredStudent: StateFlow<Student?> = _lastRegisteredStudent.asStateFlow()

    // Teacher Registration
    private val _teacherRegMessage = MutableStateFlow<String?>(null)
    val teacherRegMessage: StateFlow<String?> = _teacherRegMessage.asStateFlow()

    private val _isTeacherRegSuccess = MutableStateFlow(false)
    val isTeacherRegSuccess: StateFlow<Boolean> = _isTeacherRegSuccess.asStateFlow()

    // All registered students and teachers
    val allStudents: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTeachers: StateFlow<List<Teacher>> = repository.allTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCertificates: StateFlow<List<AppreciationCertificate>> = repository.allCertificates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMarksheets: StateFlow<List<StudentMarksheet>> = repository.allMarksheets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedMarksheets: StateFlow<List<StudentMarksheet>> = repository.publishedMarksheets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Current student's attendance & leaves
    private val _attendanceList = MutableStateFlow<List<AttendanceRecord>>(emptyList())
    val attendanceList: StateFlow<List<AttendanceRecord>> = _attendanceList.asStateFlow()

    private val _leaveList = MutableStateFlow<List<LeaveApplication>>(emptyList())
    val leaveList: StateFlow<List<LeaveApplication>> = _leaveList.asStateFlow()

    // School notices (Admin sees all, Users see published)
    val allNotices: StateFlow<List<SchoolNotice>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedNotices: StateFlow<List<SchoolNotice>> = repository.publishedNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // School-wide Attendance, Leaves, MCQ Results & Master Control Settings (for Admin Control Center)
    val allAttendance: StateFlow<List<AttendanceRecord>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLeaves: StateFlow<List<LeaveApplication>> = repository.allLeaves
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMcqResults: StateFlow<List<McqTestResult>> = repository.allMcqResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val controlSettings: StateFlow<AppControlSettings> = repository.controlSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppControlSettings())

    // Bihar Board MCQ State
    private val _selectedMcqClass = MutableStateFlow("कक्षा 10")
    val selectedMcqClass: StateFlow<String> = _selectedMcqClass.asStateFlow()

    private val _selectedMcqSubject = MutableStateFlow<BsebSubject?>(null)
    val selectedMcqSubject: StateFlow<BsebSubject?> = _selectedMcqSubject.asStateFlow()

    private val _selectedMcqPaper = MutableStateFlow<BsebYearPaper?>(null)
    val selectedMcqPaper: StateFlow<BsebYearPaper?> = _selectedMcqPaper.asStateFlow()

    private val _activeAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val activeAnswers: StateFlow<Map<Int, String>> = _activeAnswers.asStateFlow()

    private val _lastTestResult = MutableStateFlow<McqTestResult?>(null)
    val lastTestResult: StateFlow<McqTestResult?> = _lastTestResult.asStateFlow()

    private val _mcqResultsList = MutableStateFlow<List<McqTestResult>>(emptyList())
    val mcqResultsList: StateFlow<List<McqTestResult>> = _mcqResultsList.asStateFlow()

    // Subject locked alert for teacher
    private val _subjectLockedAlert = MutableStateFlow<String?>(null)
    val subjectLockedAlert: StateFlow<String?> = _subjectLockedAlert.asStateFlow()

    // Staff/Student selected by Admin for ID card, Profile, or Attendance inspection
    private val _selectedStaffForIdCard = MutableStateFlow<Teacher?>(null)
    val selectedStaffForIdCard: StateFlow<Teacher?> = _selectedStaffForIdCard.asStateFlow()

    private val _selectedStudentForAdmin = MutableStateFlow<Student?>(null)
    val selectedStudentForAdmin: StateFlow<Student?> = _selectedStudentForAdmin.asStateFlow()

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun openStaffIdCard(teacher: Teacher? = null) {
        _selectedStaffForIdCard.value = teacher ?: _currentTeacher.value
        _currentScreen.value = AppScreen.STAFF_ID_CARD
    }

    fun openStudentIdCardByAdmin(student: Student) {
        _selectedStudentForAdmin.value = student
        _currentScreen.value = AppScreen.ID_CARD
    }

    fun openStudentProfileByAdmin(student: Student) {
        _selectedStudentForAdmin.value = student
        _currentScreen.value = AppScreen.PROFILE
    }

    fun openStudentAttendanceByAdmin(student: Student) {
        _selectedStudentForAdmin.value = student
        loadStudentData(student.mobileNumber)
        _currentScreen.value = AppScreen.ATTENDANCE
    }

    fun login(usernameInput: String, passwordInput: String) {
        _loginError.value = null
        viewModelScope.launch {
            val result = repository.authenticate(usernameInput, passwordInput)
            result.onSuccess { auth ->
                when (auth) {
                    is AuthResult.AdminAuth -> {
                        _currentUserRole.value = UserRole.ADMIN
                        _currentStudent.value = null
                        _currentTeacher.value = null
                        _currentScreen.value = AppScreen.ADMIN_DASHBOARD
                    }
                    is AuthResult.TeacherAuth -> {
                        _currentUserRole.value = UserRole.TEACHER
                        _currentTeacher.value = auth.teacher
                        _currentStudent.value = null
                        // Lock down to teacher's assigned subject
                        val assigned = BsebMcqDataProvider.subjects.find { it.id == auth.teacher.assignedSubjectId }
                        _selectedMcqSubject.value = assigned
                        _currentScreen.value = AppScreen.TEACHER_DASHBOARD
                    }
                    is AuthResult.StudentAuth -> {
                        _currentUserRole.value = UserRole.STUDENT
                        _currentStudent.value = auth.student
                        _currentTeacher.value = null
                        _selectedMcqClass.value = auth.student.studentClass
                        _currentScreen.value = AppScreen.DASHBOARD
                        loadStudentData(auth.student.mobileNumber)
                    }
                }
            }.onFailure { ex ->
                _loginError.value = ex.message ?: "लॉगिन असफल रहा। कृपया सही विवरण दर्ज करें।"
            }
        }
    }

    fun quickDemoLogin(demoMobile: String) {
        login(demoMobile, demoMobile)
    }

    fun registerStudent(
        fullName: String,
        fatherName: String,
        motherName: String,
        studentClass: String,
        stream: String,
        section: String,
        rollNumber: String,
        gender: String,
        dob: String,
        mobileNumber: String,
        villageAddress: String,
        category: String,
        bloodGroup: String,
        aadharNumber: String,
        academicSession: String = "2025-2026",
        admissionType: String = "नवीन नामांकन (New Admission)",
        religion: String = "हिन्दू (Hindu)",
        nationality: String = "भारतीय (Indian)",
        isDifferentlyAbled: String = "नहीं (No)",
        identificationMark: String = "",
        apaaRId: String = "",
        previousSchoolName: String = "",
        previousClassPassed: String = "",
        tcNumber: String = "",
        tcDate: String = "",
        bankAccountNo: String = "",
        bankIfscCode: String = "",
        photoUriString: String = ""
    ) {
        _registrationMessage.value = null
        _isRegisterSuccess.value = false

        if (_currentUserRole.value != UserRole.ADMIN && !controlSettings.value.allowStudentRegistration) {
            _registrationMessage.value = "प्रशासक (Admin) द्वारा नया छात्र पंजीकरण अस्थायी रूप से बंद किया गया है।"
            return
        }

        if (fullName.isBlank()) {
            _registrationMessage.value = "कृपया छात्र/छात्रा का पूरा नाम दर्ज करें।"
            return
        }
        if (fatherName.isBlank()) {
            _registrationMessage.value = "कृपया पिता का नाम दर्ज करें।"
            return
        }
        if (rollNumber.isBlank()) {
            _registrationMessage.value = "कृपया रोल नंबर (क्रमांक) दर्ज करें।"
            return
        }
        if (mobileNumber.trim().length != 10 || !mobileNumber.trim().all { it.isDigit() }) {
            _registrationMessage.value = "कृपया सही 10 अंकों का मोबाइल नंबर दर्ज करें।"
            return
        }

        val generatedAdmNo = "UMVG/${academicSession.takeLast(5)}/ADM-${rollNumber.trim().padStart(2, '0')}-${mobileNumber.trim().takeLast(3)}"

        val student = Student(
            fullName = fullName.trim(),
            fatherName = fatherName.trim(),
            motherName = motherName.trim().ifBlank { "श्रीमती देवी" },
            studentClass = studentClass,
            stream = if (studentClass == "कक्षा 9" || studentClass == "कक्षा 10") "सामान्य (General)" else stream,
            section = section,
            rollNumber = rollNumber.trim(),
            gender = gender,
            dob = dob.trim().ifBlank { "01/01/2009" },
            mobileNumber = mobileNumber.trim(),
            villageAddress = villageAddress.trim().ifBlank { "ग्राम: गंगौली, प्रखंड: सिमरी, जिला: बक्सर, बिहार" },
            category = category,
            bloodGroup = bloodGroup,
            aadharNumber = aadharNumber.trim(),
            admissionNumber = generatedAdmNo,
            academicSession = academicSession.trim().ifBlank { "2025-2026" },
            admissionType = admissionType,
            religion = religion,
            nationality = nationality,
            isDifferentlyAbled = isDifferentlyAbled,
            identificationMark = identificationMark.trim(),
            apaaRId = apaaRId.trim(),
            previousSchoolName = previousSchoolName.trim(),
            previousClassPassed = previousClassPassed.trim(),
            tcNumber = tcNumber.trim(),
            tcDate = tcDate.trim(),
            bankAccountNo = bankAccountNo.trim(),
            bankIfscCode = bankIfscCode.trim().uppercase(),
            photoUriString = photoUriString
        )

        viewModelScope.launch {
            val res = repository.registerStudent(student)
            res.onSuccess { savedStudent ->
                _isRegisterSuccess.value = true
                _lastRegisteredMobile.value = savedStudent.mobileNumber
                _lastRegisteredStudent.value = savedStudent
                _registrationMessage.value = "नामांकन प्रपत्र सफलतापूर्वक जमा! आपका यूजरनेम और पासवर्ड दोनों आपका मोबाइल नंबर (${savedStudent.mobileNumber}) है।"
            }.onFailure { ex ->
                _isRegisterSuccess.value = false
                _registrationMessage.value = ex.message ?: "नामांकन असफल रहा।"
            }
        }
    }

    fun registerTeacher(
        fullName: String,
        mobileNumber: String,
        assignedSubject: BsebSubject,
        assignedClasses: String,
        qualification: String,
        employeeCode: String
    ) {
        _teacherRegMessage.value = null
        _isTeacherRegSuccess.value = false

        if (_currentUserRole.value != UserRole.ADMIN && !controlSettings.value.allowTeacherRegistration) {
            _teacherRegMessage.value = "प्रशासक (Admin) द्वारा नया शिक्षक पंजीकरण अस्थायी रूप से बंद किया गया है।"
            return
        }

        if (fullName.isBlank()) {
            _teacherRegMessage.value = "कृपया शिक्षक का पूरा नाम दर्ज करें।"
            return
        }
        if (mobileNumber.trim().length != 10 || !mobileNumber.trim().all { it.isDigit() }) {
            _teacherRegMessage.value = "कृपया 10 अंकों का सही मोबाइल नंबर दर्ज करें।"
            return
        }

        val teacher = Teacher(
            fullName = fullName.trim(),
            mobileNumber = mobileNumber.trim(),
            assignedSubjectId = assignedSubject.id,
            assignedSubjectName = assignedSubject.nameHindi,
            assignedClasses = assignedClasses,
            qualification = qualification.trim().ifBlank { "B.Ed" },
            employeeCode = employeeCode.trim().ifBlank { "TCH-${mobileNumber.takeLast(4)}" }
        )

        viewModelScope.launch {
            val res = repository.registerTeacher(teacher)
            res.onSuccess { savedTeacher ->
                _isTeacherRegSuccess.value = true
                _lastRegisteredMobile.value = savedTeacher.mobileNumber
                _teacherRegMessage.value = "शिक्षक पंजीकरण सफल! आपका विषय (${savedTeacher.assignedSubjectName}) सुरक्षित हो गया है।"
            }.onFailure { ex ->
                _isTeacherRegSuccess.value = false
                _teacherRegMessage.value = ex.message ?: "शिक्षक पंजीकरण असफल रहा।"
            }
        }
    }

    fun deleteTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
        }
    }

    fun updateTeacherByAdmin(teacher: Teacher) {
        viewModelScope.launch {
            repository.updateTeacher(teacher)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun updateStudentProfile(updatedStudent: Student) {
        viewModelScope.launch {
            repository.updateStudent(updatedStudent)
            if (_currentStudent.value?.mobileNumber == updatedStudent.mobileNumber) {
                _currentStudent.value = updatedStudent
            }
            if (_selectedStudentForAdmin.value?.mobileNumber == updatedStudent.mobileNumber) {
                _selectedStudentForAdmin.value = updatedStudent
            }
        }
    }

    // ==========================================
    // Appreciation Certificates Actions
    // ==========================================
    fun issueCertificate(certificate: AppreciationCertificate) {
        viewModelScope.launch {
            repository.saveCertificate(certificate)
        }
    }

    fun deleteCertificate(certificate: AppreciationCertificate) {
        viewModelScope.launch {
            repository.deleteCertificate(certificate)
        }
    }

    // ==========================================
    // Student Marksheet Builder & Publish Actions
    // ==========================================
    fun saveStudentMarksheet(
        student: Student,
        examName: String,
        academicSession: String,
        subjects: List<SubjectMarkEntry>,
        remarks: String,
        publishImmediately: Boolean
    ) {
        val (pct, division, status) = StudentMarksheet.computeDivisionAndStatus(subjects)
        val totalObt = subjects.sumOf { it.totalObtained }
        val totalMax = subjects.sumOf { it.maxMarks }
        val todayStr = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())
        val code = "UMVG-MS-${academicSession.takeLast(4)}-${student.rollNumber.padStart(2, '0')}-${(System.currentTimeMillis() % 900 + 100)}"

        val marksheet = StudentMarksheet(
            marksheetCode = code,
            studentMobile = student.mobileNumber,
            studentName = student.fullName,
            fatherName = student.fatherName,
            motherName = student.motherName,
            studentClass = student.studentClass,
            stream = student.stream,
            section = student.section,
            rollNumber = student.rollNumber,
            dob = student.dob,
            examName = examName.trim().ifBlank { "वार्षिक परीक्षा 2026 (Annual Exam)" },
            academicSession = academicSession.trim().ifBlank { "2025-2026" },
            subjectsSerialized = StudentMarksheet.serializeSubjects(subjects),
            totalObtained = totalObt,
            totalMaxMarks = totalMax,
            percentage = pct,
            division = division,
            resultStatus = status,
            remarks = remarks.trim().ifBlank { "उज्ज्वल भविष्य की शुभकामनाएं!" },
            isPublished = publishImmediately,
            publishedDate = if (publishImmediately) todayStr else ""
        )

        viewModelScope.launch {
            repository.saveMarksheet(marksheet)
        }
    }

    fun toggleMarksheetPublish(marksheet: StudentMarksheet) {
        val todayStr = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())
        val newPublished = !marksheet.isPublished
        viewModelScope.launch {
            repository.updateMarksheet(
                marksheet.copy(
                    isPublished = newPublished,
                    publishedDate = if (newPublished) todayStr else marksheet.publishedDate
                )
            )
        }
    }

    fun deleteMarksheet(marksheet: StudentMarksheet) {
        viewModelScope.launch {
            repository.deleteMarksheet(marksheet)
        }
    }

    // ==========================================
    // Admin Notice Board Publish & Delete Actions
    // ==========================================
    fun createOrPublishNotice(
        title: String,
        category: String,
        description: String,
        dateLabel: String,
        isImportant: Boolean,
        isPublished: Boolean
    ) {
        if (title.isBlank() || description.isBlank()) return
        val todayDisplay = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            .format(java.util.Date())
        val notice = SchoolNotice(
            title = title.trim(),
            category = category,
            date = dateLabel.trim().ifBlank { todayDisplay },
            description = description.trim(),
            isImportant = isImportant,
            isPublished = isPublished,
            timestamp = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveNotice(notice)
        }
    }

    fun toggleNoticePublish(notice: SchoolNotice) {
        viewModelScope.launch {
            repository.updateNotice(notice.copy(isPublished = !notice.isPublished))
        }
    }

    fun deleteNotice(notice: SchoolNotice) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
        }
    }

    // ==========================================
    // Admin Attendance, Leaves, MCQ & Feature Control Actions
    // ==========================================
    fun markStudentAttendanceByAdmin(studentMobile: String, status: String) {
        viewModelScope.launch {
            repository.markStudentAttendanceByAdmin(studentMobile, status)
        }
    }

    fun deleteAttendanceRecord(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.deleteAttendanceRecord(record)
        }
    }

    fun updateLeaveStatus(leave: LeaveApplication, newStatus: String) {
        viewModelScope.launch {
            repository.updateLeaveStatus(leave, newStatus)
        }
    }

    fun deleteLeave(leave: LeaveApplication) {
        viewModelScope.launch {
            repository.deleteLeave(leave)
        }
    }

    fun deleteMcqResult(result: McqTestResult) {
        viewModelScope.launch {
            repository.deleteMcqResult(result)
        }
    }

    fun updateControlSettings(transform: (AppControlSettings) -> AppControlSettings) {
        val updated = transform(controlSettings.value)
        viewModelScope.launch {
            repository.updateControlSettings(updated)
        }
    }

    fun logout() {
        _currentStudent.value = null
        _currentTeacher.value = null
        _selectedStudentForAdmin.value = null
        _selectedStaffForIdCard.value = null
        _currentUserRole.value = null
        _currentScreen.value = AppScreen.LOGIN
        _loginError.value = null
    }

    private fun loadStudentData(mobile: String) {
        viewModelScope.launch {
            repository.getAttendance(mobile).collect { records ->
                _attendanceList.value = records
            }
        }
        viewModelScope.launch {
            repository.getLeaves(mobile).collect { leaves ->
                _leaveList.value = leaves
            }
        }
        viewModelScope.launch {
            repository.getMcqResults(mobile).collect { results ->
                _mcqResultsList.value = results
            }
        }
    }

    fun markTodayAttendance(status: String = "उपस्थित (Present)", onResult: (Boolean) -> Unit) {
        val targetStudent = _currentStudent.value ?: _selectedStudentForAdmin.value ?: return
        if (_currentUserRole.value != UserRole.ADMIN) {
            if (!controlSettings.value.allowStudentSelfAttendance) {
                onResult(false)
                return
            }
            viewModelScope.launch {
                val success = repository.markAttendance(targetStudent.mobileNumber, status)
                onResult(success)
            }
        } else {
            viewModelScope.launch {
                repository.markStudentAttendanceByAdmin(targetStudent.mobileNumber, status)
                onResult(true)
            }
        }
    }

    fun submitLeaveApplication(
        fromDate: String,
        toDate: String,
        reason: String,
        onSuccess: () -> Unit
    ) {
        val student = _currentStudent.value ?: return
        if (_currentUserRole.value != UserRole.ADMIN && !controlSettings.value.allowLeaveApplication) {
            return
        }
        if (reason.isBlank() || fromDate.isBlank() || toDate.isBlank()) return

        val app = LeaveApplication(
            studentMobile = student.mobileNumber,
            studentName = student.fullName,
            studentClass = student.studentClass,
            fromDate = fromDate.trim(),
            toDate = toDate.trim(),
            reason = reason.trim(),
            status = "लंबित (Pending)"
        )
        viewModelScope.launch {
            repository.applyLeave(app)
            onSuccess()
        }
    }

    fun clearRegistrationStatus() {
        _registrationMessage.value = null
        _isRegisterSuccess.value = false
        _teacherRegMessage.value = null
        _isTeacherRegSuccess.value = false
    }

    // ==========================================
    // MCQ Actions with Subject Lockdown for Teachers
    // ==========================================
    fun selectMcqClass(className: String) {
        _selectedMcqClass.value = className
        if (_currentUserRole.value != UserRole.TEACHER) {
            _selectedMcqSubject.value = null
        }
        _selectedMcqPaper.value = null
    }

    fun selectMcqSubject(subject: BsebSubject) {
        // Teacher lock enforcement
        val role = _currentUserRole.value
        val teacher = _currentTeacher.value
        if (role == UserRole.TEACHER && teacher != null) {
            if (subject.id != teacher.assignedSubjectId) {
                _subjectLockedAlert.value = "यह विषय लॉक 🔒 है! आप केवल अपने नियुक्त विषय '${teacher.assignedSubjectName}' का ही अध्ययन एवं प्रश्न पत्र देख सकते हैं।"
                return
            }
        }
        _subjectLockedAlert.value = null
        _selectedMcqSubject.value = subject
        _selectedMcqPaper.value = null
    }

    fun clearSubjectLockedAlert() {
        _subjectLockedAlert.value = null
    }

    fun startMcqTest(paper: BsebYearPaper) {
        _selectedMcqPaper.value = paper
        _activeAnswers.value = emptyMap()
        _currentScreen.value = AppScreen.MCQ_TEST_ACTIVE
    }

    fun selectAnswer(questionIndex: Int, option: String) {
        val current = _activeAnswers.value.toMutableMap()
        current[questionIndex] = option
        _activeAnswers.value = current
    }

    fun submitTest() {
        val paper = _selectedMcqPaper.value ?: return
        val student = _currentStudent.value
        val teacher = _currentTeacher.value
        val subject = _selectedMcqSubject.value
        val answers = _activeAnswers.value

        var correctCount = 0
        paper.questions.forEachIndexed { index, q ->
            val chosen = answers[index]
            if (chosen == q.correctOption) {
                correctCount++
            }
        }
        val total = paper.questions.size
        val wrongCount = total - correctCount
        val percentage = if (total > 0) ((correctCount.toFloat() / total.toFloat()) * 100).toInt() else 0

        val participantMobile = student?.mobileNumber ?: teacher?.mobileNumber ?: "8948165666"
        val participantName = student?.fullName ?: teacher?.fullName ?: "प्रशासक (Admin)"

        val result = McqTestResult(
            studentMobile = participantMobile,
            studentName = participantName,
            studentClass = _selectedMcqClass.value,
            subjectName = subject?.nameHindi ?: "सामान्य",
            year = paper.year,
            totalQuestions = total,
            correctCount = correctCount,
            wrongCount = wrongCount,
            scorePercentage = percentage
        )

        _lastTestResult.value = result
        viewModelScope.launch {
            repository.saveMcqResult(result)
        }
        _currentScreen.value = AppScreen.MCQ_RESULT
    }

    fun retakeCurrentTest() {
        _activeAnswers.value = emptyMap()
        _currentScreen.value = AppScreen.MCQ_TEST_ACTIVE
    }
}
