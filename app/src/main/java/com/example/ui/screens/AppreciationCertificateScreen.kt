package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppreciationCertificate
import com.example.data.model.CertificateRecipientType
import com.example.data.model.CertificateTheme
import com.example.data.model.Student
import com.example.data.model.Teacher
import com.example.ui.components.OfficialRoundStampCanvas
import com.example.ui.components.SchoolTopBar
import com.example.util.CertificateExportHelper
import com.example.viewmodel.UserRole
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppreciationCertificateScreen(
    certificates: List<AppreciationCertificate>,
    students: List<Student>,
    teachers: List<Teacher>,
    currentUserRole: UserRole?,
    currentUserMobile: String?,
    onIssueCertificate: (AppreciationCertificate) -> Unit,
    onDeleteCertificate: (AppreciationCertificate) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val canIssue = currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.TEACHER
    val canDelete = currentUserRole == UserRole.ADMIN

    var filterIndex by remember { mutableIntStateOf(0) }
    val filters = listOf("सभी (All)", "छात्र (Students)", "स्टाफ (Staff)", "मेरे सम्मान")

    var showIssueDialog by remember { mutableStateOf(false) }
    var exportedFile by remember { mutableStateOf<File?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }

    val filteredCertificates = remember(certificates, filterIndex, currentUserMobile) {
        when (filterIndex) {
            1 -> certificates.filter { it.recipientType == CertificateRecipientType.STUDENT.name }
            2 -> certificates.filter { it.recipientType == CertificateRecipientType.STAFF.name }
            3 -> if (!currentUserMobile.isNullOrBlank()) {
                certificates.filter { it.recipientMobile == currentUserMobile }
            } else {
                certificates
            }
            else -> certificates
        }
    }

    if (showExportDialog && exportedFile != null) {
        val file = exportedFile!!
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("प्रशस्ति पत्र डाउनलोड संपन्न! ✅", fontWeight = FontWeight.Bold) },
            text = { Text("प्रमाणपत्र उच्च गुणवत्ता (HD PNG) में सुरक्षित हो गया है:\n${file.name}") },
            confirmButton = {
                Button(onClick = { CertificateExportHelper.shareCertificateImage(context, file, "प्रशस्ति पत्र") }) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("शेयर करें")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { CertificateExportHelper.openCertificateImage(context, file) }) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("खोलें")
                }
            }
        )
    }

    if (showIssueDialog) {
        IssueCertificateDialog(
            students = students,
            teachers = teachers,
            onDismiss = { showIssueDialog = false },
            onConfirm = { newCert ->
                onIssueCertificate(newCert)
                showIssueDialog = false
                Toast.makeText(context, "प्रशस्ति पत्र सफलतापूर्वक जारी हुआ!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "प्रशस्ति पत्र (Appreciation)",
                subtitle = "Staff & Student Honor Certificates",
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            if (canIssue) {
                ExtendedFloatingActionButton(
                    onClick = { showIssueDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("नया प्रमाणपत्र जारी करें") },
                    modifier = Modifier.testTag("issue_certificate_fab")
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("appreciation_certificate_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = filterIndex == idx,
                            onClick = { filterIndex = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("cert_filter_$idx")
                        )
                    }
                }
            }

            if (filteredCertificates.isEmpty()) {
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
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "इस श्रेणी में अभी कोई प्रशस्ति पत्र नहीं है",
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredCertificates, key = { it.id }) { cert ->
                    AppreciationCertificateCard(
                        cert = cert,
                        canDelete = canDelete,
                        onDownload = {
                            val file = CertificateExportHelper.exportCertificatePng(context, cert)
                            if (file != null) {
                                exportedFile = file
                                showExportDialog = true
                            } else {
                                Toast.makeText(context, "डाउनलोड विफल रहा", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onShare = {
                            val file = CertificateExportHelper.exportCertificatePng(context, cert)
                            if (file != null) {
                                CertificateExportHelper.shareCertificateImage(context, file, cert.recipientName)
                            }
                        },
                        onDelete = { onDeleteCertificate(cert) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppreciationCertificateCard(
    cert: AppreciationCertificate,
    canDelete: Boolean,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = CertificateTheme.entries.find { it.name == cert.themeName } ?: CertificateTheme.ROYAL_GOLD
    val primaryColor = Color(theme.primaryColorHex)
    val goldColor = Color(theme.accentGoldHex)
    val bgTint = Color(theme.bgTintHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("certificate_card_${cert.serialNumber}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Ornamental Certificate Canvas Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgTint)
                    .border(3.dp, primaryColor, RoundedCornerShape(14.dp))
                    .padding(4.dp)
                    .border(1.5.dp, goldColor, RoundedCornerShape(11.dp))
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(primaryColor)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (cert.recipientType == CertificateRecipientType.STAFF.name) {
                                    "STAFF HONOR"
                                } else {
                                    "STUDENT MERIT"
                                },
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Image(
                            painter = painterResource(id = R.drawable.ic_school_logo),
                            contentDescription = "स्कूल लोगो",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, goldColor, CircleShape)
                        )

                        Text(
                            text = cert.serialNumber,
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "उच्च माध्यमिक विद्यालय, गंगौली",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Serif,
                        color = primaryColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "सिमरी, बक्सर (बिहार) • BSEB",
                        fontSize = 10.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(primaryColor)
                            .border(1.dp, goldColor, RoundedCornerShape(50))
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "प्रशस्ति पत्र • APPRECIATION",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "यह सम्मान पत्र ससम्मान प्रदान किया जाता है:",
                        fontSize = 10.5.sp,
                        color = Color(0xFF475569)
                    )
                    Text(
                        text = cert.recipientName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        color = primaryColor,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = cert.recipientSubtitle,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(goldColor.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "★ ${cert.achievementTitle} ★",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78350F),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = cert.citationText,
                        fontSize = 11.5.sp,
                        color = Color(0xFF1E293B),
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = goldColor.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "दिनांक: ${cert.issueDate}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "आधिकारिक प्रमाणित",
                                    fontSize = 9.5.sp,
                                    color = Color(0xFF047857),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        OfficialRoundStampCanvas(
                            color = primaryColor,
                            modifier = Modifier.size(50.dp)
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "प्रधानाध्यापक",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = primaryColor
                            )
                            Text(
                                text = "उ० मा० वि० गंगौली",
                                fontSize = 9.5.sp,
                                color = Color(0xFF475569)
                            )
                        }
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
private fun IssueCertificateDialog(
    students: List<Student>,
    teachers: List<Teacher>,
    onDismiss: () -> Unit,
    onConfirm: (AppreciationCertificate) -> Unit
) {
    var recipientType by remember { mutableStateOf(CertificateRecipientType.STUDENT) }
    var recipientName by remember { mutableStateOf("") }
    var recipientMobile by remember { mutableStateOf("") }
    var recipientSubtitle by remember { mutableStateOf("") }
    var achievementTitle by remember { mutableStateOf("उत्कृष्ट प्रदर्शन एवं मेधा सम्मान") }
    var citationText by remember {
        mutableStateOf("विद्यालय में अनुकरणीय अनुशासन, परिश्रम एवं श्रेष्ठ शैक्षणिक योगदान के लिए यह प्रशस्ति पत्र सादर प्रदान किया जाता है।")
    }
    var selectedTheme by remember { mutableStateOf(CertificateTheme.ROYAL_GOLD) }

    val studentPresets = listOf(
        "प्रथम स्थान मेधावी छात्र सम्मान",
        "शत-प्रतिशत उपस्थिति पुरस्कार",
        "विज्ञान प्रदर्शनी उत्कृष्टता सम्मान",
        "खेलकूद एवं अनुशासन सम्मान"
    )
    val staffPresets = listOf(
        "सर्वश्रेष्ठ शिक्षण उत्कृष्टता सम्मान",
        "बोर्ड परीक्षा 100% परिणाम सम्मान",
        "कर्तव्यनिष्ठा एवं नेतृत्व सम्मान",
        "सह-शैक्षणिक गतिविधि मार्गदर्शन"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("नया प्रशस्ति पत्र जारी करें", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CertificateRecipientType.entries.forEach { type ->
                        FilterChip(
                            selected = recipientType == type,
                            onClick = {
                                recipientType = type
                                recipientName = ""
                                recipientMobile = ""
                                recipientSubtitle = ""
                            },
                            label = { Text(type.labelHindi, fontSize = 12.sp) }
                        )
                    }
                }

                // Quick Select from registered Student or Staff
                Text(
                    text = if (recipientType == CertificateRecipientType.STUDENT) "छात्र चुनें (Quick Select):" else "शिक्षक चुनें (Quick Select):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (recipientType == CertificateRecipientType.STUDENT) {
                        students.forEach { s ->
                            FilterChip(
                                selected = recipientMobile == s.mobileNumber,
                                onClick = {
                                    recipientName = s.fullName
                                    recipientMobile = s.mobileNumber
                                    recipientSubtitle = "${s.studentClass} (${s.stream}) • रोल: ${s.rollNumber}"
                                },
                                label = { Text(s.fullName, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    } else {
                        teachers.forEach { t ->
                            FilterChip(
                                selected = recipientMobile == t.mobileNumber,
                                onClick = {
                                    recipientName = t.fullName
                                    recipientMobile = t.mobileNumber
                                    recipientSubtitle = "शिक्षक • ${t.assignedSubjectName}"
                                },
                                label = { Text(t.fullName, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = recipientName,
                    onValueChange = { recipientName = it },
                    label = { Text("प्राप्तकर्ता का पूरा नाम") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = recipientSubtitle,
                    onValueChange = { recipientSubtitle = it },
                    label = { Text("कक्षा / पद एवं विभाग") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "सम्मान शीर्षक (Achievement):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val presets = if (recipientType == CertificateRecipientType.STUDENT) studentPresets else staffPresets
                    presets.forEach { p ->
                        FilterChip(
                            selected = achievementTitle == p,
                            onClick = { achievementTitle = p },
                            label = { Text(p, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = achievementTitle,
                    onValueChange = { achievementTitle = it },
                    label = { Text("सम्मान का शीर्षक") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = citationText,
                    onValueChange = { citationText = it },
                    label = { Text("प्रशस्ति संदेश (Citation)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "प्रमाणपत्र थीम:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CertificateTheme.entries.forEach { th ->
                        FilterChip(
                            selected = selectedTheme == th,
                            onClick = { selectedTheme = th },
                            label = { Text(th.titleHindi, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (recipientName.isBlank()) return@Button
                    val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val serial = "UMVG-CERT-2026-${(System.currentTimeMillis() % 899 + 100)}"
                    onConfirm(
                        AppreciationCertificate(
                            serialNumber = serial,
                            recipientType = recipientType.name,
                            recipientName = recipientName.trim(),
                            recipientMobile = recipientMobile.trim(),
                            recipientSubtitle = recipientSubtitle.trim().ifBlank {
                                if (recipientType == CertificateRecipientType.STAFF) "विद्यालय स्टाफ सदस्य" else "विद्यालय विद्यार्थी"
                            },
                            achievementTitle = achievementTitle.trim().ifBlank { "विशेष प्रशस्ति सम्मान" },
                            citationText = citationText.trim(),
                            issueDate = today,
                            themeName = selectedTheme.name
                        )
                    )
                },
                enabled = recipientName.isNotBlank(),
                modifier = Modifier.testTag("confirm_issue_certificate_button")
            ) {
                Text("जारी करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}
