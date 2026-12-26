package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CountHistoryEntity
import com.example.ui.DailyBarPoint
import com.example.ui.TasbeehUiState
import com.example.ui.components.OrnateGoldCard
import com.example.ui.components.formatIntervalValue
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPearl
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SageMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    state: TasbeehUiState,
    onDeleteEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Text(
                    text = "Stats & History",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Permanently saved on your device — 100% offline",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = SageMuted
                )
                Spacer(Modifier.height(14.dp))

                // 3 KPI Summary Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        icon = Icons.Rounded.CalendarToday,
                        label = stringResource(R.string.label_today),
                        value = state.todayCount.toString(),
                        accent = GoldBright,
                        modifier = Modifier.weight(1f).testTag("stat_today_card")
                    )
                    StatKpiCard(
                        icon = Icons.Rounded.AutoAwesome,
                        label = stringResource(R.string.label_total),
                        value = state.totalCount.toString(),
                        accent = GoldPrimary,
                        modifier = Modifier.weight(1f).testTag("stat_total_card")
                    )
                    StatKpiCard(
                        icon = Icons.Rounded.EmojiEvents,
                        label = stringResource(R.string.label_sessions),
                        value = state.totalSessions.toString(),
                        accent = EmeraldSuccess,
                        modifier = Modifier.weight(1f).testTag("stat_sessions_card")
                    )
                }

                Spacer(Modifier.height(14.dp))

                // 7-Day Daily Counting Chart
                OrnateGoldCard(cornerRadius = 20.dp, borderAlpha = 0.44f, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Last 7 Days",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = GoldBright
                        )
                        Spacer(Modifier.height(12.dp))
                        WeeklyBarChart(bars = state.recentDailyBars)
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Per-Durood Lifetime Breakdown
                OrnateGoldCard(cornerRadius = 20.dp, borderAlpha = 0.36f, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Saved By Durood",
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = GoldBright
                        )
                        Spacer(Modifier.height(10.dp))
                        val maxLifetime = state.progressMap.values.maxOfOrNull { it.totalLifetimeCount }
                            ?.coerceAtLeast(1L) ?: 1L
                        state.catalog.forEach { item ->
                            val prog = state.progressMap[item.id]
                            val lifetime = prog?.totalLifetimeCount ?: 0L
                            val sessions = prog?.completedSessions ?: 0
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.titleEn,
                                        fontSize = 13.sp,
                                        color = IvoryPearl,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$lifetime  •  ${sessions}x",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GoldBright
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (lifetime.toFloat() / maxLifetime.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = if (lifetime > 0) GoldPrimary else EmeraldSurfaceElevated,
                                    trackColor = EmeraldSurfaceElevated
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Completed Sessions",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = GoldBright
                )
            }
        }

        if (state.history.isEmpty()) {
            item {
                OrnateGoldCard(
                    cornerRadius = 20.dp,
                    borderAlpha = 0.30f,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = GoldPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.empty_history_title),
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.empty_history_body),
                            fontSize = 13.sp,
                            color = SageMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(state.history, key = { it.id }) { entry ->
                HistoryEntryCard(
                    entry = entry,
                    onDelete = { onDeleteEntry(entry.id) },
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatKpiCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    OrnateGoldCard(cornerRadius = 18.dp, borderAlpha = 0.42f, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = SageMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(bars: List<DailyBarPoint>) {
    val maxVal = bars.maxOfOrNull { it.count }?.coerceAtLeast(1L) ?: 1L
    val dayFmtIn = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val dayFmtOut = remember { SimpleDateFormat("EEE", Locale.US) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            if (bars.isEmpty()) return@Canvas
            val slotW = size.width / bars.size.toFloat()
            val barW = slotW * 0.46f
            val baseBottom = size.height - 6.dp.toPx()
            val usableH = baseBottom - 8.dp.toPx()

            bars.forEachIndexed { idx, point ->
                val centerX = idx * slotW + slotW / 2f
                val left = centerX - barW / 2f
                val trackTop = 8.dp.toPx()
                drawRoundRect(
                    color = EmeraldSurfaceElevated,
                    topLeft = Offset(left, trackTop),
                    size = Size(barW, usableH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (point.count > 0L) {
                    val ratio = (point.count.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                    val h = usableH * ratio
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            if (point.isToday) listOf(GoldBright, GoldPrimary)
                            else listOf(GoldPrimary.copy(alpha = 0.85f), GoldDeep.copy(alpha = 0.85f))
                        ),
                        topLeft = Offset(left, baseBottom - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            bars.forEach { point ->
                val label = remember(point.dateKey) {
                    runCatching {
                        val date = dayFmtIn.parse(point.dateKey)
                        if (date != null) dayFmtOut.format(date) else point.dateKey.takeLast(2)
                    }.getOrDefault(point.dateKey.takeLast(2))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (point.isToday) GoldBright else SageMuted
                    )
                    Text(
                        text = point.count.toString(),
                        fontSize = 10.sp,
                        color = if (point.count > 0) IvoryPearl else SageMuted.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(
    entry: CountHistoryEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateLabel = remember(entry.completedAtMillis) {
        SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault())
            .format(Date(entry.completedAtMillis))
    }
    OrnateGoldCard(cornerRadius = 18.dp, borderAlpha = 0.34f, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.duroodTitle,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = GoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${entry.countCompleted} / ${entry.targetCount}  •  ${formatIntervalValue(entry.intervalSeconds)}s interval",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = IvoryPearl
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dateLabel,
                    fontSize = 11.sp,
                    color = SageMuted
                )
            }
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_history_${entry.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_entry),
                    tint = SageMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
