package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AppreciationCertificateScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.IdCardScreen
import com.example.ui.screens.LeaveApplicationScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MarksheetScreen
import com.example.ui.screens.McqPortalScreen
import com.example.ui.screens.McqResultScreen
import com.example.ui.screens.McqTestScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SchoolInfoScreen
import com.example.ui.screens.StaffIdCardScreen
import com.example.ui.screens.StudentRosterScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TeacherRegisterScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.SchoolViewModel
import com.example.viewmodel.UserRole

class MainActivity : ComponentActivity() {

    private val viewModel: SchoolViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SchoolApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun SchoolApp(viewModel: SchoolViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val currentStudent by viewModel.currentStudent.collectAsStateWithLifecycle()
    val currentTeacher by viewModel.currentTeacher.collectAsStateWithLifecycle()
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()

    // Student Reg
    val registrationMessage by viewModel.registrationMessage.collectAsStateWithLifecycle()
    val isRegisterSuccess by viewModel.isRegisterSuccess.collectAsStateWithLifecycle()
    val lastRegisteredMobile by viewModel.lastRegisteredMobile.collectAsStateWithLifecycle()
    val lastRegisteredStudent by viewModel.lastRegisteredStudent.collectAsStateWithLifecycle()

    // Teacher Reg
    val teacherRegMessage by viewModel.teacherRegMessage.collectAsStateWithLifecycle()
    val isTeacherRegSuccess by viewModel.isTeacherRegSuccess.collectAsStateWithLifecycle()

    // Data lists
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allTeachers by viewModel.allTeachers.collectAsStateWithLifecycle()
    val allCertificates by viewModel.allCertificates.collectAsStateWithLifecycle()
    val allMarksheets by viewModel.allMarksheets.collectAsStateWithLifecycle()
    val publishedMarksheets by viewModel.publishedMarksheets.collectAsStateWithLifecycle()
    val attendanceList by viewModel.attendanceList.collectAsStateWithLifecycle()
    val leaveList by viewModel.leaveList.collectAsStateWithLifecycle()
    val allNotices by viewModel.allNotices.collectAsStateWithLifecycle()
    val publishedNotices by viewModel.publishedNotices.collectAsStateWithLifecycle()
    val allAttendance by viewModel.allAttendance.collectAsStateWithLifecycle()
    val allLeaves by viewModel.allLeaves.collectAsStateWithLifecycle()
    val allMcqResults by viewModel.allMcqResults.collectAsStateWithLifecycle()
    val controlSettings by viewModel.controlSettings.collectAsStateWithLifecycle()

    // MCQ States
    val selectedMcqClass by viewModel.selectedMcqClass.collectAsStateWithLifecycle()
    val selectedMcqSubject by viewModel.selectedMcqSubject.collectAsStateWithLifecycle()
    val selectedMcqPaper by viewModel.selectedMcqPaper.collectAsStateWithLifecycle()
    val activeAnswers by viewModel.activeAnswers.collectAsStateWithLifecycle()
    val lastTestResult by viewModel.lastTestResult.collectAsStateWithLifecycle()
    val mcqResultsList by viewModel.mcqResultsList.collectAsStateWithLifecycle()
    val subjectLockedAlert by viewModel.subjectLockedAlert.collectAsStateWithLifecycle()
    val selectedStaffForIdCard by viewModel.selectedStaffForIdCard.collectAsStateWithLifecycle()
    val selectedStudentForAdmin by viewModel.selectedStudentForAdmin.collectAsStateWithLifecycle()

    fun getHomeDestination(): AppScreen {
        return when (currentUserRole) {
            UserRole.ADMIN -> AppScreen.ADMIN_DASHBOARD
            UserRole.TEACHER -> AppScreen.TEACHER_DASHBOARD
            UserRole.STUDENT -> AppScreen.DASHBOARD
            null -> AppScreen.LOGIN
        }
    }

    when (currentScreen) {
        AppScreen.LOGIN -> {
            LoginScreen(
                loginError = loginError,
                lastRegisteredMobile = lastRegisteredMobile,
                publishedNotices = publishedNotices,
                controlSettings = controlSettings,
                onLoginClick = { username, password ->
                    viewModel.login(username, password)
                },
                onNavigateToRegister = {
                    viewModel.clearRegistrationStatus()
                    viewModel.navigateTo(AppScreen.REGISTER)
                },
                onNavigateToTeacherRegister = {
                    viewModel.clearRegistrationStatus()
                    viewModel.navigateTo(AppScreen.TEACHER_REGISTER)
                },
                onQuickDemoLogin = { demoMobile ->
                    viewModel.quickDemoLogin(demoMobile)
                },
                onOpenRoster = {
                    viewModel.navigateTo(AppScreen.STUDENT_ROSTER)
                },
                onOpenSchoolInfo = {
                    viewModel.navigateTo(AppScreen.SCHOOL_INFO)
                },
                onOpenPublicResults = {
                    viewModel.navigateTo(AppScreen.MARKSHEETS)
                },
                onOpenNotices = {
                    viewModel.navigateTo(AppScreen.NOTICES)
                }
            )
        }

        AppScreen.REGISTER -> {
            BackHandler {
                viewModel.clearRegistrationStatus()
                viewModel.navigateTo(getHomeDestination())
            }
            RegisterScreen(
                registrationMessage = registrationMessage,
                isRegisterSuccess = isRegisterSuccess,
                lastRegisteredMobile = lastRegisteredMobile,
                lastRegisteredStudent = lastRegisteredStudent,
                onRegisterSubmit = { fullName, fatherName, motherName, studentClass, stream, section,
                                     rollNumber, gender, dob, mobileNumber, villageAddress, category,
                                     bloodGroup, aadharNumber, academicSession, admissionType,
                                     religion, nationality, isDifferentlyAbled, identificationMark,
                                     apaaRId, previousSchoolName, previousClassPassed, tcNumber,
                                     tcDate, bankAccountNo, bankIfscCode, photoUriString ->
                    viewModel.registerStudent(
                        fullName = fullName,
                        fatherName = fatherName,
                        motherName = motherName,
                        studentClass = studentClass,
                        stream = stream,
                        section = section,
                        rollNumber = rollNumber,
                        gender = gender,
                        dob = dob,
                        mobileNumber = mobileNumber,
                        villageAddress = villageAddress,
                        category = category,
                        bloodGroup = bloodGroup,
                        aadharNumber = aadharNumber,
                        academicSession = academicSession,
                        admissionType = admissionType,
                        religion = religion,
                        nationality = nationality,
                        isDifferentlyAbled = isDifferentlyAbled,
                        identificationMark = identificationMark,
                        apaaRId = apaaRId,
                        previousSchoolName = previousSchoolName,
                        previousClassPassed = previousClassPassed,
                        tcNumber = tcNumber,
                        tcDate = tcDate,
                        bankAccountNo = bankAccountNo,
                        bankIfscCode = bankIfscCode,
                        photoUriString = photoUriString
                    )
                },
                onNavigateToLogin = { _ ->
                    viewModel.clearRegistrationStatus()
                    viewModel.navigateTo(getHomeDestination())
                },
                onDirectLogin = { mobile ->
                    viewModel.clearRegistrationStatus()
                    viewModel.login(mobile, mobile)
                }
            )
        }

        AppScreen.TEACHER_REGISTER -> {
            BackHandler {
                viewModel.clearRegistrationStatus()
                viewModel.navigateTo(getHomeDestination())
            }
            TeacherRegisterScreen(
                teacherRegMessage = teacherRegMessage,
                isTeacherRegSuccess = isTeacherRegSuccess,
                lastRegisteredMobile = lastRegisteredMobile,
                onRegisterSubmit = { fullName, mobileNumber, assignedSubject, assignedClasses, qualification, employeeCode ->
                    viewModel.registerTeacher(
                        fullName = fullName,
                        mobileNumber = mobileNumber,
                        assignedSubject = assignedSubject,
                        assignedClasses = assignedClasses,
                        qualification = qualification,
                        employeeCode = employeeCode
                    )
                },
                onNavigateToLogin = {
                    viewModel.clearRegistrationStatus()
                    viewModel.navigateTo(getHomeDestination())
                },
                onDirectLogin = { mobile ->
                    viewModel.clearRegistrationStatus()
                    viewModel.login(mobile, mobile)
                }
            )
        }

        AppScreen.TEACHER_DASHBOARD -> {
            val teacher = currentTeacher
            if (teacher != null) {
                TeacherDashboardScreen(
                    teacher = teacher,
                    allStudents = allStudents,
                    testResults = mcqResultsList,
                    notices = publishedNotices,
                    onNavigate = { screen -> viewModel.navigateTo(screen) },
                    onOpenStaffIdCard = { viewModel.openStaffIdCard(teacher) },
                    onLogout = { viewModel.logout() }
                )
            } else {
                viewModel.navigateTo(AppScreen.LOGIN)
            }
        }

        AppScreen.ADMIN_DASHBOARD -> {
            AdminDashboardScreen(
                students = allStudents,
                teachers = allTeachers,
                notices = allNotices,
                marksheets = allMarksheets,
                certificates = allCertificates,
                allAttendance = allAttendance,
                allLeaves = allLeaves,
                allMcqResults = allMcqResults,
                controlSettings = controlSettings,
                onNavigate = { screen -> viewModel.navigateTo(screen) },
                onOpenStaffIdCard = { teacher -> viewModel.openStaffIdCard(teacher) },
                onOpenStudentIdCard = { stu -> viewModel.openStudentIdCardByAdmin(stu) },
                onOpenStudentProfile = { stu -> viewModel.openStudentProfileByAdmin(stu) },
                onOpenStudentAttendance = { stu -> viewModel.openStudentAttendanceByAdmin(stu) },
                onUpdateTeacher = { tch -> viewModel.updateTeacherByAdmin(tch) },
                onDeleteTeacher = { tch -> viewModel.deleteTeacher(tch) },
                onDeleteStudent = { stu -> viewModel.deleteStudent(stu) },
                onCreateNotice = { title, cat, desc, dateLbl, imp, pub ->
                    viewModel.createOrPublishNotice(title, cat, desc, dateLbl, imp, pub)
                },
                onToggleNoticePublish = { notice -> viewModel.toggleNoticePublish(notice) },
                onDeleteNotice = { notice -> viewModel.deleteNotice(notice) },
                onMarkStudentAttendance = { mobile, status ->
                    viewModel.markStudentAttendanceByAdmin(mobile, status)
                },
                onDeleteAttendanceRecord = { rec -> viewModel.deleteAttendanceRecord(rec) },
                onUpdateLeaveStatus = { leave, newStatus ->
                    viewModel.updateLeaveStatus(leave, newStatus)
                },
                onDeleteLeave = { leave -> viewModel.deleteLeave(leave) },
                onToggleMarksheetPublish = { ms -> viewModel.toggleMarksheetPublish(ms) },
                onDeleteMarksheet = { ms -> viewModel.deleteMarksheet(ms) },
                onDeleteCertificate = { cert -> viewModel.deleteCertificate(cert) },
                onDeleteMcqResult = { res -> viewModel.deleteMcqResult(res) },
                onUpdateControlSettings = { transform -> viewModel.updateControlSettings(transform) },
                onLogout = { viewModel.logout() }
            )
        }

        AppScreen.DASHBOARD -> {
            val student = currentStudent
            if (student != null) {
                DashboardScreen(
                    student = student,
                    attendanceList = attendanceList,
                    notices = publishedNotices,
                    controlSettings = controlSettings,
                    onNavigate = { screen -> viewModel.navigateTo(screen) },
                    onMarkAttendance = { onResult ->
                        viewModel.markTodayAttendance(onResult = onResult)
                    },
                    onLogout = { viewModel.logout() }
                )
            } else {
                viewModel.navigateTo(getHomeDestination())
            }
        }

        AppScreen.ID_CARD -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            val student = currentStudent ?: selectedStudentForAdmin
            if (student != null) {
                IdCardScreen(
                    student = student,
                    allowDownload = currentUserRole == UserRole.ADMIN || controlSettings.allowStudentIdCardDownload,
                    onBack = { viewModel.navigateTo(getHomeDestination()) }
                )
            } else {
                viewModel.navigateTo(getHomeDestination())
            }
        }

        AppScreen.STAFF_ID_CARD -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            StaffIdCardScreen(
                currentTeacher = currentTeacher,
                allTeachers = allTeachers,
                initialSelectedTeacher = selectedStaffForIdCard,
                isAdminMode = currentUserRole == UserRole.ADMIN,
                onBack = { viewModel.navigateTo(getHomeDestination()) }
            )
        }

        AppScreen.PROFILE -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            val student = currentStudent ?: selectedStudentForAdmin
            if (student != null) {
                ProfileScreen(
                    student = student,
                    onSaveProfile = { updated -> viewModel.updateStudentProfile(updated) },
                    onBack = { viewModel.navigateTo(getHomeDestination()) }
                )
            } else {
                viewModel.navigateTo(getHomeDestination())
            }
        }

        AppScreen.NOTICES -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            NoticesScreen(
                notices = if (currentUserRole == UserRole.ADMIN) allNotices else publishedNotices,
                isAdmin = currentUserRole == UserRole.ADMIN,
                onCreateNotice = { title, cat, desc, dateLbl, imp, pub ->
                    viewModel.createOrPublishNotice(title, cat, desc, dateLbl, imp, pub)
                },
                onTogglePublish = { notice -> viewModel.toggleNoticePublish(notice) },
                onDeleteNotice = { notice -> viewModel.deleteNotice(notice) },
                onBack = {
                    viewModel.navigateTo(getHomeDestination())
                }
            )
        }

        AppScreen.TIMETABLE -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            TimetableScreen(
                currentClass = currentStudent?.studentClass ?: "कक्षा 10",
                onBack = {
                    viewModel.navigateTo(getHomeDestination())
                }
            )
        }

        AppScreen.ATTENDANCE -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            val student = currentStudent ?: selectedStudentForAdmin
            if (student != null) {
                AttendanceScreen(
                    student = student,
                    attendanceList = attendanceList,
                    onMarkAttendance = { onResult ->
                        viewModel.markTodayAttendance(onResult = onResult)
                    },
                    onBack = { viewModel.navigateTo(getHomeDestination()) }
                )
            } else {
                viewModel.navigateTo(getHomeDestination())
            }
        }

        AppScreen.LEAVE_APPLY -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            val student = currentStudent
            if (student != null) {
                LeaveApplicationScreen(
                    student = student,
                    leaveList = leaveList,
                    onSubmitLeave = { fromDate, toDate, reason, onSuccess ->
                        viewModel.submitLeaveApplication(fromDate, toDate, reason, onSuccess)
                    },
                    onBack = { viewModel.navigateTo(getHomeDestination()) }
                )
            } else {
                viewModel.navigateTo(getHomeDestination())
            }
        }

        AppScreen.STUDENT_ROSTER -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            StudentRosterScreen(
                students = allStudents,
                onBack = {
                    viewModel.navigateTo(getHomeDestination())
                }
            )
        }

        AppScreen.SCHOOL_INFO -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            SchoolInfoScreen(
                onBack = {
                    viewModel.navigateTo(getHomeDestination())
                }
            )
        }

        AppScreen.APPRECIATION_CERTIFICATES -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            AppreciationCertificateScreen(
                certificates = allCertificates,
                students = allStudents,
                teachers = allTeachers,
                currentUserRole = currentUserRole,
                currentUserMobile = currentStudent?.mobileNumber ?: currentTeacher?.mobileNumber,
                onIssueCertificate = { cert -> viewModel.issueCertificate(cert) },
                onDeleteCertificate = { cert -> viewModel.deleteCertificate(cert) },
                onBack = { viewModel.navigateTo(getHomeDestination()) }
            )
        }

        AppScreen.MARKSHEETS -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            MarksheetScreen(
                allMarksheets = allMarksheets,
                publishedMarksheets = publishedMarksheets,
                students = allStudents,
                currentUserRole = currentUserRole,
                currentStudentMobile = currentStudent?.mobileNumber,
                onCreateMarksheet = { stu, exam, session, subjects, remarks, pub ->
                    viewModel.saveStudentMarksheet(stu, exam, session, subjects, remarks, pub)
                },
                onTogglePublish = { ms -> viewModel.toggleMarksheetPublish(ms) },
                onDeleteMarksheet = { ms -> viewModel.deleteMarksheet(ms) },
                onBack = { viewModel.navigateTo(getHomeDestination()) }
            )
        }

        AppScreen.MCQ_PORTAL -> {
            BackHandler {
                viewModel.navigateTo(getHomeDestination())
            }
            McqPortalScreen(
                selectedClass = selectedMcqClass,
                selectedSubject = selectedMcqSubject,
                testResults = mcqResultsList,
                currentUserRole = currentUserRole,
                currentTeacher = currentTeacher,
                subjectLockedAlert = subjectLockedAlert,
                onDismissLockedAlert = { viewModel.clearSubjectLockedAlert() },
                onSelectClass = { viewModel.selectMcqClass(it) },
                onSelectSubject = { viewModel.selectMcqSubject(it) },
                onStartTest = { viewModel.startMcqTest(it) },
                onBack = {
                    viewModel.navigateTo(getHomeDestination())
                }
            )
        }

        AppScreen.MCQ_TEST_ACTIVE -> {
            BackHandler {
                viewModel.navigateTo(AppScreen.MCQ_PORTAL)
            }
            McqTestScreen(
                studentClass = selectedMcqClass,
                subject = selectedMcqSubject,
                paper = selectedMcqPaper,
                answers = activeAnswers,
                onSelectAnswer = { qIdx, opt -> viewModel.selectAnswer(qIdx, opt) },
                onSubmit = { viewModel.submitTest() },
                onCancel = { viewModel.navigateTo(AppScreen.MCQ_PORTAL) }
            )
        }

        AppScreen.MCQ_RESULT -> {
            BackHandler {
                viewModel.navigateTo(AppScreen.MCQ_PORTAL)
            }
            McqResultScreen(
                result = lastTestResult,
                paper = selectedMcqPaper,
                userAnswers = activeAnswers,
                onRetake = { viewModel.retakeCurrentTest() },
                onBackToPortal = { viewModel.navigateTo(AppScreen.MCQ_PORTAL) },
                onGoToDashboard = { viewModel.navigateTo(getHomeDestination()) }
            )
        }
    }
}
