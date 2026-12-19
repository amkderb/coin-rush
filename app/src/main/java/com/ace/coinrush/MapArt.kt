package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Everything the map screen paints: the five painted world banners, the weather
// that lives in each of them, the trail, the nodes, the boss gate and the seals.
// All of it is Compose Canvas, no images.

const val PATH_TOP_DP = 46f
const val PATH_GAP_DP = 96f
const val PATH_GATE_EXTRA_DP = 224f

fun trailColor(r: QuestRarity): Color = when (r) {
    QuestRarity.COMMON -> Color(0xFFE8EEF2)
    QuestRarity.UNCOMMON -> Color(0xFF57E389)
    QuestRarity.RARE -> Color(0xFF4FA8FF)
    QuestRarity.EPIC -> Color(0xFFB07CFF)
    QuestRarity.LEGENDARY -> Color(0xFFFFB84D)
    QuestRarity.MYTHIC -> Color(0xFFFF5C7A)
}

private fun wrap(v: Float, m: Float): Float {
    if (m <= 0f) return 0f
    var r = v % m
    if (r < 0f) r += m
    return r
}

// ---------------------------------------------------------------------------
// The banner scene: sky, three parallax layers, the world's signature building,
// its weather and a scrim so text on top stays readable.
// ---------------------------------------------------------------------------

fun DrawScope.drawWorldScene(w: WorldSpec, scroll: Float, t: Float, scrim: Boolean) {
    val u = density
    val bw = size.width
    val bh = size.height
    if (bw <= 0f || bh <= 0f) return
    drawRect(
        Brush.verticalGradient(listOf(c(w.bg1), c(w.bg2)), startY = 0f, endY = bh),
        topLeft = Offset.Zero, size = Size(bw, bh)
    )
    drawCircle(
        Brush.radialGradient(
            listOf(c(w.accent).copy(alpha = 0.20f), Color.Transparent),
            center = Offset(bw * 0.68f, bh * 0.34f), radius = bh * 1.05f
        ),
        radius = bh * 1.05f, center = Offset(bw * 0.68f, bh * 0.34f)
    )
    val far = -scroll * 0.14f
    val mid = -scroll * 0.34f
    val near = -scroll * 0.62f
    when (w.id) {
        1 -> forestBand(w, bw, bh, far, mid, near, t, u)
        2 -> cragsBand(w, bw, bh, far, mid, near, t, u)
        3 -> frostBand(w, bw, bh, far, mid, near, t, u)
        4 -> citadelBand(w, bw, bh, far, mid, near, t, u)
        else -> ashenBand(w, bw, bh, far, mid, near, t, u)
    }
    drawWeather(w, bw, bh, t, u)
    if (scrim) {
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color(0xCC060B0D), Color(0xF5050909)),
                startY = bh * 0.42f, endY = bh
            ),
            topLeft = Offset(0f, bh * 0.42f), size = Size(bw, bh * 0.58f)
        )
    }
}

private fun DrawScope.ashenBand(
    w: WorldSpec, bw: Float, bh: Float, far: Float, mid: Float, near: Float, t: Float, u: Float
) {
    val accent = c(w.accent)
    var i = 0
    while (i < 6) {
        val px = wrap(i * bw * 0.23f + far, bw + bw * 0.24f) - bw * 0.12f
        val pw = bw * 0.06f
        drawRoundRect(Color(0x33102C2E), Offset(px, bh * 0.06f), Size(pw, bh * 0.9f), CornerRadius(8f * u, 8f * u))
        drawRect(Color(0x2235E0C8), Offset(px + pw - 2f * u, bh * 0.06f), Size(2f * u, bh * 0.9f))
        i++
    }
    i = 0
    while (i < 4) {
        val px = wrap(i * bw * 0.32f + mid, bw + bw * 0.34f) - bw * 0.17f
        val aw = bw * 0.17f
        val ah = bh * 0.6f
        drawRoundRect(Color(0x280A2022), Offset(px, bh * 0.26f), Size(aw, ah), CornerRadius(aw * 0.5f, aw * 0.5f))
        drawRoundRect(accent.copy(alpha = 0.30f), Offset(px, bh * 0.26f), Size(aw, ah), CornerRadius(aw * 0.5f, aw * 0.5f), style = Stroke(2f * u))
        i++
    }
    // the gate itself, its portal breathing light
    val gx = bw * 0.52f + mid * 0.35f
    val gw = bw * 0.26f
    val gh = bh * 0.66f
    val gtop = bh * 0.24f
    drawRoundRect(Color(0x99253538), Offset(gx - gw * 0.5f - 6f * u, gtop - 6f * u), Size(gw + 12f * u, gh + 6f * u), CornerRadius(gw * 0.5f, gw * 0.5f))
    drawCircle(accent.copy(alpha = 0.18f + 0.06f * sin(t * PI * 2).toFloat()), radius = gw * 0.62f, center = Offset(gx, gtop + gh * 0.5f))
    drawRoundRect(Color(0xEE08201F), Offset(gx - gw * 0.5f, gtop), Size(gw, gh), CornerRadius(gw * 0.5f, gw * 0.5f))
    drawRoundRect(accent.copy(alpha = 0.55f), Offset(gx - gw * 0.5f, gtop), Size(gw, gh), CornerRadius(gw * 0.5f, gw * 0.5f), style = Stroke(2.5f * u))
    var k = 0
    while (k < 4) {
        val yy = gtop + gh * (0.22f + k * 0.18f)
        drawLine(accent.copy(alpha = 0.22f), Offset(gx - gw * 0.34f, yy), Offset(gx + gw * 0.34f, yy), strokeWidth = 1.6f * u)
        k++
    }
    drawKeyhole(gx, gtop + gh * 0.46f, gw * 0.10f, accent.copy(alpha = 0.85f), u)
    drawTorch(wrap(bw * 0.18f + near, bw), bh * 0.62f, 1f, accent, u)
    drawTorch(wrap(bw * 0.82f + near, bw), bh * 0.58f, 0.9f, accent, u)
    drawTorch(wrap(bw * 0.62f + near * 1.2f, bw), bh * 0.66f, 0.7f, accent, u)
    val fh = bh * 0.16f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF10231F), Color(0xFF060B0C)), startY = bh - fh, endY = bh), Offset(0f, bh - fh), Size(bw, fh))
    drawLine(accent.copy(alpha = 0.35f), Offset(0f, bh - fh), Offset(bw, bh - fh), strokeWidth = 2f * u)
    var s = 0
    while (s < 5) {
        val sx = wrap(s * bw * 0.27f + near * 1.4f, bw)
        drawRect(Color(0x44040809), Offset(sx, bh - fh), Size(bw * 0.09f, fh * 0.5f))
        s++
    }
}

private fun DrawScope.drawTorch(x: Float, y: Float, s: Float, accent: Color, u: Float) {
    val f = 0.7f + 0.3f * sin(x * 0.05f + y * 0.03f)
    drawCircle(accent.copy(alpha = 0.16f), radius = 26f * u * s, center = Offset(x, y))
    drawLine(Color(0xFF23383B), Offset(x, y), Offset(x, y + 26f * u * s), strokeWidth = 3f * u)
    val flame = Path()
    val fh = (13f + 4f * f) * u * s
    flame.moveTo(x, y - fh)
    flame.quadraticTo(x + 7f * u * s, y - fh * 0.3f, x, y + 1f)
    flame.quadraticTo(x - 7f * u * s, y - fh * 0.3f, x, y - fh)
    drawPath(flame, Color(0xFF9FF7E6).copy(alpha = 0.9f))
    drawCircle(Color(0xFFFFF3C4), radius = 2.4f * u * s, center = Offset(x, y - fh * 0.35f))
}

private fun DrawScope.forestBand(
    w: WorldSpec, bw: Float, bh: Float, far: Float, mid: Float, near: Float, t: Float, u: Float
) {
    val accent = c(w.accent)
    var i = 0
    while (i < 8) {
        val px = wrap(i * bw * 0.17f + far, bw + bw * 0.2f) - bw * 0.1f
        val tw = bw * (0.030f + 0.012f * (i % 3))
        drawRect(Color(0x2A14321F), Offset(px, 0f), Size(tw, bh))
        i++
    }
    var k = 0
    while (k < 3) {
        val px = wrap(k * bw * 0.4f + mid * 0.5f, bw)
        val shaft = Path()
        shaft.moveTo(px, 0f)
        shaft.lineTo(px + bw * 0.07f, 0f)
        shaft.lineTo(px + bw * 0.13f, bh * 0.9f)
        shaft.lineTo(px + bw * 0.05f, bh * 0.9f)
        shaft.close()
        drawPath(shaft, Color(0xFFB9FFD0).copy(alpha = 0.05f + 0.02f * sin(k * 2f + t * PI * 2).toFloat()))
        k++
    }
    i = 0
    while (i < 4) {
        val px = wrap(i * bw * 0.36f + mid, bw + bw * 0.4f) - bw * 0.2f
        val tw = bw * 0.055f
        drawRect(Color(0xDD0E2416), Offset(px, bh * 0.02f), Size(tw, bh * 0.86f))
        drawRect(accent.copy(alpha = 0.18f), Offset(px + tw * 0.7f, bh * 0.02f), Size(2f * u, bh * 0.86f))
        val root = Path()
        root.moveTo(px + tw * 0.5f, bh * 0.84f)
        root.quadraticTo(px - tw * 0.9f, bh * 0.92f, px - tw * 1.6f, bh * 0.97f)
        root.moveTo(px + tw * 0.5f, bh * 0.84f)
        root.quadraticTo(px + tw * 2.0f, bh * 0.92f, px + tw * 2.6f, bh * 0.97f)
        drawPath(root, accent.copy(alpha = 0.35f), style = Stroke(2.4f * u))
        i++
    }
    val sx = bw * 0.58f + mid * 0.3f
    val aw = bw * 0.2f
    val ah = bh * 0.5f
    drawRoundRect(Color(0x330E2A1A), Offset(sx, bh * 0.34f), Size(aw, ah), CornerRadius(aw * 0.5f, aw * 0.5f))
    drawRoundRect(accent.copy(alpha = 0.45f), Offset(sx, bh * 0.34f), Size(aw, ah), CornerRadius(aw * 0.5f, aw * 0.5f), style = Stroke(2.2f * u))
    drawCircle(accent.copy(alpha = 0.22f), radius = aw * 0.32f, center = Offset(sx + aw * 0.5f, bh * 0.62f))
    val fh = bh * 0.20f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0B2114), Color(0xFF040D08)), startY = bh - fh, endY = bh), Offset(0f, bh - fh), Size(bw, fh))
    var r = 0
    while (r < 4) {
        val ry = bh - fh + (r + 1) * fh * 0.2f
        val rx = wrap(r * bw * 0.35f + near * 0.6f + sin(t * PI * 2 + r).toFloat() * 12f * u, bw)
        drawLine(accent.copy(alpha = 0.20f), Offset(rx, ry), Offset(rx + bw * 0.18f, ry), strokeWidth = 1.6f * u)
        r++
    }
}

private fun DrawScope.cragsBand(
    w: WorldSpec, bw: Float, bh: Float, far: Float, mid: Float, near: Float, t: Float, u: Float
) {
    val accent = c(w.accent)
    var i = 0
    while (i < 5) {
        val px = wrap(i * bw * 0.28f + far, bw + bw * 0.3f) - bw * 0.15f
        val peak = Path()
        peak.moveTo(px, bh * 0.82f)
        peak.lineTo(px + bw * 0.11f, bh * 0.16f + (i % 2) * bh * 0.08f)
        peak.lineTo(px + bw * 0.24f, bh * 0.82f)
        peak.close()
        drawPath(peak, Color(0x55200703))
        i++
    }
    i = 0
    while (i < 4) {
        val px = wrap(i * bw * 0.34f + mid, bw + bw * 0.36f) - bw * 0.18f
        val peak = Path()
        peak.moveTo(px, bh * 0.9f)
        peak.lineTo(px + bw * 0.13f, bh * 0.30f)
        peak.lineTo(px + bw * 0.27f, bh * 0.9f)
        peak.close()
        drawPath(peak, Color(0xCC230B05))
        val rim = Path()
        rim.moveTo(px + bw * 0.13f, bh * 0.30f)
        rim.lineTo(px + bw * 0.20f, bh * 0.62f)
        drawPath(rim, accent.copy(alpha = 0.4f), style = Stroke(2f * u))
        i++
    }
    val ly = bh * 0.80f
    val lava = Path()
    lava.moveTo(0f, ly)
    var x = 0f
    while (x <= bw) {
        lava.lineTo(x, ly + sin((x / bw * 5f + t * 2f) * PI).toFloat() * 6f * u)
        x += bw * 0.08f
    }
    lava.lineTo(bw, bh)
    lava.lineTo(0f, bh)
    lava.close()
    drawPath(lava, Color(0xFFFF6A2A).copy(alpha = 0.55f))
    drawPath(lava, accent.copy(alpha = 0.5f), style = Stroke(2f * u))
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0x66000000)), startY = ly - bh * 0.3f, endY = ly), Offset(0f, ly - bh * 0.3f), Size(bw, bh * 0.3f))
    var b = 0
    while (b < 6) {
        val bx = wrap(b * bw * 0.19f + near * 0.4f + t * 40f * u, bw)
        val by = ly + bh * 0.06f + (b % 3) * bh * 0.04f
        drawCircle(Color(0xFFFFD08A).copy(alpha = 0.5f), radius = (1.6f + (b % 3)) * u, center = Offset(bx, by))
        b++
    }
    var s = 0
    while (s < 3) {
        val sxp = bw * (0.2f + s * 0.32f) + mid * 0.5f
        val a = 0.05f + 0.03f * sin(t * PI * 2 + s).toFloat()
        drawCircle(Color(0xFF2A0F08).copy(alpha = a), radius = bh * 0.2f, center = Offset(sxp, bh * 0.2f))
        s++
    }
}

private fun DrawScope.frostBand(
    w: WorldSpec, bw: Float, bh: Float, far: Float, mid: Float, near: Float, t: Float, u: Float
) {
    val accent = c(w.accent)
    var i = 0
    while (i < 3) {
        val p = Path()
        val y0 = bh * (0.12f + i * 0.07f)
        p.moveTo(0f, y0)
        var x = 0f
        while (x <= bw) {
            p.lineTo(x, y0 + sin((x / bw * 3.2f + t * 1.4f + i) * PI).toFloat() * bh * 0.05f)
            x += bw * 0.1f
        }
        drawPath(p, accent.copy(alpha = 0.10f), style = Stroke(12f * u, cap = StrokeCap.Round))
        drawPath(p, Color(0xFFD9F6FF).copy(alpha = 0.12f), style = Stroke(3f * u, cap = StrokeCap.Round))
        i++
    }
    var k = 0
    while (k < 6) {
        val px = wrap(k * bw * 0.19f + far, bw + bw * 0.2f) - bw * 0.1f
        drawRect(Color(0x3313293F), Offset(px, bh * 0.24f), Size(bw * 0.04f, bh * 0.66f))
        k++
    }
    k = 0
    while (k < 3) {
        val px = wrap(k * bw * 0.42f + mid, bw + bw * 0.44f) - bw * 0.22f
        val aw = bw * 0.19f
        val ah = bh * 0.55f
        drawRoundRect(Color(0x440F2B4A), Offset(px, bh * 0.28f), Size(aw, ah), CornerRadius(aw * 0.5f, aw * 0.5f))
        drawRoundRect(accent.copy(alpha = 0.28f), Offset(px, bh * 0.28f), Size(aw, ah), CornerRadius(aw * 0.5f, aw * 0.5f), style = Stroke(2f * u))
        drawRect(Color(0xFF071426), Offset(px + aw * 0.42f, bh * 0.24f), Size(aw * 0.2f, bh * 0.08f))
        k++
    }
    val cx = bw * 0.62f + mid * 0.3f
    drawCircle(accent.copy(alpha = 0.16f), radius = bh * 0.30f, center = Offset(cx, bh * 0.46f))
    k = 0
    while (k < 5) {
        val px = wrap(k * bw * 0.24f + near, bw + bw * 0.26f) - bw * 0.13f
        val sh = bh * (0.10f + 0.05f * (k % 3))
        val spike = Path()
        spike.moveTo(px, bh)
        spike.lineTo(px + bw * 0.035f, bh - sh)
        spike.lineTo(px + bw * 0.07f, bh)
        spike.close()
        drawPath(spike, Color(0xCC1B3550))
        drawPath(spike, accent.copy(alpha = 0.45f), style = Stroke(1.6f * u))
        k++
    }
    val fh = bh * 0.17f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF16314A), Color(0xFF050D17)), startY = bh - fh, endY = bh), Offset(0f, bh - fh), Size(bw, fh))
    drawLine(accent.copy(alpha = 0.45f), Offset(0f, bh - fh), Offset(bw, bh - fh), strokeWidth = 1.8f * u)
}

private fun DrawScope.citadelBand(
    w: WorldSpec, bw: Float, bh: Float, far: Float, mid: Float, near: Float, t: Float, u: Float
) {
    val accent = c(w.accent)
    var i = 0
    while (i < 5) {
        val px = wrap(i * bw * 0.26f + far, bw + bw * 0.28f) - bw * 0.14f
        val sh = bh * (0.5f + 0.12f * (i % 3))
        val spire = Path()
        spire.moveTo(px, bh)
        spire.lineTo(px + bw * 0.055f, bh - sh)
        spire.lineTo(px + bw * 0.11f, bh)
        spire.close()
        drawPath(spire, Color(0x551E1038))
        i++
    }
    i = 0
    while (i < 3) {
        val px = wrap(i * bw * 0.4f + mid, bw + bw * 0.42f) - bw * 0.21f
        val tw = bw * 0.10f
        val th = bh * 0.72f
        drawRect(Color(0xDD150E28), Offset(px, bh - th), Size(tw, th))
        drawRect(accent.copy(alpha = 0.30f), Offset(px + tw - 2f * u, bh - th), Size(2f * u, th))
        var win = 0
        while (win < 3) {
            val wy = bh - th + bh * (0.12f + win * 0.18f)
            val flick = 0.4f + 0.6f * abs(sin(t * PI * 2 + win * 1.7f + i)).toFloat()
            drawRoundRect(accent.copy(alpha = 0.35f * flick), Offset(px + tw * 0.28f, wy), Size(tw * 0.44f, bh * 0.07f), CornerRadius(tw * 0.22f, tw * 0.22f))
            win++
        }
        i++
    }
    val gx = bw * 0.5f + mid * 0.3f
    val gw = bw * 0.24f
    val gh = bh * 0.62f
    val gtop = bh * 0.30f
    drawRoundRect(Color(0xEE1A1230), Offset(gx - gw * 0.5f, gtop), Size(gw, gh), CornerRadius(gw * 0.5f, gw * 0.5f))
    drawRoundRect(accent.copy(alpha = 0.45f), Offset(gx - gw * 0.5f, gtop), Size(gw, gh), CornerRadius(gw * 0.5f, gw * 0.5f), style = Stroke(2.4f * u))
    drawRect(accent.copy(alpha = 0.5f), Offset(gx - 1.4f * u, gtop + gw * 0.4f), Size(2.8f * u, gh - gw * 0.4f))
    drawCircle(accent.copy(alpha = 0.20f + 0.05f * sin(t * PI * 2).toFloat()), radius = gw * 0.6f, center = Offset(gx, gtop + gh * 0.45f))
    val fh = bh * 0.15f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF221842), Color(0xFF07040E)), startY = bh - fh, endY = bh), Offset(0f, bh - fh), Size(bw, fh))
    drawLine(accent.copy(alpha = 0.40f), Offset(0f, bh - fh), Offset(bw, bh - fh), strokeWidth = 1.8f * u)
    var s = 0
    while (s < 4) {
        val sx = wrap(s * bw * 0.31f + near * 1.3f, bw)
        drawRect(Color(0x66100916), Offset(sx, bh - fh), Size(bw * 0.07f, fh * 0.6f))
        s++
    }
}

// Embers, snow, fog, dust and red wisps: one particle system, per-world settings.
private fun DrawScope.drawWeather(w: WorldSpec, bw: Float, bh: Float, t: Float, u: Float) {
    val accent = c(w.accent)
    when (w.id) {
        0 -> {
            var i = 0
            while (i < 20) {
                val px = wrap(i * 97f * u + sin(t * 3f + i) * 18f * u, bw)
                val py = bh - wrap(i * 53f * u + t * (24f + (i % 4) * 12f) * u, bh + 40f * u)
                drawCircle(Color(0xFFBFF7EA).copy(alpha = 0.22f), radius = (1.2f + (i % 3) * 0.7f) * u, center = Offset(px, py))
                i++
            }
        }
        1 -> {
            var i = 0
            while (i < 3) {
                val fy = bh * (0.42f + i * 0.16f)
                val fx = wrap(i * bw * 0.5f + t * (10f + i * 6f) * u, bw * 1.4f) - bw * 0.2f
                drawOval(
                    Color(0xFF9FF7C0).copy(alpha = 0.06f),
                    topLeft = Offset(fx, fy), size = Size(bw * 0.5f, bh * 0.10f)
                )
                i++
            }
            var f = 0
            while (f < 10) {
                val px = wrap(f * 121f * u + t * 14f * u, bw)
                val py = bh - wrap(f * 79f * u + t * 8f * u, bh)
                val blink = 0.25f + 0.55f * abs(sin((t * 2f + f * 0.6f) * PI).toFloat())
                drawCircle(Color(0xFFE9FFD6).copy(alpha = blink), radius = 1.5f * u, center = Offset(px, py))
                f++
            }
        }
        2 -> {
            var i = 0
            while (i < 22) {
                val px = wrap(i * 83f * u + sin(t + i * 0.3f) * 22f * u, bw)
                val py = bh - wrap(i * 61f * u + t * (46f + (i % 5) * 16f) * u, bh + 30f * u)
                val a = 0.35f + 0.35f * (1f - (bh - py) / bh)
                drawCircle(Color(0xFFFFB067).copy(alpha = a.coerceIn(0f, 0.8f)), radius = (1.1f + (i % 4) * 0.6f) * u, center = Offset(px, py))
                i++
            }
        }
        3 -> {
            var i = 0
            while (i < 24) {
                val px = wrap(i * 73f * u + sin(t * 0.6f + i) * 26f * u, bw)
                val py = wrap(i * 47f * u + t * (22f + (i % 4) * 10f) * u, bh)
                drawCircle(Color(0xFFEAF7FF).copy(alpha = 0.55f), radius = (1.1f + (i % 3) * 0.8f) * u, center = Offset(px, py))
                i++
            }
        }
        else -> {
            var i = 0
            while (i < 12) {
                val rate = 16f + (i % 3) * 10f
                val px = wrap(i * 131f * u + sin(t * 1.6f + i) * 40f * u, bw)
                val py = bh - wrap(i * 67f * u + t * rate * u, bh)
                drawCircle(Color(0xFFFF6A7A).copy(alpha = 0.30f), radius = 6f * u, center = Offset(px, py))
                drawCircle(Color(0xFFFFC2CB).copy(alpha = 0.75f), radius = 1.6f * u, center = Offset(px, py))
                i++
            }
            var d = 0
            while (d < 14) {
                val px = wrap(d * 109f * u + t * 6f * u, bw)
                val py = bh - wrap(d * 71f * u + t * 9f * u, bh)
                drawCircle(accent.copy(alpha = 0.18f), radius = 1.2f * u, center = Offset(px, py))
                d++
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Seals, rings, gates, glyphs and enemy icons.
// ---------------------------------------------------------------------------

fun DrawScope.drawSeal(bw: Float, bh: Float, t: Float, u: Float) {
    val link = 9f * u
    var row = 0
    while (row < 2) {
        val y0 = bh * (0.22f + row * 0.5f)
        val y1 = y0 + bh * 0.26f
        drawLine(Color(0x66334548), Offset(-10f * u, y0), Offset(bw + 10f * u, y1), strokeWidth = 7f * u)
        var x = -10f * u
        var i = 0
        while (x < bw + 10f * u) {
            val yy = y0 + (y1 - y0) * ((x + 10f * u) / (bw + 20f * u))
            drawOval(
                if (i % 2 == 0) Color(0xCC3A4B50) else Color(0xCC26343A),
                topLeft = Offset(x, yy - link * 0.5f), size = Size(link * 1.7f, link)
            )
            x += link * 1.5f
            i++
        }
        row++
    }
    val cx = bw * 0.5f
    val cy = bh * 0.5f
    drawCircle(Color(0xE60A1316), radius = 34f * u, center = Offset(cx, cy))
    drawCircle(Color(0xFFFF7A8A).copy(alpha = 0.35f + 0.1f * sin(t * PI * 2).toFloat()), radius = 34f * u, center = Offset(cx, cy), style = Stroke(2f * u))
    drawRoundRect(Color(0xFF9FB2B6), Offset(cx - 12f * u, cy - 2f * u), Size(24f * u, 18f * u), CornerRadius(4f * u, 4f * u))
    drawArc(Color(0xFF9FB2B6), 180f, 180f, false, Offset(cx - 9f * u, cy - 16f * u), Size(18f * u, 22f * u), style = Stroke(3f * u))
    drawCircle(Color(0xFF0A1316), radius = 3f * u, center = Offset(cx, cy + 6f * u))
}

fun DrawScope.drawProgressRing(cx: Float, cy: Float, r: Float, levels: Float, trials: Float, col: Color, u: Float) {
    drawCircle(Color(0x33000000), radius = r, center = Offset(cx, cy))
    drawArc(Color(0x44FFFFFF), 0f, 360f, false, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(3f * u))
    drawArc(col, -90f, 360f * levels.coerceIn(0f, 1f), false, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(3.4f * u, cap = StrokeCap.Round))
    val r2 = r - 6f * u
    drawArc(Color(0x33FFFFFF), 0f, 360f, false, Offset(cx - r2, cy - r2), Size(r2 * 2f, r2 * 2f), style = Stroke(2f * u))
    drawArc(Color(0xFFFFB84D), -90f, 360f * trials.coerceIn(0f, 1f), false, Offset(cx - r2, cy - r2), Size(r2 * 2f, r2 * 2f), style = Stroke(2.2f * u, cap = StrokeCap.Round))
}

fun DrawScope.drawBossGate(cx: Float, cy: Float, opened: Boolean, t: Float, col: Color, u: Float) {
    val gw = 96f * u
    val gh = 116f * u
    val top = cy - gh * 0.62f
    drawRoundRect(Color(0xCC1A2B2E), Offset(cx - gw * 0.5f - 9f * u, top - 9f * u), Size(gw + 18f * u, gh + 12f * u), CornerRadius(gw * 0.52f, gw * 0.52f))
    drawRoundRect(col.copy(alpha = 0.35f), Offset(cx - gw * 0.5f - 9f * u, top - 9f * u), Size(gw + 18f * u, gh + 12f * u), CornerRadius(gw * 0.52f, gw * 0.52f), style = Stroke(2.4f * u))
    drawRoundRect(Color(0xFF050A0B), Offset(cx - gw * 0.5f, top), Size(gw, gh), CornerRadius(gw * 0.5f, gw * 0.5f))
    if (opened) {
        drawCircle(col.copy(alpha = 0.30f + 0.10f * sin(t * PI * 2).toFloat()), radius = gw * 0.55f, center = Offset(cx, top + gh * 0.55f))
        drawRoundRect(col.copy(alpha = 0.20f), Offset(cx - gw * 0.5f, top), Size(gw, gh), CornerRadius(gw * 0.5f, gw * 0.5f))
        var i = 0
        while (i < 5) {
            val a = 0.10f + 0.05f * i
            drawLine(col.copy(alpha = a), Offset(cx - gw * 0.2f + i * gw * 0.1f, top + gh * 0.2f), Offset(cx - gw * 0.32f + i * gw * 0.16f, top + gh * 1.05f), strokeWidth = 2f * u)
            i++
        }
    }
    val part = if (opened) gw * 0.34f else 2f * u
    drawRoundRect(Color(0xFF21383B), Offset(cx - gw * 0.5f - part, top), Size(gw * 0.5f, gh), CornerRadius(gw * 0.35f, gw * 0.35f))
    drawRoundRect(Color(0xFF21383B), Offset(cx + part, top), Size(gw * 0.5f, gh), CornerRadius(gw * 0.35f, gw * 0.35f))
    drawLine(col.copy(alpha = 0.45f), Offset(cx - gw * 0.5f - part, top + gh * 0.1f), Offset(cx - gw * 0.5f - part, top + gh), strokeWidth = 1.6f * u)
    drawLine(col.copy(alpha = 0.45f), Offset(cx + gw * 0.5f + part, top + gh * 0.1f), Offset(cx + gw * 0.5f + part, top + gh), strokeWidth = 1.6f * u)
    if (!opened) {
        drawKeyhole(cx, top + gh * 0.42f, 9f * u, col.copy(alpha = 0.85f), u)
        var x = cx - gw * 0.42f
        while (x < cx + gw * 0.42f) {
            drawOval(Color(0xCC36474C), topLeft = Offset(x, top + gh * 0.6f), size = Size(7f * u, 5f * u))
            x += 6f * u
        }
    }
    if (opened) {
        val cy2 = top - 20f * u
        drawCrown(cx, cy2, 16f * u, Color(0xFFFFB84D))
    }
}

fun DrawScope.drawKeyhole(cx: Float, cy: Float, r: Float, col: Color, u: Float) {
    drawCircle(col, radius = r * 0.62f, center = Offset(cx, cy))
    val p = Path()
    p.moveTo(cx - r * 0.30f, cy + r * 0.25f)
    p.lineTo(cx + r * 0.30f, cy + r * 0.25f)
    p.lineTo(cx + r * 0.52f, cy + r * 1.5f)
    p.lineTo(cx - r * 0.52f, cy + r * 1.5f)
    p.close()
    drawPath(p, col)
}

fun DrawScope.drawCheck(cx: Float, cy: Float, r: Float, col: Color, u: Float) {
    val p = Path()
    p.moveTo(cx - r * 0.55f, cy + r * 0.02f)
    p.lineTo(cx - r * 0.12f, cy + r * 0.45f)
    p.lineTo(cx + r * 0.58f, cy - r * 0.42f)
    drawPath(p, col, style = Stroke(2.8f * u, cap = StrokeCap.Round))
}

fun DrawScope.drawCrown(cx: Float, cy: Float, r: Float, col: Color) {
    val p = Path()
    p.moveTo(cx - r, cy + r * 0.55f)
    p.lineTo(cx - r, cy - r * 0.35f)
    p.lineTo(cx - r * 0.5f, cy + r * 0.05f)
    p.lineTo(cx, cy - r * 0.6f)
    p.lineTo(cx + r * 0.5f, cy + r * 0.05f)
    p.lineTo(cx + r, cy - r * 0.35f)
    p.lineTo(cx + r, cy + r * 0.55f)
    p.close()
    drawPath(p, col)
}

fun DrawScope.drawSkull(cx: Float, cy: Float, r: Float, col: Color, u: Float) {
    drawCircle(col, radius = r, center = Offset(cx, cy - r * 0.15f))
    drawRoundRect(col, Offset(cx - r * 0.55f, cy + r * 0.45f), Size(r * 1.1f, r * 0.55f), CornerRadius(r * 0.2f, r * 0.2f))
    drawCircle(Color(0xFF0A1316), radius = r * 0.26f, center = Offset(cx - r * 0.36f, cy - r * 0.2f))
    drawCircle(Color(0xFF0A1316), radius = r * 0.26f, center = Offset(cx + r * 0.36f, cy - r * 0.2f))
    drawLine(Color(0xFF0A1316), Offset(cx - r * 0.16f, cy + r * 0.55f), Offset(cx - r * 0.16f, cy + r * 0.85f), strokeWidth = 1.4f * u)
    drawLine(Color(0xFF0A1316), Offset(cx + r * 0.16f, cy + r * 0.55f), Offset(cx + r * 0.16f, cy + r * 0.85f), strokeWidth = 1.4f * u)
}

fun DrawScope.drawStarRow(cx: Float, cy: Float, r: Float, filled: Int, u: Float) {
    var i = 0
    while (i < 3) {
        val sx = cx + (i - 1) * r * 2.4f
        val col = if (i < filled) Color(0xFFFFB84D) else Color(0x4D5C7074)
        drawStar(sx, cy, r, col)
        i++
    }
}

fun DrawScope.drawEnemyIcon(kind: EnemyKind, cx: Float, cy: Float, r: Float, col: Color) {
    when (kind) {
        EnemyKind.SLIME -> {
            val p = Path()
            p.moveTo(cx - r, cy + r * 0.7f)
            p.quadraticTo(cx - r, cy - r * 0.9f, cx, cy - r * 0.9f)
            p.quadraticTo(cx + r, cy - r * 0.9f, cx + r, cy + r * 0.7f)
            p.close()
            drawPath(p, col)
            drawCircle(Color(0xFF06100F), radius = r * 0.16f, center = Offset(cx - r * 0.32f, cy - r * 0.05f))
            drawCircle(Color(0xFF06100F), radius = r * 0.16f, center = Offset(cx + r * 0.32f, cy - r * 0.05f))
        }
        EnemyKind.BONE -> {
            drawCircle(col, radius = r * 0.72f, center = Offset(cx, cy - r * 0.1f))
            drawRoundRect(col, Offset(cx - r * 0.42f, cy + r * 0.35f), Size(r * 0.84f, r * 0.42f), CornerRadius(r * 0.15f, r * 0.15f))
            drawCircle(Color(0xFF06100F), radius = r * 0.2f, center = Offset(cx - r * 0.28f, cy - r * 0.2f))
            drawCircle(Color(0xFF06100F), radius = r * 0.2f, center = Offset(cx + r * 0.28f, cy - r * 0.2f))
        }
        EnemyKind.WRAITH -> {
            val p = Path()
            p.moveTo(cx, cy - r)
            p.quadraticTo(cx + r * 0.9f, cy - r * 0.1f, cx + r * 0.45f, cy + r * 0.9f)
            p.quadraticTo(cx, cy + r * 0.4f, cx - r * 0.45f, cy + r * 0.9f)
            p.quadraticTo(cx - r * 0.9f, cy - r * 0.1f, cx, cy - r)
            drawPath(p, col.copy(alpha = 0.85f))
            drawCircle(Color(0xFF06100F), radius = r * 0.18f, center = Offset(cx - r * 0.22f, cy - r * 0.1f))
            drawCircle(Color(0xFF06100F), radius = r * 0.18f, center = Offset(cx + r * 0.22f, cy - r * 0.1f))
        }
        EnemyKind.WARDEN -> {
            drawRoundRect(col, Offset(cx - r * 0.62f, cy - r * 0.5f), Size(r * 1.24f, r * 0.95f), CornerRadius(r * 0.3f, r * 0.3f))
            val h1 = Path()
            h1.moveTo(cx - r * 0.62f, cy - r * 0.5f)
            h1.lineTo(cx - r * 0.95f, cy - r * 1.0f)
            h1.lineTo(cx - r * 0.3f, cy - r * 0.7f)
            h1.close()
            drawPath(h1, col)
            val h2 = Path()
            h2.moveTo(cx + r * 0.62f, cy - r * 0.5f)
            h2.lineTo(cx + r * 0.95f, cy - r * 1.0f)
            h2.lineTo(cx + r * 0.3f, cy - r * 0.7f)
            h2.close()
            drawPath(h2, col)
            drawRoundRect(Color(0xFF06100F), Offset(cx - r * 0.42f, cy - r * 0.24f), Size(r * 0.84f, r * 0.2f), CornerRadius(r * 0.1f, r * 0.1f))
        }
        EnemyKind.HOUND -> {
            drawRoundRect(col, Offset(cx - r * 0.9f, cy - r * 0.25f), Size(r * 1.5f, r * 0.7f), CornerRadius(r * 0.3f, r * 0.3f))
            drawCircle(col, radius = r * 0.42f, center = Offset(cx + r * 0.62f, cy - r * 0.35f))
            val e1 = Path()
            e1.moveTo(cx + r * 0.3f, cy - r * 0.7f)
            e1.lineTo(cx + r * 0.42f, cy - r * 1.15f)
            e1.lineTo(cx + r * 0.62f, cy - r * 0.75f)
            e1.close()
            drawPath(e1, col)
            drawCircle(Color(0xFF06100F), radius = r * 0.12f, center = Offset(cx + r * 0.78f, cy - r * 0.4f))
            drawLine(col, Offset(cx - r * 0.95f, cy - r * 0.2f), Offset(cx - r * 1.35f, cy - r * 0.55f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
        }
        EnemyKind.COLOSSUS -> {
            drawRoundRect(col, Offset(cx - r * 0.75f, cy - r * 0.35f), Size(r * 1.5f, r * 1.2f), CornerRadius(r * 0.25f, r * 0.25f))
            drawRoundRect(col, Offset(cx - r * 0.38f, cy - r * 1.05f), Size(r * 0.76f, r * 0.7f), CornerRadius(r * 0.18f, r * 0.18f))
            drawCircle(Color(0xFFFFB84D), radius = r * 0.14f, center = Offset(cx - r * 0.2f, cy - r * 0.72f))
            drawCircle(Color(0xFFFFB84D), radius = r * 0.14f, center = Offset(cx + r * 0.2f, cy - r * 0.72f))
            drawRect(Color(0xFF06100F), Offset(cx - r * 0.45f, cy + r * 0.1f), Size(r * 0.9f, r * 0.16f))
        }
    }
}

fun DrawScope.drawDashedLink(from: Offset, to: Offset, col: Color, u: Float, phase: Float) {
    val p = Path()
    p.moveTo(from.x, from.y)
    p.quadraticTo((from.x + to.x) * 0.5f + 24f * u, (from.y + to.y) * 0.5f - 18f * u, to.x, to.y)
    drawPath(
        p, col.copy(alpha = 0.65f),
        style = Stroke(2f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f * u, 7f * u), phase))
    )
}

fun DrawScope.drawTrail(pts: List<Offset>, colors: List<Color>, reached: List<Boolean>, t: Float, u: Float) {
    for (i in 0 until pts.size - 1) {
        val a = pts[i]
        val b = pts[i + 1]
        val col = colors.getOrElse(i + 1) { colors.lastOrNull() ?: Color.White }
        val p = Path()
        p.moveTo(a.x, a.y)
        val dx = b.x - a.x
        val c1 = Offset(a.x + dx * 0.5f + 14f * u, a.y + (b.y - a.y) * 0.42f)
        p.quadraticTo(c1.x, c1.y, b.x, b.y)
        val lit = reached.getOrElse(i + 1) { false }
        val pulse = 0.75f + 0.25f * sin(t * PI * 2f + i)
        val wide = if (lit) 0.26f * pulse else 0.10f
        drawPath(p, col.copy(alpha = wide), style = Stroke(18f * u, cap = StrokeCap.Round))
        drawPath(p, col.copy(alpha = if (lit) 0.55f else 0.22f), style = Stroke(6f * u, cap = StrokeCap.Round))
        drawPath(p, col.copy(alpha = if (lit) 0.95f else 0.35f), style = Stroke(2f * u, cap = StrokeCap.Round))
    }
}

fun DrawScope.drawPathNode(
    x: Float, y: Float, r: Float, col: Color, done: Boolean, next: Boolean, locked: Boolean, t: Float, u: Float
) {
    drawCircle(Color(0x66000000), radius = r * 1.06f, center = Offset(x, y + 3f * u))
    drawCircle(Color(0xF20A1418), radius = r, center = Offset(x, y))
    if (done) drawCircle(col.copy(alpha = 0.30f), radius = r * 0.96f, center = Offset(x, y))
    if (next) {
        val pulse = 0.5f + 0.5f * sin(t * PI * 2f * 1.6f)
        drawCircle(col.copy(alpha = 0.18f + 0.16f * pulse), radius = r + (7f + 9f * pulse) * u, center = Offset(x, y), style = Stroke(3f * u))
        drawCircle(col.copy(alpha = 0.30f * pulse), radius = r + (16f + 10f * pulse) * u, center = Offset(x, y), style = Stroke(1.6f * u))
    }
    drawCircle(
        if (locked) Color(0xFF43525A) else col,
        radius = r, center = Offset(x, y),
        style = Stroke(if (done) 3.4f * u else 2.4f * u)
    )
}

fun DrawScope.drawHeroMarker(ch: CharSpec, x: Float, y: Float, t: Float, u: Float) {
    drawOval(Color(0x66000000), topLeft = Offset(x - 14f * u, y - 4f * u), size = Size(28f * u, 8f * u))
    val ring = 0.4f + 0.3f * sin(t * PI * 2f)
    drawCircle(c(ch.c1).copy(alpha = 0.20f * ring), radius = 20f * u, center = Offset(x, y - 12f * u))
    withTransform({ scale(0.55f, 0.55f, pivot = Offset(x, y)) }) {
        drawHeroScaled(ch, x, y, 1, t * 7f, true, 1f)
    }
}

fun DrawScope.drawSecretNode(x: Float, y: Float, r: Float, revealed: Boolean, t: Float, u: Float) {
    if (!revealed) return
    val pulse = 0.5f + 0.5f * sin(t * PI * 2f * 1.3f)
    val col = Color(0xFFFFB84D)
    drawCircle(col.copy(alpha = 0.14f + 0.12f * pulse), radius = r + 14f * u, center = Offset(x, y))
    drawCircle(Color(0xE60B1114), radius = r, center = Offset(x, y))
    drawCircle(lerp(col, Color(0xFFB07CFF), 0.45f), radius = r, center = Offset(x, y), style = Stroke(2.4f * u))
    val q = Path()
    q.moveTo(x - r * 0.28f, y - r * 0.18f)
    q.quadraticTo(x - r * 0.05f, y - r * 0.75f, x + r * 0.32f, y - r * 0.28f)
    q.quadraticTo(x + r * 0.42f, y + r * 0.05f, x, y + r * 0.12f)
    drawPath(q, Color(0xFFFFE2AE), style = Stroke(2.4f * u, cap = StrokeCap.Round))
    drawCircle(Color(0xFFFFE2AE), radius = 1.8f * u, center = Offset(x, y + r * 0.5f))
}
