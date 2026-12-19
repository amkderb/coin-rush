package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.sin

// Per-class body proportions so the shared knight sprite reads as seven different silhouettes.
fun heroBodyScaleX(id: String): Float = when (id) {
    "slime" -> 1.20f
    "stone" -> 1.12f
    "ranger" -> 0.90f
    "flame" -> 0.94f
    "wind" -> 0.86f
    "vamp" -> 0.98f
    else -> 0.96f
}

fun heroBodyScaleY(id: String): Float = when (id) {
    "slime" -> 0.80f
    "stone" -> 1.10f
    "ranger" -> 1.05f
    "flame" -> 1.02f
    "wind" -> 1.06f
    "vamp" -> 1.08f
    else -> 1.00f
}

// Canvas overlays drawn over the hero sprite (local space: origin at the feet, y up negative).
fun DrawScope.drawHeroClassOverlay(id: String, c1: Color, c2: Color, walk: Float, moving: Boolean) {
    when (id) {
        "shadow" -> drawShadowCoatOverlay(c1, c2, walk, moving)
        "slime" -> drawSlimeGelOverlay(c1, c2, walk, moving)
        "stone" -> drawStoneSlabOverlay(c1, c2)
        "ranger" -> drawRangerHoodOverlay(c1, c2)
        "flame" -> drawFlameCrownOverlay(c1, walk)
        "wind" -> drawWindScarfOverlay(c1, walk, moving)
        "vamp" -> drawVampCollarOverlay(c1, c2, walk, moving)
        else -> drawShadowCoatOverlay(c1, c2, walk, moving)
    }
}

private fun DrawScope.drawShadowCoatOverlay(c1: Color, c2: Color, walk: Float, moving: Boolean) {
    val sway = sin(walk) * (if (moving) 3.2f else 1.2f)
    val coat = Path()
    coat.moveTo(-2f, -31f)
    coat.quadraticTo(-16f, -29f, -22f - sway, -4f)
    coat.lineTo(-14f - sway * 0.4f, -2f)
    coat.quadraticTo(-12f, -15f, -4f, -19f)
    coat.close()
    drawPath(coat, c2)
    drawPath(coat, Color(0xFF07060F), style = Stroke(3f, join = StrokeJoin.Round))
    drawPath(coat, c1.copy(alpha = 0.9f), style = Stroke(1.4f, join = StrokeJoin.Round))
    // long-coat collar and rim light
    val collar = Path()
    collar.moveTo(-8f, -37f)
    collar.lineTo(-12.5f, -46f)
    collar.lineTo(-4f, -40f)
    collar.lineTo(4f, -40f)
    collar.lineTo(12.5f, -46f)
    collar.lineTo(8f, -37f)
    collar.close()
    drawPath(collar, c2)
    drawPath(collar, c1.copy(alpha = 0.8f), style = Stroke(1.3f, join = StrokeJoin.Round))
    drawLine(c1.copy(alpha = 0.75f), Offset(14f, -37f), Offset(15.5f, -18f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    drawLine(c1.copy(alpha = 0.5f), Offset(10f, -41f), Offset(14f, -35f), strokeWidth = 1.6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSlimeGelOverlay(c1: Color, c2: Color, walk: Float, moving: Boolean) {
    val wob = sin(walk * 2f) * (if (moving) 2.6f else 1.4f)
    val hop = sin(walk * 2f) * 1.2f
    drawOval(
        c1.copy(alpha = 0.34f),
        topLeft = Offset(-21f - wob * 0.5f, -45f + hop),
        size = Size(42f + wob, 44f)
    )
    drawOval(
        c2.copy(alpha = 0.26f),
        topLeft = Offset(-18f - wob * 0.3f, -42f + hop),
        size = Size(36f + wob * 0.6f, 38f)
    )
    drawOval(
        c1.copy(alpha = 0.50f),
        topLeft = Offset(-21f - wob * 0.5f, -45f + hop),
        size = Size(42f + wob, 44f),
        style = Stroke(1.6f)
    )
    // glossy highlights and wobbling gel beads
    drawOval(Color.White.copy(alpha = 0.42f), topLeft = Offset(-13f, -36f + hop), size = Size(13f, 6f))
    drawCircle(Color.White.copy(alpha = 0.35f), radius = 2.4f, center = Offset(10f, -31f + hop))
    drawCircle(c1.copy(alpha = 0.55f), radius = 2.8f, center = Offset(16f + wob, -10f + hop))
    drawCircle(c1.copy(alpha = 0.38f), radius = 2.0f, center = Offset(-17f - wob, -16f + hop))
}

private fun DrawScope.drawStoneSlabOverlay(c1: Color, c2: Color) {
    val slab = lerp(c1, Color.White, 0.18f)
    drawRoundRect(c2, topLeft = Offset(-23f, -36f), size = Size(14f, 12f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(slab, topLeft = Offset(-22f, -35f), size = Size(12f, 3.5f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawLine(Color(0xFF232B30), Offset(-19f, -28f), Offset(-14f, -26f), strokeWidth = 1.2f, cap = StrokeCap.Round)
    drawRoundRect(c2, topLeft = Offset(9f, -36f), size = Size(14f, 12f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(slab, topLeft = Offset(10f, -35f), size = Size(12f, 3.5f), cornerRadius = CornerRadius(1.5f, 1.5f))
    drawLine(Color(0xFF232B30), Offset(14f, -27f), Offset(20f, -29f), strokeWidth = 1.2f, cap = StrokeCap.Round)
    drawGlowRune("stone", -16f, -30f, 2.4f, lerp(c1, Color.White, 0.4f))
    drawGlowRune("stone", 16f, -30f, 2.4f, lerp(c1, Color.White, 0.4f))
}

private fun DrawScope.drawRangerHoodOverlay(c1: Color, c2: Color) {
    // quiver on the back
    rotate(-24f, pivot = Offset(-11f, -26f)) {
        drawRoundRect(Color(0xFF3B2A18), topLeft = Offset(-14.5f, -34f), size = Size(7.5f, 23f), cornerRadius = CornerRadius(2.5f, 2.5f))
        drawRoundRect(Color(0xFF5A4024), topLeft = Offset(-13.5f, -33f), size = Size(5.5f, 21f), cornerRadius = CornerRadius(1.8f, 1.8f))
        drawLine(Color(0xFFE8D8A8), Offset(-12.5f, -34f), Offset(-14f, -40f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawLine(Color(0xFFE8D8A8), Offset(-10.5f, -34f), Offset(-10f, -41f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawLine(c1, Offset(-8.5f, -34f), Offset(-6.5f, -39.5f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    }
    // hood over the helmet
    val hood = Path()
    hood.moveTo(-11f, -31f)
    hood.quadraticTo(-13f, -43f, -1f, -47f)
    hood.quadraticTo(12f, -45f, 11.5f, -31f)
    hood.quadraticTo(6f, -27f, 0f, -28f)
    hood.quadraticTo(-6f, -27f, -11f, -31f)
    hood.close()
    drawPath(hood, c2)
    drawPath(hood, c1.copy(alpha = 0.65f), style = Stroke(1.4f, join = StrokeJoin.Round))
    drawOval(Color(0xFF0A1D12), topLeft = Offset(-5.8f, -41.5f), size = Size(12.2f, 10.5f))
    drawCircle(c1, radius = 1.5f, center = Offset(0.8f, -37.2f))
    drawCircle(c1, radius = 1.5f, center = Offset(4.8f, -37.2f))
    drawLine(c1.copy(alpha = 0.5f), Offset(-3f, -45f), Offset(3f, -41f), strokeWidth = 1.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawFlameCrownOverlay(c1: Color, walk: Float) {
    val sway = sin(walk * 1.8f) * 1.6f
    // staff
    drawLine(Color(0xFF3A2010), Offset(19f, -2f), Offset(20f, -44f), strokeWidth = 3.2f, cap = StrokeCap.Round)
    drawLine(Color(0xFF6A4422), Offset(19.5f, -4f), Offset(20.4f, -43f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    drawCircle(c1.copy(alpha = 0.28f), radius = 9.5f, center = Offset(20f, -50f))
    drawCircle(c1, radius = 5.2f, center = Offset(20f, -50f))
    drawCircle(Color(0xFFFFF0C0), radius = 2.2f, center = Offset(19.4f, -51f))
    // flame crown
    val crown = Path()
    crown.moveTo(-8f, -43f)
    crown.quadraticTo(-7f + sway, -52f, -2f, -56f)
    crown.quadraticTo(-1f, -49f, 1f, -48f)
    crown.quadraticTo(3f + sway, -56f, 6f, -58f)
    crown.quadraticTo(6f, -50f, 8f, -43f)
    crown.close()
    drawPath(crown, c1)
    val inner = Path()
    inner.moveTo(-4f, -44f)
    inner.quadraticTo(-2f + sway * 0.5f, -50f, 0f, -52f)
    inner.quadraticTo(2f + sway * 0.5f, -49f, 4f, -44f)
    inner.close()
    drawPath(inner, Color(0xFFFFE6A8))
    drawCircle(c1.copy(alpha = 0.80f), radius = 1.8f, center = Offset(-11f, -47f + sway))
    drawCircle(c1.copy(alpha = 0.65f), radius = 1.4f, center = Offset(11f, -45f - sway))
}

private fun DrawScope.drawWindScarfOverlay(c1: Color, walk: Float, moving: Boolean) {
    val fl = sin(walk * 1.6f) * (if (moving) 4.5f else 2f)
    val scarf = Path()
    scarf.moveTo(-6f, -33f)
    scarf.quadraticTo(-17f, -35f - fl * 0.4f, -28f, -28f + fl)
    scarf.quadraticTo(-17f, -24f + fl * 0.5f, -6f, -28f)
    scarf.close()
    drawPath(scarf, c1)
    drawPath(scarf, c1.copy(alpha = 0.35f), style = Stroke(1f))
    val scarf2 = Path()
    scarf2.moveTo(-5f, -30f)
    scarf2.quadraticTo(-16f, -25f + fl * 0.6f, -25f, -17f + fl)
    scarf2.quadraticTo(-15f, -20f + fl * 0.3f, -5f, -26f)
    scarf2.close()
    drawPath(scarf2, c1.copy(alpha = 0.78f))
    drawRoundRect(c1, topLeft = Offset(-7.5f, -33.5f), size = Size(15f, 4.6f), cornerRadius = CornerRadius(2.2f, 2.2f))
}

private fun DrawScope.drawVampCollarOverlay(c1: Color, c2: Color, walk: Float, moving: Boolean) {
    val flap = sin(walk * 1.5f) * (if (moving) 3.5f else 1.5f)
    val leftCape = Path()
    leftCape.moveTo(-8f, -31f)
    leftCape.quadraticTo(-20f, -27f, -25f - flap, -5f)
    leftCape.quadraticTo(-18f, -4f, -12f, -10f)
    leftCape.lineTo(-7f, -16f)
    leftCape.close()
    drawPath(leftCape, c2)
    drawPath(leftCape, Color(0xFF12030A), style = Stroke(2.6f, join = StrokeJoin.Round))
    drawPath(leftCape, c1.copy(alpha = 0.65f), style = Stroke(1.2f, join = StrokeJoin.Round))
    val rightCape = Path()
    rightCape.moveTo(8f, -31f)
    rightCape.quadraticTo(20f, -27f, 25f + flap, -5f)
    rightCape.quadraticTo(18f, -4f, 12f, -10f)
    rightCape.lineTo(7f, -16f)
    rightCape.close()
    drawPath(rightCape, c2)
    drawPath(rightCape, Color(0xFF12030A), style = Stroke(2.6f, join = StrokeJoin.Round))
    drawPath(rightCape, c1.copy(alpha = 0.65f), style = Stroke(1.2f, join = StrokeJoin.Round))
    // high collar wings behind the head
    val lw = Path()
    lw.moveTo(-10f, -30f)
    lw.lineTo(-16f, -50f)
    lw.lineTo(-6f, -37f)
    lw.close()
    drawPath(lw, c2)
    drawPath(lw, Color(0xFF12030A), style = Stroke(2.4f, join = StrokeJoin.Round))
    drawPath(lw, c1.copy(alpha = 0.8f), style = Stroke(1.3f, join = StrokeJoin.Round))
    val rw = Path()
    rw.moveTo(10f, -30f)
    rw.lineTo(16f, -50f)
    rw.lineTo(6f, -37f)
    rw.close()
    drawPath(rw, c2)
    drawPath(rw, Color(0xFF12030A), style = Stroke(2.4f, join = StrokeJoin.Round))
    drawPath(rw, c1.copy(alpha = 0.8f), style = Stroke(1.3f, join = StrokeJoin.Round))
    drawLine(c1.copy(alpha = 0.5f), Offset(-7f, -32f), Offset(7f, -32f), strokeWidth = 1.8f, cap = StrokeCap.Round)
}
