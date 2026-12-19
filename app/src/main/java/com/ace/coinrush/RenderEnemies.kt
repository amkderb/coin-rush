package com.ace.coinrush

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

// Enemies are drawn from their pixel sheets only: no painterly Canvas bodies and no
// soft creature overlays. Bosses get a hard pixel aura, exposed cores a pixel marker.
fun DrawScope.drawEnemyArt(eng: GameEngine, en: Enemy) {
    val k = en.kind
    val t = eng.time + en.index * 0.7f
    val x = floor(en.x)
    val y = floor(en.y)
    if (k.boss && drawBossPixel(eng, en)) {
        // own pixel sprite drawn; skip the aura and the sheet
    } else {
    if (k.boss) {
            val pulse = 0.5f + 0.5f * sin(t * 2.4f)
            val r = maxOf(k.w, k.h) * 0.62f
            val col = c(k.accent)
            pxRect(col.copy(alpha = 0.10f + 0.05f * pulse), Offset(x - r, y - k.h * 0.9f), Size(r * 2f, 4f))
            pxRect(col.copy(alpha = 0.10f + 0.05f * pulse), Offset(x - r, y), Size(r * 2f, 4f))
            pxRect(col.copy(alpha = 0.18f + 0.08f * pulse), Offset(x - r, y - k.h * 0.9f), Size(4f, k.h * 0.9f))
            pxRect(col.copy(alpha = 0.18f + 0.08f * pulse), Offset(x + r - 4f, y - k.h * 0.9f), Size(4f, k.h * 0.9f))
            if (eng.boss === en && eng.bossIntroT > 0f) {
                val p = 1f - eng.bossIntroT
                val rr = k.h * (0.7f + p * 0.9f)
                val a = 0.6f * (1f - p)
                pxRect(Color(0xFFFF5C7A).copy(alpha = a), Offset(x - rr, y - k.h * 0.5f - rr), Size(rr * 2f, 4f))
                pxRect(Color(0xFFFF5C7A).copy(alpha = a), Offset(x - rr, y - k.h * 0.5f + rr), Size(rr * 2f, 4f))
            }
        }
        if (k.boss) drawBossElement(k.elem, x, y - k.h * 0.5f, maxOf(k.w, k.h) * 0.72f, t, k.h)
        if (!drawEnemySprite(eng, en)) {
            val body = if (en.flash > 0f) Color.White else c(k.body)
            val acc = if (en.flash > 0f) Color.White else c(k.accent)
            val w = floor(k.w)
            val h = floor(k.h)
            pxRect(acc, Offset(x - w * 0.5f, y - h), Size(w, h))
            pxRect(body, Offset(x - w * 0.5f + 4f, y - h + 4f), Size(maxOf(2f, w - 8f), maxOf(2f, h - 8f)))
            val eye = c(k.eye)
            pxRect(eye, Offset(x - w * 0.24f, y - h * 0.66f), Size(w * 0.14f, h * 0.10f))
            pxRect(eye, Offset(x + w * 0.10f, y - h * 0.66f), Size(w * 0.14f, h * 0.10f))
        }
    }
    if (en.vuln > 0f) {
        val pulse = 0.6f + 0.4f * sin(t * 16f)
        val cy = y - k.h * 0.52f
        pxRect(Color(0xFFFFE27A).copy(alpha = 0.85f), Offset(x - 4f, cy - 4f), Size(8f, 8f))
        pxRect(Color.White, Offset(x - 2f, cy - 2f), Size(4f, 4f))
        val r = 16f + pulse * 6f
        pxRect(Color(0xFFFFE27A).copy(alpha = 0.55f), Offset(x - r, cy - r), Size(r * 2f, 3f))
        pxRect(Color(0xFFFFE27A).copy(alpha = 0.55f), Offset(x - r, cy + r), Size(r * 2f, 3f))
        pxRect(Color(0xFFFFE27A).copy(alpha = 0.55f), Offset(x - r, cy - r), Size(3f, r * 2f))
        pxRect(Color(0xFFFFE27A).copy(alpha = 0.55f), Offset(x + r, cy - r), Size(3f, r * 2f))
    }
    // elemental status icons above the foe
    val iy = y - k.h - 14f
    if (en.burn > 0f) drawStatusFlame(x - 12f, iy, 1f)
    if (en.chillT > 0f) drawStatusFrost(x, iy, 1f)
    if (en.stunT > 0f) drawStatusBolt(x + 12f, iy, 1f)
    if (en.rootT > 0f) drawStatusRoot(x, iy - 10f, 1f)
    if (abs(en.hp) < -1f) return
}

// A hard pixel aura per boss element: water rings, fire embers, nature leaves,
// lightning bolts, ground shards, all orbiting the sprite in the element's colour.
private fun DrawScope.drawBossElement(elem: Elem, cx: Float, cy: Float, r: Float, t: Float, h: Float) {
    if (elem == Elem.NONE) return
    val col = c(elem.tint)
    val n = 6
    var i = 0
    while (i < n) {
        val a = t * (0.7f + elem.ordinal * 0.08f) + i * (6.283f / n)
        val px = cx + kotlin.math.cos(a) * r
        val py = cy + kotlin.math.sin(a) * r * 0.55f
        when (elem) {
            Elem.WATER -> {
                pxRect(col.copy(alpha = 0.55f), Offset(floor(px) - 4f, floor(py) - 3f), Size(8f, 6f))
                pxRect(Color.White.copy(alpha = 0.5f), Offset(floor(px) - 1f, floor(py) - 4f), Size(2f, 4f))
            }
            Elem.FIRE -> {
                pxRect(col.copy(alpha = 0.75f), Offset(floor(px) - 3f, floor(py) - 6f), Size(6f, 8f))
                pxRect(Color(0xFFFFE08A), Offset(floor(px) - 1f, floor(py) - 3f), Size(3f, 4f))
            }
            Elem.NATURE -> {
                pxRect(col.copy(alpha = 0.7f), Offset(floor(px) - 4f, floor(py) - 3f), Size(8f, 5f))
                pxRect(Color(0xFFC8FF9B).copy(alpha = 0.5f), Offset(floor(px), floor(py) - 2f), Size(6f, 2f))
            }
            Elem.LIGHTNING -> {
                pxRect(col.copy(alpha = 0.85f), Offset(floor(px) - 2f, floor(py) - 7f), Size(4f, 5f))
                pxRect(col.copy(alpha = 0.85f), Offset(floor(px) - 4f, floor(py) - 2f), Size(4f, 4f))
                pxRect(Color.White.copy(alpha = 0.6f), Offset(floor(px) - 1f, floor(py) - 5f), Size(2f, 3f))
            }
            Elem.GROUND -> {
                pxRect(col.copy(alpha = 0.65f), Offset(floor(px) - 4f, floor(py) - 4f), Size(8f, 8f))
                pxRect(Color(0xFF6E5536).copy(alpha = 0.6f), Offset(floor(px) - 2f, floor(py) + 1f), Size(4f, 3f))
            }
            else -> {
            }
        }
        i++
    }
    // element crown above the boss
    pxRect(col.copy(alpha = 0.85f), Offset(cx - 14f, cy - h * 0.62f), Size(28f, 4f))
    pxRect(col.copy(alpha = 0.85f), Offset(cx - 14f, cy - h * 0.62f - 5f), Size(4f, 5f))
    pxRect(col.copy(alpha = 0.85f), Offset(cx - 2f, cy - h * 0.62f - 7f), Size(4f, 7f))
    pxRect(col.copy(alpha = 0.85f), Offset(cx + 10f, cy - h * 0.62f - 5f), Size(4f, 5f))
}

private fun DrawScope.drawStatusFlame(cx: Float, cy: Float, s: Float) {
    pxRect(Color(0xFFFF7A3C), Offset(floor(cx) - 1f, floor(cy) - 4f), Size(3f, 3f))
    pxRect(Color(0xFFFF7A3C), Offset(floor(cx) - 3f, floor(cy) - 1f), Size(7f, 4f))
    pxRect(Color(0xFFFFE08A), Offset(floor(cx) - 1f, floor(cy) - 1f), Size(3f, 3f))
}

private fun DrawScope.drawStatusFrost(cx: Float, cy: Float, s: Float) {
    val col = Color(0xFF7AD7FF)
    pxRect(col, Offset(floor(cx) - 4f, floor(cy) - 1f), Size(8f, 2f))
    pxRect(col, Offset(floor(cx) - 1f, floor(cy) - 4f), Size(2f, 8f))
    pxRect(col, Offset(floor(cx) - 3f, floor(cy) - 3f), Size(2f, 2f))
    pxRect(col, Offset(floor(cx) + 1f, floor(cy) + 1f), Size(2f, 2f))
}

private fun DrawScope.drawStatusBolt(cx: Float, cy: Float, s: Float) {
    val col = Color(0xFF59F2DE)
    pxRect(col, Offset(floor(cx), floor(cy) - 4f), Size(2f, 3f))
    pxRect(col, Offset(floor(cx) - 2f, floor(cy) - 1f), Size(4f, 2f))
    pxRect(col, Offset(floor(cx) - 2f, floor(cy) + 1f), Size(2f, 3f))
}

private fun DrawScope.drawStatusRoot(cx: Float, cy: Float, s: Float) {
    val col = Color(0xFF57E389)
    pxRect(col, Offset(floor(cx) - 4f, floor(cy) - 1f), Size(8f, 2f))
    pxRect(col, Offset(floor(cx) - 4f, floor(cy) + 1f), Size(2f, 3f))
    pxRect(col, Offset(floor(cx) + 2f, floor(cy) + 1f), Size(2f, 3f))
}
