package com.ace.coinrush

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NeonButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fontSize: TextUnit = 15.sp
) {
    val isrc = remember { MutableInteractionSource() }
    val pressed by isrc.collectIsPressedAsState()
    val sc by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 900f), label = "press"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = sc; scaleY = sc }
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (enabled) Brush.verticalGradient(listOf(color.copy(alpha = 0.30f), Color(0xDD0A1418)))
                else Brush.verticalGradient(listOf(Color(0x33445555), Color(0xDD0A1013)))
            )
            .border(1.5.dp, if (enabled) color.copy(alpha = 0.85f) else Color(0xFF3A464A), RoundedCornerShape(12.dp))
            .clickable(interactionSource = isrc, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFFF2FBFA) else Color(0xFF77858A),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xE60B1519))
            .border(1.dp, Color(0x5535E0C8), RoundedCornerShape(16.dp))
            .padding(14.dp),
        content = content
    )
}

fun DrawScope.drawStar(cx: Float, cy: Float, r: Float, color: Color, inner: Float = 0.45f) {
    val path = Path()
    for (i in 0 until 10) {
        val a = -PI / 2 + i * PI / 5
        val rr = if (i % 2 == 0) r else r * inner
        val x = cx + cos(a).toFloat() * rr
        val y = cy + sin(a).toFloat() * rr
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun Glyph(glyph: String, color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (glyph) {
            "left" -> {
                val p = Path()
                p.moveTo(w * 0.68f, h * 0.14f)
                p.lineTo(w * 0.28f, h * 0.5f)
                p.lineTo(w * 0.68f, h * 0.86f)
                p.close()
                drawPath(p, color)
            }
            "right" -> {
                val p = Path()
                p.moveTo(w * 0.32f, h * 0.14f)
                p.lineTo(w * 0.72f, h * 0.5f)
                p.lineTo(w * 0.32f, h * 0.86f)
                p.close()
                drawPath(p, color)
            }
            "jump" -> {
                val p = Path()
                p.moveTo(w * 0.5f, h * 0.12f)
                p.lineTo(w * 0.84f, h * 0.48f)
                p.lineTo(w * 0.62f, h * 0.48f)
                p.lineTo(w * 0.62f, h * 0.86f)
                p.lineTo(w * 0.38f, h * 0.86f)
                p.lineTo(w * 0.38f, h * 0.48f)
                p.lineTo(w * 0.16f, h * 0.48f)
                p.close()
                drawPath(p, color)
            }
            "attack" -> {
                drawLine(color, Offset(w * 0.2f, h * 0.82f), Offset(w * 0.78f, h * 0.18f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.34f, h * 0.42f), Offset(w * 0.6f, h * 0.62f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.16f, h * 0.9f), Offset(w * 0.27f, h * 0.75f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
            }
            "sprint" -> {
                for (i in 0 until 2) {
                    val off = i * w * 0.28f
                    val p = Path()
                    p.moveTo(w * 0.14f + off, h * 0.16f)
                    p.lineTo(w * 0.44f + off, h * 0.5f)
                    p.lineTo(w * 0.14f + off, h * 0.84f)
                    p.close()
                    drawPath(p, color)
                }
            }
            "pause" -> {
                drawRect(color, Offset(w * 0.24f, h * 0.22f), Size(w * 0.18f, h * 0.56f))
                drawRect(color, Offset(w * 0.58f, h * 0.22f), Size(w * 0.18f, h * 0.56f))
            }
            "star" -> drawStar(w * 0.5f, h * 0.52f, w * 0.42f, color)
            "lock" -> {
                drawRoundRect(color, Offset(w * 0.22f, h * 0.45f), Size(w * 0.56f, h * 0.42f), androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f))
                drawArc(color, 180f, 180f, false, Offset(w * 0.3f, h * 0.16f), Size(w * 0.4f, h * 0.52f), style = Stroke(w * 0.1f))
            }
            "key" -> {
                drawCircle(color, w * 0.16f, Offset(w * 0.28f, h * 0.42f), style = Stroke(w * 0.1f))
                drawLine(color, Offset(w * 0.42f, h * 0.48f), Offset(w * 0.86f, h * 0.82f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.66f, h * 0.68f), Offset(w * 0.74f, h * 0.56f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawLine(color, Offset(w * 0.78f, h * 0.78f), Offset(w * 0.86f, h * 0.66f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            }
            "heart" -> {
                val p = Path()
                p.moveTo(w * 0.5f, h * 0.88f)
                p.cubicTo(w * -0.08f, h * 0.5f, w * 0.14f, h * 0.06f, w * 0.5f, h * 0.34f)
                p.cubicTo(w * 0.86f, h * 0.06f, w * 1.08f, h * 0.5f, w * 0.5f, h * 0.88f)
                p.close()
                drawPath(p, color)
            }
            else -> drawCircle(color, w * 0.3f, Offset(w * 0.5f, h * 0.5f))
        }
    }
}

@Composable
fun ControlButton(
    glyph: String,
    size: Dp,
    color: Color,
    onDown: () -> Unit,
    onUp: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false
) {
    var pressed by remember { mutableStateOf(false) }
    val down by rememberUpdatedState(onDown)
    val up by rememberUpdatedState(onUp)
    val sc by animateFloatAsState(
        if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 1100f), label = "cb"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = sc; scaleY = sc }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    down()
                    waitForUpOrCancellation()
                    pressed = false
                    up()
                }
            }
            .background(
                if (pressed) color.copy(alpha = 0.45f) else if (filled) color.copy(alpha = 0.22f) else Color(0xB30A1418),
                CircleShape
            )
            .border(2.dp, color.copy(alpha = if (pressed) 1f else 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Glyph(glyph, if (pressed) Color.White else color, size * 0.48f)
    }
}

@Composable
fun AmbientBackdrop(color1: Color, color2: Color, accent: Color, emberCount: Int = 26) {
    val trans = rememberInfiniteTransition(label = "bg")
    val t by trans.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    val sweep = remember { Path() }
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(color1, color2), startY = 0f, endY = h))
        drawCircle(
            Brush.radialGradient(listOf(accent.copy(alpha = 0.16f), Color.Transparent), center = Offset(w * 0.72f, h * 0.32f), radius = h * 0.9f),
            radius = h * 0.9f, center = Offset(w * 0.72f, h * 0.32f)
        )
        drawCircle(
            Brush.radialGradient(listOf(accent.copy(alpha = 0.10f), Color.Transparent), center = Offset(w * 0.14f, h * 0.8f), radius = h * 0.8f),
            radius = h * 0.8f, center = Offset(w * 0.14f, h * 0.8f)
        )
        val time = t * 16f
        // slow parallax pillars
        var pi = 0
        while (pi < 5) {
            val px = ((pi * 220f - time * 7f) % (w + 260f) + w + 260f) % (w + 260f) - 100f
            drawRoundRect(Color(0x14000000), topLeft = Offset(px, 0f), size = Size(86f, h), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
            drawRoundRect(accent.copy(alpha = 0.08f), topLeft = Offset(px + 80f, 0f), size = Size(3f, h))
            pi++
        }
        for (i in 0 until emberCount) {
            val ex = ((i * 173f + time * (10f + (i % 4) * 6f)) % (w + 80f)) - 40f
            val ey = h - (((i * 111f + time * (16f + (i % 3) * 9f)) % (h + 60f)))
            val a = 0.10f + (i % 4) * 0.05f
            drawCircle(accent.copy(alpha = a), radius = 1.5f + (i % 3) * 1.2f, center = Offset(ex, ey))
        }
        val sx = -w * 0.4f + (t * 2f % 1f) * (w * 1.8f)
        sweep.reset()
        sweep.moveTo(sx, 0f)
        sweep.lineTo(sx + w * 0.16f, 0f)
        sweep.lineTo(sx + w * 0.06f, h)
        sweep.lineTo(sx - w * 0.1f, h)
        sweep.close()
        drawPath(sweep, Color.White.copy(alpha = 0.03f))
    }
}

@Composable
fun StatBar(label: String, value: Float, color: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label, color = Color(0xFF9FB2B6), fontSize = 10.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, softWrap = false, modifier = Modifier.width(36.dp)
        )
        Canvas(Modifier.weight(1f).height(8.dp)) {
            drawRoundRect(Color(0xFF1B2A2E), size = size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawRoundRect(color, size = Size(size.width * value.coerceIn(0.05f, 1f), size.height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
        }
    }
}
