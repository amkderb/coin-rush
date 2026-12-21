package com.ace.coinrush

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// Floating health pips over normal foes, in the same chunky pixel frame as the rest of the HUD.
fun DrawScope.drawEnemyBars(e: GameEngine) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    val camX = (e.camFocus - viewW * 0.40f).coerceIn(0f, maxOf(0f, e.levelW - viewW))
    val shake = e.shake * e.ctl.save.shakeScale
    val sx = if (shake > 0f) (sin(e.time * 71f) * 0.6f + sin(e.time * 113f) * 0.4f) * 0.7f * shake else 0f
    scale(sc, sc, pivot = Offset.Zero) {
        translate(-camX + sx, 0f) {
            for (en in e.enemies) {
                if (!en.alive || !en.active || en.kind.boss) continue
                if (en.x < camX - 140f || en.x > camX + viewW + 140f) continue
                val bw = 54f
                val frac = (en.hp / en.maxHp).coerceIn(0f, 1f)
                val top = floor(en.y - en.kind.h - 24f)
                val left = floor(en.x - bw * 0.5f)
                pxFrame(left - 2f, top - 2f, bw + 4f, 12f, Color(0xCC3A4A50), Color(0xE60A1418), 2f)
                val segs = 9
                val lit = (frac * segs).toInt()
                var s = 0
                while (s < segs) {
                    if (s < lit) {
                        pxRect(if (s < segs / 3) Color(0xFFFF5C7A) else Color(0xFFFF8FA3), Offset(left + s * (bw / segs) + 1f, top + 1f), Size(bw / segs - 1f, 6f))
                    }
                    s++
                }
            }
        }
    }
}

fun DrawScope.drawHudBig(e: GameEngine, cache: RenderCache) {
    val playH = size.height.coerceAtLeast(1f)
    val u = (playH / VIEW_H) * 1.45f
    val hudW = size.width / u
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
        cache.coinText = if (e.coinsRun > 0) shownInt.toString() + " +" + e.coinsRun else shownInt.toString()
    }

    scale(u, u, pivot = Offset.Zero) {
        val frac = (e.hp / e.hpMax).coerceIn(0f, 1f)
        val shakeX = if (e.hpPulse > 0f) floor(sin(time * 62f) * 3f * e.hpPulse) else 0f
        var hi = 0
        while (hi < 3) {
            val cx = 26f + hi * 30f + shakeX
            val cy = 30f
            val beat = if (frac <= 0.34f && frac > 0f) 2f * sin(time * 11f) else 0f
            val f = (frac * 3f - hi).coerceIn(0f, 1f)
            pxHeart(cx, cy, 24f + beat, Color(0xFFFF4D6D), Color(0xFF1A0A10), f)
            hi++
        }
        val barX = 14f
        val barY = 52f
        pxFrame(barX - 2f, barY - 2f, 212f, 18f, Color(0xCC3A4A50), Color(0xE60A1418), 2f)
        val segs = 20
        val lit = (frac * segs).toInt()
        var s = 0
        while (s < segs) {
            if (s < lit) {
                pxRect(if (s * 5 < segs) Color(0xFFFF5C7A) else Color(0xFFFF8FA3), Offset(barX + s * 10f, barY), Size(9f, 12f))
            } else if (s == lit) {
                pxRect(Color(0x66FF8FA3), Offset(barX + s * 10f, barY), Size(9f, 12f))
            }
            s++
        }
        // 2.19: Sword Art gauge beside the health bar. Land hits to fill it, then tap ART.
        val artTint = c(e.artTint())
        val artReadyNow = e.artMeter >= ART_MAX && e.artCd <= 0f
        val artBX = 238f
        val artBY = 52f
        val artPulse = if (artReadyNow) 0.6f + 0.4f * sin(time * 9f) else 1f
        pxFrame(artBX - 2f, artBY - 2f, 128f, 18f,
            if (artReadyNow) Color(0xFFFFE08A).copy(alpha = 0.65f + 0.35f * artPulse) else Color(0xCC3A4A50),
            Color(0xE60A1418), 2f)
        val artLit = e.artMeter.coerceIn(0, ART_MAX)
        var asg = 0
        while (asg < ART_MAX) {
            if (asg < artLit) pxRect(if (artReadyNow) Color(0xFFFFE08A).copy(alpha = artPulse) else artTint, Offset(artBX + asg * 15f, artBY), Size(13f, 12f))
            asg++
        }
        drawStr(if (artReadyNow) "ART READY" else "ART", artBX + 133f, artBY + 10f, 10f,
            if (artReadyNow) Color(0xFFFFE08A).copy(alpha = artPulse) else Color(0xFF8FA3A8), 0, true)
        val pop = 1f + cache.coinPop * 0.18f
        pxCoin(26f, 86f, 22f * pop, 0.72f + 0.28f * abs(cos(time * 4f)))
        drawStr(cache.coinText, 44f, 94f, 18f + cache.coinPop * 2f, Color(0xFFFFE08A), 0, true)

        if (cache.titleId != e.spec.id) {
            cache.titleId = e.spec.id
            cache.titleText = "WORLD " + e.world.roman + "  " + e.spec.num + "/10  " + e.spec.title
        }
        if (e.spec.dailyMod.isNotEmpty()) {
            drawStr("DAILY  " + e.spec.dailyMod, hudW * 0.5f, 30f, 15f, c(e.world.accent), 1, false)
        } else {
            drawStr(cache.titleText, hudW * 0.5f, 30f, 15f, c(e.world.accent), 1, false)
        }

        // 2.6: gate keys sit in their own slot frames under the quest star and pause buttons,
        // so all five stay visible and never hide behind the buttons
        val keyY = 74f
        var k = 0
        while (k < 5) {
            val has = e.ctl.save.hasKey(k)
            val kx = hudW - 30f - k * 28f
            pxFrame(kx - 13f, keyY - 12f, 26f, 24f, if (has) Color(0xCCFFB84D) else Color(0x553A4A50), Color(0x990A1418), 1.5f)
            pxKey(kx, keyY, 16f, if (has) Color(0xFFFFE08A) else Color(0xFF44565B))
            k++
        }

        // equipped relic badge, parked below the key row so the two never touch
        val eqRel = e.relic
        if (eqRel != null) {
            drawRelicEmblem(eqRel.id, c(eqRel.color), hudW - 30f, 112f, 14f)
        }

        // 2.18: run clock, this stage's best time and the blade in hand with its element,
        // right-aligned under the relic badge so the WEAK / IMMUNE call is readable mid-run
        val runSecs = e.time.toInt().coerceAtLeast(0)
        drawStr("TIME " + fmtTimeStr(runSecs), hudW - 30f, 164f, 12f, Color(0xFFCFE0E4), 2, true)
        val bestT = e.ctl.save.bestTimes[e.spec.id]
        drawStr("BEST " + if (bestT != null && bestT > 0f) fmtTimeStr(bestT.toInt()) else "-:--", hudW - 30f, 178f, 10f, Color(0xFF8FA3A8), 2, false)
        val sidNow = e.swordId()
        val swordElem = Swords.elemOf(sidNow)
        if (sidNow == "master") {
            drawStr("MASTER SWORD · ALL ELEMENTS", hudW - 30f, 195f, 10f, c(0xFFFFE08A), 2, true)
        } else {
            drawStr(e.equippedSword().name.uppercase() + " · " + swordElem.label, hudW - 30f, 195f, 10f, c(swordElem.tint), 2, true)
        }
        if (e.relicProcT > 0f && e.relicProc.isNotEmpty()) {
            val a = (e.relicProcT / 1.5f).coerceIn(0f, 1f)
            val yy = 180f - (1f - a) * 10f
            val tw = pixelTextWidth(e.relicProc, 15f) + 14f
            pxFrame(50f, yy - 17f, tw, 21f, c(eqRel?.color ?: 0xFFFFE27A).copy(alpha = a * 0.8f), Color(0xCC0A1418).copy(alpha = a * 0.8f), 2f)
            drawStr(e.relicProc, 56f, yy, 15f, Color(0xFFFFE27A).copy(alpha = a), 0, true)
        }

        // combo / style badge: own framed plate, bright ink, clear of the coin counter
        if (e.combo >= 2 && e.comboT > 0f) {
            val a = (e.comboT / 2.2f).coerceIn(0f, 1f)
            val txt = "COMBO x" + e.combo
            val tw = max(120f, pixelTextWidth(txt, 18f) + 18f)
            pxFrame(10f, 106f, tw, 42f, Color(0xFF9FF7EA).copy(alpha = 0.35f + 0.65f * a), Color(0xE60A1418), 2f)
            drawStr(txt, 19f, 126f, 18f, Color(0xFFFFF3C4).copy(alpha = 0.45f + 0.55f * a), 0, true)
            drawStr("STYLE +" + (e.combo * 25), 19f, 141f, 11f, Color(0xFF9FF7EA).copy(alpha = 0.45f + 0.55f * a), 0, false)
        }

        val b = e.boss
        if (b != null && b.alive && b.active) {
            val enter = clampf((1f - e.bossIntroT) * 2.2f, 0f, 1f)
            val bw = floor(400f * enter)
            val bx = floor(hudW * 0.5f - bw * 0.5f)
            val by = 100f
            val ba = 0.35f + 0.65f * enter
            val bannerUp = e.msg.isNotEmpty() && e.msgTimer > 0f && e.msg == e.bossName(b.kind)
            // the intro banner already carries the name: show it in one place, not two
            if (!bannerUp) {
                drawStr(e.bossName(b.kind), hudW * 0.5f, by, 18f, Color(0xFFFFE6EA).copy(alpha = ba), 1, true)
            }
            val bkey = b.index + b.maxHp.toInt() * 128
            if (cache.bossChunkKey != bkey || cache.bossChunkMax != b.maxHp) {
                cache.bossChunkKey = bkey
                cache.bossChunkMax = b.maxHp
                cache.bossChunkHp = b.hp
            }
            if (cache.bossChunkHp < b.hp) cache.bossChunkHp = b.hp
            if (cache.bossChunkHp > b.hp) cache.bossChunkHp = max(b.hp, cache.bossChunkHp - b.maxHp * 0.16f * dt)
            pxFrame(bx - 3f, by + 8f, bw + 6f, 20f, Color(0xCC3A4A50).copy(alpha = ba), Color(0xE60A1418).copy(alpha = ba), 2f)
            if (enter > 0.05f) {
                val bseg = 40
                val segW = bw / bseg
                val hfrac = (b.hp / b.maxHp).coerceIn(0f, 1f)
                val cfrac = (cache.bossChunkHp / b.maxHp).coerceIn(0f, 1f)
                var bs = 0
                while (bs < bseg) {
                    val sx = bx + bs * segW
                    val fill = hfrac * bseg - bs
                    val ghost = cfrac * bseg - bs
                    if (ghost > 0f) pxRect(Color(0xFFFFC2CC).copy(alpha = 0.55f * ba), Offset(sx, by + 10f), Size((segW - 1f) * ghost.coerceAtMost(1f), 16f))
                    if (fill > 0f) pxRect(Color(0xFFFF5C7A).copy(alpha = ba), Offset(sx, by + 10f), Size((segW - 1f) * fill.coerceAtMost(1f), 16f))
                    bs++
                }
                val hpTxt = b.hp.toInt().coerceAtLeast(0).toString() + " / " + b.maxHp.toInt()
                drawStr(hpTxt, bx + bw, by + 45f, 12f, Color(0xFFFFE6EA).copy(alpha = ba), 2, true)
                if (b.kind.weak != Elem.NONE || b.kind.elem != Elem.NONE) {
                    val line = "WEAK: " + b.kind.weak.label + "  IMMUNE: " + b.kind.elem.label
                    drawStr(line, bx, by + 45f, 10f, c(b.kind.weak.tint).copy(alpha = ba), 0, false)
                }
            }
            if (b.vuln > 0f) {
                val vp = 0.6f + 0.4f * sin(time * 14f)
                drawStr("CORE EXPOSED - STRIKE NOW", hudW * 0.5f, by + 66f, 14f, Color(0xFFFFE27A).copy(alpha = ba * vp), 1, true)
            }
        }

        if (e.msg.isNotEmpty() && e.msgTimer > 0f) {
            // faster fade so the banner never lingers over the boss
            val a = (e.msgTimer * 3f).coerceIn(0f, 1f)
            val tx = hudW * 0.5f
            val ty = VIEW_H * 0.46f
            val tw = max(120f, pixelTextWidth(e.msg, 24f) + 40f)
            pxFrame(tx - tw * 0.5f, ty - 30f, tw, 44f, c(e.msgColor).copy(alpha = 0.85f * a), Color(0xE6050B0D).copy(alpha = 0.92f * a), 2f)
            drawStr(e.msg, tx, ty, 24f, c(e.msgColor).copy(alpha = a), 1, true)
        }
    }
}
