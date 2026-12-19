package com.ace.coinrush

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import kotlin.math.sin

fun DrawScope.heroArtRanger(c1: Color, c2: Color, walk: Float) {
    val st = sin(walk) * 2.6f
    val dark = Color(0xFF08160F)
    val cloak = Path()
    cloak.moveTo(-4f, -39f)
    cloak.quadraticTo(-19f, -31f, -17f - st, -3f)
    cloak.lineTo(-4f, -10f)
    cloak.lineTo(0f, -35f)
    cloak.close()
    drawPath(cloak, dark)
    drawPath(cloak, c2)
    withTransform({ rotate(-18f, pivot = Offset(-8f, -30f)) }) {
        drawRoundRect(Color(0xFF3B2A18), topLeft = Offset(-14f, -37f), size = Size(6.5f, 19f), cornerRadius = CornerRadius(2f, 2f))
        drawLine(Color(0xFFE8D8A8), Offset(-12f, -37f), Offset(-14f, -43f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawLine(Color(0xFFE8D8A8), Offset(-10f, -37f), Offset(-10f, -44f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawLine(c1, Offset(-8.5f, -37f), Offset(-6.5f, -43f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    }
    drawRoundRect(c2, topLeft = Offset(-7f, -18f), size = Size(6.6f, 12f), cornerRadius = CornerRadius(2.5f, 2.5f))
    drawRoundRect(c2, topLeft = Offset(2f + st * 0.3f, -18f), size = Size(6.6f, 12f), cornerRadius = CornerRadius(2.5f, 2.5f))
    drawRoundRect(Color(0xFF3A2B1A), topLeft = Offset(-8.2f, -7f), size = Size(8.4f, 7f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(Color(0xFF3A2B1A), topLeft = Offset(1.5f + st * 0.3f, -7f), size = Size(8.4f, 7f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(dark, topLeft = Offset(-11.5f, -37.5f), size = Size(23f, 22f), cornerRadius = CornerRadius(6.5f, 6.5f))
    drawRoundRect(c2, topLeft = Offset(-10f, -36f), size = Size(20f, 21f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(c1.copy(alpha = 0.45f), topLeft = Offset(-7f, -33f), size = Size(14f, 9f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFF4A3418), topLeft = Offset(-10f, -21f), size = Size(20f, 3.6f))
    drawLine(c1, Offset(-6f, -35f), Offset(7f, -24f), strokeWidth = 2.6f)
    drawGlowRune("ranger", 2f, -28f, 3.4f, lerp(c1, Color.White, 0.35f))
    drawGlowRune("ranger", -11f, -32f, 2.1f, lerp(c1, Color.White, 0.35f))
    drawRoundRect(c2, topLeft = Offset(-15f, -34f), size = Size(6f, 15f), cornerRadius = CornerRadius(3f, 3f))
    drawRoundRect(c2, topLeft = Offset(9f, -34f), size = Size(6f, 14f), cornerRadius = CornerRadius(3f, 3f))
    drawCircle(Color(0xFF3A2B1A), radius = 3.4f, center = Offset(12f, -20f))
    drawCircle(dark, radius = 10.5f, center = Offset(0f, -43f))
    drawCircle(c2, radius = 9.5f, center = Offset(0f, -43f))
    val hood = Path()
    hood.moveTo(-10f, -44f)
    hood.quadraticTo(-3f, -53f, 7f, -48f)
    hood.quadraticTo(10f, -44f, 6f, -40f)
    hood.quadraticTo(0f, -42f, -4f, -38f)
    hood.quadraticTo(-9f, -40f, -10f, -44f)
    hood.close()
    drawPath(hood, c2)
    drawCircle(Color(0xFF12251B), radius = 6.4f, center = Offset(2.4f, -42f))
    drawCircle(c1, radius = 1.6f, center = Offset(4.2f, -43f))
    drawCircle(c1, radius = 1.6f, center = Offset(0.6f, -43f))
    drawArc(Color(0xFF3A2A16), -72f, 144f, false, topLeft = Offset(4f, -40f), size = Size(25f, 39f), style = Stroke(3.4f, cap = StrokeCap.Round))
    drawArc(Color(0xFF7A5A2E), -72f, 144f, false, topLeft = Offset(4f, -40f), size = Size(25f, 39f), style = Stroke(1.8f, cap = StrokeCap.Round))
    drawLine(Color(0xCCE8E2C8), Offset(16f, -36f), Offset(16f, -4f), strokeWidth = 1f)
    drawLine(Color(0xFFD9C48A), Offset(7f, -20f), Offset(27f, -20f), strokeWidth = 1.5f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(27f, -20f), Offset(23f, -22.4f), strokeWidth = 1.3f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(27f, -20f), Offset(23f, -17.6f), strokeWidth = 1.3f, cap = StrokeCap.Round)
}

fun DrawScope.heroArtFlame(c1: Color, c2: Color, walk: Float) {
    val sway = sin(walk) * 2.4f
    val dark = Color(0xFF1A0703)
    val robe = Path()
    robe.moveTo(-8f, -34f)
    robe.lineTo(8f, -34f)
    robe.lineTo(13.5f + sway * 0.5f, -2f)
    robe.quadraticTo(0f, 2.5f, -13.5f + sway * 0.5f, -2f)
    robe.close()
    drawPath(robe, dark)
    drawPath(robe, c2)
    val inner = Path()
    inner.moveTo(-3.5f, -31f)
    inner.lineTo(5f, -31f)
    inner.lineTo(8.5f, -4f)
    inner.lineTo(-5.5f, -4f)
    inner.close()
    drawPath(inner, c1.copy(alpha = 0.35f))
    drawPath(robe, c1.copy(alpha = 0.85f), style = Stroke(1.6f))
    drawRoundRect(c2, topLeft = Offset(-11f, -35f), size = Size(22f, 20f), cornerRadius = CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFFFFD27A), topLeft = Offset(-11f, -22f), size = Size(22f, 3.4f))
    drawRoundRect(Color(0xFFFFD27A).copy(alpha = 0.7f), topLeft = Offset(-11f, -13f), size = Size(22f, 1.6f))
    drawRoundRect(dark, topLeft = Offset(-18f, -34f), size = Size(9f, 16f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(dark, topLeft = Offset(9f, -34f), size = Size(9f, 16f), cornerRadius = CornerRadius(4f, 4f))
    drawRoundRect(c2, topLeft = Offset(-17f, -33f), size = Size(7.5f, 14.5f), cornerRadius = CornerRadius(3.5f, 3.5f))
    drawRoundRect(c2, topLeft = Offset(9.5f, -33f), size = Size(7.5f, 14.5f), cornerRadius = CornerRadius(3.5f, 3.5f))
    drawRoundRect(c1.copy(alpha = 0.55f), topLeft = Offset(11f, -30f), size = Size(5f, 8f), cornerRadius = CornerRadius(2f, 2f))
    drawGlowRune("flame", 0f, -29f, 3.4f, Color(0xFFFFD27A))
    drawGlowRune("flame", 13f, -26.5f, 2.1f, Color(0xFFFFD27A))
    drawCircle(dark, radius = 10.6f, center = Offset(0f, -42f))
    drawCircle(c2, radius = 9.5f, center = Offset(0f, -42f))
    val cowl = Path()
    cowl.moveTo(-9f, -43f)
    cowl.quadraticTo(-2f, -53f, 8f, -46f)
    cowl.quadraticTo(6f, -40f, -2f, -38f)
    cowl.quadraticTo(-7f, -39f, -9f, -43f)
    cowl.close()
    drawPath(cowl, c2)
    drawCircle(Color(0xFF2A0E05), radius = 5.8f, center = Offset(2.2f, -41.5f))
    drawCircle(c1, radius = 1.8f, center = Offset(4.2f, -42f))
    drawCircle(c1, radius = 1.8f, center = Offset(0.6f, -42f))
    val f1 = Path()
    f1.moveTo(-5f, -49f)
    f1.quadraticTo(-2.5f + sway * 0.4f, -59f, 1f, -52.5f)
    f1.quadraticTo(3f + sway * 0.5f, -61f, 6.5f, -49f)
    f1.close()
    drawPath(f1, c1)
    val f2 = Path()
    f2.moveTo(-1.5f, -50f)
    f2.quadraticTo(0.5f + sway * 0.3f, -57f, 3f, -51.5f)
    f2.close()
    drawPath(f2, Color(0xFFFFE6A8))
    drawCircle(c1.copy(alpha = 0.85f), radius = 1.8f, center = Offset(-14f, -47f + sway))
    drawCircle(c1.copy(alpha = 0.65f), radius = 1.4f, center = Offset(15f, -39f - sway))
    drawCircle(c1.copy(alpha = 0.55f), radius = 1.2f, center = Offset(-10f, -56f - sway * 0.5f))
    val stX = 15.5f
    drawLine(Color(0xFF3A2010), Offset(stX, -3f), Offset(stX + 1f, -50f), strokeWidth = 3.6f, cap = StrokeCap.Round)
    drawLine(Color(0xFF4A2A14), Offset(stX, -3f), Offset(stX + 1f, -50f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawLine(Color(0xFF8A5A2A), Offset(stX - 0.9f, -6f), Offset(stX + 0.1f, -49f), strokeWidth = 1f, cap = StrokeCap.Round)
    drawCircle(c1.copy(alpha = 0.32f), radius = 9f, center = Offset(stX + 1.4f, -54f + sway * 0.4f))
    drawCircle(c1, radius = 5f, center = Offset(stX + 1.4f, -54f + sway * 0.4f))
    drawCircle(Color(0xFFFFF0C0), radius = 2.4f, center = Offset(stX + 1f, -54.6f + sway * 0.4f))
}
