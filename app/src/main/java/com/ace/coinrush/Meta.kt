package com.ace.coinrush

import java.time.LocalDate
import kotlin.math.min

// 2.21: every award pays coins once, on the moment it unlocks. The amount rides on the
// award so the Awards screen and the unlock toast can both show it.
data class Achievement(val id: String, val name: String, val desc: String, val coins: Int, val check: (SaveData) -> Boolean)

object Achievements {
    val list: List<Achievement> = listOf(
        Achievement("first_clear", "FIRST BLOOD", "Clear any stage.", 100, { it.completed.isNotEmpty() }),
        Achievement("all_blades", "FIVE BLADES", "Hold all five world blades.", 150, { it.hasAllSwords() }),
        Achievement("master", "MASTER SWORD", "Forge the Master Sword.", 300, { it.masterSword }),
        Achievement("no_hit_boss", "UNTOUCHED", "Beat a world boss without taking a single hit.", 200, { it.flagHitlessBoss }),
        Achievement("combo5", "STYLE ICON", "Land a 5-hit combo.", 75, { it.flagCombo5 }),
        Achievement("final", "THE STORY ENDS", "Clear the final gate.", 400, { it.finalCleared }),
        Achievement("endless10", "DEEP DIVER", "Reach depth 10 in the Endless Trial.", 150, { it.endlessDepth >= 10 }),
        Achievement("daily7", "SEVEN DAYS", "Hold a 7-day daily challenge streak.", 150, { it.dailyStreak >= 7 }),
        Achievement("kills100", "CENTURION", "Slay 100 foes.", 100, { it.totalKills >= 100 }),
        // 2.19: the gap pass gave the systems that had no award of their own one each.
        Achievement("relic8", "RELIC HUNTER", "Hold all eight relics.", 250, { it.relics.size >= Relics.list.size }),
        Achievement("all_50", "GATE WALKER", "Clear all 50 world stages.", 300, { (1..50).all { id -> id in it.completed } }),
        Achievement("enchanted", "GOLDEN EDGE", "Forge the enchanted Master Sword.", 300, { it.masterEnchanted }),
        Achievement("ngplus", "SECOND CYCLE", "Start New Game+.", 200, { it.ngPlus }),
        Achievement("bestiary_all", "ECOLOGIST", "Meet every enemy in the Bestiary.", 250, { EnemyKind.all.all { k -> it.seenEnemies.contains(k.key()) } }),
        Achievement("lore_all", "ARCHIVIST", "Unlock every entry in the Story Log.", 200, { Lore.entries.all { e -> e.unlocked(it) } }),
        Achievement("endless20", "DEPTH TWENTY", "Reach depth 20 in the Endless Trial.", 300, { it.endlessDepth >= 20 }),
        Achievement("daily30", "THIRTY DAYS", "Hold a 30-day daily challenge streak.", 400, { it.dailyStreak >= 30 }),
        Achievement("kills1000", "SLAYER", "Slay 1,000 foes.", 250, { it.totalKills >= 1000 })
    )

    fun newlyUnlocked(save: SaveData): List<Achievement> = list.filter { it.id !in save.unlockedAch && it.check(save) }

    fun rewardOf(id: String): Int = list.firstOrNull { it.id == id }?.coins ?: 0
}

data class LoreEntry(val id: String, val title: String, val body: String, val unlocked: (SaveData) -> Boolean)

object Lore {
    val entries: List<LoreEntry> = listOf(
        LoreEntry(
            "awake", "THE AWAKENING",
            "VESPER found you at the edge of the Ashen Gate. The System had chosen a hunter, and a hunter needs a trial. Five worlds, five keys, one blade to start with.",
            { true }
        ),
        LoreEntry(
            "vesper", "VESPER'S TRIALS",
            "VESPER speaks for the System, or so he says. Every trial he offers is a gate: clear the stage, slay the marked foes, return and claim the reward. He never once opened a gate himself.",
            { it.completed.isNotEmpty() || it.loginCount > 1 }
        ),
        LoreEntry(
            "blade_ashen", "THE ASHEN FANG",
            "The first blade. Teal lightning runs along the edge. It was made for the Ashen Gate, whose stone sentinels were carved to fear it.",
            { it.swords.any { s -> s.id == "ashen" } }
        ),
        LoreEntry(
            "blade_forest", "THE FOREST BLADE",
            "Cut from the heart-root of the Sunken Forest. Nature answers it: the drowned shrines' guardians resist their own element but break before the living edge.",
            { it.swords.any { s -> s.id == "forest" } || it.worldCleared(1) }
        ),
        LoreEntry(
            "blade_flame", "THE FLAME EDGE",
            "Quenched in the lava river of the Flame Crags. Fire is its craft, and the Ember Golem and the Magma Tyrant cannot burn what is already burning.",
            { it.swords.any { s -> s.id == "flame" } || it.worldCleared(2) }
        ),
        LoreEntry(
            "blade_frost", "THE FROST FANG",
            "Cold enough to silence the Frozen Ruins. Water is its craft; the Winter Sovereign's court is made of it.",
            { it.swords.any { s -> s.id == "frost" } || it.worldCleared(3) }
        ),
        LoreEntry(
            "blade_shadow", "THE SHADOW REAVER",
            "The Shadow Citadel's own edge, turned against its throne. Ground and lightning answer it, and the Citadel's champions are made of lightning.",
            { it.swords.any { s -> s.id == "shadow" } || it.worldCleared(4) }
        ),
        LoreEntry(
            "master", "THE MASTER SWORD",
            "Not a gift. A merge: every blade kept, every blade whole. The master who holds all five can forge them into one, and if every track of every blade was tempered, the blade is enchanted gold.",
            { it.masterSword }
        ),
        LoreEntry(
            "betrayal", "THE BETRAYAL",
            "At the hall of World III, level 5, VESPER stopped pretending. The gates were never trials. They were a harvest, and the System's emissary was its blade. He vanished into the dark with the third key's promise and left you the rest.",
            { it.betrayalSeen }
        ),
        LoreEntry(
            "engraving_1", "ENGRAVING: THE GATE REMEMBERS",
            "Carved into the Ashen Gate's first arch: THE GATE REMEMBERS EVERYONE WHO FALLS HERE. The letters are older than the System's voice, and the stone has been repaired many times.",
            { it.worldCleared(0) }
        ),
        LoreEntry(
            "engraving_2", "ENGRAVING: THE ROOT THAT DRINKS",
            "Under the Sunken Forest's drowned shrine, roots wrap the engraving: THE ROOT DRINKS WHAT THE GATE FORGETS. The fog here tastes of iron.",
            { it.worldCleared(1) }
        ),
        LoreEntry(
            "engraving_3", "ENGRAVING: FIRE KEEPS NO SECRET",
            "Behind the lava fall of the Flame Crags: FIRE KEEPS NO SECRET, IT ONLY WAITS. The Crags were a forge once, and the Tyrant was its keeper.",
            { it.worldCleared(2) }
        ),
        LoreEntry(
            "engraving_4", "ENGRAVING: THE COLD HOLDS THE DOOR",
            "In the Frozen Ruins' deepest hall: THE COLD HOLDS THE DOOR THE FIVE WILL OPEN. Five crowns are carved beside it, one of them scratched out.",
            { it.worldCleared(3) }
        ),
        LoreEntry(
            "engraving_5", "ENGRAVING: THE FIRST HUNTER",
            "Inside the Shadow Citadel's throne: THE FIRST HUNTER WORE ALL FIVE CROWNS AND STILL THE GATE TOOK HIM. The last line was cut by a different hand: ASK VESPER.",
            { it.worldCleared(4) }
        ),
        LoreEntry(
            "final", "THE FIRST HUNTER",
            "Past the five crowns waits the First Hunter, and past him the truth about the System. The story ends at the final gate; the Endless Trial is what the gate does when no story is left to tell.",
            { it.finalCleared }
        ),
        LoreEntry(
            "endless", "THE ENDLESS TRIAL",
            "A gate with no bottom. Every depth is the same five worlds folded into one arena, and every depth hits harder. Nothing is kept but the record.",
            { it.endlessDepth > 0 }
        )
    )
}

fun bestiaryTip(k: EnemyKind): String = when (k) {
    EnemyKind.SLIME -> "Slow hopper. Easy coins early; pop it before it lands on you."
    EnemyKind.BONE -> "Walks straight at you and speeds up up close. Hit and step back."
    EnemyKind.WRAITH -> "Hovers and spits shots. Jump the shots, close in, and cut it down."
    EnemyKind.WARDEN -> "Mini boss. Slams the floor when you stand close; strike while it recovers."
    EnemyKind.HOUND -> "Mini boss. Lunges in pairs; keep moving sideways and punish the landing."
    EnemyKind.COLOSSUS -> "World boss. Weak to LIGHTNING; its ground body shrugs off GROUND blades."
    EnemyKind.VINE -> "Rooted walker. Short reach, steady pace; a clean duel."
    EnemyKind.BOG -> "Flying bog-spirit. Kite its shots and attack from below when it dips."
    EnemyKind.BEAST -> "Charges across the ground. Jump over the rush and hit it from behind."
    EnemyKind.ROOT_WARDEN -> "Mini boss. Water body, weak to NATURE. Slow swings, so circle it."
    EnemyKind.MARSH_HYDRA -> "Mini boss. Fires three-way shots; keep moving in one direction."
    EnemyKind.DROWNED_OVERLORD -> "World boss. Weak to NATURE; summons slimes and fires waves."
    EnemyKind.IMP -> "Quick hopper. Punish it the moment it lands."
    EnemyKind.MAGMA_HOUND -> "Fast charger. Bait the charge into a wall, then hit it."
    EnemyKind.ASH_ARCHER -> "Shoots from range and backs off when close. Rush it down."
    EnemyKind.EMBER_GOLEM -> "Mini boss. Fire body, weak to WATER. Ground waves are best jumped."
    EnemyKind.TWIN_ASH -> "Mini boss. Leaping twin blades; stay grounded and strike on the landing."
    EnemyKind.MAGMA_TYRANT -> "World boss. Weak to WATER; lava pillars and waves, so keep jumping."
    EnemyKind.FROST -> "Flying ice spirit. Shootable, fragile; cut it out of the air."
    EnemyKind.ICE_GOLEM -> "Tanky walker. Ground waves hit at range; block by jumping."
    EnemyKind.SNOW_STALKER -> "The fastest charge in the Ruins. Wait for it to hit a wall."
    EnemyKind.GLACIAL_SENTINEL -> "Mini boss. Water body, weak to FIRE. Slow, heavy, and predictable."
    EnemyKind.FROZEN_TWIN -> "Mini boss. Twin leaper; keep your distance and punish the recovery."
    EnemyKind.WINTER_SOVEREIGN -> "World boss. Weak to FIRE; spikes, blizzards and charges."
    EnemyKind.SHADOW_KNIGHT -> "Armoured walker. Hits hard, so trade only one swing at a time."
    EnemyKind.VOID_CASTER -> "Hovers and casts homing bolts. Kill it first."
    EnemyKind.NIGHT_HOUND -> "Fast charger in the dark. Use its charge to get behind it."
    EnemyKind.SHADOW_CHAMPION -> "Mini boss. Lightning body, weak to GROUND. Leaps and lands hard."
    EnemyKind.CITADEL_KEEPER -> "Mini boss. Lightning body, weak to GROUND. Ground waves and slow swings."
    EnemyKind.SHADOW_WARLORD -> "World boss. Weak to GROUND; teleports and pillar strikes."
    EnemyKind.VESPER -> "The traitor. Weak to LIGHTNING; teleports, charges and slams. Punish his pauses."
    EnemyKind.FINAL -> "The First Hunter. No element answers him; learn the pattern and take the exposed core."
    else -> "Study its pattern; every enemy leaves an opening."
}

data class DailyModifier(
    val id: String,
    val name: String,
    val desc: String,
    val jumpMul: Float = 1f,
    val coinMul: Float = 1f,
    val dmgTakenMul: Float = 1f,
    val hpMul: Float = 1f
)

object Daily {
    const val ID = 901
    const val SEED_BASE = 500000L
    const val WEEKLY_TARGET = 60
    const val WEEKLY_REWARD = 300

    // 2.3: the daily is a hand-built stage (one of 7 fixed layouts by date) with a
    // rotating modifier, no longer a seeded copy of a normal level.
    val modifiers: List<DailyModifier> = listOf(
        DailyModifier("lowgrav", "LOW GRAVITY", "Jump 22% higher. Gaps feel shorter.", jumpMul = 1.22f),
        DailyModifier("gold", "GOLD RUSH", "Coins from kills and chests are doubled.", coinMul = 2f),
        DailyModifier("glass", "GLASS HEARTS", "You take 50% more damage.", dmgTakenMul = 1.5f),
        DailyModifier("iron", "IRON FOES", "Enemy health +25%, kill coins +25%.", hpMul = 1.25f, coinMul = 1.25f),
        DailyModifier("frenzy", "FRENZY", "Foes hit 30% harder, kill coins +50%.", dmgTakenMul = 1.3f, coinMul = 1.5f)
    )

    fun modFor(name: String): DailyModifier = modifiers.firstOrNull { it.name == name } ?: modifiers[0]

    fun layoutIndex(seed: Long): Int = ((((seed - SEED_BASE) % 7) + 7) % 7).toInt() % 7

    private fun dayOf(dateKey: String): Long {
        return try {
            LocalDate.parse(dateKey).toEpochDay()
        } catch (e: Exception) {
            0L
        }
    }

    fun specFor(dateKey: String): LevelSpec {
        val d = dayOf(dateKey)
        val w = (((d % 5) + 5) % 5).toInt()
        val layout = (((d % 7) + 7) % 7).toInt()
        val mi = (((d / 7) % modifiers.size + modifiers.size) % modifiers.size).toInt()
        val mod = modifiers[mi]
        return LevelSpec(
            id = ID, world = w, num = layout + 1,
            title = "Daily: " + mod.name, kind = LevelKind.NORMAL,
            rarity = QuestRarity.EPIC, length = 2600f,
            hpMul = 1.10f + 0.05f * (((d % 15) + 15) % 15).toInt().toFloat(),
            dmg = 12 + (((d % 5) + 5) % 5).toInt(),
            seed = SEED_BASE + d, boss = null, dailyMod = mod.name
        )
    }

    fun doneToday(save: SaveData, today: String): Boolean = save.dailyLastClear == today

    fun rewardForStreak(streak: Int): Int = 150 + 25 * min(streak, 10)

    fun onCleared(ctl: AppController) {
        val save = ctl.save
        val today = ctl.todayKey()
        if (save.dailyLastClear == today) return
        val yest = try {
            LocalDate.parse(today).minusDays(1).toString()
        } catch (e: Exception) {
            ""
        }
        save.dailyStreak = if (save.dailyLastClear == yest) save.dailyStreak + 1 else 1
        save.dailyLastClear = today
        save.dailyDate = today
        val reward = rewardForStreak(save.dailyStreak)
        save.coins += reward
        ctl.notifyToast("DAILY CLEARED  +" + reward + " COINS  ·  STREAK " + save.dailyStreak)
    }

    fun weekKey(dateKey: String): String {
        return try {
            val d = LocalDate.parse(dateKey)
            val week = (d.dayOfYear + 6) / 7
            d.year.toString() + "-W" + week
        } catch (e: Exception) {
            "W"
        }
    }

    fun ensureWeek(save: SaveData, today: String) {
        val wk = weekKey(today)
        if (save.weeklyKey != wk) {
            save.weeklyKey = wk
            save.weeklyKills = 0
            save.weeklyClaimed = false
        }
    }

    fun addKills(ctl: AppController, n: Int) {
        if (n <= 0) return
        val save = ctl.save
        ensureWeek(save, ctl.todayKey())
        if (save.weeklyClaimed) return
        val before = save.weeklyKills
        save.weeklyKills = (before + n).coerceAtMost(WEEKLY_TARGET)
        if (before < WEEKLY_TARGET && save.weeklyKills >= WEEKLY_TARGET) {
            save.weeklyClaimed = true
            save.coins += WEEKLY_REWARD
            ctl.notifyToast("WEEKLY HUNT CLEARED  +" + WEEKLY_REWARD + " COINS")
        }
    }
}

fun endlessRank(depth: Int): String = when {
    depth >= 20 -> "SSS"
    depth >= 15 -> "SS"
    depth >= 10 -> "S"
    depth >= 6 -> "A"
    depth >= 4 -> "B"
    depth >= 2 -> "C"
    else -> "D"
}

data class NgTier(val id: String, val label: String, val hpMul: Float, val dmgMul: Float, val coinMul: Float)

object NgPlus {
    val tiers: List<NgTier> = listOf(
        NgTier("easy", "EASY", 1.2f, 1.1f, 1.2f),
        NgTier("normal", "NORMAL", 1.5f, 1.3f, 1.5f),
        NgTier("hard", "HARD", 2.0f, 1.6f, 2.0f),
        NgTier("expert", "EXPERT", 2.6f, 2.0f, 2.6f),
        NgTier("impossible", "IMPOSSIBLE", 3.5f, 2.5f, 3.5f)
    )

    fun byId(id: String): NgTier = tiers.firstOrNull { it.id == id } ?: tiers[1]

    fun isValid(id: String): Boolean = tiers.any { it.id == id }
}
