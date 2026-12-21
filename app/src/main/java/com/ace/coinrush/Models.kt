package com.ace.coinrush

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

const val WORLD_W = 960f
const val VIEW_H = 540f
const val GROUND_Y = 470f
const val TILE = 48f

enum class Screen { MENU, CHAR_SELECT, WORLDS, HUB, INVENTORY, SHOP, TEXT, ANIM, GAME, SETTINGS, LORE, BESTIARY, ACHIEVEMENTS, RECORDS }

enum class LevelKind { NORMAL, MINI, BOSS, FINAL }

// The five elements a blade can carry and a boss can be made of.
enum class Elem(val label: String, val tint: Long) {
    NONE("NONE", 0xFF8FA3A8),
    LIGHTNING("LIGHTNING", 0xFF59F2DE),
    NATURE("NATURE", 0xFF57E389),
    FIRE("FIRE", 0xFFFF7A3C),
    WATER("WATER", 0xFF7AD7FF),
    GROUND("GROUND", 0xFFCBA36B)
}

enum class QuestRarity(val label: String, val color: Long, val coinMul: Float) {
    COMMON("Common", 0xFF9AA7B0, 1.0f),
    UNCOMMON("Uncommon", 0xFF57E389, 1.2f),
    RARE("Rare", 0xFF4FA8FF, 1.5f),
    EPIC("Epic", 0xFFB07CFF, 1.8f),
    LEGENDARY("Legendary", 0xFFFFB84D, 2.6f),
    MYTHIC("Mythic", 0xFFFF5C7A, 3.6f)
}

data class Line(val who: String, val text: String, val color: Long = 0xFF35E0C8, val right: Boolean = false)

data class CharSpec(
    val id: String,
    val name: String,
    val role: String,
    val hp: Int,
    val speed: Float,
    val jump: Float,
    val dmg: Float,
    val atkCd: Float,
    val passive: String,
    val weakness: String,
    val c1: Long,
    val c2: Long,
    val favoured: List<Int>,
    val weakWorlds: List<Int>,
    val dmgTakenMul: Float = 1f,
    val reachMul: Float = 1f,
    val lifesteal: Float = 0f,
    val burn: Boolean = false,
    val crit: Float = 0f,
    val doubleJump: Boolean = false,
    val knockbackMul: Float = 1f
)

data class WorldSpec(
    val id: Int,
    val roman: String,
    val name: String,
    val tagline: String,
    val bg1: Long,
    val bg2: Long,
    val accent: Long,
    val stone: Long,
    val stoneTop: Long,
    val glow: Long
)

data class SwordSpec(
    val id: String,
    val name: String,
    val world: Int,
    val base: Float,
    val desc: String,
    val color: Long,
    val elem: Elem = Elem.NONE
)

data class RelicSpec(
    val id: String,
    val name: String,
    val effect: String,
    val desc: String,
    val color: Long
)

data class LevelSpec(
    val id: Int,
    val world: Int,
    val num: Int,
    val title: String,
    val kind: LevelKind,
    val rarity: QuestRarity,
    val length: Float,
    val hpMul: Float,
    val dmg: Int,
    val seed: Long,
    val boss: String?,
    val dailyMod: String = ""
)

data class Quest(
    val id: String,
    val rarity: QuestRarity,
    val levelId: Int,
    val title: String,
    val desc: String,
    val killTarget: Int,
    val clearTarget: Boolean,
    val rewardCoins: Int,
    val rewardHp: Int,
    val rewardDmg: Float,
    val relic: String?,
    val rewardLine: String
)

data class SwordInst(var id: String, var tier: Int)

class SaveData {
    var character: String = "shadow"
    var charChosen: Boolean = false
    var unlockedLevel: Int = 1
    val completed: MutableSet<Int> = mutableSetOf()
    var coins: Int = 0
    var keys: Int = 0
    var keysMask: Int = 0
    val swords: MutableList<SwordInst> = mutableListOf(SwordInst("ashen", 0))
    var activeSword: Int = 0
    var discardedOld: Boolean = false
    var loginCount: Int = 0
    var lastLogin: String = ""
    var todayLogins: Int = 0
    var mythicAt: Int = 0
    var mythicReady: Boolean = false
    var activeQuest: String = ""
    var questProgress: Int = 0
    val doneQuests: MutableSet<String> = mutableSetOf()
    val relics: MutableList<String> = mutableListOf()
    var equippedRelic: String = ""
    var claimQuest: String = ""
    val seenSwordCuts: MutableSet<Int> = mutableSetOf()
    var bonusHp: Int = 0
    var bonusDmg: Float = 0f
    var seenIntro: Boolean = false
    var totalKills: Int = 0
    // 2.20: lifetime play time and deaths, shown on Records
    var playSeconds: Int = 0
    var totalDeaths: Int = 0
    // Upgrades belong to one blade: key is "swordId:trackId".
    val upg: MutableMap<String, Int> = mutableMapOf()
    val bestTimes: MutableMap<Int, Float> = mutableMapOf()
    val attempts: MutableMap<Int, Int> = mutableMapOf()
    val bestCoins: MutableMap<Int, Int> = mutableMapOf()
    val seenIntros: MutableSet<Int> = mutableSetOf()
    val seenBossIntros: MutableSet<Int> = mutableSetOf()
    var betrayalSeen: Boolean = false
    var betrayalPending: Boolean = false
    var finalCleared: Boolean = false
    var endingSeen: Boolean = false
    var endingPending: Boolean = false
    var masterSword: Boolean = false
    var masterEnchanted: Boolean = false
    var endlessDepth: Int = 0
    var lastLevel: Int = 0
    // 2.2 settings, progress records and meta screens
    var soundOn: Boolean = true
    var musicOn: Boolean = true
    var leftHanded: Boolean = false
    var btnScale: Float = 1f
    var vibrate: Boolean = true
    var reduceFlash: Boolean = false
    var tutorialDone: Boolean = false
    val bestScores: MutableMap<Int, Int> = mutableMapOf()
    val seenEnemies: MutableSet<String> = mutableSetOf()
    val unlockedAch: MutableSet<String> = mutableSetOf()
    var dailyDate: String = ""
    var dailyStreak: Int = 0
    var dailyLastClear: String = ""
    var weeklyKey: String = ""
    var weeklyKills: Int = 0
    var weeklyClaimed: Boolean = false
    var flagHitlessBoss: Boolean = false
    var flagCombo5: Boolean = false
    var ngPlus: Boolean = false
    var ngDifficulty: String = "normal"
    // 2.3: volume, palette, shake, language, records, controller map
    var sfxVol: Float = 1f
    var musicVol: Float = 1f
    var colorBlind: Boolean = false
    var assistMode: Boolean = false
    var shakeScale: Float = 1f
    var lang: String = "en"
    val bestCombos: MutableMap<Int, Int> = mutableMapOf()
    val dailyLog: MutableList<String> = mutableListOf()
    var ctrlJump: Int = 96
    var ctrlAttack: Int = 99
    var ctrlSprint: Int = 97
    var ctrlPause: Int = 108
    var ctrlLeft: Int = 21
    var ctrlRight: Int = 22
    var ctrlArt: Int = 100

    fun activeSwordId(): String {
        if (activeSword < 0 && masterSword) return "master"
        val inst = swords.getOrNull(activeSword) ?: swords.firstOrNull()
        return inst?.id ?: "ashen"
    }

    fun tier(sword: String, track: String): Int = upg[sword + ":" + track] ?: 0

    fun setTier(sword: String, track: String, value: Int) {
        upg[sword + ":" + track] = value.coerceIn(0, Content.MAX_UPG)
    }

    fun hasAllSwords(): Boolean = swords.size >= 5

    // The forge still talks in the three original tracks; each one now writes to the
    // blade in hand, so no screen had to change to become per-sword.
    var upgDmg: Int
        get() = Swords.tierOf(this, activeSwordId(), "edge")
        set(v) {
            setTier(activeSwordId(), "edge", v)
        }

    var upgSpd: Int
        get() = Swords.tierOf(this, activeSwordId(), "draw")
        set(v) {
            setTier(activeSwordId(), "draw", v)
        }

    var upgRng: Int
        get() = Swords.tierOf(this, activeSwordId(), "reach")
        set(v) {
            setTier(activeSwordId(), "reach", v)
        }

    fun attemptsOf(id: Int): Int = attempts[id] ?: 0

    // Stars come from clearing a stage on the first try; a stage that was only attempted
    // has none (2.3 showed three stars for a single failed try on Records and the world path).
    fun starsOf(id: Int): Int = if (id in completed) MapContent.stars(attemptsOf(id)) else 0

    fun worldCleared(w: Int): Boolean = (w * 10 + 10) in completed

    fun hasKey(w: Int): Boolean = (keysMask and (1 shl w)) != 0

    fun keyCount(): Int = Integer.bitCount(keysMask and 0x1F)
}

data class RectX(val x: Float, val y: Float, val w: Float, val h: Float)

fun clampf(v: Float, a: Float, b: Float): Float = max(a, min(b, v))

fun moveToward(cur: Float, target: Float, step: Float): Float {
    if (cur < target) return min(cur + step, target)
    if (cur > target) return max(cur - step, target)
    return target
}

fun dist(ax: Float, ay: Float, bx: Float, by: Float): Float {
    val dx = ax - bx
    val dy = ay - by
    return sqrt(dx * dx + dy * dy)
}

fun aabb(cx: Float, by: Float, w: Float, h: Float, s: RectX): Boolean {
    return cx + w * 0.5f > s.x && cx - w * 0.5f < s.x + s.w && by > s.y && by - h < s.y + s.h
}

fun fmt1(v: Float): String = String.format(java.util.Locale.US, "%.1f", v)

fun fmt2(v: Float): String = String.format(java.util.Locale.US, "%.2f", v)
