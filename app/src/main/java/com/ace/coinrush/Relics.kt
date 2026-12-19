package com.ace.coinrush

object Relics {
    val list: List<RelicSpec> = listOf(
        RelicSpec("colossus", "Colossus Core", "STONE SKIN", "Take 15% less damage.", 0xFF35E0C8),
        RelicSpec("forest", "Forest Heart", "VERDANT VIGOR", "+25% max health.", 0xFF57E389),
        RelicSpec("ember", "Ember Core", "EMBER EDGE", "+20% sword damage.", 0xFFFF7A3C),
        RelicSpec("frost", "Frost Crown", "COLD FOCUS", "-15% attack cooldown.", 0xFF7AD7FF),
        RelicSpec("shadow", "Shadow Sigil", "GILDED SHADOW", "+30% coins from kills.", 0xFFB07CFF),
        RelicSpec("system", "System Core", "SECOND CHANCE", "Revive once per run at half health.", 0xFFFF5C7A),
        RelicSpec("gale", "Gale Feather", "SKY STEP", "Grants a double jump.", 0xFF9FF7EA),
        RelicSpec("vamp", "Vampire Fang", "BLOOD FEAST", "Heal 2 HP for every kill.", 0xFFE0486B)
    )

    fun byId(id: String): RelicSpec? = list.firstOrNull { it.id == id }

    fun canonicalRelicName(name: String): String? {
        if (name.isEmpty()) return null
        val exact = list.firstOrNull { it.name == name }
        if (exact != null) return exact.name
        if (name.startsWith("Sigil of ")) {
            val wn = name.removePrefix("Sigil of ")
            val w = Content.worlds.firstOrNull { it.name == wn }
            if (w != null) return legendaryHuntRelic(w.id)
        }
        return null
    }

    fun bySaveName(name: String): RelicSpec? {
        val canon = canonicalRelicName(name) ?: return null
        return list.firstOrNull { it.name == canon }
    }

    fun legendaryHuntRelic(world: Int): String = when (world) {
        0 -> "Gale Feather"
        1 -> "Vampire Fang"
        2 -> "Gale Feather"
        3 -> "Vampire Fang"
        else -> "System Core"
    }
}

fun swordAnimKind(world: Int): String = "sword_w" + (world + 1)
