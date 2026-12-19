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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun c(v: Long): Color = Color(v.toInt())

private fun modf(a: Float, b: Float): Float {
    var r = a % b
    if (r < 0f) r += b
    return r
}

fun DrawScope.drawGame(e: GameEngine) {
    val t = e.tick
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val w = e.world
    val camX = (e.camFocus - viewW * 0.42f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake
    val sx = if (shake > 0f) (((t * 37) % 11) - 5) * 0.45f * shake else 0f
    val sy = if (shake > 0f) (((t * 53) % 13) - 6) * 0.45f * shake else 0f
    scale(sc, sc, pivot = Offset.Zero) {
        drawBackground(e, w, viewW, e.time)
        translate(-camX + sx, sy) {
            drawWorld(e, w, camX, viewW)
        }
        if (e.hitFlash > 0f) {
            val a = (e.hitFlash * 110f).toInt().coerceIn(0, 130)
            drawRect(Color(255, 255, 255, a), topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
        }
    }
}

private fun DrawScope.drawBackground(e: GameEngine, w: WorldSpec, viewW: Float, time: Float) {
    drawRect(Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = VIEW_H))
    val orbX = viewW * 0.7f
    drawCircle(
        Brush.radialGradient(listOf(c(w.accent).copy(alpha = 0.16f), Color.Transparent), center = Offset(orbX, 150f), radius = 210f),
        radius = 210f, center = Offset(orbX, 150f)
    )
    val par = e.camFocus * 0.25f
    val step = 360f
    var x = -modf(par, step) - step
    while (x < viewW + step) {
        drawPillar(x, 198f, 92f, 342f, c(w.stone).copy(alpha = 0.55f), c(w.accent).copy(alpha = 0.10f))
        x += step
    }
    val par2 = e.camFocus * 0.5f
    val step2 = 520f
    x = -modf(par2, step2) - step2
    while (x < viewW + step2) {
        drawArch(x, 50f, 150f, 430f, c(w.stone).copy(alpha = 0.38f), c(w.accent).copy(alpha = 0.15f))
        x += step2
    }
    for (i in 0 until 26) {
        val dx = modf(i * 173f + time * (9f + (i % 4) * 5f), viewW + 80f) - 40f
        val dy = 50f + modf(i * 97f + sin(time * 0.7f + i) * 36f + time * (3f + (i % 3) * 3f), 430f)
        drawCircle(c(w.glow).copy(alpha = 0.14f + (i % 3) * 0.05f), radius = 1.6f + (i % 3), center = Offset(dx, dy))
    }
}

private fun DrawScope.drawPillar(x: Float, top: Float, w: Float, h: Float, body: Color, glow: Color) {
    drawRect(body, topLeft = Offset(x, top), size = Size(w, h))
    drawRect(body.copy(alpha = 0.9f), topLeft = Offset(x - 8f, top - 14f), size = Size(w + 16f, 16f))
    drawRect(body.copy(alpha = 0.9f), topLeft = Offset(x - 8f, top + h - 10f), size = Size(w + 16f, 14f))
    drawRect(glow, topLeft = Offset(x + w * 0.5f - 2f, top + 20f), size = Size(4f, h - 46f))
}

private fun DrawScope.drawArch(x: Float, top: Float, w: Float, h: Float, body: Color, glow: Color) {
    val path = Path()
    path.moveTo(x, top + h)
    path.lineTo(x, top + w * 0.5f)
    path.quadraticTo(x, top, x + w * 0.5f, top)
    path.quadraticTo(x + w, top, x + w, top + w * 0.5f)
    path.lineTo(x + w, top + h)
    path.lineTo(x + w - 26f, top + h)
    path.lineTo(x + w - 26f, top + w * 0.55f)
    path.quadraticTo(x + w - 26f, top + 26f, x + w * 0.5f, top + 26f)
    path.quadraticTo(x + 26f, top + 26f, x + 26f, top + w * 0.55f)
    path.lineTo(x + 26f, top + h)
    path.close()
    drawPath(path, body)
    drawLine(glow, Offset(x + 12f, top + h), Offset(x + 12f, top + w * 0.5f), strokeWidth = 2f)
    drawLine(glow, Offset(x + w - 12f, top + h), Offset(x + w - 12f, top + w * 0.5f), strokeWidth = 2f)
}

private fun DrawScope.drawWorld(e: GameEngine, w: WorldSpec, camX: Float, viewW: Float) {
    val left = camX - 60f
    val right = camX + viewW + 60f
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val accent = c(w.accent)
    for (s in e.solids) {
        if (s.x + s.w < left || s.x > right) continue
        if (s.h > 30f) {
            drawRect(stone, topLeft = Offset(s.x, s.y), size = Size(s.w, s.h))
            drawRect(stoneTop, topLeft = Offset(s.x, s.y), size = Size(s.w, 10f))
            drawRect(accent.copy(alpha = 0.22f), topLeft = Offset(s.x, s.y - 5f), size = Size(s.w, 6f))
            drawLine(accent, Offset(s.x, s.y + 1f), Offset(s.x + s.w, s.y + 1f), strokeWidth = 2.5f)
            var bx = s.x + 48f
            while (bx < s.x + s.w - 10f) {
                drawLine(stoneTop.copy(alpha = 0.45f), Offset(bx, s.y + 12f), Offset(bx, s.y + 68f), strokeWidth = 1.5f)
                bx += 48f
            }
            val crackMod = ((s.x / 48f).toInt() * 7) % 5
            if (crackMod == 1) {
                drawLine(stoneTop.copy(alpha = 0.6f), Offset(s.x + 60f, s.y + 20f), Offset(s.x + 84f, s.y + 44f), strokeWidth = 2f)
            } else if (crackMod == 3) {
                drawLine(stoneTop.copy(alpha = 0.6f), Offset(s.x + 120f, s.y + 16f), Offset(s.x + 104f, s.y + 40f), strokeWidth = 2f)
            }
        } else {
            drawRoundRect(stoneTop, topLeft = Offset(s.x, s.y), size = Size(s.w, s.h), cornerRadius = CornerRadius(6f, 6f))
            drawRect(accent.copy(alpha = 0.2f), topLeft = Offset(s.x, s.y - 4f), size = Size(s.w, 5f))
            drawLine(accent, Offset(s.x + 4f, s.y + 1f), Offset(s.x + s.w - 4f, s.y + 1f), strokeWidth = 2.5f)
            drawRect(accent.copy(alpha = 0.7f), topLeft = Offset(s.x + 8f, s.y + s.h - 3f), size = Size(s.w - 16f, 2f))
        }
    }
    for (i in e.checkpoints.indices) {
        val cx = e.checkpoints[i]
        if (cx < left || cx > right) continue
        val on = i <= e.checkpointIdx
        val col = if (on) accent else Color(0xFF5A6A6E)
        drawRect(Color(0xFF2A383B), topLeft = Offset(cx - 2f, GROUND_Y - 76f), size = Size(4f, 76f))
        val flag = Path()
        flag.moveTo(cx + 2f, GROUND_Y - 74f)
        flag.lineTo(cx + 34f, GROUND_Y - 62f)
        flag.lineTo(cx + 2f, GROUND_Y - 50f)
        flag.close()
        drawPath(flag, col.copy(alpha = if (on) 0.95f else 0.5f))
        if (on) drawCircle(col.copy(alpha = 0.25f), radius = 26f, center = Offset(cx + 14f, GROUND_Y - 62f))
    }
    drawExit(e, accent, left, right)
    for (coin in e.coins) {
        if (coin.x < left || coin.x > right) continue
        val spin = abs(cos(e.time * 5f + coin.x * 0.01f)).coerceAtLeast(0.25f)
        drawCircle(Color(0x55FFD54A), radius = 13f, center = Offset(coin.x, coin.y))
        drawOval(Color(0xFFFFD54A), topLeft = Offset(coin.x - 8f * spin, coin.y - 8f), size = Size(16f * spin, 16f))
        drawOval(Color(0xFFFFF2B8), topLeft = Offset(coin.x - 3f * spin, coin.y - 5f), size = Size(6f * spin, 6f))
    }
    for (s in e.shots) {
        if (s.x < left - 40f || s.x > right + 40f) continue
        if (s.ground) {
            drawOval(Color(0x66FFB84D), topLeft = Offset(s.x - 22f, s.y - 6f), size = Size(44f, 24f))
            drawOval(Color(0xFFFFB84D), topLeft = Offset(s.x - 12f, s.y - 2f), size = Size(24f, 14f))
        } else {
            drawCircle(Color(0x44FF5C7A), radius = s.r + 8f, center = Offset(s.x, s.y))
            drawCircle(Color(0xFFFF5C7A), radius = s.r, center = Offset(s.x, s.y))
            drawCircle(Color(0xFFFFD0D8), radius = s.r * 0.45f, center = Offset(s.x, s.y))
        }
    }
    for (en in e.enemies) {
        if (!en.alive || !en.active) continue
        if (en.x < left - 100f || en.x > right + 100f) continue
        drawEnemy(en, w, e.time)
    }
    drawPlayer(e, w)
    for (p in e.particles) {
        val a = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(c(p.color).copy(alpha = a), radius = p.size * a + 0.6f, center = Offset(p.x, p.y))
    }
}

private fun DrawScope.drawExit(e: GameEngine, accent: Color, left: Float, right: Float) {
    val ex = e.exitX
    if (ex < left - 80f || ex > right + 80f) return
    val pulse = 0.5f + 0.5f * sin(e.time * 3.4f)
    val bossAlive = e.boss != null && !e.bossDead && e.spec.kind != LevelKind.NORMAL
    val col = if (bossAlive) Color(0xFF7A8A8E) else accent
    drawRoundRect(
        col.copy(alpha = 0.25f + pulse * 0.2f),
        topLeft = Offset(ex - 40f, GROUND_Y - 120f), size = Size(80f, 120f),
        cornerRadius = CornerRadius(40f, 40f), style = Stroke(6f)
    )
    drawRoundRect(
        col.copy(alpha = 0.12f + pulse * 0.16f),
        topLeft = Offset(ex - 26f, GROUND_Y - 104f), size = Size(52f, 104f),
        cornerRadius = CornerRadius(26f, 26f)
    )
    drawCircle(col.copy(alpha = 0.22f), radius = 60f + pulse * 8f, center = Offset(ex, GROUND_Y - 52f))
    drawCircle(col.copy(alpha = 0.35f), radius = 20f + pulse * 5f, center = Offset(ex, GROUND_Y - 52f))
    if (bossAlive) {
        drawRoundRect(Color(0xFF2A3438), topLeft = Offset(ex - 12f, GROUND_Y - 66f), size = Size(24f, 20f), cornerRadius = CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF12191B), topLeft = Offset(ex - 8f, GROUND_Y - 74f), size = Size(16f, 14f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(3f))
    }
}

private fun DrawScope.drawPlayer(e: GameEngine, w: WorldSpec) {
    if (e.state == GameState.CLEARED) return
    val blink = e.invuln > 0f && (((e.invuln * 14f).toInt()) % 2 == 0)
    if (blink) return
    val ch = e.ch
    val swing = if (e.atkTimer > 0f) e.swingAge else 1f
    drawHero(ch, e.px, e.py, e.facing, e.walkAnim, e.pOnGround)
    if (swing < 1f) {
        val acc = c(ch.c1)
        val reach = (60f * ch.reachMul) * (0.8f + 0.3f * swing)
        val cx = e.px
        val cy = e.py - 26f
        val sweep = 70f
        val startPos = -82f + swing * 120f
        val start = if (e.facing > 0) startPos else 180f - startPos - sweep
        val alpha = (1f - swing).coerceIn(0f, 1f)
        drawArc(
            color = acc.copy(alpha = 0.28f * alpha),
            startAngle = start, sweepAngle = sweep, useCenter = false,
            topLeft = Offset(cx - reach, cy - reach), size = Size(reach * 2f, reach * 2f),
            style = Stroke(width = 14f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFE8FBF8).copy(alpha = 0.9f * alpha),
            startAngle = start + 10f, sweepAngle = sweep - 20f, useCenter = false,
            topLeft = Offset(cx - reach, cy - reach), size = Size(reach * 2f, reach * 2f),
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
    }
    val swordCol = c(Content.sword(e.equipped()?.id ?: "ashen").color)
    val sx = e.px + e.facing * 20f
    drawLine(swordCol, Offset(sx, e.py - 30f), Offset(sx + e.facing * 12f, e.py - 46f), strokeWidth = 3f, cap = StrokeCap.Round)
}

fun DrawScope.drawHero(c: CharSpec, x: Float, y: Float, facing: Int, walk: Float, onGround: Boolean) {
    drawHeroScaled(c, x, y, facing, walk, onGround, 1f)
}

fun DrawScope.drawHeroScaled(c: CharSpec, x: Float, y: Float, facing: Int, walk: Float, onGround: Boolean, scaleMul: Float) {
    val bob = (if (onGround) sin(walk) * 2.2f else -1.6f) * scaleMul
    drawOval(Color(0x40000000), topLeft = Offset(x - 17f * scaleMul, y - 6f * scaleMul), size = Size(34f * scaleMul, 11f * scaleMul))
    withTransform({
        translate(x, y - 23f * scaleMul + bob)
        scale(scaleMul * facing, scaleMul, pivot = Offset.Zero)
    }) {
        val c1 = c(c.c1)
        val c2 = c(c.c2)
        when (c.id) {
            "slime" -> heroSlime(c1, c2, walk)
            "shadow" -> heroShadow(c1, c2)
            "stone" -> heroStone(c1, c2)
            "ranger" -> heroRanger(c1, c2)
            "flame" -> heroFlame(c1, c2, walk)
            "wind" -> heroWind(c1, c2, walk)
            else -> heroVamp(c1, c2)
        }
    }
}

private fun DrawScope.heroSlime(c1: Color, c2: Color, walk: Float) {
    val sq = sin(walk * 1.2f) * 2f
    drawOval(
        Brush.radialGradient(listOf(c1, c2), center = Offset(-4f, -6f + sq), radius = 30f),
        topLeft = Offset(-18f, -10f + sq), size = Size(36f, 30f - sq)
    )
    drawOval(Color(0x55FFFFFF), topLeft = Offset(-10f, -6f), size = Size(9f, 5f))
    drawCircle(Color.White, radius = 4.5f, center = Offset(2f, -2f))
    drawCircle(Color.White, radius = 4.5f, center = Offset(12f, -2f))
    drawCircle(c2, radius = 2.2f, center = Offset(3.5f, -2f))
    drawCircle(c2, radius = 2.2f, center = Offset(13.5f, -2f))
}

private fun DrawScope.heroShadow(c1: Color, c2: Color) {
    val cloak = Path()
    cloak.moveTo(-15f, 22f)
    cloak.lineTo(-9f, -8f)
    cloak.lineTo(0f, -22f)
    cloak.lineTo(9f, -8f)
    cloak.lineTo(15f, 22f)
    cloak.close()
    drawPath(cloak, Brush.verticalGradient(listOf(c2, c1.copy(alpha = 0.85f)), startY = -22f, endY = 22f))
    val scarf = Path()
    scarf.moveTo(-6f, -8f)
    scarf.lineTo(-20f, -2f + sin(6f) * 2f)
    scarf.lineTo(-8f, 0f)
    scarf.close()
    drawPath(scarf, c1)
    drawCircle(Color(0xFF0B0A18), radius = 8f, center = Offset(0f, -15f))
    drawRoundRect(c1, topLeft = Offset(2f, -18f), size = Size(5f, 2.5f), cornerRadius = CornerRadius(2f, 2f))
    drawRect(c2, topLeft = Offset(-7f, 18f), size = Size(5f, 6f))
    drawRect(c2, topLeft = Offset(3f, 18f), size = Size(5f, 6f))
}

private fun DrawScope.heroStone(c1: Color, c2: Color) {
    drawRect(c2, topLeft = Offset(-15f, 4f), size = Size(12f, 19f))
    drawRect(c2, topLeft = Offset(3f, 4f), size = Size(12f, 19f))
    drawRoundRect(c2, topLeft = Offset(-16f, -14f), size = Size(32f, 22f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(c1.copy(alpha = 0.55f), topLeft = Offset(-12f, -12f), size = Size(24f, 8f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(-8f, -25f), size = Size(16f, 12f), cornerRadius = CornerRadius(3f, 3f))
    drawRect(c1, topLeft = Offset(0f, -19f), size = Size(6f, 2.5f))
    drawRoundRect(c2, topLeft = Offset(-25f, -10f), size = Size(10f, 26f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2, topLeft = Offset(15f, -10f), size = Size(10f, 26f), cornerRadius = CornerRadius(4f, 4f))
    drawLine(c1, Offset(-8f, -4f), Offset(-2f, 2f), strokeWidth = 2f)
    drawLine(c1, Offset(4f, -8f), Offset(10f, 0f), strokeWidth = 2f)
}

private fun DrawScope.heroRanger(c1: Color, c2: Color) {
    drawRoundRect(c2, topLeft = Offset(-10f, -14f), size = Size(20f, 36f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(c1.copy(alpha = 0.5f), topLeft = Offset(-7f, -10f), size = Size(14f, 12f), cornerRadius = CornerRadius(4f, 4f))
    drawCircle(c2, radius = 8f, center = Offset(0f, -17f))
    drawRoundRect(c1, topLeft = Offset(2f, -19f), size = Size(5f, 2.5f), cornerRadius = CornerRadius(2f, 2f))
    drawArc(c1, startAngle = 100f, sweepAngle = 160f, useCenter = false, topLeft = Offset(-22f, -20f), size = Size(22f, 40f), style = Stroke(3f, cap = StrokeCap.Round))
    drawLine(Color(0xFFE8E2C8), Offset(-18f, -18f), Offset(-18f, 18f), strokeWidth = 1.2f)
    drawLine(c2, Offset(-12f, -8f), Offset(-17f, -22f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(c1, Offset(-17f, -22f), Offset(-18f, -27f), strokeWidth = 2f)
    drawLine(c1, Offset(-15f, -21f), Offset(-15f, -26f), strokeWidth = 2f)
}

private fun DrawScope.heroFlame(c1: Color, c2: Color, walk: Float) {
    val robe = Path()
    robe.moveTo(-13f, 22f)
    robe.lineTo(-6f, -14f)
    robe.lineTo(6f, -14f)
    robe.lineTo(13f, 22f)
    robe.close()
    drawPath(robe, Brush.verticalGradient(listOf(c1.copy(alpha = 0.9f), c2), startY = 22f, endY = -14f))
    drawCircle(c2, radius = 7f, center = Offset(0f, -19f))
    drawRoundRect(c1, topLeft = Offset(2f, -21f), size = Size(4.5f, 2.5f), cornerRadius = CornerRadius(2f, 2f))
    val fy = -8f + sin(walk * 2f) * 3f
    drawCircle(c1.copy(alpha = 0.28f), radius = 14f, center = Offset(15f, fy))
    drawCircle(c1, radius = 6.5f, center = Offset(15f, fy))
    drawCircle(Color(0xFFFFF0C8), radius = 3f, center = Offset(15f, fy))
    drawLine(c2, Offset(10f, 4f), Offset(14f, fy + 5f), strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.heroWind(c1: Color, c2: Color, walk: Float) {
    drawRoundRect(c2, topLeft = Offset(-9f, -12f), size = Size(18f, 34f), cornerRadius = CornerRadius(7f, 7f))
    drawCircle(c2, radius = 8f, center = Offset(0f, -16f))
    drawRoundRect(c1, topLeft = Offset(2f, -18f), size = Size(5f, 2.5f), cornerRadius = CornerRadius(2f, 2f))
    val w = sin(walk * 2f) * 4f
    drawArc(c1.copy(alpha = 0.85f), startAngle = -40f + w, sweepAngle = 130f, useCenter = false, topLeft = Offset(-26f, -14f), size = Size(22f, 30f), style = Stroke(3f, cap = StrokeCap.Round))
    drawArc(c1.copy(alpha = 0.85f), startAngle = 90f - w, sweepAngle = 130f, useCenter = false, topLeft = Offset(4f, -14f), size = Size(22f, 30f), style = Stroke(3f, cap = StrokeCap.Round))
    drawLine(c1.copy(alpha = 0.5f), Offset(-8f, -4f), Offset(-22f, 2f + w), strokeWidth = 2f)
    drawLine(c1.copy(alpha = 0.5f), Offset(-8f, 4f), Offset(-24f, 12f - w), strokeWidth = 2f)
}

private fun DrawScope.heroVamp(c1: Color, c2: Color) {
    val cape = Path()
    cape.moveTo(-16f, 22f)
    cape.lineTo(-7f, -10f)
    cape.lineTo(0f, -22f)
    cape.lineTo(7f, -10f)
    cape.lineTo(16f, 22f)
    cape.close()
    drawPath(cape, c2)
    drawLine(c1.copy(alpha = 0.8f), Offset(0f, -8f), Offset(0f, 20f), strokeWidth = 2f)
    drawCircle(Color(0xFFEEDCD8), radius = 6.5f, center = Offset(0f, -16f))
    drawCircle(c1, radius = 1.8f, center = Offset(2.5f, -17f))
    drawRoundRect(c1, topLeft = Offset(-2f, -25f), size = Size(4f, 4f), cornerRadius = CornerRadius(1f, 1f))
    drawLine(c1, Offset(-6f, 1f), Offset(-2f, 9f), strokeWidth = 2f)
    drawLine(c1, Offset(6f, 1f), Offset(2f, 9f), strokeWidth = 2f)
    drawLine(c1, Offset(-16f, 0f), Offset(-5f, 8f), strokeWidth = 1.5f)
    drawLine(c1, Offset(16f, 0f), Offset(5f, 8f), strokeWidth = 1.5f)
}

private fun DrawScope.drawEnemy(en: Enemy, w: WorldSpec, time: Float) {
    val x = en.x
    val y = en.y
    val flash = en.flash > 0f
    val ww = en.kind.w
    val hh = en.kind.h
    drawOval(Color(0x40000000), topLeft = Offset(x - ww * 0.5f, y - 6f), size = Size(ww, 11f))
    when (en.kind) {
        EnemyKind.SLIME -> enemySlime(en, x, y, flash, w, time)
        EnemyKind.BONE -> enemyBone(en, x, y, flash)
        EnemyKind.WRAITH -> enemyWraith(en, x, y, flash, w, time)
        EnemyKind.WARDEN -> enemyWarden(en, x, y, flash, w, time)
        EnemyKind.HOUND -> enemyHound(en, x, y, flash, w, time)
        EnemyKind.COLOSSUS -> enemyColossus(en, x, y, flash, w, time)
    }
    if (!en.kind.boss && en.hp < en.maxHp) {
        val bw = 44f
        drawRect(Color(0xAA101A1D), topLeft = Offset(x - bw * 0.5f, y - hh - 14f), size = Size(bw, 5f))
        drawRect(Color(0xFFFF5C7A), topLeft = Offset(x - bw * 0.5f, y - hh - 14f), size = Size(bw * (en.hp / en.maxHp).coerceIn(0f, 1f), 5f))
    }
}

private fun DrawScope.enemySlime(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val sq = sin(time * 6f + en.index) * 2f
    val base = if (flash) Color.White else c(w.stoneTop).copy(alpha = 0.95f)
    val hi = if (flash) Color.White else c(w.accent)
    drawOval(
        Brush.radialGradient(listOf(hi.copy(alpha = 0.55f), base), center = Offset(x, y - 18f), radius = 26f),
        topLeft = Offset(x - 18f, y - 28f - sq), size = Size(36f, 28f + sq)
    )
    drawCircle(Color(0xFFFFF7C0), radius = 3.4f, center = Offset(x - 6f + en.dir * 2f, y - 16f))
    drawCircle(Color(0xFFFFF7C0), radius = 3.4f, center = Offset(x + 7f + en.dir * 2f, y - 16f))
    drawCircle(Color(0xFF0A1416), radius = 1.6f, center = Offset(x - 6f + en.dir * 3f, y - 16f))
    drawCircle(Color(0xFF0A1416), radius = 1.6f, center = Offset(x + 7f + en.dir * 3f, y - 16f))
}

private fun DrawScope.enemyBone(en: Enemy, x: Float, y: Float, flash: Boolean) {
    val bone = if (flash) Color.White else Color(0xFFE3ECEE)
    drawRoundRect(bone, topLeft = Offset(x - 10f, y - 36f), size = Size(20f, 16f), cornerRadius = CornerRadius(7f, 7f))
    drawCircle(Color(0xFF101A1D), radius = 2.6f, center = Offset(x - 4f + en.dir * 1f, y - 29f))
    drawCircle(Color(0xFF101A1D), radius = 2.6f, center = Offset(x + 4f + en.dir * 1f, y - 29f))
    drawLine(bone, Offset(x, y - 20f), Offset(x, y - 8f), strokeWidth = 4f)
    for (i in 0 until 3) {
        val ry = y - 18f + i * 4.5f
        drawLine(bone, Offset(x - 8f, ry), Offset(x + 8f, ry), strokeWidth = 2.4f)
    }
    drawLine(bone, Offset(x - 6f, y - 6f), Offset(x - 7f, y), strokeWidth = 3f)
    drawLine(bone, Offset(x + 6f, y - 6f), Offset(x + 7f, y), strokeWidth = 3f)
    drawLine(Color(0xFFB9C6CA), Offset(x + en.dir * 9f, y - 14f), Offset(x + en.dir * 2f, y - 30f), strokeWidth = 3f)
}

private fun DrawScope.enemyWraith(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val bob = sin(time * 3f + en.index) * 3f
    val cy = y - 8f + bob
    val body = Path()
    body.moveTo(x - 15f, cy)
    body.quadraticTo(x - 18f, cy - 30f, x, cy - 36f)
    body.quadraticTo(x + 18f, cy - 30f, x + 15f, cy)
    for (i in 0 until 4) {
        val tx = x + 15f - i * 10f
        body.quadraticTo(tx - 5f, cy + 10f + sin(time * 6f + i + en.index) * 3f, tx - 10f, cy)
    }
    body.close()
    drawPath(body, Brush.verticalGradient(listOf(if (flash) Color.White else c(w.accent).copy(alpha = 0.75f), c(w.bg1).copy(alpha = 0.9f)), startY = cy - 36f, endY = cy + 8f))
    drawCircle(Color(0xFF0A1416), radius = 8f, center = Offset(x, cy - 24f))
    val eye = if (en.shootCd < 0.5f) Color(0xFFFFF2B8) else Color(0xFFB8FFF2)
    drawCircle(eye, radius = 2.6f, center = Offset(x - 3f, cy - 24f))
    drawCircle(eye, radius = 2.6f, center = Offset(x + 3f, cy - 24f))
    if (en.shootCd < 0.5f) {
        drawCircle(c(w.accent).copy(alpha = 0.5f), radius = 8f + (0.5f - en.shootCd) * 12f, center = Offset(x, cy - 10f))
    }
}

private fun DrawScope.enemyWarden(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val steel = if (flash) Color.White else Color(0xFF3A4A52)
    val steelHi = if (flash) Color.White else Color(0xFF6C858E)
    val acc = c(w.accent)
    drawRect(steel, topLeft = Offset(x - 24f, y - 26f), size = Size(18f, 26f))
    drawRect(steel, topLeft = Offset(x + 6f, y - 26f), size = Size(18f, 26f))
    drawRoundRect(steel, topLeft = Offset(x - 30f, y - 76f), size = Size(60f, 54f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(steelHi.copy(alpha = 0.7f), topLeft = Offset(x - 24f, y - 72f), size = Size(48f, 12f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(steel, topLeft = Offset(x - 17f, y - 96f), size = Size(34f, 26f), cornerRadius = CornerRadius(9f, 9f))
    val eyeCol = if (en.vuln > 0f) Color(0xFFFFE27A) else Color(0xFFFF5C7A)
    drawRoundRect(eyeCol, topLeft = Offset(x - 11f + en.dir * 2f, y - 86f), size = Size(22f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(steelHi, topLeft = Offset(x + en.dir * 34f - 12f, y - 70f), size = Size(22f, 48f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(acc.copy(alpha = 0.6f), topLeft = Offset(x + en.dir * 34f - 7f, y - 58f), size = Size(12f, 24f), cornerRadius = CornerRadius(4f, 4f))
    drawLine(steelHi, Offset(x - en.dir * 26f, y - 56f), Offset(x - en.dir * 46f, y - 30f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(Color(0xFFB8C6CC), Offset(x - en.dir * 46f, y - 30f), Offset(x - en.dir * 58f, y - 6f), strokeWidth = 6f, cap = StrokeCap.Round)
    if (en.vuln > 0f) {
        val pulse = 0.6f + 0.4f * sin(time * 16f)
        drawCircle(Color(0x88FFE27A), radius = 20f + pulse * 6f, center = Offset(x, y - 52f))
        drawCircle(Color(0xFFFFE27A), radius = 9f, center = Offset(x, y - 52f))
    }
}

private fun DrawScope.enemyHound(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val body = if (flash) Color.White else Color(0xFF2C2438)
    val hi = if (flash) Color.White else c(w.accent)
    drawRoundRect(body, topLeft = Offset(x - 42f, y - 42f), size = Size(78f, 30f), cornerRadius = CornerRadius(14f, 14f))
    drawLine(body, Offset(x - 30f, y - 14f), Offset(x - 34f, y), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x - 8f, y - 14f), Offset(x - 6f, y), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + 14f, y - 14f), Offset(x + 12f, y), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + 32f, y - 14f), Offset(x + 36f, y), strokeWidth = 7f, cap = StrokeCap.Round)
    for (i in 0 until 4) {
        val sxp = x - 26f + i * 14f
        val p = Path()
        p.moveTo(sxp - 5f, y - 42f)
        p.lineTo(sxp, y - 54f - (i % 2) * 4f)
        p.lineTo(sxp + 5f, y - 42f)
        p.close()
        drawPath(p, hi.copy(alpha = 0.85f))
    }
    for (side in listOf(-1, 1)) {
        val hx = x + side * 34f + en.dir * 6f
        val hy = y - 44f
        drawRoundRect(body, topLeft = Offset(hx - 15f, hy - 12f), size = Size(30f, 22f), cornerRadius = CornerRadius(9f, 9f))
        drawRoundRect(body, topLeft = Offset(hx + (if (side > 0) 8f else -22f) + en.dir * 6f, hy - 4f), size = Size(16f, 10f), cornerRadius = CornerRadius(4f, 4f))
        drawCircle(Color(0xFFFF7A3C), radius = 3f, center = Offset(hx - 4f + en.dir * 6f, hy - 4f))
        drawCircle(Color(0xFFFF7A3C), radius = 3f, center = Offset(hx + 6f + en.dir * 6f, hy - 4f))
    }
    drawLine(hi.copy(alpha = 0.8f), Offset(x - 42f, y - 32f), Offset(x - 56f, y - 46f + sin(time * 7f) * 4f), strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.enemyColossus(en: Enemy, x: Float, y: Float, flash: Boolean, w: WorldSpec, time: Float) {
    val enraged = en.phase == 1
    val stone = if (flash) Color.White else c(w.stone)
    val stoneHi = if (flash) Color.White else c(w.stoneTop)
    val acc = if (enraged) Color(0xFFFF5C7A) else c(w.accent)
    drawRoundRect(stone, topLeft = Offset(x - 44f, y - 46f), size = Size(34f, 46f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(stone, topLeft = Offset(x + 10f, y - 46f), size = Size(34f, 46f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(stoneHi, topLeft = Offset(x - 68f, y - 102f), size = Size(26f, 66f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(stoneHi, topLeft = Offset(x + 42f, y - 102f), size = Size(26f, 66f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(stone, topLeft = Offset(x - 48f, y - 110f), size = Size(96f, 74f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(stoneHi.copy(alpha = 0.6f), topLeft = Offset(x - 40f, y - 104f), size = Size(80f, 14f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(stoneHi, topLeft = Offset(x - 15f, y - 134f), size = Size(30f, 24f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(acc, topLeft = Offset(x - 9f + en.dir * 2f, y - 124f), size = Size(18f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawLine(acc.copy(alpha = 0.8f), Offset(x - 30f, y - 84f), Offset(x - 16f, y - 66f), strokeWidth = 3f)
    drawLine(acc.copy(alpha = 0.8f), Offset(x + 26f, y - 90f), Offset(x + 12f, y - 70f), strokeWidth = 3f)
    drawLine(acc.copy(alpha = 0.8f), Offset(x - 20f, y - 56f), Offset(x - 4f, y - 40f), strokeWidth = 3f)
    val pulse = 0.55f + 0.45f * sin(time * 4f)
    val coreCol = if (en.vuln > 0f) Color(0xFFFFE27A) else acc
    val coreR = if (en.vuln > 0f) 20f + pulse * 6f else 12f + pulse * 2f
    drawCircle(coreCol.copy(alpha = if (en.vuln > 0f) 0.5f else 0.25f), radius = coreR + 10f, center = Offset(x, y - 74f))
    drawCircle(coreCol, radius = coreR * 0.6f, center = Offset(x, y - 74f))
    drawCircle(Color(0xFFFFF6D8), radius = coreR * 0.25f, center = Offset(x, y - 74f))
    if (en.vuln > 0f) {
        drawArc(Color(0xFFFFE27A), startAngle = 0f, sweepAngle = 360f * pulse, useCenter = false, topLeft = Offset(x - 26f, y - 100f), size = Size(52f, 52f), style = Stroke(3f))
    }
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

private fun heartPath(cx: Float, cy: Float, s: Float): Path {
    val p = Path()
    p.moveTo(cx, cy + s * 0.85f)
    p.cubicTo(cx - s * 1.25f, cy + s * 0.05f, cx - s * 0.95f, cy - s * 0.95f, cx, cy - s * 0.3f)
    p.cubicTo(cx + s * 0.95f, cy - s * 0.95f, cx + s * 1.25f, cy + s * 0.05f, cx, cy + s * 0.85f)
    p.close()
    return p
}

fun DrawScope.drawHud(e: GameEngine, viewW: Float) {
    val frac = (e.hp / e.hpMax).coerceIn(0f, 1f)
    for (i in 0 until 3) {
        val cx = 30f + i * 34f
        val cy = 26f
        drawPath(heartPath(cx, cy, 13f), Color(0xCC16242A))
        val f = (frac * 3f - i).coerceIn(0f, 1f)
        if (f > 0f) {
            clipRect(cx - 18f, cy - 18f, cx - 18f + 36f * f, cy + 16f) {
                drawPath(heartPath(cx, cy, 13f), Color(0xFFFF4D6D))
            }
            drawCircle(Color(0x88FFFFFF), radius = 2.2f, center = Offset(cx - 4f, cy - 4f))
        }
    }
    drawRoundRect(Color(0xCC0A1418), topLeft = Offset(16f, 46f), size = Size(176f, 10f), cornerRadius = CornerRadius(5f, 5f))
    if (frac > 0f) {
        drawRoundRect(
            Brush.horizontalGradient(listOf(Color(0xFFFF5C7A), Color(0xFFFFB84D))),
            topLeft = Offset(16f, 46f), size = Size(176f * frac, 10f), cornerRadius = CornerRadius(5f, 5f)
        )
    }
    drawCircle(Color(0x44FFD54A), radius = 13f, center = Offset(28f, 80f))
    drawCircle(Color(0xFFFFD54A), radius = 8f, center = Offset(28f, 80f))
    drawCircle(Color(0xFFFFF2B8), radius = 3.4f, center = Offset(25.5f, 77.5f))
    val coinTxt = e.ctl.save.coins.toString() + (if (e.coinsRun > 0) "  (+" + e.coinsRun + ")" else "")
    drawStr(coinTxt, 46f, 87f, 18f, Color(0xFFFFE08A), 0, true)

    val w = e.world
    val title = "WORLD " + w.roman + "  ·  " + e.spec.num + "/10  ·  " + e.spec.title
    drawStr(title, viewW * 0.5f, 98f, 14f, c(w.accent).copy(alpha = 0.9f), 1, true)

    val b = e.boss
    if (b != null && b.alive && b.active) {
        val bw = 300f
        val bx = viewW * 0.5f - bw * 0.5f
        val by = 114f
        drawStr(e.bossName(b.kind), viewW * 0.5f, by, 18f, Color(0xFFFFE6EA), 1, true)
        drawRoundRect(Color(0xCC0A1418), topLeft = Offset(bx - 2f, by + 6f), size = Size(bw + 4f, 16f), cornerRadius = CornerRadius(8f, 8f))
        val bf = (b.hp / b.maxHp).coerceIn(0f, 1f)
        drawRoundRect(
            Brush.horizontalGradient(listOf(Color(0xFFFF5C7A), Color(0xFFFF8A3D))),
            topLeft = Offset(bx, by + 8f), size = Size(bw * bf, 12f), cornerRadius = CornerRadius(6f, 6f)
        )
        drawLine(Color(0xCCFFFFFF), Offset(bx + bw * 0.5f, by + 6f), Offset(bx + bw * 0.5f, by + 22f), strokeWidth = 1.5f)
        if (b.vuln > 0f) {
            drawStr("CORE EXPOSED — STRIKE NOW", viewW * 0.5f, by + 44f, 15f, Color(0xFFFFE27A), 1, true)
        }
    }

    if (e.msg.isNotEmpty() && e.msgTimer > 0f) {
        val a = (e.msgTimer * 2f).coerceIn(0f, 1f)
        val tx = viewW * 0.5f
        val ty = 236f
        val tw = e.msg.length * 13f + 60f
        drawRoundRect(Color(0xAA050B0D).copy(alpha = 0.7f * a), topLeft = Offset(tx - tw * 0.5f, ty - 30f), size = Size(tw, 44f), cornerRadius = CornerRadius(12f, 12f))
        drawStr(e.msg, tx, ty, 28f, c(e.msgColor).copy(alpha = a), 1, true)
    }
}
