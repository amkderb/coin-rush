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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor

// A pixel button: hard corners, a three-pixel frame, one flat face and a brighter inset
// line. Nothing glows and nothing rounds off.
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
        if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 1200f), label = "press"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = sc; scaleY = sc }
            .background(if (enabled) Color(0xF20A1418) else Color(0xF20A1013), PX_CORNER)
            .border(3.dp, if (enabled) color.copy(alpha = if (pressed) 1f else 0.8f) else Color(0xFF3A464A), PX_CORNER)
            .clickable(interactionSource = isrc, indication = null, enabled = enabled) { Sound.play("click"); onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(color.copy(alpha = if (enabled) 0.16f else 0.05f), Offset(3f, 3f), Size(size.width - 6f, size.height - 6f))
            drawRect(color.copy(alpha = if (enabled) 0.55f else 0.2f), Offset(3f, 3f), Size(size.width - 6f, 2f))
        }
        Text(
            text = text,
            color = if (enabled) Color(0xFFF2FBFA) else Color(0xFF77858A),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .background(Color(0xF20B1519), PX_CORNER)
            .border(3.dp, Color(0xFF3E6A66), PX_CORNER)
            .padding(12.dp),
        content = content
    )
}

fun DrawScope.drawStar(cx: Float, cy: Float, r: Float, color: Color, inner: Float = 0.45f) {
    val s = r / 6f
    drawRect(color, Offset(cx - s * 1.5f, cy - s * 6f), Size(s * 3f, s * 4f))
    drawRect(color, Offset(cx - s * 6f, cy - s * 2f), Size(s * 12f, s * 3f))
    drawRect(color, Offset(cx - s * 4f, cy + s * 1f), Size(s * 8f, s * 2f))
    drawRect(color, Offset(cx - s * 3f, cy + s * 3f), Size(s * 2f, s * 2f))
    drawRect(color, Offset(cx + s * 1f, cy + s * 3f), Size(s * 2f, s * 2f))
    if (inner < 0f) return
}

@Composable
fun Glyph(glyph: String, color: Color, size: Dp) {
    Canvas(Modifier.size(size)) {
        val u = this.size.minDimension / 12f
        fun blk(cx: Int, cy: Int, w: Int, h: Int, col: Color = color) {
            drawRect(col, Offset(cx * u, cy * u), Size(w * u, h * u))
        }
        when (glyph) {
            "left" -> {
                blk(6, 3, 2, 2); blk(4, 5, 2, 2); blk(2, 7, 2, 2); blk(4, 9, 2, 2); blk(6, 11, 2, 2)
            }
            "right" -> {
                blk(4, 3, 2, 2); blk(6, 5, 2, 2); blk(8, 7, 2, 2); blk(6, 9, 2, 2); blk(4, 11, 2, 2)
            }
            "jump" -> {
                blk(5, 1, 2, 2); blk(4, 3, 2, 2); blk(6, 3, 2, 2); blk(3, 5, 2, 2); blk(7, 5, 2, 2)
                blk(5, 5, 2, 2); blk(5, 7, 2, 4)
            }
            "attack" -> {
                blk(8, 2, 2, 2); blk(7, 4, 2, 2); blk(5, 6, 2, 2); blk(3, 8, 2, 2); blk(2, 10, 2, 2)
                blk(4, 8, 2, 2)
            }
            "sprint" -> {
                blk(2, 3, 3, 2); blk(4, 5, 3, 2); blk(2, 7, 3, 2); blk(6, 3, 3, 2); blk(8, 5, 3, 2); blk(6, 7, 3, 2)
            }
            "pause" -> {
                blk(3, 2, 2, 8); blk(7, 2, 2, 8)
            }
            "star" -> {
                blk(5, 1, 2, 3); blk(1, 4, 10, 2); blk(3, 6, 6, 2); blk(2, 8, 2, 2); blk(8, 8, 2, 2)
            }
            "lock" -> {
                blk(4, 2, 4, 2); blk(2, 4, 2, 3); blk(8, 4, 2, 3); blk(2, 7, 8, 5); blk(5, 9, 2, 2)
            }
            "key" -> {
                // 2.6: a clear horizontal key - round bow on the left, shaft to the right, two teeth down.
                // (The old vertical key read as a "9." at slot size.)
                blk(1, 3, 5, 1); blk(1, 7, 5, 1); blk(1, 4, 1, 3); blk(5, 4, 1, 3)
                blk(6, 4, 6, 2)
                blk(8, 6, 1, 2); blk(10, 6, 1, 2)
            }
            "heart" -> {
                blk(3, 2, 2, 2); blk(7, 2, 2, 2); blk(2, 4, 8, 2); blk(3, 6, 6, 2); blk(5, 8, 2, 2)
            }
            // 2.19: Sword Art - a four-point burst with a bright core
            "art" -> {
                blk(5, 1, 2, 10); blk(1, 5, 10, 2); blk(4, 3, 2, 6); blk(6, 3, 2, 6); blk(3, 4, 6, 2); blk(3, 6, 6, 2)
                blk(5, 5, 2, 2, Color.White)
            }
            else -> blk(4, 4, 4, 4)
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
    filled: Boolean = false,
    label: String = glyph
) {
    var pressed by remember { mutableStateOf(false) }
    val down by rememberUpdatedState(onDown)
    val up by rememberUpdatedState(onUp)
    val sc by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 1400f), label = "cb"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = sc; scaleY = sc }
            // 2.19: name each touch control for accessibility (and so the Gauntlet can find it)
            .semantics { contentDescription = label }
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
            .background(if (pressed) color.copy(alpha = 0.5f) else if (filled) color.copy(alpha = 0.22f) else Color(0xB30A1418), PX_CORNER)
            .border(3.dp, color.copy(alpha = if (pressed) 1f else 0.65f), PX_CORNER),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(color.copy(alpha = if (pressed) 0.35f else 0.14f), Offset(3f, 3f), Size(this.size.width - 6f, this.size.height * 0.35f))
        }
        Glyph(glyph, if (pressed) Color.White else color, size * 0.5f)
    }
}

// Menu backdrop: flat bands, blocky pillars and hard embers. No radial glow, no sweeps.
@Composable
fun AmbientBackdrop(color1: Color, color2: Color, accent: Color, emberCount: Int = 26) {
    val trans = rememberInfiniteTransition(label = "bg")
    val t by trans.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(bandV(listOf(color1, color2, Color(0xFF05090B)), startY = 0f, endY = h))
        val time = t * 16f
        var pi = 0
        while (pi < 6) {
            val px = ((pi * 220f - time * 7f) % (w + 260f) + w + 260f) % (w + 260f) - 100f
            drawRect(Color(0x22000000), Offset(floor(px), 0f), Size(86f, h))
            drawRect(accent.copy(alpha = 0.10f), Offset(floor(px) + 80f, 0f), Size(3f, h))
            drawRect(accent.copy(alpha = 0.06f), Offset(floor(px), h * 0.62f), Size(86f, 4f))
            pi++
        }
        var i = 0
        while (i < emberCount) {
            val ex = ((i * 173f + time * (10f + (i % 4) * 6f)) % (w + 80f)) - 40f
            val ey = h - (((i * 111f + time * (16f + (i % 3) * 9f)) % (h + 60f)))
            val a = 0.14f + (i % 4) * 0.08f
            drawRect(accent.copy(alpha = a), Offset(floor(ex), floor(ey)), Size(3f + (i % 3) * 2f, 3f + (i % 3) * 2f))
            i++
        }
    }
}

@Composable
fun StatBar(label: String, value: Float, color: Color, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label, color = Color(0xFF9FB2B6), fontSize = 9.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, softWrap = false, fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(if (Lang.arabic) 52.dp else 34.dp)
        )
        Canvas(Modifier.weight(1f).height(9.dp)) {
            drawRect(Color(0xFF1B2A2E), Offset.Zero, size)
            val segs = 10
            val lit = (value.coerceIn(0f, 1f) * segs).toInt()
            var s = 0
            while (s < segs) {
                if (s < lit) drawRect(color, Offset(s * (size.width / segs) + 1f, 1f), Size(size.width / segs - 2f, size.height - 2f))
                s++
            }
        }
    }
}
