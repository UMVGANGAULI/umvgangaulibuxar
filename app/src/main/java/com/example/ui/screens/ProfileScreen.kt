package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.Student
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolNavyPrimary

@Composable
fun ProfileScreen(
    student: Student,
    onSaveProfile: (Student) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isEditing by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf(student.fullName) }
    var fatherName by remember { mutableStateOf(student.fatherName) }
    var motherName by remember { mutableStateOf(student.motherName) }
    var villageAddress by remember { mutableStateOf(student.villageAddress) }
    var bloodGroup by remember { mutableStateOf(student.bloodGroup) }
    var aadharNumber by remember { mutableStateOf(student.aadharNumber) }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "छात्र प्रोफाइल (Student Profile)",
                subtitle = "${student.studentClass} • रोल: ${student.rollNumber}",
                onBackClick = onBack,
                actions = {
                    Button(
                        onClick = {
                            if (isEditing) {
                                val updated = student.copy(
                                    fullName = fullName.trim(),
                                    fatherName = fatherName.trim(),
                                    motherName = motherName.trim(),
                                    villageAddress = villageAddress.trim(),
                                    bloodGroup = bloodGroup.trim(),
                                    aadharNumber = aadharNumber.trim()
                                )
                                onSaveProfile(updated)
                                isEditing = false
                                Toast.makeText(context, "विवरण सफलतापूर्वक अपडेट हुआ!", Toast.LENGTH_SHORT).show()
                            } else {
                                isEditing = true
                            }
                        },
                        modifier = Modifier.padding(end = 8.dp).testTag("edit_save_profile_button")
                    ) {
                        Icon(
                            imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEditing) "सहेजें" else "संशोधन करें")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("profile_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Student Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(SchoolNavyPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${student.studentClass} • वर्ग '${student.section}' | संकाय: ${student.stream}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "पंजीकृत मोबाइल (यूजरनेम): ${student.mobileNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }

            // Editable Personal & Family Details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "पारिवारिक एवं व्यक्तिगत विवरण",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (isEditing) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("पूरा नाम") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = fatherName,
                                onValueChange = { fatherName = it },
                                label = { Text("पिता का नाम") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = motherName,
                                onValueChange = { motherName = it },
                                label = { Text("माता का नाम") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = villageAddress,
                                onValueChange = { villageAddress = it },
                                label = { Text("गाँव / टोला / पता") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = bloodGroup,
                                onValueChange = { bloodGroup = it },
                                label = { Text("रक्त समूह") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = aadharNumber,
                                onValueChange = { aadharNumber = it },
                                label = { Text("आधार संख्या") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else {
                            ProfileDetailRow("पिता का नाम:", student.fatherName)
                            ProfileDetailRow("माता का नाम:", student.motherName)
                            ProfileDetailRow("लिंग:", student.gender)
                            ProfileDetailRow("जन्मतिथि:", student.dob)
                            ProfileDetailRow("जाति श्रेणी:", student.category)
                            ProfileDetailRow("रक्त समूह:", student.bloodGroup)
                            ProfileDetailRow("गाँव / पता:", student.villageAddress)
                            ProfileDetailRow("आधार कार्ड:", if (student.aadharNumber.isBlank()) "दर्ज नहीं" else student.aadharNumber)
                        }
                    }
                }
            }

            // Fixed Academic Details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "विद्यालय एवं शैक्षणिक रिकॉर्ड",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileDetailRow("विद्यालय का नाम:", "उच्च माध्यमिक विद्यालय, गंगौली")
                        ProfileDetailRow("प्रखंड एवं जिला:", "सिमरी, बक्सर (बिहार)")
                        ProfileDetailRow("कक्षा:", student.studentClass)
                        ProfileDetailRow("संकाय (Stream):", student.stream)
                        ProfileDetailRow("वर्ग (Section):", student.section)
                        ProfileDetailRow("क्रमांक (Roll No):", student.rollNumber)
                        ProfileDetailRow("सत्र:", "2025 - 2026")
                        ProfileDetailRow("लॉगिन यूजरनेम:", student.mobileNumber)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}
