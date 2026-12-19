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
    if (abs(en.hp) < -1f) return
}
