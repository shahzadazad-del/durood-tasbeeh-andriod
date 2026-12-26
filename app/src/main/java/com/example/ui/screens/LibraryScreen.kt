package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DuroodItem
import com.example.data.DuroodProgressEntity
import com.example.ui.TasbeehUiState
import com.example.ui.components.IslamicStarDivider
import com.example.ui.components.OrnateGoldCard
import com.example.ui.components.RtlArabicText
import com.example.ui.components.RtlUrduText
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurfaceElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoftTint
import com.example.ui.theme.IvoryPearl
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SageMuted

@Composable
fun LibraryScreen(
    state: TasbeehUiState,
    onSelectDurood: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Text(
                    text = "Authentic Durood Library",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = GoldBright
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Verified exclusively from the Holy Quran & Sahih Hadith",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = SageMuted
                )
                Spacer(Modifier.height(12.dp))

                // Quranic Surah Al-Ahzab 33:56 Highlight Card
                OrnateGoldCard(
                    cornerRadius = 22.dp,
                    borderAlpha = 0.6f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RtlArabicText(
                            text = stringResource(R.string.quran_header_arabic),
                            fontSize = 21.sp,
                            lineHeight = 38.sp,
                            color = GoldBright
                        )
                        Spacer(Modifier.height(6.dp))
                        RtlUrduText(
                            text = "بے شک اللہ اور اس کے فرشتے اس نبی پر رحمت بھیجتے ہیں، اے ایمان والو! تم بھی ان پر خوب درود و سلام بھیجا کرو۔",
                            fontSize = 13.sp,
                            lineHeight = 25.sp,
                            color = IvoryPearl.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.quran_header_ref),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GoldPrimary
                        )
                    }
                }
            }
        }

        items(state.catalog, key = { it.id }) { item ->
            val progress = state.progressMap[item.id]
            val isActive = item.id == state.activeDurood.id
            DuroodLibraryCard(
                item = item,
                progress = progress,
                isActive = isActive,
                onSelect = { onSelectDurood(item.id) },
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IslamicStarDivider(starSize = 12.dp)
                Spacer(Modifier.height(8.dp))
                RtlArabicText(
                    text = stringResource(R.string.virtue_arabic),
                    fontSize = 18.sp,
                    lineHeight = 32.sp,
                    color = GoldPrimary
                )
                RtlUrduText(
                    text = stringResource(R.string.virtue_urdu),
                    fontSize = 12.sp,
                    lineHeight = 22.sp,
                    color = SageMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun DuroodLibraryCard(
    item: DuroodItem,
    progress: DuroodProgressEntity?,
    isActive: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentCount = progress?.currentCount ?: 0
    val targetCount = (progress?.targetCount ?: item.defaultTarget).coerceAtLeast(1)
    val lifetime = progress?.totalLifetimeCount ?: 0L
    val fraction = (currentCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)

    OrnateGoldCard(
        cornerRadius = 22.dp,
        borderAlpha = if (isActive) 0.9f else 0.36f,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.titleEn,
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = GoldBright
                    )
                    RtlUrduText(
                        text = item.titleUr,
                        fontSize = 13.sp,
                        lineHeight = 22.sp,
                        color = SageMuted,
                        textAlign = TextAlign.Start
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isActive) EmeraldSuccess.copy(alpha = 0.16f) else GoldSoftTint,
                    border = BorderStroke(
                        0.8.dp,
                        if (isActive) EmeraldSuccess.copy(alpha = 0.7f) else GoldMuted
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = if (isActive) EmeraldSuccess else GoldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = item.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isActive) EmeraldSuccess else GoldBright
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            RtlArabicText(
                text = item.arabicText,
                fontSize = 21.sp,
                lineHeight = 38.sp,
                color = GoldBright,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            IslamicStarDivider(starSize = 10.dp, color = GoldMuted)
            Spacer(Modifier.height(8.dp))

            RtlUrduText(
                text = item.urduTranslation,
                fontSize = 13.sp,
                lineHeight = 26.sp,
                color = IvoryPearl.copy(alpha = 0.90f),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = item.transliteration,
                fontFamily = PlusJakartaSansFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = SageMuted
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.reference,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldPrimary
                    )
                    Text(
                        text = item.narrator,
                        fontSize = 11.sp,
                        color = SageMuted
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Saved: $currentCount / $targetCount",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = IvoryPearl
                )
                Text(
                    text = "Lifetime: $lifetime",
                    fontSize = 12.sp,
                    color = SageMuted
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isActive) EmeraldSuccess else GoldPrimary,
                trackColor = EmeraldSurfaceElevated
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onSelect,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) EmeraldSuccess.copy(alpha = 0.2f) else GoldPrimary,
                    contentColor = if (isActive) EmeraldSuccess else EmeraldDeep
                ),
                border = if (isActive) BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.7f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("select_durood_${item.id}")
            ) {
                if (isActive) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_selected), fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Recite This Durood", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
