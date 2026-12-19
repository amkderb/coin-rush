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

// Each hero owns a distinct glowing rune glyph, engraved on armour and blade for later story meaning.
fun DrawScope.drawGlowRune(kind: String, x: Float, y: Float, size: Float, col: Color) {
    val glowCol = col.copy(alpha = 0.35f)
    val mainCol = col
    when (kind) {
        "shadow" -> { // Eclipse Mark: crescent ring with a single stare
            drawCircle(glowCol, radius = size * 0.85f, center = Offset(x, y), style = Stroke(size * 0.42f))
            drawArc(glowCol, 40f, 280f, false, topLeft = Offset(x - size, y - size), size = Size(size * 2f, size * 2f), style = Stroke(size * 0.42f, cap = StrokeCap.Round))
            drawArc(mainCol, 60f, 240f, false, topLeft = Offset(x - size, y - size), size = Size(size * 2f, size * 2f), style = Stroke(size * 0.20f, cap = StrokeCap.Round))
            drawLine(mainCol, Offset(x - size * 0.5f, y), Offset(x + size * 0.5f, y), strokeWidth = size * 0.18f, cap = StrokeCap.Round)
            drawCircle(mainCol, radius = size * 0.17f, center = Offset(x + size * 0.25f, y))
        }
        "slime" -> { // Gelwell Sigil: droplet ring with two rising beads
            drawCircle(glowCol, radius = size * 0.55f, center = Offset(x, y + size * 0.1f), style = Stroke(size * 0.38f))
            drawCircle(mainCol, radius = size * 0.55f, center = Offset(x, y + size * 0.1f), style = Stroke(size * 0.18f))
            drawCircle(mainCol, radius = size * 0.18f, center = Offset(x - size * 0.75f, y - size * 0.55f))
            drawCircle(mainCol, radius = size * 0.14f, center = Offset(x + size * 0.72f, y - size * 0.62f))
            drawLine(mainCol, Offset(x, y - size * 0.2f), Offset(x, y - size * 0.95f), strokeWidth = size * 0.16f, cap = StrokeCap.Round)
        }
        "stone" -> { // Bulwark Rune: squared spiral of the guardian
            val p = Path()
            p.moveTo(x - size * 0.8f, y + size * 0.7f)
            p.lineTo(x - size * 0.8f, y - size * 0.8f)
            p.lineTo(x + size * 0.8f, y - size * 0.8f)
            p.lineTo(x + size * 0.8f, y + size * 0.35f)
            p.lineTo(x - size * 0.35f, y + size * 0.35f)
            p.lineTo(x - size * 0.35f, y - size * 0.3f)
            drawPath(p, glowCol, style = Stroke(size * 0.55f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(p, mainCol, style = Stroke(size * 0.22f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        "ranger" -> { // Longshot Glyph: leaf with an arrow spine
            val p = Path()
            p.moveTo(x, y - size)
            p.quadraticTo(x + size * 0.85f, y - size * 0.1f, x, y + size)
            p.quadraticTo(x - size * 0.85f, y - size * 0.1f, x, y - size)
            p.close()
            drawPath(p, glowCol, style = Stroke(size * 0.45f))
            drawPath(p, mainCol, style = Stroke(size * 0.18f))
            drawLine(mainCol, Offset(x, y - size * 0.55f), Offset(x, y + size * 0.6f), strokeWidth = size * 0.16f, cap = StrokeCap.Round)
            drawLine(mainCol, Offset(x, y + size * 0.2f), Offset(x - size * 0.28f, y - size * 0.12f), strokeWidth = size * 0.14f, cap = StrokeCap.Round)
        }
        "flame" -> { // Ember Sigil: curled flame tongue
            val p = Path()
            p.moveTo(x, y + size * 0.85f)
            p.quadraticTo(x - size * 0.9f, y + size * 0.15f, x - size * 0.15f, y - size * 0.9f)
            p.quadraticTo(x - size * 0.05f, y - size * 0.2f, x + size * 0.35f, y - size * 0.4f)
            p.quadraticTo(x + size * 0.5f, y + size * 0.35f, x, y + size * 0.85f)
            p.close()
            drawPath(p, glowCol, style = Stroke(size * 0.45f))
            drawPath(p, mainCol, style = Stroke(size * 0.18f))
            drawLine(mainCol, Offset(x, y + size * 0.55f), Offset(x, y - size * 0.15f), strokeWidth = size * 0.16f, cap = StrokeCap.Round)
        }
        "wind" -> { // Gale Mark: twin swirls in a circle
            drawArc(glowCol, -20f, 250f, false, topLeft = Offset(x - size, y - size), size = Size(size * 1.8f, size * 1.8f), style = Stroke(size * 0.4f, cap = StrokeCap.Round))
            drawArc(mainCol, 0f, 220f, false, topLeft = Offset(x - size, y - size), size = Size(size * 1.8f, size * 1.8f), style = Stroke(size * 0.17f, cap = StrokeCap.Round))
            drawArc(mainCol, 120f, 150f, false, topLeft = Offset(x - size * 0.55f, y - size * 0.55f), size = Size(size * 1.1f, size * 1.1f), style = Stroke(size * 0.15f, cap = StrokeCap.Round))
            drawCircle(mainCol, radius = size * 0.16f, center = Offset(x + size * 0.15f, y + size * 0.1f))
        }
        else -> { // Crimson Crest: crowned bat-wing fang
            val p = Path()
            p.moveTo(x - size * 0.85f, y + size * 0.55f)
            p.lineTo(x - size * 0.85f, y - size * 0.75f)
            p.lineTo(x - size * 0.35f, y - size * 0.15f)
            p.lineTo(x, y - size * 0.95f)
            p.lineTo(x + size * 0.35f, y - size * 0.15f)
            p.lineTo(x + size * 0.85f, y - size * 0.75f)
            p.lineTo(x + size * 0.85f, y + size * 0.55f)
            p.lineTo(x, y + size * 0.9f)
            p.close()
            drawPath(p, glowCol, style = Stroke(size * 0.45f, join = StrokeJoin.Round))
            drawPath(p, mainCol, style = Stroke(size * 0.18f, join = StrokeJoin.Round))
            drawCircle(mainCol, radius = size * 0.2f, center = Offset(x, y + size * 0.15f))
        }
    }
}
