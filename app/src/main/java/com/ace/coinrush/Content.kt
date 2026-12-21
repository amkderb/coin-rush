package com.ace.coinrush

object Content {

    const val VESPER = "VESPER"
    const val SYSTEM = "THE SYSTEM"
    const val GAME_VERSION = "2.18"
    const val FINAL_ID = 60
    const val ENDLESS_ID = 900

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
            0xFF040F12, 0xFF0A2427, 0xFF35E0C8, 0xFF173034, 0xFF2A4B50, 0xFF59F2DE),
        WorldSpec(1, "II", "Sunken Forest", "Roots and drowned shrines in green light",
            0xFF04100B, 0xFF0D2A1B, 0xFF57E389, 0xFF173626, 0xFF2A5540, 0xFF7CF5A8),
        WorldSpec(2, "III", "Flame Crags", "Lava rivers and a burning sky",
            0xFF170705, 0xFF3A1409, 0xFFFF7A3C, 0xFF341C14, 0xFF54301F, 0xFFFFB067),
        WorldSpec(3, "IV", "Frozen Ruins", "A blue palace buried in ice",
            0xFF040F1E, 0xFF11304F, 0xFF7AD7FF, 0xFF1B3348, 0xFF335A78, 0xFFB5ECFF),
        WorldSpec(4, "V", "Shadow Citadel", "The System's throne in violet dark",
            0xFF080512, 0xFF1E1038, 0xFFB07CFF, 0xFF231A3A, 0xFF3A2C58, 0xFFD1B3FF)
    )

    fun world(id: Int): WorldSpec = worlds.getOrElse(id) { worlds[0] }

    val swords: List<SwordSpec> = listOf(
        SwordSpec("ashen", "Ashen Fang", 0, 10f, "The first blade the System grants.", 0xFF35E0C8),
        SwordSpec("forest", "Forest Blade", 1, 13f, "Cut from the Sunken Forest's heart-root.", 0xFF57E389),
        SwordSpec("flame", "Flame Edge", 2, 16f, "Quenched in the Crags' lava river.", 0xFFFF7A3C),
        SwordSpec("frost", "Frost Fang", 3, 19f, "Cold enough to silence the Ruins.", 0xFF7AD7FF),
        SwordSpec("shadow", "Shadow Reaver", 4, 22f, "The Shadow Citadel's own edge.", 0xFFB07CFF),
        SwordSpec("master", "Master Sword", 5, 34f, "Only a hunter who kept every blade may hold it. It strikes with all five elements.", 0xFFFFE08A)
    )

    fun sword(id: String): SwordSpec = swords.firstOrNull { it.id == id } ?: swords[0]

    fun swordForWorld(world: Int): SwordSpec = swords.getOrElse(world) { swords[0] }

    fun migrateSwordId(id: String): String = when (id) {
        "thorn" -> "forest"
        "ember" -> "flame"
        "dusk" -> "shadow"
        else -> id
    }

    const val MAX_UPG = 5

    val EDGE_MUL: FloatArray = floatArrayOf(1f, 1.2f, 1.44f, 1.728f, 2.0736f, 2.48832f)
    val DRAW_CD: FloatArray = floatArrayOf(1f, 0.88f, 0.7744f, 0.681472f, 0.59969536f, 0.52773192f)
    val REACH_MUL: FloatArray = floatArrayOf(1f, 1.12f, 1.2544f, 1.404928f, 1.5735194f, 1.7623417f)

    data class UpgradeSpec(
        val id: String,
        val name: String,
        val stat: String,
        val color: Long,
        val costs: List<Int>,
        val blurb: String
    )

    val upgrades: List<UpgradeSpec> = listOf(
        UpgradeSpec(
            "edge", "TEMPERED EDGE", "DAMAGE", 0xFF5C9DFF,
            listOf(30, 60, 110, 180, 280),
            "+20% sword damage per tier. Every strike lands harder."
        ),
        UpgradeSpec(
            "draw", "QUICK DRAW", "ATTACK SPEED", 0xFF35E0C8,
            listOf(25, 50, 90, 150, 230),
            "-12% swing cooldown per tier. Faster follow-ups."
        ),
        UpgradeSpec(
            "reach", "LONG REACH", "SWORD RANGE", 0xFFB07CFF,
            listOf(25, 50, 90, 150, 230),
            "+12% sword reach per tier. A longer swing."
        )
    )

    fun upgradeTier(save: SaveData, id: String): Int = when (id) {
        "edge" -> save.upgDmg
        "draw" -> save.upgSpd
        "reach" -> save.upgRng
        else -> 0
    }

    fun upgradeTierSet(save: SaveData, id: String, tier: Int) {
        val t = tier.coerceIn(0, MAX_UPG)
        when (id) {
            "edge" -> save.upgDmg = t
            "draw" -> save.upgSpd = t
            "reach" -> save.upgRng = t
        }
    }

    fun upgradeCost(u: UpgradeSpec, tier: Int): Int = u.costs.getOrElse(tier) { -1 }

    fun edgeMul(save: SaveData): Float = EDGE_MUL[save.upgDmg.coerceIn(0, MAX_UPG)]

    fun drawMul(save: SaveData): Float = DRAW_CD[save.upgSpd.coerceIn(0, MAX_UPG)]

    fun reachMul(save: SaveData): Float = REACH_MUL[save.upgRng.coerceIn(0, MAX_UPG)]

    fun swordDamage(sw: SwordSpec, save: SaveData): Float = sw.base * edgeMul(save)

    private fun pct(v: Float): Int = ((v * 100f) + 0.5f).toInt()

    fun upgradeEffectLine(id: String, tier: Int, hero: CharSpec): String = when (id) {
        "edge" -> {
            val m = EDGE_MUL[tier.coerceIn(0, MAX_UPG)]
            if (tier <= 0) "Sword damage x1.00 (base)"
            else "Sword damage x" + fmt2(m) + " (+" + pct(m - 1f) + "%)"
        }
        "draw" -> {
            val m = DRAW_CD[tier.coerceIn(0, MAX_UPG)]
            if (tier <= 0) "Swing cooldown " + fmt2(hero.atkCd) + "s (base)"
            else "Swing cooldown " + fmt2(hero.atkCd * m) + "s (-" + pct(1f - m) + "%)"
        }
        else -> {
            val m = REACH_MUL[tier.coerceIn(0, MAX_UPG)]
            if (tier <= 0) "Sword reach +0% (base)"
            else "Sword reach +" + pct(m - 1f) + "%"
        }
    }

    fun upgradeNextLine(id: String, tier: Int, hero: CharSpec): String {
        if (tier >= MAX_UPG) return "MAXED"
        val n = (tier + 1).coerceIn(0, MAX_UPG)
        return when (id) {
            "edge" -> "Next: x" + fmt2(EDGE_MUL[n]) + " damage"
            "draw" -> "Next: " + fmt2(hero.atkCd * DRAW_CD[n]) + "s per swing"
            else -> "Next: +" + pct(REACH_MUL[n] - 1f) + "% reach"
        }
    }

    enum class MasterRoute { LOST, NORMAL, OPEN, ENCHANTED }

    fun masterRoute(save: SaveData): MasterRoute {
        if (save.discardedOld) return MasterRoute.LOST
        val legacy = save.swords.maxOfOrNull { it.tier } ?: 0
        val any = save.upgDmg > 0 || save.upgSpd > 0 || save.upgRng > 0 || legacy > 0
        val maxed = save.upgDmg >= MAX_UPG && save.upgSpd >= MAX_UPG && save.upgRng >= MAX_UPG
        return when {
            maxed -> MasterRoute.ENCHANTED
            any -> MasterRoute.OPEN
            else -> MasterRoute.NORMAL
        }
    }

    fun masterRouteLine(save: SaveData): String = when (masterRoute(save)) {
        MasterRoute.LOST -> "Master Sword route: LOST - a blade was thrown away."
        MasterRoute.NORMAL -> "Master Sword route: NORMAL blade - every shop track still untouched."
        MasterRoute.ENCHANTED -> "Master Sword route: ENCHANTED blade ready - all three shop tracks maxed."
        MasterRoute.OPEN -> "Master Sword route: OPEN - upgrades bought. Max all three tracks for the enchanted blade."
    }

    private val titles: List<List<String>> = listOf(
        listOf(
            "Cracked Threshold", "Hall of Ash", "Broken Aqueduct", "Whispering Stair", "Teal Hollow",
            "Sentinel's Walk", "Gate Approach", "Warden's Court", "Fang Pit", "The Gate Colossus"
        ),
        listOf(
            "Rootfall Threshold", "Drowned Shrine", "Fogged Roots", "Sunken Colonnade", "The Green Deep",
            "Marshlight Walk", "Choked Hall", "Root Warden's Grove", "Hydra's Basin", "The Drowned Overlord"
        ),
        listOf(
            "Cinder Gate", "Ashfall Ridge", "Lava Cut", "Ember Steps", "Molten Bridge",
            "Searing Vault", "Crater Walk", "Ember Golem's Forge", "Circle of Twin Blades", "The Magma Tyrant"
        ),
        listOf(
            "Rime Threshold", "Frozen Cloister", "Snowfall Stair", "Icebound Hall", "Glacier Vault",
            "White Silence", "Frostbitten Walk", "Sentinel's Keep", "Ring of the Frozen Twin", "The Winter Sovereign"
        ),
        listOf(
            "Void Gate", "Shadow March", "Whisper Vault", "Nightfall Hall", "Throne Approach",
            "Darkness Deep", "Citadel Walk", "Champion's Ring", "Keeper's Vault", "The Shadow Warlord"
        )
    )

    private val bossKeys: List<List<String>> = listOf(
        listOf("warden", "hound", "colossus"),
        listOf("root_warden", "hydra", "overlord"),
        listOf("ember_golem", "twin_ash", "tyrant"),
        listOf("sentinel", "frozen_twin", "sovereign"),
        listOf("champion", "keeper", "warlord")
    )

    fun rarityFor(id: Int): QuestRarity = when {
        id % 5 == 0 -> QuestRarity.LEGENDARY
        id % 4 == 0 -> QuestRarity.EPIC
        id % 3 == 0 -> QuestRarity.RARE
        id % 2 == 0 -> QuestRarity.UNCOMMON
        else -> QuestRarity.COMMON
    }

    val levels: List<LevelSpec> = buildList {
        for (w in 0..4) {
            for (n in 1..10) {
                val id = w * 10 + n
                val kind = when (n) {
                    8, 9 -> LevelKind.MINI
                    10 -> LevelKind.BOSS
                    else -> LevelKind.NORMAL
                }
                val len = when (kind) {
                    LevelKind.NORMAL -> 2500f + n * 210f
                    LevelKind.MINI -> 1800f
                    else -> 1980f
                }
                val boss = when (n) {
                    8 -> bossKeys[w][0]
                    9 -> bossKeys[w][1]
                    10 -> bossKeys[w][2]
                    else -> null
                }
                add(
                    LevelSpec(
                        id = id, world = w, num = n, title = titles[w][n - 1], kind = kind,
                        rarity = rarityFor(id), length = len,
                        hpMul = 1f + 0.15f * (n - 1) + 0.32f * w,
                        dmg = 8 + n + w * 2, seed = 7919L * id + 13L, boss = boss
                    )
                )
            }
        }
    }

    fun level(id: Int): LevelSpec = levels.firstOrNull { it.id == id } ?: levels[0]

    fun levelsOf(world: Int): List<LevelSpec> = levels.filter { it.world == world }

    fun finalLevel(): LevelSpec = LevelSpec(
        id = FINAL_ID, world = 4, num = 10, title = "The Final Gate", kind = LevelKind.FINAL,
        rarity = QuestRarity.MYTHIC, length = 2400f, hpMul = 1f, dmg = 26, seed = 606060L, boss = "vesper"
    )

    fun endlessLevel(depth: Int): LevelSpec {
        val w = depth % 5
        return LevelSpec(
            id = ENDLESS_ID, world = w, num = 10,
            title = "Endless Trial " + (depth + 1), kind = LevelKind.BOSS,
            rarity = QuestRarity.MYTHIC, length = 1980f,
            hpMul = 1.2f + 0.14f * depth, dmg = 18 + depth * 2,
            seed = 900L * (depth + 1) + 7L, boss = bossKeys[w][2]
        )
    }

    fun worldUnlocked(save: SaveData, world: Int): Boolean {
        if (world <= 0) return true
        return save.hasKey(world - 1)
    }

    fun finalUnlocked(save: SaveData): Boolean = save.keyCount() >= 5

    private val legends = listOf(
        "Rarity echoes through the gate. Coins will follow.",
        "The System measures every strike, hunter.",
        "A trial. A blade. A key. That is the order.",
        "The gate remembers everyone who falls here."
    )

    fun questForLevel(spec: LevelSpec): Quest {
        val id = "q_" + spec.id
        val r = spec.rarity
        val mul = r.coinMul
        val base = ((18 + spec.num * 3 + spec.world * 10) * mul).toInt()
        if (r == QuestRarity.LEGENDARY) {
            if (spec.kind == LevelKind.BOSS) {
                val reward = 260 + spec.world * 60
                return Quest(
                    id = id, rarity = r, levelId = spec.id,
                    title = "Legendary: " + spec.title,
                    desc = "Defeat the guardian of the gate and claim the key.",
                    killTarget = 1, clearTarget = true,
                    rewardCoins = reward, rewardHp = 15, rewardDmg = 0.04f,
                    relic = worldRelic(spec.world),
                    rewardLine = reward.toString() + " coins, +15 HP, +4% DMG, " + worldRelic(spec.world) + " relic"
                )
            }
            val target = minOf(14 + spec.world * 4, MapContent.normalEnemyCount(spec.num))
            val reward = 190 + spec.world * 40
            return Quest(
                id = id, rarity = r, levelId = spec.id,
                title = "Legendary: Slay " + target + " foes",
                desc = "VESPER marks " + spec.title + " for a legendary hunt. Slay " + target + " foes in one run.",
                killTarget = target, clearTarget = false,
                rewardCoins = reward, rewardHp = 10, rewardDmg = 0.03f,
                relic = "Sigil of " + world(spec.world).name,
                rewardLine = reward.toString() + " coins, +10 HP, +3% DMG, a relic"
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

    fun worldRelic(w: Int): String = when (w) {
        0 -> "Colossus Core"
        1 -> "Forest Heart"
        2 -> "Ember Core"
        3 -> "Frost Crown"
        else -> "Shadow Sigil"
    }

    fun mythicQuest(): Quest = Quest(
        id = "mythic", rarity = QuestRarity.MYTHIC, levelId = 0,
        title = "Mythic: Trial of the System",
        desc = "The System answered. Slay 30 foes across any world.",
        killTarget = 30, clearTarget = false,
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
        val next = levels.firstOrNull { ("q_" + it.id) !in save.doneQuests && it.id <= save.unlockedLevel && worldUnlocked(save, it.world) }
        return if (next != null) questForLevel(next) else null
    }

    fun vesperLine(save: SaveData): String {
        if (save.mythicReady) return "The System calls again. A MYTHIC trial is ready."
        val active = save.activeQuest
        if (active.isNotEmpty()) {
            val q = questById(active)
            if (q != null) return "Your trial stands: " + q.title + ". Finish it before you return."
        }
        if (save.finalCleared) return "The gate is behind you, hunter. The Endless Trial never ends."
        if (save.keyCount() >= 5) return "Five keys. The final gate is open. Everything you are goes with you."
        val next = offerQuest(save)
        if (next == null) {
            val w = (0..4).firstOrNull { !worldUnlocked(save, it) } ?: 0
            return "Every open trial is done. Take Gate Key " + world(w).roman + " to open " + world(w).name + "."
        }
        val spec = levels.firstOrNull { it.id == next.levelId }
        if (spec != null && spec.rarity == QuestRarity.LEGENDARY) return "A LEGENDARY trial stirs at " + spec.title + ". Do not fail."
        return legends[(next.levelId) % legends.size]
    }

    fun worldIntroKind(world: Int): String = "w" + (world + 1) + "_intro"

    fun bossIntroKind(world: Int): String = "boss_w" + (world + 1)

    fun keyAnimKind(world: Int): String = "key_w" + (world + 1)

    fun introAnim(id: Int, save: SaveData): String? {
        if (id == FINAL_ID) return "final_intro"
        val spec = MapContent.level(id)
        if (spec.world !in 0..4) return null
        if (spec.num == 1 && spec.kind == LevelKind.NORMAL && spec.world !in save.seenIntros) return worldIntroKind(spec.world)
        if (spec.num == 10 && spec.kind == LevelKind.BOSS && spec.world !in save.seenBossIntros) return bossIntroKind(spec.world)
        return null
    }

    fun introText(id: Int, save: SaveData): List<Line> {
        val lines = ArrayList<Line>()
        val spec = MapContent.level(id)
        if (id == ENDLESS_ID) {
            lines.add(Line(SYSTEM, "The Endless Trial begins again. Nothing here is kept but the record.", 0xFFFF5C7A))
            return lines
        }
        if (id == FINAL_ID) {
            lines.add(Line(VESPER, "So you came. The first hunter always does.", 0xFFFF4D5E))
            lines.add(Line(VESPER, "Five keys, five dead kings, and me at the end of them.", 0xFFFF4D5E))
            lines.add(Line(SYSTEM, "All five worlds answer to one blade. End it, hunter.", 0xFFFFB84D))
            if (save.ngPlus) {
                lines.add(Line(SYSTEM, "New Game+ " + NgPlus.byId(save.ngDifficulty).label + ": the gate kept one more secret.", 0xFFFFB84D))
                if (save.ngDifficulty == "expert" || save.ngDifficulty == "impossible") {
                    lines.add(Line(VESPER, "You broke the First Hunter once. What waits now is what he was running from - his TRUE FORM.", 0xFFFF4D5E))
                }
            }
            return lines
        }
        if (spec.world !in 0..4) {
            lines.add(Line(SYSTEM, "The Endless Trial begins again.", 0xFFFF5C7A))
            return lines
        }
        val w = world(spec.world)
        if (spec.num == 1 && !save.seenIntro) {
            lines.add(Line(VESPER, "Awaken, hunter. The System has chosen you.", 0xFF35E0C8))
            lines.add(Line(VESPER, "Beyond this gate lies the Ashen Gate, your first trial.", 0xFF35E0C8))
            lines.add(Line(VESPER, "Five worlds. Five keys. Take the first from the Colossus.", 0xFF35E0C8))
            return lines
        }
        if (spec.num == 10) {
            val boss = spec.boss ?: ""
            lines.add(Line(VESPER, "The " + w.name + " keeps its key in the hands of " + bossLine(boss) + ".", 0xFFFFB84D))
            lines.add(Line(VESPER, "Break it and the key is yours. Fail and stay here.", 0xFFFFB84D))
            val bk = MapContent.bossOf(spec)
            if (bk.weak != Elem.NONE) {
                lines.add(Line(SYSTEM, "WEAK: " + bk.weak.label + "   IMMUNE: " + bk.elem.label, bk.weak.tint))
            }
        } else if (spec.num == 8 || spec.num == 9) {
            lines.add(Line(VESPER, "Something old guards " + spec.title + ". It hits harder than it speaks.", 0xFFFFB84D))
        } else if (spec.num == 5) {
            lines.add(Line(VESPER, "A legendary trial waits past this hall. Slay its foes in one run.", 0xFFFFB84D))
        } else if (spec.num == 1) {
            lines.add(Line(SYSTEM, "World " + w.roman + ". " + w.tagline + ".", w.accent))
        }
        if (save.ngPlus) {
            val ngLine = when (spec.world) {
                0 -> "Again, hunter? The gate remembers. This time it bites back - but you carry every blade you forged."
                1 -> "The roots drank once already. On the second pass they know your step."
                2 -> "The Crags burned you once. In NG+ they have had time to think about it."
                3 -> "The cold kept your name. It kept the door too - and the door is narrower now."
                else -> "The Citadel rebuilt itself around you. VESPER is gone; what remains is worse."
            }
            lines.add(Line(SYSTEM, ngLine, w.accent))
        }
        return lines
    }

    private fun bossLine(key: String): String = when (key) {
        "warden" -> "the Gate Warden"
        "hound" -> "Twin Fang"
        "colossus" -> "the Gate Colossus"
        "root_warden" -> "the Root Warden"
        "hydra" -> "the Marsh Hydra"
        "overlord" -> "the Drowned Overlord"
        "ember_golem" -> "the Ember Golem"
        "twin_ash" -> "the Twin Blades of Ash"
        "tyrant" -> "the Magma Tyrant"
        "sentinel" -> "the Glacial Sentinel"
        "frozen_twin" -> "the Frozen Twin"
        "sovereign" -> "the Winter Sovereign"
        "champion" -> "the Shadow Champion"
        "keeper" -> "the Citadel Keeper"
        "warlord" -> "the Shadow Warlord"
        else -> "its guardian"
    }

    fun bossTitle(key: String?): String = when (key) {
        "warden" -> "GATE WARDEN"
        "hound" -> "TWIN FANG"
        "colossus" -> "THE GATE COLOSSUS"
        "root_warden" -> "ROOT WARDEN"
        "hydra" -> "MARSH HYDRA"
        "overlord" -> "THE DROWNED OVERLORD"
        "ember_golem" -> "EMBER GOLEM"
        "twin_ash" -> "TWIN BLADES OF ASH"
        "tyrant" -> "THE MAGMA TYRANT"
        "sentinel" -> "GLACIAL SENTINEL"
        "frozen_twin" -> "THE FROZEN TWIN"
        "sovereign" -> "THE WINTER SOVEREIGN"
        "champion" -> "SHADOW CHAMPION"
        "keeper" -> "CITADEL KEEPER"
        "warlord" -> "THE SHADOW WARLORD"
        else -> "WORLD BOSS"
    }
}
