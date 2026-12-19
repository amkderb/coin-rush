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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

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
    var orbX = 0f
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
            orbX = viewW * 0.72f
            orb = Brush.radialGradient(
                listOf(c(w.glow).copy(alpha = 0.26f), c(w.accent).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(orbX, 138f), radius = 245f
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
    drawRect(cache.skyTop[wid], topLeft = Offset.Zero, size = Size(viewW, 220f))

    // glowing moon orb
    cache.ensureOrb(viewW, w)
    val orbX = viewW * 0.72f + sin(time * 0.25f) * 8f
    val orbY = 138f
    cache.orb?.let { drawCircle(it, radius = 250f, center = Offset(orbX, orbY)) }
    drawCircle(glow.copy(alpha = 0.10f), radius = 46f + sin(time * 1.3f) * 3f, center = Offset(orbX, orbY))
    drawCircle(glow.copy(alpha = 0.22f), radius = 28f, center = Offset(orbX, orbY))
    drawCircle(Color(0x44FFFFFF), radius = 16f, center = Offset(orbX - 4f, orbY - 4f))

    // light rays from the sky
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
        drawPath(p, glow.copy(alpha = 0.030f + 0.012f * k))
        k++
    }

    // far parallax layer: tower silhouettes
    val par1 = e.camFocus * 0.12f
    val step1 = 300f
    var x = -modf(par1, step1) - step1
    while (x < viewW + step1) {
        val idx = ((x + par1) / step1).toInt()
        val h = 150f + ((idx * 37) % 90).toFloat()
        val tw = 96f + ((idx * 53) % 50).toFloat()
        drawRect(stone.copy(alpha = 0.42f), topLeft = Offset(x, GROUND_Y - h), size = Size(tw, h + 80f))
        val p = cache.pathB
        p.reset()
        p.moveTo(x - 8f, GROUND_Y - h)
        p.lineTo(x + tw * 0.5f, GROUND_Y - h - 46f)
        p.lineTo(x + tw + 8f, GROUND_Y - h)
        p.close()
        drawPath(p, stone.copy(alpha = 0.42f))
        drawRect(accent.copy(alpha = 0.10f), topLeft = Offset(x + tw * 0.35f, GROUND_Y - h + 28f), size = Size(12f, 22f))
        x += step1
    }

    // mid parallax layer: arches
    val par2 = e.camFocus * 0.32f
    val step2 = 460f
    x = -modf(par2, step2) - step2
    while (x < viewW + step2) {
        buildArch(cache.pathC, x, 70f, 250f, GROUND_Y + 60f)
        drawPath(cache.pathC, stone.copy(alpha = 0.62f))
        buildArch(cache.pathD, x + 26f, 94f, 198f, GROUND_Y + 60f)
        drawPath(cache.pathD, c(w.bg1).copy(alpha = 0.55f))
        drawLine(accent.copy(alpha = 0.18f), Offset(x + 26f, GROUND_Y + 40f), Offset(x + 26f, 190f), strokeWidth = 2f)
        drawLine(accent.copy(alpha = 0.18f), Offset(x + 224f, GROUND_Y + 40f), Offset(x + 224f, 190f), strokeWidth = 2f)
        drawRect(stoneTop.copy(alpha = 0.28f), topLeft = Offset(x - 10f, 62f), size = Size(270f, 12f))
        x += step2
    }

    // near parallax layer: columns and torches
    val par3 = e.camFocus * 0.58f
    val step3 = 760f
    x = -modf(par3, step3) - step3
    while (x < viewW + step3) {
        val cw = 84f
        drawRect(c(w.bg1).copy(alpha = 0.88f), topLeft = Offset(x, -30f), size = Size(cw, VIEW_H + 60f))
        drawRect(stone.copy(alpha = 0.60f), topLeft = Offset(x + cw - 10f, -30f), size = Size(10f, VIEW_H + 60f))
        drawRect(accent.copy(alpha = 0.12f), topLeft = Offset(x + cw - 3f, -30f), size = Size(3f, VIEW_H + 60f))
        drawRect(stoneTop.copy(alpha = 0.26f), topLeft = Offset(x - 6f, 88f), size = Size(cw + 12f, 14f))
        drawRect(stoneTop.copy(alpha = 0.26f), topLeft = Offset(x - 6f, 378f), size = Size(cw + 12f, 14f))
        val tx = x + cw + 28f
        val ty = 252f
        val flick = sin(time * 11f + x * 0.05f) * 0.5f + sin(time * 17f + x * 0.03f) * 0.5f
        drawLine(Color(0xFF1B2629), Offset(tx + 10f, ty + 18f), Offset(tx - 12f, ty + 26f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.09f + 0.03f * flick), radius = 64f + flick * 6f, center = Offset(tx, ty - 8f))
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.20f), radius = 26f, center = Offset(tx, ty - 8f))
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

    // horizon light band
    drawRect(accent.copy(alpha = 0.05f), topLeft = Offset(0f, GROUND_Y - 56f), size = Size(viewW, 56f))
    drawRect(glow.copy(alpha = 0.08f), topLeft = Offset(0f, GROUND_Y - 4f), size = Size(viewW, 3f))

    // drifting embers
    var i = 0
    while (i < 24) {
        val ex = modf(i * 173f + time * (8f + (i % 4) * 5f) + e.camFocus * 0.4f, viewW + 80f) - 40f
        val ey = 460f - modf(i * 97f + time * (14f + (i % 3) * 7f), 430f)
        val a = 0.12f + (i % 3) * 0.06f
        drawCircle(glow.copy(alpha = a), radius = 1.4f + (i % 3) * 0.9f, center = Offset(ex, ey))
        i++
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
    val solids = e.solids
    while (i < solids.size) {
        val s = solids[i]
        if (s.x + s.w >= left && s.x <= right) {
            if (s.h > 30f) drawGroundBlock(s, w, cache) else drawPlatform(s, w)
        }
        i++
    }
    drawCheckpoints(e, cache, left, right)
    drawExit(e, cache, left, right)
    drawCoins(e, left, right)
    drawShots(e, cache, left, right)
    i = 0
    val enemies = e.enemies
    while (i < enemies.size) {
        val en = enemies[i]
        if (en.alive && en.active && en.x > left - 140f && en.x < right + 140f) drawEnemy(en, e, cache)
        i++
    }
    drawCorpses(e)
    drawPlayer(e)
    drawParticles(e)
    drawRings(e)
    drawFloatTexts(e)
}

private fun DrawScope.drawGroundBlock(s: RectX, w: WorldSpec, cache: RenderCache) {
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val accent = c(w.accent)
    val glow = c(w.glow)
    drawRect(stone, topLeft = Offset(s.x, s.y), size = Size(s.w, s.h))
    drawRect(Color(0xAA000000), topLeft = Offset(s.x, s.y + s.h * 0.55f), size = Size(s.w, s.h * 0.45f))
    drawRect(Color(0x66000000), topLeft = Offset(s.x, s.y), size = Size(6f, s.h))
    drawRect(Color(0x66000000), topLeft = Offset(s.x + s.w - 6f, s.y), size = Size(6f, s.h))
    // top plate + bright lit edge
    drawRect(lerp(stoneTop, Color.White, 0.14f), topLeft = Offset(s.x, s.y), size = Size(s.w, 18f))
    drawRect(glow.copy(alpha = 0.36f), topLeft = Offset(s.x, s.y), size = Size(s.w, 6f))
    drawRect(glow, topLeft = Offset(s.x, s.y), size = Size(s.w, 4f))
    drawRect(glow.copy(alpha = 0.30f), topLeft = Offset(s.x, s.y - 6f), size = Size(s.w, 7f))
    drawLine(Color(0xCCFFFFFF), Offset(s.x, s.y + 0.8f), Offset(s.x + s.w, s.y + 0.8f), strokeWidth = 2f)
    drawRect(glow.copy(alpha = 0.9f), topLeft = Offset(s.x, s.y - 2f), size = Size(7f, 7f))
    drawRect(glow.copy(alpha = 0.9f), topLeft = Offset(s.x + s.w - 7f, s.y - 2f), size = Size(7f, 7f))
    // brick seams
    val rowH = 22f
    var r = 0
    while (r < 4) {
        val ry = s.y + 16f + r * rowH
        if (ry < s.y + s.h - 2f) {
            drawLine(stoneTop.copy(alpha = 0.16f), Offset(s.x, ry), Offset(s.x + s.w, ry), strokeWidth = 1.5f)
            var bx = s.x + (if (r % 2 == 0) 22f else 46f)
            while (bx < s.x + s.w - 6f) {
                drawLine(stoneTop.copy(alpha = 0.20f), Offset(bx, ry), Offset(bx, ry + rowH), strokeWidth = 1.2f)
                if (((bx + r * 13f).toInt() / 48) % 7 == 0) {
                    drawRect(stoneTop.copy(alpha = 0.07f), topLeft = Offset(bx + 1f, ry + 1f), size = Size(44f, rowH - 2f))
                }
                bx += 48f
            }
        }
        r++
    }
    // cracks
    val seed = (s.x / 48f).toInt()
    if (seed % 5 == 1 || seed % 5 == 3) {
        val p = cache.pathA
        p.reset()
        val cx = s.x + 70f + (seed % 4) * 30f
        if (cx < s.x + s.w - 20f) {
            p.moveTo(cx, s.y + 18f)
            p.lineTo(cx + 12f, s.y + 30f)
            p.lineTo(cx + 4f, s.y + 42f)
            p.lineTo(cx + 16f, s.y + 58f)
            drawPath(p, stoneTop.copy(alpha = 0.45f), style = Stroke(2f))
        }
    }
    // ambient bounce above ground
    drawRect(accent.copy(alpha = 0.05f), topLeft = Offset(s.x, s.y - 34f), size = Size(s.w, 34f))
    drawRect(accent.copy(alpha = 0.10f), topLeft = Offset(s.x, s.y + 4f), size = Size(s.w, 14f))
}

private fun DrawScope.drawPlatform(s: RectX, w: WorldSpec) {
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val accent = c(w.accent)
    val glow = c(w.glow)
    val bright = lerp(stoneTop, Color.White, 0.22f)
    // deep shadow so the slab floats clearly off the background
    drawRoundRect(Color(0x77000000), topLeft = Offset(s.x + 2f, s.y + s.h + 2f), size = Size(s.w - 4f, 18f), cornerRadius = CornerRadius(8f, 8f))
    // glow halo
    drawRoundRect(accent.copy(alpha = 0.18f), topLeft = Offset(s.x - 5f, s.y - 5f), size = Size(s.w + 10f, s.h + 10f), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(glow.copy(alpha = 0.22f), topLeft = Offset(s.x - 2f, s.y - 6f), size = Size(s.w + 4f, s.h + 14f), cornerRadius = CornerRadius(10f, 10f))
    // slab body
    drawRoundRect(stone, topLeft = Offset(s.x, s.y), size = Size(s.w, s.h), cornerRadius = CornerRadius(8f, 8f))
    // bright top face
    drawRoundRect(bright, topLeft = Offset(s.x, s.y), size = Size(s.w, 10f), cornerRadius = CornerRadius(6f, 6f))
    // rim light around the whole slab + thick top edge
    drawRoundRect(glow.copy(alpha = 0.85f), topLeft = Offset(s.x + 1f, s.y + 1f), size = Size(s.w - 2f, s.h - 2f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(2.6f))
    drawRoundRect(glow, topLeft = Offset(s.x + 2f, s.y), size = Size(s.w - 4f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(glow.copy(alpha = 0.38f), topLeft = Offset(s.x + 2f, s.y - 5f), size = Size(s.w - 4f, 6f), cornerRadius = CornerRadius(3f, 3f))
    drawRect(Color(0x77000000), topLeft = Offset(s.x + 3f, s.y + s.h - 5f), size = Size(s.w - 6f, 5f))
    // seams
    var bx = s.x + 48f
    while (bx < s.x + s.w - 8f) {
        drawLine(bright.copy(alpha = 0.45f), Offset(bx, s.y + 8f), Offset(bx, s.y + s.h - 4f), strokeWidth = 1.5f)
        bx += 48f
    }
    // rune bolts at the ends
    drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = 3.6f, center = Offset(s.x + 12f, s.y + 9f))
    drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = 3.6f, center = Offset(s.x + s.w - 12f, s.y + 9f))
    // reflection glow below
    drawRect(accent.copy(alpha = 0.10f), topLeft = Offset(s.x + 6f, s.y + s.h + 14f), size = Size(s.w - 12f, 16f))
}

private fun DrawScope.drawCheckpoints(e: GameEngine, cache: RenderCache, left: Float, right: Float) {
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
                drawCircle(accent.copy(alpha = 0.26f * flick), radius = 26f, center = Offset(lx, ly))
                drawRect(accent.copy(alpha = 0.16f), topLeft = Offset(lx -2.5f, ly - 110f), size = Size(5f, 100f))
            }
            // pole + base
            drawRoundRect(Color(0xFF172326), topLeft = Offset(cx - 10f, GROUND_Y - 9f), size = Size(20f, 9f), cornerRadius = CornerRadius(3f, 3f))
            drawLine(Color(0xFF1F3034), Offset(cx, GROUND_Y - 4f), Offset(cx, GROUND_Y - 96f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(c(w.stoneTop).copy(alpha = 0.7f), Offset(cx - 1.4f, GROUND_Y - 6f), Offset(cx - 1.4f, GROUND_Y - 94f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            // hanging arm
            drawLine(Color(0xFF1F3034), Offset(cx, GROUND_Y - 94f), Offset(lx, GROUND_Y - 92f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1F3034), Offset(lx, GROUND_Y - 92f), Offset(lx, ly - 14f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            // lantern frame
            val frameCol = if (lit) lerp(accent, Color.White, 0.35f) else Color(0xFF5C7076)
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 12f, ly - 14f), size = Size(24f, 31f), cornerRadius = CornerRadius(8f, 8f))
            drawRoundRect(frameCol.copy(alpha = if (lit) 1f else 0.75f), topLeft = Offset(lx - 12f, ly - 14f), size = Size(24f, 31f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(3f))
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 14f, ly - 18f), size = Size(28f, 6f), cornerRadius = CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 11f, ly + 16f), size = Size(22f, 5f), cornerRadius = CornerRadius(2f, 2f))
            if (lit) {
                drawRoundRect(accent.copy(alpha = 0.45f * flick), topLeft = Offset(lx - 8f, ly - 10f), size = Size(16f, 23f), cornerRadius = CornerRadius(5f, 5f))
                drawCircle(Color(0xFFFFD27A), radius = 6.5f * flick, center = Offset(lx, ly + 1f))
                drawCircle(Color(0xFFFFF6D8), radius = 3.4f * flick, center = Offset(lx, ly + 1f))
                // ground light pool
                drawOval(accent.copy(alpha = 0.25f * flick), topLeft = Offset(cx - 26f, GROUND_Y - 8f), size = Size(52f, 14f))
                if (e.checkpointFxIdx == i && e.checkpointFxT > 0f) {
                    val p = (e.checkpointFxT / 0.9f).coerceIn(0f, 1f)
                    drawCircle(glow.copy(alpha = (1f - p) * 0.8f), radius = 24f + p * 70f, center = Offset(lx, ly), style = Stroke(3.5f * (1f - p * 0.6f)))
                    drawCircle(glow.copy(alpha = (1f - p) * 0.4f), radius = 12f + p * 46f, center = Offset(lx, ly), style = Stroke(2f))
                }
            } else {
                drawCircle(Color(0xFF5A6A6E), radius = 4f, center = Offset(lx, ly + 1f))
                drawCircle(Color(0xFF7E9296), radius = 1.6f, center = Offset(lx, ly + 1f))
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
        drawCircle(accent.copy(alpha = 0.12f + pulse * 0.05f), radius = 92f, center = Offset(ex, baseY - 68f))
        drawOval(glow.copy(alpha = 0.32f + pulse * 0.10f), topLeft = Offset(ex - 66f, baseY - 12f), size = Size(132f, 24f))
        var k = 0
        while (k < 12) {
            val ph = modf(time * 0.9f + k * 0.173f, 1f)
            val r = (1f - ph) * 92f + 8f
            val a = k * 2.399f + time * 1.4f
            drawCircle(glow.copy(alpha = 0.30f + 0.5f * ph), radius = 2.4f + ph * 1.7f, center = Offset(ex + cos(a) * r * 0.62f, baseY - 64f + sin(a) * r * 0.78f))
            k++
        }
    }

    // rounded door frame with a bright halo outline so it never reads as wall
    buildArch(cache.pathA, ex - frameW * 0.5f - 4f, baseY - frameH - 4f, frameW + 8f, baseY + 2f, 18f)
    drawPath(cache.pathA, edgeCol.copy(alpha = 0.55f), style = Stroke(7f))
    buildArch(cache.pathA, ex - frameW * 0.5f, baseY - frameH, frameW, baseY, 16f)
    drawPath(cache.pathA, frameCol)
    drawPath(cache.pathA, edgeCol, style = Stroke(4.5f))
    // jamb shading
    drawRect(Color(0x44000000), topLeft = Offset(ex - frameW * 0.5f + 8f, baseY - frameH + 16f), size = Size(10f, frameH - 26f))
    drawRect(Color(0x44000000), topLeft = Offset(ex + frameW * 0.5f - 18f, baseY - frameH + 16f), size = Size(10f, frameH - 26f))
    // keystone with rune
    drawRoundRect(edgeCol.copy(alpha = if (open) 1f else 0.6f), topLeft = Offset(ex - 13f, baseY - frameH - 8f), size = Size(26f, 18f), cornerRadius = CornerRadius(6f, 6f))
    drawCircle(Color(0xFFFFFFFF).copy(alpha = if (open) 0.8f else 0.25f), radius = 4f, center = Offset(ex, baseY - frameH + 1f))
    // base plinth (rounded)
    drawRoundRect(lerp(stoneTop, Color.White, 0.2f), topLeft = Offset(ex - frameW * 0.5f - 8f, baseY - 10f), size = Size(frameW + 16f, 14f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(edgeCol.copy(alpha = 0.7f), topLeft = Offset(ex - frameW * 0.5f - 8f, baseY - 10f), size = Size(frameW + 16f, 14f), cornerRadius = CornerRadius(7f, 7f), style = Stroke(2f))

    // inner opening (arched and rounded)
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
                    drawArc(
                        Color(0xFFFFFFFF).copy(alpha = 0.30f),
                        startAngle = s * 120f, sweepAngle = 70f, useCenter = false,
                        topLeft = Offset(ex - 32f, baseY - 94f), size = Size(64f, 64f),
                        style = Stroke(3f, cap = StrokeCap.Round)
                    )
                    s++
                }
            }
            rotate(-time * 170f, pivot = Offset(ex, baseY - 62f)) {
                drawArc(
                    Color(0xFFFFFFFF).copy(alpha = 0.24f),
                    startAngle = 0f, sweepAngle = 250f, useCenter = false,
                    topLeft = Offset(ex - 21f, baseY - 84f), size = Size(42f, 42f),
                    style = Stroke(2.5f, cap = StrokeCap.Round)
                )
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
            drawLine(Color(0xFF51666E), Offset(bx - 1.2f, baseY - innerH + 18f), Offset(bx - 1.2f, baseY), strokeWidth = 1.5f)
            bx += 16f
        }
        drawLine(Color(0xFF3A4A50), Offset(ex - 40f, baseY - 96f), Offset(ex + 40f, baseY - 24f), strokeWidth = 5f)
        drawLine(Color(0xFF3A4A50), Offset(ex - 40f, baseY - 24f), Offset(ex + 40f, baseY - 96f), strokeWidth = 5f)
    }

    // keyhole / rune sigil: reads as a door at a glance
    val ky = baseY - 70f
    val keyCol = if (open) Color(0xFFFFF6C8) else Color(0xFFFF5C7A).copy(alpha = 0.95f)
    drawCircle(keyCol.copy(alpha = 0.22f + (if (open) pulse * 0.24f else 0.08f)), radius = 21f, center = Offset(ex, ky))
    drawCircle(keyCol, radius = 7f, center = Offset(ex, ky - 4f))
    drawRoundRect(keyCol, topLeft = Offset(ex - 3f, ky), size = Size(6f, 16f), cornerRadius = CornerRadius(2f, 2f))
    if (open) {
        rotate(time * 60f, pivot = Offset(ex, ky)) {
            drawArc(Color(0xFFFFF6C8).copy(alpha = 0.75f), 0f, 60f, false, topLeft = Offset(ex - 15f, ky - 15f), size = Size(30f, 30f), style = Stroke(2f, cap = StrokeCap.Round))
            drawArc(Color(0xFFFFF6C8).copy(alpha = 0.75f), 180f, 60f, false, topLeft = Offset(ex - 15f, ky - 15f), size = Size(30f, 30f), style = Stroke(2f, cap = StrokeCap.Round))
        }
        // downward chevrons above door
        val bob = sin(time * 4f) * 4f
        val ay = baseY - frameH - 30f + bob
        drawLine(glow, Offset(ex - 12f, ay - 8f), Offset(ex, ay + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(glow, Offset(ex + 12f, ay - 8f), Offset(ex, ay + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(Color(0xCCFFFFFF), Offset(ex - 6f, ay - 6f), Offset(ex, ay), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(Color(0xCCFFFFFF), Offset(ex + 6f, ay - 6f), Offset(ex, ay), strokeWidth = 2f, cap = StrokeCap.Round)
        // goal pulse ring
        val ringP = modf(time * 0.8f, 1f)
        drawCircle(accent.copy(alpha = 0.36f * (1f - ringP)), radius = 44f + ringP * 60f, center = Offset(ex, baseY - 62f), style = Stroke(3.5f))
    } else {
        drawRoundRect(Color(0xFF243136), topLeft = Offset(ex - 16f, ky - 8f), size = Size(32f, 26f), cornerRadius = CornerRadius(6f, 6f))
        drawArc(Color(0xFF243136), 180f, 180f, false, topLeft = Offset(ex - 10f, ky - 22f), size = Size(20f, 26f), style = Stroke(4f))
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
            drawCircle(Color(0xFFFFE08A).copy(alpha = 0.28f), radius = 16f, center = Offset(coin.x, cy))
            drawOval(Color(0xFFB97C14), topLeft = Offset(coin.x - 10.5f * spin, cy - 10.5f), size = Size(21f * spin, 21f))
            drawOval(Color(0xFFFFD54A), topLeft = Offset(coin.x - 8.6f * spin, cy - 8.6f), size = Size(17.2f * spin, 17.2f))
            drawOval(Color(0xFFFFF2B8), topLeft = Offset(coin.x - 4f * spin, cy - 5.6f), size = Size(8f * spin, 8f))
            val gl = abs(sin(e.time * 4f + coin.x * 0.03f))
            if (gl > 0.72f) {
                val g = (gl - 0.72f) / 0.28f
                drawLine(Color(0xCCFFFFFF), Offset(coin.x - 8f * g, cy - 5f), Offset(coin.x + 8f * g, cy - 5f), strokeWidth = 1.6f, cap = StrokeCap.Round)
                drawLine(Color(0xCCFFFFFF), Offset(coin.x, cy - 5f - 8f * g), Offset(coin.x, cy - 5f + 8f * g), strokeWidth = 1.6f, cap = StrokeCap.Round)
            }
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
                p.reset()
                p.moveTo(mx - dir * 16f, s.y + 2f)
                p.lineTo(mx - dir * 4f, s.y - r * 0.28f)
                p.lineTo(mx + dir * 2f, s.y + 2f)
                p.close()
                drawPath(p, Color(0xFFFF7A3C).copy(alpha = 0.8f))
                drawLine(Color(0xFFFF7A3C).copy(alpha = 0.4f), Offset(s.x - dir * r, s.y - r * 0.3f), Offset(s.x - dir * (r + 26f), s.y - r * 0.3f), strokeWidth = 3f, cap = StrokeCap.Round)
            } else {
                val vlen = sqrt(s.vx * s.vx + s.vy * s.vy)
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
                rotate(e.time * 260f, pivot = Offset(s.x, s.y)) {
                    drawArc(Color(0xFFFF7A8A).copy(alpha = 0.9f), 0f, 60f, false, topLeft = Offset(s.x - r - 4f, s.y - r - 4f), size = Size((r + 4f) * 2f, (r + 4f) * 2f), style = Stroke(2f, cap = StrokeCap.Round))
                    drawArc(Color(0xFFFF7A8A).copy(alpha = 0.9f), 180f, 60f, false, topLeft = Offset(s.x - r - 4f, s.y - r - 4f), size = Size((r + 4f) * 2f, (r + 4f) * 2f), style = Stroke(2f, cap = StrokeCap.Round))
                }
            }
        }
        i++
    }
}

private fun DrawScope.drawEnemy(en: Enemy, e: GameEngine, cache: RenderCache) {
    val w = e.world
    val time = e.time
    val x = en.x
    val y = en.y
    val flash = en.flash > 0f
    val ww = en.kind.w
    val hh = en.kind.h
    drawOval(Color(0x55000000), topLeft = Offset(x - ww * 0.55f, y - 7f), size = Size(ww * 1.1f, 12f))
    val aura = if (en.kind.boss) Color(0xFFFF5C7A) else c(w.accent)
    drawCircle(aura.copy(alpha = if (en.kind.boss) 0.10f else 0.08f), radius = max(ww, hh) * 0.85f, center = Offset(x, y - hh * 0.5f))
    // boss entrance roar pulse
    if (e.boss === en && e.bossIntroT > 0f) {
        val p = 1f - e.bossIntroT
        drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.5f * (1f - p)), radius = hh * (0.7f + p * 0.9f), center = Offset(x, y - hh * 0.5f), style = Stroke(4f * (1f - p * 0.5f)))
    }
    when (en.kind) {
        EnemyKind.SLIME -> enemySlime(en, x, y, flash, w, time)
        EnemyKind.BONE -> enemyBone(en, x, y, flash, w, time)
        EnemyKind.WRAITH -> enemyWraith(en, x, y, flash, w, time, cache)
        EnemyKind.WARDEN -> enemyWarden(en, x, y, flash, w, time)
        EnemyKind.HOUND -> enemyHound(en, x, y, flash, w, time)
        EnemyKind.COLOSSUS -> enemyColossus(en, x, y, flash, w, time, e)
    }
    if (!en.kind.boss && en.hp < en.maxHp) {
        val bw = 44f
        drawRect(Color(0xCC0A1418), topLeft = Offset(x - bw * 0.5f - 1f, y - hh - 15f), size = Size(bw + 2f, 7f))
        drawRect(Color(0xFFFF5C7A), topLeft = Offset(x - bw * 0.5f, y - hh - 14f), size = Size(bw * (en.hp / en.maxHp).coerceIn(0f, 1f), 5f))
        drawRect(Color(0xFFFFB84D).copy(alpha = 0.6f), topLeft = Offset(x - bw * 0.5f, y - hh - 14f), size = Size(bw * (en.hp / en.maxHp).coerceIn(0f, 1f), 2f))
    }
}

private fun DrawScope.enemySlime(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val sq = sin(en.walkT * 9f + en.index) * 2.2f
    val air = if (!en.onGround) 2f else 0f
    val body = if (flash) Color.White else c(w.stoneTop).copy(alpha = 0.97f)
    val hi = if (flash) Color.White else c(w.accent)
    // rim
    drawOval(hi.copy(alpha = 0.85f), topLeft = Offset(x - 21f, y - 31f - sq - air), size = Size(42f, 32f + sq + air))
    drawOval(body, topLeft = Offset(x - 18f, y - 28f - sq - air), size = Size(36f, 28f + sq + air))
    drawOval(hi.copy(alpha = 0.45f), topLeft = Offset(x - 14f, y - 25f - sq - air), size = Size(28f, 16f))
    drawOval(Color(0x55FFFFFF), topLeft = Offset(x - 11f, y - 24f - sq - air), size = Size(10f, 5f))
    // glowing eyes
    val ex1 = x - 6f + en.dir * 2f
    val ex2 = x + 7f + en.dir * 2f
    val ey = y - 16f - sq * 0.5f - air
    drawCircle(Color(0x66FFF7C0), radius = 5.4f, center = Offset(ex1, ey))
    drawCircle(Color(0x66FFF7C0), radius = 5.4f, center = Offset(ex2, ey))
    drawCircle(Color(0xFFFFF7C0), radius = 3.6f, center = Offset(ex1, ey))
    drawCircle(Color(0xFFFFF7C0), radius = 3.6f, center = Offset(ex2, ey))
    drawCircle(Color(0xFF0A1416), radius = 1.7f, center = Offset(ex1 + en.dir, ey))
    drawCircle(Color(0xFF0A1416), radius = 1.7f, center = Offset(ex2 + en.dir, ey))
}

private fun DrawScope.enemyBone(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val bone = if (flash) Color.White else Color(0xFFE9F2F4)
    val boneDark = if (flash) Color.White else Color(0xFF9FB0B4)
    val acc = c(w.accent)
    val bob = sin(en.walkT * 8f + en.index) * 1.6f
    val st = sin(en.walkT * 8f + en.index) * 4f
    val by = y + bob
    // rim silhouette
    drawRoundRect(acc.copy(alpha = 0.55f), topLeft = Offset(x - 13f, by - 39f), size = Size(26f, 20f), cornerRadius = CornerRadius(9f, 9f))
    // skull
    drawRoundRect(bone, topLeft = Offset(x - 10f, by - 36f), size = Size(20f, 16f), cornerRadius = CornerRadius(7f, 7f))
    // eye sockets glowing
    drawCircle(Color(0xFFFF7A3C).copy(alpha = 0.45f), radius = 4.2f, center = Offset(x - 4f + en.dir, by - 29f))
    drawCircle(Color(0xFFFF7A3C).copy(alpha = 0.45f), radius = 4.2f, center = Offset(x + 4f + en.dir, by - 29f))
    drawCircle(Color(0xFF101A1D), radius = 2.8f, center = Offset(x - 4f + en.dir, by - 29f))
    drawCircle(Color(0xFF101A1D), radius = 2.8f, center = Offset(x + 4f + en.dir, by - 29f))
    drawCircle(Color(0xFFFFD27A), radius = 1.5f, center = Offset(x - 4f + en.dir * 1.4f, by - 29f))
    drawCircle(Color(0xFFFFD27A), radius = 1.5f, center = Offset(x + 4f + en.dir * 1.4f, by - 29f))
    // spine + ribs
    drawLine(bone, Offset(x, by - 20f), Offset(x, by - 8f), strokeWidth = 4f)
    var i = 0
    while (i < 3) {
        val ry = by - 18f + i * 4.5f
        drawLine(bone, Offset(x - 8f, ry), Offset(x + 8f, ry), strokeWidth = 2.4f)
        i++
    }
    // swinging legs
    drawLine(bone, Offset(x - 6f, by - 6f), Offset(x - 7f + st, y), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(bone, Offset(x + 6f, by - 6f), Offset(x + 7f - st, y), strokeWidth = 3f, cap = StrokeCap.Round)
    // bone blade swinging
    val sw = sin(en.walkT * 8f + en.index) * 6f
    drawLine(boneDark, Offset(x + en.dir * 9f, by - 14f), Offset(x + en.dir * 2f, by - 30f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(bone, Offset(x + en.dir * 12f, by - 18f), Offset(x + en.dir * (22f + sw * 0.3f), by - 34f), strokeWidth = 2.6f, cap = StrokeCap.Round)
}

private fun DrawScope.enemyWraith(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float, cache: RenderCache) {
    val bob = sin(time * 3f + en.index) * 3f
    val cy = y - 8f + bob
    val tele = en.shootCd < 0.55f
    val acc = c(w.accent)
    val body = cache.pathA
    body.reset()
    body.moveTo(x - 15f, cy)
    body.quadraticTo(x - 18f, cy - 30f, x, cy - 36f)
    body.quadraticTo(x + 18f, cy - 30f, x + 15f, cy)
    var i = 0
    while (i < 4) {
        val tx = x + 15f - i * 10f
        body.quadraticTo(tx - 5f, cy + 10f + sin(time * 6f + i + en.index) * 3f, tx - 10f, cy)
        i++
    }
    body.close()
    // rim outline
    drawPath(body, if (flash) Color.White else acc.copy(alpha = 0.85f), style = Stroke(5f))
    // fill
    drawPath(body, if (flash) Color.White else acc.copy(alpha = 0.55f))
    drawPath(body, c(w.bg1).copy(alpha = 0.55f), style = Stroke(2f))
    // hood
    drawCircle(Color(0xFF0A1416), radius = 9f, center = Offset(x, cy - 24f))
    // eyes
    val eye = if (tele) Color(0xFFFFE27A) else Color(0xFFB8FFF2)
    drawCircle(eye.copy(alpha = 0.4f), radius = 5f, center = Offset(x - 3.5f, cy - 24f))
    drawCircle(eye.copy(alpha = 0.4f), radius = 5f, center = Offset(x + 3.5f, cy - 24f))
    drawCircle(eye, radius = 2.8f, center = Offset(x - 3.5f, cy - 24f))
    drawCircle(eye, radius = 2.8f, center = Offset(x + 3.5f, cy - 24f))
    // attack telegraph: charge orb + expanding warning ring
    if (tele) {
        val p = 1f - (en.shootCd / 0.55f).coerceIn(0f, 1f)
        drawCircle(eye.copy(alpha = 0.35f + 0.35f * p), radius = 6f + p * 12f, center = Offset(x, cy - 10f))
        drawCircle(eye.copy(alpha = 0.7f * (1f - p * 0.5f)), radius = 18f + p * 16f, center = Offset(x, cy - 16f), style = Stroke(2.5f))
        drawCircle(Color(0xFFFFFFFF), radius = 2.4f + p * 2f, center = Offset(x, cy - 10f))
    }
}

private fun DrawScope.enemyWarden(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val steel = if (flash) Color.White else Color(0xFF3A4A52)
    val steelHi = if (flash) Color.White else Color(0xFF7A949C)
    val acc = c(w.accent)
    val tele = en.state == 1
    val charge = en.state == 2
    val tp = if (tele) (1f - (en.timer / 0.55f).coerceIn(0f, 1f)) else 0f
    val bob = if (en.state == 0) sin(en.walkT * 6f + en.index) * 1.8f else 0f
    val by = y + bob
    val st = if (en.state == 0) sin(en.walkT * 8f) * 3.5f else 0f
    // rim silhouette
    drawRoundRect(acc.copy(alpha = if (tele) 0.85f else 0.5f), topLeft = Offset(x - 33f, by - 79f), size = Size(66f, 60f), cornerRadius = CornerRadius(13f, 13f))
    // legs
    drawRoundRect(steel, topLeft = Offset(x - 24f + st, by - 26f), size = Size(18f, 26f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(steel, topLeft = Offset(x + 6f - st, by - 26f), size = Size(18f, 26f), cornerRadius = CornerRadius(4f, 4f))
    // torso
    drawRoundRect(steel, topLeft = Offset(x - 30f, by - 76f), size = Size(60f, 54f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(steelHi.copy(alpha = 0.7f), topLeft = Offset(x - 24f, by - 72f), size = Size(48f, 12f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(acc.copy(alpha = 0.5f), topLeft = Offset(x - 16f, by - 50f), size = Size(32f, 7f), cornerRadius = CornerRadius(3f, 3f))
    // head
    drawRoundRect(steel, topLeft = Offset(x - 17f, by - 96f), size = Size(34f, 26f), cornerRadius = CornerRadius(9f, 9f))
    // visor eyes (warning white-hot during telegraph)
    val eyeCol = when {
        tele -> Color(0xFFFFE27A)
        en.vuln > 0f -> Color(0xFFFFE27A)
        else -> Color(0xFFFF5C7A)
    }
    drawRoundRect(eyeCol.copy(alpha = 0.4f), topLeft = Offset(x - 14f + en.dir * 2f, by - 89f), size = Size(28f, 10f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(eyeCol, topLeft = Offset(x - 11f + en.dir * 2f, by - 86f), size = Size(22f, 4f), cornerRadius = CornerRadius(2f, 2f))
    // shield arm (raised when charging / telegraph)
    val armLift = if (tele) -12f * tp else if (charge) -8f else 0f
    drawRoundRect(steelHi, topLeft = Offset(x + en.dir * 34f - 12f, by - 70f + armLift), size = Size(22f, 48f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(acc.copy(alpha = 0.65f), topLeft = Offset(x + en.dir * 34f - 7f, by - 58f + armLift), size = Size(12f, 24f), cornerRadius = CornerRadius(4f, 4f))
    // hammer arm
    val swing = if (tele) -18f * tp else 0f
    drawLine(steelHi, Offset(x - en.dir * 26f, by - 56f), Offset(x - en.dir * (46f + swing * 0.4f), by - 30f + swing * 0.4f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(Color(0xFFB8C6CC), Offset(x - en.dir * (46f + swing * 0.4f), by - 30f + swing * 0.4f), Offset(x - en.dir * 58f, by - 6f + swing * 0.3f), strokeWidth = 6f, cap = StrokeCap.Round)
    // slam telegraph warning: ground shock lanes + body flash
    if (tele) {
        val fl = 0.55f + 0.45f * sin(time * 24f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.20f * fl), radius = 66f, center = Offset(x, by - 44f))
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.28f), radius = 58f, center = Offset(x, by - 44f), style = Stroke(2.5f))
        drawOval(Color(0xFFFF7A3C).copy(alpha = 0.5f * fl), topLeft = Offset(x - 150f, GROUND_Y - 8f), size = Size(110f, 12f))
        drawOval(Color(0xFFFF7A3C).copy(alpha = 0.5f * fl), topLeft = Offset(x + 40f, GROUND_Y - 8f), size = Size(110f, 12f))
        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.5f), radius = 6f + tp * 6f, center = Offset(x, by - 92f))
    }
    // exposed core
    if (en.vuln > 0f) {
        val pulse = 0.6f + 0.4f * sin(time * 16f)
        drawCircle(Color(0x88FFE27A), radius = 20f + pulse * 6f, center = Offset(x, by - 52f))
        drawCircle(Color(0xFFFFE27A), radius = 9f, center = Offset(x, by - 52f))
        drawCircle(Color(0xFFFFFFFF), radius = 4f, center = Offset(x, by - 52f))
    }
}

private fun DrawScope.enemyHound(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val body = if (flash) Color.White else Color(0xFF342B44)
    val hi = if (flash) Color.White else c(w.accent)
    val tele = en.state == 1
    val leap = en.state == 2
    val bob = if (leap) 0f else sin(en.walkT * 14f + en.index) * 2f
    val crouch = if (tele) 4f else 0f
    val by = y + bob
    val st = if (leap) 5f else sin(en.walkT * 16f) * 5f
    // rim
    drawRoundRect(hi.copy(alpha = if (tele) 0.85f else 0.5f), topLeft = Offset(x - 45f, by - 45f + crouch), size = Size(84f, 34f), cornerRadius = CornerRadius(16f, 16f))
    // body
    drawRoundRect(body, topLeft = Offset(x - 42f, by - 42f + crouch), size = Size(78f, 30f), cornerRadius = CornerRadius(14f, 14f))
    // legs gallop
    drawLine(body, Offset(x - 30f + st, by - 14f + crouch), Offset(x - 34f + st * 1.4f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x - 8f - st, by - 14f + crouch), Offset(x - 6f - st * 1.4f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + 14f + st, by - 14f + crouch), Offset(x + 12f + st * 1.4f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + 32f - st, by - 14f + crouch), Offset(x + 36f - st * 1.4f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    // glowing spine spikes
    var i = 0
    while (i < 4) {
        val sxp = x - 26f + i * 14f
        val p = cacheSpike(i)
        p.reset()
        p.moveTo(sxp - 5f, by - 42f + crouch)
        p.lineTo(sxp, by - 54f - (i % 2) * 4f + crouch)
        p.lineTo(sxp + 5f, by - 42f + crouch)
        p.close()
        drawPath(p, hi.copy(alpha = 0.9f))
        i++
    }
    // twin heads
    var side = -1
    while (side <= 1) {
        val hx = x + side * 34f + en.dir * 6f
        val hy = by - 44f + crouch
        drawOval(hi.copy(alpha = if (tele) 0.9f else 0.5f), topLeft = Offset(hx - 18f, hy - 15f), size = Size(36f, 26f))
        drawRoundRect(body, topLeft = Offset(hx - 15f, hy - 12f), size = Size(30f, 22f), cornerRadius = CornerRadius(9f, 9f))
        drawRoundRect(body, topLeft = Offset(hx + (if (side > 0) 8f else -22f) + en.dir * 6f, hy - 4f), size = Size(16f, 10f), cornerRadius = CornerRadius(4f, 4f))
        val eyeGlow = if (tele) 0xFFFFE27A else 0xFFFF7A3C
        drawCircle(Color(eyeGlow).copy(alpha = 0.4f), radius = 4.4f, center = Offset(hx - 4f + en.dir * 6f, hy - 4f))
        drawCircle(Color(eyeGlow).copy(alpha = 0.4f), radius = 4.4f, center = Offset(hx + 6f + en.dir * 6f, hy - 4f))
        drawCircle(Color(eyeGlow), radius = 2.8f, center = Offset(hx - 4f + en.dir * 6f, hy - 4f))
        drawCircle(Color(eyeGlow), radius = 2.8f, center = Offset(hx + 6f + en.dir * 6f, hy - 4f))
        side += 2
    }
    // tail
    drawLine(hi.copy(alpha = 0.8f), Offset(x - 42f, by - 32f + crouch), Offset(x - 56f, by - 46f + sin(time * 7f) * 4f + crouch), strokeWidth = 4f, cap = StrokeCap.Round)
    // leap / pounce telegraph
    if (tele) {
        val fl = 0.55f + 0.45f * sin(time * 26f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.22f * fl), radius = 54f, center = Offset(x, by - 34f))
        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.6f), radius = 58f, center = Offset(x, by - 34f), style = Stroke(2.5f))
        val dir = if (en.dir >= 0) 1f else -1f
        drawLine(Color(0xFFFF7A3C).copy(alpha = 0.55f * fl), Offset(x + dir * 30f, GROUND_Y - 6f), Offset(x + dir * 110f, GROUND_Y - 6f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
    if (leap) {
        drawLine(Color(0xFFFFB84D).copy(alpha = 0.4f), Offset(x - 40f, by - 24f), Offset(x - 70f, by - 24f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
}

private fun cacheSpike(i: Int): Path {
    // rotate through four shared scratch paths (avoids per-frame allocation)
    return when (i % 4) {
        0 -> spikePathA
        1 -> spikePathB
        2 -> spikePathC
        else -> spikePathD
    }
}

private val spikePathA = Path()
private val spikePathB = Path()
private val spikePathC = Path()
private val spikePathD = Path()

private fun DrawScope.enemyColossus(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float, e: GameEngine) {
    val enraged = en.phase == 1
    val stone = if (flash) Color.White else c(w.stone)
    val stoneHi = if (flash) Color.White else c(w.stoneTop)
    val acc = if (enraged) Color(0xFFFF5C7A) else c(w.accent)
    val teleSlam = en.state == 1
    val teleShot = en.state == 3
    val tele = teleSlam || teleShot
    val tp = when {
        teleSlam -> 1f - (en.timer / 0.5f).coerceIn(0f, 1f)
        teleShot -> 1f - (en.timer / 0.45f).coerceIn(0f, 1f)
        else -> 0f
    }
    val bob = sin(en.walkT * 3f + en.index) * 2.4f
    val by = y + bob
    val st = if (en.state == 0) sin(en.walkT * 5f) * 3f else 0f
    // rim silhouette
    drawRoundRect(acc.copy(alpha = if (tele) 0.85f else 0.55f), topLeft = Offset(x - 51f, by - 113f), size = Size(102f, 78f), cornerRadius = CornerRadius(18f, 18f))
    // legs
    drawRoundRect(stone, topLeft = Offset(x - 44f + st, by - 46f), size = Size(34f, 46f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(stone, topLeft = Offset(x + 10f - st, by - 46f), size = Size(34f, 46f), cornerRadius = CornerRadius(8f, 8f))
    // arms (raise for slam windup)
    val lift = if (teleSlam) -26f * tp else 0f
    drawRoundRect(stoneHi, topLeft = Offset(x - 68f, by - 102f + lift), size = Size(26f, 66f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(stoneHi, topLeft = Offset(x + 42f, by - 102f + lift), size = Size(26f, 66f), cornerRadius = CornerRadius(10f, 10f))
    drawLine(stoneHi.copy(alpha = 0.6f), Offset(x - 66f, by - 96f + lift), Offset(x - 44f, by - 96f + lift), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(stoneHi.copy(alpha = 0.6f), Offset(x + 44f, by - 96f + lift), Offset(x + 66f, by - 96f + lift), strokeWidth = 4f, cap = StrokeCap.Round)
    // torso
    drawRoundRect(stone, topLeft = Offset(x - 48f, by - 110f), size = Size(96f, 74f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(stoneHi.copy(alpha = 0.55f), topLeft = Offset(x - 40f, by - 104f), size = Size(80f, 14f), cornerRadius = CornerRadius(6f, 6f))
    // head
    drawRoundRect(stoneHi, topLeft = Offset(x - 15f, by - 134f), size = Size(30f, 24f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(acc.copy(alpha = 0.45f), topLeft = Offset(x - 12f + en.dir * 2f, by - 128f), size = Size(24f, 8f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(acc, topLeft = Offset(x - 9f + en.dir * 2f, by - 124f), size = Size(18f, 4f), cornerRadius = CornerRadius(2f, 2f))
    // cracks
    drawLine(acc.copy(alpha = 0.8f), Offset(x - 30f, by - 84f), Offset(x - 16f, by - 66f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(acc.copy(alpha = 0.8f), Offset(x + 26f, by - 90f), Offset(x + 12f, by - 70f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(acc.copy(alpha = 0.8f), Offset(x - 20f, by - 56f), Offset(x - 4f, by - 40f), strokeWidth = 3f, cap = StrokeCap.Round)
    // chest core
    val pulse = 0.55f + 0.45f * sin(time * 4f)
    val coreCol = if (en.vuln > 0f) Color(0xFFFFE27A) else acc
    val coreR = if (en.vuln > 0f) 20f + pulse * 6f else 12f + pulse * 2f
    drawCircle(coreCol.copy(alpha = if (en.vuln > 0f) 0.5f else 0.28f), radius = coreR + 11f, center = Offset(x, by - 74f))
    drawCircle(coreCol, radius = coreR * 0.62f, center = Offset(x, by - 74f))
    drawCircle(Color(0xFFFFF6D8), radius = coreR * 0.26f, center = Offset(x, by - 74f))
    if (en.vuln > 0f) {
        drawArc(Color(0xFFFFE27A), startAngle = 0f, sweepAngle = 360f * pulse, useCenter = false, topLeft = Offset(x - 26f, by - 100f), size = Size(52f, 52f), style = Stroke(3f))
        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.35f), radius = 26f + pulse * 8f, center = Offset(x, by - 74f), style = Stroke(2.5f))
    }
    // telegraphs
    if (teleSlam) {
        val fl = 0.55f + 0.45f * sin(time * 24f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.20f * fl), radius = 84f, center = Offset(x, by - 60f))
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.32f), radius = 76f, center = Offset(x, by - 60f), style = Stroke(3f))
        drawOval(Color(0xFFFF7A3C).copy(alpha = 0.45f * fl), topLeft = Offset(x - 190f, GROUND_Y - 9f), size = Size(140f, 14f))
        drawOval(Color(0xFFFF7A3C).copy(alpha = 0.45f * fl), topLeft = Offset(x + 50f, GROUND_Y - 9f), size = Size(140f, 14f))
    }
    if (teleShot) {
        val fl = 0.55f + 0.45f * sin(time * 26f)
        drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.35f), radius = 10f + tp * 18f, center = Offset(x, by - 74f))
        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.45f * fl), radius = 30f + tp * 10f, center = Offset(x, by - 74f), style = Stroke(2.5f))
        drawCircle(Color(0xFF3A4A52).copy(alpha = 0.38f), radius = 30f, center = Offset(x, by - 46f))
    }
    // enrage phase burst
    if (e.boss === en && e.bossPhaseT > 0f) {
        val p = 1f - e.bossPhaseT
        drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.55f * (1f - p)), radius = 70f + p * 110f, center = Offset(x, by - 68f), style = Stroke(6f * (1f - p * 0.5f)))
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
        var k = 0
        val t = cp.maxLife - cp.life
        while (k < 5) {
            val fx = cp.x + sin(k * 2.1f + cp.x * 0.01f) * ww * 0.6f
            val fy = cp.y - hh * (0.3f + k * 0.14f) - t * 70f * (0.5f + (k % 2) * 0.4f)
            drawCircle(col.copy(alpha = alpha), radius = 2.2f + (k % 2) * 1.3f, center = Offset(fx, fy))
            k++
        }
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
        val sz = if (f.crit) 24f + (1f - a) * 6f else 17f
        drawStr(f.text, f.x + 1.5f, f.y + 1.5f, sz, Color(0xCC000000).copy(alpha = a * 0.85f), 1, true)
        drawStr(f.text, f.x, f.y, sz, c(f.color).copy(alpha = a), 1, true)
        i++
    }
}

private fun DrawScope.drawCoinFlies(e: GameEngine, camX: Float) {
    var i = 0
    while (i < e.coinFlies.size) {
        val f = e.coinFlies[i]
        val p = (f.age / 0.5f).coerceIn(0f, 1f)
        val sx0 = f.x - camX
        val sy0 = f.y
        val ex = 28f
        val ey = 80f
        val cx = (sx0 + ex) * 0.5f + (sx0 - ex) * 0.08f
        val cy = min(sy0, ey) - 90f
        val q = 1f - p
        val x = q * q * sx0 + 2f * q * p * cx + p * p * ex
        val y = q * q * sy0 + 2f * q * p * cy + p * p * ey
        val size = 7f * (1f - p * 0.4f)
        val spin = abs(cos(f.age * 26f)).coerceAtLeast(0.2f)
        drawCircle(Color(0xFFFFD54A).copy(alpha = 0.35f), radius = size * 1.8f, center = Offset(x, y))
        drawOval(Color(0xFFB97C14), topLeft = Offset(x - size * spin, y - size), size = Size(size * 2f * spin, size * 2f))
        drawOval(Color(0xFFFFD54A), topLeft = Offset(x - size * 0.82f * spin, y - size * 0.82f), size = Size(size * 1.64f * spin, size * 1.64f))
        drawOval(Color(0xFFFFF2B8), topLeft = Offset(x - size * 0.34f * spin, y - size * 0.5f), size = Size(size * 0.68f * spin, size * 0.68f))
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
    // hero glow halo: brightest thing on screen
    drawCircle(heroCol.copy(alpha = 0.13f), radius = 46f, center = Offset(e.px, e.py - 24f))
    drawCircle(heroCol.copy(alpha = 0.10f), radius = 30f, center = Offset(e.px, e.py - 24f))
    if (abs(e.pvx) > 200f) {
        val dir = if (e.pvx > 0f) -1f else 1f
        drawOval(heroCol.copy(alpha = 0.12f), topLeft = Offset(e.px - 26f + dir * 18f, e.py - 34f), size = Size(20f, 34f))
    }
    drawHeroScaled(ch, e.px, e.py, e.facing, e.walkAnim, e.pOnGround, 1.14f, sx, sy, e.pFlash)

    val sw = Content.sword(e.equipped()?.id ?: "ashen")
    val swordCol = c(sw.color)
    val cy = e.py - 28f
    if (e.atkTimer > 0f && e.swingAge < 1f) {
        val u = e.swingAge.coerceIn(0f, 1f)
        val a0 = -128f
        val a1 = 52f
        val reach = (62f * ch.reachMul + sw.world * 3f) * 1.05f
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
        drawCircle(Color(0xFFF2E9C9), radius = 3.5f, center = Offset(hx, hy))
    } else {
        val sway = sin(e.walkAnim) * 2f
        val hx = e.px + e.facing * 16f
        val hy = e.py - 26f + sway * 0.4f
        drawLine(swordCol.copy(alpha = 0.30f), Offset(hx, hy), Offset(hx + e.facing * 16f, hy - 20f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(swordCol, Offset(hx, hy), Offset(hx + e.facing * 16f, hy - 20f), strokeWidth = 3.6f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFFFFF).copy(alpha = 0.8f), Offset(hx + e.facing * 10f, hy - 13f), Offset(hx + e.facing * 16f, hy - 20f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFF2E9C9), radius = 2.8f, center = Offset(hx, hy))
    }
}

fun DrawScope.drawHero(c: CharSpec, x: Float, y: Float, facing: Int, walk: Float, onGround: Boolean) {
    drawHeroScaled(c, x, y, facing, walk, onGround, 1f)
}

fun DrawScope.drawHeroScaled(
    c: CharSpec, x: Float, y: Float, facing: Int, walk: Float, onGround: Boolean,
    scaleMul: Float, squashX: Float = 1f, squashY: Float = 1f, hitFlash: Float = 0f
) {
    val bob = (if (onGround) sin(walk) * 2.2f else -1.6f) * scaleMul
    drawOval(Color(0x55000000), topLeft = Offset(x - 19f * scaleMul, y - 7f * scaleMul), size = Size(38f * scaleMul, 12f * scaleMul))
    val oy = y - 22f * scaleMul * squashY + bob
    val rim = lerp(c(c.c1), Color.White, 0.55f)
    // rim light pass (slightly larger silhouette behind the body)
    withTransform({
        translate(x, oy)
        scale(scaleMul * facing * squashX * 1.16f, scaleMul * squashY * 1.16f, pivot = Offset.Zero)
    }) {
        val rimCol = if (hitFlash > 0.4f) Color.White else rim
        drawHeroShape(c.id, rimCol, rimCol, walk)
    }
    // main pass
    withTransform({
        translate(x, oy)
        scale(scaleMul * facing * squashX, scaleMul * squashY, pivot = Offset.Zero)
    }) {
        drawHeroShape(c.id, c(c.c1), c(c.c2), walk)
        if (hitFlash > 0f) {
            drawHeroShape(c.id, Color.White.copy(alpha = hitFlash * 0.55f), Color.White.copy(alpha = hitFlash * 0.55f), walk)
        }
    }
}

private fun DrawScope.drawHeroShape(id: String, c1: Color, c2: Color, walk: Float) {
    when (id) {
        "slime" -> heroSlime(c1, c2, walk)
        "shadow" -> heroShadow(c1, c2, walk)
        "stone" -> heroStone(c1, c2, walk)
        "ranger" -> heroRanger(c1, c2, walk)
        "flame" -> heroFlame(c1, c2, walk)
        "wind" -> heroWind(c1, c2, walk)
        else -> heroVamp(c1, c2, walk)
    }
}

private fun DrawScope.heroSlime(c1: Color, c2: Color, walk: Float) {
    val hop = sin(walk * 2f) * 2.2f
    val st = sin(walk) * 3.5f
    drawOval(c2, topLeft = Offset(-13f + st, 14f), size = Size(9f, 7f))
    drawOval(c2, topLeft = Offset(4f - st, 14f), size = Size(9f, 7f))
    drawOval(c2, topLeft = Offset(-19f, -11f + hop), size = Size(38f, 30f - hop))
    drawOval(c1, topLeft = Offset(-16.5f, -12.5f + hop), size = Size(33f, 25f - hop))
    drawOval(Color(0x66FFFFFF), topLeft = Offset(-11f, -8f + hop), size = Size(10f, 5f))
    drawCircle(Color.White, radius = 4.6f, center = Offset(2f, -1f + hop))
    drawCircle(Color.White, radius = 4.6f, center = Offset(12f, -1f + hop))
    drawCircle(c2, radius = 2.3f, center = Offset(3.6f, -1f + hop))
    drawCircle(c2, radius = 2.3f, center = Offset(13.6f, -1f + hop))
}

private fun DrawScope.heroShadow(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 4f
    drawRoundRect(c2, topLeft = Offset(-8f + st, 10f), size = Size(6f, 14f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(2f - st, 10f), size = Size(6f, 14f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(-14f, -10f), size = Size(28f, 32f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(c1.copy(alpha = 0.55f), topLeft = Offset(-9f, -6f), size = Size(18f, 20f), cornerRadius = CornerRadius(7f, 7f))
    withTransform({ rotate(-24f + st * 2f, pivot = Offset(-10f, -4f)) }) {
        drawRoundRect(c1.copy(alpha = 0.85f), topLeft = Offset(-24f, -4f), size = Size(14f, 26f), cornerRadius = CornerRadius(6f, 6f))
    }
    drawLine(c1, Offset(-6f, -8f), Offset(-19f, -2f + sin(walk * 1.6f) * 2f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF0B0A18), radius = 8.5f, center = Offset(0f, -15f))
    drawRoundRect(c1, topLeft = Offset(1.5f, -18f), size = Size(6f, 3f), cornerRadius = CornerRadius(2f, 2f))
    drawLine(c2, Offset(-8f, 6f), Offset(8f, 6f), strokeWidth = 2.5f)
}

private fun DrawScope.heroStone(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 3.5f
    drawRoundRect(c2, topLeft = Offset(-13f + st, 4f), size = Size(11f, 19f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2, topLeft = Offset(2f - st, 4f), size = Size(11f, 19f), cornerRadius = CornerRadius(4f, 4f))
    withTransform({ rotate(st * 2.5f, pivot = Offset(-15f, -6f)) }) {
        drawRoundRect(c2, topLeft = Offset(-24f, -8f), size = Size(9f, 24f), cornerRadius = CornerRadius(4f, 4f))
    }
    withTransform({ rotate(-st * 2.5f, pivot = Offset(15f, -6f)) }) {
        drawRoundRect(c2, topLeft = Offset(15f, -8f), size = Size(9f, 24f), cornerRadius = CornerRadius(4f, 4f))
    }
    drawRoundRect(c2, topLeft = Offset(-15f, -14f), size = Size(30f, 22f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(c1.copy(alpha = 0.6f), topLeft = Offset(-11f, -12f), size = Size(22f, 8f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(-8f, -26f), size = Size(16f, 13f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c1, topLeft = Offset(-1f, -21f), size = Size(7f, 3f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawLine(c1.copy(alpha = 0.8f), Offset(-8f, -4f), Offset(-2f, 3f), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(c1.copy(alpha = 0.8f), Offset(5f, -8f), Offset(10f, 0f), strokeWidth = 2f, cap = StrokeCap.Round)
}

private fun DrawScope.heroRanger(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 4f
    drawRoundRect(c2, topLeft = Offset(-9f + st, 10f), size = Size(6f, 13f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(3f - st, 10f), size = Size(6f, 13f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(-10f, -14f), size = Size(20f, 28f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(c1.copy(alpha = 0.55f), topLeft = Offset(-7f, -10f), size = Size(14f, 12f), cornerRadius = CornerRadius(5f, 5f))
    withTransform({ rotate(18f + st * 2f, pivot = Offset(-8f, -8f)) }) {
        drawRoundRect(c1.copy(alpha = 0.75f), topLeft = Offset(-16f, -12f), size = Size(9f, 26f), cornerRadius = CornerRadius(4f, 4f))
    }
    drawCircle(c2, radius = 8f, center = Offset(0f, -17f))
    drawRoundRect(c1, topLeft = Offset(1.5f, -19.5f), size = Size(5.5f, 3f), cornerRadius = CornerRadius(2f, 2f))
    drawArc(c1, 100f, 160f, false, topLeft = Offset(-23f, -22f), size = Size(22f, 42f), style = Stroke(3.2f, cap = StrokeCap.Round))
    drawLine(Color(0xFFE8E2C8), Offset(-18f, -18f), Offset(-18f, 18f), strokeWidth = 1.2f)
    drawLine(c2, Offset(-12f, -8f), Offset(-17f, -23f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(c1, Offset(-17f, -23f), Offset(-18f, -28f), strokeWidth = 2f)
    drawLine(c1, Offset(-15f, -22f), Offset(-15f, -27f), strokeWidth = 2f)
}

private fun DrawScope.heroFlame(c1: Color, c2: Color, walk: Float) {
    val sway = sin(walk) * 3f
    drawRoundRect(c2, topLeft = Offset(-13f, -12f), size = Size(26f, 32f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(c1.copy(alpha = 0.5f), topLeft = Offset(-9f, -8f), size = Size(18f, 16f), cornerRadius = CornerRadius(6f, 6f))
    drawOval(c2, topLeft = Offset(-16f + sway, 16f), size = Size(12f, 7f))
    drawOval(c2, topLeft = Offset(2f - sway, 16f), size = Size(12f, 7f))
    drawCircle(c2, radius = 7.5f, center = Offset(0f, -18f))
    drawRoundRect(c1, topLeft = Offset(1.5f, -21f), size = Size(5f, 2.8f), cornerRadius = CornerRadius(2f, 2f))
    drawCircle(c1.copy(alpha = 0.9f), radius = 4.5f, center = Offset(-2f + sway * 0.4f, -26f))
    val oy = -6f + sin(walk * 2f) * 3f
    drawCircle(c1.copy(alpha = 0.30f), radius = 13f, center = Offset(15f, oy))
    drawCircle(c1, radius = 6.5f, center = Offset(15f, oy))
    drawCircle(Color(0xFFFFF0C8), radius = 3f, center = Offset(15f, oy))
    drawLine(c2, Offset(10f, 4f), Offset(14f, oy + 5f), strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.heroWind(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 4f
    drawRoundRect(c2, topLeft = Offset(-9f + st, 10f), size = Size(6f, 13f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(3f - st, 10f), size = Size(6f, 13f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(-9f, -13f), size = Size(18f, 29f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(c1.copy(alpha = 0.5f), topLeft = Offset(-6f, -9f), size = Size(12f, 12f), cornerRadius = CornerRadius(4f, 4f))
    drawCircle(c2, radius = 8f, center = Offset(0f, -17f))
    drawRoundRect(c1, topLeft = Offset(1.5f, -19.5f), size = Size(5.5f, 3f), cornerRadius = CornerRadius(2f, 2f))
    val wv = sin(walk * 2f) * 4f
    drawArc(c1.copy(alpha = 0.9f), -40f + wv, 130f, false, topLeft = Offset(-26f, -14f), size = Size(22f, 30f), style = Stroke(3f, cap = StrokeCap.Round))
    drawArc(c1.copy(alpha = 0.9f), 90f - wv, 130f, false, topLeft = Offset(4f, -14f), size = Size(22f, 30f), style = Stroke(3f, cap = StrokeCap.Round))
    drawLine(c1.copy(alpha = 0.55f), Offset(-8f, -4f), Offset(-22f, 2f + wv), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(c1.copy(alpha = 0.55f), Offset(-8f, 4f), Offset(-24f, 12f - wv), strokeWidth = 2f, cap = StrokeCap.Round)
}

private fun DrawScope.heroVamp(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 3.5f
    drawRoundRect(c2, topLeft = Offset(-8f + st, 10f), size = Size(6f, 14f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(2f - st, 10f), size = Size(6f, 14f), cornerRadius = CornerRadius(3f, 3f))
    withTransform({ rotate(-16f + st, pivot = Offset(-7f, -4f)) }) {
        drawRoundRect(c2, topLeft = Offset(-19f, -12f), size = Size(12f, 34f), cornerRadius = CornerRadius(6f, 6f))
    }
    withTransform({ rotate(16f - st, pivot = Offset(7f, -4f)) }) {
        drawRoundRect(c2, topLeft = Offset(7f, -12f), size = Size(12f, 34f), cornerRadius = CornerRadius(6f, 6f))
    }
    drawRoundRect(c2, topLeft = Offset(-10f, -12f), size = Size(20f, 32f), cornerRadius = CornerRadius(7f, 7f))
    drawLine(c1.copy(alpha = 0.85f), Offset(0f, -8f), Offset(0f, 18f), strokeWidth = 2f)
    drawCircle(Color(0xFFEEDCD8), radius = 6.5f, center = Offset(0f, -16f))
    drawCircle(c1, radius = 1.8f, center = Offset(2.5f, -17f))
    drawRoundRect(c1, topLeft = Offset(-2f, -25f), size = Size(4f, 4f), cornerRadius = CornerRadius(1f, 1f))
    drawLine(c1, Offset(-7f, -4f), Offset(-3f, 4f), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(c1, Offset(7f, -4f), Offset(3f, 4f), strokeWidth = 2f, cap = StrokeCap.Round)
}

private val hudPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

fun DrawScope.drawStr(text: String, x: Float, y: Float, size: Float, color: Color, align: Int = 0, bold: Boolean = false) {
    hudPaint.color = android.graphics.Color.argb(
        (color.alpha * 255f).toInt(), (color.red * 255f).toInt(), (color.green * 255f).toInt(), (color.blue * 255f).toInt()
    )
    hudPaint.textSize = size
    hudPaint.isFakeBoldText = bold
    hudPaint.textAlign = when (align) {
        1 -> android.graphics.Paint.Align.CENTER
        2 -> android.graphics.Paint.Align.RIGHT
        else -> android.graphics.Paint.Align.LEFT
    }
    drawContext.canvas.nativeCanvas.drawText(text, x, y, hudPaint)
}

fun DrawScope.drawHud(e: GameEngine, viewW: Float, cache: RenderCache) {
    val time = e.time
    var dt = time - cache.lastTime
    if (cache.lastTime < 0f || dt < 0f || dt > 0.1f) dt = 0.016f
    cache.lastTime = time
    val targetCoins = e.ctl.save.coins.toFloat()
    if (cache.shownCoins < 0f) cache.shownCoins = targetCoins
    if (cache.lastCoinTarget < 0) cache.lastCoinTarget = e.ctl.save.coins
    if (e.ctl.save.coins > cache.lastCoinTarget) cache.coinPop = 1f
    cache.lastCoinTarget = e.ctl.save.coins
    cache.shownCoins += (targetCoins - cache.shownCoins) * min(1f, dt * 8f)
    if (abs(targetCoins - cache.shownCoins) < 0.35f) cache.shownCoins = targetCoins
    if (cache.coinPop > 0f) cache.coinPop = max(0f, cache.coinPop - dt * 3.2f)
    val shownInt = cache.shownCoins.toInt()
    if (cache.coinShown != shownInt || cache.coinRun != e.coinsRun) {
        cache.coinShown = shownInt
        cache.coinRun = e.coinsRun
        cache.coinText = if (e.coinsRun > 0) shownInt.toString() + "  (+" + e.coinsRun + ")" else shownInt.toString()
    }

    // hearts
    val frac = (e.hp / e.hpMax).coerceIn(0f, 1f)
    val shakeX = if (e.hpPulse > 0f) sin(time * 62f) * 2.6f * e.hpPulse else 0f
    var hi = 0
    while (hi < 3) {
        val cx = 30f + hi * 34f + shakeX
        val cy = 26f
        val beat = if (frac <= 0.34f && frac > 0f) 1f + 0.10f * sin(time * 11f) else 1f
        val f = (frac * 3f - hi).coerceIn(0f, 1f)
        withTransform({ translate(cx, cy); scale(13f * beat, 13f * beat, pivot = Offset.Zero) }) {
            drawPath(cache.heart, Color(0xE60A1418))
            drawPath(cache.heart, Color(0xFFFF8FA3).copy(alpha = 0.45f), style = Stroke(0.16f))
            if (f > 0f) {
                val fs = 0.45f + 0.55f * f
                scale(fs, fs, pivot = Offset.Zero) {
                    drawPath(cache.heart, Color(0xFFFF4D6D))
                    drawPath(cache.heart, Color(0xFFFFA7B6).copy(alpha = 0.6f), style = Stroke(0.14f))
                }
                if (f < 1f) {
                    drawLine(Color(0xCC1A0A10), Offset(0.12f, -0.6f), Offset(-0.14f, -0.1f), strokeWidth = 0.18f, cap = StrokeCap.Round)
                    drawLine(Color(0xCC1A0A10), Offset(-0.14f, -0.1f), Offset(0.18f, 0.25f), strokeWidth = 0.18f, cap = StrokeCap.Round)
                    drawLine(Color(0xCC1A0A10), Offset(0.18f, 0.25f), Offset(0.02f, 0.7f), strokeWidth = 0.18f, cap = StrokeCap.Round)
                } else {
                    drawCircle(Color(0x99FFFFFF), radius = 0.16f, center = Offset(-0.35f, -0.4f))
                }
            }
        }
        hi++
    }

    // hp bar
    drawRoundRect(Color(0xCC0A1418), topLeft = Offset(16f, 46f), size = Size(176f, 10f), cornerRadius = CornerRadius(5f, 5f))
    if (frac > 0f) {
        drawRoundRect(Color(0xFFFF4D6D), topLeft = Offset(16f, 46f), size = Size(176f * frac, 10f), cornerRadius = CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFFFFB84D).copy(alpha = 0.6f), topLeft = Offset(16f + 176f * frac * 0.45f, 47.5f), size = Size(176f * frac * 0.55f, 3.2f), cornerRadius = CornerRadius(2f, 2f))
        drawCircle(Color(0xCCFFFFFF), radius = 2.4f, center = Offset(20f + 176f * frac - 4f, 51f))
    }
    var tk = 1
    while (tk < 4) {
        val tx = 16f + 176f * tk * 0.25f
        drawLine(Color(0x66000000), Offset(tx, 46f), Offset(tx, 56f), strokeWidth = 1.5f)
        tk++
    }

    // coin icon + tick-up counter
    val pop = 1f + cache.coinPop * 0.22f
    val coinSpin = 0.68f + 0.32f * abs(cos(time * 4f))
    withTransform({ translate(28f, 80f); scale(pop, pop, pivot = Offset.Zero) }) {
        drawCircle(Color(0xFFFFD54A).copy(alpha = 0.22f), radius = 15f, center = Offset.Zero)
        drawOval(Color(0xFFB97C14), topLeft = Offset(-9f * coinSpin, -9f), size = Size(18f * coinSpin, 18f))
        drawOval(Color(0xFFFFD54A), topLeft = Offset(-7.5f * coinSpin, -7.5f), size = Size(15f * coinSpin, 15f))
        drawOval(Color(0xFFFFF2B8), topLeft = Offset(-3.4f * coinSpin, -5f), size = Size(6.8f * coinSpin, 6.8f))
    }
    drawStr(cache.coinText, 46f, 87f, 18f + cache.coinPop * 2f, Color(0xFFFFE08A), 0, true)

    // stage title
    if (cache.titleId != e.spec.id) {
        cache.titleId = e.spec.id
        cache.titleText = "WORLD " + e.world.roman + "  ·  " + e.spec.num + "/10  ·  " + e.spec.title
    }
    drawStr(cache.titleText, viewW * 0.5f, 98f, 14f, c(e.world.accent).copy(alpha = 0.9f), 1, true)

    // boss bar
    val b = e.boss
    if (b != null && b.alive && b.active) {
        val bwFull = 300f
        val enter = clampf((1f - e.bossIntroT) * 2.2f, 0f, 1f)
        val bw = bwFull * enter
        val bx = viewW * 0.5f - bw * 0.5f
        val by = 114f
        val ba = 0.35f + 0.65f * enter
        drawStr(e.bossName(b.kind), viewW * 0.5f, by, 18f, Color(0xFFFFE6EA).copy(alpha = ba), 1, true)
        drawRoundRect(Color(0xCC0A1418).copy(alpha = ba), topLeft = Offset(bx - 3f, by + 6f), size = Size(bw + 6f, 18f), cornerRadius = CornerRadius(9f, 9f))
        val bf = (b.hp / b.maxHp).coerceIn(0f, 1f)
        if (bf > 0f && enter > 0f) {
            drawRoundRect(Color(0xFFFF5C7A).copy(alpha = ba), topLeft = Offset(bx, by + 8f), size = Size(bw * bf, 14f), cornerRadius = CornerRadius(7f, 7f))
            drawRoundRect(Color(0xFFFFB84D).copy(alpha = 0.55f * ba), topLeft = Offset(bx, by + 8f), size = Size(bw * bf, 4.5f), cornerRadius = CornerRadius(2.5f, 2.5f))
            drawCircle(Color(0xCCFFFFFF).copy(alpha = ba), radius = 3.2f, center = Offset(bx + bw * bf, by + 15f))
        }
        drawLine(Color(0xCCFFFFFF).copy(alpha = 0.5f * ba), Offset(viewW * 0.5f, by + 6f), Offset(viewW * 0.5f, by + 24f), strokeWidth = 1.5f)
        if (b.vuln > 0f) {
            val vp = 0.65f + 0.35f * sin(time * 14f)
            drawStr("CORE EXPOSED — STRIKE NOW", viewW * 0.5f, by + 46f, 15f, Color(0xFFFFE27A).copy(alpha = ba * vp), 1, true)
        }
    }

    // message banner
    if (e.msg.isNotEmpty() && e.msgTimer > 0f) {
        val a = (e.msgTimer * 2f).coerceIn(0f, 1f)
        val tx = viewW * 0.5f
        val ty = 236f
        val tw = e.msg.length * 13f + 60f
        val pop2 = 1f + 0.04f * sin(time * 18f)
        drawRoundRect(Color(0xCC050B0D).copy(alpha = 0.72f * a), topLeft = Offset(tx - tw * 0.5f * pop2, ty - 30f), size = Size(tw * pop2, 44f), cornerRadius = CornerRadius(12f, 12f))
        drawRoundRect(c(e.msgColor).copy(alpha = 0.45f * a), topLeft = Offset(tx - tw * 0.5f * pop2, ty - 30f), size = Size(tw * pop2, 44f), cornerRadius = CornerRadius(12f, 12f), style = Stroke(1.6f))
        drawStr(e.msg, tx, ty, 28f, c(e.msgColor).copy(alpha = a), 1, true)
    }
}
