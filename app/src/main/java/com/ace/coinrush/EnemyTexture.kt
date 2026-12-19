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
import androidx.compose.ui.graphics.lerp
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawWorldPolishOverlay(e: GameEngine) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, (e.levelW - viewW).coerceAtLeast(0f))
    val shake = e.shake
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    val sy = if (shake > 0f) (cos(e.time * 83f) * 0.6f + cos(e.time * 127f) * 0.4f) * 0.6f * shake else 0f
    scale(sc, sc, pivot = Offset.Zero) {
        translate(-camX + sx, sy) {
            drawCheckpointPolish(e, camX - 60f, camX + viewW + 60f)
            var i = 0
            while (i < e.enemies.size) {
                val en = e.enemies[i]
                if (en.alive && en.active && en.x > camX - 160f && en.x < camX + viewW + 160f) drawEnemyDetailOverlay(e, en)
                i++
            }
        }
    }
}

private fun DrawScope.drawCheckpointPolish(e: GameEngine, left: Float, right: Float) {
    val w = e.world
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stoneTop = c(w.stoneTop)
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
                drawRect(accent.copy(alpha = 0.16f), topLeft = Offset(lx - 2.5f, ly - 110f), size = Size(5f, 100f))
                drawRoundRect(accent.copy(alpha = 0.30f * flick), topLeft = Offset(lx - 5f, ly - 20f), size = Size(10f, 43f), cornerRadius = CornerRadius(5f, 5f))
            }
            drawRoundRect(Color(0xFF0E171A), topLeft = Offset(cx - 12f, GROUND_Y - 10f), size = Size(24f, 10f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF172326), topLeft = Offset(cx - 10f, GROUND_Y - 9f), size = Size(20f, 9f), cornerRadius = CornerRadius(3f, 3f))
            drawLine(Color(0xFF1F3034), Offset(cx, GROUND_Y - 4f), Offset(cx, GROUND_Y - 96f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(stoneTop.copy(alpha = 0.7f), Offset(cx - 1.4f, GROUND_Y - 6f), Offset(cx - 1.4f, GROUND_Y - 94f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF2A4248), radius = 4.4f, center = Offset(cx, GROUND_Y - 96f))
            drawLine(Color(0xFF1F3034), Offset(cx, GROUND_Y - 94f), Offset(lx, GROUND_Y - 92f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(Color(0xFF1F3034), Offset(lx, GROUND_Y - 92f), Offset(lx, ly - 14f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF263C42), radius = 2.4f, center = Offset(lx, GROUND_Y - 78f))
            drawCircle(Color(0xFF263C42), radius = 2.4f, center = Offset(lx, GROUND_Y - 48f))
            val frameCol = if (lit) lerp(accent, Color.White, 0.35f) else Color(0xFF5C7076)
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 15f, ly - 20f), size = Size(30f, 8f), cornerRadius = CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 12f, ly + 16f), size = Size(24f, 6f), cornerRadius = CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF122024), topLeft = Offset(lx - 13f, ly - 14f), size = Size(26f, 32f), cornerRadius = CornerRadius(9f, 9f))
            drawRoundRect(frameCol.copy(alpha = if (lit) 1f else 0.75f), topLeft = Offset(lx - 13f, ly - 14f), size = Size(26f, 32f), cornerRadius = CornerRadius(9f, 9f), style = Stroke(3f))
            drawLine(frameCol.copy(alpha = 0.5f), Offset(lx, ly - 13f), Offset(lx, ly + 16f), strokeWidth = 1.2f)
            drawLine(frameCol.copy(alpha = 0.5f), Offset(lx - 12f, ly + 1f), Offset(lx + 12f, ly + 1f), strokeWidth = 1.2f)
            drawCircle(Color.White.copy(alpha = if (lit) 0.6f else 0.3f), radius = 2.2f, center = Offset(lx - 6f, ly - 8f))
            if (lit) {
                drawRoundRect(accent.copy(alpha = 0.45f * flick), topLeft = Offset(lx - 8f, ly - 10f), size = Size(16f, 24f), cornerRadius = CornerRadius(5f, 5f))
                drawCircle(Color(0xFFFFD27A).copy(alpha = 0.35f * flick), radius = 10f * flick, center = Offset(lx, ly + 1f))
                drawCircle(Color(0xFFFFD27A), radius = 6.5f * flick, center = Offset(lx, ly + 1f))
                drawCircle(Color(0xFFFFF6D8), radius = 3.4f * flick, center = Offset(lx, ly + 1f))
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

fun DrawScope.drawEnemyDetailOverlay(eng: GameEngine, en: Enemy) {
    if (en.flash > 0f) return
    if (SpriteBank.hasEnemySprite(en.kind)) return
    val x = en.x
    val y = en.y
    val ww = en.kind.w
    val hh = en.kind.h
    val k = en.kind
    val t = eng.time + en.index * 0.7f
    val acc = c(k.accent)
    val bodyCol = c(k.body)
    val eyeCol = c(k.eye)
    val pulse = 0.5f + 0.5f * sin(t * 4f)

    drawArc(
        acc.copy(alpha = 0.42f + 0.14f * pulse), 198f, 144f, false,
        topLeft = Offset(x - ww * 0.46f, y - hh * 0.96f),
        size = Size(ww * 0.92f, hh * 0.62f),
        style = Stroke(2f, cap = StrokeCap.Round)
    )
    drawRoundRect(
        Color(0x22000000),
        topLeft = Offset(x - ww * 0.34f, y - hh * 0.2f),
        size = Size(ww * 0.68f, hh * 0.16f),
        cornerRadius = CornerRadius(ww * 0.14f, ww * 0.14f)
    )
    val eyY = y - hh * 0.56f
    val eyX = x + en.dir * ww * 0.06f
    drawCircle(eyeCol.copy(alpha = 0.20f + 0.10f * pulse), radius = maxOf(3.5f, ww * 0.09f), center = Offset(eyX, eyY))
    drawCircle(Color.White.copy(alpha = 0.72f), radius = maxOf(1f, ww * 0.018f), center = Offset(eyX - 1f, eyY - 1f))

    when {
        k.ai == Ai.HOPPER -> {
            var i = 0
            while (i < 3) {
                val bx = x - ww * 0.22f + i * ww * 0.22f
                val by = y - hh * (0.32f + (i % 2) * 0.2f)
                drawCircle(bodyCol.copy(alpha = 0.55f), radius = maxOf(1.5f, ww * 0.06f), center = Offset(bx, by))
                drawCircle(Color.White.copy(alpha = 0.28f), radius = maxOf(0.8f, ww * 0.025f), center = Offset(bx - 1f, by - 1f))
                i++
            }
            drawArc(
                acc.copy(alpha = 0.68f), 202f, 136f, false,
                topLeft = Offset(x - ww * 0.4f, y - hh * 0.94f),
                size = Size(ww * 0.8f, hh * 0.5f),
                style = Stroke(2.2f, cap = StrokeCap.Round)
            )
        }
        k.ai == Ai.WALKER && !k.boss -> {
            var i = 0
            while (i < 3) {
                drawLine(
                    acc.copy(alpha = 0.48f),
                    Offset(x - ww * 0.16f, y - hh * (0.48f + i * 0.1f)),
                    Offset(x + ww * 0.16f, y - hh * (0.48f + i * 0.1f)),
                    strokeWidth = 1.6f, cap = StrokeCap.Round
                )
                i++
            }
            drawRoundRect(
                acc.copy(alpha = 0.35f),
                topLeft = Offset(x - ww * 0.24f, y - hh * 0.74f),
                size = Size(ww * 0.48f, hh * 0.08f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
        k.ai == Ai.FLYER || k.ai == Ai.CASTER -> {
            var i = 0
            while (i < 3) {
                val px = x - ww * 0.3f + i * ww * 0.3f
                val py = y - hh * (0.18f + 0.12f * sin(t * 3f + i))
                drawCircle(acc.copy(alpha = 0.36f), radius = maxOf(1.5f, ww * 0.05f), center = Offset(px, py))
                i++
            }
            drawCircle(acc.copy(alpha = 0.10f + 0.04f * pulse), radius = maxOf(ww, hh) * 0.74f, center = Offset(x, y - hh * 0.5f))
        }
        k.ai == Ai.CHARGER || k.ai == Ai.TWIN || k.ai == Ai.HYDRA -> {
            var i = 0
            while (i < 3) {
                val sx = x - ww * 0.26f + i * ww * 0.24f
                drawLine(
                    bodyCol.copy(alpha = 0.6f),
                    Offset(sx, y - hh * 0.66f),
                    Offset(sx + ww * 0.08f, y - hh * 0.4f),
                    strokeWidth = 2.4f, cap = StrokeCap.Round
                )
                i++
            }
            drawCircle(Color.White.copy(alpha = 0.34f), radius = maxOf(1.4f, ww * 0.04f), center = Offset(x - ww * 0.2f, y - hh * 0.7f))
        }
        k.ai == Ai.BRUTE || k.ai == Ai.GOLEM -> {
            var i = 0
            while (i < 3) {
                val cx2 = x - ww * 0.22f + i * ww * 0.22f
                drawLine(acc.copy(alpha = 0.62f), Offset(cx2, y - hh * 0.62f), Offset(cx2 + ww * 0.09f, y - hh * 0.5f), strokeWidth = 2f, cap = StrokeCap.Round)
                drawLine(acc.copy(alpha = 0.4f), Offset(cx2 + ww * 0.09f, y - hh * 0.5f), Offset(cx2 + ww * 0.02f, y - hh * 0.38f), strokeWidth = 1.6f, cap = StrokeCap.Round)
                i++
            }
            drawArc(
                acc.copy(alpha = 0.5f), 200f, 140f, false,
                topLeft = Offset(x - ww * 0.4f, y - hh * 0.94f),
                size = Size(ww * 0.8f, hh * 0.5f),
                style = Stroke(2.4f, cap = StrokeCap.Round)
            )
        }
        else -> {
            drawCircle(
                acc.copy(alpha = 0.16f + 0.07f * pulse),
                radius = maxOf(ww, hh) * 0.58f,
                center = Offset(x, y - hh * 0.5f),
                style = Stroke(3f)
            )
            var i = 0
            while (i < 6) {
                val a = i * 1.047f + t * 0.6f
                val d = maxOf(ww, hh) * 0.56f
                drawCircle(
                    acc.copy(alpha = 0.55f),
                    radius = 2.6f,
                    center = Offset(x + cos(a) * d, y - hh * 0.5f + sin(a) * d * 0.5f)
                )
                i++
            }
            drawArc(
                eyeCol.copy(alpha = 0.65f), 205f, 130f, false,
                topLeft = Offset(x - ww * 0.3f, y - hh * 0.96f),
                size = Size(ww * 0.6f, hh * 0.26f),
                style = Stroke(2.6f, cap = StrokeCap.Round)
            )
        }
    }
}
