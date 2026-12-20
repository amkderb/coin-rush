package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun worldOfKind(kind: String): Int {
    val d = kind.firstOrNull { it.isDigit() }?.digitToIntOrNull() ?: 1
    return (d - 1).coerceIn(0, 4)
}

private fun sep(x: Float): Float {
    val cc = x.coerceIn(0f, 1f)
    return cc * cc * (3f - 2f * cc)
}

private fun sseg(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)

private fun DrawScope.dust(viewW: Float, t: Float, col: Color, n: Int) {
    var i = 0
    while (i < n) {
        val dx = ((i * 173f + t * (10f + (i % 4) * 6f)) % (viewW + 80f)) - 40f
        val dy = 500f - ((i * 111f + t * (14f + (i % 3) * 8f)) % 520f)
        drawCircle(col.copy(alpha = 0.08f + (i % 3) * 0.04f), radius = 1.6f + (i % 3), center = Offset(dx, dy))
        i++
    }
}

fun DrawScope.sceneWorldIntro(t: Float, viewW: Float, world: Int) {
    val w = Content.world(world)
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stone = c(w.stone)
    drawRect(Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = VIEW_H))
    dust(viewW, t, glow, 22)
    val cx = viewW * 0.5f
    val gateIn = sep(sseg(t, 0f, 1.4f))
    var i = 0
    while (i < 5) {
        val px = viewW * 0.08f + i * viewW * 0.21f
        drawRect(stone.copy(alpha = gateIn), topLeft = Offset(px, 80f), size = Size(64f, 400f))
        drawRect(accent.copy(alpha = 0.16f * gateIn), topLeft = Offset(px + 56f, 80f), size = Size(8f, 400f))
        drawRect(stone.copy(alpha = gateIn), topLeft = Offset(px - 8f, 70f), size = Size(80f, 16f))
        i++
    }
    drawRoundRect(stone.copy(alpha = gateIn), topLeft = Offset(cx - 130f, 130f), size = Size(260f, 360f), cornerRadius = CornerRadius(130f, 130f))
    drawRoundRect(accent.copy(alpha = 0.8f * gateIn), topLeft = Offset(cx - 130f, 130f), size = Size(260f, 360f), cornerRadius = CornerRadius(130f, 130f), style = Stroke(4f))
    val open = sep(sseg(t, 1.8f, 3.6f))
    if (open > 0f) {
        val gap = open * 90f
        drawRect(Color(0xFF02100F), topLeft = Offset(cx - gap, 176f), size = Size(gap * 2f, 314f))
        drawRect(
            Brush.verticalGradient(listOf(glow.copy(alpha = 0.55f * open), accent.copy(alpha = 0.30f * open), Color.Transparent), startY = 176f, endY = 490f),
            topLeft = Offset(cx - gap, 176f), size = Size(gap * 2f, 314f)
        )
        drawRect(Color(0xE6FFFFFF).copy(alpha = 0.6f * open), topLeft = Offset(cx - gap * 0.15f, 176f), size = Size(gap * 0.3f, 314f))
    }
    val walk = sep(sseg(t, 3.2f, 5.6f))
    if (walk > 0f) {
        var k = 0
        while (k < 3) {
            val sx = cx - 170f + k * 170f + (1f - walk) * 60f * (if (k % 2 == 0) 1f else -1f)
            val sy = 460f
            val h = 60f + k * 14f
            val bob = sin(t * 2f + k) * 3f
            drawRoundRect(Color(0xFF07100F).copy(alpha = 0.9f * walk), topLeft = Offset(sx - 18f, sy - h + bob), size = Size(36f, h), cornerRadius = CornerRadius(12f, 12f))
            drawRoundRect(accent.copy(alpha = 0.7f * walk), topLeft = Offset(sx - 18f, sy - h + bob), size = Size(36f, h), cornerRadius = CornerRadius(12f, 12f), style = Stroke(2f))
            drawCircle(glow.copy(alpha = walk), radius = 3f, center = Offset(sx - 6f, sy - h + 18f + bob))
            drawCircle(glow.copy(alpha = walk), radius = 3f, center = Offset(sx + 6f, sy - h + 18f + bob))
            k++
        }
    }
    drawRect(stone.copy(alpha = 0.9f * gateIn), topLeft = Offset(0f, 490f), size = Size(viewW, 60f))
    drawRect(glow.copy(alpha = 0.7f), topLeft = Offset(0f, 490f), size = Size(viewW, 3f))
    val slash = sseg(t, 7.4f, 8.2f)
    if (slash > 0f && slash < 1f) {
        val lx = -200f + slash * (viewW + 400f)
        drawLine(Color(0xFFFFFFFF).copy(alpha = 0.85f * sin(slash * PI).toFloat()), Offset(lx - 160f, 60f), Offset(lx + 160f, 460f), strokeWidth = 22f, cap = StrokeCap.Round)
    }
    val titleIn = sep(sseg(t, 8.0f, 9.4f))
    if (titleIn > 0f && !Lang.arabic) {
        drawRect(Color(0xE605090B).copy(alpha = 0.7f * titleIn), topLeft = Offset(0f, 186f), size = Size(viewW, 150f))
        val pulse = 0.75f + 0.25f * sin(t * 3f)
        drawStr("WORLD " + w.roman, cx, 258f, 62f, accent.copy(alpha = titleIn * pulse), 1, true)
        drawStr(w.name.uppercase(), cx, 304f, 30f, Color(0xFFF2FBFA).copy(alpha = titleIn), 1, true)
        drawStr(w.tagline, cx, 332f, 13f, Color(0xFFCFE0E4).copy(alpha = titleIn), 1, false)
    }
}

fun DrawScope.sceneBossIntroFor(t: Float, viewW: Float, world: Int) {
    val w = Content.world(world)
    val accent = c(w.accent)
    val glow = c(w.glow)
    val boss = MapContent.worldBossKind(world)
    val bossCol = c(boss.accent)
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = VIEW_H))
    dust(viewW, t, glow, 18)
    val rumble = (0.3f + sseg(t, 0f, 3f) * 0.7f) * (if (t < 4.6f) 1f else (1f - sseg(t, 4.6f, 5.4f)).coerceAtLeast(0f))
    val sx = sin(t * 57f) * 6f * rumble
    val sy = cos(t * 47f) * 5f * rumble
    withTransform({ translate(sx, sy) }) {
        drawRect(c(w.stone).copy(alpha = 0.95f), topLeft = Offset(0f, 470f), size = Size(viewW, 70f))
        drawLine(accent, Offset(0f, 471f), Offset(viewW, 471f), strokeWidth = 2.5f)
        val crack = sep(sseg(t, 0.3f, 1.8f))
        var i = 0
        while (i < 8) {
            val cxp = cx - 260f + i * 70f
            drawLine(glow.copy(alpha = 0.15f + 0.6f * crack), Offset(cxp, 474f), Offset(cxp + 26f, 474f - 22f - (i % 3) * 10f), strokeWidth = 3f)
            i++
        }
        val rise = sep(sseg(t, 1.0f, 3.2f))
        val body = 330f * rise
        val baseY = 470f
        val topY = baseY - body
        if (rise > 0f) {
            drawRoundRect(c(w.stone), topLeft = Offset(cx - 95f, baseY - body * 0.34f), size = Size(74f, body * 0.34f), cornerRadius = CornerRadius(14f, 14f))
            drawRoundRect(c(w.stone), topLeft = Offset(cx + 21f, baseY - body * 0.34f), size = Size(74f, body * 0.34f), cornerRadius = CornerRadius(14f, 14f))
            drawRoundRect(c(w.stoneTop), topLeft = Offset(cx - 140f, topY + body * 0.22f), size = Size(54f, body * 0.48f), cornerRadius = CornerRadius(18f, 18f))
            drawRoundRect(c(w.stoneTop), topLeft = Offset(cx + 86f, topY + body * 0.22f), size = Size(54f, body * 0.48f), cornerRadius = CornerRadius(18f, 18f))
            drawRoundRect(c(w.stone), topLeft = Offset(cx - 98f, topY + body * 0.12f), size = Size(196f, body * 0.62f), cornerRadius = CornerRadius(22f, 22f))
            drawRoundRect(accent.copy(alpha = 0.35f), topLeft = Offset(cx - 80f, topY + body * 0.16f), size = Size(160f, 18f), cornerRadius = CornerRadius(8f, 8f))
            drawRoundRect(c(w.stoneTop), topLeft = Offset(cx - 42f, topY - 8f), size = Size(84f, 56f), cornerRadius = CornerRadius(14f, 14f))
            val eye = sep(sseg(t, 3.2f, 3.8f))
            drawRoundRect(bossCol.copy(alpha = eye), topLeft = Offset(cx - 26f, topY + 18f), size = Size(52f, 8f), cornerRadius = CornerRadius(4f, 4f))
            val pulse = 0.5f + 0.5f * sin(t * 5f)
            drawCircle(bossCol.copy(alpha = 0.28f + 0.25f * pulse), radius = 48f + pulse * 10f, center = Offset(cx, topY + body * 0.42f))
            drawCircle(bossCol, radius = 20f, center = Offset(cx, topY + body * 0.42f))
            drawCircle(Color(0xFFFFF3D0), radius = 9f, center = Offset(cx, topY + body * 0.42f))
        }
        val roar = sseg(t, 3.4f, 4.6f)
        if (roar > 0f && roar < 1f) {
            var i2 = 0
            while (i2 < 3) {
                val q = (roar * 1.3f - i2 * 0.22f).coerceIn(0f, 1f)
                drawCircle(bossCol.copy(alpha = (1f - q) * 0.45f), radius = 60f + q * 360f, center = Offset(cx, 300f), style = Stroke(6f))
                i2++
            }
        }
    }
    if (t > 3.2f && t < 3.5f) drawRect(Color.White.copy(alpha = 0.5f * (1f - sseg(t, 3.2f, 3.5f))), size = Size(viewW, VIEW_H))
    val titleIn = sep(sseg(t, 4.4f, 5.6f))
    if (titleIn > 0f && !Lang.arabic) {
        drawRect(Color(0xCC030A0C).copy(alpha = 0.72f * titleIn), topLeft = Offset(0f, 196f), size = Size(viewW, 130f))
        drawStr(boss.title(), cx, 258f, 42f, c(boss.eye).copy(alpha = titleIn), 1, true)
        drawStr("Guardian of Gate Key " + w.roman, cx, 294f, 18f, Color(0xFFF2FBFA).copy(alpha = titleIn), 1, false)
    }
}

fun DrawScope.sceneKeyFor(t: Float, viewW: Float, world: Int) {
    val w = Content.world(world)
    val accent = c(w.accent)
    val gold = Color(0xFFFFD54A)
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = VIEW_H))
    dust(viewW, t, c(w.glow), 16)
    val beam = sep(sseg(t, 0f, 1.2f))
    drawRect(
        Brush.horizontalGradient(listOf(Color(0x00FFE08A), Color(0x66FFE08A), Color(0x00FFE08A)), startX = cx - 140f, endX = cx + 140f),
        topLeft = Offset(cx - 140f, 0f), size = Size(280f, VIEW_H)
    )
    drawRect(gold.copy(alpha = 0.18f * beam), topLeft = Offset(cx - 54f, 0f), size = Size(108f, VIEW_H))
    var i = 0
    while (i < 20) {
        val a = i * 0.62f + t * 1.4f
        val d = (220f - (t * 60f + (i % 5) * 22f)).coerceAtLeast(20f)
        drawCircle(gold.copy(alpha = 0.5f), radius = 2.5f, center = Offset(cx + cos(a) * d, 250f + sin(a) * d * 0.7f))
        i++
    }
    val drop = sep(sseg(t, 0.4f, 2.4f))
    val ky = -80f + drop * 310f
    val rot = (1f - drop) * 480f + sin(t * 2f) * 4f
    withTransform({
        translate(cx, ky)
        rotate(rot, pivot = Offset.Zero)
    }) {
        drawCircle(Color(0x44FFD54A), radius = 62f, center = Offset.Zero)
        drawCircle(gold, radius = 20f, center = Offset(0f, -34f), style = Stroke(9f))
        drawLine(gold, Offset(0f, -14f), Offset(0f, 58f), strokeWidth = 9f, cap = StrokeCap.Round)
        drawLine(gold, Offset(0f, 34f), Offset(20f, 34f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(gold, Offset(0f, 48f), Offset(14f, 48f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFF6D0), radius = 5f, center = Offset(-6f, -40f))
    }
    val burst = sseg(t, 2.3f, 3.3f)
    if (burst > 0f && burst < 1f) {
        drawCircle(gold.copy(alpha = (1f - burst) * 0.6f), radius = 30f + burst * 260f, center = Offset(cx, 230f), style = Stroke(8f))
        drawRect(Color.White.copy(alpha = 0.3f * (1f - burst)), size = Size(viewW, VIEW_H))
    }
    val titleIn = sep(sseg(t, 2.8f, 4.0f))
    if (titleIn > 0f && !Lang.arabic) {
        drawStr("GATE KEY " + w.roman, cx, 448f, 44f, gold.copy(alpha = titleIn), 1, true)
        drawStr(w.name.uppercase() + " IS OPEN", cx, 480f, 16f, accent.copy(alpha = titleIn), 1, false)
    }
}

fun DrawScope.sceneBetrayal(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF060B10), Color(0xFF101C26)), startY = 0f, endY = VIEW_H))
    val turn = sep(sseg(t, 2.4f, 4.2f))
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
    var i = 0
    while (i < 5) {
        val tx = cx + 74f - i * 30f
        cloak.quadraticTo(tx - 14f, vy + 172f + sin(t * 5f + i) * 8f, tx - 29f, vy + 150f)
        i++
    }
    cloak.close()
    drawPath(cloak, Color(0xFF0A1318))
    drawPath(cloak, col.copy(alpha = 0.35f), style = Stroke(3f))
    drawCircle(Color(0xFF05090B), radius = 36f, center = Offset(cx, vy - 42f))
    drawRoundRect(col, topLeft = Offset(cx - 22f, vy - 50f), size = Size(16f, 6f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(col, topLeft = Offset(cx + 6f, vy - 50f), size = Size(16f, 6f), cornerRadius = CornerRadius(3f, 3f))
    val raise = ep888(sseg(t, 3.4f, 4.8f))
    if (raise > 0f) {
        drawLine(Color(0xFFB8D0D2), Offset(cx + 60f, vy + 20f), Offset(cx + 60f + raise * 70f, vy + 20f - raise * 180f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(red.copy(alpha = 0.8f * turn), Offset(cx + 60f, vy + 20f), Offset(cx + 60f + raise * 70f, vy + 20f - raise * 180f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    val crack = sep(sseg(t, 4.2f, 5.6f))
    i = 0
    while (i < 9) {
        val cxp = cx - 300f + i * 75f
        drawLine(red.copy(alpha = 0.7f * crack), Offset(cxp, 472f), Offset(cxp + 24f, 472f - 26f - (i % 3) * 12f), strokeWidth = 3.5f)
        i++
    }
    val slash = sseg(t, 5.6f, 6.5f)
    if (slash > 0f && slash < 1f) {
        val lx = -200f + slash * (viewW + 400f)
        drawLine(Color(0xFFFF4D5E).copy(alpha = 0.9f * sin(slash * PI).toFloat()), Offset(lx - 180f, 80f), Offset(lx + 180f, 460f), strokeWidth = 34f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f * sin(slash * PI).toFloat()), Offset(lx - 170f, 84f), Offset(lx + 190f, 464f), strokeWidth = 9f, cap = StrokeCap.Round)
    }
    val flash = sseg(t, 5.8f, 6.2f)
    if (flash > 0f && flash < 1f) drawRect(Color(0xFFFFE6EA).copy(alpha = 0.5f * (1f - flash)), size = Size(viewW, VIEW_H))
    val titleIn = sep(sseg(t, 6.4f, 7.6f))
    if (titleIn > 0f && !Lang.arabic) {
        drawRect(Color(0xCC0A0406).copy(alpha = 0.72f * titleIn), topLeft = Offset(0f, 190f), size = Size(viewW, 150f))
        drawStr("BETRAYAL", cx, 264f, 60f, Color(0xFFFF4D5E).copy(alpha = titleIn), 1, true)
        drawStr("The Emissary serves only the System.", cx, 304f, 18f, Color(0xFFE8F4F3).copy(alpha = titleIn), 1, false)
    }
}

private fun ep888(x: Float): Float {
    val cc = x.coerceIn(0f, 1f)
    return cc * cc * (3f - 2f * cc)
}

fun DrawScope.sceneFinalIntro(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF05060A), Color(0xFF150A18)), startY = 0f, endY = VIEW_H))
    dust(viewW, t, Color(0xFFB07CFF), 20)
    var i = 0
    while (i < 5) {
        val lit = sep(sseg(t, 0.4f + i * 0.45f, 1.0f + i * 0.45f))
        val kx = cx + (i - 2) * 96f
        val col = c(Content.world(i).accent)
        drawCircle(Color(0x22000000), radius = 30f, center = Offset(kx, 210f))
        drawCircle(if (lit > 0f) col else Color(0xFF44565B), radius = 30f, center = Offset(kx, 210f), style = Stroke(3f))
        drawCircle(col.copy(alpha = lit * 0.4f), radius = 30f + lit * 10f, center = Offset(kx, 210f))
        drawCircle(if (lit > 0f) Color(0xFFFFF6C8) else Color(0xFF2A363A), radius = 7f, center = Offset(kx, 206f))
        drawRoundRect(if (lit > 0f) Color(0xFFFFF6C8) else Color(0xFF2A363A), topLeft = Offset(kx - 3f, 212f), size = Size(6f, 16f), cornerRadius = CornerRadius(2f, 2f))
        i++
    }
    val open = sep(sseg(t, 3.0f, 5.0f))
    val gateW = 360f
    drawRoundRect(Color(0xFF0D0A14), topLeft = Offset(cx - gateW * 0.5f, 120f), size = Size(gateW, 380f), cornerRadius = CornerRadius(gateW * 0.5f, gateW * 0.5f))
    drawRoundRect(Color(0xFFB07CFF).copy(alpha = 0.7f), topLeft = Offset(cx - gateW * 0.5f, 120f), size = Size(gateW, 380f), cornerRadius = CornerRadius(gateW * 0.5f, gateW * 0.5f), style = Stroke(4f))
    if (open > 0f) {
        val gap = open * 120f
        drawRect(Color(0xFF02040A), topLeft = Offset(cx - gap, 160f), size = Size(gap * 2f, 340f))
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFFFF5C7A).copy(alpha = 0.45f * open), Color(0x00000000)), startY = 160f, endY = 500f),
            topLeft = Offset(cx - gap, 160f), size = Size(gap * 2f, 340f)
        )
    }
    val fig = sep(sseg(t, 4.4f, 5.6f))
    if (fig > 0f) {
        val fy = 500f
        val fh = 150f * fig
        val cloak = Path()
        cloak.moveTo(cx - 26f, fy)
        cloak.quadraticTo(cx - 34f, fy - fh * 0.7f, cx, fy - fh)
        cloak.quadraticTo(cx + 34f, fy - fh * 0.7f, cx + 26f, fy)
        cloak.close()
        drawPath(cloak, Color(0xFF07060B))
        drawPath(cloak, Color(0xFFFF4D5E).copy(alpha = 0.8f * fig), style = Stroke(2.5f))
        drawCircle(Color(0xFFFF4D5E).copy(alpha = fig), radius = 4f, center = Offset(cx - 8f, fy - fh + 22f))
        drawCircle(Color(0xFFFF4D5E).copy(alpha = fig), radius = 4f, center = Offset(cx + 8f, fy - fh + 22f))
    }
    val titleIn = sep(sseg(t, 6.4f, 7.8f))
    if (titleIn > 0f && !Lang.arabic) {
        drawRect(Color(0xE6030406).copy(alpha = 0.75f * titleIn), topLeft = Offset(0f, 40f), size = Size(viewW, 92f))
        drawStr("THE FINAL GATE", cx, 88f, 40f, Color(0xFFFFE08A).copy(alpha = titleIn), 1, true)
        drawStr("Five kings. One traitor. One hunter. Then nothing.", cx, 118f, 14f, Color(0xFFCFE0E4).copy(alpha = titleIn), 1, false)
    }
}

fun DrawScope.sceneEnding(t: Float, viewW: Float) {
    val cx = viewW * 0.5f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF02040A), Color(0xFF08110F)), startY = 0f, endY = VIEW_H))
    var i = 0
    while (i < 5) {
        val col = c(Content.world(i).accent)
        val y = 130f + i * 46f
        val ph = sseg(t, 0.4f + i * 0.3f, 2.4f + i * 0.3f)
        val p = Path()
        p.moveTo(-40f, y)
        p.quadraticTo(cx, y - 40f + i * 6f, viewW + 40f, y + 10f)
        drawPath(p, col.copy(alpha = 0.12f + 0.35f * ph), style = Stroke(3f + 6f * ph, cap = StrokeCap.Round))
        i++
    }
    dust(viewW, t, Color(0xFF9FF7EA), 26)
    val heroIn = sep(sseg(t, 1.4f, 3.2f))
    if (heroIn > 0f) {
        val hy = 470f
        val hh = 120f * heroIn
        drawOval(Color(0x66000000), topLeft = Offset(cx - 30f, hy - 6f), size = Size(60f, 14f))
        drawRoundRect(Color(0xFF07100F), topLeft = Offset(cx - 18f, hy - hh), size = Size(36f, hh), cornerRadius = CornerRadius(12f, 12f))
        drawRoundRect(Color(0xFF59F2DE).copy(alpha = 0.6f), topLeft = Offset(cx - 18f, hy - hh), size = Size(36f, hh), cornerRadius = CornerRadius(12f, 12f), style = Stroke(2f))
        drawCircle(Color(0xFF59F2DE), radius = 4f, center = Offset(cx - 6f, hy - hh + 20f))
        drawCircle(Color(0xFF59F2DE), radius = 4f, center = Offset(cx + 6f, hy - hh + 20f))
        val swordIn = sep(sseg(t, 2.6f, 3.8f))
        if (swordIn > 0f) {
            val sx = cx + 60f
            drawLine(Color(0xFFFFE08A), Offset(sx, hy), Offset(sx, hy - 110f * swordIn), strokeWidth = 8f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFF6C8), Offset(sx, hy), Offset(sx, hy - 104f * swordIn), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFE08A), Offset(sx - 16f, hy - 96f * swordIn), Offset(sx + 16f, hy - 96f * swordIn), strokeWidth = 6f, cap = StrokeCap.Round)
            var k = 0
            while (k < 10) {
                val a = k * 0.63f + t
                drawCircle(Color(0x88FFE08A), radius = 2f, center = Offset(sx + cos(a) * 30f, hy - 60f + sin(a) * 40f))
                k++
            }
        }
    }
    val glowIn = sseg(t, 4.0f, 7.0f)
    if (glowIn > 0f) {
        drawRect(
            Brush.verticalGradient(listOf(Color(0x009FF7EA), Color(0x339FF7EA).copy(alpha = 0.20f * glowIn), Color(0x0002040A)), startY = 0f, endY = VIEW_H),
            topLeft = Offset.Zero, size = Size(viewW, VIEW_H)
        )
    }
    val titleIn = sep(sseg(t, 6.0f, 8.0f))
    if (titleIn > 0f && !Lang.arabic) {
        drawRect(Color(0xCC02060A).copy(alpha = 0.8f * titleIn), topLeft = Offset(0f, 170f), size = Size(viewW, 170f))
        drawStr("COIN RUSH", cx, 236f, 54f, Color(0xFFF2FBFA).copy(alpha = titleIn), 1, true)
        drawStr("Five worlds. Five keys. One hunt.", cx, 276f, 18f, Color(0xFF9FF7EA).copy(alpha = titleIn), 1, false)
        drawStr("THE END", cx, 312f, 22f, Color(0xFFFFE08A).copy(alpha = titleIn), 1, true)
    }
    val thanks = sep(sseg(t, 10.0f, 12.5f))
    if (thanks > 0f && !Lang.arabic) {
        drawStr("Endless Trial unlocked. Every blade kept, if you kept them.", cx, 470f, 15f, Color(0xFFCFE0E4).copy(alpha = thanks), 1, false)
    }
}
