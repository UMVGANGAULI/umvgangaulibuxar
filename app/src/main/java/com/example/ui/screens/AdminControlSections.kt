package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppControlSettings
import com.example.data.model.AppreciationCertificate
import com.example.data.model.AttendanceRecord
import com.example.data.model.LeaveApplication
import com.example.data.model.McqTestResult
import com.example.data.model.Student
import com.example.data.model.StudentMarksheet
import com.example.data.model.Teacher
import com.example.data.repository.BsebMcqDataProvider
import com.example.ui.theme.SchoolCreamOutline
import com.example.ui.theme.SchoolNavyPrimary
import com.example.viewmodel.AppScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditTeacherDialog(
    teacher: Teacher,
    onDismiss: () -> Unit,
    onSave: (Teacher) -> Unit
) {
    var fullName by remember(teacher) { mutableStateOf(teacher.fullName) }
    var assignedClasses by remember(teacher) { mutableStateOf(teacher.assignedClasses) }
    var qualification by remember(teacher) { mutableStateOf(teacher.qualification) }
    var employeeCode by remember(teacher) { mutableStateOf(teacher.employeeCode) }
    var selectedSubject by remember(teacher) {
        mutableStateOf(
            BsebMcqDataProvider.subjects.find { it.id == teacher.assignedSubjectId }
                ?: BsebMcqDataProvider.subjects.first()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "शिक्षक विवरण व विषय संपादित करें",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("शिक्षक का नाम") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_teacher_name")
                )
                OutlinedTextField(
                    value = employeeCode,
                    onValueChange = { employeeCode = it },
                    label = { Text("कर्मचारी कोड (Employee Code)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("शैक्षणिक योग्यता") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assignedClasses,
                    onValueChange = { assignedClasses = it },
                    label = { Text("आवंटित कक्षाएं") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "आवंटित विषय बदलें (Subject Assignment):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BsebMcqDataProvider.subjects.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject.id == subj.id,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj.nameHindi, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank()) {
                        onSave(
                            teacher.copy(
                                fullName = fullName.trim(),
                                assignedSubjectId = selectedSubject.id,
                                assignedSubjectName = selectedSubject.nameHindi,
                                assignedClasses = assignedClasses.trim().ifBlank { teacher.assignedClasses },
                                qualification = qualification.trim().ifBlank { teacher.qualification },
                                employeeCode = employeeCode.trim().ifBlank { teacher.employeeCode }
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_edit_teacher_button")
            ) {
                Text("सहेजें (Save)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}

fun LazyListScope.adminControlHubItems(
    studentsCount: Int,
    teachersCount: Int,
    noticesCount: Int,
    marksheetsCount: Int,
    publishedMarksheetsCount: Int,
    certificatesCount: Int,
    pendingLeavesCount: Int,
    mcqResultsCount: Int,
    settings: AppControlSettings,
    onUpdateSettings: ((AppControlSettings) -> AppControlSettings) -> Unit,
    onSelectTab: (Int) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenStaffIdCard: () -> Unit,
    onOpenPublishNotice: () -> Unit
) {
    item {
        Text(
            text = "सभी मॉड्यूल त्वरित नियंत्रण (All App Functions):",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
    }

    item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminModuleCard(
                    title = "सूचना पट्ट (Notices)",
                    subtitle = "$noticesCount सूचनाएं • पब्लिक/डिलीट",
                    icon = Icons.Default.Campaign,
                    accent = Color(0xFFD97706),
                    modifier = Modifier.weight(1f).testTag("hub_notices_card"),
                    onClick = { onSelectTab(4) }
                )
                AdminModuleCard(
                    title = "उपस्थिति व अवकाश",
                    subtitle = "$pendingLeavesCount लंबित छुट्टी आवेदन",
                    icon = Icons.Default.FactCheck,
                    accent = Color(0xFF0284C7),
                    modifier = Modifier.weight(1f).testTag("hub_attendance_leaves_card"),
                    onClick = { onSelectTab(3) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminModuleCard(
                    title = "अंक-पत्र व रिजल्ट",
                    subtitle = "$publishedMarksheetsCount/$marksheetsCount पब्लिक रिजल्ट",
                    icon = Icons.Default.Assignment,
                    accent = Color(0xFF047857),
                    modifier = Modifier.weight(1f).testTag("hub_marksheets_card"),
                    onClick = { onNavigate(AppScreen.MARKSHEETS) }
                )
                AdminModuleCard(
                    title = "प्रशस्ति पत्र स्टूडियो",
                    subtitle = "$certificatesCount सम्मान प्रमाणपत्र",
                    icon = Icons.Default.WorkspacePremium,
                    accent = Color(0xFFB45309),
                    modifier = Modifier.weight(1f).testTag("hub_certificates_card"),
                    onClick = { onNavigate(AppScreen.APPRECIATION_CERTIFICATES) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminModuleCard(
                    title = "स्टाफ आई-कार्ड स्टूडियो",
                    subtitle = "$teachersCount शिक्षक ID कार्ड",
                    icon = Icons.Default.Badge,
                    accent = SchoolNavyPrimary,
                    modifier = Modifier.weight(1f).testTag("hub_staff_id_card"),
                    onClick = onOpenStaffIdCard
                )
                AdminModuleCard(
                    title = "MCQ टेस्ट व स्कोर",
                    subtitle = "$mcqResultsCount छात्र परिणाम • अनलॉक",
                    icon = Icons.Default.Quiz,
                    accent = Color(0xFF7C3AED),
                    modifier = Modifier.weight(1f).testTag("hub_mcq_card"),
                    onClick = { onSelectTab(6) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminModuleCard(
                    title = "छात्र प्रबंधन व ID",
                    subtitle = "$studentsCount छात्र • प्रोफाइल/ID",
                    icon = Icons.Default.Groups,
                    accent = Color(0xFF0D9488),
                    modifier = Modifier.weight(1f).testTag("hub_students_card"),
                    onClick = { onSelectTab(2) }
                )
                AdminModuleCard(
                    title = "समय-सारणी व परिचय",
                    subtitle = "Timetable & School Info",
                    icon = Icons.Default.Schedule,
                    accent = Color(0xFF475569),
                    modifier = Modifier.weight(1f).testTag("hub_timetable_card"),
                    onClick = { onNavigate(AppScreen.TIMETABLE) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenPublishNotice,
                    modifier = Modifier.weight(1f).testTag("hub_quick_publish_notice"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("+ तुरंत नोटिस पब्लिक", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onNavigate(AppScreen.SCHOOL_INFO) },
                    modifier = Modifier.weight(1f).testTag("hub_school_info_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("विद्यालय परिचय", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Master Feature Access Switches
    item {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_master_switches_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, SchoolCreamOutline.copy(alpha = 0.8f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "मास्टर फीचर नियंत्रण (App Access Locks)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "यहाँ से किसी भी छात्र/शिक्षक सुविधा को चालू या बंद करें",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = SchoolCreamOutline.copy(alpha = 0.5f))

                AdminControlSwitchRow(
                    title = "छात्र स्व-पंजीकरण (Student Registration)",
                    subtitle = "नए छात्रों को लॉगिन पेज से रजिस्ट्रेशन की अनुमति",
                    checked = settings.allowStudentRegistration,
                    testTag = "switch_student_registration",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowStudentRegistration = enabled) }
                    }
                )
                AdminControlSwitchRow(
                    title = "शिक्षक स्व-पंजीकरण (Teacher Registration)",
                    subtitle = "नए शिक्षकों को स्वयं खाता बनाने की अनुमति",
                    checked = settings.allowTeacherRegistration,
                    testTag = "switch_teacher_registration",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowTeacherRegistration = enabled) }
                    }
                )
                AdminControlSwitchRow(
                    title = "छात्र स्व-उपस्थिति (Self Attendance)",
                    subtitle = "छात्र स्वयं अपनी दैनिक उपस्थिति दर्ज कर सकें",
                    checked = settings.allowStudentSelfAttendance,
                    testTag = "switch_student_attendance",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowStudentSelfAttendance = enabled) }
                    }
                )
                AdminControlSwitchRow(
                    title = "छुट्टी आवेदन (Leave Applications)",
                    subtitle = "छात्र पोर्टल से छुट्टी के लिए आवेदन भेजने की सुविधा",
                    checked = settings.allowLeaveApplication,
                    testTag = "switch_leave_application",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowLeaveApplication = enabled) }
                    }
                )
                AdminControlSwitchRow(
                    title = "बिहार बोर्ड MCQ टेस्ट पोर्टल",
                    subtitle = "छात्रों के लिए MCQ टेस्ट और पेपर डाउनलोड सुविधा",
                    checked = settings.allowMcqPortal,
                    testTag = "switch_mcq_portal",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowMcqPortal = enabled) }
                    }
                )
                AdminControlSwitchRow(
                    title = "सार्वजनिक परिणाम पोर्टल (Public Results)",
                    subtitle = "लॉगिन के बिना पब्लिक मार्कशीट देखने की अनुमति",
                    checked = settings.allowPublicResults,
                    testTag = "switch_public_results",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowPublicResults = enabled) }
                    }
                )
                AdminControlSwitchRow(
                    title = "छात्र ID कार्ड डाउनलोड/शेयर",
                    subtitle = "छात्रों को डिजिटल ID कार्ड डाउनलोड करने की अनुमति",
                    checked = settings.allowStudentIdCardDownload,
                    testTag = "switch_student_id_download",
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(allowStudentIdCardDownload = enabled) }
                    }
                )
            }
        }
    }
}

fun LazyListScope.adminAttendanceAndLeaveItems(
    students: List<Student>,
    allAttendance: List<AttendanceRecord>,
    allLeaves: List<LeaveApplication>,
    onMarkAttendance: (studentMobile: String, status: String) -> Unit,
    onDeleteAttendance: (AttendanceRecord) -> Unit,
    onUpdateLeaveStatus: (LeaveApplication, String) -> Unit,
    onDeleteLeave: (LeaveApplication) -> Unit
) {
    val todayShort = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    item {
        Text(
            text = "आज की छात्र उपस्थिति नियंत्रण ($todayShort):",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
    }

    items(students, key = { "att_${it.mobileNumber}" }) { stu ->
        val todayRec = allAttendance.firstOrNull { it.studentMobile == stu.mobileNumber && it.dateString == todayShort }
        val currentStatus = todayRec?.status ?: "अंकित नहीं"

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_attendance_student_${stu.mobileNumber}"),
            shape = RoundedCornerShape(14.dp),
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
                            text = "${stu.studentClass} • रोल: ${stu.rollNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = currentStatus,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = when {
                                currentStatus.contains("उपस्थित") -> Color(0xFF047857)
                                currentStatus.contains("अनुपस्थित") -> Color(0xFFDC2626)
                                currentStatus.contains("अवकाश") -> Color(0xFFB45309)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = currentStatus == "उपस्थित (Present)",
                        onClick = { onMarkAttendance(stu.mobileNumber, "उपस्थित (Present)") },
                        label = { Text("उपस्थित", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).testTag("mark_present_${stu.mobileNumber}")
                    )
                    FilterChip(
                        selected = currentStatus == "अनुपस्थित (Absent)",
                        onClick = { onMarkAttendance(stu.mobileNumber, "अनुपस्थित (Absent)") },
                        label = { Text("अनुपस्थित", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).testTag("mark_absent_${stu.mobileNumber}")
                    )
                    FilterChip(
                        selected = currentStatus == "अवकाश (Leave)",
                        onClick = { onMarkAttendance(stu.mobileNumber, "अवकाश (Leave)") },
                        label = { Text("अवकाश", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).testTag("mark_leave_${stu.mobileNumber}")
                    )
                }
            }
        }
    }

    item {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "सभी छुट्टी आवेदन (${allLeaves.size}):",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
    }

    if (allLeaves.isEmpty()) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "अभी कोई छुट्टी आवेदन प्राप्त नहीं हुआ है।",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        items(allLeaves, key = { "leave_${it.id}" }) { leave ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_leave_card_${leave.id}"),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${leave.studentName} (${leave.studentClass})",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${leave.fromDate} से ${leave.toDate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        leave.status.contains("स्वीकृत") && !leave.status.contains("अस्वीकृत") -> Color(0xFFD1FAE5)
                                        leave.status.contains("अस्वीकृत") -> Color(0xFFFEE2E2)
                                        else -> Color(0xFFFEF3C7)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = leave.status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    leave.status.contains("स्वीकृत") && !leave.status.contains("अस्वीकृत") -> Color(0xFF065F46)
                                    leave.status.contains("अस्वीकृत") -> Color(0xFF991B1B)
                                    else -> Color(0xFF92400E)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "कारण: ${leave.reason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onUpdateLeaveStatus(leave, "स्वीकृत (Approved)") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                            modifier = Modifier.weight(1f).testTag("approve_leave_${leave.id}"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("स्वीकृत", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { onUpdateLeaveStatus(leave, "अस्वीकृत (Rejected)") },
                            modifier = Modifier.weight(1f).testTag("reject_leave_${leave.id}"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("अस्वीकृत", fontSize = 11.sp)
                        }
                        IconButton(
                            onClick = { onDeleteLeave(leave) },
                            modifier = Modifier.testTag("delete_leave_${leave.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (allAttendance.isNotEmpty()) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "हाल की उपस्थिति प्रविष्टियाँ (${allAttendance.size}):",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
        items(allAttendance.take(15), key = { "att_log_${it.id}" }) { rec ->
            val stuName = students.firstOrNull { it.mobileNumber == rec.studentMobile }?.fullName ?: rec.studentMobile
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stuName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        Text("${rec.dateString} • ${rec.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteAttendance(rec) }) {
                        Icon(Icons.Default.Delete, contentDescription = "उपस्थिति हटाएं", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

fun LazyListScope.adminResultsAndAwardsItems(
    marksheets: List<StudentMarksheet>,
    certificates: List<AppreciationCertificate>,
    onOpenMarksheetStudio: () -> Unit,
    onOpenCertificateStudio: () -> Unit,
    onToggleMarksheetPublish: (StudentMarksheet) -> Unit,
    onDeleteMarksheet: (StudentMarksheet) -> Unit,
    onDeleteCertificate: (AppreciationCertificate) -> Unit
) {
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenMarksheetStudio,
                modifier = Modifier.weight(1f).testTag("admin_open_marksheet_studio"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("अंक-पत्र बनाएं", fontSize = 12.sp)
            }
            Button(
                onClick = onOpenCertificateStudio,
                modifier = Modifier.weight(1f).testTag("admin_open_certificate_studio"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309))
            ) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("प्रशस्ति पत्र बनाएं", fontSize = 12.sp)
            }
        }
    }

    item {
        Text(
            text = "सभी छात्र अंक-पत्र (${marksheets.size}):",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
    }

    if (marksheets.isEmpty()) {
        item {
            Text("कोई अंक-पत्र अभी नहीं बना है।", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        items(marksheets, key = { "ms_${it.id}" }) { ms ->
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
                            Text("${ms.studentName} (${ms.studentClass})", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "${ms.examName} • ${ms.totalObtained}/${ms.totalMaxMarks} (${String.format("%.1f", ms.percentage)}%) • ${ms.division}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (ms.isPublished) Icons.Default.Public else Icons.Default.PublicOff,
                            contentDescription = null,
                            tint = if (ms.isPublished) Color(0xFF047857) else Color(0xFFB45309),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onToggleMarksheetPublish(ms) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("admin_toggle_ms_${ms.id}")
                        ) {
                            Text(if (ms.isPublished) "पब्लिक से हटाएं" else "पब्लिक करें", fontSize = 12.sp)
                        }
                        IconButton(
                            onClick = { onDeleteMarksheet(ms) },
                            modifier = Modifier.testTag("admin_delete_ms_${ms.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    item {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "जारी प्रशस्ति पत्र (${certificates.size}):",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
    }

    if (certificates.isEmpty()) {
        item {
            Text("कोई प्रशस्ति पत्र अभी जारी नहीं हुआ है।", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        items(certificates, key = { "cert_${it.id}" }) { cert ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cert.recipientName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        Text("${cert.achievementTitle} • ${cert.issueDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = { onDeleteCertificate(cert) },
                        modifier = Modifier.testTag("admin_delete_cert_${cert.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

fun LazyListScope.adminMcqControlItems(
    allMcqResults: List<McqTestResult>,
    onOpenMcqPortal: () -> Unit,
    onDeleteMcqResult: (McqTestResult) -> Unit
) {
    item {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "संपूर्ण बिहार बोर्ड MCQ टेस्ट बैंक (2016 - 2025)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "प्रशासक के रूप में आपके लिए कक्षा 9, 10, 11, 12 के समस्त विषयों के सभी 10 वर्षों के प्रश्न पत्र एवं डाउनलोड विकल्प पूरी तरह अनलॉक हैं।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenMcqPortal,
                    modifier = Modifier.fillMaxWidth().testTag("admin_open_all_mcq_button")
                ) {
                    Text("MCQ टेस्ट पोर्टल खोलें (सभी विषय अनलॉक)")
                }
            }
        }
    }

    item {
        Text(
            text = "सभी छात्रों के MCQ टेस्ट परिणाम (${allMcqResults.size}):",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
    }

    if (allMcqResults.isEmpty()) {
        item {
            Text("अभी तक किसी छात्र ने MCQ टेस्ट सबमिट नहीं किया है।", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        items(allMcqResults, key = { "mcq_res_${it.id}" }) { res ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${res.studentName} • ${res.studentClass}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${res.subjectName} (${res.year}) • अंक: ${res.correctCount}/${res.totalQuestions} (${res.scorePercentage}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { onDeleteMcqResult(res) },
                        modifier = Modifier.testTag("admin_delete_mcq_${res.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminControlSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!checked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { newVal ->
                onCheckedChange(newVal)
                Toast.makeText(
                    context,
                    if (newVal) "सुविधा चालू कर दी गई" else "सुविधा एडमिन द्वारा बंद की गई",
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = Modifier.testTag(testTag)
        )
    }
}
