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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolNavyPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
    registrationMessage: String?,
    isRegisterSuccess: Boolean,
    lastRegisteredMobile: String?,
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
        aadharNumber: String
    ) -> Unit,
    onNavigateToLogin: (prefilledMobile: String?) -> Unit,
    onDirectLogin: (mobile: String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("कक्षा 10") }
    var selectedStream by remember { mutableStateOf("सामान्य (General)") }
    var selectedSection by remember { mutableStateOf("A") }
    var rollNumber by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("छात्र (Male)") }
    var dob by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var villageAddress by remember { mutableStateOf("ग्राम: गंगौली, प्रखंड: सिमरी, जिला: बक्सर, बिहार") }
    var selectedCategory by remember { mutableStateOf("सामान्य (General)") }
    var selectedBloodGroup by remember { mutableStateOf("B+") }
    var aadharNumber by remember { mutableStateOf("") }

    val classList = listOf("कक्षा 9", "कक्षा 10", "कक्षा 11", "कक्षा 12")
    val streamList = listOf("विज्ञान (Science)", "कला (Arts)", "वाणिज्य (Commerce)")
    val genderList = listOf("छात्र (Male)", "छात्रा (Female)", "अन्य")
    val categoryList = listOf("सामान्य (General)", "पिछड़ा वर्ग (BC)", "अत्यंत पिछड़ा (EBC)", "अनुसूचित जाति (SC)", "अनुसूचित जनजाति (ST)")
    val sectionList = listOf("A", "B", "C")
    val bloodList = listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-")

    // Show success dialog
    if (isRegisterSuccess && lastRegisteredMobile != null) {
        AlertDialog(
            onDismissRequest = { /* force action */ },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "पंजीकरण सफल! (Registration Successful)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column {
                    Text("उच्च माध्यमिक विद्यालय गंगौली में आपका पंजीकरण सफलतापूर्वक हो गया है।")
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "आपका लॉगिन विवरण:",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• यूजरनेम: $lastRegisteredMobile",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "• पासवर्ड: $lastRegisteredMobile",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "नोट: अब आप सीधे इसी मोबाइल नंबर को डालकर लॉगिन कर सकते हैं।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onDirectLogin(lastRegisteredMobile) },
                    modifier = Modifier.testTag("dialog_direct_login_button")
                ) {
                    Text("सीधे पोर्टल में प्रवेश करें (Login Now)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onNavigateToLogin(lastRegisteredMobile) },
                    modifier = Modifier.testTag("dialog_go_to_login_button")
                ) {
                    Text("लॉगिन स्क्रीन पर जाएं")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "नया छात्र पंजीकरण",
                subtitle = "उ० मा० वि० गंगौली (सिमरी, बक्सर)",
                onBackClick = { onNavigateToLogin(null) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("register_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Notice Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "पंजीकरण के बाद लॉगिन नियम:",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            Text(
                                text = "रजिस्ट्रेशन के बाद आपका पंजीकृत मोबाइल नंबर ही यूजरनेम और पासवर्ड दोनों के रूप में मान्य होगा।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Error display if any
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

            // Section 1: शैक्षणिक विवरण (Class, Section, Roll)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "१. शैक्षणिक विवरण (Academic Details)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("कक्षा चुनें (Select Class): *", style = MaterialTheme.typography.labelMedium)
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
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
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

                        // Stream if 11th or 12th
                        if (selectedClass == "कक्षा 11" || selectedClass == "कक्षा 12") {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("संकाय चुनें (Select Stream for 11th/12th): *", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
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

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Section
                            Column(modifier = Modifier.weight(1f)) {
                                Text("वर्ग (Section):", style = MaterialTheme.typography.labelMedium)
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

                            // Roll Number
                            OutlinedTextField(
                                value = rollNumber,
                                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) rollNumber = it },
                                label = { Text("क्रमांक (Roll No)*") },
                                placeholder = { Text("उदा. 12") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("roll_number_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Section 2: व्यक्तिगत विवरण (Personal Details)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "२. व्यक्तिगत विवरण (Personal Details)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Full name
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("छात्र/छात्रा का पूरा नाम (Full Name)*") },
                            placeholder = { Text("उदा. अमित कुमार") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("full_name_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Father Name
                        OutlinedTextField(
                            value = fatherName,
                            onValueChange = { fatherName = it },
                            label = { Text("पिता का नाम (Father's Name)*") },
                            placeholder = { Text("उदा. श्री राधेश्याम पाठक") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("father_name_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mother Name
                        OutlinedTextField(
                            value = motherName,
                            onValueChange = { motherName = it },
                            label = { Text("माता का नाम (Mother's Name)") },
                            placeholder = { Text("उदा. श्रीमती कालिंदी देवी") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mother_name_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Gender
                        Text("लिंग (Gender): *", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            genderList.forEach { g ->
                                FilterChip(
                                    selected = selectedGender == g,
                                    onClick = { selectedGender = g },
                                    label = { Text(g) },
                                    modifier = Modifier.testTag("gender_${g.take(5)}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // DOB
                        OutlinedTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = { Text("जन्मतिथि (Date of Birth)") },
                            placeholder = { Text("DD/MM/YYYY (उदा. 15/07/2008)") },
                            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dob_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Category
                        Text("श्रेणी / जाति (Category):", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categoryList.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) },
                                    modifier = Modifier.testTag("cat_${cat.take(4)}")
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: मोबाइल नंबर एवं लॉगिन क्रेडेंशियल (Login Credentials)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "३. संपर्क एवं लॉगिन विवरण (Mobile & Address)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ध्यान दें: यह मोबाइल नंबर ही आपका यूजरनेम और पासवर्ड बनेगा।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Mobile number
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_mobile_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Village Address
                        OutlinedTextField(
                            value = villageAddress,
                            onValueChange = { villageAddress = it },
                            label = { Text("गाँव / टोला / पता (Village / Address)") },
                            placeholder = { Text("ग्राम: गंगौली, सिमरी, बक्सर...") },
                            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("village_address_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Blood group
                        Text("रक्त समूह (Blood Group):", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bloodList.forEach { bg ->
                                FilterChip(
                                    selected = selectedBloodGroup == bg,
                                    onClick = { selectedBloodGroup = bg },
                                    label = { Text(bg) },
                                    modifier = Modifier.testTag("bg_$bg")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Aadhar (optional)
                        OutlinedTextField(
                            value = aadharNumber,
                            onValueChange = { if (it.length <= 14) aadharNumber = it },
                            label = { Text("आधार संख्या (वैकल्पिक / Optional)") },
                            placeholder = { Text("XXXX-XXXX-XXXX") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("aadhar_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Register Submit Button
            item {
                Button(
                    onClick = {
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
                            aadharNumber
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_registration_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "पंजीकरण सुरक्षित करें (Register Now)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { onNavigateToLogin(null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_register_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("पहले से पंजीकृत हैं? लॉगिन करें")
                }
            }
        }
    }
}
