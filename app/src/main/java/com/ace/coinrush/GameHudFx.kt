package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// Small health bar above every active enemy (always visible; brighter once damaged).
fun DrawScope.drawEnemyBars(e: GameEngine) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    scale(sc, sc, pivot = Offset.Zero) {
        translate(-camX + sx, 0f) {
            for (en in e.enemies) {
                if (!en.alive || !en.active || en.kind.boss) continue
                if (en.x < camX - 140f || en.x > camX + viewW + 140f) continue
                val bw = 56f
                val frac = (en.hp / en.maxHp).coerceIn(0f, 1f)
                val top = en.y - en.kind.h - 26f
                val dim = if (en.hp < en.maxHp) 1f else 0.62f
                drawRoundRect(
                    Color(0xE60A1418),
                    topLeft = Offset(en.x - bw * 0.5f - 3f, top),
                    size = Size(bw + 6f, 18f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    Color(0x99FFFFFF).copy(alpha = 0.4f * dim),
                    topLeft = Offset(en.x - bw * 0.5f - 3f, top),
                    size = Size(bw + 6f, 18f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(1.2f)
                )
                if (frac > 0f) {
                    drawRoundRect(
                        Color(0xFFFF5C7A).copy(alpha = dim),
                        topLeft = Offset(en.x - bw * 0.5f, top + 4f),
                        size = Size(bw * frac, 10f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        Color(0xFFFFB84D).copy(alpha = 0.65f * dim),
                        topLeft = Offset(en.x - bw * 0.5f, top + 4f),
                        size = Size(bw * frac, 4f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
            }
        }
    }
}

// Scaled-up HUD drawn in its own virtual space so hearts, numbers and boss text stay readable on any screen.
fun DrawScope.drawHudBig(e: GameEngine, cache: RenderCache) {
    val playH = size.height.coerceAtLeast(1f)
    val u = (playH / VIEW_H) * 1.45f
    val hudW = size.width / u
    val hudH = playH / u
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

    scale(u, u, pivot = Offset.Zero) {
        // hearts
        val frac = (e.hp / e.hpMax).coerceIn(0f, 1f)
        val shakeX = if (e.hpPulse > 0f) sin(time * 62f) * 2.6f * e.hpPulse else 0f
        var hi = 0
        while (hi < 3) {
            val cx = 36f + hi * 46f + shakeX
            val cy = 30f
            val beat = if (frac <= 0.34f && frac > 0f) 1f + 0.10f * sin(time * 11f) else 1f
            val f = (frac * 3f - hi).coerceIn(0f, 1f)
            withTransform({ translate(cx, cy); scale(17f * beat, 17f * beat, pivot = Offset.Zero) }) {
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
        drawRoundRect(Color(0xCC0A1418), topLeft = Offset(16f, 56f), size = Size(220f, 13f), cornerRadius = CornerRadius(6.5f, 6.5f))
        if (frac > 0f) {
            drawRoundRect(Color(0xFFFF4D6D), topLeft = Offset(16f, 56f), size = Size(220f * frac, 13f), cornerRadius = CornerRadius(6.5f, 6.5f))
            drawRoundRect(Color(0xFFFFB84D).copy(alpha = 0.6f), topLeft = Offset(16f + 220f * frac * 0.45f, 58f), size = Size(220f * frac * 0.55f, 4.2f), cornerRadius = CornerRadius(2.5f, 2.5f))
            drawCircle(Color(0xCCFFFFFF), radius = 3f, center = Offset(20f + 220f * frac - 4f, 62.5f))
        }
        var tk = 1
        while (tk < 4) {
            val tx = 16f + 220f * tk * 0.25f
            drawLine(Color(0x66000000), Offset(tx, 56f), Offset(tx, 69f), strokeWidth = 2f)
            tk++
        }

        // coin icon + tick-up counter
        val pop = 1f + cache.coinPop * 0.22f
        val coinSpin = 0.68f + 0.32f * abs(cos(time * 4f))
        withTransform({ translate(34f, 98f); scale(pop, pop, pivot = Offset.Zero) }) {
            drawCircle(Color(0xFFFFD54A).copy(alpha = 0.22f), radius = 18f, center = Offset.Zero)
            drawOval(Color(0xFFB97C14), topLeft = Offset(-10.5f * coinSpin, -10.5f), size = Size(21f * coinSpin, 21f))
            drawOval(Color(0xFFFFD54A), topLeft = Offset(-8.8f * coinSpin, -8.8f), size = Size(17.6f * coinSpin, 17.6f))
            drawOval(Color(0xFFFFF2B8), topLeft = Offset(-4f * coinSpin, -5.8f), size = Size(8f * coinSpin, 8f))
        }
        drawStr(cache.coinText, 58f, 106f, 22f + cache.coinPop * 2.5f, Color(0xFFFFE08A), 0, true)

        // stage title
        if (cache.titleId != e.spec.id) {
            cache.titleId = e.spec.id
            cache.titleText = "WORLD " + e.world.roman + "  ·  " + e.spec.num + "/10  ·  " + e.spec.title
        }
        drawStr(cache.titleText, hudW * 0.5f, 96f, 16f, c(e.world.accent).copy(alpha = 0.92f), 1, true)

        // boss bar
        val b = e.boss
        if (b != null && b.alive && b.active) {
            val bwFull = 340f
            val enter = clampf((1f - e.bossIntroT) * 2.2f, 0f, 1f)
            val bw = bwFull * enter
            val bx = hudW * 0.5f - bw * 0.5f
            val by = 118f
            val ba = 0.35f + 0.65f * enter
            drawStr(e.bossName(b.kind), hudW * 0.5f, by, 20f, Color(0xFFFFE6EA).copy(alpha = ba), 1, true)
            drawRoundRect(Color(0xCC0A1418).copy(alpha = ba), topLeft = Offset(bx - 3f, by + 8f), size = Size(bw + 6f, 22f), cornerRadius = CornerRadius(11f, 11f))
            val bf = (b.hp / b.maxHp).coerceIn(0f, 1f)
            if (bf > 0f && enter > 0f) {
                drawRoundRect(Color(0xFFFF5C7A).copy(alpha = ba), topLeft = Offset(bx, by + 10f), size = Size(bw * bf, 18f), cornerRadius = CornerRadius(9f, 9f))
                drawRoundRect(Color(0xFFFFB84D).copy(alpha = 0.55f * ba), topLeft = Offset(bx, by + 10f), size = Size(bw * bf, 6f), cornerRadius = CornerRadius(3f, 3f))
                drawCircle(Color(0xCCFFFFFF).copy(alpha = ba), radius = 4f, center = Offset(bx + bw * bf, by + 19f))
            }
            drawLine(Color(0xCCFFFFFF).copy(alpha = 0.5f * ba), Offset(hudW * 0.5f, by + 8f), Offset(hudW * 0.5f, by + 31f), strokeWidth = 2f)
            if (b.vuln > 0f) {
                val vp = 0.65f + 0.35f * sin(time * 14f)
                drawStr("CORE EXPOSED — STRIKE NOW", hudW * 0.5f, by + 56f, 17f, Color(0xFFFFE27A).copy(alpha = ba * vp), 1, true)
            }
        }

        // message banner
        if (e.msg.isNotEmpty() && e.msgTimer > 0f) {
            val a = (e.msgTimer * 2f).coerceIn(0f, 1f)
            val tx = hudW * 0.5f
            val ty = hudH * 0.46f
            val tw = e.msg.length * 15f + 70f
            val pop2 = 1f + 0.04f * sin(time * 18f)
            drawRoundRect(Color(0xCC050B0D).copy(alpha = 0.72f * a), topLeft = Offset(tx - tw * 0.5f * pop2, ty - 34f), size = Size(tw * pop2, 50f), cornerRadius = CornerRadius(14f, 14f))
            drawRoundRect(c(e.msgColor).copy(alpha = 0.45f * a), topLeft = Offset(tx - tw * 0.5f * pop2, ty - 34f), size = Size(tw * pop2, 50f), cornerRadius = CornerRadius(14f, 14f), style = Stroke(1.8f))
            drawStr(e.msg, tx, ty, 32f, c(e.msgColor).copy(alpha = a), 1, true)
        }
    }
}
