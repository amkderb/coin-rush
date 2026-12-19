package com.ace.coinrush

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.floor
import kotlin.math.sin

// 2.3: real pixel art for the five world bosses and the First Hunter. Each one is its
// own 16-wide sprite grid (body, crown, core, limbs), drawn in the enemy's palette with
// a breathing bob, a mirrored facing, a hit flash and an orbiting element glyph ring.
private fun mixc(a: Color, b: Color, t: Float): Color = Color(
    a.red + (b.red - a.red) * t,
    a.green + (b.green - a.green) * t,
    a.blue + (b.blue - a.blue) * t,
    1f
)

fun bossArtKey(k: EnemyKind): String = when (k) {
    EnemyKind.COLOSSUS -> "COLOSSUS"
    EnemyKind.DROWNED_OVERLORD -> "DROWNED_OVERLORD"
    EnemyKind.MAGMA_TYRANT -> "MAGMA_TYRANT"
    EnemyKind.WINTER_SOVEREIGN -> "WINTER_SOVEREIGN"
    EnemyKind.SHADOW_WARLORD -> "SHADOW_WARLORD"
    EnemyKind.FINAL -> "FINAL"
    else -> ""
}

private object BossGrids {
    private val COLOSSUS = listOf(
        "....C..CC..C....",
        "...CCCCCCCCCC...",
        "..DBBBBBBBBBBD..",
        "..DBEBBBBBBEBD..",
        "..DBBBBBBBBBBD..",
        ".DDBBBBBBBBBBDD.",
        "DDBBBBBBBBBBBBDD",
        "DBBLBBBBBBBBLBBD",
        "DBBBBBGGGGBBBBBD",
        "DBBBBBGHGGBBBBBD",
        ".DBBBBBBBBBBBBD.",
        ".DBBBBBBBBBBBBD.",
        "..DBBBBDDBBBBBD.",
        "..DBBBD..DBBBD..",
        "..DBBD....DBBD..",
        "..DDDD....DDDD.."
    )
    private val DROWNED_OVERLORD = listOf(
        "....L..LL..L....",
        "...LLLLLLLLLL...",
        "..AABBBBBBBBAA..",
        "..ABBEBBBBEBA...",
        "..ABBBBBBBBBBA..",
        "...ABBBBBBBBA...",
        "..AABBBBBBBBAA..",
        ".AABBBBBBBBBBAA.",
        "ABBABBBLLBBBABBA",
        "ABBABBBBBBBBABBA",
        ".ABBBBBBBBBBBBA.",
        ".ABBBBBBBBBBBBA.",
        "..AABBBBBBBBAA..",
        ".AA.BBBBBBBB.AA.",
        "AAA.AA.AA.AA.AAA",
        "AA..AA..AA..AAA."
    )
    private val MAGMA_TYRANT = listOf(
        "..C...CC...C....",
        ".CCC.CCCC.CCC...",
        ".CCCCCCCCCCCC...",
        "..DBBBBBBBBBD...",
        "..DBEBBBBBEBD...",
        "..DBBBBBBBBBD...",
        ".DDBBBGGGBBBBD..",
        "DDBBBBGLGBBBBBDD",
        "DBBBBBGGGBBBBBDD",
        "DBBBBBBBBBBBBBBD",
        ".DBBBDDBBDDBBBD.",
        "..DBBDGLGLDBBD..",
        "..DBBDGLGLDBBD..",
        "..DBBBDDDDBBBD..",
        "..DBBD...DBBD...",
        "..DDDD...DDDD..."
    )
    private val WINTER_SOVEREIGN = listOf(
        ".....C.CC.C.....",
        "....CCCCCCCC....",
        "....LBBBBBBL....",
        "....LBEBBEBL....",
        "....LBBBBBBL....",
        ".....BBBBBB.....",
        "....AABBBBAA....",
        "...AABBBBBBAA...",
        "..AAABBBBBBAAA..",
        "..AABBBBBBBBAA..",
        "..AABBBBBBBBAA..",
        ".AAABBBBBBBBAAA.",
        ".AAABBBBBBBBAAA.",
        "..AABBBBBBBBAA..",
        "..AABAA..AABAA..",
        "..AA.A....A.AA.."
    )
    private val SHADOW_WARLORD = listOf(
        "..L...CC...L....",
        ".LLL.CCCC.LLL...",
        "..LLCCCCCCLL....",
        "...DBBBBBBD.....",
        "...DBEBBEBD.....",
        "...DBBBBBBD.....",
        "..DDBBBBBBDD....",
        ".DBBLBBBBLBBD...",
        "DBBBBBLLBBBBBD..",
        "DBBBBBBBBBBBBD..",
        ".DBBBDDDDDBBBD..",
        "..DBBDLLLDBBD...",
        "..DBBD...DBBD...",
        "..DBBD...DBBD...",
        "..DDDD...DDDD...",
        "..DDD.....DDD..."
    )
    private val FINAL = listOf(
        "..C.C.CC.C.C....",
        "..CCCCCCCCCC....",
        ".LDBBBBBBBBDL...",
        "LLDBEBBBBEBDBLL.",
        "LLDBBBBBBBBDBLL.",
        ".LDBBBLLBBBDL...",
        "LLDBBBLLBBBDLL..",
        "LLDBBBGGGBBDBLL.",
        "LLDBBGGGGBBDBLL.",
        ".LDBBGGGGBBDL...",
        "LLDBBBGGGBBDBLL.",
        "LLDBBBBBBBBBDLL.",
        ".LDBBBDDBBBBDL..",
        "..DBBBD..DBBBD..",
        "..DBBD....DBBD..",
        "..DDDD....DDDD.."
    )

    fun of(key: String): List<String>? = when (key) {
        "COLOSSUS" -> COLOSSUS
        "DROWNED_OVERLORD" -> DROWNED_OVERLORD
        "MAGMA_TYRANT" -> MAGMA_TYRANT
        "WINTER_SOVEREIGN" -> WINTER_SOVEREIGN
        "SHADOW_WARLORD" -> SHADOW_WARLORD
        "FINAL" -> FINAL
        else -> null
    }
}

// Returns true when the boss was drawn from its own pixel sprite.
fun DrawScope.drawBossPixel(eng: GameEngine, en: Enemy): Boolean {
    val key = bossArtKey(en.kind)
    if (key.isEmpty()) return false
    val rows = BossGrids.of(key) ?: return false
    val k = en.kind
    val t = eng.time + en.index * 0.7f
    val flash = en.flash > 0f
    val body = c(k.body)
    val acc = c(k.accent)
    val eye = c(k.eye)
    val pal: Map<Char, Color> = mapOf(
        'B' to body,
        'A' to acc,
        'L' to mixc(acc, Color.White, 0.55f),
        'D' to mixc(body, Color.Black, 0.5f),
        'E' to eye,
        'W' to Color(0xFFFFF6E0),
        'C' to Color(0xFFFFE08A),
        'G' to (if (en.enraged) Color(0xFFFF5C7A) else mixc(acc, Color.White, 0.35f)),
        'H' to Color(0xFFFFF6D8),
        'X' to Color(0xFF07090C)
    )
    val cols = 16
    val breath = floor(sin(t * 2.6f) * 2f)
    val hover = if (key == "FINAL") floor(sin(t * 2.1f) * 5f) else 0f
    val cw = (k.w * 1.34f) / cols
    val ch = (k.h * 1.18f) / rows.size.toFloat()
    val totalW = cols * cw
    val left = en.x - totalW * 0.5f
    val top = en.y - rows.size * ch + hover + breath
    val flip = en.dir < 0
    pxShadow(en.x, en.y - 1f, totalW * 0.72f, 0.4f)
    if (en.enraged) {
        val p = 0.35f + 0.25f * sin(t * 9f)
        pxRect(Color(0xFFFF5C7A).copy(alpha = 0.20f + 0.10f * p), Offset(floor(left) - 6f, floor(top) - 6f), Size(totalW + 12f, rows.size * ch + 10f))
    }
    for (r in rows.indices) {
        val line = rows[r]
        var kx = 0
        while (kx < cols) {
            val chr = line[kx]
            if (chr == '.') {
                kx++
                continue
            }
            var e = kx + 1
            while (e < cols && line[e] == chr) e++
            val col = pal[chr] ?: Color.Transparent
            val drawCol = if (flash) Color.White else col
            val x0 = if (flip) left + (cols - e) * cw else left + kx * cw
            drawRect(drawCol, Offset(floor(x0), floor(top + r * ch)), Size((e - kx) * cw, ch + 0.5f))
            kx = e
        }
    }
    // eye glow pulse over the grid's eye blocks
    if (!flash) {
        val pulse = 0.35f + 0.35f * sin(t * 5f)
        for (r in rows.indices) {
            val line = rows[r]
            for (kx in 0 until cols) {
                if (line[kx] != 'E') continue
                val x0 = if (flip) left + (cols - kx - 1) * cw else left + kx * cw
                pxRect(eye.copy(alpha = pulse), Offset(floor(x0), floor(top + r * ch)), Size(cw, ch))
            }
        }
    }
    drawBossOrbit(k.elem, en.x, en.y - k.h * 0.52f, maxOf(k.w, k.h) * 0.66f, t, en.enraged)
    return true
}

// Orbiting element glyphs and a few projectiles drifting out from the body.
private fun DrawScope.drawBossOrbit(elem: Elem, cx: Float, cy: Float, r: Float, t: Float, enraged: Boolean) {
    if (elem == Elem.NONE) {
        // The First Hunter wears all five: ring every colour around him.
        if (enraged) drawBossOrbit(Elem.FIRE, cx, cy, r * 0.9f, t, true)
        drawBossOrbit(Elem.LIGHTNING, cx, cy, r * 0.76f, -t * 0.9f, enraged)
        drawBossOrbit(Elem.GROUND, cx, cy, r * 0.88f, t * 0.8f, enraged)
        return
    }
    val col = c(elem.tint)
    val n = 7
    var i = 0
    while (i < n) {
        val a = t * (0.7f + elem.ordinal * 0.08f) + i * (6.283f / n)
        val px = cx + kotlin.math.cos(a) * r
        val py = cy + kotlin.math.sin(a) * r * 0.55f
        when (elem) {
            Elem.WATER -> {
                pxRect(col.copy(alpha = 0.6f), Offset(floor(px) - 4f, floor(py) - 3f), Size(8f, 6f))
                pxRect(Color.White.copy(alpha = 0.55f), Offset(floor(px) - 1f, floor(py) - 5f), Size(2f, 4f))
            }
            Elem.FIRE -> {
                pxRect(col.copy(alpha = 0.8f), Offset(floor(px) - 3f, floor(py) - 6f), Size(6f, 8f))
                pxRect(Color(0xFFFFE08A), Offset(floor(px) - 1f, floor(py) - 3f), Size(3f, 4f))
            }
            Elem.NATURE -> {
                pxRect(col.copy(alpha = 0.75f), Offset(floor(px) - 4f, floor(py) - 3f), Size(8f, 5f))
                pxRect(Color(0xFFC8FF9B).copy(alpha = 0.55f), Offset(floor(px), floor(py) - 2f), Size(6f, 2f))
            }
            Elem.LIGHTNING -> {
                pxRect(col.copy(alpha = 0.9f), Offset(floor(px) - 2f, floor(py) - 7f), Size(4f, 5f))
                pxRect(col.copy(alpha = 0.9f), Offset(floor(px) - 4f, floor(py) - 2f), Size(4f, 4f))
                pxRect(Color.White.copy(alpha = 0.65f), Offset(floor(px) - 1f, floor(py) - 5f), Size(2f, 3f))
            }
            Elem.GROUND -> {
                pxRect(col.copy(alpha = 0.7f), Offset(floor(px) - 4f, floor(py) - 4f), Size(8f, 8f))
                pxRect(Color(0xFF6E5536).copy(alpha = 0.65f), Offset(floor(px) - 2f, floor(py) + 1f), Size(4f, 3f))
            }
            else -> {
            }
        }
        i++
    }
}
