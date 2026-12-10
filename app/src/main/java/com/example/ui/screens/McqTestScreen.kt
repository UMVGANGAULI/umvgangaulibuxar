package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.data.model.BsebSubject
import com.example.data.model.BsebYearPaper
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolNavyPrimary
import com.example.util.McqPaperDownloadHelper
import kotlinx.coroutines.delay

@Composable
fun McqTestScreen(
    studentClass: String,
    subject: BsebSubject?,
    paper: BsebYearPaper?,
    answers: Map<Int, String>,
    onSelectAnswer: (Int, String) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit
) {
    if (paper == null || paper.questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("कोई प्रश्न पत्र उपलब्ध नहीं है।")
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var timeRemainingSeconds by remember { mutableIntStateOf(paper.durationMinutes * 60) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // Timer countdown
    LaunchedEffect(Unit) {
        while (timeRemainingSeconds > 0) {
            delay(1000L)
            timeRemainingSeconds--
        }
        // Auto submit if time expires
        onSubmit()
    }

    val minutes = timeRemainingSeconds / 60
    val seconds = timeRemainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    val currentQuestion = paper.questions[currentIndex]
    val selectedOption = answers[currentIndex]

    // Exit confirmation dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("टेस्ट समाप्त करें?") },
            text = { Text("क्या आप इस टेस्ट को बीच में छोड़कर वापस जाना चाहते हैं? आपकी प्रगति सुरक्षित नहीं होगी।") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onCancel()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("हाँ, बाहर निकलें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("टेस्ट जारी रखें")
                }
            }
        )
    }

    // Submit confirmation dialog
    if (showSubmitDialog) {
        val answeredCount = answers.size
        val totalCount = paper.questions.size
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("उत्तर पत्र सबमिट करें?") },
            text = {
                Column {
                    Text("आपने $totalCount में से $answeredCount प्रश्नों के उत्तर दिए हैं।")
                    if (answeredCount < totalCount) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${totalCount - answeredCount} प्रश्नों के उत्तर अभी शेष हैं।",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("क्या आप अपना परीक्षा परिणाम देखना चाहते हैं?")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmit()
                    },
                    modifier = Modifier.testTag("dialog_confirm_submit_test")
                ) {
                    Text("हाँ, सबमिट करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("समीक्षा करें")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "${subject?.nameHindi ?: "MCQ"} (${paper.year})",
                subtitle = "$studentClass • ${paper.shift}",
                onBackClick = { showExitDialog = true },
                actions = {
                    val ctx = LocalContext.current
                    if (subject != null) {
                        IconButton(
                            onClick = {
                                val saved = McqPaperDownloadHelper.downloadAndSavePaper(ctx, studentClass, subject, paper)
                                if (saved != null) {
                                    Toast.makeText(ctx, "प्रश्न पत्र सफलतापूर्वक डाउनलोड हुआ!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(ctx, "डाउनलोड विफल रहा", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("download_test_screen_paper_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "प्रश्न पत्र डाउनलोड करें",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Timer Badge
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (timeRemainingSeconds < 120) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "समय",
                            tint = if (timeRemainingSeconds < 120) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = timeFormatted,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (timeRemainingSeconds < 120) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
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
                .testTag("mcq_test_screen"),
            contentPadding = PaddingValues(top = 10.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Question Palette Navigation
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "प्रश्न संख्या: ${currentIndex + 1} / ${paper.questions.size}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "उत्तर दिए गए: ${answers.size} / ${paper.questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(paper.questions.size) { idx ->
                            val isAnswered = answers.containsKey(idx)
                            val isCurrent = idx == currentIndex
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            isAnswered -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .clickable { currentIndex = idx }
                                    .testTag("jump_question_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isCurrent || isAnswered) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Question Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SchoolNavyPrimary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "प्र० ${currentIndex + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SchoolNavyPrimary
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentQuestion.questionHindi,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                if (currentQuestion.questionEnglish != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentQuestion.questionEnglish,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 Options (A, B, C, D)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val options = listOf(
                        "A" to currentQuestion.optionA,
                        "B" to currentQuestion.optionB,
                        "C" to currentQuestion.optionC,
                        "D" to currentQuestion.optionD
                    )

                    options.forEach { (key, value) ->
                        val isSelected = selectedOption == key
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectAnswer(currentIndex, key) }
                                .testTag("mcq_option_$key"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "($key)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier.weight(1f)
                                )

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation & Submit controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Previous Button
                    OutlinedButton(
                        onClick = {
                            if (currentIndex > 0) currentIndex--
                        },
                        enabled = currentIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mcq_prev_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("पिछला")
                    }

                    // Next or Submit Button
                    if (currentIndex < paper.questions.size - 1) {
                        Button(
                            onClick = { currentIndex++ },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mcq_next_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("अगला")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Button(
                            onClick = { showSubmitDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mcq_finish_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("सबमिट करें")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Floating Submit Anytime
                OutlinedButton(
                    onClick = { showSubmitDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mcq_direct_submit_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("परीक्षा समाप्त एवं सबमिट करें")
                }
            }
        }
    }
}
