package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.sin

private val OUTLINE = Color(0xF00A1418)
private val HILITE = Color(0x99FFFFFF)

fun DrawScope.drawEnemyArt(eng: GameEngine, en: Enemy) {
    val x = en.x
    val y = en.y
    val t = eng.time
    val k = en.kind
    val flash = en.flash > 0f
    val body = if (flash) Color.White else c(k.body)
    val acc = if (flash) Color.White else c(k.accent)
    val eye = c(k.eye)
    val ww = k.w
    val hh = k.h
    if (k.ai != Ai.FLYER && k.ai != Ai.CASTER) {
        drawOval(Color(0x77000000), topLeft = Offset(x - ww * 0.55f, y - 7f), size = Size(ww * 1.1f, 12f))
    }
    if (k.boss) {
        drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.12f), radius = maxOf(ww, hh) * 0.9f, center = Offset(x, y - hh * 0.5f))
        drawCircle(acc.copy(alpha = 0.10f), radius = maxOf(ww, hh) * 0.62f, center = Offset(x, y - hh * 0.5f))
    } else {
        drawCircle(acc.copy(alpha = 0.08f), radius = maxOf(ww, hh) * 0.7f, center = Offset(x, y - hh * 0.45f))
    }
    if (eng.boss === en && eng.bossIntroT > 0f) {
        val p = 1f - eng.bossIntroT
        drawCircle(Color(0xFFFF5C7A).copy(alpha = 0.5f * (1f - p)), radius = hh * (0.7f + p * 0.9f), center = Offset(x, y - hh * 0.5f), style = Stroke(4f * (1f - p * 0.5f)))
    }
    if (drawEnemySprite(eng, en)) {
        // real sprite art drawn; skip the vector fallback body
    } else when (k) {
        EnemyKind.SLIME, EnemyKind.IMP -> drawBlob(en, body, acc, eye)
        EnemyKind.BONE -> drawSkeleton(en, body, acc, eye, false)
        EnemyKind.ASH_ARCHER -> drawSkeleton(en, body, acc, eye, true)
        EnemyKind.WRAITH, EnemyKind.BOG, EnemyKind.FROST -> drawGhost(en, body, acc, eye, t)
        EnemyKind.VINE -> drawVine(en, body, acc, eye, t)
        EnemyKind.BEAST, EnemyKind.MAGMA_HOUND, EnemyKind.SNOW_STALKER, EnemyKind.NIGHT_HOUND -> drawBeast(en, body, acc, eye, t)
        EnemyKind.ICE_GOLEM -> drawIceGolem(en, body, acc, eye)
        EnemyKind.SHADOW_KNIGHT -> drawKnight(en, body, acc, eye, t)
        EnemyKind.VOID_CASTER -> drawCaster(en, body, acc, eye, t)
        EnemyKind.WARDEN, EnemyKind.ROOT_WARDEN, EnemyKind.GLACIAL_SENTINEL -> drawBrute(en, body, acc, eye, t)
        EnemyKind.HOUND, EnemyKind.TWIN_ASH, EnemyKind.FROZEN_TWIN, EnemyKind.SHADOW_CHAMPION -> drawTwinBeast(en, body, acc, eye, t)
        EnemyKind.MARSH_HYDRA -> drawHydra(en, body, acc, eye, t)
        EnemyKind.COLOSSUS, EnemyKind.EMBER_GOLEM, EnemyKind.CITADEL_KEEPER -> drawColossus(en, body, acc, eye, t)
        EnemyKind.DROWNED_OVERLORD -> drawOverlord(en, body, acc, eye, t)
        EnemyKind.MAGMA_TYRANT -> drawTyrant(en, body, acc, eye, t)
        EnemyKind.WINTER_SOVEREIGN -> drawSovereign(en, body, acc, eye, t)
        EnemyKind.SHADOW_WARLORD -> drawWarlord(en, body, acc, eye, t)
        EnemyKind.VESPER -> drawVesperBoss(en, body, acc, eye, t)
        EnemyKind.FINAL -> drawFirstHunter(en, body, acc, eye, t)
        else -> Unit
    }
    if (en.vuln > 0f) {
        val pulse = 0.6f + 0.4f * sin(t * 16f)
        val cy = y - hh * 0.52f
        drawCircle(Color(0x88FFE27A), radius = 18f + pulse * 6f, center = Offset(x, cy))
        drawCircle(Color(0xFFFFE27A), radius = 8f, center = Offset(x, cy))
        drawCircle(Color.White, radius = 3.4f, center = Offset(x, cy))
        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.5f), radius = 26f + pulse * 8f, center = Offset(x, cy), style = Stroke(2f))
    }
}

private fun DrawScope.eyePair(x: Float, y: Float, gap: Float, r: Float, col: Color, look: Float) {
    drawCircle(col.copy(alpha = 0.35f), radius = r * 1.9f, center = Offset(x - gap, y))
    drawCircle(col.copy(alpha = 0.35f), radius = r * 1.9f, center = Offset(x + gap, y))
    drawCircle(col, radius = r, center = Offset(x - gap, y))
    drawCircle(col, radius = r, center = Offset(x + gap, y))
    drawCircle(Color(0xFF08120F), radius = r * 0.45f, center = Offset(x - gap + look, y))
    drawCircle(Color(0xFF08120F), radius = r * 0.45f, center = Offset(x + gap + look, y))
}

private fun DrawScope.drawBlob(en: Enemy, body: Color, acc: Color, eye: Color) {
    val x = en.x
    val y = en.y
    val sq = sin(en.walkT * 9f + en.index) * 2.4f
    val air = if (!en.onGround) 3f else 0f
    val w = en.kind.w
    val h = en.kind.h
    drawOval(OUTLINE, topLeft = Offset(x - w * 0.5f - 2f, y - h - 2f - sq - air), size = Size(w + 4f, h + 4f + sq + air))
    drawOval(acc, topLeft = Offset(x - w * 0.5f, y - h - sq - air), size = Size(w, h + sq + air))
    drawOval(body, topLeft = Offset(x - w * 0.5f + 4f, y - h + 4f - sq - air), size = Size(w - 8f, h - 6f + sq + air))
    drawOval(HILITE.copy(alpha = 0.35f), topLeft = Offset(x - w * 0.28f, y - h + 6f - sq - air), size = Size(w * 0.3f, h * 0.22f))
    eyePair(x, y - h * 0.45f - air, w * 0.17f, 3.6f, eye, en.dir * 1.6f)
}

private fun DrawScope.drawSkeleton(en: Enemy, body: Color, acc: Color, eye: Color, archer: Boolean) {
    val x = en.x
    val y = en.y
    val bob = sin(en.walkT * 8f + en.index) * 1.6f
    val by = y + bob
    val st = sin(en.walkT * 8f) * 4f
    drawRoundRect(acc.copy(alpha = 0.35f), topLeft = Offset(x - 13f, by - 44f), size = Size(26f, 44f), cornerRadius = CornerRadius(10f, 10f))
    drawLine(body, Offset(x - 6f, by - 18f), Offset(x - 7f + st, y), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + 6f, by - 18f), Offset(x + 7f - st, y), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(body, Offset(x, by - 34f), Offset(x, by - 18f), strokeWidth = 5f, cap = StrokeCap.Round)
    var i = 0
    while (i < 3) {
        drawLine(body, Offset(x - 9f, by - 32f + i * 5f), Offset(x + 9f, by - 32f + i * 5f), strokeWidth = 3f, cap = StrokeCap.Round)
        i++
    }
    drawCircle(OUTLINE, radius = 11.5f, center = Offset(x, by - 42f))
    drawCircle(body, radius = 9.5f, center = Offset(x, by - 42f))
    drawRoundRect(body, topLeft = Offset(x - 5f, by - 36f), size = Size(10f, 6f), cornerRadius = CornerRadius(2f, 2f))
    eyePair(x, by - 44f, 4f, 2.6f, eye, en.dir * 1.2f)
    if (archer) {
        val draw = if (en.shootCd < 0.5f) 1f else 0.4f
        drawArc(acc, startAngle = -70f, sweepAngle = 140f, useCenter = false, topLeft = Offset(x + en.dir * 18f - 14f, by - 36f), size = Size(28f, 40f), style = Stroke(3f, cap = StrokeCap.Round))
        drawLine(acc.copy(alpha = draw), Offset(x + en.dir * 8f, by - 28f), Offset(x + en.dir * 26f, by - 28f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        drawCircle(eye.copy(alpha = 0.4f + 0.6f * draw), radius = 3f, center = Offset(x + en.dir * 30f, by - 28f))
    } else {
        val sw = sin(en.walkT * 8f + en.index) * 6f
        drawLine(body, Offset(x + en.dir * 9f, by - 26f), Offset(x + en.dir * (24f + sw * 0.3f), by - 40f), strokeWidth = 3.4f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFFFFF).copy(alpha = 0.6f), Offset(x + en.dir * 12f, by - 28f), Offset(x + en.dir * (22f + sw * 0.3f), by - 38f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawGhost(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val bob = sin(t * 3f + en.index) * 3f
    val cy = en.y - 8f + bob
    val tele = en.shootCd < 0.55f
    val p = Path()
    val w = en.kind.w * 0.5f
    p.moveTo(x - w, cy)
    p.quadraticTo(x - w * 1.15f, cy - 32f, x, cy - 38f)
    p.quadraticTo(x + w * 1.15f, cy - 32f, x + w, cy)
    var i = 0
    while (i < 4) {
        val tx = x + w - i * (w * 0.5f)
        p.quadraticTo(tx - 5f, cy + 11f + sin(t * 6f + i + en.index) * 3f, tx - 10f, cy)
        i++
    }
    p.close()
    drawPath(p, OUTLINE, style = Stroke(6f))
    drawPath(p, acc.copy(alpha = 0.9f))
    drawPath(p, body.copy(alpha = 0.85f))
    drawCircle(Color(0xFF06100F), radius = 9.5f, center = Offset(x, cy - 24f))
    val ec = if (tele) Color(0xFFFFE27A) else eye
    eyePair(x, cy - 24f, 4f, 3.2f, ec, 0f)
    if (tele) {
        val q = 1f - (en.shootCd / 0.55f).coerceIn(0f, 1f)
        drawCircle(ec.copy(alpha = 0.4f + 0.3f * q), radius = 6f + q * 12f, center = Offset(x, cy - 10f))
        drawCircle(ec.copy(alpha = 0.7f * (1f - q * 0.5f)), radius = 18f + q * 16f, center = Offset(x, cy - 16f), style = Stroke(2.5f))
    }
}

private fun DrawScope.drawVine(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    var i = 0
    while (i < 3) {
        val lx = x - w * 0.4f + i * w * 0.4f
        val sway = sin(en.walkT * 7f + i) * 3f
        drawLine(body, Offset(lx, y - 6f), Offset(lx + sway, y + 2f), strokeWidth = 5f, cap = StrokeCap.Round)
        i++
    }
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.5f - 2f, y - h - 2f), size = Size(w + 4f, h), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.5f, y - h), size = Size(w, h), cornerRadius = CornerRadius(11f, 11f))
    drawRoundRect(acc.copy(alpha = 0.55f), topLeft = Offset(x - w * 0.34f, y - h + 5f), size = Size(w * 0.68f, 6f), cornerRadius = CornerRadius(3f, 3f))
    eyePair(x, y - h * 0.62f, w * 0.2f, 3f, eye, 0f)
    val sw = sin(t * 4f + en.index) * 0.5f
    drawLine(acc, Offset(x + en.dir * w * 0.5f, y - h * 0.7f), Offset(x + en.dir * (w * 0.9f + 10f), y - h * 0.34f + sw * 12f), strokeWidth = 3.4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBeast(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val h = en.kind.h
    val w = en.kind.w
    val bob = if (en.state == 2) 0f else sin(en.walkT * 13f + en.index) * 2f
    val crouch = if (en.state == 1) 4f else 0f
    val by = y + bob
    val st = if (en.state == 2) 6f else sin(en.walkT * 15f) * 5f
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.5f - 2f, by - h * 0.78f + crouch - 2f), size = Size(w + 4f, h * 0.52f + 4f), cornerRadius = CornerRadius(16f, 16f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.5f, by - h * 0.78f + crouch), size = Size(w, h * 0.52f), cornerRadius = CornerRadius(15f, 15f))
    drawRoundRect(acc.copy(alpha = 0.5f), topLeft = Offset(x - w * 0.34f, by - h * 0.76f + crouch), size = Size(w * 0.68f, 5f), cornerRadius = CornerRadius(2.5f, 2.5f))
    val legY = by - h * 0.28f + crouch
    drawLine(body, Offset(x - w * 0.32f + st, legY), Offset(x - w * 0.38f + st * 1.4f, by), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(body, Offset(x - w * 0.06f - st, legY), Offset(x - w * 0.02f - st * 1.4f, by), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + w * 0.18f + st, legY), Offset(x + w * 0.14f + st * 1.4f, by), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + w * 0.42f - st, legY), Offset(x + w * 0.46f - st * 1.4f, by), strokeWidth = 6f, cap = StrokeCap.Round)
    val hx = x + en.dir * w * 0.42f
    val hy = by - h * 0.82f + crouch
    drawRoundRect(OUTLINE, topLeft = Offset(hx - w * 0.24f - 2f, hy - h * 0.24f - 2f), size = Size(w * 0.48f + 4f, h * 0.34f + 4f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(body, topLeft = Offset(hx - w * 0.24f, hy - h * 0.24f), size = Size(w * 0.48f, h * 0.34f), cornerRadius = CornerRadius(9f, 9f))
    val horn = Path()
    horn.moveTo(hx - w * 0.18f, hy - h * 0.22f)
    horn.lineTo(hx - w * 0.3f, hy - h * 0.46f)
    horn.lineTo(hx - w * 0.06f, hy - h * 0.28f)
    horn.close()
    drawPath(horn, acc)
    val horn2 = Path()
    horn2.moveTo(hx + w * 0.18f, hy - h * 0.22f)
    horn2.lineTo(hx + w * 0.3f, hy - h * 0.46f)
    horn2.lineTo(hx + w * 0.06f, hy - h * 0.28f)
    horn2.close()
    drawPath(horn2, acc)
    eyePair(hx, hy - h * 0.04f, w * 0.1f, 2.8f, eye, en.dir * 1.4f)
    drawLine(acc.copy(alpha = 0.8f), Offset(x - en.dir * w * 0.5f, by - h * 0.6f + crouch), Offset(x - en.dir * (w * 0.5f + 14f), by - h * 0.85f + sin(t * 7f) * 4f + crouch), strokeWidth = 4f, cap = StrokeCap.Round)
    if (en.state == 1) {
        val fl = 0.55f + 0.45f * sin(t * 26f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.20f * fl), radius = 50f, center = Offset(x, by - h * 0.5f))
    }
}

private fun DrawScope.drawIceGolem(en: Enemy, body: Color, acc: Color, eye: Color) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val st = sin(en.walkT * 5f) * 3f
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.42f - 2f, y - h * 0.86f - 2f), size = Size(w * 0.84f + 4f, h * 0.86f + 4f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.42f, y - h * 0.86f), size = Size(w * 0.84f, h * 0.86f), cornerRadius = CornerRadius(13f, 13f))
    var i = 0
    while (i < 3) {
        val sx = x - w * 0.3f + i * w * 0.3f
        val p = Path()
        p.moveTo(sx - 7f, y - h * 0.82f)
        p.lineTo(sx, y - h * 0.82f - 16f - i * 6f)
        p.lineTo(sx + 7f, y - h * 0.82f)
        p.close()
        drawPath(p, acc.copy(alpha = 0.85f))
        i++
    }
    drawRoundRect(acc.copy(alpha = 0.4f), topLeft = Offset(x - w * 0.3f, y - h * 0.5f), size = Size(w * 0.6f, 6f), cornerRadius = CornerRadius(3f, 3f))
    drawLine(body, Offset(x - w * 0.28f + st, y - h * 0.3f), Offset(x - w * 0.3f + st, y), strokeWidth = 13f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + w * 0.28f - st, y - h * 0.3f), Offset(x + w * 0.3f - st, y), strokeWidth = 13f, cap = StrokeCap.Round)
    eyePair(x, y - h * 0.74f, w * 0.14f, 3.4f, eye, en.dir * 1.4f)
}

private fun DrawScope.drawKnight(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val st = sin(en.walkT * 9f) * 3f
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.3f - 2f, y - h - 2f), size = Size(w * 0.6f + 4f, h + 4f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.3f, y - h), size = Size(w * 0.6f, h), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(acc.copy(alpha = 0.5f), topLeft = Offset(x - w * 0.22f, y - h + 5f), size = Size(w * 0.44f, 7f), cornerRadius = CornerRadius(3f, 3f))
    drawLine(body, Offset(x - w * 0.16f + st, y - h * 0.34f), Offset(x - w * 0.18f + st, y), strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + w * 0.16f - st, y - h * 0.34f), Offset(x + w * 0.18f - st, y), strokeWidth = 9f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFF06100F), topLeft = Offset(x - w * 0.2f, y - h * 0.84f), size = Size(w * 0.4f, 9f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(eye.copy(alpha = 0.9f), topLeft = Offset(x - w * 0.16f, y - h * 0.82f), size = Size(w * 0.32f, 4f), cornerRadius = CornerRadius(2f, 2f))
    val sw = sin(t * 2.4f) * 6f
    drawLine(Color(0xFFDDE6EA), Offset(x + en.dir * w * 0.34f, y - h * 0.5f), Offset(x + en.dir * w * 0.34f, y - h * 1.16f + sw), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(acc, Offset(x + en.dir * w * 0.34f, y - h * 0.5f), Offset(x + en.dir * w * 0.34f, y - h * 1.1f + sw), strokeWidth = 2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCaster(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val cy = en.y
    val w = en.kind.w
    val h = en.kind.h
    val bob = sin(t * 2.6f) * 3f
    val p = Path()
    p.moveTo(x - w * 0.42f, cy + bob)
    p.quadraticTo(x - w * 0.55f, cy - h * 0.7f + bob, x, cy - h + bob)
    p.quadraticTo(x + w * 0.55f, cy - h * 0.7f + bob, x + w * 0.42f, cy + bob)
    p.close()
    drawPath(p, OUTLINE, style = Stroke(6f))
    drawPath(p, body)
    drawPath(p, acc.copy(alpha = 0.85f), style = Stroke(2f))
    drawCircle(Color(0xFF06100F), radius = 10f, center = Offset(x, cy - h * 0.72f + bob))
    eyePair(x, cy - h * 0.72f + bob, 3.4f, 2.6f, eye, 0f)
    val charge = 1f - (en.shootCd / 2f).coerceIn(0f, 1f)
    drawCircle(acc.copy(alpha = 0.25f + 0.45f * charge), radius = 7f + charge * 9f, center = Offset(x, cy - h * 0.42f + bob))
    drawCircle(eye.copy(alpha = 0.8f), radius = 3.4f, center = Offset(x, cy - h * 0.42f + bob))
    drawCircle(acc.copy(alpha = 0.12f), radius = 34f, center = Offset(x, cy - h * 0.5f + bob))
}

private fun DrawScope.drawBrute(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val tele = en.state == 1
    val tp = if (tele) (1f - (en.timer / 0.55f).coerceIn(0f, 1f)) else 0f
    val st = if (en.state == 0) sin(en.walkT * 8f) * 3.5f else 0f
    drawRoundRect(body, topLeft = Offset(x - w * 0.34f + st, y - h * 0.3f), size = Size(w * 0.26f, h * 0.3f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(body, topLeft = Offset(x + w * 0.08f - st, y - h * 0.3f), size = Size(w * 0.26f, h * 0.3f), cornerRadius = CornerRadius(5f, 5f))
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.44f - 2f, y - h * 0.86f - 2f), size = Size(w * 0.88f + 4f, h * 0.6f + 4f), cornerRadius = CornerRadius(11f, 11f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.44f, y - h * 0.86f), size = Size(w * 0.88f, h * 0.6f), cornerRadius = CornerRadius(10f, 10f))
    drawRoundRect(acc.copy(alpha = 0.45f), topLeft = Offset(x - w * 0.3f, y - h * 0.8f), size = Size(w * 0.6f, 9f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.22f, y - h * 1.06f), size = Size(w * 0.44f, h * 0.22f), cornerRadius = CornerRadius(8f, 8f))
    val ey = if (tele || en.vuln > 0f) Color(0xFFFFE27A) else eye
    drawRoundRect(ey.copy(alpha = 0.45f), topLeft = Offset(x - w * 0.18f + en.dir * 2f, y - h * 1.0f), size = Size(w * 0.36f, 9f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(ey, topLeft = Offset(x - w * 0.14f + en.dir * 2f, y - h * 0.98f), size = Size(w * 0.28f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(acc.copy(alpha = 0.85f), topLeft = Offset(x + en.dir * w * 0.44f - 11f, y - h * 0.8f - 10f * tp), size = Size(22f, h * 0.5f), cornerRadius = CornerRadius(8f, 8f))
    val swing = if (tele) -18f * tp else 0f
    drawLine(Color(0xFFB8C6CC), Offset(x - en.dir * w * 0.34f, y - h * 0.68f), Offset(x - en.dir * (w * 0.6f + swing * 0.4f), y - h * 0.3f + swing * 0.4f), strokeWidth = 9f, cap = StrokeCap.Round)
    drawRoundRect(acc, topLeft = Offset(x - en.dir * (w * 0.7f + swing * 0.4f) - 9f, y - h * 0.16f + swing * 0.4f), size = Size(18f, 16f), cornerRadius = CornerRadius(4f, 4f))
    if (tele) {
        val fl = 0.55f + 0.45f * sin(t * 24f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.18f * fl), radius = 62f, center = Offset(x, y - h * 0.5f))
        drawOval(Color(0xFFFF7A3C).copy(alpha = 0.45f * fl), topLeft = Offset(x - 150f, GROUND_Y - 8f), size = Size(110f, 12f))
        drawOval(Color(0xFFFF7A3C).copy(alpha = 0.45f * fl), topLeft = Offset(x + 40f, GROUND_Y - 8f), size = Size(110f, 12f))
    }
}

private fun DrawScope.drawTwinBeast(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val tele = en.state == 1
    val leap = en.state == 2
    val bob = if (leap) 0f else sin(en.walkT * 14f + en.index) * 2f
    val crouch = if (tele) 4f else 0f
    val by = y + bob
    val st = if (leap) 6f else sin(en.walkT * 16f) * 5f
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.48f - 2f, by - h * 0.76f + crouch - 2f), size = Size(w * 0.9f + 4f, h * 0.6f + 4f), cornerRadius = CornerRadius(16f, 16f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.48f, by - h * 0.76f + crouch), size = Size(w * 0.9f, h * 0.56f), cornerRadius = CornerRadius(15f, 15f))
    var i = 0
    while (i < 4) {
        val sxp = x - w * 0.3f + i * w * 0.2f
        val p = Path()
        p.moveTo(sxp - 5f, by - h * 0.76f + crouch)
        p.lineTo(sxp, by - h * 0.96f - (i % 2) * 4f + crouch)
        p.lineTo(sxp + 5f, by - h * 0.76f + crouch)
        p.close()
        drawPath(p, acc.copy(alpha = 0.9f))
        i++
    }
    drawLine(body, Offset(x - w * 0.34f + st, by - h * 0.28f + crouch), Offset(x - w * 0.4f + st * 1.3f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x - w * 0.05f - st, by - h * 0.28f + crouch), Offset(x - w * 0.02f - st * 1.3f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + w * 0.2f + st, by - h * 0.28f + crouch), Offset(x + w * 0.16f + st * 1.3f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(body, Offset(x + w * 0.42f - st, by - h * 0.28f + crouch), Offset(x + w * 0.44f - st * 1.3f, by), strokeWidth = 7f, cap = StrokeCap.Round)
    var side = -1
    while (side <= 1) {
        val hx = x + side * w * 0.34f + en.dir * 8f
        val hy = by - h * 0.8f + crouch
        drawRoundRect(body, topLeft = Offset(hx - 14f, hy - 13f), size = Size(28f, 22f), cornerRadius = CornerRadius(8f, 8f))
        drawRoundRect(acc.copy(alpha = 0.85f), topLeft = Offset(hx - 14f, hy - 13f), size = Size(28f, 22f), cornerRadius = CornerRadius(8f, 8f), style = Stroke(1.6f))
        drawRoundRect(body, topLeft = Offset(hx + (if (side > 0) 8f else -22f) + en.dir * 6f, hy - 2f), size = Size(15f, 9f), cornerRadius = CornerRadius(4f, 4f))
        eyePair(hx + en.dir * 5f, hy - 4f, 4.4f, 2.6f, if (tele) Color(0xFFFFE27A) else eye, en.dir * 1.2f)
        side += 2
    }
    drawLine(acc.copy(alpha = 0.8f), Offset(x - w * 0.48f, by - h * 0.6f + crouch), Offset(x - w * 0.48f - 16f, by - h * 0.9f + sin(t * 7f) * 4f + crouch), strokeWidth = 4f, cap = StrokeCap.Round)
    if (tele) {
        val fl = 0.55f + 0.45f * sin(t * 26f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.2f * fl), radius = 56f, center = Offset(x, by - h * 0.5f))
        drawLine(Color(0xFFFF7A3C).copy(alpha = 0.5f * fl), Offset(x + en.dir * 30f, GROUND_Y - 6f), Offset(x + en.dir * 110f, GROUND_Y - 6f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawHydra(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.5f - 2f, y - h * 0.5f - 2f), size = Size(w + 4f, h * 0.5f + 4f), cornerRadius = CornerRadius(20f, 20f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.5f, y - h * 0.5f), size = Size(w, h * 0.5f), cornerRadius = CornerRadius(19f, 19f))
    var i = -1
    while (i <= 1) {
        val nx = x + i * w * 0.28f
        val sway = sin(t * 2.2f + i) * 8f
        val top = y - h * 0.95f + kotlin.math.abs(i) * 10f
        drawLine(OUTLINE, Offset(nx, y - h * 0.4f), Offset(nx + sway, top), strokeWidth = 13f, cap = StrokeCap.Round)
        drawLine(body, Offset(nx, y - h * 0.4f), Offset(nx + sway, top), strokeWidth = 9f, cap = StrokeCap.Round)
        drawCircle(body, radius = 12f, center = Offset(nx + sway, top - 4f))
        drawCircle(OUTLINE, radius = 12f, center = Offset(nx + sway, top - 4f), style = Stroke(2f))
        eyePair(nx + sway + en.dir * 4f, top - 5f, 4f, 2.4f, eye, en.dir.toFloat())
        i++
    }
    drawOval(acc.copy(alpha = 0.35f), topLeft = Offset(x - w * 0.4f, y - h * 0.42f), size = Size(w * 0.8f, 10f))
}

private fun DrawScope.drawColossus(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val enraged = en.phase == 1
    val core = if (enraged) Color(0xFFFF5C7A) else acc
    val tele = en.state == 1 || en.state == 2
    val st = if (en.state == 0) sin(en.walkT * 5f) * 3f else 0f
    val lift = if (en.state == 1) -22f * (1f - (en.timer / 0.5f).coerceIn(0f, 1f)) else 0f
    drawRoundRect(body, topLeft = Offset(x - w * 0.38f + st, y - h * 0.34f), size = Size(w * 0.3f, h * 0.34f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(body, topLeft = Offset(x + w * 0.08f - st, y - h * 0.34f), size = Size(w * 0.3f, h * 0.34f), cornerRadius = CornerRadius(8f, 8f))
    drawRoundRect(lerp(body, Color.White, 0.12f), topLeft = Offset(x - w * 0.58f, y - h * 0.82f + lift), size = Size(w * 0.2f, h * 0.5f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(lerp(body, Color.White, 0.12f), topLeft = Offset(x + w * 0.38f, y - h * 0.82f + lift), size = Size(w * 0.2f, h * 0.5f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.42f - 2f, y - h * 0.88f - 2f), size = Size(w * 0.84f + 4f, h * 0.6f + 4f), cornerRadius = CornerRadius(13f, 13f))
    drawRoundRect(lerp(body, Color.White, 0.06f), topLeft = Offset(x - w * 0.42f, y - h * 0.88f), size = Size(w * 0.84f, h * 0.6f), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.14f, y - h * 1.06f), size = Size(w * 0.28f, h * 0.2f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(core, topLeft = Offset(x - w * 0.1f + en.dir * 2f, y - h * 1.0f), size = Size(w * 0.2f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawLine(core.copy(alpha = 0.8f), Offset(x - w * 0.26f, y - h * 0.66f), Offset(x - w * 0.14f, y - h * 0.54f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(core.copy(alpha = 0.8f), Offset(x + w * 0.24f, y - h * 0.7f), Offset(x + w * 0.1f, y - h * 0.56f), strokeWidth = 3f, cap = StrokeCap.Round)
    val pulse = 0.55f + 0.45f * sin(t * 4f)
    val r = if (en.vuln > 0f) 18f + pulse * 6f else 11f + pulse * 2f
    drawCircle(core.copy(alpha = 0.3f), radius = r + 10f, center = Offset(x, y - h * 0.6f))
    drawCircle(core, radius = r * 0.6f, center = Offset(x, y - h * 0.6f))
    drawCircle(Color(0xFFFFF6D8), radius = r * 0.25f, center = Offset(x, y - h * 0.6f))
    if (en.vuln > 0f) {
        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.35f), radius = 26f + pulse * 8f, center = Offset(x, y - h * 0.6f), style = Stroke(2.5f))
    }
    if (tele) {
        val fl = 0.55f + 0.45f * sin(t * 24f)
        drawCircle(Color(0xFFFFB84D).copy(alpha = 0.16f * fl), radius = 70f, center = Offset(x, y - h * 0.5f))
    }
}

private fun DrawScope.drawOverlord(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val bob = sin(t * 1.8f) * 3f
    val top = y - h
    val p = Path()
    p.moveTo(x - w * 0.46f, y)
    p.quadraticTo(x - w * 0.56f, top + h * 0.3f + bob, x, top + bob)
    p.quadraticTo(x + w * 0.56f, top + h * 0.3f + bob, x + w * 0.46f, y)
    var i = 0
    while (i < 4) {
        val tx = x + w * 0.46f - i * w * 0.23f
        p.quadraticTo(tx - 8f, y + 10f + sin(t * 4f + i) * 6f, tx - 16f, y)
        i++
    }
    p.close()
    drawPath(p, OUTLINE, style = Stroke(7f))
    drawPath(p, body)
    drawPath(p, acc.copy(alpha = 0.8f), style = Stroke(2.5f))
    i = 0
    while (i < 5) {
        val cx2 = x - w * 0.3f + i * w * 0.15f
        val p2 = Path()
        p2.moveTo(cx2 - 5f, top + 14f + bob)
        p2.lineTo(cx2, top - 12f - (i % 3) * 10f + bob)
        p2.lineTo(cx2 + 5f, top + 14f + bob)
        p2.close()
        drawPath(p2, acc.copy(alpha = 0.85f))
        i++
    }
    drawCircle(Color(0xFF06100F), radius = 16f, center = Offset(x, top + h * 0.2f + bob))
    eyePair(x, top + h * 0.19f + bob, 6f, 3.6f, eye, 0f)
    i = 0
    while (i < 6) {
        val a = i * 1.05f + t * 1.2f
        drawCircle(acc.copy(alpha = 0.25f), radius = 22f, center = Offset(x + kotlin.math.cos(a) * w * 0.7f, y - h * 0.5f + sin(a) * 34f))
        drawCircle(eye.copy(alpha = 0.8f), radius = 4f, center = Offset(x + kotlin.math.cos(a) * w * 0.7f, y - h * 0.5f + sin(a) * 34f))
        i++
    }
    drawOval(acc.copy(alpha = 0.22f), topLeft = Offset(x - w * 0.6f, y - 12f), size = Size(w * 1.2f, 18f))
}

private fun DrawScope.drawTyrant(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val st = if (en.state == 0) sin(en.walkT * 4f) * 3f else 0f
    drawRoundRect(body, topLeft = Offset(x - w * 0.4f + st, y - h * 0.36f), size = Size(w * 0.32f, h * 0.36f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(body, topLeft = Offset(x + w * 0.08f - st, y - h * 0.36f), size = Size(w * 0.32f, h * 0.36f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.44f - 2f, y - h * 0.88f - 2f), size = Size(w * 0.88f + 4f, h * 0.58f + 4f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.44f, y - h * 0.88f), size = Size(w * 0.88f, h * 0.58f), cornerRadius = CornerRadius(13f, 13f))
    var i = 0
    while (i < 4) {
        val vx = x - w * 0.3f + i * w * 0.2f
        val pulse = 0.5f + 0.5f * sin(t * 3f + i)
        drawLine(acc.copy(alpha = 0.4f + 0.4f * pulse), Offset(vx, y - h * 0.82f), Offset(vx + 6f, y - h * 0.36f), strokeWidth = 3f, cap = StrokeCap.Round)
        i++
    }
    drawRoundRect(body, topLeft = Offset(x - w * 0.2f, y - h * 1.04f), size = Size(w * 0.4f, h * 0.18f), cornerRadius = CornerRadius(7f, 7f))
    val horn = Path()
    horn.moveTo(x - w * 0.2f, y - h * 1.0f)
    horn.lineTo(x - w * 0.34f, y - h * 1.2f)
    horn.lineTo(x - w * 0.06f, y - h * 1.04f)
    horn.close()
    drawPath(horn, acc)
    val horn2 = Path()
    horn2.moveTo(x + w * 0.2f, y - h * 1.0f)
    horn2.lineTo(x + w * 0.34f, y - h * 1.2f)
    horn2.lineTo(x + w * 0.06f, y - h * 1.04f)
    horn2.close()
    drawPath(horn2, acc)
    drawRoundRect(eye.copy(alpha = 0.9f), topLeft = Offset(x - w * 0.16f, y - h * 0.98f), size = Size(w * 0.32f, 5f), cornerRadius = CornerRadius(2.5f, 2.5f))
    drawCircle(body, radius = 13f, center = Offset(x - w * 0.52f, y - h * 0.42f))
    drawCircle(body, radius = 13f, center = Offset(x + w * 0.52f, y - h * 0.42f))
    drawCircle(acc.copy(alpha = 0.6f), radius = 6f, center = Offset(x - w * 0.52f, y - h * 0.42f))
    drawCircle(acc.copy(alpha = 0.6f), radius = 6f, center = Offset(x + w * 0.52f, y - h * 0.42f))
    drawOval(acc.copy(alpha = 0.18f), topLeft = Offset(x - w * 0.6f, y - 12f), size = Size(w * 1.2f, 18f))
}

private fun DrawScope.drawSovereign(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val bob = sin(t * 1.4f) * 4f
    val top = y - h
    val p = Path()
    p.moveTo(x - w * 0.44f, y)
    p.quadraticTo(x - w * 0.5f, top + h * 0.4f + bob, x, top + bob)
    p.quadraticTo(x + w * 0.5f, top + h * 0.4f + bob, x + w * 0.44f, y)
    p.close()
    drawPath(p, OUTLINE, style = Stroke(7f))
    drawPath(p, body)
    drawPath(p, acc.copy(alpha = 0.85f), style = Stroke(2.5f))
    var i = 0
    while (i < 5) {
        val cx2 = x - w * 0.26f + i * w * 0.13f
        val p2 = Path()
        p2.moveTo(cx2 - 5f, top + 16f + bob)
        p2.lineTo(cx2, top - 16f - (if (i == 2) 12f else 0f) + bob)
        p2.lineTo(cx2 + 5f, top + 16f + bob)
        p2.close()
        drawPath(p2, Color(0xDDEAF7FF))
        i++
    }
    drawCircle(Color(0xFF06100F), radius = 14f, center = Offset(x, top + h * 0.22f + bob))
    eyePair(x, top + h * 0.21f + bob, 5f, 3.2f, eye, 0f)
    drawLine(Color(0xFFDDE6EA), Offset(x + en.dir * w * 0.46f, y), Offset(x + en.dir * w * 0.46f, top + 10f + bob), strokeWidth = 5f, cap = StrokeCap.Round)
    val pulse = 0.5f + 0.5f * sin(t * 3.2f)
    drawCircle(acc.copy(alpha = 0.3f + 0.3f * pulse), radius = 16f + pulse * 4f, center = Offset(x + en.dir * w * 0.46f, top + 6f + bob))
    drawCircle(eye, radius = 5f, center = Offset(x + en.dir * w * 0.46f, top + 6f + bob))
    i = 0
    while (i < 8) {
        val a = i * 0.8f + t * 0.9f
        drawCircle(Color(0xCCEAF7FF), radius = 2.4f, center = Offset(x + kotlin.math.cos(a) * w * 0.62f, y - h * 0.55f + sin(a * 1.3f) * 46f))
        i++
    }
    drawOval(acc.copy(alpha = 0.2f), topLeft = Offset(x - w * 0.6f, y - 12f), size = Size(w * 1.2f, 18f))
}

private fun DrawScope.drawWarlord(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val enraged = en.phase > 0
    val st = if (en.state == 0) sin(en.walkT * 6f) * 3f else 0f
    drawRoundRect(body, topLeft = Offset(x - w * 0.34f + st, y - h * 0.34f), size = Size(w * 0.26f, h * 0.34f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(body, topLeft = Offset(x + w * 0.08f - st, y - h * 0.34f), size = Size(w * 0.26f, h * 0.34f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.4f - 2f, y - h * 0.86f - 2f), size = Size(w * 0.8f + 4f, h * 0.56f + 4f), cornerRadius = CornerRadius(12f, 12f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.4f, y - h * 0.86f), size = Size(w * 0.8f, h * 0.56f), cornerRadius = CornerRadius(11f, 11f))
    drawRoundRect(acc.copy(alpha = 0.5f), topLeft = Offset(x - w * 0.26f, y - h * 0.8f), size = Size(w * 0.52f, 8f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.18f, y - h * 1.02f), size = Size(w * 0.36f, h * 0.18f), cornerRadius = CornerRadius(6f, 6f))
    var i = 0
    while (i < 3) {
        val sx = x - w * 0.12f + i * w * 0.12f
        val p = Path()
        p.moveTo(sx - 4f, y - h * 1.0f)
        p.lineTo(sx, y - h * 1.16f)
        p.lineTo(sx + 4f, y - h * 1.0f)
        p.close()
        drawPath(p, acc)
        i++
    }
    drawRoundRect(eye.copy(alpha = if (enraged) 1f else 0.85f), topLeft = Offset(x - w * 0.14f, y - h * 0.96f), size = Size(w * 0.28f, 5f), cornerRadius = CornerRadius(2.5f, 2f))
    val sw = sin(t * 2f) * 8f
    drawLine(Color(0xFFDDE6EA), Offset(x - w * 0.4f, y - h * 0.6f), Offset(x - w * 0.66f, y - h * 1.1f + sw), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(Color(0xFFDDE6EA), Offset(x + w * 0.4f, y - h * 0.6f), Offset(x + w * 0.66f, y - h * 1.1f - sw), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(acc.copy(alpha = 0.7f), Offset(x - w * 0.4f, y - h * 0.6f), Offset(x - w * 0.66f, y - h * 1.1f + sw), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(acc.copy(alpha = 0.7f), Offset(x + w * 0.4f, y - h * 0.6f), Offset(x + w * 0.66f, y - h * 1.1f - sw), strokeWidth = 2f, cap = StrokeCap.Round)
    drawOval(Color(0xFFB07CFF).copy(alpha = 0.22f), topLeft = Offset(x - w * 0.6f, y - 12f), size = Size(w * 1.2f, 18f))
}

private fun DrawScope.drawVesperBoss(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val bob = sin(t * 2.6f) * 5f
    val top = y - h
    val p = Path()
    p.moveTo(x - w * 0.34f, y)
    p.quadraticTo(x - w * 0.42f, top + h * 0.4f + bob, x, top + bob)
    p.quadraticTo(x + w * 0.42f, top + h * 0.4f + bob, x + w * 0.34f, y)
    var i = 0
    while (i < 4) {
        val tx = x + w * 0.34f - i * w * 0.17f
        p.quadraticTo(tx - 6f, y + 12f + sin(t * 5f + i) * 7f, tx - 12f, y)
        i++
    }
    p.close()
    drawPath(p, OUTLINE, style = Stroke(7f))
    drawPath(p, body)
    drawPath(p, acc.copy(alpha = 0.9f), style = Stroke(2.5f))
    drawCircle(Color(0xFF05090B), radius = 15f, center = Offset(x, top + h * 0.2f + bob))
    eyePair(x, top + h * 0.19f + bob, 5.5f, 3.6f, eye, 0f)
    val sw = sin(t * 3f) * 10f
    drawLine(Color(0xFFFFE6EA), Offset(x + en.dir * w * 0.3f, y - h * 0.55f), Offset(x + en.dir * w * 0.62f, top + h * 0.1f + sw), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(eye, Offset(x + en.dir * w * 0.3f, y - h * 0.55f), Offset(x + en.dir * w * 0.62f, top + h * 0.1f + sw), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawCircle(Color(0x66FF4D5E), radius = 60f, center = Offset(x, y - h * 0.5f))
}

private fun DrawScope.drawFirstHunter(en: Enemy, body: Color, acc: Color, eye: Color, t: Float) {
    val x = en.x
    val y = en.y
    val w = en.kind.w
    val h = en.kind.h
    val phase = en.phase
    val st = if (en.state == 0) sin(en.walkT * 6f) * 4f else 0f
    drawRoundRect(body, topLeft = Offset(x - w * 0.32f + st, y - h * 0.36f), size = Size(w * 0.28f, h * 0.36f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(body, topLeft = Offset(x + w * 0.04f - st, y - h * 0.36f), size = Size(w * 0.28f, h * 0.36f), cornerRadius = CornerRadius(9f, 9f))
    drawRoundRect(OUTLINE, topLeft = Offset(x - w * 0.42f - 2f, y - h * 0.88f - 2f), size = Size(w * 0.84f + 4f, h * 0.6f + 4f), cornerRadius = CornerRadius(14f, 14f))
    drawRoundRect(body, topLeft = Offset(x - w * 0.42f, y - h * 0.88f), size = Size(w * 0.84f, h * 0.6f), cornerRadius = CornerRadius(13f, 13f))
    var i = 0
    while (i < 5) {
        val col = c(Content.world(i).accent)
        val sx = x - w * 0.3f + i * w * 0.15f
        drawLine(col.copy(alpha = 0.85f), Offset(sx, y - h * 0.84f), Offset(sx + 4f, y - h * 0.34f), strokeWidth = 3f, cap = StrokeCap.Round)
        i++
    }
    drawRoundRect(body, topLeft = Offset(x - w * 0.19f, y - h * 1.04f), size = Size(w * 0.38f, h * 0.18f), cornerRadius = CornerRadius(7f, 7f))
    i = 0
    while (i < 5) {
        val cx2 = x - w * 0.16f + i * w * 0.08f
        val p = Path()
        p.moveTo(cx2 - 4f, y - h * 1.02f)
        p.lineTo(cx2, y - h * 1.2f + (if (i == 2) -10f else 0f))
        p.lineTo(cx2 + 4f, y - h * 1.02f)
        p.close()
        drawPath(p, c(Content.world(i).accent))
        i++
    }
    drawRoundRect(eye.copy(alpha = 0.95f), topLeft = Offset(x - w * 0.15f, y - h * 0.98f), size = Size(w * 0.3f, 6f), cornerRadius = CornerRadius(3f, 3f))
    val wc = c(Content.world(phase.coerceIn(0, 4)).accent)
    drawCircle(wc.copy(alpha = 0.16f), radius = 74f + sin(t * 3f) * 6f, center = Offset(x, y - h * 0.55f))
    val sw = sin(t * 2.2f) * 9f
    drawLine(Color(0xFFFFF0A8), Offset(x + en.dir * w * 0.4f, y - h * 0.6f), Offset(x + en.dir * w * 0.72f, y - h * 1.2f + sw), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(wc, Offset(x + en.dir * w * 0.4f, y - h * 0.6f), Offset(x + en.dir * w * 0.72f, y - h * 1.2f + sw), strokeWidth = 3f, cap = StrokeCap.Round)
    drawOval(Color(0xFFFF5C7A).copy(alpha = 0.2f), topLeft = Offset(x - w * 0.6f, y - 12f), size = Size(w * 1.2f, 18f))
}
