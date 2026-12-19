package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// A round emblem for each world card on the map, so every world shows its own art:
// Ashen gate and torches, Sunken Forest tree, Flame Crags lava peak, Frozen Ruins ice
// tree, Shadow Citadel spire and wisp. Uses the sliced decor sprites where they fit.
fun DrawScope.drawWorldBadge(w: WorldSpec, cx: Float, cy: Float, r: Float, t: Float, u: Float) {
    val accent = c(w.accent)
    drawCircle(Color(0xCC081014), radius = r, center = Offset(cx, cy))
    val clip = Path()
    clip.addOval(Rect(cx - r, cy - r, cx + r, cy + r))
    clipPath(clip) {
        when (w.id) {
            1 -> sunkenForestBadge(w, cx, cy, r, t)
            2 -> flameCragsBadge(w, cx, cy, r, t)
            3 -> frozenRuinsBadge(w, cx, cy, r, t)
            4 -> shadowCitadelBadge(w, cx, cy, r, t)
            else -> ashenGateBadge(w, cx, cy, r, t, u)
        }
    }
    drawCircle(accent.copy(alpha = 0.75f), radius = r, center = Offset(cx, cy), style = Stroke(2.2f * u))
    drawCircle(Color(0x33000000), radius = r * 0.91f, center = Offset(cx, cy), style = Stroke(1.2f * u))
}

private fun DrawScope.badgeSprite(
    res: Int,
    cx: Float,
    cy: Float,
    r: Float,
    heightFrac: Float,
    bottomFrac: Float,
    alpha: Float = 1f,
    tint: Color? = null
) {
    val img = SpriteBank.image(res) ?: return
    val h = r * heightFrac
    val w = h * img.width / img.height.toFloat()
    val cf = if (tint != null) ColorFilter.tint(tint, BlendMode.Modulate) else null
    drawImage(
        image = img,
        srcOffset = IntOffset(0, 0),
        srcSize = IntSize(img.width, img.height),
        dstOffset = Offset(cx - w * 0.5f, cy + r * bottomFrac - h),
        dstSize = Size(w, h),
        alpha = alpha,
        colorFilter = cf
    )
}

private fun DrawScope.ashenGateBadge(w: WorldSpec, cx: Float, cy: Float, r: Float, t: Float, u: Float) {
    val accent = c(w.accent)
    val glow = c(w.glow)
    val stone = c(w.stone)
    val top = c(w.stoneTop)
    drawRect(Color(0xFF07181B), topLeft = Offset(cx - r, cy - r), size = Size(r * 2f, r * 2f))
    drawCircle(glow.copy(alpha = 0.16f + 0.04f * sin(t * 5f)), radius = r * 0.85f, center = Offset(cx, cy - r * 0.05f))
    // stone pillars
    drawRoundRect(top, topLeft = Offset(cx - r * 0.62f, cy - r * 0.56f), size = Size(r * 0.26f, r * 1.20f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
    drawRoundRect(stone, topLeft = Offset(cx - r * 0.58f, cy - r * 0.50f), size = Size(r * 0.18f, r * 1.08f), cornerRadius = CornerRadius(r * 0.06f, r * 0.06f))
    drawRoundRect(top, topLeft = Offset(cx + r * 0.36f, cy - r * 0.56f), size = Size(r * 0.26f, r * 1.20f), cornerRadius = CornerRadius(r * 0.08f, r * 0.08f))
    drawRoundRect(stone, topLeft = Offset(cx + r * 0.40f, cy - r * 0.50f), size = Size(r * 0.18f, r * 1.08f), cornerRadius = CornerRadius(r * 0.06f, r * 0.06f))
    // arched gate and lit portal
    drawRoundRect(top, topLeft = Offset(cx - r * 0.50f, cy - r * 0.74f), size = Size(r * 1.0f, r * 0.30f), cornerRadius = CornerRadius(r * 0.50f, r * 0.50f))
    drawRoundRect(Color(0xFF061113), topLeft = Offset(cx - r * 0.34f, cy - r * 0.44f), size = Size(r * 0.68f, r * 0.92f), cornerRadius = CornerRadius(r * 0.34f, r * 0.34f))
    drawRoundRect(accent.copy(alpha = 0.28f + 0.08f * sin(t * 4f)), topLeft = Offset(cx - r * 0.27f, cy - r * 0.36f), size = Size(r * 0.54f, r * 0.78f), cornerRadius = CornerRadius(r * 0.27f, r * 0.27f))
    drawRoundRect(accent.copy(alpha = 0.75f), topLeft = Offset(cx - r * 0.34f, cy - r * 0.44f), size = Size(r * 0.68f, r * 0.92f), cornerRadius = CornerRadius(r * 0.34f, r * 0.34f), style = Stroke(2f))
    drawKeyhole(cx, cy + r * 0.02f, r * 0.15f, Color(0xFF031412), u)
    // torches
    val fl = 0.75f + 0.25f * sin(t * 7f)
    drawCircle(accent.copy(alpha = 0.30f), radius = r * 0.22f * fl, center = Offset(cx - r * 0.49f, cy - r * 0.18f))
    drawCircle(Color(0xFFFFD27A), radius = r * 0.09f, center = Offset(cx - r * 0.49f, cy - r * 0.18f))
    drawCircle(accent.copy(alpha = 0.30f), radius = r * 0.22f * fl, center = Offset(cx + r * 0.49f, cy - r * 0.18f))
    drawCircle(Color(0xFFFFD27A), radius = r * 0.09f, center = Offset(cx + r * 0.49f, cy - r * 0.18f))
    // ground strip
    drawRect(Color(0xFF0B2224), topLeft = Offset(cx - r, cy + r * 0.60f), size = Size(r * 2f, r * 0.45f))
    drawRect(accent.copy(alpha = 0.35f), topLeft = Offset(cx - r, cy + r * 0.60f), size = Size(r * 2f, r * 0.05f))
}

private fun DrawScope.sunkenForestBadge(w: WorldSpec, cx: Float, cy: Float, r: Float, t: Float) {
    val accent = c(w.accent)
    val glow = c(w.glow)
    drawRect(Color(0xFF07190F), topLeft = Offset(cx - r, cy - r), size = Size(r * 2f, r * 2f))
    drawCircle(glow.copy(alpha = 0.18f), radius = r * 0.90f, center = Offset(cx, cy - r * 0.05f))
    badgeSprite(R.drawable.deco_tree3, cx, cy, r, 1.62f, 0.78f, 1f)
    // hanging vines
    var i = 0
    while (i < 3) {
        val vx = cx - r * 0.52f + i * r * 0.52f
        val sway = sin(t * 2.2f + i * 1.7f) * r * 0.05f
        drawLine(accent.copy(alpha = 0.45f), Offset(vx, cy - r * 0.75f), Offset(vx + sway, cy - r * 0.18f), strokeWidth = 1.6f)
        i++
    }
    // fireflies
    i = 0
    while (i < 5) {
        val a = t * 1.4f + i * 1.9f
        val fx = cx + cos(a) * r * 0.58f
        val fy = cy + sin(a * 1.3f) * r * 0.52f
        drawCircle(accent.copy(alpha = 0.65f), radius = r * 0.045f, center = Offset(fx, fy))
        i++
    }
}

private fun DrawScope.flameCragsBadge(w: WorldSpec, cx: Float, cy: Float, r: Float, t: Float) {
    val accent = c(w.accent)
    val stone = c(w.stone)
    drawRect(Color(0xFF1B0805), topLeft = Offset(cx - r, cy - r), size = Size(r * 2f, r * 2f))
    drawCircle(accent.copy(alpha = 0.22f), radius = r * 0.85f, center = Offset(cx, cy + r * 0.25f))
    val back = Path()
    back.moveTo(cx - r * 0.95f, cy + r * 0.66f)
    back.lineTo(cx - r * 0.42f, cy - r * 0.22f)
    back.lineTo(cx - r * 0.12f, cy + r * 0.18f)
    back.lineTo(cx + r * 0.28f, cy - r * 0.44f)
    back.lineTo(cx + r * 0.92f, cy + r * 0.66f)
    back.close()
    drawPath(back, stone.copy(alpha = 0.85f))
    drawPath(back, accent.copy(alpha = 0.35f), style = Stroke(1.6f))
    val front = Path()
    front.moveTo(cx - r * 0.72f, cy + r * 0.68f)
    front.lineTo(cx - r * 0.14f, cy - r * 0.62f)
    front.lineTo(cx + r * 0.08f, cy - r * 0.10f)
    front.lineTo(cx + r * 0.36f, cy - r * 0.30f)
    front.lineTo(cx + r * 0.76f, cy + r * 0.68f)
    front.close()
    drawPath(front, Color(0xFF2A120C))
    drawPath(front, accent.copy(alpha = 0.85f), style = Stroke(1.8f))
    // lava pool at the base
    drawOval(Color(0xFFFF5A1E).copy(alpha = 0.55f), topLeft = Offset(cx - r * 0.76f, cy + r * 0.40f), size = Size(r * 1.52f, r * 0.46f))
    drawOval(Color(0xFFFFC46A), topLeft = Offset(cx - r * 0.52f, cy + r * 0.47f), size = Size(r * 1.04f, r * 0.24f))
    // rising embers
    var i = 0
    while (i < 6) {
        val ex = cx - r * 0.55f + i * r * 0.22f + sin(t * 1.7f + i) * r * 0.06f
        val ey = cy + r * 0.42f - ((t * 24f + i * 19f) % (r * 1.05f))
        drawCircle(Color(0xFFFFB067).copy(alpha = 0.85f), radius = r * 0.045f, center = Offset(ex, ey))
        i++
    }
}

private fun DrawScope.frozenRuinsBadge(w: WorldSpec, cx: Float, cy: Float, r: Float, t: Float) {
    val snow = Color(0xFFB5ECFF)
    val glow = c(w.glow)
    drawRect(Color(0xFF07182A), topLeft = Offset(cx - r, cy - r), size = Size(r * 2f, r * 2f))
    drawCircle(glow.copy(alpha = 0.20f), radius = r * 0.90f, center = Offset(cx, cy - r * 0.05f))
    badgeSprite(R.drawable.deco_icetree, cx, cy, r, 1.60f, 0.78f, 1f, tint = Color(0xFFC8F2FF))
    drawOval(snow.copy(alpha = 0.35f), topLeft = Offset(cx - r * 0.76f, cy + r * 0.48f), size = Size(r * 1.52f, r * 0.42f))
    drawOval(Color(0xFFE8F8FF).copy(alpha = 0.55f), topLeft = Offset(cx - r * 0.56f, cy + r * 0.54f), size = Size(r * 1.12f, r * 0.26f))
    // snowflakes
    var i = 0
    while (i < 7) {
        val fx = cx + sin(t * 0.8f + i * 1.7f) * r * 0.66f
        val fy = cy - r * 0.78f + ((t * 16f + i * 23f) % (r * 1.5f))
        drawCircle(Color.White.copy(alpha = 0.65f), radius = r * 0.032f, center = Offset(fx, fy))
        i++
    }
}

private fun DrawScope.shadowCitadelBadge(w: WorldSpec, cx: Float, cy: Float, r: Float, t: Float) {
    val accent = c(w.accent)
    drawRect(Color(0xFF0B0714), topLeft = Offset(cx - r, cy - r), size = Size(r * 2f, r * 2f))
    drawCircle(accent.copy(alpha = 0.18f), radius = r * 0.88f, center = Offset(cx, cy - r * 0.10f))
    // side turrets
    drawRoundRect(Color(0xFF251645), topLeft = Offset(cx - r * 0.44f, cy - r * 0.12f), size = Size(r * 0.19f, r * 0.76f), cornerRadius = CornerRadius(r * 0.04f, r * 0.04f))
    drawRoundRect(Color(0xFF251645), topLeft = Offset(cx + r * 0.25f, cy - r * 0.12f), size = Size(r * 0.19f, r * 0.76f), cornerRadius = CornerRadius(r * 0.04f, r * 0.04f))
    val spire = Path()
    spire.moveTo(cx - r * 0.22f, cy + r * 0.66f)
    spire.lineTo(cx - r * 0.16f, cy - r * 0.10f)
    spire.lineTo(cx - r * 0.06f, cy - r * 0.84f)
    spire.lineTo(cx + r * 0.06f, cy - r * 0.84f)
    spire.lineTo(cx + r * 0.16f, cy - r * 0.10f)
    spire.lineTo(cx + r * 0.22f, cy + r * 0.66f)
    spire.close()
    drawPath(spire, Color(0xFF1E1038))
    drawPath(spire, accent.copy(alpha = 0.85f), style = Stroke(2f))
    // glowing windows
    drawRoundRect(accent.copy(alpha = 0.85f), topLeft = Offset(cx - r * 0.055f, cy - r * 0.06f), size = Size(r * 0.11f, r * 0.16f), cornerRadius = CornerRadius(r * 0.04f, r * 0.04f))
    drawRoundRect(accent.copy(alpha = 0.65f), topLeft = Offset(cx - r * 0.07f, cy + r * 0.20f), size = Size(r * 0.14f, r * 0.18f), cornerRadius = CornerRadius(r * 0.05f, r * 0.05f))
    // wisp
    val wx = cx + cos(t * 2.2f) * r * 0.40f
    val wy = cy - r * 0.48f + sin(t * 3.1f) * r * 0.16f
    drawCircle(accent.copy(alpha = 0.24f), radius = r * 0.19f, center = Offset(wx, wy))
    drawCircle(Color.White.copy(alpha = 0.9f), radius = r * 0.055f, center = Offset(wx, wy))
    drawLine(accent.copy(alpha = 0.45f), Offset(wx, wy + r * 0.10f), Offset(wx - cos(t * 2.2f) * r * 0.16f, wy + r * 0.24f), strokeWidth = 1.6f)
}
