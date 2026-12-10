package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppControlSettings
import com.example.data.model.AppreciationCertificate
import com.example.data.model.AttendanceRecord
import com.example.data.model.LeaveApplication
import com.example.data.model.McqTestResult
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.StudentMarksheet
import com.example.data.model.Teacher
import com.example.ui.components.AutoScrollingNoticeBoard
import com.example.ui.components.InstallShareAppDialog
import com.example.ui.theme.SchoolNavyPrimary
import com.example.util.AdmissionFormExportHelper
import com.example.viewmodel.AppScreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    students: List<Student>,
    teachers: List<Teacher>,
    notices: List<SchoolNotice>,
    marksheets: List<StudentMarksheet>,
    certificates: List<AppreciationCertificate>,
    allAttendance: List<AttendanceRecord>,
    allLeaves: List<LeaveApplication>,
    allMcqResults: List<McqTestResult>,
    controlSettings: AppControlSettings,
    onNavigate: (AppScreen) -> Unit,
    onOpenStaffIdCard: (Teacher?) -> Unit,
    onOpenStudentIdCard: (Student) -> Unit,
    onOpenStudentProfile: (Student) -> Unit,
    onOpenStudentAttendance: (Student) -> Unit,
    onUpdateTeacher: (Teacher) -> Unit,
    onDeleteTeacher: (Teacher) -> Unit,
    onDeleteStudent: (Student) -> Unit,
    onCreateNotice: (
        title: String,
        category: String,
        description: String,
        dateLabel: String,
        isImportant: Boolean,
        isPublished: Boolean
    ) -> Unit,
    onToggleNoticePublish: (SchoolNotice) -> Unit,
    onDeleteNotice: (SchoolNotice) -> Unit,
    onMarkStudentAttendance: (studentMobile: String, status: String) -> Unit,
    onDeleteAttendanceRecord: (AttendanceRecord) -> Unit,
    onUpdateLeaveStatus: (LeaveApplication, String) -> Unit,
    onDeleteLeave: (LeaveApplication) -> Unit,
    onToggleMarksheetPublish: (StudentMarksheet) -> Unit,
    onDeleteMarksheet: (StudentMarksheet) -> Unit,
    onDeleteCertificate: (AppreciationCertificate) -> Unit,
    onDeleteMcqResult: (McqTestResult) -> Unit,
    onUpdateControlSettings: ((AppControlSettings) -> AppControlSettings) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedAdminTab by remember { mutableIntStateOf(0) }
    var studentSearchQuery by remember { mutableStateOf("") }

    val pendingLeavesCount = remember(allLeaves) {
        allLeaves.count { it.status.contains("लंबित") || it.status.contains("Pending") }
    }
    val publishedMarksheetsCount = remember(marksheets) { marksheets.count { it.isPublished } }

    val tabs = listOf(
        "नियंत्रण केंद्र",
        "शिक्षक (${teachers.size})",
        "विद्यार्थी (${students.size})",
        "उपस्थिति/अवकाश",
        "सूचना पट्ट (${notices.size})",
        "अंक-पत्र/सम्मान",
        "MCQ व टेस्ट"
    )

    var teacherToEdit by remember { mutableStateOf<Teacher?>(null) }
    var teacherToDelete by remember { mutableStateOf<Teacher?>(null) }
    var studentToDelete by remember { mutableStateOf<Student?>(null) }
    var noticeToDelete by remember { mutableStateOf<SchoolNotice?>(null) }
    var showPublishNoticeDialog by remember { mutableStateOf(false) }
    var showInstallAppDialog by remember { mutableStateOf(false) }

    if (showInstallAppDialog) {
        InstallShareAppDialog(onDismiss = { showInstallAppDialog = false })
    }

    val filteredStudents = remember(students, studentSearchQuery) {
        val q = studentSearchQuery.trim().lowercase()
        if (q.isEmpty()) students
        else students.filter {
            it.fullName.lowercase().contains(q) ||
                it.mobileNumber.contains(q) ||
                it.rollNumber.contains(q) ||
                it.studentClass.lowercase().contains(q)
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("प्रशासक लॉगआउट") },
            text = { Text("क्या आप एडमिन पोर्टल से बाहर निकलना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("लॉगआउट")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    teacherToEdit?.let { tch ->
        EditTeacherDialog(
            teacher = tch,
            onDismiss = { teacherToEdit = null },
            onSave = { updated ->
                onUpdateTeacher(updated)
                teacherToEdit = null
                Toast.makeText(context, "शिक्षक विवरण अपडेट हो गया", Toast.LENGTH_SHORT).show()
            }
        )
    }

    teacherToDelete?.let { tch ->
        AlertDialog(
            onDismissRequest = { teacherToDelete = null },
            title = { Text("शिक्षक हटाएं?") },
            text = { Text("क्या आप शिक्षक '${tch.fullName}' (${tch.assignedSubjectName}) को हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTeacher(tch)
                        teacherToDelete = null
                        Toast.makeText(context, "शिक्षक हटा दिए गए", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { teacherToDelete = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    studentToDelete?.let { stu ->
        AlertDialog(
            onDismissRequest = { studentToDelete = null },
            title = { Text("विद्यार्थी हटाएं?") },
            text = { Text("क्या आप छात्र '${stu.fullName}' (${stu.studentClass}) का रिकॉर्ड हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStudent(stu)
                        studentToDelete = null
                        Toast.makeText(context, "विद्यार्थी हटा दिए गए", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToDelete = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    noticeToDelete?.let { n ->
        AlertDialog(
            onDismissRequest = { noticeToDelete = null },
            title = { Text("सूचना हटाएं?") },
            text = { Text("क्या आप सूचना '${n.title}' को नोटिस बोर्ड से हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNotice(n)
                        noticeToDelete = null
                        Toast.makeText(context, "सूचना हटा दी गई", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { noticeToDelete = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    if (showPublishNoticeDialog) {
        PublishNoticeDialog(
            onDismiss = { showPublishNoticeDialog = false },
            onPublish = { title, cat, desc, dateLbl, imp, pub ->
                onCreateNotice(title, cat, desc, dateLbl, imp, pub)
                showPublishNoticeDialog = false
                Toast.makeText(
                    context,
                    if (pub) "नई सूचना पब्लिक बोर्ड पर प्रकाशित हो गई!" else "सूचना ड्राफ्ट के रूप में सुरक्षित हुई",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "प्रशासक पोर्टल (Admin Portal)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "सुपर एडमिन • सभी कार्यों का पूर्ण नियंत्रण",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showInstallAppDialog = true },
                        modifier = Modifier.testTag("admin_install_share_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.InstallMobile,
                            contentDescription = "ऐप इंस्टॉल एवं शेयर करें",
                            tint = SchoolNavyPrimary
                        )
                    }
                    IconButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "लॉगआउट",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("admin_dashboard_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Admin Overview Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "उच्च माध्यमिक विद्यालय, गंगौली",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFDC2626))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "SUPER ADMIN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            AdminStat(title = "छात्र", count = "${students.size}")
                            AdminStat(title = "शिक्षक", count = "${teachers.size}")
                            AdminStat(title = "सूचना", count = "${notices.size}")
                            AdminStat(title = "रिजल्ट", count = "$publishedMarksheetsCount/${marksheets.size}")
                        }
                    }
                }
            }

            // Full Control Tabs
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedAdminTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    edgePadding = 4.dp,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedAdminTab == index,
                            onClick = { selectedAdminTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedAdminTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("admin_tab_$index")
                        )
                    }
                }
            }

            when (selectedAdminTab) {
                // Tab 0: All-in-One Control Hub & Feature Locks
                0 -> adminControlHubItems(
                    studentsCount = students.size,
                    teachersCount = teachers.size,
                    noticesCount = notices.size,
                    marksheetsCount = marksheets.size,
                    publishedMarksheetsCount = publishedMarksheetsCount,
                    certificatesCount = certificates.size,
                    pendingLeavesCount = pendingLeavesCount,
                    mcqResultsCount = allMcqResults.size,
                    settings = controlSettings,
                    onUpdateSettings = onUpdateControlSettings,
                    onSelectTab = { selectedAdminTab = it },
                    onNavigate = onNavigate,
                    onOpenStaffIdCard = { onOpenStaffIdCard(teachers.firstOrNull()) },
                    onOpenPublishNotice = { showPublishNoticeDialog = true }
                )

                // Tab 1: Teachers & Staff (Add, Edit/Reassign, Staff ID Card, Delete)
                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "पंजीकृत शिक्षक सूची (${teachers.size}):",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Button(
                                onClick = { onNavigate(AppScreen.TEACHER_REGISTER) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("admin_add_teacher_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("नया शिक्षक जोड़ें")
                            }
                        }
                    }

                    if (teachers.isEmpty()) {
                        item {
                            Text("कोई शिक्षक पंजीकृत नहीं है।", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(teachers, key = { "tch_${it.mobileNumber}" }) { tch ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tch.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(
                                            text = "आवंटित विषय: ${tch.assignedSubjectName}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                        Text(
                                            text = "${tch.assignedClasses} • मोबाइल: ${tch.mobileNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { teacherToEdit = tch },
                                            modifier = Modifier.testTag("edit_teacher_${tch.mobileNumber}")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "संपादित करें", tint = SchoolNavyPrimary)
                                        }
                                        IconButton(
                                            onClick = { onOpenStaffIdCard(tch) },
                                            modifier = Modifier.testTag("teacher_id_card_${tch.mobileNumber}")
                                        ) {
                                            Icon(Icons.Default.Badge, contentDescription = "स्टाफ आई-कार्ड", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(
                                            onClick = { teacherToDelete = tch },
                                            modifier = Modifier.testTag("delete_teacher_${tch.mobileNumber}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 2: Students Management (Search, Add, ID Card, Profile Edit, Attendance, Delete)
                2 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "पंजीकृत छात्र (${filteredStudents.size}/${students.size}):",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Button(
                                onClick = { onNavigate(AppScreen.REGISTER) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("admin_add_student_button")
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("नया छात्र जोड़ें")
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = studentSearchQuery,
                            onValueChange = { studentSearchQuery = it },
                            label = { Text("छात्र खोजें (नाम, मोबाइल, रोल, कक्षा)") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (studentSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { studentSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "साफ़ करें")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_student_search")
                        )
                    }

                    items(filteredStudents, key = { "stu_${it.mobileNumber}" }) { stu ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(stu.fullName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(
                                            text = "${stu.studentClass} • वर्ग '${stu.section}' • रोल: ${stu.rollNumber} • ${stu.stream}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "मोबाइल: ${stu.mobileNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { studentToDelete = stu },
                                        modifier = Modifier.testTag("delete_student_${stu.mobileNumber}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenStudentIdCard(stu) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("admin_stu_id_${stu.mobileNumber}")
                                    ) {
                                        Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ID कार्ड", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenStudentProfile(stu) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("admin_stu_profile_${stu.mobileNumber}")
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("प्रोफाइल/Edit", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenStudentAttendance(stu) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("admin_stu_att_${stu.mobileNumber}")
                                    ) {
                                        Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("उपस्थिति", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val file = AdmissionFormExportHelper.exportAdmissionFormPng(context, stu)
                                            if (file != null) {
                                                Toast.makeText(context, "आधिकारिक नामांकन प्रपत्र तैयार है", Toast.LENGTH_SHORT).show()
                                                AdmissionFormExportHelper.openAdmissionFormImage(context, file)
                                            } else {
                                                Toast.makeText(context, "प्रपत्र बनाने में त्रुटि हुई", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("admin_stu_form_${stu.mobileNumber}")
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("नामांकन प्रपत्र", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 3: Attendance Roll-Call & Leave Application Approvals
                3 -> adminAttendanceAndLeaveItems(
                    students = students,
                    allAttendance = allAttendance,
                    allLeaves = allLeaves,
                    onMarkAttendance = { mobile, status ->
                        onMarkStudentAttendance(mobile, status)
                        Toast.makeText(context, "उपस्थिति अपडेट: $status", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteAttendance = { rec ->
                        onDeleteAttendanceRecord(rec)
                        Toast.makeText(context, "उपस्थिति रिकॉर्ड हटाया गया", Toast.LENGTH_SHORT).show()
                    },
                    onUpdateLeaveStatus = { leave, newStatus ->
                        onUpdateLeaveStatus(leave, newStatus)
                        Toast.makeText(context, "अवकाश स्थिति: $newStatus", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteLeave = { leave ->
                        onDeleteLeave(leave)
                        Toast.makeText(context, "अवकाश आवेदन हटाया गया", Toast.LENGTH_SHORT).show()
                    }
                )

                // Tab 4: Live Notice Board Publish & Delete Management
                4 -> {
                    item {
                        AutoScrollingNoticeBoard(
                            notices = notices.filter { it.isPublished },
                            viewportHeight = 165.dp,
                            onViewAllClick = { onNavigate(AppScreen.NOTICES) }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "सभी सूचनाएं (${notices.size}):",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Button(
                                onClick = { showPublishNoticeDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("admin_publish_notice_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("नई सूचना प्रकाशित करें")
                            }
                        }
                    }

                    if (notices.isEmpty()) {
                        item {
                            Text(
                                text = "कोई सूचना नहीं है। ऊपर दिए बटन से नई सूचना प्रकाशित करें।",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(notices, key = { it.id }) { n ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_notice_card_${n.id}"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (n.isPublished) Icons.Default.Public else Icons.Default.PublicOff,
                                                contentDescription = null,
                                                tint = if (n.isPublished) Color(0xFF047857) else Color(0xFFB45309),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (n.isPublished) "पब्लिक है (${n.category})" else "ड्राफ्ट (${n.category})",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (n.isPublished) Color(0xFF047857) else Color(0xFFB45309)
                                            )
                                        }
                                        Text(
                                            text = n.date,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(n.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = n.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                onToggleNoticePublish(n)
                                                Toast.makeText(
                                                    context,
                                                    if (!n.isPublished) "सूचना पब्लिक कर दी गई!" else "सूचना पब्लिक बोर्ड से रोकी गई",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.testTag("admin_toggle_notice_${n.id}")
                                        ) {
                                            Text(
                                                text = if (n.isPublished) "रोकें (Draft)" else "पब्लिक करें (Publish)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        IconButton(
                                            onClick = { noticeToDelete = n },
                                            modifier = Modifier.testTag("admin_delete_notice_${n.id}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 5: Marksheets & Appreciation Certificates Control
                5 -> adminResultsAndAwardsItems(
                    marksheets = marksheets,
                    certificates = certificates,
                    onOpenMarksheetStudio = { onNavigate(AppScreen.MARKSHEETS) },
                    onOpenCertificateStudio = { onNavigate(AppScreen.APPRECIATION_CERTIFICATES) },
                    onToggleMarksheetPublish = { ms ->
                        onToggleMarksheetPublish(ms)
                        Toast.makeText(context, "अंक-पत्र स्थिति अपडेट हुई", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteMarksheet = { ms ->
                        onDeleteMarksheet(ms)
                        Toast.makeText(context, "अंक-पत्र हटाया गया", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteCertificate = { cert ->
                        onDeleteCertificate(cert)
                        Toast.makeText(context, "प्रशस्ति पत्र हटाया गया", Toast.LENGTH_SHORT).show()
                    }
                )

                // Tab 6: MCQ Portal & School-wide Test Results Control
                else -> adminMcqControlItems(
                    allMcqResults = allMcqResults,
                    onOpenMcqPortal = { onNavigate(AppScreen.MCQ_PORTAL) },
                    onDeleteMcqResult = { res ->
                        onDeleteMcqResult(res)
                        Toast.makeText(context, "टेस्ट परिणाम हटाया गया", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun AdminStat(title: String, count: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = SchoolNavyPrimary))
        Text(title, style = MaterialTheme.typography.labelSmall, color = Color.DarkGray)
    }
}
