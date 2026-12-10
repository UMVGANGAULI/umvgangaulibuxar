package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StaffCardProfile
import com.example.data.model.StaffCardTheme
import kotlin.math.abs

@Composable
fun VerticalStaffCardFront(
    profile: StaffCardProfile,
    theme: StaffCardTheme,
    photoBitmap: ImageBitmap?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(2.dp, theme.primaryDark, RoundedCornerShape(22.dp))
    ) {
        // Subtle security guilloche watermark
        StaffSecurityWatermarkCanvas(
            accentColor = theme.primaryDark,
            modifier = Modifier.matchParentSize()
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Executive Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(theme.primaryDark, theme.primaryLight)
                        )
                    )
                    .padding(top = 12.dp, bottom = 52.dp, start = 16.dp, end = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Lanyard Slot Cutout
                    Box(
                        modifier = Modifier
                            .width(58.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE2E8F0))
                            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(50))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, theme.accentGold, CircleShape)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_school_logo),
                                contentDescription = "स्कूल लोगो",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "बिहार सरकार • शिक्षा विभाग के अधीन",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = theme.accentGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.4.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "उच्च माध्यमिक विद्यालय, गंगौली",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "प्रखंड: सिमरी • जिला: बक्सर (बिहार) • 802130",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 10.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Gold Metallic Separator Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                theme.accentGold.copy(alpha = 0.7f),
                                theme.accentGold,
                                Color(0xFFFFF3B0),
                                theme.accentGold
                            )
                        )
                    )
            )

            // Overlapping Photo + Verified Tag Row
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Circular Photo overlapping header
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-44).dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, theme.accentGold, CircleShape)
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoBitmap != null) {
                            Image(
                                bitmap = photoBitmap,
                                contentDescription = "स्टाफ फोटो",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            val initials = profile.fullName.trim().split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().toString() }
                                .ifBlank { "ST" }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(theme.primaryLight, theme.primaryDark)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Active verified dot
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF059669)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // EMV Smart Chip & Card Type on top corners below header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmartChipCanvas(
                        accentGold = theme.accentGold,
                        modifier = Modifier.size(width = 34.dp, height = 24.dp)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.badgeBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "STAFF ID",
                            color = theme.badgeText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // Staff Name & Designation
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-12).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = theme.primaryDark,
                        fontSize = 20.sp
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(theme.primaryDark, theme.primaryLight)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = profile.designation,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Key-Value Structured Credential Grid
                StaffInfoRow("कर्मचारी कोड (Emp ID)", profile.employeeCode, theme.primaryDark, highlight = true)
                StaffInfoRow("विभाग / विषय (Subject)", profile.department, theme.primaryDark)
                StaffInfoRow("नियुक्त कक्षाएं (Classes)", profile.classesAssigned, theme.primaryDark)
                StaffInfoRow("शैक्षणिक योग्यता", profile.qualification, theme.primaryDark)
                StaffInfoRow("मोबाइल (Mobile)", profile.mobileNumber, theme.primaryDark, highlight = true)
                StaffInfoRow("रक्त समूह (Blood Group)", profile.bloodGroup, Color(0xFFB91C1C), highlight = true)
            }

            // Footer Security Strip with QR & Barcode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9))
                    .border(width = 0.5.dp, color = Color(0xFFCBD5E1))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    VectorQrCodeCanvas(
                        seed = profile.employeeCode + profile.mobileNumber,
                        color = theme.primaryDark,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = Color(0xFF047857),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "VERIFIED STAFF • BSEB",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = theme.primaryDark,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Text(
                        text = "वैधता: ${profile.validTill}",
                        fontSize = 10.5.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    VectorBarcodeCanvas(
                        seed = profile.employeeCode,
                        color = theme.primaryDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VerticalStaffCardBack(
    profile: StaffCardProfile,
    theme: StaffCardTheme,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(2.dp, theme.primaryDark, RoundedCornerShape(22.dp))
    ) {
        StaffSecurityWatermarkCanvas(
            accentColor = theme.primaryDark,
            modifier = Modifier.matchParentSize()
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            // Back Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(theme.primaryDark, theme.primaryLight)
                        )
                    )
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(58.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE2E8F0))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "निर्देश एवं विद्यालय विवरण",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "TERMS, EMERGENCY & OFFICIAL SEAL",
                        color = theme.accentGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Emergency Card Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEF2F2))
                        .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "आपातकालीन संपर्क एवं विवरण (Emergency)",
                            color = Color(0xFF991B1B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bloodtype, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("रक्त समूह: ${profile.bloodGroup}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF1E3A8A), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(profile.emergencyContact, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            }
                        }
                        Text(
                            text = "कार्यभार वर्ष: ${profile.joiningYear} • UDISE कोड: ${profile.udiseCode}",
                            fontSize = 11.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }

                // Rules
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "महत्वपूर्ण निर्देश (Instructions):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = theme.primaryDark
                    )
                    val instructions = listOf(
                        "1. विद्यालय परिसर एवं ड्यूटी के दौरान यह पहचान पत्र धारण करना अनिवार्य है।",
                        "2. यह कार्ड पूर्णतः अहस्तांतरणीय (Non-Transferable) है।",
                        "3. कार्ड खो जाने पर तुरंत प्रधानाध्यापक कार्यालय में सूचित करें।",
                        "4. यह कार्ड बिहार विद्यालय परीक्षा समिति (BSEB) संबद्धता अंतर्गत मान्य है।"
                    )
                    instructions.forEach { rule ->
                        Text(
                            text = rule,
                            fontSize = 11.sp,
                            color = Color(0xFF334155),
                            lineHeight = 15.sp
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                // School Address
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "विद्यालय कार्यालय पता (Issuing Office):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = theme.primaryDark
                    )
                    Text(
                        text = "उच्च माध्यमिक विद्यालय, गंगौली • प्रखंड: सिमरी, जिला: बक्सर, बिहार - 802130",
                        fontSize = 11.sp,
                        color = Color(0xFF475569)
                    )
                }

                // Official Stamp & Signature
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OfficialRoundStampCanvas(
                        color = theme.primaryDark,
                        modifier = Modifier.size(72.dp)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "प्रधानाध्यापक",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = theme.primaryDark,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .height(1.dp)
                                .background(Color(0xFF64748B))
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "प्रधानाध्यापक के हस्ताक्षर",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "उ० मा० वि० गंगौली, बक्सर",
                            fontSize = 9.5.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            // Bottom Dark Barcode Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.primaryDark)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VectorBarcodeCanvas(
                    seed = profile.employeeCode,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.employeeCode,
                    color = theme.accentGold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}

@Composable
fun HorizontalStaffCardFront(
    profile: StaffCardProfile,
    theme: StaffCardTheme,
    photoBitmap: ImageBitmap?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(2.dp, theme.primaryDark, RoundedCornerShape(20.dp))
    ) {
        StaffSecurityWatermarkCanvas(
            accentColor = theme.primaryDark,
            modifier = Modifier.matchParentSize()
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(theme.primaryDark, theme.primaryLight)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.5.dp, theme.accentGold, CircleShape)
                        .padding(2.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_school_logo),
                        contentDescription = "स्कूल लोगो",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "उच्च माध्यमिक विद्यालय, गंगौली",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "सिमरी, बक्सर (बिहार) - 802130 • STAFF ID",
                        color = theme.accentGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SmartChipCanvas(
                    accentGold = theme.accentGold,
                    modifier = Modifier.size(width = 30.dp, height = 22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(theme.accentGold)
            )

            // Main CR80 Body: Left Photo+QR | Right Details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(90.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 86.dp, height = 100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(2.dp, theme.primaryDark, RoundedCornerShape(12.dp))
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoBitmap != null) {
                            Image(
                                bitmap = photoBitmap,
                                contentDescription = "स्टाफ फोटो",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val initials = profile.fullName.trim().split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().toString() }
                                .ifBlank { "ST" }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(theme.primaryLight, theme.primaryDark)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                            .padding(3.dp)
                    ) {
                        VectorQrCodeCanvas(
                            seed = profile.employeeCode + profile.mobileNumber,
                            color = theme.primaryDark,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.fullName,
                        color = theme.primaryDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.primaryDark)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = profile.designation,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    StaffInfoRow("ID:", profile.employeeCode, theme.primaryDark, highlight = true, compact = true)
                    StaffInfoRow("विषय:", profile.department, theme.primaryDark, compact = true)
                    StaffInfoRow("कक्षा:", profile.classesAssigned, theme.primaryDark, compact = true)
                    StaffInfoRow("योग्यता:", profile.qualification, theme.primaryDark, compact = true)
                    StaffInfoRow("मोबाइल:", profile.mobileNumber, theme.primaryDark, highlight = true, compact = true)
                    StaffInfoRow("Blood:", "${profile.bloodGroup} • ${profile.validTill.take(11)}", Color(0xFFB91C1C), highlight = true, compact = true)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(theme.primaryDark, theme.primaryLight)
                        )
                    )
            )
        }
    }
}

@Composable
fun HorizontalStaffCardBack(
    profile: StaffCardProfile,
    theme: StaffCardTheme,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(2.dp, theme.primaryDark, RoundedCornerShape(20.dp))
    ) {
        StaffSecurityWatermarkCanvas(
            accentColor = theme.primaryDark,
            modifier = Modifier.matchParentSize()
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(14.dp))
            // Magnetic Security Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.primaryDark)
                    .padding(vertical = 8.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "उच्च माध्यमिक विद्यालय, गंगौली • आधिकारिक स्टाफ प्रमाणिकता",
                    color = theme.accentGold,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "महत्वपूर्ण निर्देश (Terms):",
                        color = theme.primaryDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    )
                    Text("• ड्यूटी के समय कार्ड धारण करना अनिवार्य है।", fontSize = 10.sp, color = Color(0xFF334155))
                    Text("• यह पहचान पत्र अहस्तांतरणीय है।", fontSize = 10.sp, color = Color(0xFF334155))
                    Text("• पता: गंगौली, सिमरी, बक्सर, बिहार - 802130", fontSize = 10.sp, color = Color(0xFF334155))
                    Text(
                        text = "आपातकालीन: ${profile.emergencyContact} | रक्त: ${profile.bloodGroup}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    OfficialRoundStampCanvas(
                        color = theme.primaryDark,
                        modifier = Modifier.size(62.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "प्रधानाध्यापक हस्ताक्षर",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = theme.primaryDark
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9))
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VectorBarcodeCanvas(
                    seed = profile.employeeCode,
                    color = theme.primaryDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "EMP ID: ${profile.employeeCode}  •  UDISE: ${profile.udiseCode}",
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = theme.primaryDark
                )
            }
        }
    }
}

@Composable
private fun StaffInfoRow(
    label: String,
    value: String,
    accentColor: Color,
    highlight: Boolean = false,
    compact: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (compact) 2.dp else 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = if (compact) 10.5.sp else 11.5.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = value,
                fontSize = if (compact) 11.sp else 12.sp,
                color = if (highlight) accentColor else Color(0xFF0F172A),
                fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.SemiBold,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(start = 8.dp)
            )
        }
        HorizontalDivider(color = Color(0xFFE2E8F0).copy(alpha = 0.7f), thickness = 0.7.dp)
    }
}

@Composable
fun StaffSecurityWatermarkCanvas(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeColor = accentColor.copy(alpha = 0.045f)
        val center = Offset(size.width * 0.85f, size.height * 0.85f)
        for (i in 1..8) {
            drawCircle(
                color = strokeColor,
                radius = i * 38f,
                center = center,
                style = Stroke(width = 2f)
            )
        }
        val topLeftCenter = Offset(size.width * 0.1f, size.height * 0.35f)
        for (i in 1..5) {
            drawCircle(
                color = strokeColor,
                radius = i * 30f,
                center = topLeftCenter,
                style = Stroke(width = 1.5f)
            )
        }
    }
}

@Composable
fun SmartChipCanvas(
    accentGold: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentGold.copy(alpha = 0.85f),
                    Color(0xFFFFF3B0),
                    accentGold
                )
            ),
            cornerRadius = CornerRadius(6f, 6f)
        )
        val lineColor = Color(0xFF78350F).copy(alpha = 0.55f)
        drawRoundRect(
            color = lineColor,
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 1.5f)
        )
        drawLine(lineColor, Offset(size.width * 0.33f, 0f), Offset(size.width * 0.33f, size.height), strokeWidth = 1.2f)
        drawLine(lineColor, Offset(size.width * 0.66f, 0f), Offset(size.width * 0.66f, size.height), strokeWidth = 1.2f)
        drawLine(lineColor, Offset(0f, size.height * 0.5f), Offset(size.width * 0.33f, size.height * 0.5f), strokeWidth = 1.2f)
        drawLine(lineColor, Offset(size.width * 0.66f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 1.2f)
    }
}

@Composable
fun OfficialRoundStampCanvas(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stampColor = color.copy(alpha = 0.72f)
            val r = size.minDimension / 2f
            drawCircle(
                color = stampColor,
                radius = r - 2f,
                style = Stroke(width = 2.5f)
            )
            drawCircle(
                color = stampColor,
                radius = r - 9f,
                style = Stroke(width = 1.3f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "उ० मा० वि०",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color.copy(alpha = 0.85f)
            )
            Text(
                text = "गंगौली",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color.copy(alpha = 0.85f)
            )
            Text(
                text = "★ बक्सर ★",
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                color = color.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun VectorQrCodeCanvas(
    seed: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val grid = 13
        val cell = size.minDimension / grid
        val hash = abs(seed.hashCode())

        fun drawFinder(gx: Int, gy: Int) {
            val left = gx * cell
            val top = gy * cell
            drawRect(color = color, topLeft = Offset(left, top), size = Size(5 * cell, 5 * cell))
            drawRect(color = Color.White, topLeft = Offset(left + cell, top + cell), size = Size(3 * cell, 3 * cell))
            drawRect(color = color, topLeft = Offset(left + 2 * cell, top + 2 * cell), size = Size(cell, cell))
        }

        drawFinder(0, 0)
        drawFinder(grid - 5, 0)
        drawFinder(0, grid - 5)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inFinder = (r < 6 && c < 6) || (r < 6 && c >= grid - 6) || (r >= grid - 6 && c < 6)
                if (!inFinder) {
                    val bit = ((hash ushr ((r * 7 + c * 11) % 30)) xor (r * c + r + c)) and 1
                    if (bit == 1) {
                        drawRect(
                            color = color,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.9f, cell * 0.9f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VectorBarcodeCanvas(
    seed: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val bars = 34
        val step = size.width / bars
        val hash = abs(seed.hashCode())
        for (i in 0 until bars) {
            val wFactor = if (i == 0 || i == bars - 1 || ((hash shr (i % 24)) and 1) == 1) 0.72f else 0.36f
            if (i % 2 == 0 || ((hash shr (i % 16)) and 1) == 1) {
                drawRect(
                    color = color,
                    topLeft = Offset(i * step, 0f),
                    size = Size(step * wFactor, size.height)
                )
            }
        }
    }
}
