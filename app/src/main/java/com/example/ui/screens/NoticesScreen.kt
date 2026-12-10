package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolNotice
import com.example.ui.components.AutoScrollingNoticeBoard
import com.example.ui.components.SchoolTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoticesScreen(
    notices: List<SchoolNotice>,
    isAdmin: Boolean = false,
    onCreateNotice: (
        title: String,
        category: String,
        description: String,
        dateLabel: String,
        isImportant: Boolean,
        isPublished: Boolean
    ) -> Unit = { _, _, _, _, _, _ -> },
    onTogglePublish: (SchoolNotice) -> Unit = {},
    onDeleteNotice: (SchoolNotice) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("सभी") }
    var selectedDetailNotice by remember { mutableStateOf<SchoolNotice?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var noticeToDelete by remember { mutableStateOf<SchoolNotice?>(null) }

    val categories = listOf(
        "सभी",
        "परीक्षा (Exams)",
        "उपस्थिति (Attendance)",
        "योजना (Scholarship)",
        "शैक्षणिक (Academic)",
        "अवकाश (Holiday)",
        "सामान्य (General)"
    )

    val liveTickerNotices = remember(notices) {
        notices.filter { it.isPublished }
    }

    val filteredNotices = remember(selectedCategory, notices, isAdmin) {
        val visibleBase = if (isAdmin) notices else notices.filter { it.isPublished }
        if (selectedCategory == "सभी") visibleBase
        else visibleBase.filter { it.category.contains(selectedCategory.take(4)) }
    }

    selectedDetailNotice?.let { detail ->
        AlertDialog(
            onDismissRequest = { selectedDetailNotice = null },
            icon = {
                Icon(
                    imageVector = if (detail.isImportant) Icons.Default.NotificationImportant else Icons.Default.Campaign,
                    contentDescription = null,
                    tint = if (detail.isImportant) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${detail.category} • ${detail.date}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = detail.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = { selectedDetailNotice = null }) {
                    Text("बंद करें")
                }
            }
        )
    }

    noticeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { noticeToDelete = null },
            title = { Text("सूचना हटाएं?") },
            text = { Text("क्या आप सूचना '${target.title}' को हमेशा के लिए हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNotice(target)
                        noticeToDelete = null
                        Toast.makeText(context, "सूचना हटा दी गई", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { noticeToDelete = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    if (showCreateDialog) {
        PublishNoticeDialog(
            onDismiss = { showCreateDialog = false },
            onPublish = { title, cat, desc, dateLbl, imp, pub ->
                onCreateNotice(title, cat, desc, dateLbl, imp, pub)
                showCreateDialog = false
                Toast.makeText(
                    context,
                    if (pub) "नई सूचना पब्लिक कर दी गई!" else "सूचना ड्राफ्ट में सुरक्षित हुई",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "विद्यालय सूचना पट्ट",
                subtitle = "Live Auto-Scrolling Notice Board",
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("नई सूचना प्रकाशित करें") },
                    modifier = Modifier.testTag("notices_screen_publish_fab")
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("notices_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Down-to-Up Auto-Scrolling Live Notice Board
            item {
                AutoScrollingNoticeBoard(
                    notices = liveTickerNotices,
                    viewportHeight = 220.dp,
                    scrollSpeedDpPerSec = 30f,
                    onNoticeClick = { selectedDetailNotice = it }
                )
            }

            // Category Filter Chips
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("notice_filter_${cat.take(4)}")
                        )
                    }
                }
            }

            items(filteredNotices, key = { it.id }) { notice ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notice_item_${notice.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (notice.isImportant) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (notice.isImportant) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.primary
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = notice.category,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Text(
                                text = notice.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            if (notice.isImportant) {
                                Icon(
                                    imageVector = Icons.Default.NotificationImportant,
                                    contentDescription = "महत्वपूर्ण",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = notice.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (notice.isPublished) Icons.Default.Public else Icons.Default.PublicOff,
                                        contentDescription = null,
                                        tint = if (notice.isPublished) Color(0xFF047857) else Color(0xFFB45309),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (notice.isPublished) "पब्लिक है" else "ड्राफ्ट",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (notice.isPublished) Color(0xFF047857) else Color(0xFFB45309)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { onTogglePublish(notice) }) {
                                        Text(if (notice.isPublished) "रोकें" else "पब्लिक करें")
                                    }
                                    IconButton(onClick = { noticeToDelete = notice }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "सूचना हटाएं",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublishNoticeDialog(
    onDismiss: () -> Unit,
    onPublish: (
        title: String,
        category: String,
        description: String,
        dateLabel: String,
        isImportant: Boolean,
        isPublished: Boolean
    ) -> Unit
) {
    val today = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf(today) }
    var selectedCategory by remember { mutableStateOf("परीक्षा (Exams)") }
    var isImportant by remember { mutableStateOf(true) }
    var isPublished by remember { mutableStateOf(true) }

    val categories = listOf(
        "परीक्षा (Exams)",
        "उपस्थिति (Attendance)",
        "योजना (Scholarship)",
        "शैक्षणिक (Academic)",
        "अवकाश (Holiday)",
        "सामान्य (General)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("नई सूचना प्रकाशित करें", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("सूचना का शीर्षक (Title)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_notice_title_input")
                )

                Text(
                    text = "श्रेणी चुनें (Category):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("सूचना का विस्तृत विवरण (Description)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_notice_desc_input")
                )

                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text("दिनांक / लेबल (Date)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("अति महत्वपूर्ण (Highlight)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(checked = isImportant, onCheckedChange = { isImportant = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("तुरंत पब्लिक बोर्ड पर चलाएं", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPublish(title, selectedCategory, description, dateLabel, isImportant, isPublished)
                },
                enabled = title.isNotBlank() && description.isNotBlank(),
                modifier = Modifier.testTag("confirm_publish_notice_button")
            ) {
                Text(if (isPublished) "प्रकाशित करें" else "ड्राफ्ट सेव करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}
