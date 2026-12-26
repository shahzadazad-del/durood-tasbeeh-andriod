package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.TasbeehRepository
import com.example.ui.CompletionEvent
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.IvoryPearl
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SageMuted
import java.util.Locale
import kotlin.math.round

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TargetCountDialog(
    currentTarget: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var inputText by remember { mutableStateOf(currentTarget.toString()) }
    var isError by remember { mutableStateOf(false) }
    val presets = listOf(11, 33, 50, 99, 100, 313, 1000)

    Dialog(onDismissRequest = onDismiss) {
        OrnateGoldCard(
            cornerRadius = 24.dp,
            backgroundColor = EmeraldSurface
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = stringResource(R.string.dialog_target_title),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.dialog_target_hint),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = SageMuted
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        val digitsOnly = raw.filter { it.isDigit() }.take(7)
                        inputText = digitsOnly
                        isError = false
                    },
                    singleLine = true,
                    isError = isError,
                    label = { Text(stringResource(R.string.label_target)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = IvoryPearl,
                        unfocusedTextColor = IvoryPearl,
                        focusedLabelColor = GoldBright,
                        unfocusedLabelColor = SageMuted,
                        cursorColor = GoldBright
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("target_input_field")
                )
                if (isError) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Please enter a number of at least 1.",
                        fontSize = 12.sp,
                        color = RoseDanger
                    )
                }
                Spacer(Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        val selected = inputText == preset.toString()
                        FilterChip(
                            selected = selected,
                            onClick = {
                                inputText = preset.toString()
                                isError = false
                            },
                            label = { Text(preset.toString()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldSoftTint,
                                selectedLabelColor = GoldBright,
                                labelColor = IvoryPearl
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldBorder,
                                selectedBorderColor = GoldPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.action_cancel), color = SageMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsed = inputText.toIntOrNull()
                            if (parsed == null || parsed <= 0) {
                                isError = true
                            } else {
                                onConfirm(parsed)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = EmeraldDeep
                        ),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("target_save_button")
                    ) {
                        Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntervalDialog(
    currentSeconds: Float,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    var sliderValue by remember {
        mutableStateOf(
            currentSeconds.coerceIn(
                TasbeehRepository.MIN_INTERVAL_SECONDS,
                TasbeehRepository.MAX_INTERVAL_SECONDS
            )
        )
    }
    var inputText by remember { mutableStateOf(formatIntervalValue(sliderValue)) }
    var isError by remember { mutableStateOf(false) }
    val presets = listOf(0.2f, 0.5f, 1.0f, 2.0f, 3.0f, 5.0f, 10.0f, 30.0f, 60.0f)

    Dialog(onDismissRequest = onDismiss) {
        OrnateGoldCard(
            cornerRadius = 24.dp,
            backgroundColor = EmeraldSurface
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = stringResource(R.string.dialog_interval_title),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.dialog_interval_hint),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = SageMuted
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "${formatIntervalValue(sliderValue)} sec / bead",
                    fontFamily = CinzelFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { raw ->
                        val rounded = (round(raw * 10f) / 10f).coerceIn(
                            TasbeehRepository.MIN_INTERVAL_SECONDS,
                            TasbeehRepository.MAX_INTERVAL_SECONDS
                        )
                        sliderValue = rounded
                        inputText = formatIntervalValue(rounded)
                        isError = false
                    },
                    valueRange = TasbeehRepository.MIN_INTERVAL_SECONDS..TasbeehRepository.MAX_INTERVAL_SECONDS,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldBright,
                        activeTrackColor = GoldPrimary,
                        inactiveTrackColor = EmeraldSurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("interval_slider")
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(5)
                        inputText = cleaned
                        val parsed = cleaned.toFloatOrNull()
                        if (parsed != null &&
                            parsed in TasbeehRepository.MIN_INTERVAL_SECONDS..TasbeehRepository.MAX_INTERVAL_SECONDS
                        ) {
                            sliderValue = round(parsed * 10f) / 10f
                            isError = false
                        }
                    },
                    singleLine = true,
                    isError = isError,
                    label = { Text("Seconds (0.2 - 60)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = IvoryPearl,
                        unfocusedTextColor = IvoryPearl,
                        focusedLabelColor = GoldBright,
                        unfocusedLabelColor = SageMuted,
                        cursorColor = GoldBright
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("interval_input_field")
                )
                if (isError) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Enter a value between 0.2 and 60 seconds.",
                        fontSize = 12.sp,
                        color = RoseDanger
                    )
                }
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        val label = "${formatIntervalValue(preset)}s"
                        val selected = kotlin.math.abs(sliderValue - preset) < 0.05f
                        FilterChip(
                            selected = selected,
                            onClick = {
                                sliderValue = preset
                                inputText = formatIntervalValue(preset)
                                isError = false
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldSoftTint,
                                selectedLabelColor = GoldBright,
                                labelColor = IvoryPearl
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldBorder,
                                selectedBorderColor = GoldPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.action_cancel), color = SageMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsed = inputText.toFloatOrNull()
                            if (parsed == null ||
                                parsed < TasbeehRepository.MIN_INTERVAL_SECONDS ||
                                parsed > TasbeehRepository.MAX_INTERVAL_SECONDS
                            ) {
                                isError = true
                            } else {
                                onConfirm(round(parsed * 10f) / 10f)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = EmeraldDeep
                        ),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("interval_save_button")
                    ) {
                        Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ResetConfirmDialog(
    duroodTitle: String,
    currentCount: Int,
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        OrnateGoldCard(cornerRadius = 24.dp, backgroundColor = EmeraldSurface) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = stringResource(R.string.dialog_reset_title),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Reset $duroodTitle counter from $currentCount to 0?",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.sp,
                    color = IvoryPearl
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.dialog_reset_body),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.sp,
                    color = SageMuted
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.action_cancel), color = SageMuted)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onConfirmReset()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseDanger,
                            contentColor = EmeraldDeep
                        ),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_reset_button")
                    ) {
                        Text(stringResource(R.string.btn_reset), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    vibrationEnabled: Boolean,
    notificationEnabled: Boolean,
    hasNotificationPermission: Boolean,
    onToggleVibration: (Boolean) -> Unit,
    onToggleNotification: (Boolean) -> Unit,
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        OrnateGoldCard(cornerRadius = 24.dp, backgroundColor = EmeraldSurface) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = "Feedback & Alerts",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Haptic Vibration",
                            color = IvoryPearl,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Subtle pulse per bead & on completion",
                            color = SageMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = onToggleVibration,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = EmeraldDeep,
                            checkedTrackColor = GoldPrimary
                        )
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Completion Notification",
                            color = IvoryPearl,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Alert when target count is reached",
                            color = SageMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = notificationEnabled,
                        onCheckedChange = onToggleNotification,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = EmeraldDeep,
                            checkedTrackColor = GoldPrimary
                        )
                    )
                }
                if (notificationEnabled && !hasNotificationPermission) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        onClick = onRequestPermission,
                        shape = RoundedCornerShape(12.dp),
                        color = GoldSoftTint,
                        border = BorderStroke(1.dp, GoldMuted),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Grant Android notification permission",
                                color = GoldBright,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                IslamicStarDivider(starSize = 12.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "100% Offline • No Internet Permission Used",
                    fontSize = 12.sp,
                    color = SageMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = EmeraldDeep
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.action_done), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun CompletionDialog(
    event: CompletionEvent,
    onStartNextRound: () -> Unit,
    onKeepCounting: () -> Unit
) {
    Dialog(onDismissRequest = onKeepCounting) {
        OrnateGoldCard(cornerRadius = 26.dp, backgroundColor = EmeraldSurface) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.completion_banner_title),
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = GoldBright,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${event.duroodTitle} • ${event.countCompleted} recitations saved",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = IvoryPearl,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                IslamicStarDivider(starSize = 14.dp)
                Spacer(Modifier.height(12.dp))
                RtlArabicText(
                    text = stringResource(R.string.virtue_arabic),
                    fontSize = 20.sp,
                    lineHeight = 36.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(6.dp))
                RtlUrduText(
                    text = stringResource(R.string.virtue_urdu),
                    fontSize = 13.sp,
                    lineHeight = 24.sp,
                    color = SageMuted
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onStartNextRound,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = EmeraldDeep
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("next_round_button")
                ) {
                    Text("Start New Round", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onKeepCounting,
                    border = BorderStroke(1.dp, GoldMuted),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Keep Counting", color = GoldBright)
                }
            }
        }
    }
}

fun formatIntervalValue(seconds: Float): String {
    val rounded = round(seconds * 10f) / 10f
    return if (rounded % 1f == 0f) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", rounded)
    }
}
