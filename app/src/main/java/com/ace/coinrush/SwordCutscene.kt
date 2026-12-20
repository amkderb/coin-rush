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
import kotlin.math.cos
import kotlin.math.sin

private fun swClamp(x: Float): Float = x.coerceIn(0f, 1f)

private fun swEase(x: Float): Float {
    val cc = swClamp(x)
    return cc * cc * (3f - 2f * cc)
}

private fun swSeg(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)

private fun swLerp(a: Float, b: Float, p: Float): Float = a + (b - a) * p

fun DrawScope.sceneSwordFor(t: Float, viewW: Float, world: Int) {
    val w = Content.world(world)
    val sw = Content.swordForWorld(world)
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val swordCol = c(sw.color)
    val cx = viewW * 0.5f
    val ax = viewW * 0.30f
    val hx = viewW * 0.62f
    val ground = GROUND_Y

    drawRect(Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = VIEW_H), topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
    swBackdrop(world, viewW, t, accent, glow, stone, stoneTop)

    drawRect(stone, topLeft = Offset(0f, ground), size = Size(viewW, VIEW_H - ground))
    drawRect(glow.copy(alpha = 0.7f), topLeft = Offset(0f, ground), size = Size(viewW, 3.5f))

    val beam = swEase(swSeg(t, 0.1f, 1.2f))
    drawRect(
        Brush.horizontalGradient(listOf(Color(0x00FFFFFF), swordCol.copy(alpha = 0.28f * beam), Color(0x00FFFFFF)), startX = ax - 70f, endX = ax + 70f),
        topLeft = Offset(ax - 70f, 0f), size = Size(140f, ground)
    )
    drawRoundRect(stoneTop, topLeft = Offset(ax - 58f, ground - 26f), size = Size(116f, 26f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(stone, topLeft = Offset(ax - 42f, ground - 48f), size = Size(84f, 24f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(swordCol.copy(alpha = 0.35f + 0.25f * beam), topLeft = Offset(ax - 34f, ground - 44f), size = Size(68f, 6f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(swordCol.copy(alpha = 0.65f * beam), topLeft = Offset(ax - 42f, ground - 48f), size = Size(84f, 24f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(2f))

    val reach = swEase(swSeg(t, 2.9f, 4.2f))
    val raised = swEase(swSeg(t, 4.5f, 5.8f))
    val bent = sin(t * 2.2f) * 1.4f
    drawSwordHero(hx, ground - 4f + bent, reach, raised, accent, glow, swordCol)

    val drop = swEase(swSeg(t, 0.5f, 2.6f))
    val fly = swEase(swSeg(t, 2.6f, 4.35f))
    val rise = swEase(swSeg(t, 4.45f, 5.75f))
    val handX = hx + 26f
    val handY = ground - 64f
    val raisedX = hx + 10f
    val raisedY = ground - 154f
    var sx = ax
    var sy = -130f + drop * 390f
    var rot = (1f - drop) * 520f
    val sc = 1.05f
    if (t >= 2.6f) {
        sx = swLerp(ax, handX, fly)
        sy = swLerp(260f, handY, fly) - sin(fly * PI.toFloat()) * 56f
        rot = swLerp(520f, -24f, fly)
        if (t >= 4.45f) {
            sx = swLerp(handX, raisedX, rise)
            sy = swLerp(handY, raisedY, rise)
            rot = swLerp(-24f, 0f, rise)
        }
        if (rise >= 1f) {
            val swing = swSeg(t, 5.85f, 6.75f)
            if (swing > 0f && swing < 1f) {
                rot = -120f * sin(swing * PI.toFloat())
            } else if (swing >= 1f) {
                rot = 0f
            }
        }
    }
    if (t > 1.4f && t < 5.0f) {
        var k = 1
        while (k <= 5) {
            val back = swSeg(t - k * 0.045f, 0.5f, 5.0f)
            val segF = swSeg(back, 2.6f, 4.35f)
            val prevX = if (back >= 2.6f) swLerp(ax, handX, swEase(segF)) else ax
            val prevY = if (back >= 2.6f) swLerp(260f, handY, swEase(segF)) - sin(swEase(segF) * PI.toFloat()) * 56f else 260f
            drawCircle(swordCol.copy(alpha = 0.30f - k * 0.045f), radius = 8f - k, center = Offset(prevX, prevY))
            k++
        }
    }
    val holdPulse = 0.6f + 0.4f * sin(t * 5f)
    drawCircle(swordCol.copy(alpha = 0.16f + 0.08f * holdPulse), radius = 52f * sc, center = Offset(sx, sy - 34f))
    swSwordArt(world, swordCol, glow, sx, sy, rot, sc, 1f)
    if (t >= 4.1f) {
        val p = swSeg(t, 4.1f, 4.75f)
        if (p > 0f && p < 1f) {
            drawCircle(swordCol.copy(alpha = (1f - p) * 0.7f), radius = 20f + p * 110f, center = Offset(sx, sy - 30f), style = Stroke(5f * (1f - p) + 1.5f))
            drawRect(Color.White.copy(alpha = 0.25f * (1f - p)), topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
        }
        if (rise >= 0.85f) {
            val flare = 0.5f + 0.5f * sin(t * 7f)
            drawCircle(swordCol.copy(alpha = 0.20f * flare), radius = 86f, center = Offset(sx, sy - 64f))
            drawCircle(glow.copy(alpha = 0.35f * flare), radius = 42f, center = Offset(sx, sy - 64f), style = Stroke(2.5f))
        }
    }
    val smear = swSeg(t, 5.85f, 6.75f)
    if (smear > 0f && smear < 1f) {
        drawArc(
            swordCol.copy(alpha = 0.30f * sin(smear * PI.toFloat())), -200f, 120f, false,
            topLeft = Offset(hx - 110f, ground - 190f), size = Size(220f, 220f),
            style = Stroke(12f, cap = StrokeCap.Round)
        )
        drawArc(
            Color.White.copy(alpha = 0.55f * sin(smear * PI.toFloat())), -150f, 80f, false,
            topLeft = Offset(hx - 104f, ground - 184f), size = Size(208f, 208f),
            style = Stroke(4f, cap = StrokeCap.Round)
        )
    }
    if (t >= 4.2f && t < 4.55f) {
        val gp = swSeg(t, 4.2f, 4.55f)
        drawCircle(Color.White.copy(alpha = 0.5f * (1f - gp)), radius = 12f + gp * 60f, center = Offset(handX, handY), style = Stroke(3f))
    }

    val titleIn = swEase(swSeg(t, 6.5f, 7.5f))
    if (titleIn > 0f && !Lang.arabic) {
        drawRect(Color(0xE604080A).copy(alpha = 0.78f * titleIn), topLeft = Offset(0f, 150f), size = Size(viewW, 128f))
        drawRect(accent.copy(alpha = 0.5f * titleIn), topLeft = Offset(0f, 150f), size = Size(viewW, 2f))
        drawRect(accent.copy(alpha = 0.5f * titleIn), topLeft = Offset(0f, 278f), size = Size(viewW, 2f))
        drawStr("WORLD " + w.roman, cx, 190f, 18f, accent.copy(alpha = titleIn), 1, true)
        drawStr(sw.name.uppercase(), cx, 232f, 40f, swordCol.copy(alpha = titleIn), 1, true)
        drawStr("A blade answers your call", cx, 262f, 14f, Color(0xFFE8F4F3).copy(alpha = titleIn), 1, false)
    }
}

private fun DrawScope.swBackdrop(world: Int, viewW: Float, t: Float, accent: Color, glow: Color, stone: Color, stoneTop: Color) {
    val cx = viewW * 0.5f
    when (world) {
        0 -> {
            var i = 0
            while (i < 5) {
                val px = viewW * 0.06f + i * viewW * 0.22f
                drawRect(stone.copy(alpha = 0.92f), topLeft = Offset(px, 70f), size = Size(58f, 400f))
                drawRect(accent.copy(alpha = 0.16f), topLeft = Offset(px + 51f, 70f), size = Size(7f, 400f))
                drawRect(stoneTop, topLeft = Offset(px - 7f, 62f), size = Size(72f, 14f))
                if (i % 2 == 0) {
                    val fy = 150f + sin(t * 6f + i) * 4f
                    drawCircle(glow.copy(alpha = 0.18f), radius = 34f, center = Offset(px + 29f, fy))
                    drawCircle(Color(0xFFFFB84D), radius = 7f, center = Offset(px + 29f, fy))
                    drawCircle(Color(0xFFFFF1C4), radius = 3f, center = Offset(px + 29f, fy - 1f))
                }
                i++
            }
            drawRoundRect(stone.copy(alpha = 0.55f), topLeft = Offset(cx - 130f, 110f), size = Size(260f, 360f), cornerRadius = CornerRadius(130f, 130f), style = Stroke(16f))
        }
        1 -> {
            drawRect(stone.copy(alpha = 0.85f), topLeft = Offset(0f, 120f), size = Size(viewW, 22f))
            var i = 0
            while (i < 4) {
                val rx = viewW * (0.12f + i * 0.26f)
                val p = Path()
                p.moveTo(rx, 0f)
                p.quadraticTo(rx - 70f + i * 24f, 190f, rx + 30f, 360f)
                p.quadraticTo(rx + 70f, 420f, rx + 90f, 470f)
                drawPath(p, stone.copy(alpha = 0.9f), style = Stroke(26f, cap = StrokeCap.Round))
                drawPath(p, accent.copy(alpha = 0.25f), style = Stroke(6f, cap = StrokeCap.Round))
                i++
            }
            var k = 0
            while (k < 22) {
                val sx = ((k * 163f + t * (18f + (k % 4) * 8f)) % (viewW + 60f)) - 30f
                val sy = 440f - ((k * 97f + t * (12f + (k % 3) * 7f)) % 400f)
                drawCircle(glow.copy(alpha = 0.35f), radius = 2.4f + (k % 3), center = Offset(sx, sy))
                k++
            }
        }
        2 -> {
            var i = 0
            while (i < 4) {
                val px = viewW * (0.10f + i * 0.27f)
                val h = 150f + (i % 2) * 110f
                val p = Path()
                p.moveTo(px - 110f, 400f)
                p.lineTo(px - 30f, 400f - h)
                p.lineTo(px + 16f, 400f - h * 0.62f)
                p.lineTo(px + 78f, 400f - h * 0.9f)
                p.lineTo(px + 140f, 400f)
                p.close()
                drawPath(p, stone.copy(alpha = 0.9f))
                drawPath(p, accent.copy(alpha = 0.30f), style = Stroke(3f))
                i++
            }
            drawRect(
                Brush.verticalGradient(listOf(Color(0x00FF7A3C), Color(0x55FF5A1E).copy(alpha = 0.35f + 0.1f * sin(t * 2f))), startY = 330f, endY = 470f),
                topLeft = Offset(0f, 330f), size = Size(viewW, 140f)
            )
            var k = 0
            while (k < 24) {
                val ex = ((k * 151f + t * (14f + (k % 4) * 9f)) % (viewW + 50f)) - 25f
                val ey = 468f - ((k * 73f + t * (30f + (k % 3) * 14f)) % 420f)
                drawCircle(if (k % 2 == 0) Color(0xFFFF7A3C) else Color(0xFFFFB067), radius = 2f + (k % 3), center = Offset(ex, ey))
                k++
            }
        }
        3 -> {
            var i = 0
            while (i < 5) {
                val px = viewW * 0.08f + i * viewW * 0.21f
                drawRect(stone.copy(alpha = 0.88f), topLeft = Offset(px, 40f), size = Size(52f, 430f))
                drawRect(glow.copy(alpha = 0.22f), topLeft = Offset(px + 44f, 40f), size = Size(8f, 430f))
                val p = Path()
                p.moveTo(px - 10f, 40f)
                p.lineTo(px + 26f, 6f)
                p.lineTo(px + 62f, 40f)
                p.close()
                drawPath(p, stoneTop)
                drawPath(p, glow.copy(alpha = 0.55f), style = Stroke(2f))
                i++
            }
            var k = 0
            while (k < 26) {
                val sx = ((k * 179f + t * (8f + (k % 3) * 5f)) % (viewW + 60f)) - 30f
                val sy = ((k * 89f + t * (36f + (k % 4) * 12f)) % (VIEW_H + 40f)) - 20f
                drawCircle(Color.White.copy(alpha = 0.35f + (k % 3) * 0.1f), radius = 1.6f + (k % 2), center = Offset(sx, sy))
                k++
            }
        }
        else -> {
            val p = Path()
            p.moveTo(0f, 0f)
            p.lineTo(0f, 470f)
            p.lineTo(viewW, 470f)
            p.lineTo(viewW, 0f)
            drawPath(p, stone.copy(alpha = 0.35f))
            var i = 0
            while (i < 4) {
                val px = viewW * 0.12f + i * viewW * 0.25f
                drawRoundRect(stone.copy(alpha = 0.9f), topLeft = Offset(px - 26f, 90f), size = Size(52f, 380f), cornerRadius = CornerRadius(26f, 26f))
                drawRoundRect(accent.copy(alpha = 0.30f), topLeft = Offset(px - 26f, 90f), size = Size(52f, 380f), cornerRadius = CornerRadius(26f, 26f), style = Stroke(2f))
                i++
            }
            drawRoundRect(accent.copy(alpha = 0.25f + 0.1f * sin(t * 2f)), topLeft = Offset(cx - 170f, 70f), size = Size(340f, 340f), cornerRadius = CornerRadius(170f, 170f), style = Stroke(3f))
            var k = 0
            while (k < 18) {
                val a = k * 0.35f + t * 0.8f
                val d = 190f + (k % 4) * 34f
                drawCircle(glow.copy(alpha = 0.45f), radius = 2.2f, center = Offset(cx + cos(a) * d, 240f + sin(a) * d * 0.4f))
                k++
            }
        }
    }
}

private fun DrawScope.drawSwordHero(hx: Float, hy: Float, reach: Float, raised: Float, accent: Color, glow: Color, swordCol: Color) {
    drawOval(Color(0x66000000), topLeft = Offset(hx - 30f, hy - 6f), size = Size(60f, 12f))
    drawCircle(accent.copy(alpha = 0.12f), radius = 62f, center = Offset(hx, hy - 46f))
    drawRoundRect(Color(0xFF0A1518), topLeft = Offset(hx - 16f, hy - 34f), size = Size(13f, 34f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF0A1518), topLeft = Offset(hx + 3f, hy - 34f), size = Size(13f, 34f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(accent.copy(alpha = 0.55f), topLeft = Offset(hx - 16f, hy - 34f), size = Size(13f, 34f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(1.6f))
    drawRoundRect(accent.copy(alpha = 0.55f), topLeft = Offset(hx + 3f, hy - 34f), size = Size(13f, 34f), cornerRadius = CornerRadius(6f, 6f), style = Stroke(1.6f))
    val cloak = Path()
    cloak.moveTo(hx - 21f, hy - 30f)
    cloak.quadraticTo(hx - 27f, hy - 62f, hx, hy - 78f)
    cloak.quadraticTo(hx + 27f, hy - 62f, hx + 21f, hy - 30f)
    cloak.close()
    drawPath(cloak, Color(0xFF0B171B))
    drawPath(cloak, accent.copy(alpha = 0.8f), style = Stroke(2.2f))
    drawCircle(glow.copy(alpha = 0.85f), radius = 4f, center = Offset(hx, hy - 56f))
    drawCircle(Color.White.copy(alpha = 0.8f), radius = 1.6f, center = Offset(hx, hy - 56f))
    drawLine(accent.copy(alpha = 0.7f), Offset(hx - 10f, hy - 62f), Offset(hx + 10f, hy - 62f), strokeWidth = 2f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF071114), radius = 13f, center = Offset(hx, hy - 86f))
    drawCircle(accent.copy(alpha = 0.8f), radius = 13f, center = Offset(hx, hy - 86f), style = Stroke(2f))
    drawRoundRect(glow, topLeft = Offset(hx - 7f, hy - 90f), size = Size(5f, 3f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawRoundRect(glow, topLeft = Offset(hx + 2f, hy - 90f), size = Size(5f, 3f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawLine(Color(0xFF0D1C20), Offset(hx - 16f, hy - 66f), Offset(hx - 24f, hy - 46f), strokeWidth = 7f, cap = StrokeCap.Round)
    val ax0 = hx + 12f
    val ay0 = hy - 68f
    val ex0 = hx + 26f
    val ey0 = hy - 64f
    val rArm = swEase(reach)
    val uArm = swEase(raised)
    var tgtX = swLerp(hx + 18f, ex0, rArm)
    var tgtY = swLerp(hy - 48f, ey0, rArm)
    if (uArm > 0f) {
        tgtX = swLerp(ex0, hx + 16f, uArm)
        tgtY = swLerp(ey0, hy - 104f, uArm)
    }
    drawLine(Color(0xFFDDE6EA), Offset(ax0, ay0), Offset(tgtX, tgtY), strokeWidth = 6.5f, cap = StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.8f), Offset(ax0, ay0), Offset(tgtX, tgtY), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawCircle(swordCol.copy(alpha = 0.9f), radius = 4.4f, center = Offset(tgtX, tgtY))
    if (uArm > 0.5f) {
        val p = (uArm - 0.5f) * 2f
        drawCircle(accent.copy(alpha = 0.12f * p), radius = 44f, center = Offset(hx + 14f, hy - 108f))
    }
}

private fun DrawScope.swSwordArt(world: Int, swordCol: Color, glow: Color, x: Float, y: Float, rotDeg: Float, sc: Float, alpha: Float) {
    withTransform({
        translate(x, y)
        rotate(rotDeg, pivot = Offset.Zero)
        scale(sc, sc, pivot = Offset.Zero)
    }) {
        drawRoundRect(Color(0xFF1B2A2E), topLeft = Offset(-4f, -4f), size = Size(8f, 34f), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(glow.copy(alpha = 0.75f * alpha), topLeft = Offset(-4f, 8f), size = Size(8f, 16f), cornerRadius = CornerRadius(2f, 2f))
        drawCircle(Color(0xFFFFE08A).copy(alpha = alpha), radius = 4f, center = Offset(0f, 30f))
        val blade = Path()
        when (world) {
            0 -> {
                blade.moveTo(-4f, -10f)
                blade.lineTo(-8f, -34f)
                blade.lineTo(-5f, -112f)
                blade.lineTo(0f, -124f)
                blade.lineTo(5f, -112f)
                blade.lineTo(8f, -34f)
                blade.lineTo(4f, -10f)
                blade.close()
            }
            1 -> {
                blade.moveTo(-4f, -10f)
                blade.quadraticTo(-24f, -52f, -6f, -96f)
                blade.lineTo(0f, -122f)
                blade.quadraticTo(22f, -70f, 4f, -10f)
                blade.close()
            }
            2 -> {
                blade.moveTo(-5f, -10f)
                blade.quadraticTo(-15f, -34f, -3f, -50f)
                blade.quadraticTo(-14f, -74f, -2f, -94f)
                blade.lineTo(0f, -124f)
                blade.quadraticTo(15f, -88f, 4f, -64f)
                blade.quadraticTo(14f, -40f, 5f, -10f)
                blade.close()
            }
            3 -> {
                blade.moveTo(-5f, -10f)
                blade.lineTo(-10f, -44f)
                blade.lineTo(-4f, -76f)
                blade.lineTo(0f, -126f)
                blade.lineTo(6f, -74f)
                blade.lineTo(11f, -42f)
                blade.lineTo(5f, -10f)
                blade.close()
            }
            else -> {
                blade.moveTo(-6f, -10f)
                blade.lineTo(-14f, -48f)
                blade.lineTo(-10f, -104f)
                blade.lineTo(4f, -122f)
                blade.lineTo(16f, -96f)
                blade.lineTo(10f, -40f)
                blade.lineTo(6f, -10f)
                blade.close()
            }
        }
        drawPath(blade, swordCol.copy(alpha = alpha))
        drawPath(blade, Color.White.copy(alpha = 0.55f * alpha), style = Stroke(1.8f))
        drawLine(Color.White.copy(alpha = 0.85f * alpha), Offset(0f, -18f), Offset(0f, -104f), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(glow.copy(alpha = 0.9f * alpha), Offset(0f, -112f), Offset(0f, -18f), strokeWidth = 0.9f, cap = StrokeCap.Round)
        var i = 0
        while (i < 3) {
            val ry = -34f - i * 24f
            drawCircle(glow.copy(alpha = 0.9f * alpha), radius = 2.6f, center = Offset(0f, ry))
            if (world == 2) {
                drawCircle(Color(0xFFFFE08A).copy(alpha = 0.8f * alpha), radius = 1.3f, center = Offset(0f, ry))
            }
            i++
        }
        if (world == 4) {
            drawArc(swordCol.copy(alpha = alpha), 180f, 180f, false, topLeft = Offset(-22f, -18f), size = Size(44f, 32f), style = Stroke(5f, cap = StrokeCap.Round))
        } else if (world == 1) {
            drawLine(swordCol.copy(alpha = alpha), Offset(-16f, -8f), Offset(0f, -14f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(swordCol.copy(alpha = alpha), Offset(16f, -8f), Offset(0f, -14f), strokeWidth = 5f, cap = StrokeCap.Round)
        } else {
            drawRoundRect(swordCol.copy(alpha = alpha), topLeft = Offset(-15f, -12f), size = Size(30f, 6f), cornerRadius = CornerRadius(3f, 3f))
        }
        if (world == 2) {
            var k = 0
            while (k < 4) {
                val fy = -84f - k * 12f + sin(k * 1.7f) * 3f
                drawCircle(Color(0xFFFFC46A).copy(alpha = 0.5f * alpha), radius = 2.2f, center = Offset((k - 1) * 5f, fy))
                k++
            }
        }
    }
}
