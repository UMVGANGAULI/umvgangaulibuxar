package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Student
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolCreamOutline
import com.example.ui.theme.SchoolNavyPrimary
import com.example.util.AdmissionFormExportHelper

private val BiharGovtMaroon = Color(0xFF7F1D1D)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
    registrationMessage: String?,
    isRegisterSuccess: Boolean,
    lastRegisteredMobile: String?,
    lastRegisteredStudent: Student? = null,
    onRegisterSubmit: (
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
        academicSession: String,
        admissionType: String,
        religion: String,
        nationality: String,
        isDifferentlyAbled: String,
        identificationMark: String,
        apaaRId: String,
        previousSchoolName: String,
        previousClassPassed: String,
        tcNumber: String,
        tcDate: String,
        bankAccountNo: String,
        bankIfscCode: String,
        photoUriString: String
    ) -> Unit,
    onNavigateToLogin: (prefilledMobile: String?) -> Unit,
    onDirectLogin: (mobile: String) -> Unit
) {
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("कक्षा 10") }
    var selectedStream by remember { mutableStateOf("सामान्य (General)") }
    var selectedSection by remember { mutableStateOf("A") }
    var rollNumber by remember { mutableStateOf("") }
    var admissionType by remember { mutableStateOf("नवीन नामांकन (New Admission)") }
    var academicSession by remember { mutableStateOf("2025-2026") }

    var selectedGender by remember { mutableStateOf("छात्र (Male)") }
    var dob by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var villageAddress by remember { mutableStateOf("ग्राम: गंगौली, प्रखंड: सिमरी, जिला: बक्सर, बिहार") }
    var selectedCategory by remember { mutableStateOf("सामान्य (General)") }
    var selectedReligion by remember { mutableStateOf("हिन्दू (Hindu)") }
    var nationality by remember { mutableStateOf("भारतीय (Indian)") }
    var isDifferentlyAbled by remember { mutableStateOf("नहीं (No)") }
    var selectedBloodGroup by remember { mutableStateOf("B+") }
    var identificationMark by remember { mutableStateOf("") }

    var aadharNumber by remember { mutableStateOf("") }
    var apaaRId by remember { mutableStateOf("") }
    var bankAccountNo by remember { mutableStateOf("") }
    var bankIfscCode by remember { mutableStateOf("") }

    var previousSchoolName by remember { mutableStateOf("") }
    var previousClassPassed by remember { mutableStateOf("") }
    var tcNumber by remember { mutableStateOf("") }
    var tcDate by remember { mutableStateOf("") }

    var photoUriString by remember { mutableStateOf("") }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var declarationAccepted by remember { mutableStateOf(true) }

    LaunchedEffect(photoUriString) {
        if (photoUriString.isNotBlank()) {
            photoBitmap = try {
                context.contentResolver.openInputStream(Uri.parse(photoUriString))?.use {
                    BitmapFactory.decodeStream(it)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUriString = uri.toString()
        }
    }

    val classList = listOf("कक्षा 9", "कक्षा 10", "कक्षा 11", "कक्षा 12")
    val streamList = listOf("विज्ञान (Science)", "कला (Arts)", "वाणिज्य (Commerce)")
    val admissionTypes = listOf("नवीन नामांकन (New Admission)", "कक्षा प्रोन्नति (Promotion)")
    val genderList = listOf("छात्र (Male)", "छात्रा (Female)", "अन्य")
    val categoryList = listOf("सामान्य (General)", "पिछड़ा वर्ग (BC)", "अत्यंत पिछड़ा (EBC)", "अनुसूचित जाति (SC)", "अनुसूचित जनजाति (ST)")
    val religionList = listOf("हिन्दू (Hindu)", "इस्लाम (Muslim)", "सिख (Sikh)", "ईसाई (Christian)", "अन्य")
    val sectionList = listOf("A", "B", "C")
    val bloodList = listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-")

    fun buildPreviewStudent(): Student = Student(
        fullName = fullName.ifBlank { "अभ्यर्थी का नाम" },
        fatherName = fatherName.ifBlank { "---" },
        motherName = motherName.ifBlank { "---" },
        studentClass = selectedClass,
        stream = if (selectedClass == "कक्षा 9" || selectedClass == "कक्षा 10") "सामान्य (General)" else selectedStream,
        section = selectedSection,
        rollNumber = rollNumber.ifBlank { "01" },
        gender = selectedGender,
        dob = dob.ifBlank { "DD/MM/YYYY" },
        mobileNumber = mobileNumber.ifBlank { "0000000000" },
        villageAddress = villageAddress,
        category = selectedCategory,
        bloodGroup = selectedBloodGroup,
        aadharNumber = aadharNumber,
        admissionNumber = "UMVG/${academicSession.takeLast(5)}/PREVIEW",
        academicSession = academicSession,
        admissionType = admissionType,
        religion = selectedReligion,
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

    if (isRegisterSuccess && lastRegisteredMobile != null) {
        val exportTarget = lastRegisteredStudent ?: buildPreviewStudent().copy(mobileNumber = lastRegisteredMobile)
        AlertDialog(
            onDismissRequest = { /* explicit choice */ },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF047857),
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "आधिकारिक नामांकन सफल! ✅",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("बिहार सरकार शिक्षा विभाग — उच्च माध्यमिक विद्यालय (+2), गंगौली में आपका नामांकन दर्ज हो गया है।")
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (exportTarget.admissionNumber.isNotBlank()) {
                                Text(
                                    text = "प्रपत्र / नामांकन क्र०: ${exportTarget.admissionNumber}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = "• लॉगिन यूजरनेम: $lastRegisteredMobile",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "• पासवर्ड: $lastRegisteredMobile",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val file = AdmissionFormExportHelper.exportAdmissionFormPng(context, exportTarget)
                                if (file != null) {
                                    Toast.makeText(context, "आधिकारिक नामांकन प्रपत्र डाउनलोड हो गया!", Toast.LENGTH_SHORT).show()
                                    AdmissionFormExportHelper.openAdmissionFormImage(context, file)
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("download_admission_form_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("प्रपत्र डाउनलोड", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val file = AdmissionFormExportHelper.exportAdmissionFormPng(context, exportTarget)
                                if (file != null) {
                                    AdmissionFormExportHelper.shareAdmissionFormImage(context, file, exportTarget.fullName)
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("share_admission_form_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("शेयर करें", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onDirectLogin(lastRegisteredMobile) },
                    modifier = Modifier.testTag("dialog_direct_login_button")
                ) {
                    Text("सीधे पोर्टल में प्रवेश करें")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onNavigateToLogin(lastRegisteredMobile) },
                    modifier = Modifier.testTag("dialog_go_to_login_button")
                ) {
                    Text("लॉगिन पर जाएं")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SchoolTopBar(
                title = "बिहार सरकार आधिकारिक नामांकन प्रपत्र",
                subtitle = "उ० मा० वि० (+2) गंगौली • सत्र $academicSession",
                onBackClick = { onNavigateToLogin(null) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp)
                .testTag("register_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Official Bihar Government Header Sheet + Passport Photo Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
                    border = BorderStroke(1.8.dp, SchoolNavyPrimary),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BiharGovtMaroon)
                                .padding(vertical = 6.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "बिहार सरकार • शिक्षा विभाग (GOVERNMENT OF BIHAR)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color(0xFFFEF08A),
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SchoolNavyPrimary)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_school_logo),
                                    contentDescription = "विद्यालय लोगो",
                                    modifier = Modifier.size(42.dp).clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "उच्च माध्यमिक विद्यालय (+2), गंगौली",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "प्रखंड: सिमरी • जिला: बक्सर (बिहार) - 802130 | BSEB संबद्ध",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = "आधिकारिक नामांकन आवेदन प्रपत्र",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BiharGovtMaroon
                                    )
                                )
                                Text(
                                    text = "(Official School Admission Form)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "सत्र: $academicSession • मोबाइल नंबर ही छात्र लॉगिन ID व पासवर्ड होगा।",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = SchoolNavyPrimary
                                    )
                                )
                            }

                            // Passport Photo Picker Box
                            Box(
                                modifier = Modifier
                                    .size(width = 86.dp, height = 104.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.5.dp, BiharGovtMaroon, RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("admission_photo_picker"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoBitmap != null) {
                                    Image(
                                        bitmap = photoBitmap!!.asImageBitmap(),
                                        contentDescription = "छात्र पासपोर्ट फोटो",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddAPhoto,
                                            contentDescription = null,
                                            tint = BiharGovtMaroon,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "पासपोर्ट फोटो\nअपलोड करें",
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            textAlign = TextAlign.Center,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (registrationMessage != null && !isRegisterSuccess) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("register_error_banner")
                    ) {
                        Text(
                            text = registrationMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Section 1: कक्षा, संकाय एवं नामांकन विवरण
            item {
                OfficialFormSectionCard(sectionTitle = "खंड १. नामांकन कक्षा एवं संकाय विवरण (Class & Stream)") {
                    Text("नामांकन प्रकार (Admission Type):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        admissionTypes.forEach { t ->
                            FilterChip(
                                selected = admissionType == t,
                                onClick = { admissionType = t },
                                label = { Text(t, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("कक्षा चुनें (Class): *", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classList.forEach { cls ->
                            val isSelected = selectedClass == cls
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) SchoolNavyPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        selectedClass = cls
                                        if (cls == "कक्षा 9" || cls == "कक्षा 10") {
                                            selectedStream = "सामान्य (General)"
                                        } else if (selectedStream == "सामान्य (General)") {
                                            selectedStream = "विज्ञान (Science)"
                                        }
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("class_chip_${cls.replace(" ", "_")}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cls,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }

                    if (selectedClass == "कक्षा 11" || selectedClass == "कक्षा 12") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("संकाय (Stream for +2): *", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            streamList.forEach { str ->
                                FilterChip(
                                    selected = selectedStream == str,
                                    onClick = { selectedStream = str },
                                    label = { Text(str) },
                                    modifier = Modifier.testTag("stream_${str.take(6)}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("वर्ग (Section):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                sectionList.forEach { sec ->
                                    FilterChip(
                                        selected = selectedSection == sec,
                                        onClick = { selectedSection = sec },
                                        label = { Text(sec) },
                                        modifier = Modifier.testTag("section_$sec")
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = rollNumber,
                            onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) rollNumber = it },
                            label = { Text("क्रमांक (Roll)*") },
                            placeholder = { Text("उदा. 12") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("roll_number_input"),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // Section 2: छात्र / छात्रा का व्यक्तिगत विवरण
            item {
                OfficialFormSectionCard(sectionTitle = "खंड २. छात्र / छात्रा का व्यक्तिगत विवरण (Personal Details)") {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("छात्र/छात्रा का पूरा नाम (Full Name)*") },
                        placeholder = { Text("उदा. अमित कुमार पाठक") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("full_name_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = fatherName,
                        onValueChange = { fatherName = it },
                        label = { Text("पिता / अभिभावक का नाम (Father's Name)*") },
                        placeholder = { Text("उदा. श्री राधेश्याम पाठक") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("father_name_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = motherName,
                        onValueChange = { motherName = it },
                        label = { Text("माता का नाम (Mother's Name)") },
                        placeholder = { Text("उदा. श्रीमती कालिंदी देवी") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("mother_name_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("लिंग (Gender): *", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        genderList.forEach { g ->
                            FilterChip(
                                selected = selectedGender == g,
                                onClick = { selectedGender = g },
                                label = { Text(g, fontSize = 12.sp) },
                                modifier = Modifier.testTag("gender_${g.take(5)}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("जन्मतिथि (Date of Birth)") },
                        placeholder = { Text("DD/MM/YYYY (उदा. 15/07/2008)") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dob_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("कोटि / श्रेणी (Category):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categoryList.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 11.5.sp) },
                                modifier = Modifier.testTag("cat_${cat.take(4)}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("धर्म (Religion):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        religionList.forEach { rel ->
                            FilterChip(
                                selected = selectedReligion == rel,
                                onClick = { selectedReligion = rel },
                                label = { Text(rel, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nationality,
                            onValueChange = { nationality = it },
                            label = { Text("राष्ट्रीयता") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = identificationMark,
                            onValueChange = { identificationMark = it },
                            label = { Text("पहचान चिह्न (Mole/Mark)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("दिव्यांगता (Differently Abled):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("नहीं (No)", "हाँ (Yes)").forEach { opt ->
                            FilterChip(
                                selected = isDifferentlyAbled == opt,
                                onClick = { isDifferentlyAbled = opt },
                                label = { Text(opt, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("रक्त समूह (Blood Group):", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        bloodList.forEach { bg ->
                            FilterChip(
                                selected = selectedBloodGroup == bg,
                                onClick = { selectedBloodGroup = bg },
                                label = { Text(bg, fontSize = 11.5.sp) },
                                modifier = Modifier.testTag("bg_$bg")
                            )
                        }
                    }
                }
            }

            // Section 3: आधार, अपार एवं बैंक DBT विवरण
            item {
                OfficialFormSectionCard(sectionTitle = "खंड ३. आधार, अपार एवं बैंक DBT विवरण (मेधासॉफ्ट मानक)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = aadharNumber,
                            onValueChange = { if (it.length <= 14) aadharNumber = it },
                            label = { Text("आधार संख्या") },
                            placeholder = { Text("XXXX-XXXX-XXXX") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("aadhar_input"),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = apaaRId,
                            onValueChange = { if (it.length <= 16) apaaRId = it },
                            label = { Text("APAAR / PEN ID") },
                            placeholder = { Text("वैकल्पिक") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bankAccountNo,
                            onValueChange = { if (it.length <= 20 && it.all { c -> c.isDigit() }) bankAccountNo = it },
                            label = { Text("बैंक खाता संख्या (DBT)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = bankIfscCode,
                            onValueChange = { if (it.length <= 11) bankIfscCode = it.uppercase() },
                            label = { Text("IFSC कोड") },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // Section 4: पूर्व विद्यालय एवं TC / SLC विवरण
            item {
                OfficialFormSectionCard(sectionTitle = "खंड ४. पूर्व विद्यालय एवं TC / SLC विवरण (Previous School)") {
                    OutlinedTextField(
                        value = previousSchoolName,
                        onValueChange = { previousSchoolName = it },
                        label = { Text("पूर्व विद्यालय का नाम (Previous School Name)") },
                        placeholder = { Text("उदा. मध्य विद्यालय, गंगौली") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = previousClassPassed,
                            onValueChange = { previousClassPassed = it },
                            label = { Text("उत्तीर्ण कक्षा") },
                            placeholder = { Text("उदा. कक्षा 8 / 9") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = tcNumber,
                            onValueChange = { tcNumber = it },
                            label = { Text("TC / SLC संख्या") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = tcDate,
                            onValueChange = { tcDate = it },
                            label = { Text("TC दिनांक") },
                            placeholder = { Text("DD/MM/YY") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // Section 5: स्थायी पता एवं लॉगिन मोबाइल नंबर
            item {
                OfficialFormSectionCard(sectionTitle = "खंड ५. स्थायी पता एवं लॉगिन मोबाइल विवरण (Address & Login)") {
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = {
                            if (it.length <= 10 && it.all { c -> c.isDigit() }) mobileNumber = it
                        },
                        label = { Text("पंजीकृत मोबाइल नंबर (10 अंक)*") },
                        placeholder = { Text("उदा. 9876543210") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        trailingIcon = {
                            Text(
                                text = "${mobileNumber.length}/10",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(end = 8.dp),
                                color = if (mobileNumber.length == 10) MaterialTheme.colorScheme.primary else Color.Gray
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("register_mobile_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "नोट: यही मोबाइल नंबर छात्र लॉगिन यूजरनेम व पासवर्ड दोनों रहेगा।",
                        style = MaterialTheme.typography.labelSmall,
                        color = BiharGovtMaroon
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = villageAddress,
                        onValueChange = { villageAddress = it },
                        label = { Text("स्थायी पता (ग्राम, टोला, पोस्ट, प्रखंड, जिला, बिहार)") },
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().testTag("village_address_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Section 6: अभिभावक घोषणा एवं नियम
            item {
                OfficialFormSectionCard(sectionTitle = "खंड ६. छात्र एवं अभिभावक की आधिकारिक घोषणा (Declaration)") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { declarationAccepted = !declarationAccepted },
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = declarationAccepted,
                            onCheckedChange = { declarationAccepted = it },
                            modifier = Modifier.testTag("admission_declaration_checkbox")
                        )
                        Text(
                            text = "मैं/हम घोषित करते हैं कि इस नामांकन प्रपत्र में दर्ज सभी विवरण सत्य हैं तथा बिहार सरकार शिक्षा विभाग के 75% उपस्थिति व अनुशासन नियमों का पूर्ण पालन किया जाएगा।",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            // Submit & Official Form Preview/Download Buttons
            item {
                Button(
                    onClick = {
                        if (!declarationAccepted) {
                            Toast.makeText(context, "कृपया खंड ६ में आधिकारिक घोषणा को स्वीकार करें।", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        onRegisterSubmit(
                            fullName,
                            fatherName,
                            motherName,
                            selectedClass,
                            selectedStream,
                            selectedSection,
                            rollNumber,
                            selectedGender,
                            dob,
                            mobileNumber,
                            villageAddress,
                            selectedCategory,
                            selectedBloodGroup,
                            aadharNumber,
                            academicSession,
                            admissionType,
                            selectedReligion,
                            nationality,
                            isDifferentlyAbled,
                            identificationMark,
                            apaaRId,
                            previousSchoolName,
                            previousClassPassed,
                            tcNumber,
                            tcDate,
                            bankAccountNo,
                            bankIfscCode,
                            photoUriString
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_registration_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BiharGovtMaroon)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "आधिकारिक नामांकन प्रपत्र जमा करें (Submit Form)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val file = AdmissionFormExportHelper.exportAdmissionFormPng(context, buildPreviewStudent())
                        if (file != null) {
                            Toast.makeText(context, "बिहार सरकार नामांकन प्रपत्र तैयार है!", Toast.LENGTH_SHORT).show()
                            AdmissionFormExportHelper.openAdmissionFormImage(context, file)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_official_admission_form_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("आधिकारिक प्रपत्र पूर्वावलोकन / डाउनलोड (Print PNG)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = { onNavigateToLogin(null) },
                    modifier = Modifier.fillMaxWidth().testTag("cancel_register_button")
                ) {
                    Text("पहले से नामांकित हैं? लॉगिन पर वापस जाएं")
                }
            }
        }
    }
}

@Composable
private fun OfficialFormSectionCard(
    sectionTitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SchoolCreamOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SchoolNavyPrimary.copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Column(modifier = Modifier.padding(14.dp)) {
                content()
            }
        }
    }
}
