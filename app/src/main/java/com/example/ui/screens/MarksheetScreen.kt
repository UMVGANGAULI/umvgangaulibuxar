package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Student
import com.example.data.model.StudentMarksheet
import com.example.data.model.SubjectMarkEntry
import com.example.ui.components.OfficialRoundStampCanvas
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolNavyPrimary
import com.example.util.MarksheetExportHelper
import com.example.viewmodel.UserRole
import java.io.File
import java.util.Locale

@Composable
fun MarksheetScreen(
    allMarksheets: List<StudentMarksheet>,
    publishedMarksheets: List<StudentMarksheet>,
    students: List<Student>,
    currentUserRole: UserRole?,
    currentStudentMobile: String?,
    onCreateMarksheet: (
        student: Student,
        examName: String,
        academicSession: String,
        subjects: List<SubjectMarkEntry>,
        remarks: String,
        publishImmediately: Boolean
    ) -> Unit,
    onTogglePublish: (StudentMarksheet) -> Unit,
    onDeleteMarksheet: (StudentMarksheet) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val canManage = currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.TEACHER
    val canDelete = currentUserRole == UserRole.ADMIN

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var classFilter by remember { mutableStateOf("सभी") }
    var showCreateDialog by remember { mutableStateOf(false) }

    var exportedFile by remember { mutableStateOf<File?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }

    val classOptions = listOf("सभी", "कक्षा 9", "कक्षा 10", "कक्षा 11", "कक्षा 12")

    val baseList = remember(canManage, selectedTab, allMarksheets, publishedMarksheets, currentStudentMobile) {
        val raw = if (canManage && selectedTab == 0) allMarksheets else publishedMarksheets
        if (!currentStudentMobile.isNullOrBlank()) {
            // Prioritize logged-in student's marksheets at top
            raw.sortedByDescending { it.studentMobile == currentStudentMobile }
        } else {
            raw
        }
    }

    val displayedList = remember(baseList, searchQuery, classFilter) {
        baseList.filter { ms ->
            val matchClass = classFilter == "सभी" || ms.studentClass == classFilter
            val q = searchQuery.trim()
            val matchSearch = q.isEmpty() ||
                ms.studentName.contains(q, ignoreCase = true) ||
                ms.rollNumber.contains(q, ignoreCase = true) ||
                ms.marksheetCode.contains(q, ignoreCase = true)
            matchClass && matchSearch
        }
    }

    if (showExportDialog && exportedFile != null) {
        val file = exportedFile!!
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            icon = { Icon(Icons.Default.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("अंक-पत्र डाउनलोड संपन्न! ✅", fontWeight = FontWeight.Bold) },
            text = { Text("आधिकारिक अंक-पत्र PNG सुरक्षित हो गया है:\n${file.name}") },
            confirmButton = {
                Button(onClick = { MarksheetExportHelper.shareMarksheetImage(context, file, "छात्र अंक-पत्र") }) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("शेयर करें")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { MarksheetExportHelper.openMarksheetImage(context, file) }) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("खोलें")
                }
            }
        )
    }

    if (showCreateDialog) {
        CreateMarksheetDialog(
            students = students,
            onDismiss = { showCreateDialog = false },
            onSave = { stu, exam, session, subjects, remarks, pub ->
                onCreateMarksheet(stu, exam, session, subjects, remarks, pub)
                showCreateDialog = false
                Toast.makeText(
                    context,
                    if (pub) "अंक-पत्र बनाकर पब्लिक कर दिया गया!" else "अंक-पत्र ड्राफ्ट के रूप में सुरक्षित हुआ!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = if (canManage) "अंक-पत्र निर्माण एवं प्रकाशन" else "सार्वजनिक परीक्षा परिणाम",
                subtitle = if (canManage) "Marksheet Builder & Public Publisher" else "Published Student Marksheets",
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            if (canManage) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("नया अंक-पत्र बनाएं") },
                    modifier = Modifier.testTag("create_marksheet_fab")
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("marksheet_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (canManage) {
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp))
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("प्रबंधन (${allMarksheets.size})", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("marksheet_manage_tab")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("पब्लिक पोर्टल (${publishedMarksheets.size})", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("marksheet_public_tab")
                        )
                    }
                }
            } else {
                // Public Portal Header Banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "सार्वजनिक परीक्षा परिणाम पोर्टल (Public Results)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "रोल नंबर या नाम से छात्र का प्रकाशित अंक-पत्र देखें व PNG डाउनलोड करें",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Search & Class Filter Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("रोल नंबर, नाम या अंक-पत्र कोड से खोजें") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("marksheet_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classOptions.forEach { cls ->
                            FilterChip(
                                selected = classFilter == cls,
                                onClick = { classFilter = cls },
                                label = { Text(cls) }
                            )
                        }
                    }
                }
            }

            if (displayedList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (canManage && selectedTab == 0) {
                                    "कोई अंक-पत्र नहीं मिला। नीचे '+ नया अंक-पत्र बनाएं' पर क्लिक करें।"
                                } else {
                                    "अभी कोई प्रकाशित (Public) परीक्षा परिणाम उपलब्ध नहीं है।"
                                },
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(displayedList, key = { it.id }) { ms ->
                    StudentMarksheetCard(
                        ms = ms,
                        canManage = canManage,
                        canDelete = canDelete,
                        isHighlightedStudent = ms.studentMobile == currentStudentMobile,
                        onTogglePublish = {
                            onTogglePublish(ms)
                            Toast.makeText(
                                context,
                                if (!ms.isPublished) "अंक-पत्र पब्लिक (Public) कर दिया गया!" else "अंक-पत्र पब्लिक पोर्टल से हटाया गया",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onDownload = {
                            val file = MarksheetExportHelper.exportMarksheetPng(context, ms)
                            if (file != null) {
                                exportedFile = file
                                showExportDialog = true
                            } else {
                                Toast.makeText(context, "डाउनलोड विफल रहा", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onShare = {
                            val file = MarksheetExportHelper.exportMarksheetPng(context, ms)
                            if (file != null) {
                                MarksheetExportHelper.shareMarksheetImage(context, file, ms.studentName)
                            }
                        },
                        onDelete = { onDeleteMarksheet(ms) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentMarksheetCard(
    ms: StudentMarksheet,
    canManage: Boolean,
    canDelete: Boolean,
    isHighlightedStudent: Boolean,
    onTogglePublish: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val subjects = remember(ms.subjectsSerialized) { ms.parseSubjects() }
    val isPass = ms.resultStatus.contains("PASS") || ms.resultStatus.contains("उत्तीर्ण")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("marksheet_card_${ms.marksheetCode}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Admin/Teacher Publish Control Header
            if (canManage || isHighlightedStudent) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (ms.isPublished) Icons.Default.Public else Icons.Default.PublicOff,
                            contentDescription = null,
                            tint = if (ms.isPublished) Color(0xFF047857) else Color(0xFFB45309),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (ms.isPublished) "पब्लिक है (Published)" else "ड्राफ्ट (Unpublished)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (ms.isPublished) Color(0xFF047857) else Color(0xFFB45309)
                        )
                    }

                    if (canManage) {
                        Button(
                            onClick = onTogglePublish,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ms.isPublished) Color(0xFFB45309) else Color(0xFF047857)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("toggle_publish_${ms.marksheetCode}")
                        ) {
                            Text(
                                text = if (ms.isPublished) "प्राइवेट करें" else "पब्लिक करें (Publish)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Official BSEB Statement of Marks Frame
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFFCF5))
                    .border(2.dp, SchoolNavyPrimary, RoundedCornerShape(12.dp))
            ) {
                // Header Band
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SchoolNavyPrimary)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_school_logo),
                        contentDescription = "स्कूल लोगो",
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "उच्च माध्यमिक विद्यालय, गंगौली",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = "सिमरी, बक्सर (बिहार) • अंक-पत्र (MARKSHEET)",
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = ms.examName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = SchoolNavyPrimary
                        )
                        Text(
                            text = "सत्र: ${ms.academicSession}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = Color(0xFF475569)
                        )
                    }

                    // Student Info Summary Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("नाम: ${ms.studentName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                            Text("रोल: ${ms.rollNumber}", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = SchoolNavyPrimary)
                        }
                        Text(
                            text = "${ms.studentClass} (${ms.section}) • ${ms.stream}",
                            fontSize = 11.5.sp,
                            color = Color(0xFF334155)
                        )
                        Text(
                            text = "पिता: ${ms.fatherName} | माता: ${ms.motherName}",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }

                    // Marks Table
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SchoolNavyPrimary.copy(alpha = 0.9f))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text("विषय", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f))
                            Text("पूर्ण", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                            Text("थ्यो.", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                            Text("प्रै.", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.55f))
                            Text("कुल/ग्रेड", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                        }

                        subjects.forEachIndexed { idx, s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (idx % 2 == 0) Color.White else Color(0xFFF8FAFC))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = s.subjectName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.8f)
                                )
                                Text("${s.maxMarks}", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                                Text("${s.theoryMarks}", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
                                Text(if (s.practicalMarks > 0) "${s.practicalMarks}" else "-", fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.55f))
                                val dist = if (s.hasDistinction) " (D)" else ""
                                Text(
                                    text = "${s.totalObtained} ${s.grade}$dist",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (s.isPassed) SchoolNavyPrimary else Color(0xFFDC2626),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.95f)
                                )
                            }
                            if (idx < subjects.lastIndex) {
                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.6.dp)
                            }
                        }
                    }

                    // Summary Result Box
                    val pctText = String.format(Locale.US, "%.2f%%", ms.percentage)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isPass) Color(0xFFECFDF5) else Color(0xFFFEF2F2))
                            .border(
                                1.5.dp,
                                if (isPass) Color(0xFF059669) else Color(0xFFDC2626),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "महायोग: ${ms.totalObtained} / ${ms.totalMaxMarks}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = if (isPass) Color(0xFF065F46) else Color(0xFF991B1B)
                            )
                            Text(
                                text = "प्रतिशत: $pctText",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = if (isPass) Color(0xFF065F46) else Color(0xFF991B1B)
                            )
                        }
                        Text(
                            text = "परिणाम: ${ms.resultStatus} • ${ms.division}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "टिप्पणी: ${ms.remarks}",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }

                    // Bottom Seal & Code
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = ms.marksheetCode,
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF475569)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (ms.isPublished) "घोषित: ${ms.publishedDate}" else "कार्यालय ड्राफ्ट",
                                    fontSize = 10.sp,
                                    color = Color(0xFF047857),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        OfficialRoundStampCanvas(
                            color = SchoolNavyPrimary,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDownload,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PNG डाउनलोड", fontSize = 12.5.sp)
                }

                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("शेयर करें", fontSize = 12.5.sp)
                }

                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateMarksheetDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (
        student: Student,
        examName: String,
        academicSession: String,
        subjects: List<SubjectMarkEntry>,
        remarks: String,
        publishImmediately: Boolean
    ) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var examName by remember { mutableStateOf("वार्षिक परीक्षा 2026 (Annual Exam)") }
    var academicSession by remember { mutableStateOf("2025-2026") }
    var remarks by remember { mutableStateOf("उत्कृष्ट प्रदर्शन। उज्ज्वल भविष्य की शुभकामनाएं!") }
    var publishImmediately by remember { mutableStateOf(true) }

    val subjectEntries = remember(selectedStudent) {
        mutableStateListOf<SubjectMarkEntry>().apply {
            addAll(defaultSubjectsForStudent(selectedStudent))
        }
    }

    val examPresets = listOf(
        "वार्षिक परीक्षा 2026 (Annual Exam)",
        "प्री-बोर्ड परीक्षा 2026 (Pre-Board)",
        "अर्द्धवार्षिक परीक्षा 2026",
        "सेंट-अप परीक्षा (Sent-Up Exam)"
    )

    val liveTotal = subjectEntries.sumOf { it.totalObtained }
    val liveMax = subjectEntries.sumOf { it.maxMarks }.coerceAtLeast(1)
    val livePct = (liveTotal.toDouble() / liveMax.toDouble()) * 100.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("छात्र अंक-पत्र बनाएं", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (students.isEmpty()) {
                    Text("कोई नामांकित छात्र उपलब्ध नहीं है। पहले छात्र पंजीकरण करें।")
                } else {
                    Text("विद्यार्थी चुनें (Select Student):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.forEach { stu ->
                            FilterChip(
                                selected = selectedStudent?.mobileNumber == stu.mobileNumber,
                                onClick = {
                                    selectedStudent = stu
                                    subjectEntries.clear()
                                    subjectEntries.addAll(defaultSubjectsForStudent(stu))
                                },
                                label = { Text("${stu.fullName} (${stu.studentClass})") }
                            )
                        }
                    }

                    Text("परीक्षा का नाम (Exam):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        examPresets.forEach { preset ->
                            FilterChip(
                                selected = examName == preset,
                                onClick = { examName = preset },
                                label = { Text(preset, fontSize = 10.5.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = academicSession,
                        onValueChange = { academicSession = it },
                        label = { Text("शैक्षणिक सत्र (Session)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("विषयवार अंक दर्ज करें (Marks Entry):", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)

                    subjectEntries.forEachIndexed { idx, entry ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = "${entry.subjectCode} • ${entry.subjectName} (कुल: ${entry.totalObtained}/${entry.maxMarks})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SchoolNavyPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = entry.theoryMarks.toString(),
                                        onValueChange = { txt ->
                                            val v = txt.filter { it.isDigit() }.toIntOrNull() ?: 0
                                            subjectEntries[idx] = entry.copy(theoryMarks = v.coerceIn(0, 100))
                                        },
                                        label = { Text("थ्योरी") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = entry.practicalMarks.toString(),
                                        onValueChange = { txt ->
                                            val v = txt.filter { it.isDigit() }.toIntOrNull() ?: 0
                                            subjectEntries[idx] = entry.copy(practicalMarks = v.coerceIn(0, 30))
                                        },
                                        label = { Text("प्रैक्टिकल") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Live Summary Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "लाइव योग: $liveTotal / $liveMax  (${String.format(Locale.US, "%.1f%%", livePct)})",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("शिक्षक/प्रधानाध्यापक टिप्पणी") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("तुरंत पब्लिक (Public) करें", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("ऑन करने पर छात्र और पब्लिक पोर्टल पर दिखेगा", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = publishImmediately,
                            onCheckedChange = { publishImmediately = it },
                            modifier = Modifier.testTag("publish_immediately_switch")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val stu = selectedStudent ?: return@Button
                    onSave(stu, examName, academicSession, subjectEntries.toList(), remarks, publishImmediately)
                },
                enabled = selectedStudent != null,
                modifier = Modifier.testTag("save_marksheet_button")
            ) {
                Text(if (publishImmediately) "बनाएं एवं पब्लिक करें" else "ड्राफ्ट सेव करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}

private fun defaultSubjectsForStudent(student: Student?): List<SubjectMarkEntry> {
    if (student == null) return emptyList()
    val cls = student.studentClass
    val stream = student.stream
    return when {
        cls == "कक्षा 9" || cls == "कक्षा 10" -> listOf(
            SubjectMarkEntry("101", "हिन्दी (Hindi)", 100, 30, 78, 0),
            SubjectMarkEntry("105", "संस्कृत (Sanskrit)", 100, 30, 75, 0),
            SubjectMarkEntry("110", "गणित (Mathematics)", 100, 30, 82, 0),
            SubjectMarkEntry("112", "विज्ञान (Science)", 100, 30, 58, 18),
            SubjectMarkEntry("111", "सामाजिक विज्ञान (Social Sci.)", 100, 30, 60, 18),
            SubjectMarkEntry("113", "अंग्रेजी (English - अनिवार्य)", 100, 30, 72, 0)
        )
        stream.contains("कला") || stream.contains("Arts") -> listOf(
            SubjectMarkEntry("101", "हिन्दी (Hindi)", 100, 30, 80, 0),
            SubjectMarkEntry("102", "अंग्रेजी (English)", 100, 30, 74, 0),
            SubjectMarkEntry("321", "इतिहास (History)", 100, 30, 81, 0),
            SubjectMarkEntry("322", "राजनीति विज्ञान (Pol. Sci.)", 100, 30, 77, 0),
            SubjectMarkEntry("323", "भूगोल (Geography)", 100, 33, 55, 25)
        )
        stream.contains("वाणिज्य") || stream.contains("Commerce") -> listOf(
            SubjectMarkEntry("101", "हिन्दी (Hindi)", 100, 30, 78, 0),
            SubjectMarkEntry("102", "अंग्रेजी (English)", 100, 30, 75, 0),
            SubjectMarkEntry("221", "लेखाशास्त्र (Accountancy)", 100, 30, 84, 0),
            SubjectMarkEntry("222", "व्यवसाय अध्ययन (B.Studies)", 100, 30, 80, 0),
            SubjectMarkEntry("223", "अर्थशास्त्र (Economics)", 100, 30, 76, 0)
        )
        else -> listOf(
            SubjectMarkEntry("101", "हिन्दी (Hindi)", 100, 30, 82, 0),
            SubjectMarkEntry("102", "अंग्रेजी (English)", 100, 30, 78, 0),
            SubjectMarkEntry("121", "भौतिकी (Physics)", 100, 33, 58, 26),
            SubjectMarkEntry("122", "रसायन शास्त्र (Chemistry)", 100, 33, 56, 25),
            SubjectMarkEntry("123", "गणित / जीवविज्ञान", 100, 30, 84, 0)
        )
    }
}
