package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolNotice
import com.example.ui.theme.SchoolNavyPrimary
import kotlin.math.roundToInt

@Composable
fun AutoScrollingNoticeBoard(
    notices: List<SchoolNotice>,
    modifier: Modifier = Modifier,
    viewportHeight: Dp = 195.dp,
    scrollSpeedDpPerSec: Float = 28f,
    onNoticeClick: ((SchoolNotice) -> Unit)? = null,
    onViewAllClick: (() -> Unit)? = null
) {
    var isPaused by remember { mutableStateOf(false) }
    var scrollOffsetPx by remember { mutableFloatStateOf(0f) }
    var singleListHeightPx by remember { mutableIntStateOf(0) }

    val density = LocalDensity.current
    val speedPxPerSec = with(density) { scrollSpeedDpPerSec.dp.toPx() }

    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val liveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    // Continuous smooth 60fps down-to-up marquee loop
    LaunchedEffect(notices, isPaused, singleListHeightPx) {
        if (notices.isEmpty() || isPaused || singleListHeightPx <= 0) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val next = scrollOffsetPx + speedPxPerSec * dtSec
                    scrollOffsetPx = if (singleListHeightPx > 0) next % singleListHeightPx else 0f
                }
                lastNanos = frameNanos
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("auto_scrolling_notice_board"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, SchoolNavyPrimary.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
        ) {
            // Live Ticker Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(SchoolNavyPrimary, Color(0xFF1E3A8A))
                        )
                    )
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = liveAlpha))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "लाइव सूचना पट्ट (Notice Board)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${notices.size} सूचनाएं • नीचे से ऊपर स्वतः स्क्रॉल",
                            color = Color(0xFFFDE047),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onViewAllClick != null) {
                        Text(
                            text = "सभी देखें",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onViewAllClick() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("notice_board_view_all")
                        )
                    }
                    IconButton(
                        onClick = { isPaused = !isPaused },
                        modifier = Modifier.testTag("notice_board_pause_toggle")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) "स्क्रॉल चलाएं" else "स्क्रॉल रोकें",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Scrolling Viewport
            if (notices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "अभी कोई प्रकाशित सूचना उपलब्ध नहीं है।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(viewportHeight)
                        .background(Color(0xFFF8FAFC))
                        .clipToBounds()
                ) {
                    Layout(
                        content = {
                            NoticeListBlock(notices = notices, onNoticeClick = onNoticeClick)
                            NoticeListBlock(notices = notices, onNoticeClick = onNoticeClick)
                        }
                    ) { measurables, constraints ->
                        val unboundedConstraints = constraints.copy(
                            minHeight = 0,
                            maxHeight = Constraints.Infinity
                        )
                        val placeable1 = measurables[0].measure(unboundedConstraints)
                        val placeable2 = measurables[1].measure(unboundedConstraints)

                        val blockH = placeable1.height.coerceAtLeast(1)
                        if (singleListHeightPx != blockH) {
                            singleListHeightPx = blockH
                        }

                        val offsetY = (scrollOffsetPx % blockH).roundToInt()
                        val viewH = constraints.maxHeight.coerceAtMost(
                            with(density) { viewportHeight.roundToPx() }
                        )

                        layout(constraints.maxWidth, viewH) {
                            placeable1.placeRelative(0, -offsetY)
                            placeable2.placeRelative(0, blockH - offsetY)
                        }
                    }

                    // Subtle top & bottom gradient fade masks
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFF8FAFC), Color.Transparent)
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xFFF8FAFC))
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticeListBlock(
    notices: List<SchoolNotice>,
    onNoticeClick: ((SchoolNotice) -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        notices.forEach { notice ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (notice.isImportant) Color(0xFFFFFBEB) else Color.White
                    )
                    .border(
                        width = 1.dp,
                        color = if (notice.isImportant) Color(0xFFFDE68A) else Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = onNoticeClick != null) {
                        onNoticeClick?.invoke(notice)
                    }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (notice.isImportant) Color(0xFFDC2626).copy(alpha = 0.12f)
                            else SchoolNavyPrimary.copy(alpha = 0.1f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (notice.isImportant) Icons.Default.NotificationImportant else Icons.Default.Campaign,
                        contentDescription = null,
                        tint = if (notice.isImportant) Color(0xFFDC2626) else SchoolNavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notice.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (notice.isImportant) Color(0xFFB45309) else SchoolNavyPrimary
                        )
                        Text(
                            text = notice.date,
                            fontSize = 10.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                    Text(
                        text = notice.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = notice.description,
                        fontSize = 11.sp,
                        color = Color(0xFF475569),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
