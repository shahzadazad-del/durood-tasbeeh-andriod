package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSurfaceGlass
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPearl
import com.example.ui.theme.NotoNastaliqUrduFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EmeraldGeometricBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_emerald_bg_1798264930207)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize().background(EmeraldDeep)) {
        AsyncImage(
            model = R.drawable.img_emerald_bg_1798264930207,
            contentDescription = stringResource(R.string.cd_emerald_bg),
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.88f
        )
        // Subtle radial glow and deep velvet edge vignette for effortless text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to EmeraldDeep.copy(alpha = 0.42f),
                        0.32f to Color.Transparent,
                        0.72f to EmeraldDeep.copy(alpha = 0.36f),
                        1f to EmeraldDeep.copy(alpha = 0.82f)
                    )
                )
        )
        content()
    }
}

@Composable
fun OrnateGoldCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    borderAlpha: Float = 0.48f,
    backgroundColor: Color = EmeraldSurfaceGlass,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                GoldBright.copy(alpha = borderAlpha),
                GoldPrimary.copy(alpha = borderAlpha * 0.45f),
                GoldBright.copy(alpha = borderAlpha * 0.75f)
            )
        )
    )
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = backgroundColor,
            border = border,
            tonalElevation = 0.dp
        ) {
            Box(content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = backgroundColor,
            border = border,
            tonalElevation = 0.dp
        ) {
            Box(content = content)
        }
    }
}

@Composable
fun IslamicStarDivider(
    modifier: Modifier = Modifier,
    starSize: Dp = 14.dp,
    color: Color = GoldPrimary
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.8.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, color.copy(alpha = 0.65f))
                    )
                )
        )
        Spacer(Modifier.width(10.dp))
        IslamicStarIcon(modifier = Modifier.size(starSize), color = color)
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.8.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun IslamicStarIcon(
    modifier: Modifier = Modifier,
    color: Color = GoldPrimary,
    filled: Boolean = false
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.48f
        val innerR = outerR * 0.56f
        val path = Path()
        val points = 16
        for (i in 0 until points) {
            val angle = (i * 2.0 * PI / points) - (PI / 2.0)
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        if (filled) {
            drawPath(path, color = color)
        } else {
            drawPath(path, color = color, style = Stroke(width = 1.4.dp.toPx()))
            drawCircle(
                color = color.copy(alpha = 0.7f),
                radius = innerR * 0.35f,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun RtlArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    lineHeight: TextUnit = 40.sp,
    color: Color = GoldBright,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontSize = fontSize,
                lineHeight = lineHeight,
                color = color,
                textAlign = textAlign
            ),
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

@Composable
fun RtlUrduText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    lineHeight: TextUnit = 28.sp,
    color: Color = IvoryPearl.copy(alpha = 0.90f),
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier,
            style = TextStyle(
                fontFamily = NotoNastaliqUrduFontFamily,
                fontSize = fontSize,
                lineHeight = lineHeight,
                color = color,
                textAlign = textAlign
            ),
            maxLines = maxLines,
            overflow = overflow
        )
    }
}
