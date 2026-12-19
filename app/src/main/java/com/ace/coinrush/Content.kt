package com.ace.coinrush

object Content {

    const val VESPER = "VESPER"
    const val SYSTEM = "THE SYSTEM"

    val chars: List<CharSpec> = listOf(
        CharSpec(
            id = "slime", name = "Slime", role = "Gel Vanguard",
            hp = 150, speed = 150f, jump = 560f, dmg = 0.85f, atkCd = 0.55f,
            passive = "Gel Body: takes 22% less damage",
            weakness = "Slow swings and short reach",
            c1 = 0xFF6FE7A8, c2 = 0xFF2E8B62,
            favoured = listOf(1), weakWorlds = listOf(2), dmgTakenMul = 0.78f
        ),
        CharSpec(
            id = "shadow", name = "Shadow Swordsman", role = "Phantom Blade",
            hp = 100, speed = 195f, jump = 640f, dmg = 1.15f, atkCd = 0.30f,
            passive = "Phantom Edge: 18% critical hits deal x2",
            weakness = "Fragile: takes 10% more damage",
            c1 = 0xFF8B7CFF, c2 = 0xFF2A1E66,
            favoured = listOf(0, 4), weakWorlds = emptyList(), dmgTakenMul = 1.10f, crit = 0.18f
        ),
        CharSpec(
            id = "stone", name = "Stone Guardian", role = "Living Bulwark",
            hp = 170, speed = 130f, jump = 540f, dmg = 1.0f, atkCd = 0.50f,
            passive = "Bulwark: heavy armour, 12% less damage",
            weakness = "Very slow, easy to surround",
            c1 = 0xFFB8C2C9, c2 = 0xFF4A5560,
            favoured = listOf(0, 3), weakWorlds = listOf(2), dmgTakenMul = 0.88f, knockbackMul = 1.6f
        ),
        CharSpec(
            id = "ranger", name = "Ranger", role = "Wild Marksman",
            hp = 90, speed = 185f, jump = 620f, dmg = 0.72f, atkCd = 0.38f,
            passive = "Longshot: +35% sword reach",
            weakness = "Low health",
            c1 = 0xFF57E389, c2 = 0xFF1F5A34,
            favoured = listOf(1, 3), weakWorlds = listOf(4), reachMul = 1.35f
        ),
        CharSpec(
            id = "flame", name = "Flame Mage", role = "Ember Caster",
            hp = 95, speed = 165f, jump = 600f, dmg = 0.95f, atkCd = 0.46f,
            passive = "Ignite: enemies burn for extra damage",
            weakness = "Chilled in Frozen Ruins",
            c1 = 0xFFFF8A3D, c2 = 0xFF7A1F0A,
            favoured = listOf(2), weakWorlds = listOf(3), burn = true
        ),
        CharSpec(
            id = "wind", name = "Wind Blade", role = "Storm Dancer",
            hp = 85, speed = 225f, jump = 660f, dmg = 0.85f, atkCd = 0.24f,
            passive = "Gale Step: double jump",
            weakness = "Lowest health of all heroes",
            c1 = 0xFF7AD7FF, c2 = 0xFF1B5A7A,
            favoured = listOf(2, 3), weakWorlds = listOf(0), doubleJump = true
        ),
        CharSpec(
            id = "vamp", name = "Vampire Lord", role = "Crimson Noble",
            hp = 105, speed = 180f, jump = 610f, dmg = 0.95f, atkCd = 0.36f,
            passive = "Blood Feast: heals 3 HP per kill",
            weakness = "Burns in Flame Crags (+20% damage taken)",
            c1 = 0xFFE0486B, c2 = 0xFF3A0B1C,
            favoured = listOf(4), weakWorlds = listOf(2), lifesteal = 3f
        )
    )

    fun char(id: String): CharSpec = chars.firstOrNull { it.id == id } ?: chars[1]

    val worlds: List<WorldSpec> = listOf(
        WorldSpec(0, "I", "Ashen Gate", "A teal-lit dungeon under a dead citadel",
            0xFF061214, 0xFF0C2A2B, 0xFF35E0C8, 0xFF14282B, 0xFF1E3D40, 0xFF59F2DE),
        WorldSpec(1, "II", "Sunken Forest", "Roots and drowned shrines in green light",
            0xFF06140D, 0xFF0E2A1A, 0xFF57E389, 0xFF12281B, 0xFF1D3D2B, 0xFF7CF5A8),
        WorldSpec(2, "III", "Flame Crags", "Lava rivers and a burning sky",
            0xFF1A0906, 0xFF3A120A, 0xFFFF7A3C, 0xFF2A1510, 0xFF43221A, 0xFFFFB067),
        WorldSpec(3, "IV", "Frozen Ruins", "A blue palace buried in ice",
            0xFF071426, 0xFF0F2B4A, 0xFF7AD7FF, 0xFF15283C, 0xFF23415F, 0xFFB5ECFF),
        WorldSpec(4, "V", "Shadow Citadel", "The System's throne in violet dark",
            0xFF0B0716, 0xFF1E1038, 0xFFB07CFF, 0xFF1A142C, 0xFF2C2147, 0xFFD1B3FF)
    )

    fun world(id: Int): WorldSpec = worlds.getOrElse(id) { worlds[0] }

    val swords: List<SwordSpec> = listOf(
        SwordSpec("ashen", "Ashen Fang", 0, 10f, "The first blade the System grants.", 0xFF35E0C8, listOf(40, 90, 180)),
        SwordSpec("thorn", "Verdant Thorn", 1, 13f, "Grown from the Sunken Forest's heart.", 0xFF57E389, listOf(60, 130, 260)),
        SwordSpec("ember", "Embercleave", 2, 16f, "Forged in the Flame Crags.", 0xFFFF7A3C, listOf(80, 170, 340)),
        SwordSpec("frost", "Frostbite", 3, 19f, "Cold enough to cut silence.", 0xFF7AD7FF, listOf(100, 210, 420)),
        SwordSpec("dusk", "Duskrender", 4, 22f, "The Shadow Citadel's own edge.", 0xFFB07CFF, listOf(120, 250, 500))
    )

    fun sword(id: String): SwordSpec = swords.firstOrNull { it.id == id } ?: swords[0]

    const val MAX_TIER = 3

    fun swordDamage(sw: SwordSpec, tier: Int): Float = sw.base * (1f + 0.25f * tier)

    fun upgradeCost(sw: SwordSpec, tier: Int): Int = sw.cost.getOrElse(tier) { 0 }

    private val world1Titles = listOf(
        "Cracked Threshold", "Hall of Ash", "Broken Aqueduct", "Whispering Stair", "Teal Hollow",
        "Sentinel's Walk", "Gate Approach", "Warden's Court", "Fang Pit", "The Gate Colossus"
    )

    fun rarityFor(id: Int): QuestRarity = when {
        id % 5 == 0 -> QuestRarity.LEGENDARY
        id % 4 == 0 -> QuestRarity.EPIC
        id % 3 == 0 -> QuestRarity.RARE
        id % 2 == 0 -> QuestRarity.UNCOMMON
        else -> QuestRarity.COMMON
    }

    val levels: List<LevelSpec> = buildList {
        for (n in 1..10) {
            val kind = when (n) {
                8, 9 -> LevelKind.MINI
                10 -> LevelKind.BOSS
                else -> LevelKind.NORMAL
            }
            val len = when (kind) {
                LevelKind.NORMAL -> 2500f + n * 210f
                LevelKind.MINI -> 1720f
                LevelKind.BOSS -> 1900f
                else -> 1900f
            }
            val boss = when (n) {
                8 -> "warden"
                9 -> "hound"
                10 -> "colossus"
                else -> null
            }
            add(
                LevelSpec(
                    id = n, world = 0, num = n, title = world1Titles[n - 1], kind = kind,
                    rarity = rarityFor(n), length = len, hpMul = 1f + 0.16f * (n - 1),
                    dmg = 8 + n, seed = 7919L * n + 13L, boss = boss
                )
            )
        }
        for (w in 1..4) for (n in 1..10) {
            val id = w * 10 + n
            add(
                LevelSpec(
                    id = id, world = w, num = n, title = "Coming Soon", kind = LevelKind.NORMAL,
                    rarity = rarityFor(id), length = 2400f, hpMul = 1f + 0.16f * (n - 1) + 0.3f * w,
                    dmg = 10 + n + w * 2, seed = 7919L * id + 13L, boss = null
                )
            )
        }
    }

    fun level(id: Int): LevelSpec = levels.firstOrNull { it.id == id } ?: levels[0]

    fun levelsOf(world: Int): List<LevelSpec> = levels.filter { it.world == world }

    fun worldUnlocked(save: SaveData, world: Int): Boolean {
        if (world == 0) return true
        return (save.keysMask and (1 shl (world - 1))) != 0
    }

    private val legends = listOf(
        "Rarity echoes through the gate. Coins will follow.",
        "The System measures every strike, hunter.",
        "A trial. A blade. A key. That is the order.",
        "Ashen Gate remembers everyone who falls here."
    )

    fun questForLevel(spec: LevelSpec): Quest {
        val id = "q_" + spec.id
        val r = spec.rarity
        val mul = r.coinMul
        val base = ((18 + spec.num * 3 + spec.world * 10) * mul).toInt()
        if (r == QuestRarity.LEGENDARY) {
            if (spec.kind == LevelKind.BOSS) {
                return Quest(
                    id = id, rarity = r, levelId = spec.id,
                    title = "Legendary: " + spec.title,
                    desc = "Defeat the guardian of the gate and claim the key.",
                    killTarget = 1, clearTarget = true,
                    rewardCoins = 260, rewardHp = 15, rewardDmg = 0.04f,
                    relic = "Colossus Core",
                    rewardLine = "260 coins, +15 HP, +4% DMG, Colossus Core relic"
                )
            }
            val target = 14 + spec.world * 4
            return Quest(
                id = id, rarity = r, levelId = spec.id,
                title = "Legendary: Slay " + target + " foes",
                desc = "VESPER marks " + spec.title + " for a legendary hunt. Slay " + target + " foes in one run.",
                killTarget = target, clearTarget = false,
                rewardCoins = 190 + spec.world * 40, rewardHp = 10, rewardDmg = 0.03f,
                relic = "Ashen Sigil",
                rewardLine = (190 + spec.world * 40).toString() + " coins, +10 HP, +3% DMG, Ashen Sigil relic"
            )
        }
        return Quest(
            id = id, rarity = r, levelId = spec.id,
            title = r.label + ": " + spec.title,
            desc = "Clear " + spec.title + " and return to VESPER.",
            killTarget = 1, clearTarget = true,
            rewardCoins = base, rewardHp = 0, rewardDmg = 0f, relic = null,
            rewardLine = base.toString() + " coins"
        )
    }

    fun mythicQuest(): Quest = Quest(
        id = "mythic", rarity = QuestRarity.MYTHIC, levelId = 0,
        title = "Mythic: Trial of the System",
        desc = "Five logins answered the System's call. Slay 25 foes across any world.",
        killTarget = 25, clearTarget = false,
        rewardCoins = 400, rewardHp = 20, rewardDmg = 0.06f, relic = "System Core",
        rewardLine = "400 coins, +20 HP, +6% DMG, System Core relic"
    )

    fun questById(id: String): Quest? {
        if (id == "mythic") return mythicQuest()
        if (id.startsWith("q_")) {
            val n = id.substring(2).toIntOrNull() ?: return null
            val spec = levels.firstOrNull { it.id == n } ?: return null
            return questForLevel(spec)
        }
        return null
    }

    fun offerQuest(save: SaveData): Quest? {
        if (save.mythicReady) return mythicQuest()
        val next = (1..10).firstOrNull { ("q_" + it) !in save.doneQuests && it <= save.unlockedLevel }
        return if (next != null) questForLevel(level(next)) else null
    }

    fun vesperLine(save: SaveData): String {
        if (save.mythicReady) return "Five dawns have passed. The System grants a MYTHIC trial."
        val active = save.activeQuest
        if (active.isNotEmpty()) {
            val q = questById(active)
            if (q != null) return "Your trial stands: " + q.title + ". Finish it before you return."
        }
        val next = (1..10).firstOrNull { ("q_" + it) !in save.doneQuests && it <= save.unlockedLevel }
        if (next == null && (1..10).all { it in save.completed }) {
            return if (save.keys > 0) "World I is yours, hunter. World II waits beyond the gate." else "World I is yours, hunter."
        }
        val spec = level(next ?: 1)
        if (spec.rarity == QuestRarity.LEGENDARY) return "A LEGENDARY trial stirs at " + spec.title + ". Do not fail."
        return legends[spec.id % legends.size]
    }

    fun introAnim(id: Int, save: SaveData): String? {
        if (id == 1 && !save.seenIntro) return "w1_intro"
        if (id == 10) return "boss_w1"
        return null
    }

    fun introText(id: Int, save: SaveData): List<Line> {
        val lines = ArrayList<Line>()
        if (id == 1 && !save.seenIntro) {
            lines.add(Line(VESPER, "Awaken, hunter. The System has chosen you.", 0xFF35E0C8))
            lines.add(Line(VESPER, "Beyond this gate lies the Ashen Gate, your first trial.", 0xFF35E0C8))
            lines.add(Line(VESPER, "Five worlds. Five keys. Take the first from the Colossus.", 0xFF35E0C8))
        } else if (id == 5) {
            lines.add(Line(VESPER, "A legendary trial waits below. Slay its foes in one run.", 0xFFFFB84D))
        } else if (id == 8) {
            lines.add(Line(VESPER, "The Warden of the Gate guards the path ahead. Break its guard.", 0xFF35E0C8))
        } else if (id == 9) {
            lines.add(Line(VESPER, "Twin Fang stalks the pit. Strike between its leaps.", 0xFF35E0C8))
        } else if (id == 10) {
            lines.add(Line(VESPER, "The Colossus wakes. Its core opens only after it strikes the earth.", 0xFFFFB84D))
            lines.add(Line(VESPER, "Strike then, hunter. The first key is yours to take.", 0xFFFFB84D))
        }
        return lines
    }
}
