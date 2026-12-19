package com.ace.coinrush

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

// A 5x7 block font drawn straight into the canvas, so every game word is made of the
// same square pixels as the art. Text is uppercased: the game speaks in caps.
private val GLYPHS: Map<Char, String> = mapOf(
    'A' to "01110 10001 10001 11111 10001 10001 10001",
    'B' to "11110 10001 10001 11110 10001 10001 11110",
    'C' to "01110 10001 10000 10000 10000 10001 01110",
    'D' to "11110 10001 10001 10001 10001 10001 11110",
    'E' to "11111 10000 10000 11110 10000 10000 11111",
    'F' to "11111 10000 10000 11110 10000 10000 10000",
    'G' to "01110 10001 10000 10111 10001 10001 01111",
    'H' to "10001 10001 10001 11111 10001 10001 10001",
    'I' to "11111 00100 00100 00100 00100 00100 11111",
    'J' to "00111 00010 00010 00010 00010 10010 01100",
    'K' to "10001 10010 10100 11000 10100 10010 10001",
    'L' to "10000 10000 10000 10000 10000 10000 11111",
    'M' to "10001 11011 10101 10101 10001 10001 10001",
    'N' to "10001 11001 10101 10011 10001 10001 10001",
    'O' to "01110 10001 10001 10001 10001 10001 01110",
    'P' to "11110 10001 10001 11110 10000 10000 10000",
    'Q' to "01110 10001 10001 10001 10101 10010 01101",
    'R' to "11110 10001 10001 11110 10100 10010 10001",
    'S' to "01111 10000 10000 01110 00001 00001 11110",
    'T' to "11111 00100 00100 00100 00100 00100 00100",
    'U' to "10001 10001 10001 10001 10001 10001 01110",
    'V' to "10001 10001 10001 10001 10001 01010 00100",
    'W' to "10001 10001 10001 10101 10101 11011 10001",
    'X' to "10001 10001 01010 00100 01010 10001 10001",
    'Y' to "10001 10001 01010 00100 00100 00100 00100",
    'Z' to "11111 00001 00010 00100 01000 10000 11111",
    '0' to "01110 10001 10011 10101 11001 10001 01110",
    '1' to "00100 01100 00100 00100 00100 00100 01110",
    '2' to "01110 10001 00001 00010 00100 01000 11111",
    '3' to "11110 00001 00001 01110 00001 00001 11110",
    '4' to "00010 00110 01010 10010 11111 00010 00010",
    '5' to "11111 10000 11110 00001 00001 10001 01110",
    '6' to "00110 01000 10000 11110 10001 10001 01110",
    '7' to "11111 00001 00010 00100 01000 01000 01000",
    '8' to "01110 10001 10001 01110 10001 10001 01110",
    '9' to "01110 10001 10001 01111 00001 00010 01100",
    ' ' to "00000 00000 00000 00000 00000 00000 00000",
    '.' to "00000 00000 00000 00000 00000 01100 01100",
    ',' to "00000 00000 00000 00000 01100 01100 00100",
    ':' to "00000 01100 01100 00000 01100 01100 00000",
    ';' to "00000 01100 01100 00000 01100 00100 01000",
    '!' to "00100 00100 00100 00100 00100 00000 00100",
    '?' to "01110 10001 00001 00110 00100 00000 00100",
    '\'' to "00100 00100 00000 00000 00000 00000 00000",
    '"' to "01010 01010 00000 00000 00000 00000 00000",
    '-' to "00000 00000 00000 11111 00000 00000 00000",
    '+' to "00000 00100 00100 11111 00100 00100 00000",
    '/' to "00001 00010 00010 00100 01000 01000 10000",
    '%' to "11001 11010 00010 00100 01000 01011 10011",
    '(' to "00010 00100 01000 01000 01000 00100 00010",
    ')' to "01000 00100 00010 00010 00010 00100 01000",
    '[' to "01110 01000 01000 01000 01000 01000 01110",
    ']' to "01110 00010 00010 00010 00010 00010 01110",
    '<' to "00010 00100 01000 10000 01000 00100 00010",
    '>' to "01000 00100 00010 00001 00010 00100 01000",
    '=' to "00000 00000 11111 00000 11111 00000 00000",
    '*' to "00000 10101 01110 11111 01110 10101 00000",
    '#' to "01010 11111 01010 01010 11111 01010 00000",
    '&' to "01100 10010 10100 01000 10101 10010 01101",
    '_' to "00000 00000 00000 00000 00000 00000 11111",
    '·' to "00000 00000 00000 01100 01100 00000 00000",
    '—' to "00000 00000 00000 11111 00000 00000 00000"
)

private val EMPTY = "00000 00000 00000 00000 00000 00000 00000"
private val parsed = HashMap<Char, IntArray>()

private fun rowsOf(c: Char): IntArray {
    parsed[c]?.let { return it }
    val src = GLYPHS[c] ?: EMPTY
    val parts = src.split(' ')
    val out = IntArray(parts.size)
    for (i in parts.indices) {
        var v = 0
        val s = parts[i]
        var k = 0
        while (k < 5) {
            if (k < s.length && s[k] == '1') v = v or (1 shl (4 - k))
            k++
        }
        out[i] = v
    }
    parsed[c] = out
    return out
}

const val PX_GLYPH_W = 6f
const val PX_GLYPH_H = 8f

fun pixelTextWidth(text: String, size: Float): Float {
    if (text.isEmpty()) return 0f
    val px = (size / PX_GLYPH_H).coerceAtLeast(1f)
    return text.length * PX_GLYPH_W * px - px
}

// align: 0 left, 1 centre, 2 right. y is the baseline, like the painted text it replaces.
fun DrawScope.pixelText(text: String, x: Float, y: Float, size: Float, color: Color, align: Int = 0, bold: Boolean = false) {
    if (text.isEmpty()) return
    val s = (size / PX_GLYPH_H).coerceAtLeast(1f)
    val gw = pixelTextWidth(text, size)
    var startX = when (align) {
        1 -> x - gw * 0.5f
        2 -> x - gw
        else -> x
    }
    if (startX < 0f) startX = 0f
    val top = y - 7f * s
    var cx = startX
    for (ch in text) {
        val key = if (ch in 'a'..'z') ch - 32 else ch
        val r = rowsOf(if (key in GLYPHS) key else ch)
        for (ry in r.indices) {
            val bits = r[ry]
            if (bits == 0) continue
            var runStart = -1
            var k = 0
            while (k <= 5) {
                val on = k < 5 && (bits and (1 shl (4 - k))) != 0
                if (on && runStart < 0) runStart = k
                if (!on && runStart >= 0) {
                    drawRect(color, Offset(cx + runStart * s, top + ry * s), Size((k - runStart) * s, s))
                    if (bold) drawRect(color, Offset(cx + runStart * s + s, top + ry * s), Size((k - runStart) * s, s))
                    runStart = -1
                }
                k++
            }
        }
        cx += PX_GLYPH_W * s
    }
}
