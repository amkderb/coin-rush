package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

// Every tile, backdrop band and panel edge is made of hard squares drawn here, so the
// whole game shares the sprite art's pixel grid. Nothing anti-aliases, nothing glows softly.
const val PX_TILE = 24f

// ---------------------------------------------------------------- stepped paints
// Hard colour steps in place of smooth gradients.
private fun stepped(colors: List<Color>): Array<Pair<Float, Color>> {
    val n = colors.size
    val stops = ArrayList<Pair<Float, Color>>(n * 2)
    for (i in 0 until n) {
        val a = i.toFloat() / n
        val b = (i + 1).toFloat() / n - 0.001f
        stops.add(a to colors[i])
        stops.add(b.coerceAtLeast(a) to colors[i])
    }
    return stops.toTypedArray()
}

fun bandV(colors: List<Color>, startY: Float = 0f, endY: Float = VIEW_H): Brush {
    if (colors.size <= 1) return SolidColor(colors.firstOrNull() ?: Color.Black)
    return Brush.linearGradient(colorStops = stepped(colors), start = Offset(0f, startY), end = Offset(0f, endY))
}

fun bandH(colors: List<Color>, startX: Float = 0f, endX: Float = 200f): Brush {
    if (colors.size <= 1) return SolidColor(colors.firstOrNull() ?: Color.Black)
    return Brush.linearGradient(colorStops = stepped(colors), start = Offset(startX, 0f), end = Offset(endX, 0f))
}

fun bandR(colors: List<Color>, center: Offset = Offset.Zero, radius: Float = 64f): Brush {
    if (colors.size <= 1) return SolidColor(colors.firstOrNull() ?: Color.Black)
    return Brush.radialGradient(colorStops = stepped(colors), center = center, radius = radius)
}

// ------------------------------------------------------------------ hard shapes

fun DrawScope.pxRect(
    color: Color,
    topLeft: Offset = Offset.Zero,
    size: Size = this.size,
    cornerRadius: CornerRadius = CornerRadius.Zero,
    alpha: Float = 1f,
    style: DrawStyle = Fill,
    colorFilter: ColorFilter? = null,
    blendMode: BlendMode = DrawScope.DefaultBlendMode
) {
    drawRect(color, topLeft, size, alpha, style, colorFilter, blendMode)
}

fun DrawScope.pxOval(
    color: Color,
    topLeft: Offset = Offset.Zero,
    size: Size = this.size,
    alpha: Float = 1f,
    style: DrawStyle = Fill,
    colorFilter: ColorFilter? = null,
    blendMode: BlendMode = DrawScope.DefaultBlendMode
) {
    val step = max(2f, size.height / 3f)
    drawRect(color, Offset(topLeft.x + step, topLeft.y), Size(max(1f, size.width - step * 2f), step), alpha, style, colorFilter, blendMode)
    drawRect(color, topLeft + Offset(0f, step), Size(size.width, max(1f, size.height - step * 2f)), alpha, style, colorFilter, blendMode)
    drawRect(color, Offset(topLeft.x + step, topLeft.y + size.height - step), Size(max(1f, size.width - step * 2f), step), alpha, style, colorFilter, blendMode)
}

fun DrawScope.pxDisc(
    color: Color,
    radius: Float = this.size.minDimension / 2f,
    center: Offset = this.center,
    alpha: Float = 1f,
    style: DrawStyle = Fill,
    colorFilter: ColorFilter? = null,
    blendMode: BlendMode = DrawScope.DefaultBlendMode
) {
    val block = max(2f, radius / 4f)
    val rows = (radius * 2f / block).toInt().coerceAtLeast(2)
    var i = 0
    while (i < rows) {
        val y = center.y - radius + i * block
        val dy = (y + block * 0.5f) - center.y
        val half = kotlin.math.sqrt(max(0f, radius * radius - dy * dy))
        val w = (floor(half / block) * block * 2f).coerceIn(block, radius * 2f)
        if (style is Stroke) {
            if (i == 0 || i == rows - 1) {
                drawRect(color, Offset(center.x - w * 0.5f, y), Size(w, block), alpha, style, colorFilter, blendMode)
            } else {
                drawRect(color, Offset(center.x - w * 0.5f, y), Size(block, block), alpha, style, colorFilter, blendMode)
                drawRect(color, Offset(center.x + w * 0.5f - block, y), Size(block, block), alpha, style, colorFilter, blendMode)
            }
        } else {
            drawRect(color, Offset(center.x - w * 0.5f, y), Size(w, block), alpha, style, colorFilter, blendMode)
        }
        i++
    }
}

fun DrawScope.pxDisc(
    brush: Brush,
    radius: Float = this.size.minDimension / 2f,
    center: Offset = this.center,
    alpha: Float = 1f,
    style: DrawStyle = Fill,
    colorFilter: ColorFilter? = null,
    blendMode: BlendMode = DrawScope.DefaultBlendMode
) {
    drawCircle(brush, radius, center, alpha, style, colorFilter, blendMode)
}

// A hard two-tone frame with cut corners: the panel look for every overlay.
fun DrawScope.pxFrame(x: Float, y: Float, w: Float, h: Float, edge: Color, fill: Color, thick: Float = 2f) {
    val t = thick.coerceAtLeast(1f)
    drawRect(fill, Offset(x, y), Size(w, h))
    drawRect(edge, Offset(x, y), Size(w, t))
    drawRect(edge, Offset(x, y + h - t), Size(w, t))
    drawRect(edge, Offset(x, y), Size(t, h))
    drawRect(edge, Offset(x + w - t, y), Size(t, h))
    val cut = t
    drawRect(fill, Offset(x, y), Size(cut, cut))
    drawRect(fill, Offset(x + w - cut, y), Size(cut, cut))
    drawRect(fill, Offset(x, y + h - cut), Size(cut, cut))
    drawRect(fill, Offset(x + w - cut, y + h - cut), Size(cut, cut))
}

// Chunky bloom: nested hard squares instead of a soft radial glow.
fun DrawScope.pxBloom(color: Color, radius: Float, center: Offset, steps: Int = 3) {
    var r = radius
    var i = 0
    while (i < steps && r > 1f) {
        val a = 0.10f + 0.06f * i
        drawRect(color.copy(alpha = a), Offset(center.x - r, center.y - r), Size(r * 2f, r * 2f))
        r *= 0.62f
        i++
    }
}

fun DrawScope.pxShadow(cx: Float, y: Float, w: Float, alpha: Float = 0.42f) {
    val step = max(2f, w / 6f)
    drawRect(Color.Black.copy(alpha = alpha), Offset(cx - w * 0.5f + step, y - step), Size(w - step * 2f, step))
    drawRect(Color.Black.copy(alpha = alpha * 0.8f), Offset(cx - w * 0.5f - step, y), Size(w + step * 2f, step))
}

// A slash trail made of stacked quads along the swing arc.
fun DrawScope.pxSlash(cx: Float, cy: Float, radius: Float, fromDeg: Float, sweepDeg: Float, color: Color, quad: Float = 9f, alpha: Float = 1f) {
    if (alpha <= 0.01f) return
    val steps = 10
    var i = 0
    while (i <= steps) {
        val a = ((fromDeg + sweepDeg * i / steps) * PI / 180f).toFloat()
        val x = cx + cos(a) * radius
        val y = cy + sin(a) * radius
        val s = quad * (0.55f + 0.45f * (1f - i.toFloat() / steps))
        drawRect(color.copy(alpha = alpha), Offset(x - s * 0.5f, y - s * 0.5f), Size(s, s))
        i++
    }
}

// ---------------------------------------------------------------------- tiles
// Eight 24px tiles per world, drawn from that world's palette: ground top, ground fill,
// top-left cap, top-right cap, platform middle, platform left, platform right, hazard.

private fun pxw(stone: Color, top: Color): Color = Color(
    (stone.red * 0.6f + top.red * 0.4f),
    (stone.green * 0.6f + top.green * 0.4f),
    (stone.blue * 0.6f + top.blue * 0.4f),
    1f
)

fun DrawScope.pxTile(world: Int, idx: Int, x: Float, y: Float) {
    val w = Content.world(world)
    val stone = c(w.stone)
    val top = c(w.stoneTop)
    val accent = c(w.accent)
    val glow = c(w.glow)
    val dark = Color(stone.red * 0.55f, stone.green * 0.55f, stone.blue * 0.55f, 1f)
    val lit = Color(
        (top.red * 0.75f + 0.25f),
        (top.green * 0.75f + 0.25f),
        (top.blue * 0.75f + 0.25f),
        1f
    )
    val speck = pxw(stone, top)
    val x0 = floor(x)
    val y0 = floor(y)
    when (idx) {
        0, 2, 3 -> {
            drawRect(stone, Offset(x0, y0 + 9f), Size(PX_TILE, PX_TILE - 9f))
            drawRect(dark, Offset(x0, y0 + PX_TILE - 5f), Size(PX_TILE, 5f))
            drawRect(speck, Offset(x0 + 3f, y0 + 15f), Size(3f, 3f))
            drawRect(speck, Offset(x0 + 14f, y0 + 18f), Size(3f, 3f))
            drawRect(glow, Offset(x0, y0), Size(PX_TILE, 2f))
            drawRect(top, Offset(x0, y0 + 2f), Size(PX_TILE, 5f))
            drawRect(lit, Offset(x0, y0 + 2f), Size(PX_TILE, 1f))
            drawRect(dark, Offset(x0, y0 + 7f), Size(PX_TILE, 1f))
            drawRect(dark, Offset(x0, y0 + 13f), Size(PX_TILE, 1f))
            drawRect(dark, Offset(x0 + 11f, y0 + 9f), Size(1f, 4f))
            if (idx == 2) {
                drawRect(top, Offset(x0, y0), Size(3f, PX_TILE))
                drawRect(dark, Offset(x0 + 3f, y0), Size(1f, PX_TILE))
            }
            if (idx == 3) {
                drawRect(top, Offset(x0 + PX_TILE - 3f, y0), Size(3f, PX_TILE))
                drawRect(dark, Offset(x0 + PX_TILE - 4f, y0), Size(1f, PX_TILE))
            }
        }
        1 -> {
            drawRect(stone, Offset(x0, y0), Size(PX_TILE, PX_TILE))
            drawRect(speck, Offset(x0 + 3f, y0 + 4f), Size(3f, 3f))
            drawRect(speck, Offset(x0 + 15f, y0 + 11f), Size(3f, 3f))
            drawRect(speck, Offset(x0 + 6f, y0 + 17f), Size(3f, 3f))
            drawRect(dark, Offset(x0, y0 + 11f), Size(PX_TILE, 1f))
            drawRect(dark, Offset(x0 + 11f, y0), Size(1f, 11f))
            drawRect(dark, Offset(x0 + 5f, y0 + 12f), Size(1f, 7f))
            drawRect(dark, Offset(x0, y0 + PX_TILE - 5f), Size(PX_TILE, 5f))
        }
        4, 5, 6 -> {
            val left = if (idx == 5) x0 + 2f else x0
            val right = if (idx == 6) x0 + PX_TILE - 2f else x0 + PX_TILE
            val ww = max(2f, right - left)
            drawRect(glow, Offset(left, y0), Size(ww, 2f))
            drawRect(top, Offset(left, y0 + 2f), Size(ww, 5f))
            drawRect(lit, Offset(left, y0 + 2f), Size(ww, 1f))
            drawRect(stone, Offset(left, y0 + 7f), Size(ww, 7f))
            drawRect(dark, Offset(left, y0 + 14f), Size(ww, 4f))
            drawRect(speck, Offset(left + 4f, y0 + 9f), Size(3f, 3f))
            if (idx == 5) {
                drawRect(top, Offset(x0, y0), Size(2f, 18f))
            }
            if (idx == 6) {
                drawRect(top, Offset(x0 + PX_TILE - 2f, y0), Size(2f, 18f))
            }
        }
        else -> {
            if (world == 4) {
                drawRect(Color(0xFF1A0E2C), Offset(x0, y0 + 12f), Size(PX_TILE, 12f))
                var i = 0
                while (i < 3) {
                    val bx = x0 + 3f + i * 7f
                    drawRect(accent, Offset(bx, y0 + 8f), Size(6f, 4f))
                    drawRect(glow, Offset(bx + 2f, y0 + 2f), Size(2f, 10f))
                    i++
                }
            } else {
                val core = if (world == 3) Color(0xFFEAF7FF) else Color(0xFFFFD27A)
                drawRect(accent, Offset(x0, y0 + 9f), Size(PX_TILE, 15f))
                drawRect(core, Offset(x0, y0 + 13f), Size(PX_TILE, 11f))
                var dx = 0
                while (dx < 24) {
                    drawRect(Color(0xFFFFF6D8), Offset(x0 + dx, y0 + 15f), Size(2f, 7f))
                    dx += 3
                }
                drawRect(glow, Offset(x0 + 2f, y0 + 10f), Size(2f, 2f))
                drawRect(glow, Offset(x0 + 15f, y0 + 10f), Size(2f, 2f))
            }
        }
    }
}

fun DrawScope.pxGround(s: RectX, world: Int) {
    val x0 = floor(s.x)
    val x1 = floor(s.x + s.w)
    val y0 = floor(s.y)
    if (x1 - x0 < 2f) return
    pxTile(world, 2, x0, y0)
    var x = x0 + PX_TILE
    while (x + PX_TILE <= x1) {
        pxTile(world, 0, x, y0)
        x += PX_TILE
    }
    if (x1 - x > 2f) pxTile(world, 3, x1 - PX_TILE, y0)
    var y = y0 + PX_TILE
    val bottom = y0 + max(s.h, PX_TILE)
    while (y < bottom) {
        var fx = x0
        while (fx + PX_TILE <= x1) {
            pxTile(world, 1, fx, y)
            fx += PX_TILE
        }
        y += PX_TILE
    }
}

fun DrawScope.pxPlatform(s: RectX, world: Int) {
    val x0 = floor(s.x)
    val x1 = floor(s.x + s.w)
    val y0 = floor(s.y)
    if (x1 - x0 < 2f) return
    pxTile(world, 5, x0, y0)
    var x = x0 + PX_TILE
    while (x + PX_TILE < x1 - PX_TILE + 1f) {
        pxTile(world, 4, x, y0)
        x += PX_TILE
    }
    pxTile(world, 6, max(x0, x1 - PX_TILE), y0)
}

fun DrawScope.pxHazardStrip(x0: Float, x1: Float, y: Float, world: Int) {
    var x = floor(x0)
    val end = floor(x1)
    val top = floor(y) - 8f
    while (x < end) {
        pxTile(world, 7, x, top)
        x += PX_TILE
    }
}

// ------------------------------------------------------------- parallax backdrops
// Three blocky silhouette layers per world, each scrolling at its own speed.
private fun hash01(i: Int, salt: Int): Float {
    var h = i * 374761393 + salt * 668265263
    h = (h xor (h shr 13)) * 1274126177
    h = h xor (h shr 16)
    val v = (h and 0x7FFFFFFF) % 1000
    return v / 1000f
}

private fun DrawScope.skyShape(world: Int, i: Int, x: Float, baseY: Float, h: Float, col: Color, col2: Color) {
    val wide = 30f + hash01(i, world + 11) * 34f
    when (world) {
        1 -> {
            drawRect(col, Offset(x, baseY - h * 0.55f), Size(6f, h * 0.55f))
            var k = 0
            while (k < 3) {
                val cw = 16f + hash01(i * 7 + k, 3) * 18f
                val cy = baseY - h * 0.55f - k * 12f
                drawRect(col, Offset(x - cw * 0.5f + 3f, cy - 10f), Size(cw, 10f))
                drawRect(col2, Offset(x - cw * 0.5f + 3f, cy - 10f), Size(cw, 2f))
                k++
            }
        }
        2, 3 -> {
            var k = 0
            while (k < 4) {
                val sw = wide * (1f - k * 0.22f)
                val sh = h * (0.28f)
                drawRect(col, Offset(x + k * wide * 0.1f, baseY - sh * (k + 1)), Size(sw, sh + 1f))
                k++
            }
            drawRect(col2, Offset(x + wide * 0.3f, baseY - h), Size(3f, h * 0.4f))
        }
        4 -> {
            drawRect(col, Offset(x, baseY - h), Size(wide * 0.6f, h))
            drawRect(col2, Offset(x + 2f, baseY - h), Size(2f, h))
            drawRect(col2, Offset(x + wide * 0.3f, baseY - h + 10f), Size(4f, 6f))
            drawRect(col2, Offset(x + wide * 0.3f, baseY - h + 26f), Size(4f, 6f))
        }
        else -> {
            drawRect(col, Offset(x, baseY - h * 0.85f), Size(wide * 0.5f, h * 0.85f))
            drawRect(col, Offset(x + wide * 0.5f, baseY - h * 0.55f), Size(wide * 0.4f, h * 0.55f))
            drawRect(col2, Offset(x + 1f, baseY - h * 0.85f), Size(2f, h * 0.85f))
        }
    }
}

fun DrawScope.pxBackdrop(world: Int, camX: Float, viewW: Float) {
    val w = Content.world(world)
    val bg1 = c(w.bg1)
    val bg2 = c(w.bg2)
    val stone = c(w.stone)
    val top = c(w.stoneTop)
    drawRect(bandV(listOf(bg1, bg2, mixColor(bg2, stone, 0.35f)), startY = 0f, endY = VIEW_H), Offset.Zero, Size(viewW, VIEW_H))
    pxBackdropLayers(world, camX, viewW, GROUND_Y + 26f)
    // a few hard stars above the horizon
    var i = 0
    while (i < 26) {
        val sx = ((i * 97f + hash01(i, 5) * 220f) - camX * 0.04f) % viewW
        val sy = 12f + hash01(i, 9) * 150f
        if (sx > 0f) {
            drawRect(c(w.glow).copy(alpha = 0.35f + hash01(i, 3) * 0.3f), Offset(floor(sx), floor(sy)), Size(2f, 2f))
        }
        i++
    }
    if (top.red < 0f) return
}

fun DrawScope.pxBackdropLayers(world: Int, camX: Float, viewW: Float, baseH: Float) {
    val w = Content.world(world)
    val bg2 = c(w.bg2)
    val stone = c(w.stone)
    val top = c(w.stoneTop)
    val accent = c(w.accent)
    val cols = listOf(
        mixColor(bg2, stone, 0.45f),
        mixColor(bg2, stone, 0.75f),
        stone
    )
    val accents = listOf(mixColor(bg2, stone, 0.62f), stone, mixColor(stone, accent, 0.30f))
    val speeds = floatArrayOf(0.05f, 0.16f, 0.34f)
    val steps = floatArrayOf(96f, 128f, 84f)
    val heights = floatArrayOf(0.45f, 0.62f, 0.82f)
    var layer = 0
    while (layer <= 2) {
        val step = steps[layer]
        val col = cols[layer]
        val col2 = accents[layer]
        val baseY = baseH * (0.42f + 0.22f * layer)
        val off = -(camX * speeds[layer]) % step
        var n = 0
        while (n < 12) {
            val x = off + n * step
            if (x > -step && x < viewW + step) {
                val idx = n + (camX * speeds[layer] / step).toInt()
                val h = baseH * heights[layer] * (0.55f + hash01(idx, layer + 21) * 0.7f)
                skyShape(world, idx, x, baseY, h, col, col2)
            }
            n++
        }
        layer++
    }
    if (top.red < 0f) return
}

private fun mixColor(a: Color, b: Color, t: Float): Color = Color(
    a.red + (b.red - a.red) * t,
    a.green + (b.green - a.green) * t,
    a.blue + (b.blue - a.blue) * t,
    1f
)

// Small pixel motes drifting for each world's weather.
fun DrawScope.pxMotes(world: Int, t: Float, viewW: Float, camX: Float, count: Int) {
    val col = c(Content.world(world).glow)
    var i = 0
    while (i < count) {
        val speed = 8f + (i % 4) * 6f
        var x = (t * speed + i * 137f + camX * 0.3f) % (viewW + 40f)
        if (x < 0f) x += viewW + 40f
        var y = VIEW_H - ((t * (14f + (i % 3) * 9f) + i * 91f) % (VIEW_H + 40f))
        if (y < 0f) y += VIEW_H
        val s = 2f + (i % 3) * 2f
        drawRect(col.copy(alpha = 0.35f + (i % 3) * 0.16f), Offset(floor(x - 20f), floor(y)), Size(s, s))
        i++
    }
}

// --------------------------------------------------------------- pixel icons
private val HEART_MASK = arrayOf(
    "01100110",
    "11111111",
    "11111111",
    "11111111",
    "01111110",
    "00111100",
    "00011000"
)

fun DrawScope.pxHeart(cx: Float, cy: Float, size: Float, col: Color, dark: Color, fill: Float = 1f) {
    val rows = HEART_MASK.size
    val s = size / 8f
    val left = cx - size * 0.5f
    val top = cy - rows * s * 0.5f
    var r = 0
    while (r < rows) {
        val line = HEART_MASK[r]
        var cc = 0
        while (cc < 8) {
            if (line[cc] == '1') {
                val keep = fill >= 1f || r < rows * fill
                drawRect(if (keep) col else col.copy(alpha = 0.18f), Offset(left + cc * s, top + r * s), Size(s, s))
            }
            cc++
        }
        r++
    }
    drawRect(dark, Offset(left, top), Size(s, s))
}

private val COIN_MASK = arrayOf(
    "00111100",
    "01111110",
    "11100111",
    "11000011",
    "11000011",
    "11100111",
    "01111110",
    "00111100"
)

fun DrawScope.pxCoin(cx: Float, cy: Float, size: Float, squash: Float = 1f, col: Color = Color(0xFFFFD54A), edge: Color = Color(0xFFB97C14)) {
    val s = size / 8f
    val w = (8f * s * squash).coerceAtLeast(2f)
    val left = cx - w * 0.5f
    val top = cy - 4f * s
    var r = 0
    while (r < COIN_MASK.size) {
        val line = COIN_MASK[r]
        var runStart = -1
        var k = 0
        while (k <= 8) {
            val on = k < 8 && line[k] == '1'
            if (on && runStart < 0) runStart = k
            if (!on && runStart >= 0) {
                val x0 = left + runStart * (w / 8f)
                val x1 = left + k * (w / 8f)
                val inner = r in 2..5 && runStart > 0 && k < 8
                drawRect(if (inner) col else edge, Offset(x0, top + r * s), Size(max(1f, x1 - x0), s))
                runStart = -1
            }
            k++
        }
        r++
    }
}

fun DrawScope.pxKey(cx: Float, cy: Float, size: Float, col: Color) {
    val s = (size / 8f).coerceAtLeast(1f)
    val x0 = floor(cx - 4.5f * s)
    val y0 = floor(cy - 2.5f * s)
    // bow: a 5x5 block ring with a clear hole so it reads as a key, not a clover
    drawRect(col, Offset(x0, y0), Size(5f * s, s))
    drawRect(col, Offset(x0, y0 + 4f * s), Size(5f * s, s))
    drawRect(col, Offset(x0, y0 + s), Size(s, 3f * s))
    drawRect(col, Offset(x0 + 4f * s, y0 + s), Size(s, 3f * s))
    // shaft and two teeth
    drawRect(col, Offset(x0 + 5f * s, y0 + 2f * s), Size(4.5f * s, s))
    drawRect(col, Offset(x0 + 6.4f * s, y0 + 3f * s), Size(s, 1.5f * s))
    drawRect(col, Offset(x0 + 8f * s, y0 + 3f * s), Size(s, s))
}
