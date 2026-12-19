package com.ace.coinrush

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TextCutscene(ctl: AppController) {
    val lines = ctl.script
    var index by remember { mutableIntStateOf(0) }
    var shown by remember { mutableIntStateOf(0) }
    val line = lines.getOrNull(index)
    LaunchedEffect(index) {
        shown = 0
        val len = lines.getOrNull(index)?.text?.length ?: 0
        while (shown < len) {
            delay(24)
            shown += 1
        }
    }
    if (line == null) {
        LaunchedEffect(Unit) { ctl.onScriptDone() }
        return
    }
    val accent = c(line.color)
    val advance = {
        if (shown < line.text.length) {
            shown = line.text.length
        } else if (index < lines.size - 1) {
            index += 1
        } else {
            ctl.onScriptDone()
        }
    }
    val isrc = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize().clickable(interactionSource = isrc, indication = null) { advance() }) {
        AmbientBackdrop(Color(0xFF050C0F), Color(0xFF0C2224), accent)
        Row(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("STORY", color = accent.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .background(Color(0x55203034), RoundedCornerShape(8.dp))
                    .clickable { ctl.onScriptDone() }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text("SKIP", color = Color(0xFFB8C6CA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xF00A1418), RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VesperFace(accent)
                        Spacer(Modifier.width(10.dp))
                        Text(line.who, color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    }
                    Spacer(Modifier.height(8.dp))
                    val visible = line.text.substring(0, shown.coerceIn(0, line.text.length))
                    Text(visible, color = Color(0xFFE8F4F3), fontSize = 17.sp, lineHeight = 24.sp, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (shown < line.text.length) "..." else if (index < lines.size - 1) "TAP TO CONTINUE" else "TAP TO BEGIN",
                        color = accent.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun VesperFace(color: Color) {
    Canvas(Modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        drawCircle(color.copy(alpha = 0.18f), w * 0.5f, Offset(w * 0.5f, h * 0.5f))
        val hood = Path()
        hood.moveTo(w * 0.2f, h * 0.86f)
        hood.quadraticTo(w * 0.16f, h * 0.2f, w * 0.5f, h * 0.1f)
        hood.quadraticTo(w * 0.84f, h * 0.2f, w * 0.8f, h * 0.86f)
        hood.close()
        drawPath(hood, Color(0xFF101C20))
        drawCircle(Color(0xFF060B0D), w * 0.2f, Offset(w * 0.5f, h * 0.46f))
        drawRoundRect(color, Offset(w * 0.36f, h * 0.42f), Size(w * 0.1f, h * 0.05f), CornerRadius(2f, 2f))
        drawRoundRect(color, Offset(w * 0.54f, h * 0.42f), Size(w * 0.1f, h * 0.05f), CornerRadius(2f, 2f))
    }
}

fun animDuration(kind: String): Float = when (kind) {
    "w1_intro" -> 11f
    "boss_w1" -> 7f
    "key_w1" -> 5.6f
    "betrayal" -> 9f
    else -> 8f
}

@Composable
fun AnimCutscene(ctl: AppController) {
    val kind = ctl.animKind
    val dur = animDuration(kind)
    var t by remember(kind) { mutableFloatStateOf(0f) }
    val done by remember(kind) { derivedStateOf { t >= dur - 0.5f } }
    LaunchedEffect(kind) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    t = (t + dt).coerceAtMost(dur + 0.5f)
                }
                last = now
            }
        }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF03070A))) {
        Canvas(Modifier.fillMaxSize()) {
            val p = (t.coerceAtMost(dur) / dur).coerceIn(0f, 1f)
            drawAnimScene(kind, p, t, dur)
        }
        Box(Modifier.align(Alignment.TopEnd).padding(14.dp)) {
            Box(
                Modifier
                    .background(Color(0x44203034), RoundedCornerShape(8.dp))
                    .clickable { ctl.onAnimDone() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("SKIP", color = Color(0xFFB8C6CA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (done) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)) {
                NeonButton("CONTINUE", Color(0xFF35E0C8), { ctl.onAnimDone() })
            }
        }
    }
}

private fun ep(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

private fun seg(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)

private fun DrawScope.drawAnimScene(kind: String, p: Float, t: Float, dur: Float) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    scale(sc, sc, pivot = Offset.Zero) {
        when (kind) {
            "w1_intro" -> sceneW1Intro(t, viewW)
            "boss_w1" -> sceneBossIntro(t, viewW)
            "key_w1" -> sceneKey(t, viewW)
            "betrayal" -> sceneBetrayal(t, viewW)
            else -> sceneW1Intro(t, viewW)
        }
    }
}

private fun DrawScope.sceneW1Intro(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF040B0D), Color(0xFF0B2426)), startY = 0f, endY = VIEW_H))
    for (i in 0 until 26) {
        val dx = ((i * 173f + t * (10f + (i % 4) * 6f)) % (viewW + 80f)) - 40f
        val dy = 500f - ((i * 111f + t * (14f + (i % 3) * 8f)) % 520f)
        drawCircle(Color(0xFF59F2DE).copy(alpha = 0.08f + (i % 3) * 0.04f), radius = 1.6f + (i % 3), center = Offset(dx, dy))
    }
    val gateIn = ep(seg(t, 0f, 1.6f))
    val open = ep(seg(t, 2.3f, 4.4f))
    val shake = if (t > 2.2f && t < 4.4f) (1f - seg(t, 2.3f, 4.4f)) * 5f else 0f
    val sx = sin(t * 61f) * shake
    val sy = cos(t * 53f) * shake
    withTransform({ translate(sx, sy) }) {
        for (i in 0 until 5) {
            val px = viewW * 0.08f + i * viewW * 0.21f
            drawRect(Color(0xFF0D1E20).copy(alpha = gateIn), topLeft = Offset(px, 60f), size = Size(64f, 420f))
            drawRect(Color(0xFF122B2D).copy(alpha = gateIn), topLeft = Offset(px - 8f, 50f), size = Size(80f, 16f))
        }
        val gx = cx
        val gateCol = Color(0xFF16383A).copy(alpha = gateIn)
        val edgeCol = Color(0xFF35E0C8).copy(alpha = 0.75f * gateIn)
        drawRoundRect(gateCol, topLeft = Offset(gx - 130f, 130f), size = Size(260f, 360f), cornerRadius = CornerRadius(130f, 130f))
        drawRoundRect(edgeCol, topLeft = Offset(gx - 130f, 130f), size = Size(260f, 360f), cornerRadius = CornerRadius(130f, 130f), style = Stroke(4f))
        for (i in 0 until 8) {
            val lit = ep(seg(t, 0.5f + i * 0.16f, 0.9f + i * 0.16f))
            val ang = PI * 0.15 + i * PI * 0.1
            val rx = gx + cos(ang).toFloat() * 116f
            val ry = 230f + sin(ang).toFloat() * 116f + 40f
            drawCircle(Color(0xFF59F2DE).copy(alpha = 0.15f + lit * 0.7f), radius = 4f + lit * 3f, center = Offset(rx, ry))
        }
        val dragIn = ep(seg(t, 2.0f, 3.0f))
        if (dragIn > 0f) {
            val dx = gx
            val dy = 118f
            val dragon = Path()
            dragon.moveTo(dx - 60f, dy + 14f)
            dragon.quadraticTo(dx - 20f, dy - 26f, dx + 24f, dy - 6f)
            dragon.lineTo(dx + 56f, dy - 18f)
            dragon.lineTo(dx + 44f, dy + 8f)
            dragon.lineTo(dx + 10f, dy + 18f)
            dragon.quadraticTo(dx - 26f, dy + 30f, dx - 60f, dy + 14f)
            dragon.close()
            drawPath(dragon, Color(0xFF0A1719).copy(alpha = dragIn))
            drawCircle(Color(0xFFFF7A3C).copy(alpha = 0.4f + 0.5f * sin(t * 9f).coerceAtLeast(0f)), radius = 7f, center = Offset(dx + 30f, dy - 4f))
            drawCircle(Color(0xFFFFE27A).copy(alpha = dragIn), radius = 2.6f, center = Offset(dx + 30f, dy - 4f))
        }
        if (open > 0f) {
            val gap = open * 96f
            drawRect(Color(0xFF021012), topLeft = Offset(gx - gap, 170f), size = Size(gap * 2f, 320f))
            drawRect(
                Brush.verticalGradient(listOf(Color(0xB3B8FFF2), Color(0x8835E0C8), Color(0x00021012)), startY = 170f, endY = 490f),
                topLeft = Offset(gx - gap, 170f), size = Size(gap * 2f, 320f)
            )
            drawRect(Color(0xFFE8FFFA).copy(alpha = 0.75f * open), topLeft = Offset(gx - gap * 0.18f, 170f), size = Size(gap * 0.36f, 320f))
            for (i in 0 until 5) {
                val a = (i - 2) * 0.12f
                drawLine(
                    Color(0xFF9FF7EA).copy(alpha = 0.16f * open),
                    Offset(gx, 340f), Offset(gx + sin(a + t * 0.2f) * 360f, 340f - cos(a) * 260f), strokeWidth = 10f
                )
            }
        }
    }
    val slimeIn = ep(seg(t, 3.4f, 5.6f))
    if (slimeIn > 0f) {
        val sxp = cx - 190f
        val syy = VIEW_H + 40f - slimeIn * 190f
        val squash = sin(t * 4.2f) * 4f
        drawOval(
            Brush.radialGradient(listOf(Color(0xFF6FE7A8), Color(0xFF1F6B4B)), center = Offset(sxp - 10f, syy - 20f), radius = 80f),
            topLeft = Offset(sxp - 52f, syy - 38f - squash), size = Size(104f, 76f + squash)
        )
        drawOval(Color(0x44FFFFFF), topLeft = Offset(sxp - 28f, syy - 28f), size = Size(22f, 12f))
        val blink = (t % 2.6f) > 2.45f
        if (!blink) {
            drawCircle(Color(0xFFF2FFF8), radius = 11f, center = Offset(sxp - 14f, syy - 12f))
            drawCircle(Color(0xFFF2FFF8), radius = 11f, center = Offset(sxp + 16f, syy - 12f))
            drawCircle(Color(0xFF0A1F18), radius = 5f, center = Offset(sxp - 11f, syy - 10f))
            drawCircle(Color(0xFF0A1F18), radius = 5f, center = Offset(sxp + 19f, syy - 10f))
        }
    }
    val statIn = ep(seg(t, 5.6f, 7.6f))
    if (statIn > 0f) {
        val stx = cx + 250f
        val col = Color(0xFF244448).copy(alpha = statIn)
        val hi = Color(0xFF3E6B6E).copy(alpha = statIn)
        drawRoundRect(col, topLeft = Offset(stx - 46f, 210f), size = Size(92f, 270f), cornerRadius = CornerRadius(14f, 14f))
        drawRoundRect(hi, topLeft = Offset(stx - 34f, 190f), size = Size(68f, 44f), cornerRadius = CornerRadius(12f, 12f))
        drawRoundRect(col, topLeft = Offset(stx - 86f, 230f), size = Size(34f, 200f), cornerRadius = CornerRadius(12f, 12f))
        drawRoundRect(col, topLeft = Offset(stx + 52f, 230f), size = Size(34f, 200f), cornerRadius = CornerRadius(12f, 12f))
        val eyeLit = ep(seg(t, 6.6f, 7.3f))
        drawRoundRect(Color(0xFF59F2DE).copy(alpha = eyeLit), topLeft = Offset(stx - 18f, 208f), size = Size(36f, 6f), cornerRadius = CornerRadius(3f, 3f))
        drawCircle(Color(0x6659F2DE).copy(alpha = 0.4f * eyeLit), radius = 34f, center = Offset(stx, 211f))
        val glint = seg(t, 7.2f, 8.2f)
        drawLine(Color(0xFFB8D0D2).copy(alpha = statIn), Offset(stx - 110f, 480f), Offset(stx - 116f, 384f), strokeWidth = 9f, cap = StrokeCap.Round)
        drawLine(Color(0xFF59F2DE).copy(alpha = statIn), Offset(stx - 96f, 434f), Offset(stx - 134f, 436f), strokeWidth = 7f, cap = StrokeCap.Round)
        if (glint > 0f && glint < 1f) {
            val gy = 470f - glint * 90f
            drawLine(Color.White.copy(alpha = sin(glint * PI).toFloat() * 0.9f), Offset(stx - 140f, gy - 8f), Offset(stx - 86f, gy + 8f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
    }
    val slash = seg(t, 8.3f, 9.1f)
    if (slash > 0f && slash < 1f) {
        val lx = -200f + slash * (viewW + 400f)
        drawLine(Color(0xFFB8FFF2).copy(alpha = 0.9f * sin(slash * PI).toFloat()), Offset(lx - 160f, 80f), Offset(lx + 160f, 460f), strokeWidth = 26f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.8f * sin(slash * PI).toFloat()), Offset(lx - 150f, 84f), Offset(lx + 170f, 464f), strokeWidth = 8f, cap = StrokeCap.Round)
    }
    val titleIn = ep(seg(t, 8.9f, 10.2f))
    if (titleIn > 0f) {
        drawRect(Color(0xD9030A0C).copy(alpha = 0.72f * titleIn), topLeft = Offset(0f, 190f), size = Size(viewW, 150f))
        val glow = 0.75f + 0.25f * sin(t * 3f)
        drawStr("WORLD I", cx, 262f, 64f, Color(0xFF59F2DE).copy(alpha = titleIn * glow), 1, true)
        drawStr("ASHEN GATE", cx, 308f, 30f, Color(0xFFE8F4F3).copy(alpha = titleIn), 1, true)
        drawStr("The gate remembers everyone who falls here.", cx, 334f, 13f, Color(0xFF9FB2B6).copy(alpha = titleIn), 1, false)
    }
}

private fun DrawScope.sceneBossIntro(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF04100F), Color(0xFF0E2A29)), startY = 0f, endY = VIEW_H))
    val rumble = (0.3f + seg(t, 0f, 3f) * 0.7f) * (if (t < 4.6f) 1f else (1f - seg(t, 4.6f, 5.4f)).coerceAtLeast(0f))
    val sx = sin(t * 57f) * 6f * rumble
    val sy = cos(t * 47f) * 5f * rumble
    withTransform({ translate(sx, sy) }) {
        drawRect(Color(0xFF122224), topLeft = Offset(0f, 470f), size = Size(viewW, 70f))
        drawLine(Color(0xFF35E0C8), Offset(0f, 471f), Offset(viewW, 471f), strokeWidth = 2.5f)
        val crack = ep(seg(t, 0.3f, 1.8f))
        for (i in 0 until 7) {
            val cxp = cx - 220f + i * 70f
            drawLine(Color(0xFFFFB84D).copy(alpha = 0.15f + 0.55f * crack), Offset(cxp, 474f), Offset(cxp + 26f, 474f - 22f - (i % 3) * 10f), strokeWidth = 3f)
        }
        val rise = ep(seg(t, 1.0f, 3.2f))
        val body = 330f * rise
        val col = Color(0xFF203B3E)
        val colHi = Color(0xFF3B6468)
        val baseY = 470f
        val topY = baseY - body
        if (rise > 0f) {
            drawRoundRect(col, topLeft = Offset(cx - 90f, baseY - body * 0.32f), size = Size(70f, body * 0.32f), cornerRadius = CornerRadius(12f, 12f))
            drawRoundRect(col, topLeft = Offset(cx + 20f, baseY - body * 0.32f), size = Size(70f, body * 0.32f), cornerRadius = CornerRadius(12f, 12f))
            drawRoundRect(colHi, topLeft = Offset(cx - 136f, topY + body * 0.22f), size = Size(52f, body * 0.46f), cornerRadius = CornerRadius(18f, 18f))
            drawRoundRect(colHi, topLeft = Offset(cx + 84f, topY + body * 0.22f), size = Size(52f, body * 0.46f), cornerRadius = CornerRadius(18f, 18f))
            drawRoundRect(col, topLeft = Offset(cx - 96f, topY + body * 0.12f), size = Size(192f, body * 0.62f), cornerRadius = CornerRadius(22f, 22f))
            drawRoundRect(colHi.copy(alpha = 0.7f), topLeft = Offset(cx - 80f, topY + body * 0.16f), size = Size(160f, 20f), cornerRadius = CornerRadius(8f, 8f))
            drawRoundRect(colHi, topLeft = Offset(cx - 40f, topY - 6f), size = Size(80f, 54f), cornerRadius = CornerRadius(14f, 14f))
            val eye = ep(seg(t, 3.2f, 3.8f))
            drawRoundRect(Color(0xFFFF5C7A).copy(alpha = eye), topLeft = Offset(cx - 26f, topY + 18f), size = Size(52f, 8f), cornerRadius = CornerRadius(4f, 4f))
            val pulse = 0.5f + 0.5f * sin(t * 5f)
            drawCircle(Color(0xFFFFB84D).copy(alpha = 0.25f + 0.25f * pulse), radius = 46f + pulse * 10f, center = Offset(cx, topY + body * 0.42f))
            drawCircle(Color(0xFFFFB84D), radius = 20f, center = Offset(cx, topY + body * 0.42f))
            drawCircle(Color(0xFFFFF3D0), radius = 9f, center = Offset(cx, topY + body * 0.42f))
            drawLine(Color(0xFF59F2DE).copy(alpha = 0.8f), Offset(cx - 70f, topY + body * 0.28f), Offset(cx - 40f, topY + body * 0.38f), strokeWidth = 4f)
            drawLine(Color(0xFF59F2DE).copy(alpha = 0.8f), Offset(cx + 66f, topY + body * 0.44f), Offset(cx + 32f, topY + body * 0.52f), strokeWidth = 4f)
        }
        val roar = seg(t, 3.4f, 4.6f)
        if (roar > 0f && roar < 1f) {
            for (i in 0 until 3) {
                val r = 60f + roi(roar, i) * 360f
                drawCircle(Color(0xFFFF5C7A).copy(alpha = (1f - roi(roar, i)) * 0.45f), radius = r, center = Offset(cx, 300f), style = Stroke(6f))
            }
        }
    }
    if (t > 3.2f && t < 3.5f) drawRect(Color.White.copy(alpha = 0.5f * (1f - seg(t, 3.2f, 3.5f))), size = Size(viewW, VIEW_H))
    val titleIn = ep(seg(t, 4.4f, 5.6f))
    if (titleIn > 0f) {
        drawRect(Color(0xCC030A0C).copy(alpha = 0.7f * titleIn), topLeft = Offset(0f, 196f), size = Size(viewW, 130f))
        drawStr("THE GATE COLOSSUS", cx, 262f, 46f, Color(0xFFFFB84D).copy(alpha = titleIn), 1, true)
        drawStr("Guardian of the First Key", cx, 296f, 18f, Color(0xFFE8F4F3).copy(alpha = titleIn), 1, false)
    }
}

private fun roi(p: Float, i: Int): Float {
    val v = (p * 1.3f - i * 0.22f).coerceIn(0f, 1f)
    return v
}

private fun DrawScope.sceneKey(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF04100F), Color(0xFF0C2324)), startY = 0f, endY = VIEW_H))
    val beam = ep(seg(t, 0f, 1.2f))
    drawRect(
        Brush.horizontalGradient(listOf(Color(0x00FFE08A), Color(0x66FFE08A), Color(0x00FFE08A)), startX = cx - 140f, endX = cx + 140f),
        topLeft = Offset(cx - 140f, 0f), size = Size(280f, VIEW_H)
    )
    drawRect(Color(0x33FFF2C8).copy(alpha = beam), topLeft = Offset(cx - 54f, 0f), size = Size(108f, VIEW_H))
    for (i in 0 until 20) {
        val a = i * 0.62f + t * 1.4f
        val d = (220f - (t * 60f + (i % 5) * 22f)).coerceAtLeast(20f)
        val px = cx + cos(a) * d
        val py = 250f + sin(a) * d * 0.7f
        drawCircle(Color(0xFFFFE08A).copy(alpha = 0.5f), radius = 2.5f, center = Offset(px, py))
    }
    val drop = ep(seg(t, 0.4f, 2.4f))
    val ky = -80f + drop * 310f
    val rot = (1f - drop) * 480f + sin(t * 2f) * 4f
    withTransform({
        translate(cx, ky)
        rotate(rot, pivot = Offset.Zero)
    }) {
        drawCircle(Color(0x44FFD54A), radius = 62f, center = Offset.Zero)
        drawCircle(Color(0xFFFFD54A), radius = 20f, center = Offset(0f, -34f), style = Stroke(9f))
        drawLine(Color(0xFFFFD54A), Offset(0f, -14f), Offset(0f, 58f), strokeWidth = 9f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD54A), Offset(0f, 34f), Offset(20f, 34f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD54A), Offset(0f, 48f), Offset(14f, 48f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFF6D0), radius = 5f, center = Offset(-6f, -40f))
    }
    val burst = seg(t, 2.3f, 3.3f)
    if (burst > 0f && burst < 1f) {
        drawCircle(Color(0xFFFFE08A).copy(alpha = (1f - burst) * 0.6f), radius = 30f + burst * 260f, center = Offset(cx, 230f), style = Stroke(8f))
        drawRect(Color.White.copy(alpha = 0.35f * (1f - burst)), size = Size(viewW, VIEW_H))
    }
    val titleIn = ep(seg(t, 2.8f, 4.0f))
    if (titleIn > 0f) {
        drawStr("GATE KEY I", cx, 452f, 44f, Color(0xFFFFE08A).copy(alpha = titleIn), 1, true)
        drawStr("World II — Sunken Forest awaits", cx, 482f, 16f, Color(0xFFE8F4F3).copy(alpha = titleIn), 1, false)
    }
}

private fun DrawScope.sceneBetrayal(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF060B10), Color(0xFF101C26)), startY = 0f, endY = VIEW_H))
    val turn = ep(seg(t, 2.4f, 4.2f))
    val teal = Color(0xFF35E0C8)
    val red = Color(0xFFFF4D5E)
    val col = Color(
        (teal.red + (red.red - teal.red) * turn),
        (teal.green + (red.green - teal.green) * turn),
        (teal.blue + (red.blue - teal.blue) * turn)
    )
    val bob = sin(t * 2.2f) * 8f
    val vy = 230f + bob
    drawCircle(col.copy(alpha = 0.14f + 0.1f * turn), radius = 150f, center = Offset(cx, vy))
    val cloak = Path()
    cloak.moveTo(cx - 74f, vy + 150f)
    cloak.quadraticTo(cx - 84f, vy - 60f, cx, vy - 110f)
    cloak.quadraticTo(cx + 84f, vy - 60f, cx + 74f, vy + 150f)
    for (i in 0 until 5) {
        val tx = cx + 74f - i * 30f
        cloak.quadraticTo(tx - 14f, vy + 172f + sin(t * 5f + i).toFloat() * 8f, tx - 29f, vy + 150f)
    }
    cloak.close()
    drawPath(cloak, Color(0xFF0A1318))
    drawPath(cloak, col.copy(alpha = 0.35f), style = Stroke(3f))
    drawCircle(Color(0xFF05090B), radius = 36f, center = Offset(cx, vy - 42f))
    drawRoundRect(col, topLeft = Offset(cx - 22f, vy - 50f), size = Size(16f, 6f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(col, topLeft = Offset(cx + 6f, vy - 50f), size = Size(16f, 6f), cornerRadius = CornerRadius(3f, 3f))
    val raise = ep(seg(t, 3.4f, 4.8f))
    if (raise > 0f) {
        drawLine(Color(0xFFB8D0D2), Offset(cx + 60f, vy + 20f), Offset(cx + 60f + raise * 70f, vy + 20f - raise * 180f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(red.copy(alpha = 0.8f * turn), Offset(cx + 60f, vy + 20f), Offset(cx + 60f + raise * 70f, vy + 20f - raise * 180f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    val crack = ep(seg(t, 4.2f, 5.6f))
    for (i in 0 until 9) {
        val cxp = cx - 300f + i * 75f
        drawLine(red.copy(alpha = 0.7f * crack), Offset(cxp, 472f), Offset(cxp + 24f, 472f - 26f - (i % 3) * 12f), strokeWidth = 3.5f)
    }
    val slash = seg(t, 5.6f, 6.5f)
    if (slash > 0f && slash < 1f) {
        val lx = -200f + slash * (viewW + 400f)
        drawLine(Color(0xFFFF4D5E).copy(alpha = 0.9f * sin(slash * PI).toFloat()), Offset(lx - 180f, 80f), Offset(lx + 180f, 460f), strokeWidth = 34f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f * sin(slash * PI).toFloat()), Offset(lx - 170f, 84f), Offset(lx + 190f, 464f), strokeWidth = 9f, cap = StrokeCap.Round)
    }
    val flash = seg(t, 5.8f, 6.2f)
    if (flash > 0f && flash < 1f) drawRect(Color(0xFFFFE6EA).copy(alpha = 0.5f * (1f - flash)), size = Size(viewW, VIEW_H))
    val titleIn = ep(seg(t, 6.4f, 7.6f))
    if (titleIn > 0f) {
        drawRect(Color(0xCC0A0406).copy(alpha = 0.72f * titleIn), topLeft = Offset(0f, 190f), size = Size(viewW, 150f))
        drawStr("BETRAYAL", cx, 264f, 60f, Color(0xFFFF4D5E).copy(alpha = titleIn), 1, true)
        drawStr("The Emissary serves only the System.", cx, 304f, 18f, Color(0xFFE8F4F3).copy(alpha = titleIn), 1, false)
    }
}
