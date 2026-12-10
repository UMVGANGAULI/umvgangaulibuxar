package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppControlSettings
import com.example.data.model.AttendanceRecord
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.ui.components.AutoScrollingNoticeBoard
import com.example.ui.theme.SchoolNavyPrimary
import com.example.viewmodel.AppScreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    student: Student,
    attendanceList: List<AttendanceRecord>,
    notices: List<SchoolNotice>,
    controlSettings: AppControlSettings = AppControlSettings(),
    onNavigate: (AppScreen) -> Unit,
    onMarkAttendance: ((Boolean) -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    val todayFormatted = remember {
        SimpleDateFormat("dd MMMM yyyy, EEEE", Locale("hi", "IN")).format(Date())
    }
    val todayShort = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    val isTodayMarked = attendanceList.any { it.dateString == todayShort }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("लॉगआउट की पुष्टि") },
            text = { Text("क्या आप अपने छात्र खाते से लॉगआउट करना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("लॉगआउट करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_school_logo),
                            contentDescription = "लोगो",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "उ० मा० विद्यालय गंगौली",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "सिमरी, बक्सर (बिहार)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onNavigate(AppScreen.NOTICES) },
                        modifier = Modifier.testTag("dashboard_notifications_button")
                    ) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = "सूचनाएं")
                    }
                    IconButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.testTag("dashboard_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "लॉगआउट",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Student Header Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_profile_header_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = student.fullName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = "${student.studentClass} • वर्ग '${student.section}' | क्रमांक: ${student.rollNumber}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White.copy(alpha = 0.9f)
                                            )
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.2f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "संकाय: ${student.stream}",
                                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                                )
                                Text(
                                    text = "लॉगिन मोबाइल: ${student.mobileNumber}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Action buttons inside card
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onNavigate(AppScreen.ID_CARD) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_id_card_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("डिजिटल ID कार्ड", fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onNavigate(AppScreen.PROFILE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("dashboard_profile_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.25f),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("पूरा प्रोफाइल")
                                }
                            }
                        }
                    }
                }
            }

            // Today's Attendance Quick Widget
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_attendance_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isTodayMarked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "दैनिक उपस्थिति (Today's Attendance)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = todayFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isTodayMarked) "✓ आज आपकी उपस्थिति दर्ज हो चुकी है" else "• आज की उपस्थिति अभी दर्ज नहीं है",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isTodayMarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                            )
                        }

                        if (!isTodayMarked) {
                            Button(
                                onClick = {
                                    if (!controlSettings.allowStudentSelfAttendance) {
                                        Toast.makeText(context, "स्व-उपस्थिति एडमिन द्वारा बंद है। कृपया शिक्षक/एडमिन से अंकित कराएं।", Toast.LENGTH_SHORT).show()
                                    } else {
                                        onMarkAttendance { success ->
                                            if (success) {
                                                Toast.makeText(context, "उपस्थिति दर्ज की गई!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("mark_present_quick_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (controlSettings.allowStudentSelfAttendance) "उपस्थित" else "बंद")
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.tertiary)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "उपस्थित (Present)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Bihar Board 10-Year MCQ Test Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (controlSettings.allowMcqPortal) {
                                onNavigate(AppScreen.MCQ_PORTAL)
                            } else {
                                Toast.makeText(context, "MCQ टेस्ट पोर्टल एडमिन द्वारा अस्थायी रूप से बंद है।", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .testTag("dashboard_mcq_hero_banner"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SchoolNavyPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "बिहार बोर्ड MCQ टेस्ट पोर्टल",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.tertiary)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "नया",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                            Text(
                                text = "कक्षा 9, 10, 11, 12 के पिछले 10 वर्षों (2016-2025) के वस्तुनिष्ठ प्रश्न पत्र",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Button(
                            onClick = {
                                if (controlSettings.allowMcqPortal) {
                                    onNavigate(AppScreen.MCQ_PORTAL)
                                } else {
                                    Toast.makeText(context, "MCQ टेस्ट पोर्टल एडमिन द्वारा बंद है।", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("dashboard_mcq_start_button")
                        ) {
                            Text(if (controlSettings.allowMcqPortal) "टेस्ट दें" else "बंद")
                        }
                    }
                }
            }

            // 8 Feature Grid (All Student Services)
            item {
                Text(
                    text = "छात्र सेवाएं एवं सुविधाएं (Services):",
                    style = MaterialTheme.typography.titleMedium.copy(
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
                        PortalFeatureCard(
                            title = "बिहार बोर्ड MCQ टेस्ट",
                            subtitle = if (controlSettings.allowMcqPortal) "10 Years Question Papers" else "एडमिन द्वारा बंद",
                            icon = Icons.Default.Quiz,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f).testTag("feature_mcq_portal"),
                            onClick = {
                                if (controlSettings.allowMcqPortal) {
                                    onNavigate(AppScreen.MCQ_PORTAL)
                                } else {
                                    Toast.makeText(context, "MCQ टेस्ट पोर्टल एडमिन द्वारा बंद है।", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        PortalFeatureCard(
                            title = "डिजिटल पहचान पत्र",
                            subtitle = "Digital ID Card",
                            icon = Icons.Default.Badge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f).testTag("feature_id_card"),
                            onClick = { onNavigate(AppScreen.ID_CARD) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalFeatureCard(
                            title = "अंक-पत्र व परीक्षाफल",
                            subtitle = "Marksheet & Results",
                            icon = Icons.Default.Assignment,
                            color = Color(0xFF047857),
                            modifier = Modifier.weight(1f).testTag("feature_marksheets"),
                            onClick = { onNavigate(AppScreen.MARKSHEETS) }
                        )
                        PortalFeatureCard(
                            title = "प्रशस्ति पत्र सम्मान",
                            subtitle = "Appreciation Awards",
                            icon = Icons.Default.WorkspacePremium,
                            color = Color(0xFFB45309),
                            modifier = Modifier.weight(1f).testTag("feature_certificates"),
                            onClick = { onNavigate(AppScreen.APPRECIATION_CERTIFICATES) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalFeatureCard(
                            title = "विद्यालय सूचना पट्ट",
                            subtitle = "Notice Board & BSEB",
                            icon = Icons.Default.Campaign,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f).testTag("feature_notices"),
                            onClick = { onNavigate(AppScreen.NOTICES) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalFeatureCard(
                            title = "समय-सारणी व विषय",
                            subtitle = "Routine & Subjects",
                            icon = Icons.Default.Schedule,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f).testTag("feature_timetable"),
                            onClick = { onNavigate(AppScreen.TIMETABLE) }
                        )
                        PortalFeatureCard(
                            title = "उपस्थिति रिकॉर्ड",
                            subtitle = "75% Attendance Tracker",
                            icon = Icons.Default.FactCheck,
                            color = Color(0xFF0284C7),
                            modifier = Modifier.weight(1f).testTag("feature_attendance"),
                            onClick = { onNavigate(AppScreen.ATTENDANCE) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalFeatureCard(
                            title = "छुट्टी हेतु आवेदन",
                            subtitle = if (controlSettings.allowLeaveApplication) "Leave Application" else "एडमिन द्वारा बंद",
                            icon = Icons.Default.Description,
                            color = Color(0xFF7C3AED),
                            modifier = Modifier.weight(1f).testTag("feature_leave"),
                            onClick = {
                                if (controlSettings.allowLeaveApplication) {
                                    onNavigate(AppScreen.LEAVE_APPLY)
                                } else {
                                    Toast.makeText(context, "छुट्टी आवेदन सुविधा एडमिन द्वारा बंद है।", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        PortalFeatureCard(
                            title = "सहपाठी व छात्र सूची",
                            subtitle = "All Students Roster",
                            icon = Icons.Default.Groups,
                            color = Color(0xFFD97706),
                            modifier = Modifier.weight(1f).testTag("feature_roster"),
                            onClick = { onNavigate(AppScreen.STUDENT_ROSTER) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalFeatureCard(
                            title = "विद्यालय परिचय",
                            subtitle = "School Info & Staff",
                            icon = Icons.Default.School,
                            color = Color(0xFF0D9488),
                            modifier = Modifier.weight(1f).testTag("feature_school_info"),
                            onClick = { onNavigate(AppScreen.SCHOOL_INFO) }
                        )
                        PortalFeatureCard(
                            title = "छात्र प्रोफाइल",
                            subtitle = "My Profile Details",
                            icon = Icons.Default.Person,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f).testTag("feature_profile"),
                            onClick = { onNavigate(AppScreen.PROFILE) }
                        )
                    }
                }
            }

            // Live Auto-Scrolling Notice Board
            item {
                AutoScrollingNoticeBoard(
                    notices = notices,
                    viewportHeight = 175.dp,
                    onNoticeClick = { onNavigate(AppScreen.NOTICES) },
                    onViewAllClick = { onNavigate(AppScreen.NOTICES) }
                )
            }

            // School Footer Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "उच्च माध्यमिक विद्यालय, गंगौली",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "प्रखंड: सिमरी | जिला: बक्सर | राज्य: बिहार | पिन: 802130",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PortalFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(108.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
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
}
