package com.ace.coinrush

// Elements, per-sword upgrade tracks and the Master Sword merge rule live here so the
// blade you carry decides what you can break.
object Swords {

    fun elemOf(swordId: String): Elem = when (swordId) {
        "ashen" -> Elem.LIGHTNING
        "forest" -> Elem.NATURE
        "flame" -> Elem.FIRE
        "frost" -> Elem.WATER
        "shadow" -> Elem.GROUND
        else -> Elem.NONE
    }

    val ALL_TRACKS = listOf("edge", "draw", "reach", "crit", "leech", "knock")

    fun tracksOf(swordId: String): List<String> = when (swordId) {
        "ashen" -> listOf("edge", "draw", "reach")
        "forest" -> listOf("edge", "reach", "leech")
        "flame" -> listOf("edge", "draw", "crit")
        "frost" -> listOf("edge", "reach", "knock")
        "shadow" -> listOf("edge", "crit", "leech")
        "master" -> ALL_TRACKS
        else -> listOf("edge")
    }

    data class Track(val id: String, val name: String, val stat: String, val color: Long, val costs: List<Int>, val blurb: String)

    private val extra = listOf(
        Track("crit", "HUNTER'S EYE", "CRITICAL", 0xFFFFE27A, listOf(40, 75, 130, 200, 300), "+4% critical chance per tier."),
        Track("leech", "BLOOD DRAW", "LIFE PER KILL", 0xFF57E389, listOf(45, 85, 140, 210, 320), "+0.6 HP back on every kill per tier."),
        Track("knock", "HEAVY IMPACT", "KNOCKBACK", 0xFFFF8478, listOf(35, 65, 120, 190, 280), "+12% knockback per tier.")
    )

    fun track(id: String): Track? {
        for (t in Content.upgrades) if (t.id == id) return Track(t.id, t.name, t.stat, t.color, t.costs, t.blurb)
        return extra.firstOrNull { it.id == id }
    }

    fun tierOf(save: SaveData, swordId: String, trackId: String): Int {
        if (swordId != "master") return save.tier(swordId, trackId).coerceIn(0, Content.MAX_UPG)
        var best = 0
        for (s in listOf("ashen", "forest", "flame", "frost", "shadow")) best = maxOf(best, save.tier(s, trackId))
        return best.coerceIn(0, Content.MAX_UPG)
    }

    fun nextCost(save: SaveData, swordId: String, trackId: String): Int {
        val t = tierOf(save, swordId, trackId)
        if (t >= Content.MAX_UPG) return -1
        val spec = track(trackId) ?: return -1
        return spec.costs.getOrElse(t) { -1 }
    }

    fun buy(save: SaveData, swordId: String, trackId: String): Boolean {
        if (swordId == "master") return false
        val t = tierOf(save, swordId, trackId)
        val cost = nextCost(save, swordId, trackId)
        if (t >= Content.MAX_UPG || cost < 0 || save.coins < cost) return false
        save.coins -= cost
        save.setTier(swordId, trackId, t + 1)
        return true
    }

    fun edgeMul(save: SaveData, swordId: String): Float = Content.EDGE_MUL[tierOf(save, swordId, "edge")]

    fun drawMul(save: SaveData, swordId: String): Float = Content.DRAW_CD[tierOf(save, swordId, "draw")]

    fun reachMul(save: SaveData, swordId: String): Float = Content.REACH_MUL[tierOf(save, swordId, "reach")]

    fun critBonus(save: SaveData, swordId: String): Float = 0.04f * tierOf(save, swordId, "crit")

    fun leechBonus(save: SaveData, swordId: String): Float = 0.6f * tierOf(save, swordId, "leech")

    fun knockBonus(save: SaveData, swordId: String): Float = 0.12f * tierOf(save, swordId, "knock")

    fun masterReady(save: SaveData): Boolean = save.hasAllSwords() && !save.masterSword

    fun allTracksMaxed(save: SaveData): Boolean {
        for (s in listOf("ashen", "forest", "flame", "frost", "shadow")) {
            for (t in tracksOf(s)) if (tierOf(save, s, t) < Content.MAX_UPG) return false
        }
        return save.hasAllSwords()
    }

    fun trackLine(save: SaveData, swordId: String): String {
        val parts = ArrayList<String>()
        for (t in tracksOf(swordId)) {
            val spec = track(t) ?: continue
            parts.add(tr(spec.stat) + " " + tierOf(save, swordId, t) + "/" + Content.MAX_UPG)
        }
        return parts.joinToString("  ")
    }

    // 2.9: the numbers stay in a left-to-right isolate so Arabic does not turn +12% into 12%+.
    private fun ltr(s: String): String = "\u2066" + s + "\u2069"

    fun effectLine(trackId: String, tier: Int, hero: CharSpec): String = when (trackId) {
        "edge" -> tr("Sword damage ") + ltr("x" + fmt2(Content.EDGE_MUL[tier])) + "  " + (if (tier > 0) ltr("(+" + ((Content.EDGE_MUL[tier] - 1f) * 100f).toInt() + "%)") else tr("(base)"))
        "draw" -> tr("Swing cooldown ") + ltr(fmt2(hero.atkCd * Content.DRAW_CD[tier]) + "s") + "  " + (if (tier > 0) ltr("(-" + ((1f - Content.DRAW_CD[tier]) * 100f).toInt() + "%)") else tr("(base)"))
        "reach" -> tr("Sword reach ") + (if (tier > 0) ltr("+" + ((Content.REACH_MUL[tier] - 1f) * 100f).toInt() + "%") else tr("(base)"))
        "crit" -> tr("Critical chance ") + (if (tier > 0) ltr("+" + (4 * tier) + "%") else tr("(base)"))
        "leech" -> if (tier > 0) ltr("+" + fmt1(0.6f * tier)) + tr(" HP per kill") else tr("HP per kill ") + tr("(base)")
        else -> tr("Knockback ") + (if (tier > 0) ltr("+" + (12 * tier) + "%") else tr("(base)"))
    }
}
