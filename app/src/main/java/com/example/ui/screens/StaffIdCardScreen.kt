package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StaffCardOrientation
import com.example.data.model.StaffCardProfile
import com.example.data.model.StaffCardTheme
import com.example.data.model.Teacher
import com.example.ui.components.HorizontalStaffCardBack
import com.example.ui.components.HorizontalStaffCardFront
import com.example.ui.components.SchoolTopBar
import com.example.ui.components.VerticalStaffCardBack
import com.example.ui.components.VerticalStaffCardFront
import com.example.util.StaffIdCardExportHelper
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StaffIdCardScreen(
    currentTeacher: Teacher?,
    allTeachers: List<Teacher>,
    initialSelectedTeacher: Teacher?,
    isAdminMode: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var selectedStaffKey by remember(initialSelectedTeacher, currentTeacher) {
        mutableStateOf(
            initialSelectedTeacher?.mobileNumber
                ?: currentTeacher?.mobileNumber
                ?: "ADMIN"
        )
    }

    var cardProfile by remember {
        mutableStateOf(
            when {
                initialSelectedTeacher != null -> StaffCardProfile.fromTeacher(initialSelectedTeacher)
                currentTeacher != null -> StaffCardProfile.fromTeacher(currentTeacher)
                else -> StaffCardProfile.defaultAdminStaff()
            }
        )
    }

    // Keep profile synced when Admin picks another teacher from selector
    LaunchedEffect(selectedStaffKey, allTeachers) {
        if (isAdminMode) {
            if (selectedStaffKey == "ADMIN") {
                cardProfile = StaffCardProfile.defaultAdminStaff()
            } else {
                val found = allTeachers.find { it.mobileNumber == selectedStaffKey }
                if (found != null) {
                    cardProfile = StaffCardProfile.fromTeacher(found)
                }
            }
        }
    }

    var selectedTheme by remember { mutableStateOf(StaffCardTheme.ROYAL_NAVY) }
    var selectedOrientation by remember { mutableStateOf(StaffCardOrientation.VERTICAL) }
    var isCardFlipped by remember { mutableStateOf(false) }
    var customPhotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showCustomizeDialog by remember { mutableStateOf(false) }
    var exportedImageFile by remember { mutableStateOf<File?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val loaded = StaffIdCardExportHelper.loadBitmapFromUri(context, uri)
            if (loaded != null) {
                customPhotoBitmap = loaded
                Toast.makeText(context, "स्टाफ फोटो अपडेट किया गया!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "फोटो लोड नहीं हो सका", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val rotation by animateFloatAsState(
        targetValue = if (isCardFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "staff_card_flip"
    )

    if (showExportDialog && exportedImageFile != null) {
        val file = exportedImageFile!!
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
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
                    text = "स्टाफ आई-कार्ड तैयार एवं सुरक्षित! ✅",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${cardProfile.fullName} का हाई-क्वालिटी डिजिटल स्टाफ आई-कार्ड (Front & Back PNG) सफलतापूर्वक सेव हो गया है।",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "फ़ाइल: ${file.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "आकार: ${(file.length() / 1024)} KB • Print-Ready PNG",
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
                        StaffIdCardExportHelper.shareIdCardImage(context, file, cardProfile.fullName)
                    },
                    modifier = Modifier.testTag("share_exported_staff_card_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("शेयर करें")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        StaffIdCardExportHelper.openIdCardImage(context, file)
                    },
                    modifier = Modifier.testTag("open_exported_staff_card_button")
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("खोलें (View)")
                }
            }
        )
    }

    if (showCustomizeDialog) {
        StaffCustomizeDialog(
            profile = cardProfile,
            onDismiss = { showCustomizeDialog = false },
            onSave = { updated ->
                cardProfile = updated
                showCustomizeDialog = false
                Toast.makeText(context, "आई-कार्ड विवरण अपडेट हुआ!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "स्टाफ आई-कार्ड स्टूडियो",
                subtitle = "Advance Staff ID Card Designer",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("staff_id_card_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Admin Staff Switcher
                if (isAdminMode) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "स्टाफ / शिक्षक चुनें (Select Staff):",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedStaffKey == "ADMIN",
                                    onClick = { selectedStaffKey = "ADMIN" },
                                    label = { Text("प्रधानाध्यापक (Admin)") },
                                    modifier = Modifier.testTag("staff_select_admin")
                                )
                                allTeachers.forEach { teacher ->
                                    FilterChip(
                                        selected = selectedStaffKey == teacher.mobileNumber,
                                        onClick = { selectedStaffKey = teacher.mobileNumber },
                                        label = { Text(teacher.fullName) },
                                        modifier = Modifier.testTag("staff_select_${teacher.mobileNumber}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Toolbar: Flip + Orientation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { isCardFlipped = !isCardFlipped },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("flip_staff_card_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlipCameraAndroid,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCardFlipped) "अग्रभाग देखें" else "पृष्ठभाग देखें",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            selectedOrientation = if (selectedOrientation == StaffCardOrientation.VERTICAL) {
                                StaffCardOrientation.HORIZONTAL
                            } else {
                                StaffCardOrientation.VERTICAL
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("toggle_card_orientation_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewAgenda,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedOrientation == StaffCardOrientation.VERTICAL) {
                                "हॉरिजॉन्टल मोड"
                            } else {
                                "वर्टिकल मोड"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Interactive 3D Flippable Staff ID Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 14f * density
                        }
                        .clickable { isCardFlipped = !isCardFlipped }
                        .testTag("staff_id_card_preview_container"),
                    contentAlignment = Alignment.Center
                ) {
                    val photoImageBitmap = remember(customPhotoBitmap) {
                        customPhotoBitmap?.asImageBitmap()
                    }

                    if (rotation <= 90f) {
                        if (selectedOrientation == StaffCardOrientation.VERTICAL) {
                            VerticalStaffCardFront(
                                profile = cardProfile,
                                theme = selectedTheme,
                                photoBitmap = photoImageBitmap
                            )
                        } else {
                            HorizontalStaffCardFront(
                                profile = cardProfile,
                                theme = selectedTheme,
                                photoBitmap = photoImageBitmap
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.graphicsLayer { rotationY = 180f }
                        ) {
                            if (selectedOrientation == StaffCardOrientation.VERTICAL) {
                                VerticalStaffCardBack(
                                    profile = cardProfile,
                                    theme = selectedTheme
                                )
                            } else {
                                HorizontalStaffCardBack(
                                    profile = cardProfile,
                                    theme = selectedTheme
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "💡 टिप: कार्ड पर टैप करके आगे (Front) और पीछे (Back) का डिज़ाइन देखें",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Theme & Customization Studio Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "कार्ड थीम एवं रंग चुनें (Card Theme)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StaffCardTheme.entries.forEach { themeItem ->
                                val isSelected = themeItem == selectedTheme
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedTheme = themeItem }
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) themeItem.primaryDark else Color(0xFFE2E8F0),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .testTag("theme_option_${themeItem.name}"),
                                    color = if (isSelected) themeItem.badgeBg.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(themeItem.primaryDark, themeItem.primaryLight)
                                                    )
                                                )
                                                .border(1.5.dp, themeItem.accentGold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = themeItem.titleHindi,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Photo Picker + Edit Details Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_staff_photo_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (customPhotoBitmap != null) "फोटो बदलें" else "फोटो जोड़ें",
                                    fontSize = 12.sp
                                )
                            }

                            if (customPhotoBitmap != null) {
                                OutlinedButton(
                                    onClick = { customPhotoBitmap = null },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "फोटो हटाएं", modifier = Modifier.size(16.dp))
                                }
                            }

                            OutlinedButton(
                                onClick = { showCustomizeDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("customize_staff_card_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("विवरण बदलें", fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Export & Share Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val file = StaffIdCardExportHelper.exportStaffIdCardPng(
                                context = context,
                                profile = cardProfile,
                                theme = selectedTheme,
                                orientation = selectedOrientation,
                                photoBitmap = customPhotoBitmap
                            )
                            if (file != null) {
                                exportedImageFile = file
                                showExportDialog = true
                                Toast.makeText(context, "स्टाफ आई-कार्ड PNG सेव हो गया!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "आई-कार्ड सेव करने में त्रुटि", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("download_staff_id_card_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PNG डाउनलोड करें", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val file = StaffIdCardExportHelper.exportStaffIdCardPng(
                                context = context,
                                profile = cardProfile,
                                theme = selectedTheme,
                                orientation = selectedOrientation,
                                photoBitmap = customPhotoBitmap
                            )
                            if (file != null) {
                                exportedImageFile = file
                                StaffIdCardExportHelper.shareIdCardImage(context, file, cardProfile.fullName)
                            } else {
                                Toast.makeText(context, "शेयर करने में त्रुटि", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp)
                            .testTag("share_staff_id_card_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("शेयर", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffCustomizeDialog(
    profile: StaffCardProfile,
    onDismiss: () -> Unit,
    onSave: (StaffCardProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var designation by remember { mutableStateOf(profile.designation) }
    var department by remember { mutableStateOf(profile.department) }
    var classesAssigned by remember { mutableStateOf(profile.classesAssigned) }
    var employeeCode by remember { mutableStateOf(profile.employeeCode) }
    var qualification by remember { mutableStateOf(profile.qualification) }
    var bloodGroup by remember { mutableStateOf(profile.bloodGroup) }
    var emergencyContact by remember { mutableStateOf(profile.emergencyContact) }
    var validTill by remember { mutableStateOf(profile.validTill) }

    val designationPresets = listOf(
        "प्रधानाध्यापक (Principal)",
        "प्रभारी प्रधानाध्यापक",
        "व्याख्याता (PGT Lecturer)",
        "वरिष्ठ शिक्षक (Senior Teacher)",
        "सहायक शिक्षक (Asst. Teacher)",
        "प्रयोगशाला सहायक (Lab Asst.)",
        "कार्यालय लिपिक (Office Clerk)"
    )
    val bloodGroups = listOf("O+", "A+", "B+", "AB+", "O-", "A-", "B-")

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = {
            Text(
                text = "स्टाफ आई-कार्ड विवरण संपादित करें",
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
                    label = { Text("स्टाफ का पूरा नाम") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "पदनाम चुनें (Designation):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    designationPresets.forEach { preset ->
                        FilterChip(
                            selected = designation == preset,
                            onClick = { designation = preset },
                            label = { Text(preset, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = { Text("कस्टम पदनाम (Designation)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("विभाग / विषय (Subject/Dept)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = classesAssigned,
                    onValueChange = { classesAssigned = it },
                    label = { Text("नियुक्त कक्षाएं (Classes)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = employeeCode,
                    onValueChange = { employeeCode = it },
                    label = { Text("कर्मचारी कोड (Employee ID)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("शैक्षणिक योग्यता (Qualification)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "रक्त समूह (Blood Group):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    bloodGroups.forEach { bg ->
                        FilterChip(
                            selected = bloodGroup == bg,
                            onClick = { bloodGroup = bg },
                            label = { Text(bg) }
                        )
                    }
                }

                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { emergencyContact = it },
                    label = { Text("आपातकालीन संपर्क नंबर") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = validTill,
                    onValueChange = { validTill = it },
                    label = { Text("कार्ड वैधता (Valid Till)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            fullName = fullName.trim().ifBlank { profile.fullName },
                            designation = designation.trim().ifBlank { profile.designation },
                            department = department.trim().ifBlank { profile.department },
                            classesAssigned = classesAssigned.trim().ifBlank { profile.classesAssigned },
                            employeeCode = employeeCode.trim().ifBlank { profile.employeeCode },
                            qualification = qualification.trim().ifBlank { profile.qualification },
                            bloodGroup = bloodGroup,
                            emergencyContact = emergencyContact.trim().ifBlank { profile.emergencyContact },
                            validTill = validTill.trim().ifBlank { profile.validTill }
                        )
                    )
                },
                modifier = Modifier.testTag("save_staff_card_customization_button")
            ) {
                Text("अपडेट करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}
