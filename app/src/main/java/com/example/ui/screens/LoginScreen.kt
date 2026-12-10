package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.AppControlSettings
import com.example.data.model.SchoolNotice
import com.example.ui.components.AutoScrollingNoticeBoard
import com.example.ui.components.InstallShareAppDialog
import com.example.ui.components.SchoolBannerCard
import com.example.ui.theme.SchoolCreamBackground
import com.example.ui.theme.SchoolCreamCanvas
import com.example.ui.theme.SchoolCreamCard
import com.example.ui.theme.SchoolCreamOutline

@Composable
fun LoginScreen(
    loginError: String?,
    lastRegisteredMobile: String?,
    publishedNotices: List<SchoolNotice> = emptyList(),
    controlSettings: AppControlSettings = AppControlSettings(),
    onLoginClick: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToTeacherRegister: () -> Unit,
    onQuickDemoLogin: (String) -> Unit,
    onOpenRoster: () -> Unit,
    onOpenSchoolInfo: () -> Unit,
    onOpenPublicResults: () -> Unit,
    onOpenNotices: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedRoleIndex by remember { mutableIntStateOf(0) }
    var previousRoleIndex by remember { mutableIntStateOf(0) }
    val roles = listOf("छात्र (Student)", "शिक्षक (Teacher)", "प्रशासक (Admin)")

    var username by remember { mutableStateOf(lastRegisteredMobile ?: "") }
    var password by remember { mutableStateOf(lastRegisteredMobile ?: "") }
    var isAdminUserIdVisible by remember { mutableStateOf(false) }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var showInstallAppDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    if (showInstallAppDialog) {
        InstallShareAppDialog(onDismiss = { showInstallAppDialog = false })
    }

    LaunchedEffect(selectedRoleIndex) {
        if (selectedRoleIndex == 2 || previousRoleIndex == 2) {
            username = ""
            password = ""
            isAdminUserIdVisible = false
            isPasswordVisible = false
        }
        previousRoleIndex = selectedRoleIndex
    }

    LaunchedEffect(lastRegisteredMobile) {
        if (selectedRoleIndex != 2 && !lastRegisteredMobile.isNullOrBlank()) {
            username = lastRegisteredMobile
            password = lastRegisteredMobile
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("login_screen"),
        color = SchoolCreamBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SchoolCreamCanvas,
                            SchoolCreamBackground,
                            Color(0xFFFFF4DC)
                        )
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    SchoolBannerCard()
                }

                // Live Down-to-Up Auto-Scrolling Notice Board
                item {
                    AutoScrollingNoticeBoard(
                        notices = publishedNotices,
                        viewportHeight = 165.dp,
                        onNoticeClick = { onOpenNotices() },
                        onViewAllClick = onOpenNotices
                    )
                }

                // Role Selector Tabs (Student / Teacher / Admin)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SchoolCreamCard),
                        border = BorderStroke(1.dp, SchoolCreamOutline.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            TabRow(
                                selectedTabIndex = selectedRoleIndex,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clip(RoundedCornerShape(12.dp))
                            ) {
                                roles.forEachIndexed { index, roleName ->
                                    Tab(
                                        selected = selectedRoleIndex == index,
                                        onClick = { selectedRoleIndex = index },
                                        text = {
                                            Text(
                                                text = roleName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selectedRoleIndex == index) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        modifier = Modifier.testTag("role_tab_$index")
                                    )
                                }
                            }
                        }
                    }
                }

                // Login Box Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SchoolCreamCard),
                        border = BorderStroke(1.dp, SchoolCreamOutline.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = when (selectedRoleIndex) {
                                        0 -> "छात्र लॉगिन (Student Login)"
                                        1 -> "शिक्षक लॉगिन (Teacher Login)"
                                        else -> "प्रशासक लॉगिन (Admin Login)"
                                    },
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedRoleIndex == 2) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                                    )
                                )
                                Text(
                                    text = when (selectedRoleIndex) {
                                        0 -> "कक्षा 9वीं, 10वीं, 11वीं एवं 12वीं"
                                        1 -> "विषय शिक्षक (Subject Lockdown Portal)"
                                        else -> "पूर्ण प्रशासनिक नियंत्रण (Super Admin)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (selectedRoleIndex == 2) {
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
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Help Tip box
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedRoleIndex == 2) Color(0xFFFEE2E2)
                                else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (selectedRoleIndex == 2) Icons.Default.Lock else Icons.Default.Info,
                                    contentDescription = "निर्देश",
                                    tint = if (selectedRoleIndex == 2) Color(0xFFDC2626) else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (selectedRoleIndex) {
                                        0 -> "निर्देश: छात्र का यूजरनेम और पासवर्ड दोनों 10 अंकों का पंजीकृत मोबाइल नंबर है।"
                                        1 -> "निर्देश: शिक्षक का यूजरनेम और पासवर्ड मोबाइल नंबर है। केवल नियुक्त विषय ही खुलेगा।"
                                        else -> "प्रशासक सुरक्षा: कृपया अपना गोपनीय एडमिन यूजर ID और पासवर्ड स्वयं दर्ज करें।"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (selectedRoleIndex == 2) Color(0xFF991B1B) else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Username input
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = {
                                Text(if (selectedRoleIndex == 2) "एडमिन यूजर ID (Admin User ID)" else "यूजरनेम (पंजीकृत मोबाइल नंबर)")
                            },
                            placeholder = {
                                Text(if (selectedRoleIndex == 2) "गोपनीय एडमिन ID दर्ज करें" else "उदा. 9876543210")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (selectedRoleIndex == 2) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                    contentDescription = null
                                )
                            },
                            trailingIcon = if (selectedRoleIndex == 2) {
                                {
                                    IconButton(
                                        onClick = { isAdminUserIdVisible = !isAdminUserIdVisible },
                                        modifier = Modifier.testTag("toggle_admin_id_visibility")
                                    ) {
                                        Icon(
                                            imageVector = if (isAdminUserIdVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "एडमिन ID दिखाएं/छुपाएं"
                                        )
                                    }
                                }
                            } else null,
                            visualTransformation = if (selectedRoleIndex == 2 && !isAdminUserIdVisible) {
                                PasswordVisualTransformation()
                            } else {
                                VisualTransformation.None
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (selectedRoleIndex == 2) KeyboardType.NumberPassword else KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Password input
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = {
                                Text(if (selectedRoleIndex == 2) "एडमिन पासवर्ड (Admin Password)" else "पासवर्ड (पंजीकृत मोबाइल नंबर)")
                            },
                            placeholder = {
                                Text(if (selectedRoleIndex == 2) "गोपनीय पासवर्ड दर्ज करें" else "वही 10 अंकों का मोबाइल नंबर")
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { isPasswordVisible = !isPasswordVisible },
                                    modifier = Modifier.testTag("toggle_password_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "पासवर्ड दिखाएं/छुपाएं"
                                    )
                                }
                            },
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    onLoginClick(username, password)
                                }
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Sync password button for mobile login
                        if (selectedRoleIndex != 2 && username.isNotEmpty() && password != username) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { password = username },
                                    modifier = Modifier.testTag("sync_password_button")
                                ) {
                                    Text("पासवर्ड में भी यही नंबर भरें", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        // Error message
                        if (loginError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("login_error_card")
                            ) {
                                Text(
                                    text = loginError,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onLoginClick(username, password)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedRoleIndex == 2) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (selectedRoleIndex == 2) "एडमिन लॉगिन (Enter Super Admin)" else "लॉगिन करें (Login)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Registration buttons
                        Text(
                            text = "नया खाता? अभी पंजीकरण करें:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (controlSettings.allowStudentRegistration) {
                                        onNavigateToRegister()
                                    } else {
                                        Toast.makeText(context, "छात्र पंजीकरण एडमिन द्वारा अस्थायी रूप से बंद है।", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("navigate_register_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (controlSettings.allowStudentRegistration) "छात्र पंजीकरण" else "छात्र पंजीकरण (बंद)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (controlSettings.allowTeacherRegistration) {
                                        onNavigateToTeacherRegister()
                                    } else {
                                        Toast.makeText(context, "शिक्षक पंजीकरण एडमिन द्वारा अस्थायी रूप से बंद है।", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("navigate_teacher_register_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (controlSettings.allowTeacherRegistration) "शिक्षक पंजीकरण" else "शिक्षक पंजीकरण (बंद)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Demo Accounts to test
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "त्वरित परीक्षण लॉगिन (Demo Logins):",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onQuickDemoLogin("9876543210") },
                                modifier = Modifier.weight(1f).testTag("demo_student_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("अमित (छात्र)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text("9876543210", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            OutlinedButton(
                                onClick = { onQuickDemoLogin("9876500010") },
                                modifier = Modifier.weight(1f).testTag("demo_teacher_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("मुकेश (गणित शिक्षक)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text("9876500010", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation & Info Links
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedButton(
                        onClick = {
                            if (controlSettings.allowPublicResults) {
                                onOpenPublicResults()
                            } else {
                                Toast.makeText(context, "सार्वजनिक परिणाम पोर्टल एडमिन द्वारा अस्थायी रूप से बंद है।", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_public_results_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (controlSettings.allowPublicResults) {
                                "सार्वजनिक परीक्षा परिणाम देखें (Public Results)"
                            } else {
                                "सार्वजनिक परिणाम (एडमिन द्वारा बंद)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { showInstallAppDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_install_share_app_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.InstallMobile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ऐप इंस्टॉल / शेयर करें (Install & Share App)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(onClick = onOpenRoster) {
                            Icon(imageVector = Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("नामांकित विद्यार्थी सूची")
                        }
                        TextButton(onClick = onOpenSchoolInfo) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("विद्यालय परिचय")
                        }
                    }
                }
            }
            }
        }
    }
}
