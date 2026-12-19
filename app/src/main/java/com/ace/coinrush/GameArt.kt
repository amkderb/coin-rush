package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Upgraded solid ground plates and floating platforms with bright lit tops, drawn over the base renderer.
fun DrawScope.drawWorldPolish(e: GameEngine) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    val sy = if (shake > 0f) (cos(e.time * 83f) * 0.6f + cos(e.time * 127f) * 0.4f) * 0.6f * shake else 0f
    val w = e.world
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val glow = c(w.glow)
    val left = camX - 60f
    val right = camX + viewW + 60f
    scale(sc, sc, pivot = Offset.Zero) {
        translate(-camX + sx, sy) {
            for (s in e.solids) {
                if (s.x + s.w < left || s.x > right) continue
                if (s.h > 30f) {
                    drawRect(stoneTop, topLeft = Offset(s.x, s.y), size = Size(s.w, 11f))
                    drawRect(lerp(stoneTop, Color.White, 0.30f), topLeft = Offset(s.x, s.y), size = Size(s.w, 3.6f))
                    drawRect(glow, topLeft = Offset(s.x, s.y), size = Size(s.w, 2.2f))
                    var tx = s.x + 24f
                    while (tx < s.x + s.w - 8f) {
                        drawLine(stoneTop.copy(alpha = 0.55f), Offset(tx, s.y + 4f), Offset(tx, s.y + 11f), strokeWidth = 1.2f)
                        tx += 48f
                    }
                    drawRect(Color(0x99000000), topLeft = Offset(s.x, s.y + 11f), size = Size(s.w, 7f))
                    drawRect(stone.copy(alpha = 0.9f), topLeft = Offset(s.x, s.y + 18f), size = Size(s.w, 8f))
                    drawRect(glow.copy(alpha = 0.40f), topLeft = Offset(s.x, s.y), size = Size(6f, 20f))
                    drawRect(glow.copy(alpha = 0.40f), topLeft = Offset(s.x + s.w - 6f, s.y), size = Size(6f, 20f))
                } else {
                    val x0 = s.x - 3f
                    val pw = s.w + 6f
                    drawRoundRect(Color(0xCC000000), topLeft = Offset(x0, s.y + s.h - 2f), size = Size(pw, 9f), cornerRadius = CornerRadius(4f, 4f))
                    drawRoundRect(glow.copy(alpha = 0.32f), topLeft = Offset(x0 - 2f, s.y - 2f), size = Size(pw + 4f, s.h + 8f), cornerRadius = CornerRadius(8f, 8f))
                    drawRoundRect(stone, topLeft = Offset(x0, s.y), size = Size(pw, s.h + 4f), cornerRadius = CornerRadius(5f, 5f))
                    drawRoundRect(Color(0x77000000), topLeft = Offset(x0 + 2f, s.y + s.h - 2f), size = Size(pw - 4f, 7f), cornerRadius = CornerRadius(3f, 3f))
                    drawRoundRect(glow.copy(alpha = 0.95f), topLeft = Offset(x0 + 2f, s.y), size = Size(pw - 4f, 6f), cornerRadius = CornerRadius(3f, 3f))
                    drawRoundRect(lerp(stoneTop, Color.White, 0.65f), topLeft = Offset(x0 + 4f, s.y + 0.8f), size = Size(pw - 8f, 2.6f), cornerRadius = CornerRadius(1.3f, 1.3f))
                    drawRoundRect(glow.copy(alpha = 0.85f), topLeft = Offset(x0, s.y), size = Size(pw, s.h + 4f), cornerRadius = CornerRadius(5f, 5f), style = Stroke(1.5f))
                    drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.6f, center = Offset(x0 + 10f, s.y + 9f))
                    drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.6f, center = Offset(x0 + pw - 10f, s.y + 9f))
                }
            }
        }
    }
}

// Bigger hero art with a dark backdrop, squash and stretch, hit flash and per-class body.
fun DrawScope.drawHeroArt(e: GameEngine) {
    if (e.state == GameState.CLEARED) return
    val blink = e.invuln > 0f && (((e.invuln * 14f).toInt()) % 2 == 0)
    if (blink) return
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    val sy = if (shake > 0f) (cos(e.time * 83f) * 0.6f + cos(e.time * 127f) * 0.4f) * 0.6f * shake else 0f
    val ch = e.ch
    val c1 = c(ch.c1)
    val c2 = c(ch.c2)
    val px = e.px
    val py = e.py
    scale(sc, sc, pivot = Offset.Zero) {
        translate(-camX + sx, sy) {
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xCC03070A), Color(0x9903070A), Color(0x3303070A), Color.Transparent),
                    center = Offset(px, py - 34f), radius = 72f
                ),
                radius = 72f, center = Offset(px, py - 34f)
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xC803070A), Color(0x8803070A), Color(0x2E03070A), Color.Transparent),
                    center = Offset(px, py - 76f), radius = 38f
                ),
                radius = 38f, center = Offset(px, py - 76f)
            )
            drawOval(Color(0x77000000), topLeft = Offset(px - 26f, py - 4f), size = Size(52f, 10f))
            val sq = clampf(e.pSquash, -1f, 1f)
            val s = 1.64f
            val sxMul = s * (1f - 0.11f * sq)
            val syMul = s * (1f + 0.16f * sq)
            val bob = if (e.pOnGround) -abs(sin(e.walkAnim)) * 1.4f else 0f
            withTransform({
                translate(px, py + bob)
                scale(e.facing * sxMul, syMul, pivot = Offset.Zero)
            }) {
                drawHeroBody(ch.id, c1, c2, e.walkAnim)
                drawHeroWeapon(e)
                if (e.pFlash > 0f) {
                    drawRoundRect(
                        Color.White.copy(alpha = e.pFlash * 0.30f),
                        topLeft = Offset(-18f, -54f), size = Size(36f, 54f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
    }
}

fun DrawScope.drawHeroBody(id: String, c1: Color, c2: Color, walk: Float) {
    when (id) {
        "slime" -> heroArtSlime(c1, c2, walk)
        "shadow" -> heroArtShadow(c1, c2, walk)
        "stone" -> heroArtStone(c1, c2, walk)
        "ranger" -> heroArtRanger(c1, c2, walk)
        "flame" -> heroArtFlame(c1, c2, walk)
        "wind" -> heroArtWind(c1, c2, walk)
        else -> heroArtVamp(c1, c2, walk)
    }
}

fun DrawScope.heroArtShadow(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 2.6f
    val dark = Color(0xFF07060F)
    val coat = Path()
    coat.moveTo(-2f, -36f)
    coat.quadraticTo(-17f, -30f, -21f - st, -2f)
    coat.lineTo(-10f, -8f)
    coat.lineTo(-7f, 0f)
    coat.lineTo(2f, -30f)
    coat.close()
    drawPath(coat, dark)
    drawPath(coat, c2)
    drawPath(coat, c1.copy(alpha = 0.75f), style = Stroke(1.2f))
    drawRoundRect(c2, topLeft = Offset(-7f, -20f), size = Size(6.6f, 17f), cornerRadius = CornerRadius(2.6f, 2.6f))
    drawRoundRect(c2, topLeft = Offset(2f + st * 0.3f, -20f), size = Size(6.6f, 17f), cornerRadius = CornerRadius(2.6f, 2.6f))
    drawRoundRect(c1.copy(alpha = 0.55f), topLeft = Offset(-6.4f, -16f), size = Size(5f, 3f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawRoundRect(c1.copy(alpha = 0.55f), topLeft = Offset(2.6f + st * 0.3f, -16f), size = Size(5f, 3f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawRoundRect(Color(0xFF0B0A18), topLeft = Offset(-8f, -5f), size = Size(8.5f, 5f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(Color(0xFF0B0A18), topLeft = Offset(1.5f + st * 0.3f, -5f), size = Size(8.5f, 5f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(dark, topLeft = Offset(-12.5f, -38f), size = Size(25f, 24f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(c2, topLeft = Offset(-11f, -36.5f), size = Size(22f, 22f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(c1.copy(alpha = 0.35f), topLeft = Offset(-7f, -35f), size = Size(14f, 8f), cornerRadius = CornerRadius(3f, 3f))
    drawLine(c1, Offset(0f, -35f), Offset(0f, -15f), strokeWidth = 2f)
    drawLine(c1.copy(alpha = 0.65f), Offset(-8f, -31f), Offset(-2f, -20f), strokeWidth = 1.4f)
    drawLine(c1.copy(alpha = 0.65f), Offset(8f, -31f), Offset(2f, -20f), strokeWidth = 1.4f)
    drawRoundRect(Color(0xFF12102A), topLeft = Offset(-11f, -21f), size = Size(22f, 4.4f))
    drawRoundRect(c1, topLeft = Offset(-2.6f, -21.8f), size = Size(5.2f, 5.8f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawRoundRect(dark, topLeft = Offset(-16f, -40f), size = Size(10f, 11f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(dark, topLeft = Offset(6f, -40f), size = Size(10f, 11f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2, topLeft = Offset(-15f, -39f), size = Size(8.5f, 9.5f), cornerRadius = CornerRadius(3.5f, 3.5f))
    drawRoundRect(c2, topLeft = Offset(6.5f, -39f), size = Size(8.5f, 9.5f), cornerRadius = CornerRadius(3.5f, 3.5f))
    drawLine(c1, Offset(-14f, -37f), Offset(-7f, -37f), strokeWidth = 1.8f)
    drawLine(c1, Offset(7f, -37f), Offset(14f, -37f), strokeWidth = 1.8f)
    drawRoundRect(c2, topLeft = Offset(-17f, -33f), size = Size(6f, 16f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(9f, -33f), size = Size(6.5f, 14f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFF1A1638), topLeft = Offset(8.5f, -27f), size = Size(8.5f, 5f), cornerRadius = CornerRadius(2f, 2f))
    val hood = Path()
    hood.moveTo(-10f, -44f)
    hood.quadraticTo(-18f, -40f + st, -15f, -31f)
    hood.quadraticTo(-9f, -35f, -6f, -40f)
    hood.close()
    drawPath(hood, dark)
    drawPath(hood, c2)
    drawCircle(dark, radius = 11f, center = Offset(-0.5f, -42f))
    drawCircle(c2, radius = 10f, center = Offset(0f, -42f))
    drawCircle(Color(0xFF0F0D22), radius = 8.2f, center = Offset(1.6f, -42f))
    val mask = Path()
    mask.moveTo(-2f, -46.5f)
    mask.quadraticTo(7.8f, -45.5f, 7.2f, -40f)
    mask.quadraticTo(4f, -35.5f, -1f, -37f)
    mask.quadraticTo(-4.4f, -40f, -2f, -46.5f)
    mask.close()
    drawPath(mask, Color(0xFFE2E4FA))
    drawLine(c1, Offset(2f, -43.2f), Offset(5.8f, -43.8f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawLine(c1, Offset(2.2f, -40.2f), Offset(5.2f, -40f), strokeWidth = 1.3f, cap = StrokeCap.Round)
    drawLine(Color(0xFF0F0D22), Offset(-1f, -49.5f), Offset(6f, -48.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    val runeCol = lerp(c1, Color.White, 0.35f)
    drawGlowRune("shadow", 0f, -27.5f, 3.6f, runeCol)
    drawGlowRune("shadow", -11f, -35.5f, 2.2f, runeCol)
}

fun DrawScope.heroArtSlime(c1: Color, c2: Color, walk: Float) {
    val hop = sin(walk * 2f) * 2f
    val wob = sin(walk * 2f + 1f) * 2.4f
    drawOval(Color(0xFF081F18), topLeft = Offset(-19.5f, -37f + hop), size = Size(39f, 37f))
    drawOval(c2, topLeft = Offset(-17.5f, -35f + hop), size = Size(35f, 33f))
    drawOval(c1, topLeft = Offset(-15.5f, -33f + hop), size = Size(31f, 27f))
    drawOval(c2.copy(alpha = 0.55f), topLeft = Offset(-9f, -14f + hop), size = Size(18f, 12f))
    drawOval(Color(0xCCFFFFFF), topLeft = Offset(-11.5f, -29f + hop), size = Size(12.5f, 6f))
    drawOval(Color(0x88FFFFFF), topLeft = Offset(-13.5f, -25f + hop), size = Size(5f, 3f))
    drawCircle(Color(0x66FFFFFF), radius = 2.2f, center = Offset(8.5f, -12f + hop))
    drawOval(Color(0xFF081F18), topLeft = Offset(-21f + wob, -7f), size = Size(9f, 7f))
    drawOval(Color(0xFF081F18), topLeft = Offset(12f - wob, -7f), size = Size(9f, 7f))
    drawOval(c2, topLeft = Offset(-20f + wob, -6f), size = Size(7f, 5f))
    drawOval(c2, topLeft = Offset(13f - wob, -6f), size = Size(7f, 5f))
    drawOval(c1.copy(alpha = 0.8f), topLeft = Offset(-18f + wob, -5f), size = Size(4f, 3f))
    drawOval(c1.copy(alpha = 0.8f), topLeft = Offset(15f - wob, -5f), size = Size(4f, 3f))
    drawOval(Color(0xFF082018), topLeft = Offset(-8.6f, -23f + hop), size = Size(9.2f, 10.2f))
    drawOval(Color(0xFF082018), topLeft = Offset(4.6f, -23f + hop), size = Size(9.2f, 10.2f))
    drawOval(Color.White, topLeft = Offset(-7.6f, -22f + hop), size = Size(7.4f, 8.4f))
    drawOval(Color.White, topLeft = Offset(5.6f, -22f + hop), size = Size(7.4f, 8.4f))
    drawOval(Color(0xFF0E3A2C), topLeft = Offset(-4.6f, -18.4f + hop), size = Size(4.6f, 5.6f))
    drawOval(Color(0xFF0E3A2C), topLeft = Offset(7.4f, -18.4f + hop), size = Size(4.6f, 5.6f))
    drawCircle(Color.White, radius = 1.3f, center = Offset(-3f, -16.2f + hop))
    drawCircle(Color.White, radius = 1.3f, center = Offset(9f, -16.2f + hop))
    drawArc(Color(0xCC0A2A20), 20f, 80f, false, topLeft = Offset(-1f, -13f + hop), size = Size(6f, 4f), style = Stroke(1.3f, cap = StrokeCap.Round))
    val runeCol = lerp(c1, Color.White, 0.35f)
    drawGlowRune("slime", 0f, -30f + hop, 2.5f, runeCol)
    drawGlowRune("slime", -12.5f, -18f + hop, 1.7f, runeCol)
}

fun DrawScope.heroArtStone(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 2.2f
    val dark = Color(0xFF0B1014)
    drawRoundRect(dark, topLeft = Offset(-19f, -51f), size = Size(38f, 51f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(c2, topLeft = Offset(-15f, -16f), size = Size(12.5f, 15f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(2.5f, -16f), size = Size(12.5f, 15f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c1.copy(alpha = 0.5f), topLeft = Offset(-13.5f, -13f), size = Size(8.5f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(c1.copy(alpha = 0.5f), topLeft = Offset(4.5f, -13f), size = Size(8.5f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(Color(0xFF1B2226), topLeft = Offset(-15f, -4.5f), size = Size(12.5f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(Color(0xFF1B2226), topLeft = Offset(2.5f, -4.5f), size = Size(12.5f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(c2, topLeft = Offset(-16f, -40f), size = Size(32f, 25f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(c1.copy(alpha = 0.32f), topLeft = Offset(-13f, -38f), size = Size(26f, 7f), cornerRadius = CornerRadius(3f, 3f))
    drawCircle(Color(0xFF1B2226), radius = 8f, center = Offset(0f, -27f))
    drawCircle(c1, radius = 8f, center = Offset(0f, -27f), style = Stroke(1.4f))
    drawGlowRune("stone", 0f, -27f, 5.4f, lerp(c1, Color.White, 0.4f))
    drawLine(Color(0xFF232B30), Offset(-10f, -35f), Offset(-6f, -29f), strokeWidth = 1.6f)
    drawLine(Color(0xFF232B30), Offset(10f, -22f), Offset(13.5f, -18f), strokeWidth = 1.6f)
    drawRoundRect(dark, topLeft = Offset(-24f, -44f), size = Size(13f, 15f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(dark, topLeft = Offset(11f, -44f), size = Size(13f, 15f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(c2, topLeft = Offset(-22.5f, -42.5f), size = Size(11f, 13f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2, topLeft = Offset(11.5f, -42.5f), size = Size(11f, 13f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c1.copy(alpha = 0.35f), topLeft = Offset(-21f, -41f), size = Size(8f, 3.6f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(c1.copy(alpha = 0.35f), topLeft = Offset(13f, -41f), size = Size(8f, 3.6f), cornerRadius = CornerRadius(2f, 2f))
    drawGlowRune("stone", -16.5f, -36.5f, 2.4f, lerp(c1, Color.White, 0.4f))
    drawGlowRune("stone", 16.5f, -36.5f, 2.4f, lerp(c1, Color.White, 0.4f))
    drawRoundRect(c2, topLeft = Offset(-22f, -30f), size = Size(9.5f, 17f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2, topLeft = Offset(12.5f + st * 0.3f, -31f), size = Size(9.5f, 16f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c1.copy(alpha = 0.30f), topLeft = Offset(-21f, -28f), size = Size(7.5f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(dark, topLeft = Offset(-10f, -51f), size = Size(20f, 15f), cornerRadius = CornerRadius(4.5f, 4.5f))
    drawRoundRect(c1, topLeft = Offset(-9f, -50f), size = Size(18f, 13f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2.copy(alpha = 0.45f), topLeft = Offset(-7f, -48f), size = Size(14f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRect(Color(0xFF10161A), topLeft = Offset(-6f, -44f), size = Size(12f, 4.2f))
    drawCircle(Color(0xFFBFF7FF), radius = 1.9f, center = Offset(-3f, -42f))
    drawCircle(Color(0xFFBFF7FF), radius = 1.9f, center = Offset(4f, -42f))
    drawCircle(c1.copy(alpha = 0.40f), radius = 2.6f, center = Offset(-14f, -37f))
    drawCircle(c1.copy(alpha = 0.30f), radius = 2f, center = Offset(15f, -30f))
}
