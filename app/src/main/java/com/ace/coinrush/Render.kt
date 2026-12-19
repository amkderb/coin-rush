package com.ace.coinrush

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

fun c(v: Long): Color = Color(v.toInt())

private fun modf(a: Float, b: Float): Float {
    var r = a % b
    if (r < 0f) r += b
    return r
}

class RenderCache {
    var vigW = -1f
    var vig: Brush? = null
    var shownCoins = -1f
    var coinPop = 0f
    var lastTime = -1f
    var lastCoinTarget = -1
    var coinShown = -1
    var coinRun = -1
    var coinText = ""
    var titleId = -1
    var titleText = ""
}

fun DrawScope.drawGame(e: GameEngine, cache: RenderCache) {
    // Defensive: read the per-tick snapshot state here too, so this draw scope invalidates
    // on every simulation tick no matter which caller invokes it.
    val frameTick = e.tick
    if (frameTick < 0) return
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    val sy = if (shake > 0f) (cos(e.time * 83f) * 0.6f + cos(e.time * 127f) * 0.4f) * 0.6f * shake else 0f
    scale(sc, sc, pivot = Offset.Zero) {
        pxBackdrop(e.spec.world, e.camFocus, viewW)
        pxMotes(e.spec.world, e.time, viewW, camX, 22)
        translate(-camX + floor(sx), floor(sy)) {
            drawWorld(e, camX, viewW)
        }
        drawCoinFlies(e, camX)
        if (e.hitFlash > 0f) {
            val mul = if (e.ctl.save.reduceFlash) 0.22f else 1f
            val a = (e.hitFlash * 110f * mul).toInt().coerceIn(0, 130)
            drawRect(Color(255, 255, 255, a), topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
        }
        if (e.pFlash > 0f) {
            val mul = if (e.ctl.save.reduceFlash) 0.3f else 1f
            val a = (e.pFlash * 70f * mul).toInt().coerceIn(0, 80)
            drawRect(Color(255, 40, 60, a), topLeft = Offset.Zero, size = Size(viewW, VIEW_H))
        }
    }
}

private fun DrawScope.drawWorld(e: GameEngine, camX: Float, viewW: Float) {
    val left = camX - 60f
    val right = camX + viewW + 60f
    val wid = e.spec.world
    val w = e.world
    var i = 0
    while (i < e.solids.size) {
        val s = e.solids[i]
        if (s.x + s.w >= left && s.x <= right) {
            if (s.h > 30f) pxGround(s, wid) else pxPlatform(s, wid)
        }
        i++
    }
    drawHazards(e, left, right)
    drawBreakables(e, left, right)
    drawThrown(e, w, left, right)
    drawCheckpoints(e, left, right)
    drawExit(e, left, right)
    drawCoins(e, left, right)
    drawShots(e, left, right)
    i = 0
    while (i < e.enemies.size) {
        val en = e.enemies[i]
        if (en.alive && en.active && en.x > left - 140f && en.x < right + 140f) drawEnemyArt(e, en)
        i++
    }
    drawCorpses(e)
    drawPlayer(e)
    drawParticles(e)
    drawRings(e)
    drawFloatTexts(e)
}

private fun DrawScope.drawBreakables(e: GameEngine, left: Float, right: Float) {
    val w = e.world
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val accent = c(w.accent)
    for (b in e.breakables) {
        if (!b.alive) continue
        if (b.x + b.w < left || b.x > right) continue
        val x = floor(b.x)
        val y = floor(b.y)
        if (b.chest) {
            val gold = if (b.secret) Color(0xFFFFE08A) else Color(0xFFFFB84D)
            val edge = if (b.flash > 0f) Color.White else gold
            pxRect(Color(0xAA000000), Offset(x + 3f, y + 4f), Size(b.w, b.h))
            pxRect(stone, Offset(x, y), Size(b.w, b.h))
            pxFrame(x, y, b.w, b.h, edge, Color(0xFF2A1B0E), 3f)
            pxRect(gold, Offset(x + 2f, y + b.h * 0.42f), Size(b.w - 4f, b.h * 0.18f))
            pxRect(Color(0xFF0B0F10), Offset(x + b.w * 0.44f, y + b.h * 0.34f), Size(b.w * 0.12f, b.h * 0.34f))
            pxRect(edge, Offset(x + 2f, y + 2f), Size(b.w - 4f, 2f))
            if (b.secret) pxRect(Color.White.copy(alpha = 0.8f), Offset(x + b.w * 0.2f, y + b.h * 0.12f), Size(4f, 4f))
        } else {
            val edge = if (b.flash > 0f) Color.White else stoneTop
            pxRect(Color(0x88000000), Offset(x + 3f, y + 4f), Size(b.w, b.h))
            pxRect(stone, Offset(x, y), Size(b.w, b.h))
            pxFrame(x, y, b.w, b.h, edge, stone, 2f)
            pxRect(stoneTop, Offset(x, y), Size(b.w, 3f))
            pxRect(accent.copy(alpha = 0.65f), Offset(x + 6f, y + 12f), Size(10f, 2f))
            pxRect(accent.copy(alpha = 0.65f), Offset(x + 14f, y + 12f), Size(2f, 12f))
            pxRect(accent.copy(alpha = 0.65f), Offset(x + 22f, y + 24f), Size(8f, 2f))
            pxRect(accent.copy(alpha = 0.65f), Offset(x + 8f, y + 27f), Size(2f, 8f))
        }
    }
}

private fun DrawScope.drawThrown(e: GameEngine, w: WorldSpec, left: Float, right: Float) {
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val glow = c(w.glow)
    for (t in e.thrown) {
        if (t.x + t.w < left - 80f || t.x - t.w > right + 80f) continue
        val shaking = t.state == 0
        val off = if (shaking) floor(sin(e.time * 46f) * 5f) else 0f
        val cx = if (shaking) t.homeX + t.w * 0.5f + off else t.x + off
        val cy = if (shaking) t.homeY - 6f else t.y
        withTransform({
            translate(floor(cx), floor(cy))
            rotate(floor(t.rot / 15f) * 15f, pivot = Offset.Zero)
        }) {
            pxRect(Color(0x99000000), Offset(-t.w * 0.5f + 3f, -t.h + 3f), Size(t.w, t.h))
            pxRect(stone, Offset(-t.w * 0.5f, -t.h), Size(t.w, t.h))
            pxRect(stoneTop, Offset(-t.w * 0.5f, -t.h), Size(t.w, 6f))
            pxRect(glow, Offset(-t.w * 0.5f, -t.h), Size(t.w, 2f))
        }
        if (shaking) {
            val pulse = 0.25f + 0.2f * abs(sin(e.time * 12f))
            pxRect(c(w.accent).copy(alpha = pulse), Offset(floor(cx - t.w * 0.5f) - 3f, floor(cy + t.h) - 2f), Size(t.w + 6f, 3f))
        }
    }
}

private fun DrawScope.drawHazards(e: GameEngine, left: Float, right: Float) {
    val wid = e.spec.world
    for (hz in e.hazards) {
        if (hz.x + hz.w < left || hz.x > right) continue
        pxHazardStrip(hz.x, hz.x + hz.w, hz.y + 8f, wid)
    }
}

private fun DrawScope.drawCheckpoints(e: GameEngine, left: Float, right: Float) {
    val w = e.world
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val time = e.time
    var i = 0
    while (i < e.checkpoints.size) {
        val cx = floor(e.checkpoints[i])
        if (cx >= left - 40f && cx <= right + 40f) {
            val lit = i <= e.checkpointIdx
            val postTop = GROUND_Y - 96f
            pxRect(stone, Offset(cx - 10f, GROUND_Y - 10f), Size(20f, 10f))
            pxRect(stoneTop, Offset(cx - 10f, GROUND_Y - 10f), Size(20f, 3f))
            pxRect(stone, Offset(cx - 3f, postTop), Size(6f, GROUND_Y - 10f - postTop))
            pxRect(stoneTop, Offset(cx - 3f, postTop), Size(2f, GROUND_Y - 10f - postTop))
            val lx = cx + 16f
            val ly = GROUND_Y - 68f
            pxRect(stone, Offset(cx, GROUND_Y - 92f), Size(18f, 4f))
            pxRect(stone, Offset(lx - 1f, GROUND_Y - 92f), Size(3f, ly - GROUND_Y + 92f))
            pxFrame(lx - 13f, ly - 18f, 26f, 34f, if (lit) glow else stoneTop, Color(0xFF0B1418), 3f)
            if (lit) {
                val flick = if (sin(time * 9f + i * 2.3f) > 0f) 1f else 0.72f
                pxRect(accent.copy(alpha = 0.35f * flick), Offset(lx - 9f, ly - 14f), Size(18f, 26f))
                pxRect(Color(0xFFFFD27A).copy(alpha = flick), Offset(lx - 6f, ly - 8f), Size(12f, 12f))
                pxRect(Color(0xFFFFF6D8).copy(alpha = flick), Offset(lx - 3f, ly - 6f), Size(6f, 6f))
                if (e.checkpointFxIdx == i && e.checkpointFxT > 0f) {
                    val p = (e.checkpointFxT / 0.9f).coerceIn(0f, 1f)
                    val r = 20f + p * 60f
                    pxRect(glow.copy(alpha = (1f - p) * 0.5f), Offset(lx - r, ly - r), Size(r * 2f, 3f))
                    pxRect(glow.copy(alpha = (1f - p) * 0.5f), Offset(lx - r, ly + r), Size(r * 2f, 3f))
                }
            } else {
                pxRect(Color(0xFF1B2A2E), Offset(lx - 8f, ly - 12f), Size(16f, 24f))
                pxRect(Color(0xFF3A4A4E), Offset(lx - 4f, ly - 4f), Size(8f, 8f))
            }
        }
        i++
    }
}

private fun DrawScope.drawExit(e: GameEngine, left: Float, right: Float) {
    val ex = floor(e.exitX)
    if (ex < left - 130f || ex > right + 130f) return
    val w = e.world
    val time = e.time
    val bossAlive = e.boss != null && !e.bossDead && e.spec.kind != LevelKind.NORMAL
    val open = !bossAlive
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stone = c(w.stone)
    val stoneTop = c(w.stoneTop)
    val baseY = GROUND_Y
    val frameH = 144f
    val frameW = 112f
    val top = baseY - frameH
    val edge = if (open) glow else Color(0xFFFF5C7A).copy(alpha = 0.7f + 0.3f * (0.5f + 0.5f * sin(time * 3.4f)))
    pxRect(stone, Offset(ex - frameW * 0.5f - 12f, top), Size(16f, frameH + 12f))
    pxRect(stoneTop, Offset(ex - frameW * 0.5f - 12f, top), Size(16f, 6f))
    pxRect(stone, Offset(ex + frameW * 0.5f - 4f, top), Size(16f, frameH + 12f))
    pxRect(stoneTop, Offset(ex + frameW * 0.5f - 4f, top), Size(16f, 6f))
    pxRect(stone, Offset(ex - frameW * 0.5f - 14f, top - 14f), Size(frameW + 28f, 16f))
    pxRect(stoneTop, Offset(ex - frameW * 0.5f - 14f, top - 14f), Size(frameW + 28f, 5f))
    pxRect(edge, Offset(ex - 10f, top - 26f), Size(20f, 12f))
    pxRect(Color(0xFF060D10), Offset(ex - 42f, top), Size(84f, frameH))
    if (open) {
        var k = 0
        while (k < 5) {
            val a = 0.10f + 0.07f * k + 0.05f * (0.5f + 0.5f * sin(time * 2.2f + k))
            pxRect(accent.copy(alpha = a), Offset(ex - 42f + k * 8f, top), Size(84f - k * 16f, frameH))
            k++
        }
        var m = 0
        while (m < 9) {
            val ph = modf(time * 0.55f + m * 0.113f, 1f)
            val yy = top + frameH - ph * frameH
            val xx = ex - 30f + ((m * 11) % 60)
            pxRect(glow.copy(alpha = 0.75f * (1f - ph) + 0.1f), Offset(xx, floor(yy)), Size(3f, 3f))
            m++
        }
        pxRect(edge, Offset(ex - 42f, top), Size(84f, 2f))
        pxRect(edge, Offset(ex - 42f, baseY - 2f), Size(84f, 2f))
    } else {
        var bxp = ex - 36f
        while (bxp <= ex + 36f) {
            pxRect(Color(0xFF2A363A), Offset(floor(bxp), top + 6f), Size(5f, frameH - 6f))
            bxp += 18f
        }
        pxRect(Color(0xFF3A4A50), Offset(ex - 40f, top + 22f), Size(80f, 5f))
        pxRect(Color(0xFFFF5C7A), Offset(ex - 6f, top + 66f), Size(12f, 14f))
    }
    pxKey(ex, baseY - 70f, 18f, if (open) Color(0xFFFFF6C8) else Color(0xFFB0566A))
    pxRect(stoneTop, Offset(ex - frameW * 0.5f - 18f, baseY - 8f), Size(frameW + 36f, 10f))
}

private fun DrawScope.drawCoins(e: GameEngine, left: Float, right: Float) {
    var i = 0
    while (i < e.coins.size) {
        val coin = e.coins[i]
        if (coin.x >= left && coin.x <= right) {
            val bob = floor(sin(e.time * 3f + coin.x * 0.02f) * 2f)
            val spin = abs(cos(e.time * 5.5f + coin.x * 0.01f)).coerceAtLeast(0.22f)
            pxCoin(floor(coin.x), floor(coin.y) + bob, 18f, spin * 0.85f + 0.15f)
        }
        i++
    }
}

private fun DrawScope.drawShots(e: GameEngine, left: Float, right: Float) {
    var i = 0
    while (i < e.shots.size) {
        val s = e.shots[i]
        if (s.x >= left - 80f && s.x <= right + 80f) {
            val r = floor(s.r)
            if (s.kind == 2) {
                val col = if (e.spec.world == 3) Color(0xFFB5ECFF) else Color(0xFFFF8A3D)
                val hot = if (e.spec.world == 3) Color(0xFFEAF7FF) else Color(0xFFFFE08A)
                pxRect(col.copy(alpha = 0.30f), Offset(floor(s.x) - r, floor(s.y) - 112f), Size(r * 2f, 112f))
                pxRect(col, Offset(floor(s.x) - r * 0.5f, floor(s.y) - 120f), Size(r, 120f))
                pxRect(hot, Offset(floor(s.x) - r * 0.25f, floor(s.y) - 120f), Size(max(2f, r * 0.5f), 120f))
                i++
                continue
            }
            if (s.ground) {
                val dir = if (s.vx >= 0f) 1f else -1f
                pxRect(Color(0xFFFF7A3C), Offset(floor(s.x) - r * 1.6f, floor(s.y) - r * 0.5f), Size(r * 3.2f, r))
                pxRect(Color(0xFFFFB84D), Offset(floor(s.x) - r, floor(s.y) - r * 0.25f), Size(r * 2f, r * 0.5f))
                pxRect(Color(0xFFFFF0C8), Offset(floor(s.x + dir * r * 1.6f), floor(s.y) - r * 0.25f), Size(r, r * 0.5f))
            } else {
                pxRect(Color(0xFFFF5C7A), Offset(floor(s.x) - r, floor(s.y) - r), Size(r * 2f, r * 2f))
                pxRect(Color(0xFFFFC2CC), Offset(floor(s.x) - r * 0.5f, floor(s.y) - r * 0.5f), Size(r, r))
            }
        }
        i++
    }
}

private fun DrawScope.drawCorpses(e: GameEngine) {
    var i = 0
    while (i < e.corpses.size) {
        val cp = e.corpses[i]
        val p = (cp.life / cp.maxLife).coerceIn(0f, 1f)
        val ww = floor(cp.kind.w * (0.6f + 0.4f * p))
        val hh = floor(cp.kind.h * (0.6f + 0.4f * p))
        pxRect(c(cp.accent).copy(alpha = 0.55f * p), Offset(floor(cp.x - ww * 0.5f), floor(cp.y - hh)), Size(ww, hh))
        pxRect(Color.White.copy(alpha = 0.25f * p), Offset(floor(cp.x - ww * 0.3f), floor(cp.y - hh * 0.8f)), Size(ww * 0.6f, hh * 0.3f))
        i++
    }
}

private fun DrawScope.drawRings(e: GameEngine) {
    var i = 0
    while (i < e.rings.size) {
        val r = e.rings[i]
        val p = 1f - (r.life / r.maxLife).coerceIn(0f, 1f)
        val rad = r.r0 + (r.r1 - r.r0) * p
        val col = Color(r.color).copy(alpha = (1f - p) * 0.7f)
        val t = max(2f, r.width * 0.8f)
        pxRect(col, Offset(floor(r.x - rad), floor(r.y - rad)), Size(rad * 2f, t))
        pxRect(col, Offset(floor(r.x - rad), floor(r.y + rad - t)), Size(rad * 2f, t))
        pxRect(col, Offset(floor(r.x - rad), floor(r.y - rad)), Size(t, rad * 2f))
        pxRect(col, Offset(floor(r.x + rad - t), floor(r.y - rad)), Size(t, rad * 2f))
        i++
    }
}

private fun DrawScope.drawParticles(e: GameEngine) {
    var i = 0
    while (i < e.particles.size) {
        val p = e.particles[i]
        val a = (p.life / p.maxLife).coerceIn(0f, 1f)
        val s = max(2f, floor(p.size * (0.6f + a * 0.6f)))
        pxRect(c(p.color).copy(alpha = a), Offset(floor(p.x), floor(p.y)), Size(s, s))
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
        pxCoin(f.x - camX, f.y - 460f * p, 12f, 1f - p * 0.4f, Color(0xFFFFD54A).copy(alpha = 1f - p))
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
    pxShadow(e.px, e.py + 2f, 40f)
    drawHeroScaled(ch, floor(e.px), floor(e.py), e.facing, e.walkAnim, e.pOnGround, 1.16f, sx, sy, e.pFlash, e.atkTimer > 0f, e.swingAge, e.pvy, abs(e.pvx) > 15f)
    val sw = e.equippedSword()
    val swordCol = c(sw.color)
    val cy = e.py - 28f
    if (e.atkTimer > 0f && e.swingAge < 1f) {
        val u = e.swingAge.coerceIn(0f, 1f)
        val a0 = -128f
        val a1 = 52f
        val reach = (66f * ch.reachMul + sw.world * 2f) * Swords.reachMul(e.ctl.save, e.swordId())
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
            val startA = if (e.facing > 0) trailStart else 180f - trailStart
            val sweep = if (e.facing > 0) 54f * trailAlpha else -54f * trailAlpha
            pxSlash(e.px, cy, reach * 0.92f, startA, sweep, swordCol.copy(alpha = 0.22f), 14f, trailAlpha * 0.7f)
            pxSlash(e.px, cy, reach, startA, sweep, swordCol.copy(alpha = 0.45f), 10f, trailAlpha)
            pxSlash(e.px, cy, reach, startA + (if (e.facing > 0) 10f else -10f), sweep * 0.65f, Color.White.copy(alpha = 0.85f), 5f, trailAlpha)
        }
        val len = reach * 0.95f
        withTransform({
            translate(e.px + e.facing * 4f, cy)
            rotate(ang * e.facing, pivot = Offset.Zero)
        }) {
            pxRect(swordCol, Offset(0f, -4f), Size(len, 7f))
            pxRect(Color.White.copy(alpha = 0.85f), Offset(len * 0.35f, -4f), Size(len * 0.6f, 2f))
            pxRect(swordCol, Offset(-3f, -8f), Size(len * 0.18f, 15f))
        }
        if (abs(ang) < 0f) return
    } else {
        val sway = floor(sin(e.walkAnim) * 2f)
        val hx = e.px + e.facing * 16f
        val hy = e.py - 26f + sway
        withTransform({
            translate(hx, hy)
            rotate(-32f * e.facing, pivot = Offset.Zero)
        }) {
            pxRect(swordCol, Offset(0f, -3f), Size(26f, 5f))
            pxRect(Color.White.copy(alpha = 0.7f), Offset(10f, -3f), Size(14f, 2f))
        }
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

// Sprite-only heroes: the painterly Canvas bodies are gone, the pixel sheets do the job.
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
        val side = 56f
        val left = floor(-side * 0.5f)
        val top = floor(-side * (58f / 64f))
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
            }
        }
        return
    }
    val c1 = if (flash > 0f) Color.White else c(ch.c1)
    val c2 = if (flash > 0f) Color.White else c(ch.c2)
    pxRect(c2, Offset(-12f, -44f), Size(24f, 44f))
    pxRect(c1, Offset(-8f, -36f), Size(16f, 18f))
    pxRect(Color(0xFF0A0F14), Offset(-8f, -46f), Size(16f, 8f))
    pxRect(Color(0xFFFFE27A), Offset(-5f, -44f), Size(3f, 3f))
    pxRect(Color(0xFFFFE27A), Offset(3f, -44f), Size(3f, 3f))
}

fun DrawScope.drawStr(text: String, x: Float, y: Float, size: Float, color: Color, align: Int = 0, bold: Boolean = false) {
    pixelText(text, x, y, size, color, align, bold)
}

private fun DrawScope.drawVignette(e: GameEngine, viewW: Float) {
    val v = e.time * 0f
    if (v < 0f) return
}
