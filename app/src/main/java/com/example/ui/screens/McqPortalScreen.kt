package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.data.model.BsebSubject
import com.example.data.model.BsebYearPaper
import com.example.data.model.McqTestResult
import com.example.data.model.Teacher
import com.example.data.repository.BsebMcqDataProvider
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolNavyPrimary
import com.example.util.McqPaperDownloadHelper
import com.example.viewmodel.UserRole
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun McqPortalScreen(
    selectedClass: String,
    selectedSubject: BsebSubject?,
    testResults: List<McqTestResult>,
    currentUserRole: UserRole? = null,
    currentTeacher: Teacher? = null,
    subjectLockedAlert: String? = null,
    onDismissLockedAlert: () -> Unit = {},
    onSelectClass: (String) -> Unit,
    onSelectSubject: (BsebSubject) -> Unit,
    onStartTest: (BsebYearPaper) -> Unit,
    onBack: () -> Unit
) {
    val classes = listOf("कक्षा 9", "कक्षा 10", "कक्षा 11", "कक्षा 12")
    var selectedClassIndex by remember(selectedClass) {
        val idx = classes.indexOf(selectedClass)
        mutableIntStateOf(if (idx >= 0) idx else 1)
    }

    val currentClass = classes[selectedClassIndex]
    val classSubjects = remember(currentClass) {
        BsebMcqDataProvider.getSubjectsForClass(currentClass)
    }

    // Stream filter for 11 & 12
    var selectedStreamFilter by remember(currentClass) { mutableStateOf("सभी") }
    val streamFilters = listOf("सभी", "विज्ञान (Science)", "कला (Arts)", "वाणिज्य (Commerce)")

    val filteredSubjects = remember(classSubjects, selectedStreamFilter, currentClass) {
        if (currentClass == "कक्षा 9" || currentClass == "कक्षा 10" || selectedStreamFilter == "सभी") {
            classSubjects
        } else {
            classSubjects.filter { it.stream == selectedStreamFilter }
        }
    }

    // 10 years papers for currently selected subject
    val tenYearsPapers = remember(currentClass, selectedSubject) {
        if (selectedSubject != null) {
            BsebMcqDataProvider.getTenYearsPapers(currentClass, selectedSubject.id)
        } else emptyList()
    }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var previewPaper by remember { mutableStateOf<BsebYearPaper?>(null) }
    var downloadedPaperFile by remember { mutableStateOf<File?>(null) }
    var showDownloadSuccessDialog by remember { mutableStateOf(false) }

    // Download Success Dialog
    if (showDownloadSuccessDialog && downloadedPaperFile != null && previewPaper != null && selectedSubject != null) {
        val file = downloadedPaperFile!!
        val p = previewPaper!!
        AlertDialog(
            onDismissRequest = { showDownloadSuccessDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "प्रश्न पत्र डाउनलोड संपन्न! ✅",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text(
                        text = "बिहार बोर्ड ${selectedSubject.nameHindi} (${p.year}) का प्रश्न पत्र उत्तर कुंजी सहित सफलता पूर्वक सुरक्षित कर लिया गया है।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "फ़ाइल: ${file.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "स्थान: Downloads / mcq_papers (${file.length()} bytes)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        McqPaperDownloadHelper.sharePaper(context, file, "बिहार बोर्ड प्रश्न पत्र ${p.year} - ${selectedSubject.nameHindi}")
                    },
                    modifier = Modifier.testTag("share_downloaded_paper_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("शेयर करें (Share)")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        McqPaperDownloadHelper.openPaper(context, file)
                    },
                    modifier = Modifier.testTag("open_downloaded_paper_button")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("खोलें (Open)")
                }
            }
        )
    }

    // Question Paper Preview & Direct Copy/Download Dialog
    if (previewPaper != null && selectedSubject != null) {
        val p = previewPaper!!
        val paperFullText = remember(p, selectedSubject, currentClass) {
            McqPaperDownloadHelper.generatePaperText(currentClass, selectedSubject, p)
        }

        AlertDialog(
            onDismissRequest = { previewPaper = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${selectedSubject.nameHindi} (${p.year}) प्रश्न पत्र",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "$currentClass • ${p.shift}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val savedFile = McqPaperDownloadHelper.downloadAndSavePaper(context, currentClass, selectedSubject, p)
                                if (savedFile != null) {
                                    downloadedPaperFile = savedFile
                                    showDownloadSuccessDialog = true
                                    Toast.makeText(context, "प्रश्न पत्र सफलतापूर्वक डाउनलोड हुआ!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "डाउनलोड विफल रहा", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("confirm_download_paper_dialog_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("डाउनलोड")
                        }

                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(paperFullText))
                                Toast.makeText(context, "संपूर्ण प्रश्न पत्र क्लिपबोर्ड में कॉपी हो गया!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_paper_dialog_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("कॉपी करें")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        ) {
                            item {
                                Text(
                                    text = paperFullText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewPaper = null }) {
                    Text("बंद करें (Close)")
                }
            }
        )
    }

    // Subject Locked Alert Dialog
    if (subjectLockedAlert != null) {
        AlertDialog(
            onDismissRequest = onDismissLockedAlert,
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    text = "विषय लॉक है (Subject Locked)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = subjectLockedAlert,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissLockedAlert,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("dismiss_locked_alert_button")
                ) {
                    Text("समझ गया")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "बिहार बोर्ड वस्तुनिष्ठ (MCQ) टेस्ट",
                subtitle = when (currentUserRole) {
                    UserRole.TEACHER -> "शिक्षक पोर्टल • केवल नियुक्त विषय खुला है"
                    UserRole.ADMIN -> "प्रशासक पोर्टल • समस्त विषय अनलॉक"
                    else -> "पिछले 10 वर्षों के वर्ष-वार प्रश्न पत्र (2016-2025)"
                },
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("mcq_portal_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Teacher / Admin Banner
            if (currentUserRole == UserRole.TEACHER && currentTeacher != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "शिक्षक: ${currentTeacher.fullName}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "🔒 आपका नियुक्त विषय: '${currentTeacher.assignedSubjectName}' (केवल यही विषय अनलॉक रहेगा)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            } else if (currentUserRole == UserRole.ADMIN) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "प्रशासक मोड (Super Admin)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "🔓 आपके लिए सभी कक्षाओं के समस्त विषय पूरी तरह अनलॉक हैं।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Step 1: Class Tabs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "१. कक्षा चुनें (Select Class):",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TabRow(
                            selectedTabIndex = selectedClassIndex,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        ) {
                            classes.forEachIndexed { index, className ->
                                Tab(
                                    selected = selectedClassIndex == index,
                                    onClick = {
                                        selectedClassIndex = index
                                        onSelectClass(className)
                                    },
                                    text = {
                                        Text(
                                            text = className,
                                            fontWeight = if (selectedClassIndex == index) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    modifier = Modifier.testTag("mcq_tab_${className.replace(" ", "_")}")
                                )
                            }
                        }
                    }
                }
            }

            // Stream Filter for Class 11 & 12
            if (currentClass == "कक्षा 11" || currentClass == "कक्षा 12") {
                item {
                    Column {
                        Text(
                            text = "संकाय चुनें (Stream):",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            streamFilters.forEach { stream ->
                                FilterChip(
                                    selected = selectedStreamFilter == stream,
                                    onClick = { selectedStreamFilter = stream },
                                    label = { Text(stream) },
                                    modifier = Modifier.testTag("stream_filter_${stream.take(4)}")
                                )
                            }
                        }
                    }
                }
            }

            // Step 2: Subject Selection with Lock / Unlock indicators
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "२. विषय चुनें (Select Subject):",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            if (currentUserRole == UserRole.TEACHER && currentTeacher != null) {
                                Text(
                                    text = "केवल नियुक्त विषय खुला है 🔒",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            } else {
                                Text(
                                    text = "${filteredSubjects.size} विषय उपलब्ध",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredSubjects.forEach { subject ->
                                val isTeacher = currentUserRole == UserRole.TEACHER && currentTeacher != null
                                val isLockedForTeacher = isTeacher && (subject.id != currentTeacher?.assignedSubjectId)
                                val isSelected = selectedSubject?.id == subject.id

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isLockedForTeacher -> Color(0xFFF1F5F9)
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        )
                                        .clickable { onSelectSubject(subject) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("mcq_subject_${subject.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when {
                                                isLockedForTeacher -> Icons.Default.Lock
                                                isTeacher && !isLockedForTeacher -> Icons.Default.CheckCircle
                                                else -> Icons.Default.MenuBook
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                isLockedForTeacher -> Color.Gray
                                                isSelected -> Color.White
                                                else -> MaterialTheme.colorScheme.primary
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = subject.nameHindi,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isLockedForTeacher -> Color.Gray
                                                    isSelected -> Color.White
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        )
                                        if (isLockedForTeacher) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "🔒",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Step 3: Past 10 Years MCQ Papers (When subject is unlocked and selected)
            if (selectedSubject != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "३. पिछले 10 वर्षों के प्रश्न पत्र (2016 - 2025)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                                Text(
                                    text = "${selectedSubject.nameHindi} • $currentClass • डाउनलोड एवं टेस्ट उपलब्ध",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // 10 Years List Cards
                items(tenYearsPapers) { paper ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartTest(paper) }
                            .testTag("paper_year_${paper.year}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SchoolNavyPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${paper.year}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = "BSEB",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                color = Color(0xFFFDE047),
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "बिहार बोर्ड $currentClass वार्षिक परीक्षा",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = paper.shift,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${paper.questionCount} वस्तुनिष्ठ प्रश्न", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${paper.durationMinutes} मिनट", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    }
                                }
                            }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val saved = McqPaperDownloadHelper.downloadAndSavePaper(context, currentClass, selectedSubject, paper)
                                            if (saved != null) {
                                                previewPaper = paper
                                                downloadedPaperFile = saved
                                                showDownloadSuccessDialog = true
                                                Toast.makeText(context, "${paper.year} प्रश्न पत्र डाउनलोड हुआ!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "डाउनलोड विफल", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("download_paper_button_${paper.year}")
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = "Download Paper", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("डाउनलोड", fontSize = 12.sp)
                                    }

                                    Button(
                                        onClick = { onStartTest(paper) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("start_test_button_${paper.year}")
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("टेस्ट", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "कृपया ऊपर दिए गए विषयों में से किसी एक विषय पर टैप करें",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "विषय का चयन करते ही बिहार बोर्ड के पिछले 10 वर्षों (2016-2025) के प्रश्न पत्र उपलब्ध होंगे।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Past Test Results History
            if (testResults.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "पूर्व टेस्ट परिणाम (Test History):",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                items(testResults.take(4)) { res ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${res.subjectName} (${res.year})",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "सही: ${res.correctCount} / ${res.totalQuestions} • ${res.studentClass}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (res.scorePercentage >= 60) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${res.scorePercentage}%",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (res.scorePercentage >= 60) MaterialTheme.colorScheme.tertiary
                                        else MaterialTheme.colorScheme.error
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
