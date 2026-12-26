package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPearl
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SageMuted
import com.example.ui.theme.WoodGrain
import com.example.ui.theme.WoodHighlight
import com.example.ui.theme.WoodMid
import com.example.ui.theme.WoodRich
import com.example.ui.theme.WoodShadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val BEAD_COUNT = 33

@Composable
fun WoodenTasbeehRing(
    currentCount: Int,
    targetCount: Int,
    isAutoRunning: Boolean,
    intervalProgress: Float,
    beadStepTrigger: Long,
    onTapCount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTarget = targetCount.coerceAtLeast(1)
    val rawFraction = (currentCount.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "progress_arc"
    )

    // Continuous smooth bead rotation angle in bead units
    val beadRotation = remember { Animatable(0f) }
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(beadStepTrigger) {
        if (beadStepTrigger > 0L) {
            beadRotation.animateTo(
                targetValue = beadStepTrigger.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(beadStepTrigger) {
        if (beadStepTrigger > 0L) {
            pulseScale.snapTo(1.06f)
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "halo_glow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val ringDescription = stringResource(R.string.cd_beads_canvas)
    val isComplete = currentCount >= safeTarget
    val percentage = ((rawFraction * 100f).toInt()).coerceIn(0, 100)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .testTag("tasbeeh_bead_ring")
            .semantics { contentDescription = ringDescription }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = GoldBright.copy(alpha = 0.25f)),
                onClick = onTapCount
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f - size.minDimension * 0.02f)
            val maxR = min(size.width, size.height) / 2f
            val beadOrbitR = maxR * 0.82f
            val beadRadius = maxR * 0.072f
            val arcRadius = maxR * 0.65f
            val innerDiscRadius = maxR * 0.56f

            // Subtle outer ambient golden glow around the top active bead zone
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isComplete) EmeraldSuccess else GoldPrimary).copy(
                            alpha = if (isAutoRunning || isComplete) glowAlpha * 0.28f else 0.14f
                        ),
                        Color.Transparent
                    ),
                    center = Offset(center.x, center.y - beadOrbitR),
                    radius = beadRadius * 4.2f
                ),
                center = Offset(center.x, center.y - beadOrbitR),
                radius = beadRadius * 4.2f
            )

            // Braided silk & gold tasbeeh cord behind the beads
            drawCircle(
                color = GoldDeep.copy(alpha = 0.65f),
                radius = beadOrbitR,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = GoldBright.copy(alpha = 0.35f),
                radius = beadOrbitR,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Ornate tassel & imameh anchor at the bottom of the tasbeeh loop
            drawGoldenTassel(
                anchor = Offset(center.x, center.y + beadOrbitR),
                beadRadius = beadRadius
            )

            // 33 carved walnut wood tasbeeh beads rotating clockwise smoothly with each count
            val stepAngle = (2.0 * PI) / BEAD_COUNT
            val rotationOffset = beadRotation.value * stepAngle

            for (i in 0 until BEAD_COUNT) {
                val angle = -PI / 2.0 + i * stepAngle + rotationOffset
                val bx = center.x + (beadOrbitR * cos(angle)).toFloat()
                val by = center.y + (beadOrbitR * sin(angle)).toFloat()

                // Gold divider spacers every 11th bead (traditional 33-bead tasbeeh marker)
                val isMarkerBead = (i % 11 == 0)
                // Distance to top zenith (-PI/2) for active bead highlight
                val normAngle = normalizeAngle(angle + PI / 2.0)
                val nearTop = kotlin.math.abs(normAngle) < (stepAngle * 0.52)

                val effectiveRadius = when {
                    nearTop -> beadRadius * (1.16f * pulseScale.value)
                    isMarkerBead -> beadRadius * 1.04f
                    else -> beadRadius
                }

                // Soft drop shadow beneath each bead for 3D depth on velvet emerald
                drawCircle(
                    color = Color.Black.copy(alpha = 0.42f),
                    radius = effectiveRadius * 1.05f,
                    center = Offset(bx + 1.5.dp.toPx(), by + 3.dp.toPx())
                )

                if (nearTop) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isComplete) EmeraldSuccess else GoldBright).copy(alpha = 0.65f),
                                Color.Transparent
                            ),
                            center = Offset(bx, by),
                            radius = effectiveRadius * 1.85f
                        ),
                        radius = effectiveRadius * 1.85f,
                        center = Offset(bx, by)
                    )
                }

                if (isMarkerBead) {
                    drawGoldDividerBead(
                        center = Offset(bx, by),
                        radius = effectiveRadius,
                        highlightActive = nearTop
                    )
                } else {
                    drawWalnutBead(
                        center = Offset(bx, by),
                        radius = effectiveRadius,
                        seed = i,
                        highlightActive = nearTop
                    )
                }
            }

            // Inner medallion dark emerald velvet disc
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldSurface.copy(alpha = 0.94f),
                        EmeraldDeep.copy(alpha = 0.96f)
                    ),
                    center = Offset(center.x, center.y - innerDiscRadius * 0.25f),
                    radius = innerDiscRadius * 1.2f
                ),
                radius = innerDiscRadius,
                center = center
            )

            // Fine antique gold inner bezel
            drawCircle(
                color = GoldPrimary.copy(alpha = 0.35f),
                radius = innerDiscRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Progress arc track
            val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
            drawArc(
                color = GoldPrimary.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Progress arc fill
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to if (isComplete) EmeraldSuccess else GoldBright,
                        0.5f to if (isComplete) EmeraldSuccess else GoldPrimary,
                        1f to if (isComplete) EmeraldSuccess else GoldBright
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Subtle auto-timer pacing sweep ring inside medallion when active
            if (isAutoRunning && intervalProgress > 0f) {
                val innerPulseR = innerDiscRadius * 0.88f
                drawArc(
                    color = GoldBright.copy(alpha = 0.45f),
                    startAngle = -90f,
                    sweepAngle = intervalProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerPulseR, center.y - innerPulseR),
                    size = Size(innerPulseR * 2f, innerPulseR * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Small golden zenith pointer diamond marking the counted bead position
            val pointerTipY = center.y - arcRadius - 2.dp.toPx()
            val pointerPath = Path().apply {
                moveTo(center.x, pointerTipY - 7.dp.toPx())
                lineTo(center.x - 5.dp.toPx(), pointerTipY)
                lineTo(center.x + 5.dp.toPx(), pointerTipY)
                close()
            }
            drawPath(pointerPath, color = if (isComplete) EmeraldSuccess else GoldBright)
        }

        // Center count readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(
                text = currentCount.toString(),
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = when {
                    currentCount >= 10000 -> 34.sp
                    currentCount >= 1000 -> 42.sp
                    else -> 52.sp
                },
                color = if (isComplete) EmeraldSuccess else GoldBright,
                modifier = Modifier.testTag("current_count_text")
            )
            Text(
                text = "/ $safeTarget",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = IvoryPearl.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isComplete) "COMPLETED" else "$percentage%",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = if (isComplete) EmeraldSuccess else SageMuted
            )
        }
    }
}

private fun DrawScope.drawWalnutBead(
    center: Offset,
    radius: Float,
    seed: Int,
    highlightActive: Boolean
) {
    // Rich 3D carved wood sphere shading
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                WoodHighlight,
                WoodMid,
                WoodRich,
                WoodShadow
            ),
            center = Offset(center.x - radius * 0.30f, center.y - radius * 0.32f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )

    // Subtle organic wood grain arcs varied by bead index
    val grainOffset = ((seed % 3) - 1) * radius * 0.14f
    drawArc(
        color = WoodGrain,
        startAngle = 15f + (seed % 5) * 10f,
        sweepAngle = 135f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.72f + grainOffset, center.y - radius * 0.55f),
        size = Size(radius * 1.44f, radius * 1.1f),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )
    drawArc(
        color = WoodHighlight.copy(alpha = 0.25f),
        startAngle = 195f,
        sweepAngle = 100f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.65f, center.y - radius * 0.6f),
        size = Size(radius * 1.3f, radius * 1.0f),
        style = Stroke(width = 0.8.dp.toPx(), cap = StrokeCap.Round)
    )

    // Crisp specular light catch
    drawCircle(
        color = IvoryPearl.copy(alpha = if (highlightActive) 0.55f else 0.28f),
        radius = radius * 0.20f,
        center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f)
    )

    // Active gold halo ring on zenith bead
    if (highlightActive) {
        drawCircle(
            color = GoldBright,
            radius = radius * 1.02f,
            center = center,
            style = Stroke(width = 1.8.dp.toPx())
        )
    } else {
        drawCircle(
            color = WoodShadow.copy(alpha = 0.5f),
            radius = radius,
            center = center,
            style = Stroke(width = 0.6.dp.toPx())
        )
    }
}

private fun DrawScope.drawGoldDividerBead(
    center: Offset,
    radius: Float,
    highlightActive: Boolean
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                IvoryPearl.copy(alpha = 0.9f),
                GoldBright,
                GoldPrimary,
                GoldDeep
            ),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    if (highlightActive) {
        drawCircle(
            color = IvoryPearl,
            radius = radius * 1.06f,
            center = center,
            style = Stroke(width = 1.8.dp.toPx())
        )
    }
}

private fun DrawScope.drawGoldenTassel(
    anchor: Offset,
    beadRadius: Float
) {
    // Decorative cap & hanging silk strands
    val capRadius = beadRadius * 0.65f
    val capCenter = Offset(anchor.x, anchor.y + beadRadius * 0.72f)
    drawLine(
        color = GoldPrimary,
        start = anchor,
        end = capCenter,
        strokeWidth = 2.dp.toPx()
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(GoldBright, GoldPrimary, GoldDeep),
            center = Offset(capCenter.x - capRadius * 0.3f, capCenter.y - capRadius * 0.3f),
            radius = capRadius * 1.4f
        ),
        radius = capRadius,
        center = capCenter
    )
    val fanTopY = capCenter.y + capRadius * 0.6f
    val fanLen = beadRadius * 1.9f
    for (i in -3..3) {
        val dx = i * beadRadius * 0.16f
        drawLine(
            color = if (i % 2 == 0) GoldBright.copy(alpha = 0.85f) else GoldDeep.copy(alpha = 0.9f),
            start = Offset(capCenter.x + dx * 0.25f, fanTopY),
            end = Offset(capCenter.x + dx, fanTopY + fanLen - kotlin.math.abs(i) * 1.2.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun normalizeAngle(angleRad: Double): Double {
    var a = angleRad % (2.0 * PI)
    if (a > PI) a -= 2.0 * PI
    if (a < -PI) a += 2.0 * PI
    return a
}
