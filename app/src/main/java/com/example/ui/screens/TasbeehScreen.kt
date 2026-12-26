package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.AutoTimerStatus
import com.example.ui.TasbeehUiState
import com.example.ui.components.IslamicStarDivider
import com.example.ui.components.OrnateGoldCard
import com.example.ui.components.RtlArabicText
import com.example.ui.components.RtlUrduText
import com.example.ui.components.WoodenTasbeehRing
import com.example.ui.components.formatIntervalValue
import com.example.ui.theme.AmberPause
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.IvoryPearl
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SageMuted

@Composable
fun TasbeehScreen(
    state: TasbeehUiState,
    onTapCount: () -> Unit,
    onStartAuto: () -> Unit,
    onPauseAuto: () -> Unit,
    onResumeAuto: () -> Unit,
    onOpenReset: () -> Unit,
    onOpenTargetDialog: () -> Unit,
    onOpenIntervalDialog: () -> Unit,
    onOpenSettingsDialog: () -> Unit,
    onOpenLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showUrduTranslation by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(6.dp))

            // Top header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = GoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldSuccess)
                        )
                        Text(
                            text = "${stringResource(R.string.label_offline_badge)}  •  ${stringResource(R.string.label_today)}: ${state.todayCount}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = SageMuted
                        )
                    }
                }
                IconButton(
                    onClick = onOpenLibrary,
                    modifier = Modifier.testTag("header_library_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = stringResource(R.string.cd_change_durood),
                        tint = GoldBright,
                        modifier = Modifier.size(23.dp)
                    )
                }
                IconButton(
                    onClick = onOpenSettingsDialog,
                    modifier = Modifier.testTag("header_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = GoldBright,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Active authentic Durood Arabic + Urdu translation card
            OrnateGoldCard(
                cornerRadius = 22.dp,
                borderAlpha = 0.52f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showUrduTranslation = !showUrduTranslation }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldSoftTint,
                            border = BorderStroke(0.8.dp, GoldMuted)
                        ) {
                            Text(
                                text = state.activeDurood.titleEn,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showUrduTranslation) "Hide Urdu" else "Urdu",
                                fontSize = 11.sp,
                                color = SageMuted
                            )
                            Icon(
                                imageVector = if (showUrduTranslation) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    RtlArabicText(
                        text = state.activeDurood.arabicText,
                        fontSize = if (state.activeDurood.arabicText.length > 130) 20.sp else 23.sp,
                        lineHeight = if (state.activeDurood.arabicText.length > 130) 36.sp else 40.sp,
                        color = GoldBright,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(
                        visible = showUrduTranslation,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.height(8.dp))
                            IslamicStarDivider(starSize = 10.dp, color = GoldMuted)
                            Spacer(Modifier.height(6.dp))
                            RtlUrduText(
                                text = state.activeDurood.urduTranslation,
                                fontSize = 13.sp,
                                lineHeight = 25.sp,
                                color = IvoryPearl.copy(alpha = 0.88f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.activeDurood.reference,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = GoldPrimary.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Animated Wooden Tasbeeh Beads Ring
            WoodenTasbeehRing(
                currentCount = state.activeProgress.currentCount,
                targetCount = state.activeProgress.targetCount,
                isAutoRunning = state.timerStatus == AutoTimerStatus.RUNNING,
                intervalProgress = state.intervalProgressFraction,
                beadStepTrigger = state.beadStepTrigger,
                onTapCount = onTapCount,
                modifier = Modifier.widthIn(max = 296.dp).fillMaxWidth(0.84f)
            )

            Spacer(Modifier.height(10.dp))

            // Timer status pill when auto counting is running or paused
            AnimatedVisibility(visible = state.timerStatus != AutoTimerStatus.IDLE) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (state.timerStatus == AutoTimerStatus.RUNNING) {
                        EmeraldSuccess.copy(alpha = 0.16f)
                    } else {
                        AmberPause.copy(alpha = 0.16f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (state.timerStatus == AutoTimerStatus.RUNNING) {
                            EmeraldSuccess.copy(alpha = 0.6f)
                        } else {
                            AmberPause.copy(alpha = 0.6f)
                        }
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = if (state.timerStatus == AutoTimerStatus.RUNNING) {
                            "Auto Counting • Every ${formatIntervalValue(state.activeProgress.intervalSeconds)}s"
                        } else {
                            "Auto Counting Paused"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (state.timerStatus == AutoTimerStatus.RUNNING) EmeraldSuccess else AmberPause,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }

            // Target & Auto-Interval Quick Selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OrnateGoldCard(
                    cornerRadius = 16.dp,
                    borderAlpha = 0.38f,
                    onClick = onOpenTargetDialog,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("target_selector_chip")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.label_target),
                                fontSize = 11.sp,
                                color = SageMuted
                            )
                            Text(
                                text = state.activeProgress.targetCount.toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldBright
                            )
                        }
                    }
                }

                OrnateGoldCard(
                    cornerRadius = 16.dp,
                    borderAlpha = 0.38f,
                    onClick = onOpenIntervalDialog,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("interval_selector_chip")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.label_interval),
                                fontSize = 11.sp,
                                color = SageMuted
                            )
                            Text(
                                text = "${formatIntervalValue(state.activeProgress.intervalSeconds)} sec",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldBright
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Primary Large Manual Tap Button
            Button(
                onClick = onTapCount,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = EmeraldDeep
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .testTag("manual_count_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .background(
                            Brush.horizontalGradient(listOf(GoldDeep, GoldBright, GoldPrimary)),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.tap_to_count),
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = EmeraldDeep,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Auto Start / Pause / Resume & Reset controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (state.timerStatus) {
                    AutoTimerStatus.IDLE -> {
                        Button(
                            onClick = onStartAuto,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSurface,
                                contentColor = GoldBright
                            ),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                            modifier = Modifier.weight(1.45f).heightIn(min = 52.dp).testTag("auto_start_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_start_auto),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    AutoTimerStatus.RUNNING -> {
                        Button(
                            onClick = onPauseAuto,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberPause.copy(alpha = 0.22f),
                                contentColor = AmberPause
                            ),
                            border = BorderStroke(1.dp, AmberPause.copy(alpha = 0.8f)),
                            modifier = Modifier.weight(1.45f).heightIn(min = 52.dp).testTag("auto_pause_button")
                        ) {
                            Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_pause),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    AutoTimerStatus.PAUSED -> {
                        Button(
                            onClick = onResumeAuto,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldSuccess.copy(alpha = 0.22f),
                                contentColor = EmeraldSuccess
                            ),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.8f)),
                            modifier = Modifier.weight(1.45f).heightIn(min = 52.dp).testTag("auto_resume_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_resume),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenReset,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GoldMuted),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryPearl),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_reset),
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
