package com.ace.coinrush

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Colour-blind mode swaps the element and rarity colours for the Okabe-Ito safe set.
// It works at the single paint funnel c(), so every screen, icon and HUD tag follows.
object Palette {
    var cb by mutableStateOf(false)

    private val swaps: Map<Long, Long> = mapOf(
        // element tints
        0xFF59F2DE to 0xFF56B4E9, // lightning -> sky blue
        0xFF57E389 to 0xFF009E73, // nature -> bluish green
        0xFFFF7A3C to 0xFFE69F00, // fire -> orange
        0xFF7AD7FF to 0xFF0072B2, // water -> deep blue
        0xFFCBA36B to 0xFFF0E442, // ground -> yellow
        0xFF8FA3A8 to 0xFFBBBBBB, // none -> neutral grey
        // rarity colours
        0xFF9AA7B0 to 0xFFCCCCCC, // common
        0xFF4FA8FF to 0xFF56B4E9, // rare
        0xFFB07CFF to 0xFFCC79A7, // epic
        0xFFFFB84D to 0xFFE69F00, // legendary
        0xFFFF5C7A to 0xFFD55E00  // mythic
    )

    fun remap(v: Long): Long = if (!cb) v else swaps[v] ?: v
}
