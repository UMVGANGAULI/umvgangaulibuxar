package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SchoolTopBar
import com.example.ui.theme.SchoolNavyPrimary

data class PeriodSchedule(
    val period: String,
    val time: String,
    val subject: String,
    val teacher: String,
    val room: String = "कमरा नं० 4"
)

@Composable
fun TimetableScreen(
    currentClass: String,
    onBack: () -> Unit
) {
    val classes = listOf("कक्षा 9", "कक्षा 10", "कक्षा 11", "कक्षा 12")
    var selectedClassIndex by remember {
        mutableIntStateOf(
            classes.indexOf(currentClass).let { if (it >= 0) it else 1 }
        )
    }

    val selectedClass = classes[selectedClassIndex]

    val periods = remember(selectedClass) {
        when (selectedClass) {
            "कक्षा 12" -> listOf(
                PeriodSchedule("प्रार्थना सभा", "09:00 - 09:30", "चेतना सत्र व राष्ट्रगान", "समस्त शिक्षक", "विद्यालय प्रांगण"),
                PeriodSchedule("प्रथम घंटी", "09:30 - 10:15", "भौतिकी (Physics) / इतिहास", "प्रो० आर० के० सिंह", "कक्ष - 12A"),
                PeriodSchedule("द्वितीय घंटी", "10:15 - 11:00", "रसायन विज्ञान (Chemistry) / भूगोल", "डॉ० वी० पी० ओझा", "कक्ष - 12A"),
                PeriodSchedule("तृतीय घंटी", "11:00 - 11:45", "गणित (Maths) / जीवविज्ञान", "श्री एस० के० मिश्र", "कक्ष - 12A"),
                PeriodSchedule("चतुर्थ घंटी", "11:45 - 12:30", "हिंदी (Hindi Compulsory)", "श्रीमती अनुपमा देवी", "कक्ष - 12A"),
                PeriodSchedule("मध्याह्न", "12:30 - 01:15", "भोजनावकाश (Lunch Break)", "---", "प्रांगण"),
                PeriodSchedule("पंचम घंटी", "01:15 - 02:00", "अंग्रेजी (English Core)", "श्री दीपक चौबे", "कक्ष - 12A"),
                PeriodSchedule("षष्ठ घंटी", "02:00 - 02:45", "विज्ञान प्रयोगशाला (Practical Lab)", "प्रयोगशाला प्रभारी", "साइंस लैब"),
                PeriodSchedule("सप्तम घंटी", "02:45 - 03:30", "ICT कम्प्यूटर प्रशिक्षण", "श्री पंकज कुमार", "कम्प्यूटर लैब"),
                PeriodSchedule("समापन", "03:30 - 04:00", "खेलकूद एवं राष्ट्रीय गान", "शारीरिक शिक्षक", "खेल मैदान")
            )
            "कक्षा 11" -> listOf(
                PeriodSchedule("प्रार्थना सभा", "09:00 - 09:30", "चेतना सत्र व सामान्य ज्ञान", "समस्त शिक्षक", "विद्यालय प्रांगण"),
                PeriodSchedule("प्रथम घंटी", "09:30 - 10:15", "गणित / गृह विज्ञान", "श्री एस० के० मिश्र", "कक्ष - 11A"),
                PeriodSchedule("द्वितीय घंटी", "10:15 - 11:00", "भौतिकी / राजनीति शास्त्र", "प्रो० आर० के० सिंह", "कक्ष - 11A"),
                PeriodSchedule("तृतीय घंटी", "11:00 - 11:45", "रसायन / अर्थशास्त्र", "डॉ० वी० पी० ओझा", "कक्ष - 11A"),
                PeriodSchedule("चतुर्थ घंटी", "11:45 - 12:30", "अंग्रेजी (English)", "श्री दीपक चौबे", "कक्ष - 11A"),
                PeriodSchedule("मध्याह्न", "12:30 - 01:15", "भोजनावकाश", "---", "प्रांगण"),
                PeriodSchedule("पंचम घंटी", "01:15 - 02:00", "हिंदी (Hindi)", "श्रीमती अनुपमा देवी", "कक्ष - 11A"),
                PeriodSchedule("षष्ठ घंटी", "02:00 - 02:45", "पुस्तकालय अध्ययन (Library)", "लाइब्रेरियन", "लाइब्रेरी रूम"),
                PeriodSchedule("समापन", "02:45 - 03:30", "खेलकूद एवं सह-पाठ्यक्रम", "शारीरिक शिक्षक", "खेल मैदान")
            )
            "कक्षा 10" -> listOf(
                PeriodSchedule("प्रार्थना सभा", "09:00 - 09:30", "चेतना सत्र, राष्ट्रगान व सुविचार", "समस्त शिक्षक", "विद्यालय प्रांगण"),
                PeriodSchedule("प्रथम घंटी", "09:30 - 10:15", "गणित (Mathematics)", "श्री मुकेश कुमार वर्मा", "कक्ष - 10A"),
                PeriodSchedule("द्वितीय घंटी", "10:15 - 11:00", "विज्ञान (Science - भौतिकी/रसायन)", "श्री अभय कुमार पाठक", "कक्ष - 10A"),
                PeriodSchedule("तृतीय घंटी", "11:00 - 11:45", "सामाजिक विज्ञान (Social Studies)", "श्री धनंजय सिंह", "कक्ष - 10A"),
                PeriodSchedule("चतुर्थ घंटी", "11:45 - 12:30", "हिंदी (Hindi)", "श्री रामेश्वर शर्मा", "कक्ष - 10A"),
                PeriodSchedule("मध्याह्न", "12:30 - 01:15", "मध्याह्न भोजन (MDM Lunch)", "---", "भोजन कक्ष"),
                PeriodSchedule("पंचम घंटी", "01:15 - 02:00", "संस्कृत / मैथिली", "पं० सत्येंद्र मिश्र", "कक्ष - 10A"),
                PeriodSchedule("षष्ठ घंटी", "02:00 - 02:45", "अंग्रेजी (English)", "श्री अखिलेश कुमार", "कक्ष - 10A"),
                PeriodSchedule("सप्तम घंटी", "02:45 - 03:30", "मैट्रिक बोर्ड तैयारी व प्रश्नोत्तरी", "समस्त शिक्षक", "स्मार्ट क्लास"),
                PeriodSchedule("समापन", "03:30 - 04:00", "राष्ट्रगान एवं छुट्टी", "प्रधानाध्यापक", "प्रांगण")
            )
            else -> listOf(
                PeriodSchedule("प्रार्थना सभा", "09:00 - 09:30", "चेतना सत्र, योग एवं राष्ट्रगान", "समस्त शिक्षक", "विद्यालय प्रांगण"),
                PeriodSchedule("प्रथम घंटी", "09:30 - 10:15", "हिंदी (Hindi)", "श्री रामेश्वर शर्मा", "कक्ष - 9A"),
                PeriodSchedule("द्वितीय घंटी", "10:15 - 11:00", "गणित (Mathematics)", "श्री मुकेश कुमार वर्मा", "कक्ष - 9A"),
                PeriodSchedule("तृतीय घंटी", "11:00 - 11:45", "विज्ञान (Science)", "श्री अभय कुमार पाठक", "कक्ष - 9A"),
                PeriodSchedule("चतुर्थ घंटी", "11:45 - 12:30", "अंग्रेजी (English)", "श्री अखिलेश कुमार", "कक्ष - 9A"),
                PeriodSchedule("मध्याह्न", "12:30 - 01:15", "मध्याह्न भोजन (MDM)", "---", "भोजन कक्ष"),
                PeriodSchedule("पंचम घंटी", "01:15 - 02:00", "सामाजिक विज्ञान (Social Science)", "श्री धनंजय सिंह", "कक्ष - 9A"),
                PeriodSchedule("षष्ठ घंटी", "02:00 - 02:45", "संस्कृत (Sanskrit)", "पं० सत्येंद्र मिश्र", "कक्ष - 9A"),
                PeriodSchedule("सप्तम घंटी", "02:45 - 03:30", "ICT कंप्यूटर ज्ञान / चित्रकला", "श्री पंकज कुमार", "कम्प्यूटर कक्ष"),
                PeriodSchedule("समापन", "03:30 - 04:00", "खेलकूद एवं राष्ट्रीय गान", "शारीरिक शिक्षक", "खेल मैदान")
            )
        }
    }

    Scaffold(
        topBar = {
            SchoolTopBar(
                title = "कक्षा समय-सारणी एवं विषय",
                subtitle = "Daily Class Schedule & Periods",
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("timetable_screen"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Class Tabs
            item {
                TabRow(
                    selectedTabIndex = selectedClassIndex,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    classes.forEachIndexed { index, className ->
                        Tab(
                            selected = selectedClassIndex == index,
                            onClick = { selectedClassIndex = index },
                            text = {
                                Text(
                                    text = className,
                                    fontWeight = if (selectedClassIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("tab_${className.replace(" ", "_")}")
                        )
                    }
                }
            }

            // Routine Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "सत्र: 2025-26 | $selectedClass",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "सोमवार से शनिवार (विद्यालय समय: 9:00 AM - 4:00 PM)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Periods List
            items(periods) { item ->
                val isBreak = item.period.contains("मध्याह्न") || item.period.contains("प्रार्थना") || item.period.contains("समापन")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBreak) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isBreak) 0.dp else 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Period tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isBreak) Color(0xFFD97706).copy(alpha = 0.2f)
                                    else SchoolNavyPrimary.copy(alpha = 0.12f)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.period,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBreak) Color(0xFFB45309) else SchoolNavyPrimary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.subject,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(item.time, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("• ${item.teacher}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
