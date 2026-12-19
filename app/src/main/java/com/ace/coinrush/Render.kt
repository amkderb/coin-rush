package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

fun c(v: Long): Color = Color(v.toInt())

private fun modf(a: Float, b: Float): Float {
    var r = a % b
    if (r < 0f) r += b
    return r
}

class RenderCache {
    val pathA = Path()
    val pathB = Path()
    val pathC = Path()
    val pathD = Path()
    val heart = Path()

    val sky: Array<Brush> = Array(Content.worlds.size) { i ->
        val w = Content.worlds[i]
        Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = VIEW_H)
    }
    val skyTop: Array<Brush> = Array(Content.worlds.size) { i ->
        val w = Content.worlds[i]
        Brush.verticalGradient(listOf(c(w.accent).copy(alpha = 0.15f), Color.Transparent), startY = 0f, endY = 220f)
    }
    val portal: Array<Brush> = Array(Content.worlds.size) { i ->
        val w = Content.worlds[i]
        Brush.radialGradient(
            listOf(Color(0xFFFFFFFF), c(w.glow).copy(alpha = 0.95f), c(w.accent).copy(alpha = 0.72f), c(w.bg1).copy(alpha = 0.92f)),
            center = Offset.Zero, radius = 56f
        )
    }

    var vigW = -1f
    var vig: Brush? = null
    var orbKey = ""
    var orb: Brush? = null

    var shownCoins = -1f
    var coinPop = 0f
    var lastTime = -1f
    var lastCoinTarget = -1
    var coinShown = -1
    var coinRun = -1
    var coinText = ""
    var titleId = -1
    var titleText = ""

    init {
        heart.moveTo(0f, 0.85f)
        heart.cubicTo(-1.25f, 0.05f, -0.95f, -0.95f, 0f, -0.3f)
        heart.cubicTo(0.95f, -0.95f, 1.25f, 0.05f, 0f, 0.85f)
        heart.close()
    }

    fun ensureVig(viewW: Float) {
        if (viewW != vigW) {
            vigW = viewW
            vig = Brush.radialGradient(
                listOf(Color.Transparent, Color.Transparent, Color(0xB0000000)),
                center = Offset(viewW * 0.5f, VIEW_H * 0.46f), radius = viewW * 0.72f
            )
        }
    }

    fun ensureOrb(viewW: Float, w: WorldSpec) {
        val key = viewW.toString() + ":" + w.id
        if (orbKey != key) {
            orbKey = key
            orb = Brush.radialGradient(
                listOf(c(w.glow).copy(alpha = 0.26f), c(w.accent).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(viewW * 0.72f, 138f), radius = 245f
            )
        }
    }
}

fun DrawScope.drawGame(e: GameEngine, cache: RenderCache) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    val sy = if (shake > 0f) (cos(e.time * 83f) * 0.6f + cos(e.time * 127f) * 0.4f) * 0.6f * shake else 0f
    scale(sc, sc, pivot = Offset.Zero) {
        drawBackground(e, cache, viewW)
        translate(-camX + sx, sy) {
            drawWorld(e, cache, camX, viewW)
        }
        drawVignette(cache, viewW)
        drawCoinFlies(e, camX)
        if (e.hitFlash > 0f) {
            val a = (e.hitFlash * 110f).toInt().coerceIn(0, 130)
            drawRect(Color(255, 255, 255, a), topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
        }
    }
}

private fun buildArch(p: Path, x: Float, top: Float, w: Float, bottom: Float, bottomR: Float = 0f) {
    p.reset()
    val r = w * 0.5f
    val br = min(bottomR, min(r, (bottom - top) * 0.35f))
    p.moveTo(x, bottom - br)
    if (br > 0f) p.quadraticTo(x, bottom, x + br, bottom)
    p.lineTo(x + w - br, bottom)
    if (br > 0f) p.quadraticTo(x + w, bottom, x + w, bottom - br)
    p.lineTo(x + w, top + r)
    p.quadraticTo(x + w, top, x + r, top)
    p.quadraticTo(x, top, x, top + r)
    p.lineTo(x, bottom - br)
    p.close()
}

private fun DrawScope.drawBackground(e: GameEngine, cache: RenderCache, viewW: Float) {
    val w = e.world
    val wid = w.id.coerceIn(0, Content.worlds.size - 1)
    val time = e.time
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)

    drawRect(cache.sky[wid], topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
    drawBackdrop(w.id, e.camFocus, viewW, VIEW_H, 0.90f)
    drawRect(cache.skyTop[wid], topLeft = Offset.Zero, size = Size(viewW, 220f))
    drawThemeBack(e, viewW, time, stone, accent, glow)

    cache.ensureOrb(viewW, w)
    val orbX = viewW * 0.72f + sin(time * 0.25f) * 8f
    val orbY = 138f
    cache.orb?.let { drawCircle(it, radius = 250f, center = Offset(orbX, orbY)) }
    drawCircle(glow.copy(alpha = 0.10f), radius = 46f + sin(time * 1.3f) * 3f, center = Offset(orbX, orbY))
    drawCircle(glow.copy(alpha = 0.26f), radius = 28f, center = Offset(orbX, orbY))
    drawCircle(Color(0x55FFFFFF), radius = 16f, center = Offset(orbX - 4f, orbY - 4f))

    var k = 0
    while (k < 3) {
        val rx = viewW * (0.16f + k * 0.30f) + sin(time * 0.18f + k * 1.7f) * 28f
        val p = cache.pathA
        p.reset()
        p.moveTo(rx - 28f, -20f)
        p.lineTo(rx + 44f, -20f)
        p.lineTo(rx + 190f + k * 30f, 410f)
        p.lineTo(rx + 58f, 410f)
        p.close()
        drawPath(p, glow.copy(alpha = 0.034f + 0.012f * k))
        k++
    }

    val par1 = e.camFocus * 0.12f
    val step1 = 300f
    var x = -modf(par1, step1) - step1
    while (x < viewW + step1) {
        val idx = ((x + par1) / step1).toInt()
        val h = 150f + ((idx * 37) % 90).toFloat()
        val tw = 96f + ((idx * 53) % 50).toFloat()
        drawRect(stone.copy(alpha = 0.55f), topLeft = Offset(x, GROUND_Y - h), size = Size(tw, h + 80f))
        val p = cache.pathB
        p.reset()
        p.moveTo(x - 8f, GROUND_Y - h)
        p.lineTo(x + tw * 0.5f, GROUND_Y - h - 46f)
        p.lineTo(x + tw + 8f, GROUND_Y - h)
        p.close()
        drawPath(p, stone.copy(alpha = 0.55f))
        drawRect(accent.copy(alpha = 0.16f), topLeft = Offset(x + tw * 0.35f, GROUND_Y - h + 28f), size = Size(12f, 22f))
        x += step1
    }

    val parT = e.camFocus * 0.24f
    val stepT = 390f
    var tx = -modf(parT, stepT) - stepT
    while (tx < viewW + stepT) {
        val tidx = ((tx + parT) / stepT).toInt()
        val th = 150f + ((tidx * 41) % 80).toFloat()
        drawDecorTree(w.id, tidx, tx + 70f, GROUND_Y + 8f, th, 0.82f)
        tx += stepT
    }

    val par2 = e.camFocus * 0.32f
    val step2 = 460f
    x = -modf(par2, step2) - step2
    while (x < viewW + step2) {
        buildArch(cache.pathC, x, 70f, 250f, GROUND_Y + 60f)
        drawPath(cache.pathC, stone.copy(alpha = 0.78f))
        buildArch(cache.pathD, x + 26f, 94f, 198f, GROUND_Y + 60f)
        drawPath(cache.pathD, c(w.bg1).copy(alpha = 0.72f))
        drawLine(accent.copy(alpha = 0.26f), Offset(x + 26f, GROUND_Y + 40f), Offset(x + 26f, 190f), strokeWidth = 2f)
        drawLine(accent.copy(alpha = 0.26f), Offset(x + 224f, GROUND_Y + 40f), Offset(x + 224f, 190f), strokeWidth = 2f)
        drawRect(stoneTop.copy(alpha = 0.34f), topLeft = Offset(x - 10f, 62f), size = Size(270f, 12f))
        x += step2
    }

    val par3 = e.camFocus * 0.58f
    val step3 = 760f
    x = -modf(par3, step3) - step3
    while (x < viewW + step3) {
        val cw = 84f
        drawRect(c(w.bg1).copy(alpha = 0.94f), topLeft = Offset(x, -30f), size = Size(cw, VIEW_H + 60f))
        drawRect(stone.copy(alpha = 0.70f), topLeft = Offset(x + cw - 10f, -30f), size = Size(10f, VIEW_H + 60f))
        drawRect(accent.copy(alpha = 0.16f), topLeft = Offset(x + cw - 3f, -30f), size = Size(3f, VIEW_H + 60f))
        drawRect(stoneTop.copy(alpha = 0.30f), topLeft = Offset(x - 6f, 88f), size = Size(cw + 12f, 14f))
        drawRect(stoneTop.copy(alpha = 0.30f), topLeft = Offset(x - 6f, 378f), size = Size(cw + 12f, 14f))
        val tx = x + cw + 28f
        val ty = 252f
        val flick = sin(time * 11f + x * 0.05f) * 0.5f + sin(time * 17f + x * 0.03f) * 0.5f
        drawLine(Color(0xFF1B2629), Offset(tx + 10f, ty + 18f), Offset(tx - 12f, ty + 26f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.10f + 0.03f * flick), radius = 64f + flick * 6f, center = Offset(tx, ty - 8f))
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.22f), radius = 26f, center = Offset(tx, ty - 8f))
        val fy = ty - 6f
        val fp = cache.pathA
        fp.reset()
        fp.moveTo(tx, fy - 22f - flick * 4f)
        fp.quadraticTo(tx + 12f, fy - 6f, tx + 6f, fy + 6f)
        fp.quadraticTo(tx, fy + 12f, tx - 6f, fy + 6f)
        fp.quadraticTo(tx - 12f, fy - 6f, tx, fy - 22f - flick * 4f)
        fp.close()
        drawPath(fp, Color(0xFFFF8A3D))
        drawCircle(Color(0xFFFFD27A), radius = 5.5f + flick, center = Offset(tx, fy))
        drawCircle(Color(0xFFFFF6D8), radius = 2.6f, center = Offset(tx, fy + 1f))
        x += step3
    }

    drawRect(accent.copy(alpha = 0.07f), topLeft = Offset(0f, GROUND_Y - 56f), size = Size(viewW, 56f))
    drawRect(glow.copy(alpha = 0.14f), topLeft = Offset(0f, GROUND_Y - 4f), size = Size(viewW, 3f))
    drawThemeFront(e, viewW, time, accent, glow)

    var i = 0
    while (i < 24) {
        val ex = modf(i * 173f + time * (8f + (i % 4) * 5f) + e.camFocus * 0.4f, viewW + 80f) - 40f
        val ey = 460f - modf(i * 97f + time * (14f + (i % 3) * 7f), 430f)
        val a = 0.12f + (i % 3) * 0.06f
        drawCircle(glow.copy(alpha = a), radius = 1.4f + (i % 3) * 0.9f, center = Offset(ex, ey))
        i++
    }
}

private fun DrawScope.drawThemeBack(e: GameEngine, viewW: Float, time: Float, stone: Color, accent: Color, glow: Color) {
    val par = e.camFocus
    when (e.spec.world) {
        1 -> {
            var i = 0
            while (i < 5) {
                val rx = -modf(par * 0.22f + i * 340f, viewW + 400f) - 60f
                val p = Path()
                p.moveTo(rx, -40f)
                p.quadraticTo(rx + 40f, 120f, rx - 10f, 250f)
                p.quadraticTo(rx - 40f, 320f, rx + 16f, 420f)
                drawPath(p, stone.copy(alpha = 0.55f), style = Stroke(16f, cap = StrokeCap.Round))
                drawPath(p, accent.copy(alpha = 0.16f), style = Stroke(4f, cap = StrokeCap.Round))
                i++
            }
        }
        2 -> {
            drawRect(
                Brush.verticalGradient(listOf(Color(0x00FF6A2E), Color(0x44FF6A2E)), startY = 200f, endY = GROUND_Y),
                topLeft = Offset(0f, 200f), size = Size(viewW, GROUND_Y - 200f)
            )
            var i = 0
            while (i < 4) {
                val sx = -modf(par * 0.3f + i * 420f, viewW + 460f) - 80f
                val top = 150f - (i % 3) * 30f
                drawRect(
                    Brush.verticalGradient(listOf(Color(0x6624120C), Color(0x00000000)), startY = top, endY = GROUND_Y - 60f),
                    topLeft = Offset(sx, top), size = Size(150f, GROUND_Y - 60f - top)
                )
                i++
            }
        }
        3 -> {
            var i = 0
            while (i < 6) {
                val sx = -modf(par * 0.26f + i * 320f, viewW + 380f) - 60f
                val h = 200f + (i % 3) * 60f
                val p = Path()
                p.moveTo(sx, GROUND_Y)
                p.lineTo(sx + 26f, GROUND_Y - h)
                p.lineTo(sx + 52f, GROUND_Y)
                p.close()
                drawPath(p, Color(0x553A5C7C))
                drawPath(p, Color(0x88B5ECFF), style = Stroke(1.6f))
                i++
            }
            drawRect(Color(0x14EAF7FF), topLeft = Offset(0f, 0f), size = Size(viewW, GROUND_Y))
        }
        4 -> {
            var i = 0
            while (i < 5) {
                val sx = -modf(par * 0.28f + i * 380f, viewW + 420f) - 80f
                val h = 160f + (i % 4) * 40f
                val p = Path()
                p.moveTo(sx, GROUND_Y)
                p.lineTo(sx + 20f, GROUND_Y - h)
                p.lineTo(sx + 44f, GROUND_Y - h * 0.5f)
                p.lineTo(sx + 70f, GROUND_Y)
                p.close()
                drawPath(p, Color(0x77190F2E))
                drawPath(p, glow.copy(alpha = 0.20f), style = Stroke(1.4f))
                i++
            }
        }
        else -> Unit
    }
}

private fun DrawScope.drawThemeFront(e: GameEngine, viewW: Float, time: Float, accent: Color, glow: Color) {
    val par = e.camFocus
    when (e.spec.world) {
        1 -> {
            var i = 0
            while (i < 3) {
                val fy = 300f + i * 50f
                val fx = -modf(par * 0.5f + time * (12f + i * 8f), viewW + 260f) - 60f
                drawOval(Color(0x33A8FFC8), topLeft = Offset(fx, fy), size = Size(320f, 60f))
                drawOval(Color(0x22D6FFE2), topLeft = Offset(fx + 140f, fy + 14f), size = Size(240f, 44f))
                i++
            }
        }
        2 -> {
            drawRect(
                Brush.verticalGradient(listOf(Color(0x00000000), Color(0x33FF5A1E), Color(0x00000000)), startY = GROUND_Y - 150f, endY = GROUND_Y),
                topLeft = Offset(0f, GROUND_Y - 150f), size = Size(viewW, 150f)
            )
        }
        3 -> {
            var i = 0
            while (i < 40) {
                val sx = modf(i * 83f + time * (10f + (i % 4) * 6f) + par * 0.4f, viewW + 40f) - 20f
                val sy = modf(i * 57f + time * (26f + (i % 3) * 10f), VIEW_H)
                drawCircle(Color(0xCCEAF7FF), radius = 1.6f + (i % 3) * 0.7f, center = Offset(sx, sy))
                i++
            }
        }
        4 -> {
            var i = 0
            while (i < 14) {
                val wx = modf(i * 131f + sin(time * 0.6f + i) * 40f + par * 0.45f, viewW + 60f) - 30f
                val wy = 480f - modf(i * 71f + time * (16f + (i % 4) * 8f), 520f)
                drawCircle(Color(0x33FF5C7A), radius = 7f, center = Offset(wx, wy))
                drawCircle(Color(0xAAFF8A9A), radius = 1.8f, center = Offset(wx, wy))
                i++
            }
        }
        else -> {
            var i = 0
            while (i < 18) {
                val dx = modf(i * 97f + time * 6f + par * 0.35f, viewW + 40f) - 20f
                val dy = 460f - modf(i * 61f + time * 12f, 460f)
                drawCircle(glow.copy(alpha = 0.22f), radius = 1.3f + (i % 3) * 0.6f, center = Offset(dx, dy))
                i++
            }
        }
    }
}

private fun DrawScope.drawVignette(cache: RenderCache, viewW: Float) {
    cache.ensureVig(viewW)
    cache.vig?.let { drawRect(it, topLeft = Offset.Zero, size = Size(viewW, VIEW_H)) }
}

private fun DrawScope.drawWorld(e: GameEngine, cache: RenderCache, camX: Float, viewW: Float) {
    val left = camX - 60f
    val right = camX + viewW + 60f
    val w = e.world
    var i = 0
    while (i < e.solids.size) {
        val s = e.solids[i]
        if (s.x + s.w >= left && s.x <= right) {
            if (s.h > 30f) drawGroundBlock(s, w) else drawPlatform(s, w)
        }
        i++
    }
    drawHazards(e, left, right)
    drawThrown(e, w, left, right)
    drawCheckpoints(e, left, right)
    drawExit(e, cache, left, right)
    drawCoins(e, left, right)
    drawShots(e, cache, left, right)
    i = 0
    while (i < e.enemies.size) {
        val en = e.enemies[i]
        if (en.alive && en.active && en.x > left - 140f && en.x < right + 140f) drawEnemy(en, e)
        i++
    }
    drawCorpses(e)
    drawPlayer(e)
    drawParticles(e)
    drawRings(e)
    drawFloatTexts(e)
}

private fun DrawScope.drawThrown(e: GameEngine, w: WorldSpec, left: Float, right: Float) {
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val glow = c(w.glow)
    for (t in e.thrown) {
        if (t.x + t.w < left - 80f || t.x - t.w > right + 80f) continue
        val shaking = t.state == 0
        val off = if (shaking) sin(e.time * 46f) * 5f else 0f
        val cx = if (shaking) t.homeX + t.w * 0.5f + off else t.x + off
        val cy = if (shaking) t.homeY - 6f else t.y
        if (shaking) {
            drawCircle(c(w.accent).copy(alpha = 0.28f + 0.16f * sin(e.time * 12f)), radius = t.w * 0.6f, center = Offset(cx, cy + 10f))
        } else {
            drawOval(Color(0x55000000), topLeft = Offset(cx - t.w * 0.5f, GROUND_Y - 10f), size = Size(t.w, 14f))
        }
        withTransform({
            translate(cx, cy)
            rotate(t.rot, pivot = Offset.Zero)
        }) {
            drawRoundRect(Color(0x99000000), topLeft = Offset(-t.w * 0.5f + 2f, -t.h + 4f), size = Size(t.w, t.h), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(stone, topLeft = Offset(-t.w * 0.5f, -t.h), size = Size(t.w, t.h), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(stoneTop, topLeft = Offset(-t.w * 0.5f, -t.h), size = Size(t.w, 8f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(glow, topLeft = Offset(-t.w * 0.5f + 1f, -t.h), size = Size(t.w - 2f, 3f), cornerRadius = CornerRadius(2f, 2f))
            drawRoundRect(glow.copy(alpha = 0.6f), topLeft = Offset(-t.w * 0.5f, -t.h), size = Size(t.w, t.h), cornerRadius = CornerRadius(6f, 6f), style = Stroke(1.6f))
        }
    }
}

private fun DrawScope.drawHazards(e: GameEngine, left: Float, right: Float) {
    val lava = e.spec.world == 2
    val core = if (lava) Color(0xFFFFC46A) else Color(0xFFD9B3FF)
    val edge = if (lava) Color(0xFFFF5A1E) else Color(0xFF8B5CF6)
    for (hz in e.hazards) {
        if (hz.x + hz.w < left || hz.x > right) continue
        val t = e.time
        drawRoundRect(edge.copy(alpha = 0.30f), topLeft = Offset(hz.x - 6f, hz.y - 16f), size = Size(hz.w + 12f, 30f), cornerRadius = CornerRadius(12f, 12f))
        drawRoundRect(edge, topLeft = Offset(hz.x, hz.y - 8f), size = Size(hz.w, 20f), cornerRadius = CornerRadius(10f, 10f))
        drawRoundRect(core, topLeft = Offset(hz.x + 4f, hz.y - 5f), size = Size(hz.w - 8f, 12f), cornerRadius = CornerRadius(6f, 6f))
        var i = 0
        while (i < 4) {
            val bx = hz.x + hz.w * (0.14f + i * 0.24f)
            val bob = sin(t * 3.4f + i * 1.7f) * 2.5f
            drawCircle(core.copy(alpha = 0.65f), radius = 4f + (i % 2) * 2f, center = Offset(bx, hz.y - 6f + bob))
            i++
        }
    }
}

private fun DrawScope.drawGroundBlock(s: RectX, w: WorldSpec) {
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val accent = c(w.accent)
    val glow = c(w.glow)
    drawRect(stone, topLeft = Offset(s.x, s.y), size = Size(s.w, s.h))
    drawRect(Color(0xAA000000), topLeft = Offset(s.x, s.y + s.h * 0.55f), size = Size(s.w, s.h * 0.45f))
    drawRect(lerp(stoneTop, Color.White, 0.14f), topLeft = Offset(s.x, s.y), size = Size(s.w, 18f))
    drawRect(glow.copy(alpha = 0.36f), topLeft = Offset(s.x, s.y), size = Size(s.w, 6f))
    drawRect(glow, topLeft = Offset(s.x, s.y), size = Size(s.w, 4f))
    drawRect(glow.copy(alpha = 0.30f), topLeft = Offset(s.x, s.y - 6f), size = Size(s.w, 7f))
    drawLine(Color(0xCCFFFFFF), Offset(s.x, s.y + 0.8f), Offset(s.x + s.w, s.y + 0.8f), strokeWidth = 2f)
    drawRect(glow.copy(alpha = 0.9f), topLeft = Offset(s.x, s.y - 2f), size = Size(7f, 7f))
    drawRect(glow.copy(alpha = 0.9f), topLeft = Offset(s.x + s.w - 7f, s.y - 2f), size = Size(7f, 7f))
    var r = 0
    while (r < 4) {
        val ry = s.y + 16f + r * 22f
        if (ry < s.y + s.h - 2f) {
            drawLine(stoneTop.copy(alpha = 0.16f), Offset(s.x, ry), Offset(s.x + s.w, ry), strokeWidth = 1.5f)
            var bx = s.x + (if (r % 2 == 0) 22f else 46f)
            while (bx < s.x + s.w - 6f) {
                drawLine(stoneTop.copy(alpha = 0.20f), Offset(bx, ry), Offset(bx, ry + 22f), strokeWidth = 1.2f)
                bx += 48f
            }
        }
        r++
    }
    drawRect(accent.copy(alpha = 0.10f), topLeft = Offset(s.x, s.y + 4f), size = Size(s.w, 14f))
}

private fun DrawScope.drawPlatform(s: RectX, w: WorldSpec) {
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val accent = c(w.accent)
    val glow = c(w.glow)
    val bright = lerp(stoneTop, Color.White, 0.22f)
    drawRoundRect(Color(0x77000000), topLeft = Offset(s.x + 2f, s.y + s.h + 2f), size = Size(s.w - 4f, 18f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(accent.copy(alpha = 0.18f), topLeft = Offset(s.x - 5f, s.y - 5f), size = Size(s.w + 10f, s.h + 10f), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(stone, topLeft = Offset(s.x, s.y), size = Size(s.w, s.h), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(bright, topLeft = Offset(s.x, s.y), size = Size(s.w, 10f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(glow.copy(alpha = 0.85f), topLeft = Offset(s.x + 1f, s.y + 1f), size = Size(s.w - 2f, s.h - 2f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(2.6f))
    drawRoundRect(glow, topLeft = Offset(s.x + 2f, s.y), size = Size(s.w - 4f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = 3.6f, center = Offset(s.x + 12f, s.y + 9f))
    drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = 3.6f, center = Offset(s.x + s.w - 12f, s.y + 9f))
}

private fun DrawScope.drawCheckpoints(e: GameEngine, left: Float, right: Float) {
    val w = e.world
    val accent = c(w.accent)
    val glow = c(w.glow)
    val time = e.time
    var i = 0
    while (i < e.checkpoints.size) {
        val cx = e.checkpoints[i]
        if (cx >= left - 40f && cx <= right + 40f) {
            val lit = i <= e.checkpointIdx
            val lx = cx + 16f
            val ly = GROUND_Y - 68f
            val flick = 0.85f + 0.15f * sin(time * 9f + i * 2.3f)
            if (lit) {
                drawCircle(glow.copy(alpha = 0.12f * flick), radius = 68f, center = Offset(lx, ly))
                drawCircle(accent.copy(alpha = 0.16f * flick), radius = 44f, center = Offset(lx, ly))
            }
            drawRoundRect(Color(0xFF172326), topLeft = Offset(cx - 10f, GROUND_Y - 9f), size = Size(20f, 9f), cornerRadius = CornerRadius(3f, 3f))
            drawLine(Color(0xFF1F3034), Offset(cx, GROUND_Y - 4f), Offset(cx, GROUND_Y - 96f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1F3034), Offset(cx, GROUND_Y - 94f), Offset(lx, GROUND_Y - 92f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1F3034), Offset(lx, GROUND_Y - 92f), Offset(lx, ly - 14f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            val frameCol = if (lit) lerp(accent, Color.White, 0.35f) else Color(0xFF5C7076)
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 12f, ly - 14f), size = Size(24f, 31f), cornerRadius = CornerRadius(8f, 8f))
            drawRoundRect(frameCol, topLeft = Offset(lx - 12f, ly - 14f), size = Size(24f, 31f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(3f))
            if (lit) {
                drawRoundRect(accent.copy(alpha = 0.45f * flick), topLeft = Offset(lx - 8f, ly - 10f), size = Size(16f, 23f), cornerRadius = CornerRadius(5f, 5f))
                drawCircle(Color(0xFFFFD27A), radius = 6.5f * flick, center = Offset(lx, ly + 1f))
                drawCircle(Color(0xFFFFF6D8), radius = 3.4f * flick, center = Offset(lx, ly + 1f))
                drawOval(accent.copy(alpha = 0.25f * flick), topLeft = Offset(cx - 26f, GROUND_Y - 8f), size = Size(52f, 14f))
            } else {
                drawCircle(Color(0xFF5A6A6E), radius = 4f, center = Offset(lx, ly + 1f))
            }
        }
        i++
    }
}

private fun DrawScope.drawExit(e: GameEngine, cache: RenderCache, left: Float, right: Float) {
    val ex = e.exitX
    if (ex < left - 130f || ex > right + 130f) return
    val w = e.world
    val wid = w.id.coerceIn(0, Content.worlds.size - 1)
    val time = e.time
    val pulse = 0.5f + 0.5f * sin(time * 3.4f)
    val bossAlive = e.boss != null && !e.bossDead && e.spec.kind != LevelKind.NORMAL
    val open = !bossAlive
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stoneTop = c(w.stoneTop)
    val baseY = GROUND_Y
    val frameH = 150f
    val frameW = 124f
    val innerW = 78f
    val innerH = 122f
    val frameCol = if (open) lerp(stoneTop, Color.White, 0.38f) else Color(0xFF7E939A)
    val edgeCol = if (open) glow else Color(0xFFFF5C7A).copy(alpha = 0.65f + 0.25f * pulse)
    if (open) {
        drawCircle(glow.copy(alpha = 0.10f + pulse * 0.06f), radius = 112f + pulse * 8f, center = Offset(ex, baseY - 68f))
        drawOval(glow.copy(alpha = 0.32f + pulse * 0.10f), topLeft = Offset(ex - 66f, baseY - 12f), size = Size(132f, 24f))
        var k = 0
        while (k < 10) {
            val ph = modf(time * 0.9f + k * 0.173f, 1f)
            val r = (1f - ph) * 92f + 8f
            val a = k * 2.399f + time * 1.4f
            drawCircle(glow.copy(alpha = 0.30f + 0.5f * ph), radius = 2.4f + ph * 1.7f, center = Offset(ex + cos(a) * r * 0.62f, baseY - 64f + sin(a) * r * 0.78f))
            k++
        }
    }
    buildArch(cache.pathA, ex - frameW * 0.5f - 4f, baseY - frameH - 4f, frameW + 8f, baseY + 2f, 18f)
    drawPath(cache.pathA, edgeCol.copy(alpha = 0.55f), style = Stroke(7f))
    buildArch(cache.pathA, ex - frameW * 0.5f, baseY - frameH, frameW, baseY, 16f)
    drawPath(cache.pathA, frameCol)
    drawPath(cache.pathA, edgeCol, style = Stroke(4.5f))
    drawRoundRect(edgeCol.copy(alpha = if (open) 1f else 0.6f), topLeft = Offset(ex - 13f, baseY - frameH - 8f), size = Size(26f, 18f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(lerp(stoneTop, Color.White, 0.2f), topLeft = Offset(ex - frameW * 0.5f - 8f, baseY - 10f), size = Size(frameW + 16f, 14f), cornerRadius = CornerRadius(7f, 7f))
    buildArch(cache.pathB, ex - innerW * 0.5f, baseY - innerH, innerW, baseY, 10f)
    drawPath(cache.pathB, Color(0xFF0A1114))
    drawPath(cache.pathB, edgeCol, style = Stroke(3f))
    if (open) {
        withTransform({ translate(ex, baseY - 62f) }) {
            drawPath(cache.pathB, cache.portal[wid])
        }
        clipPath(cache.pathB) {
            rotate(time * 120f, pivot = Offset(ex, baseY - 62f)) {
                var s = 0
                while (s < 3) {
                    drawArc(Color(0xFFFFFFFF).copy(alpha = 0.30f), s * 120f, 70f, false, topLeft = Offset(ex - 32f, baseY - 94f), size = Size(64f, 64f), style = Stroke(3f, cap = StrokeCap.Round))
                    s++
                }
            }
            var k = 0
            while (k < 5) {
                val yy = baseY - modf(time * 46f + k * 23f, innerH)
                drawLine(Color(0x66FFFFFF), Offset(ex - 18f + k * 9f, yy), Offset(ex - 18f + k * 9f, yy - 14f), strokeWidth = 2f, cap = StrokeCap.Round)
                k++
            }
        }
    } else {
        var bx = ex - 24f
        while (bx <= ex + 24f) {
            drawLine(Color(0xFF2A363A), Offset(bx, baseY - innerH + 18f), Offset(bx, baseY), strokeWidth = 5f)
            bx += 16f
        }
        drawLine(Color(0xFF3A4A50), Offset(ex - 40f, baseY - 96f), Offset(ex + 40f, baseY - 24f), strokeWidth = 5f)
        drawLine(Color(0xFF3A4A50), Offset(ex - 40f, baseY - 24f), Offset(ex + 40f, baseY - 96f), strokeWidth = 5f)
    }
    val ky = baseY - 70f
    val keyCol = if (open) Color(0xFFFFF6C8) else Color(0xFFFF5C7A).copy(alpha = 0.95f)
    drawCircle(keyCol.copy(alpha = 0.22f + (if (open) pulse * 0.24f else 0.08f)), radius = 21f, center = Offset(ex, ky))
    drawCircle(keyCol, radius = 7f, center = Offset(ex, ky - 4f))
    drawRoundRect(keyCol, topLeft = Offset(ex - 3f, ky), size = Size(6f, 16f), cornerRadius = CornerRadius(2f, 2f))
    if (open) {
        val bob = sin(time * 4f) * 4f
        val ay = baseY - frameH - 30f + bob
        drawLine(glow, Offset(ex - 12f, ay - 8f), Offset(ex, ay + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(glow, Offset(ex + 12f, ay - 8f), Offset(ex, ay + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
    } else {
        drawRoundRect(Color(0xFF243136), topLeft = Offset(ex - 16f, ky - 8f), size = Size(32f, 26f), cornerRadius = CornerRadius(6f, 6f))
        drawCircle(Color(0xFFFF5C7A), radius = 4f, center = Offset(ex, ky + 3f))
    }
}

private fun DrawScope.drawCoins(e: GameEngine, left: Float, right: Float) {
    var i = 0
    while (i < e.coins.size) {
        val coin = e.coins[i]
        if (coin.x >= left && coin.x <= right) {
            val bob = sin(e.time * 3f + coin.x * 0.02f) * 2f
            val spin = abs(cos(e.time * 5.5f + coin.x * 0.01f)).coerceAtLeast(0.16f)
            val cy = coin.y + bob
            drawCircle(Color(0xFFFFD54A).copy(alpha = 0.18f), radius = 22f, center = Offset(coin.x, cy))
            drawOval(Color(0xFFB97C14), topLeft = Offset(coin.x - 10.5f * spin, cy - 10.5f), size = Size(21f * spin, 21f))
            drawOval(Color(0xFFFFD54A), topLeft = Offset(coin.x - 8.6f * spin, cy - 8.6f), size = Size(17.2f * spin, 17.2f))
            drawOval(Color(0xFFFFF2B8), topLeft = Offset(coin.x - 4f * spin, cy - 5.6f), size = Size(8f * spin, 8f))
        }
        i++
    }
}

private fun DrawScope.drawShots(e: GameEngine, cache: RenderCache, left: Float, right: Float) {
    var i = 0
    while (i < e.shots.size) {
        val s = e.shots[i]
        if (s.x >= left - 80f && s.x <= right + 80f) {
            val r = s.r
            if (s.kind == 2) {
                val col = if (e.spec.world == 3) Color(0xFFB5ECFF) else Color(0xFFFF8A3D)
                val hot = if (e.spec.world == 3) Color(0xFFEAF7FF) else Color(0xFFFFE08A)
                drawRoundRect(col.copy(alpha = 0.18f), topLeft = Offset(s.x - r * 1.4f, s.y - 120f), size = Size(r * 2.8f, 120f), cornerRadius = CornerRadius(r, r))
                drawRoundRect(col.copy(alpha = 0.55f), topLeft = Offset(s.x - r * 0.8f, s.y - 130f), size = Size(r * 1.6f, 130f), cornerRadius = CornerRadius(r * 0.8f, r * 0.8f))
                drawRoundRect(hot, topLeft = Offset(s.x - r * 0.3f, s.y - 120f), size = Size(r * 0.6f, 120f), cornerRadius = CornerRadius(r * 0.3f, r * 0.3f))
                drawCircle(hot.copy(alpha = 0.5f), radius = r * 1.8f, center = Offset(s.x, s.y))
                drawCircle(hot, radius = r * 0.7f, center = Offset(s.x, s.y))
                i++
                continue
            }
            if (s.ground) {
                val dir = if (s.vx >= 0f) 1f else -1f
                drawOval(Color(0xFFFF7A3C).copy(alpha = 0.22f), topLeft = Offset(s.x - r * 2.4f, s.y - r * 0.7f), size = Size(r * 4.8f, r * 1.7f))
                drawOval(Color(0xFFFFB84D), topLeft = Offset(s.x - r * 1.7f, s.y - r * 0.4f), size = Size(r * 3.4f, r * 1.1f))
                drawOval(Color(0xFFFFF0C8), topLeft = Offset(s.x - r * 0.9f, s.y - r * 0.1f), size = Size(r * 1.8f, r * 0.55f))
                val p = cache.pathA
                p.reset()
                val mx = s.x + dir * r * 1.55f
                p.moveTo(mx, s.y + 2f)
                p.lineTo(mx + dir * 18f, s.y - r * 0.5f)
                p.lineTo(mx + dir * 10f, s.y + 2f)
                p.close()
                drawPath(p, Color(0xFFFFB84D))
            } else {
                val vlen = kotlin.math.sqrt(s.vx * s.vx + s.vy * s.vy)
                if (vlen > 1f) {
                    val ux = s.vx / vlen
                    val uy = s.vy / vlen
                    var k = 1
                    while (k <= 3) {
                        val d = k * 12f
                        drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.24f - k * 0.055f), radius = r * (1f - k * 0.16f), center = Offset(s.x - ux * d, s.y - uy * d))
                        k++
                    }
                }
                drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.22f), radius = r + 10f, center = Offset(s.x, s.y))
                drawCircle(Color(0xFFFF5C7A), radius = r, center = Offset(s.x, s.y))
                drawCircle(Color(0xFFFFC2CC), radius = r * 0.62f, center = Offset(s.x, s.y))
                drawCircle(Color(0xFFFFFFFF), radius = r * 0.28f, center = Offset(s.x, s.y))
            }
        }
        i++
    }
}

private fun DrawScope.drawEnemy(en: Enemy, e: GameEngine) {
    drawEnemyArt(e, en)
    if (!en.kind.boss && en.hp < en.maxHp) {
        val bw = 44f
        val top = en.y - en.kind.h - 15f
        drawRect(Color(0xCC0A1418), topLeft = Offset(en.x - bw * 0.5f - 1f, top), size = Size(bw + 2f, 7f))
        drawRect(Color(0xFFFF5C7A), topLeft = Offset(en.x - bw * 0.5f, top + 1f), size = Size(bw * (en.hp / en.maxHp).coerceIn(0f, 1f), 5f))
    }
}

private fun DrawScope.drawCorpses(e: GameEngine) {
    var i = 0
    while (i < e.corpses.size) {
        val cp = e.corpses[i]
        val p = (cp.life / cp.maxLife).coerceIn(0f, 1f)
        val alpha = p * 0.85f
        val sc = 0.55f + 0.45f * p
        val ww = cp.kind.w * sc
        val hh = cp.kind.h * sc
        val col = c(cp.accent)
        drawOval(col.copy(alpha = alpha * 0.35f), topLeft = Offset(cp.x - ww * 0.6f, cp.y - hh * 1.15f), size = Size(ww * 1.2f, hh * 1.15f))
        drawOval(Color.White.copy(alpha = alpha * 0.55f), topLeft = Offset(cp.x - ww * 0.4f, cp.y - hh * 0.9f), size = Size(ww * 0.8f, hh * 0.85f))
        i++
    }
}

private fun DrawScope.drawRings(e: GameEngine) {
    var i = 0
    while (i < e.rings.size) {
        val r = e.rings[i]
        val p = 1f - (r.life / r.maxLife).coerceIn(0f, 1f)
        val rad = r.r0 + (r.r1 - r.r0) * p
        val a = (1f - p) * 0.75f
        drawCircle(Color(r.color).copy(alpha = a), radius = rad, center = Offset(r.x, r.y), style = Stroke(width = r.width * (1f - p * 0.6f)))
        i++
    }
}

private fun DrawScope.drawParticles(e: GameEngine) {
    var i = 0
    while (i < e.particles.size) {
        val p = e.particles[i]
        val a = (p.life / p.maxLife).coerceIn(0f, 1f)
        val col = c(p.color)
        val sp2 = p.vx * p.vx + p.vy * p.vy
        if (sp2 > 40000f) {
            drawLine(col.copy(alpha = a), Offset(p.x - p.vx * 0.022f, p.y - p.vy * 0.022f), Offset(p.x, p.y), strokeWidth = p.size * (0.5f + a * 0.7f), cap = StrokeCap.Round)
        } else {
            drawCircle(col.copy(alpha = a * 0.30f), radius = (p.size * a + 1f) * 2.0f, center = Offset(p.x, p.y))
            drawCircle(col.copy(alpha = a), radius = p.size * a + 0.6f, center = Offset(p.x, p.y))
        }
        i++
    }
}

private fun DrawScope.drawFloatTexts(e: GameEngine) {
    var i = 0
    while (i < e.floatTexts.size) {
        val f = e.floatTexts[i]
        val a = (f.life / f.maxLife).coerceIn(0f, 1f)
        drawStr(f.text, f.x, f.y, if (f.crit) 22f else 16f, c(f.color).copy(alpha = a), 1, true)
        i++
    }
}

private fun DrawScope.drawCoinFlies(e: GameEngine, camX: Float) {
    var i = 0
    while (i < e.coinFlies.size) {
        val f = e.coinFlies[i]
        val p = (f.age / 0.5f).coerceIn(0f, 1f)
        drawCircle(Color(0xFFFFD54A).copy(alpha = 1f - p), radius = 4f - p * 2f, center = Offset(f.x - camX, f.y - 460f * p))
        i++
    }
}

private fun DrawScope.drawPlayer(e: GameEngine) {
    if (e.state == GameState.CLEARED) return
    val blink = e.invuln > 0f && (((e.invuln * 14f).toInt()) % 2 == 0)
    if (blink) return
    val ch = e.ch
    val sq = clampf(e.pSquash, -1f, 1f)
    val sx = 1f - 0.15f * sq
    val sy = 1f + 0.21f * sq
    val heroCol = c(ch.c1)
    drawCircle(heroCol.copy(alpha = 0.13f), radius = 46f, center = Offset(e.px, e.py - 24f))
    drawCircle(heroCol.copy(alpha = 0.10f), radius = 30f, center = Offset(e.px, e.py - 24f))
    drawHeroScaled(ch, e.px, e.py, e.facing, e.walkAnim, e.pOnGround, 1.14f, sx, sy, e.pFlash, e.atkTimer > 0f, e.swingAge, e.pvy, abs(e.pvx) > 15f)
    val sw = e.equippedSword()
    val swordCol = c(sw.color)
    val cy = e.py - 28f
    if (e.atkTimer > 0f && e.swingAge < 1f) {
        val u = e.swingAge.coerceIn(0f, 1f)
        val a0 = -128f
        val a1 = 52f
        val reach = (66f * ch.reachMul + sw.world * 2f) * Content.reachMul(e.ctl.save)
        var ang: Float
        var trailStart: Float
        var trailAlpha: Float
        if (u < 0.16f) {
            val p = u / 0.16f
            ang = a0 - 18f * p
            trailStart = ang
            trailAlpha = 0f
        } else if (u < 0.62f) {
            val p = (u - 0.16f) / 0.46f
            val ease = 1f - (1f - p) * (1f - p)
            ang = a0 + (a1 - a0) * ease
            trailStart = ang - 54f
            trailAlpha = 1f
        } else {
            val p = (u - 0.62f) / 0.38f
            ang = a1 + 22f * p
            trailStart = ang
            trailAlpha = 1f - p
        }
        if (trailAlpha > 0f) {
            val startA = if (e.facing > 0) trailStart else 180f - ang
            val sweepA = if (e.facing > 0) 54f * trailAlpha else -54f * trailAlpha
            drawArc(swordCol.copy(alpha = 0.16f * trailAlpha), startA, sweepA, false, topLeft = Offset(e.px - reach, cy - reach), size = Size(reach * 2f, reach * 2f), style = Stroke(20f, cap = StrokeCap.Round))
            drawArc(swordCol.copy(alpha = 0.30f * trailAlpha), startA, sweepA, false, topLeft = Offset(e.px - reach, cy - reach), size = Size(reach * 2f, reach * 2f), style = Stroke(11f, cap = StrokeCap.Round))
            drawArc(Color(0xFFFFFFFF).copy(alpha = 0.85f * trailAlpha), startA + (if (e.facing > 0) 12f else -12f), sweepA * 0.72f, false, topLeft = Offset(e.px - reach, cy - reach), size = Size(reach * 2f, reach * 2f), style = Stroke(4f, cap = StrokeCap.Round))
        }
        val rad = ang * (PI.toFloat() / 180f)
        val dx = cos(rad) * e.facing
        val dy = sin(rad)
        val hx = e.px + e.facing * 4f
        val hy = cy
        val tx = hx + dx * reach
        val ty = hy + dy * reach
        drawLine(swordCol.copy(alpha = 0.35f), Offset(hx, hy), Offset(tx, ty), strokeWidth = 9f, cap = StrokeCap.Round)
        drawLine(swordCol, Offset(hx, hy), Offset(tx, ty), strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFFFFF).copy(alpha = 0.9f), Offset(hx + dx * reach * 0.4f, hy + dy * reach * 0.4f), Offset(tx, ty), strokeWidth = 1.8f, cap = StrokeCap.Round)
    } else {
        val sway = sin(e.walkAnim) * 2f
        val hx = e.px + e.facing * 16f
        val hy = e.py - 26f + sway * 0.4f
        drawLine(swordCol.copy(alpha = 0.30f), Offset(hx, hy), Offset(hx + e.facing * 16f, hy - 20f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(swordCol, Offset(hx, hy), Offset(hx + e.facing * 16f, hy - 20f), strokeWidth = 3.6f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFFFFF).copy(alpha = 0.8f), Offset(hx + e.facing * 10f, hy - 13f), Offset(hx + e.facing * 16f, hy - 20f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    }
}

fun DrawScope.drawHeroScaled(
    ch: CharSpec,
    x: Float,
    y: Float,
    facing: Int,
    walk: Float,
    onGround: Boolean,
    scale: Float = 1f,
    sx: Float = 1f,
    sy: Float = 1f,
    flash: Float = 0f,
    attack: Boolean = false,
    swing: Float = 1f,
    vy: Float = 0f,
    moving: Boolean = true
) {
    withTransform({
        translate(x, y)
        scale(scale * sx * facing, scale * sy, pivot = Offset.Zero)
    }) {
        drawHeroBody(ch, walk, onGround, flash, attack, swing, vy, moving)
    }
}

private fun DrawScope.drawHeroBody(ch: CharSpec, walk: Float, onGround: Boolean, flash: Float, attack: Boolean = false, swing: Float = 1f, vy: Float = 0f, moving: Boolean = true) {
    val img = SpriteBank.image(SpriteBank.heroRes(ch.id))
    if (img != null) {
        val frame = when {
            attack -> 8 + (swing.coerceIn(0f, 0.999f) * 4f).toInt()
            !onGround -> if (vy < -20f) 12 else 13
            moving -> 2 + (((walk * 0.85f) % 6f + 6f) % 6f).toInt()
            else -> 0
        }
        val cell = 64
        val col = frame % 8
        val row = frame / 8
        val side = 58f
        val left = -side * 0.5f
        val top = -side * (58f / 64f)
        drawOval(Color(0x55000000), topLeft = Offset(-15f, -5f), size = Size(30f, 8f))
        withTransform({
            scale(heroBodyScaleX(ch.id), heroBodyScaleY(ch.id), pivot = Offset.Zero)
        }) {
            if (flash > 0f) {
                drawImage(
                    image = img,
                    srcOffset = IntOffset(col * cell, row * cell),
                    srcSize = IntSize(cell, cell),
                    dstOffset = Offset(left, top),
                    dstSize = Size(side, side),
                    colorFilter = ColorFilter.tint(Color.White, BlendMode.SrcIn),
                    filterQuality = FilterQuality.None
                )
            } else {
                drawImage(
                    image = img,
                    srcOffset = IntOffset(col * cell, row * cell),
                    srcSize = IntSize(cell, cell),
                    dstOffset = Offset(left, top),
                    dstSize = Size(side, side),
                    filterQuality = FilterQuality.None
                )
                drawHeroClassOverlay(ch.id, c(ch.c1), c(ch.c2), walk, moving)
            }
        }
        return
    }
    val c1 = if (flash > 0f) Color.White else c(ch.c1)
    val c2 = if (flash > 0f) Color.White else c(ch.c2)
    val bob = if (onGround) sin(walk) * 1.6f else 0f
    val step = if (onGround) sin(walk) * 5f else 2f
    drawOval(Color(0x66000000), topLeft = Offset(-15f, -4f), size = Size(30f, 8f))
    when (ch.id) {
        "slime" -> {
            val sq = sin(walk * 2f) * 2f
            drawOval(c2, topLeft = Offset(-16f, -34f + bob), size = Size(32f, 32f + sq))
            drawOval(c1, topLeft = Offset(-13f, -31f + bob), size = Size(26f, 26f + sq))
            drawCircle(Color(0xFF0A1F18), radius = 2.6f, center = Offset(-5f, -22f + bob))
            drawCircle(Color(0xFF0A1F18), radius = 2.6f, center = Offset(6f, -22f + bob))
            drawRoundRect(Color(0xFFDDE6EA), topLeft = Offset(12f, -30f + bob), size = Size(4f, 22f), cornerRadius = CornerRadius(2f, 2f))
        }
        "stone" -> {
            drawRoundRect(c2, topLeft = Offset(-12f, -42f + bob), size = Size(24f, 42f), cornerRadius = CornerRadius(7f, 7f))
            drawRoundRect(c1, topLeft = Offset(-14f, -40f + bob), size = Size(12f, 18f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(c1, topLeft = Offset(2f, -40f + bob), size = Size(12f, 18f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF121A1D), topLeft = Offset(-9f, -38f + bob), size = Size(18f, 6f), cornerRadius = CornerRadius(3f, 3f))
            drawLine(c1, Offset(-5f, -6f + bob), Offset(-7f + step, 0f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(c1, Offset(5f, -6f + bob), Offset(7f - step, 0f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        "ranger" -> {
            drawRoundRect(c2, topLeft = Offset(-9f, -40f + bob), size = Size(18f, 40f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(c1, topLeft = Offset(-7f, -34f + bob), size = Size(14f, 12f), cornerRadius = CornerRadius(4f, 4f))
            drawCircle(c1, radius = 7f, center = Offset(0f, -42f + bob))
            drawLine(c2, Offset(-4f, -8f + bob), Offset(-6f + step, 0f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(c2, Offset(4f, -8f + bob), Offset(6f - step, 0f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawArc(c1, -70f, 140f, false, topLeft = Offset(10f, -44f + bob), size = Size(20f, 30f), style = Stroke(2.4f, cap = StrokeCap.Round))
        }
        "flame" -> {
            val cloak = Path()
            cloak.moveTo(-11f, 0f)
            cloak.quadraticTo(-13f, -26f + bob, 0f, -40f + bob)
            cloak.quadraticTo(13f, -26f + bob, 11f, 0f)
            cloak.close()
            drawPath(cloak, c2)
            drawPath(cloak, c1, style = Stroke(1.8f))
            drawCircle(c1.copy(alpha = 0.5f), radius = 9f, center = Offset(0f, -46f + bob))
            drawCircle(Color(0xFFFFE27A), radius = 4f, center = Offset(0f, -46f + bob))
            drawLine(c1, Offset(12f, -26f + bob), Offset(18f, -50f + bob), strokeWidth = 3f, cap = StrokeCap.Round)
        }
        "wind" -> {
            drawRoundRect(c2, topLeft = Offset(-8f, -38f + bob), size = Size(16f, 38f), cornerRadius = CornerRadius(7f, 7f))
            drawRoundRect(c1, topLeft = Offset(-6f, -32f + bob), size = Size(12f, 14f), cornerRadius = CornerRadius(5f, 5f))
            drawCircle(c1, radius = 6.5f, center = Offset(0f, -42f + bob))
            drawLine(c1, Offset(-6f, -6f + bob), Offset(-9f + step, 0f), strokeWidth = 3.6f, cap = StrokeCap.Round)
            drawLine(c1, Offset(6f, -6f + bob), Offset(9f - step, 0f), strokeWidth = 3.6f, cap = StrokeCap.Round)
            drawLine(Color(0x889FF7EA), Offset(-14f, -30f + bob), Offset(-20f, -24f + bob), strokeWidth = 2f, cap = StrokeCap.Round)
        }
        "vamp" -> {
            val cape = Path()
            cape.moveTo(-12f, 0f)
            cape.quadraticTo(-16f, -28f + bob, 0f, -42f + bob)
            cape.quadraticTo(16f, -28f + bob, 12f, 0f)
            cape.close()
            drawPath(cape, c2)
            drawPath(cape, c1.copy(alpha = 0.8f), style = Stroke(1.8f))
            drawCircle(Color(0xFF0A060C), radius = 7f, center = Offset(0f, -36f + bob))
            drawCircle(c1, radius = 1.8f, center = Offset(-3f, -37f + bob))
            drawCircle(c1, radius = 1.8f, center = Offset(3f, -37f + bob))
            drawLine(c1, Offset(0f, -20f + bob), Offset(0f, -8f + bob), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
        else -> {
            drawRoundRect(c2, topLeft = Offset(-9f, -40f + bob), size = Size(18f, 40f), cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(c1, topLeft = Offset(-7f, -34f + bob), size = Size(14f, 16f), cornerRadius = CornerRadius(5f, 5f))
            drawCircle(c1, radius = 7f, center = Offset(0f, -44f + bob))
            drawRoundRect(Color(0xFF0A0F14), topLeft = Offset(-6f, -46f + bob), size = Size(12f, 5f), cornerRadius = CornerRadius(2f, 2f))
            drawCircle(Color(0xFFFFE27A), radius = 1.8f, center = Offset(-3f, -44f + bob))
            drawCircle(Color(0xFFFFE27A), radius = 1.8f, center = Offset(3f, -44f + bob))
            drawLine(c2, Offset(-5f, -8f + bob), Offset(-7f + step, 0f), strokeWidth = 4.4f, cap = StrokeCap.Round)
            drawLine(c2, Offset(5f, -8f + bob), Offset(7f - step, 0f), strokeWidth = 4.4f, cap = StrokeCap.Round)
        }
    }
}

fun DrawScope.drawStr(text: String, x: Float, y: Float, size: Float, color: Color, align: Int = 0, bold: Boolean = false) {
    val paint = android.graphics.Paint()
    paint.color = color.toArgb()
    paint.textSize = size
    paint.isAntiAlias = true
    paint.textAlign = when (align) {
        1 -> android.graphics.Paint.Align.CENTER
        2 -> android.graphics.Paint.Align.RIGHT
        else -> android.graphics.Paint.Align.LEFT
    }
    if (bold) paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
    else paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL)
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}
