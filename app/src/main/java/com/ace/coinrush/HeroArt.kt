package com.ace.coinrush

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.abs
import kotlin.math.sin

// 2.3: seven distinct pixel silhouettes, one per hero class, drawn on the same 2px
// block grid as everything else. Walk, jump and attack change the pose block by block.
// Origin is the feet centre; y goes up in negative blocks (about 23 blocks tall).
fun DrawScope.drawHeroPixel(
    ch: CharSpec,
    walk: Float,
    onGround: Boolean,
    flash: Float,
    attack: Boolean,
    swing: Float,
    vy: Float,
    moving: Boolean
) {
    val u = 2f
    val c1 = if (flash > 0f) Color.White else c(ch.c1)
    val c2 = if (flash > 0f) Color.White else c(ch.c2)
    val skin = if (flash > 0f) Color.White else Color(0xFFE8C9A0)
    val dark = if (flash > 0f) Color.White else Color(0xFF0A0F14)
    val shine = if (flash > 0f) Color.White else Color(0xFFF2FBFA)
    val wood = if (flash > 0f) Color.White else Color(0xFF8A5A2B)

    fun b(x: Number, y: Number, w: Number, h: Number, col: Color) {
        drawRect(col, Offset(x.toFloat() * u, y.toFloat() * u), Size(w.toFloat() * u, h.toFloat() * u))
    }

    val phase = if (moving && onGround) sin(walk) else 0f
    val step = if (phase > 0.35f) 1 else if (phase < -0.35f) -1 else 0
    val bobY = if (moving && onGround && step != 0) -1f else 0f
    val jumping = !onGround
    val rising = jumping && vy < 0f

    when (ch.id) {
        "slime" -> {
            // Gel Vanguard: a big wobbling blob with a bright core and a small crest.
            val sq = if (jumping) 1f else if (step != 0) 1.5f else 0f
            b(-3, -8 - sq, 6, 2 + sq, c1)
            b(-5, -12 - sq, 10, 4 + sq, c1)
            b(-4, -16 - sq, 8, 4, c1)
            b(-3, -19 - sq, 6, 3, c1)
            b(-1, -21 - sq, 2, 2, c1)
            b(-3, -13 - sq, 5, 3, c2)
            b(-3, -17 - sq, 2, 1, shine)
            b(-2, -12 - sq, 1, 2, dark)
            b(2, -12 - sq, 1, 2, dark)
            b(1, -15 - sq, 1, 1, c2)
            if (attack) {
                b(5, -14 - sq, 2, 2, c1)
                b(7, -13 - sq, 1, 1, c1)
                b(4, -11 - sq, 2, 1, c2)
            }
        }
        "shadow" -> {
            // Shadow Swordsman: wide hat, long flaring coat, tall dark boots.
            val ty = bobY
            b(-5, -23 + ty, 10, 1, c2)
            b(-3, -26 + ty, 6, 3, c2)
            b(-3, -24 + ty, 6, 1, c1)
            b(-2, -22 + ty, 4, 3, skin)
            b(0, -21 + ty, 1, 1, dark)
            b(-3, -19 + ty, 6, 1, c1)
            b(-3, -18 + ty, 6, 7, c2)
            b(0, -18 + ty, 2, 6, c1)
            b(1, -16 + ty, 1, 1, shine)
            b(-3, -12 + ty, 6, 1, c1)
            // coat tails swing with the stride
            b(-4 - step, -11 + ty, 3, 7, c2)
            b(1 - step, -11 + ty, 3, 7, c2)
            b(-4 - step, -5 + ty, 3, 1, c1)
            b(1 - step, -5 + ty, 3, 1, c1)
            // legs and boots
            b(-2 + step, -5 + ty, 2, 5, dark)
            b(0 - step, -5 + ty, 2, 5, dark)
            b(-2 + step, -1, 2, 1, c1)
            b(0 - step, -1, 2, 1, c1)
            // arms
            b(-4, -17 + ty, 1, 4, c2)
            if (attack) {
                b(3, -17 + ty, 2, 1, c2)
                b(5, -17 + ty, 1, 1, skin)
            } else {
                b(3, -17 + ty, 1, 4, c2)
                b(3, -13 + ty, 1, 1, skin)
            }
            if (jumping) {
                b(-3, -18 + ty, 1, 1, c2)
                b(3, -18 + ty, 1, 1, c2)
            }
        }
        "stone" -> {
            // Stone Guardian: slab torso, huge shoulder blocks, short heavy legs.
            val ty = bobY
            b(-2, -20 + ty, 4, 3, c1)
            b(-1, -19 + ty, 3, 1, c2)
            b(0, -19 + ty, 1, 1, shine)
            b(-6, -18 + ty, 4, 3, c2)
            b(2, -18 + ty, 4, 3, c2)
            b(-6, -18 + ty, 4, 1, c1)
            b(2, -18 + ty, 4, 1, c1)
            b(-3, -17 + ty, 6, 8, c1)
            b(-3, -17 + ty, 1, 8, c2)
            b(-1, -15 + ty, 1, 3, c2)
            b(1, -12 + ty, 2, 1, c2)
            b(0, -14 + ty, 1, 1, shine)
            b(-6, -15 + ty, 2, 5, c2)
            if (attack) {
                b(3, -17 + ty, 4, 2, c2)
                b(7, -17 + ty, 2, 2, c1)
            } else {
                b(3, -15 + ty, 2, 5, c2)
                b(3, -10 + ty, 2, 1, c1)
            }
            b(-3 + step, -9 + ty, 3, 9, c2)
            b(0 - step, -9 + ty, 3, 9, c2)
            b(-4 + step, -2, 4, 2, c1)
            b(0 - step, -2, 4, 2, c1)
        }
        "ranger" -> {
            // Ranger: pointed hood, quiver, cloak edge and a bow held forward.
            val ty = bobY
            b(-3, -22 + ty, 5, 2, c2)
            b(-4, -21 + ty, 3, 2, c2)
            b(-1, -20 + ty, 3, 2, skin)
            b(0, -19 + ty, 1, 1, dark)
            b(-5, -19 + ty, 1, 4, c2)
            b(-5, -21 + ty, 1, 2, c1)
            b(-4, -19 + ty, 1, 5, c1)
            b(-2, -18 + ty, 4, 6, c1)
            b(-2, -18 + ty, 1, 5, c2)
            b(-2, -13 + ty, 4, 1, c2)
            b(-3, -17 + ty, 1, 4, c1)
            b(-2 + step, -7 + ty, 2, 7, c2)
            b(0 - step, -7 + ty, 2, 7, c2)
            b(-2 + step, -1, 2, 1, dark)
            b(0 - step, -1, 2, 1, dark)
            if (attack) {
                b(2, -17 + ty, 2, 1, c1)
                b(4, -20 + ty, 1, 6, c1)
                b(5, -18 + ty, 1, 2, c1)
                b(4, -22 + ty, 1, 2, shine)
            } else {
                b(2, -17 + ty, 1, 4, c1)
                b(3, -19 + ty, 1, 5, c1)
                b(3, -22 + ty, 1, 3, shine)
            }
        }
        "flame" -> {
            // Flame Mage: flame-crested hood, widening robe, staff with a live orb.
            val ty = bobY
            b(-1, -27 + ty, 2, 2, c1)
            b(-2, -25 + ty, 4, 2, c1)
            b(-3, -23 + ty, 6, 2, c2)
            b(-2, -21 + ty, 4, 2, c2)
            b(-1, -20 + ty, 3, 2, skin)
            b(0, -19 + ty, 1, 1, dark)
            b(-2, -18 + ty, 4, 4, c2)
            b(-3, -14 + ty, 6, 5, c2)
            b(-4, -9 + ty, 8, 4, c2)
            b(-4, -5 + ty, 8, 1, c1)
            b(0, -18 + ty, 1, 8, c1)
            b(-3, -14 + ty, 6, 1, c1)
            b(-5 + step, -3, 2, 2, c2)
            b(3 - step, -3, 2, 2, c2)
            b(2, -17 + ty, 2, 1, c2)
            val sx = if (attack) 5f else 4f
            b(sx, -24 + ty, 1, 24, wood)
            b(sx - 1, -28 + ty, 3, 3, c1)
            b(sx, -27 + ty, 1, 1, shine)
            if (jumping) {
                b(-5, -16 + ty, 1, 2, c2)
            }
        }
        "wind" -> {
            // Wind Blade: trailing scarf, twin short blades, light runner frame.
            val ty = bobY
            b(-2, -22 + ty, 4, 2, c2)
            b(-2, -20 + ty, 4, 3, skin)
            b(0, -19 + ty, 1, 1, dark)
            b(-4, -18 + ty, 4, 1, c1)
            b(-7 - step, -19 + ty, 3, 1, c1)
            b(-8 - step, -17 + ty, 2, 1, c1)
            b(-2, -17 + ty, 4, 6, c1)
            b(-2, -12 + ty, 4, 1, c2)
            b(-3, -17 + ty, 1, 2, c2)
            b(-2 + step, -7 + ty, 2, 7, c2)
            b(0 - step, -7 + ty, 2, 7, c2)
            b(-2 + step, -1, 2, 1, dark)
            b(0 - step, -1, 2, 1, dark)
            if (attack) {
                b(2, -16 + ty, 2, 1, c1)
                b(4, -16 + ty, 3, 1, shine)
                b(-5, -15 + ty, 1, 1, c1)
                b(-6, -15 + ty, 2, 1, shine)
            } else {
                b(2, -17 + ty, 1, 4, c1)
                b(3, -19 + ty, 1, 3, shine)
                b(-3, -17 + ty, 1, 4, c1)
                b(-4, -19 + ty, 1, 3, shine)
            }
        }
        "vamp" -> {
            // Vampire Lord: high collar, pale face with red eyes, great cape.
            val ty = bobY
            b(-5, -18 + ty, 10, 3, c2)
            b(-6 - step, -15 + ty, 12, 6, c2)
            b(-6 - step, -9 + ty, 12, 2, c2)
            b(-6 - step, -9 + ty, 12, 1, c1)
            b(-4, -25 + ty, 1, 4, c2)
            b(3, -25 + ty, 1, 4, c2)
            b(-2, -23 + ty, 4, 1, dark)
            b(-2, -22 + ty, 4, 3, Color(0xFFE8E0E0))
            b(-2, -21 + ty, 1, 1, Color(0xFFFF3B4E))
            b(0, -21 + ty, 1, 1, Color(0xFFFF3B4E))
            b(-2, -18 + ty, 4, 6, c1)
            b(0, -18 + ty, 1, 5, c2)
            b(-1, -16 + ty, 1, 1, c1)
            b(-1, -14 + ty, 1, 1, c1)
            b(-2 + step, -7 + ty, 2, 7, dark)
            b(0 - step, -7 + ty, 2, 7, dark)
            b(2, -17 + ty, 1, 4, c1)
            if (attack) {
                b(3, -16 + ty, 3, 1, c1)
                b(6, -17 + ty, 1, 1, Color(0xFFFF3B4E))
            } else {
                b(2, -13 + ty, 1, 1, Color(0xFFE8E0E0))
            }
        }
        else -> {
            // default swordsman body
            b(-2, -22 + bobY, 4, 3, skin)
            b(-2, -18 + bobY, 4, 7, c2)
            b(0, -18 + bobY, 2, 6, c1)
            b(-2 + step, -7 + bobY, 2, 7, dark)
            b(0 - step, -7 + bobY, 2, 7, dark)
        }
    }
    if (abs(step) > 1) return
}
