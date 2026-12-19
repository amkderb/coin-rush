package com.ace.coinrush

// Per-hero body proportions applied to the pixel sheets, so each class keeps its
// silhouette without a second, painterly body being drawn over it.
fun heroBodyScaleX(id: String): Float = when (id) {
    "slime" -> 1.02f
    "stone" -> 1.08f
    "ranger" -> 0.94f
    "flame" -> 0.96f
    "wind" -> 0.92f
    "vamp" -> 0.98f
    else -> 1f
}

fun heroBodyScaleY(id: String): Float = when (id) {
    "slime" -> 0.96f
    "stone" -> 1.05f
    "ranger" -> 1.02f
    "flame" -> 1.02f
    "wind" -> 1.02f
    "vamp" -> 1.03f
    else -> 1f
}
