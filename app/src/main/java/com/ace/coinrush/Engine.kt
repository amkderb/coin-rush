package com.ace.coinrush

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Random
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class GameState { PLAY, PAUSED, DEAD, CLEARED }

// 2.19: Sword Art, the combo meter ultimate. Land ART_MAX hits to fill the gauge,
// then tap ART (or press the bound key) for a wide elemental burst.
const val ART_MAX = 8

class Enemy(
    val kind: EnemyKind,
    var x: Float,
    var y: Float,
    var hp: Float,
    var maxHp: Float,
    var dmg: Int,
    var coins: Int,
    val index: Int,
    var homeX: Float,
    var homeY: Float
) {
    var dir: Int = -1
    var vx: Float = 0f
    var vy: Float = 0f
    var onGround: Boolean = false
    var flash: Float = 0f
    var state: Int = 0
    var timer: Float = 1.5f
    var phase: Int = 0
    var vuln: Float = 0f
    var burn: Float = 0f
    var burnTick: Float = 0f
    var hitId: Int = -1
    var alive: Boolean = true
    var active: Boolean = false
    var shootCd: Float = 1.4f
    var hitWall: Boolean = false
    var slamCount: Int = 1
    var actionCount: Int = 0
    var hitT: Float = 0f
    var walkT: Float = 0f
    var introT: Float = 0f
    var stuckT: Float = 0f
    var throwCd: Float = 3.5f
    var stunT: Float = 0f
    var rootT: Float = 0f
    var chillT: Float = 0f
    var enraged: Boolean = false
}

class Breakable(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val maxHp: Float,
    val chest: Boolean = false,
    val secret: Boolean = false
) {
    var hp: Float = maxHp
    var alive: Boolean = true
    var flash: Float = 0f
}

class Coin(var x: Float, var y: Float, var vx: Float, var vy: Float, var value: Int) {
    var alive: Boolean = true
    var age: Float = 0f
}

class Shot(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var r: Float,
    var dmg: Int,
    var life: Float = 4f,
    var ground: Boolean = false,
    var kind: Int = 0
)

class Particle(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, var maxLife: Float, var size: Float, var color: Long, var gravity: Float = 0f)

class FloatText(val x: Float, var y: Float, val text: String, val color: Long, val crit: Boolean, var life: Float, val maxLife: Float)

class CoinFly(val x: Float, val y: Float, var age: Float)

class RingFx(val x: Float, val y: Float, val r0: Float, val r1: Float, var life: Float, val maxLife: Float, val color: Long, val width: Float)

class Corpse(val kind: EnemyKind, val x: Float, val y: Float, val dir: Int, val phase: Int, var life: Float, val maxLife: Float, val color: Long, val accent: Long)

class SpawnDef(val kind: EnemyKind, val x: Float, val y: Float, val hpMul: Float, val dmg: Int, val coins: Int, val triggerX: Float = -1f)

class ThrownPlat(
    val w: Float,
    val h: Float,
    var x: Float,
    var y: Float,
    val homeX: Float,
    val homeY: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var rot: Float = 0f,
    var state: Int = 0,
    var timer: Float = 0.75f,
    var hitPlayer: Boolean = false,
    val dmg: Int = 10
)

class GameEngine(val ctl: AppController, val spec: LevelSpec) {
    var tick by mutableIntStateOf(0)
    var state by mutableStateOf(GameState.PLAY)
    val world = Content.world(spec.world)
    val ch = Content.char(ctl.save.character)
    val relic: RelicSpec? = Relics.bySaveName(ctl.save.equippedRelic)
    var reviveUsed = false
    var relicGot = ""
    val rnd = Random(spec.seed + 99)

    val solids = ArrayList<RectX>()
    val hazards = ArrayList<RectX>()
    val checkpoints = ArrayList<Float>()
    val spawns = ArrayList<SpawnDef>()
    val enemies = ArrayList<Enemy>()
    val pendingAdds = ArrayList<Enemy>()
    val coins = ArrayList<Coin>()
    val shots = ArrayList<Shot>()
    val thrown = ArrayList<ThrownPlat>()
    val particles = ArrayList<Particle>()
    val fxRnd = Random(spec.seed * 31L + 17L)
    val floatTexts = ArrayList<FloatText>()
    val coinFlies = ArrayList<CoinFly>()
    val rings = ArrayList<RingFx>()
    val corpses = ArrayList<Corpse>()
    val breakables = ArrayList<Breakable>()
    var maxCombo = 0
    var combo = 0
    var comboT = 0f
    var score = 0
    var hitCount = 0
    var relicProc = ""
    var relicProcT = 0f
    var hitStop = 0f
    var tutorialStep = 0
    var endlessBonus = 0
    var pSquash = 0f
    var pFlash = 0f
    var hpPulse = 0f
    var bossIntroT = 0f
    var bossPhaseT = 0f
    var checkpointFxIdx = -1
    var checkpointFxT = 0f
    var addIndex = 0

    var levelW = spec.length
    var exitX = spec.length - 84f
    var bossTriggerX = -1f
    var arenaLockX = 0f
    var camFocus = 150f
    var time = 0f
    // 2.20: lifetime play time is counted in whole seconds while the run is live
    private var playAcc = 0f
    private var playSaveAcc = 0
    var kills = 0
    var coinsRun = 0
    var boss: Enemy? = null
    var bossDead = false
    var bossDeathTimer = 0f
    var keyGiven = false
    var keysGot = 0
    var swordGot = ""
    var completed = false
    var hitFlash = 0f
    var shake = 0f
    var msg = ""
    var msgTimer = 0f
    var msgColor = 0xFF35E0C8
    var questDoneLine = ""
    var questTitleDone = ""
    var checkpointX = 130f
    var checkpointIdx = -1
    var deadAtCheckpoint: Set<Int> = emptySet()
    var fallCount = 0

    var rush: List<EnemyKind> = emptyList()
    var rushIdx = 0
    var awaitingRush = false

    var px = 130f
    var py = GROUND_Y
    var pvx = 0f
    var pvy = 0f
    var pOnGround = true
    var facing = 1
    var jumps = 0
    var coyote = 0f
    var hp = 100f
    var hpMax = 100f
    var invuln = 0f
    var atkTimer = 0f
    var atkCd = 0f
    var swingId = 0
    var swingAge = 1f
    var walkAnim = 0f
    var stun = 0f

    var inLeft = false
    var inRight = false
    var inSprint = false
    var inAttack = false
    var jumpQueued = false
    // 2.3: controller stick, daily modifiers, true final boss
    var padX = 0f
    var trueFinal = false
    var modJumpMul = 1f
    var modCoinMul = 1f
    var modDmgTakenMul = 1f
    var modHpMul = 1f
    var sprintSfxCd = 0f
    var artMeter = 0
    var artQueued = false
    var artCd = 0f
    var artFlash = 0f

    init {
        hpMax = ((ch.hp + ctl.save.bonusHp).toFloat() * (if (relic?.id == "forest") 1.25f else 1f)).coerceAtLeast(1f)
        hp = hpMax
        if (spec.dailyMod.isNotEmpty()) {
            val dm = Daily.modFor(spec.dailyMod)
            modJumpMul = dm.jumpMul
            modCoinMul = dm.coinMul
            modDmgTakenMul = dm.dmgTakenMul
            modHpMul = dm.hpMul
        }
        trueFinal = ctl.save.ngPlus && (ctl.save.ngDifficulty == "expert" || ctl.save.ngDifficulty == "impossible")
        buildLevel()
        spawnEnemies()
    }

    fun equipped(): SwordInst? = ctl.save.swords.getOrNull(ctl.save.activeSword) ?: ctl.save.swords.firstOrNull()

    fun usingMaster(): Boolean = ctl.save.masterSword && ctl.save.activeSword < 0

    fun equippedSword(): SwordSpec {
        if (usingMaster()) return Content.sword("master")
        return Content.sword(equipped()?.id ?: "ashen")
    }

    fun swordId(): String = if (usingMaster()) "master" else (equipped()?.id ?: "ashen")

    fun swordDamage(): Float {
        val sid = swordId()
        var base = if (usingMaster()) {
            (if (ctl.save.masterEnchanted) 52f else 34f) * Swords.edgeMul(ctl.save, "master")
        } else {
            equippedSword().base * Swords.edgeMul(ctl.save, sid)
        }
        if (!usingMaster() && ctl.save.masterSword && ctl.save.masterEnchanted) base *= 1.1f
        val aff = if (spec.world in ch.favoured) 1.15f else 1f
        val ng = if (ctl.save.ngPlus) 1.25f else 1f
        return base * ch.dmg * (1f + ctl.save.bonusDmg) * aff * relicDamageMul() * ng
    }

    private fun relicDamageMul(): Float = if (relic?.id == "ember") 1.2f else 1f

    private fun relicDefenseMul(): Float = if (relic?.id == "colossus") 0.85f else 1f

    private fun relicCooldownMul(): Float = if (relic?.id == "frost") 0.85f else 1f

    private fun relicCoinMul(): Float = if (relic?.id == "shadow") 1.3f else 1f

    private fun hasDoubleJump(): Boolean = ch.doubleJump || relic?.id == "gale"

    fun attackCooldown(): Float = ch.atkCd * Swords.drawMul(ctl.save, swordId()) * relicCooldownMul()

    private fun ngTier(): NgTier? = if (ctl.save.ngPlus) NgPlus.byId(ctl.save.ngDifficulty) else null
    private fun ngHpMul(): Float = ngTier()?.hpMul ?: 1f
    private fun ngDmgMul(): Float = ngTier()?.dmgMul ?: 1f
    private fun ngCoinMul(): Float = ngTier()?.coinMul ?: 1f

    fun bossName(k: EnemyKind): String = if (trueFinal && k === EnemyKind.FINAL) "THE FIRST HUNTER - TRUE FORM" else k.title()

    // 2.19: Sword Art names and tint, driven by the blade in hand.
    fun artTint(): Long {
        val sid = swordId()
        if (sid == "master") return 0xFFFFE08A
        val el = Swords.elemOf(sid)
        return if (el == Elem.NONE) 0xFFFFE08A else el.tint
    }

    fun artName(): String = when (swordId()) {
        "ashen" -> "LIGHTNING ART: STORMCLEAVE"
        "forest" -> "NATURE ART: ROOTBURST"
        "flame" -> "FIRE ART: CINDER NOVA"
        "frost" -> "WATER ART: FROST TIDE"
        "shadow" -> "GROUND ART: QUAKE"
        else -> "MASTER ART: SYSTEM BREAK"
    }

    private fun addGround(x: Float, w: Float) {
        solids.add(RectX(x, GROUND_Y, w, 90f))
    }

    private fun addPlat(x: Float, y: Float, w: Float) {
        solids.add(RectX(x, y, w, 18f))
    }

    private fun buildLevel() {
        checkpoints.clear()
        spawns.clear()
        hazards.clear()
        breakables.clear()
        if (spec.id == Daily.ID) {
            buildDaily()
            return
        }
        when (spec.kind) {
            LevelKind.NORMAL -> buildNormal()
            LevelKind.MINI -> buildArena(false)
            LevelKind.BOSS -> buildArena(true)
            LevelKind.FINAL -> buildFinal()
        }
    }

    fun solidAt(x: Float, y: Float): Boolean {
        for (s in solids) {
            if (x >= s.x && x <= s.x + s.w && y >= s.y && y <= s.y + s.h) return true
        }
        return false
    }

    private fun safeY(x: Float, y: Float, h: Float): Float {
        var yy = y
        var guard = 0
        while (guard < 6 && solidAt(x, yy - h * 0.5f)) {
            var top = Float.MAX_VALUE
            for (s in solids) {
                if (x >= s.x && x <= s.x + s.w && yy - h * 0.5f >= s.y && yy - h * 0.5f <= s.y + s.h) top = min(top, s.y)
            }
            yy = if (top < Float.MAX_VALUE) top else yy - 40f
            guard++
        }
        return yy
    }

    private fun snapToGround(x: Float): Float {
        for (s in solids) {
            if (abs(s.y - GROUND_Y) < 1f && x >= s.x + 30f && x <= s.x + s.w - 30f) return x
        }
        var best = 130f
        var bestD = 99999f
        for (s in solids) {
            if (abs(s.y - GROUND_Y) < 1f) {
                val cc = s.x + s.w * 0.5f
                val d = abs(cc - x)
                if (d < bestD) {
                    bestD = d
                    best = clampf(x, s.x + 30f, s.x + s.w - 30f)
                }
            }
        }
        return best
    }

    private fun buildNormal() {
        addGround(0f, 540f)
        val segs = ArrayList<Pair<Float, Float>>()
        segs.add(0f to 540f)
        var x = 540f
        val endStart = levelW - 460f
        var safety = 0
        while (x < endStart - 140f && safety < 40) {
            safety++
            val gap = 62f + rnd.nextFloat() * 30f
            x += gap
            val segLen = 300f + rnd.nextFloat() * 260f
            val end = min(x + segLen, endStart)
            if (end - x < 130f) break
            addGround(x, end - x)
            segs.add(x to end)
            x = end
        }
        if (levelW - x > 10f) {
            val sx = max(x, endStart)
            addGround(sx, levelW - sx)
            segs.add(sx to levelW)
        }
        for (i in 1 until segs.size) {
            val sx = segs[i].first
            val ex = segs[i].second
            if (ex - sx > 280f && rnd.nextFloat() < 0.8f) {
                val pw = 110f + rnd.nextFloat() * 70f
                val pxx = sx + 50f + rnd.nextFloat() * max(10f, ex - sx - pw - 90f)
                val pyy = if (spec.num >= 3 && rnd.nextFloat() < 0.35f) 344f else 378f
                addPlat(pxx, pyy, pw)
            }
        }
        if (spec.world == 2 || spec.world == 4) {
            for (i in 1 until segs.size) {
                val sx = segs[i].first
                val ex = segs[i].second
                if (i % 2 == 0 && ex - sx > 260f) {
                    val hw = 70f + rnd.nextFloat() * 40f
                    val hx = sx + 70f + rnd.nextFloat() * max(10f, ex - sx - hw - 120f)
                    hazards.add(RectX(hx, GROUND_Y - 6f, hw, 12f))
                }
            }
        }
        checkpoints.add(snapToGround(levelW * 0.34f))
        checkpoints.add(snapToGround(levelW * 0.67f))
        val roster = MapContent.roster(spec.world)
        val count = MapContent.normalEnemyCount(spec.num)
        for (i in 0 until count) {
            val k = when {
                spec.num >= 4 && i % 4 == 3 -> roster[2]
                spec.num >= 2 && i % 2 == 1 -> roster[1]
                else -> roster[0]
            }
            val seg = segs[min(segs.size - 1, i + 1)]
            val gx = seg.first + 40f + rnd.nextFloat() * max(10f, seg.second - seg.first - 90f)
            if (k.ai == Ai.FLYER) {
                spawns.add(SpawnDef(k, gx, 300f, spec.hpMul, spec.dmg, 4 + spec.num / 3))
            } else {
                spawns.add(SpawnDef(k, gx, GROUND_Y, spec.hpMul, spec.dmg, 3 + rnd.nextInt(3) + spec.num / 3))
            }
        }
        buildExtras(segs)
        bossTriggerX = -1f
    }

    // Breakable blocks on the trail, plus two hidden rooms above the path with a chest in each.
    private fun buildExtras(segs: List<Pair<Float, Float>>) {
        if (segs.isEmpty()) return
        var blocks = 0
        var i = 1
        while (i < segs.size && blocks < 3) {
            val a = segs[i].first
            val b = segs[i].second
            if (b - a > 220f) {
                val bx = a + (b - a) * (0.35f + 0.3f * (blocks % 2))
                breakables.add(Breakable(bx, GROUND_Y - 42f, 36f, 42f, 2f, false, false))
                blocks++
            }
            i++
        }
        var rooms = 0
        var j = 1
        while (j < segs.size && rooms < 2) {
            val a = segs[j].first
            val b = segs[j].second
            if (b - a > 280f) {
                val cx = (a + b) * 0.5f
                var hasStep = false
                for (sol in solids) {
                    if (abs(sol.y - 378f) < 2f && sol.x < cx + 50f && sol.x + sol.w > cx - 50f) hasStep = true
                }
                if (!hasStep) addPlat(cx - 70f, 378f, 140f)
                addPlat(cx - 80f, 290f, 160f)
                breakables.add(Breakable(cx - 18f, 290f - 34f, 36f, 34f, 2f, true, rooms == 1))
                rooms++
                j += 2
            } else {
                j++
            }
        }
    }

    private fun buildArena(isBoss: Boolean) {
        addGround(0f, levelW)
        checkpoints.add(if (isBoss) 280f else 540f)
        when (spec.world) {
            1 -> {
                addPlat(700f, 384f, 190f)
                addPlat(980f, 336f, 160f)
                addPlat(1280f, 384f, 170f)
                hazards.add(RectX(880f, GROUND_Y - 6f, 150f, 12f))
                hazards.add(RectX(1330f, GROUND_Y - 6f, 130f, 12f))
            }
            2 -> {
                addPlat(640f, 366f, 170f)
                addPlat(900f, 312f, 150f)
                addPlat(1200f, 366f, 170f)
                hazards.add(RectX(830f, GROUND_Y - 6f, 330f, 12f))
            }
            3 -> {
                addPlat(620f, 392f, 120f)
                addPlat(810f, 320f, 120f)
                addPlat(1030f, 252f, 130f)
                addPlat(1250f, 320f, 120f)
                addPlat(1440f, 392f, 120f)
            }
            4 -> {
                var i = 0
                while (i < 5) {
                    addPlat(600f + i * 180f, 404f - i * 34f, 150f)
                    i++
                }
                hazards.add(RectX(920f, GROUND_Y - 6f, 170f, 12f))
            }
            else -> {
                addPlat(760f, 372f, 150f)
                addPlat(1060f, 330f, 130f)
                addPlat(1360f, 372f, 140f)
            }
        }
        val bossKind = MapContent.bossOf(spec)
        if (!isBoss) {
            val roster = MapContent.roster(spec.world)
            spawns.add(SpawnDef(roster[0], 340f, GROUND_Y, spec.hpMul, spec.dmg, 5))
            spawns.add(SpawnDef(roster[1], 470f, GROUND_Y, spec.hpMul, spec.dmg, 6))
        }
        val bx = if (isBoss) 1500f else 1380f
        val mul = if (isBoss) 1f else (1f + 0.12f * (spec.num - 8))
        val dmg = bossKind.dmg + (spec.num - 8) * 2 + spec.world
        bossTriggerX = if (isBoss) 700f else 720f
        arenaLockX = if (isBoss) 660f else 700f
        spawns.add(SpawnDef(bossKind, bx, GROUND_Y, mul, dmg, bossKind.coins, bossTriggerX))
    }

    private fun buildFinal() {
        addGround(0f, levelW)
        addPlat(520f, 360f, 130f)
        addPlat(900f, 316f, 120f)
        addPlat(1280f, 360f, 130f)
        addPlat(1660f, 316f, 120f)
        checkpoints.add(300f)
        rush = listOf(
            EnemyKind.COLOSSUS,
            EnemyKind.DROWNED_OVERLORD,
            EnemyKind.MAGMA_TYRANT,
            EnemyKind.WINTER_SOVEREIGN,
            EnemyKind.SHADOW_WARLORD,
            EnemyKind.VESPER,
            EnemyKind.FINAL
        )
        rushIdx = 0
        bossTriggerX = 430f
        arenaLockX = 380f
        val first = rush[0]
        spawns.add(SpawnDef(first, 1400f, GROUND_Y, 0.85f, 14 + spec.world, first.coins, bossTriggerX))
    }

    // 2.3: the daily stage is hand-built. Seven fixed layouts, one per weekday slot,
    // picked by the date seed; no random geometry and no boss.
    private fun buildDaily() {
        levelW = spec.length
        exitX = levelW - 84f
        val layout = Daily.layoutIndex(spec.seed)
        val r = MapContent.roster(spec.world)
        val hs = spec.hpMul
        when (layout) {
            0 -> {
                addGround(0f, 520f); addGround(620f, 520f); addGround(1200f, 420f); addGround(1690f, 910f)
                addPlat(560f, 380f, 120f); addPlat(930f, 330f, 140f); addPlat(1140f, 372f, 130f); addPlat(2090f, 350f, 150f)
                checkpoints.add(760f); checkpoints.add(1850f)
                spawns.add(SpawnDef(r[0], 320f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 700f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 1350f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[0], 2050f, GROUND_Y, hs, spec.dmg, 5))
            }
            1 -> {
                addGround(0f, 480f); addGround(600f, 460f); addGround(1140f, 300f); addGround(1520f, 420f); addGround(2020f, 580f)
                addPlat(470f, 390f, 140f); addPlat(880f, 340f, 130f); addPlat(1600f, 350f, 140f); addPlat(2260f, 360f, 130f)
                checkpoints.add(700f); checkpoints.add(2120f)
                spawns.add(SpawnDef(r[0], 280f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 720f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 1200f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[0], 1650f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[1], 2300f, GROUND_Y, hs, spec.dmg, 6))
            }
            2 -> {
                addGround(0f, 420f); addGround(540f, 380f); addGround(1030f, 340f); addGround(1480f, 300f); addGround(1900f, 700f)
                addPlat(1510f, 360f, 130f); addPlat(1740f, 320f, 130f); addPlat(2060f, 360f, 140f); addPlat(2280f, 310f, 140f)
                checkpoints.add(620f); checkpoints.add(2000f)
                spawns.add(SpawnDef(r[0], 300f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 600f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[1], 1100f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 1550f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[2], 2150f, GROUND_Y, hs, spec.dmg, 6))
            }
            3 -> {
                addGround(0f, 600f); addGround(730f, 360f); addGround(1210f, 380f); addGround(1710f, 320f); addGround(2150f, 450f)
                addPlat(640f, 350f, 120f); addPlat(1150f, 340f, 120f); addPlat(1630f, 330f, 120f); addPlat(2380f, 360f, 140f)
                checkpoints.add(840f); checkpoints.add(1800f)
                spawns.add(SpawnDef(r[0], 300f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 500f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 900f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[0], 1300f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 1800f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[1], 2250f, GROUND_Y, hs, spec.dmg, 6))
            }
            4 -> {
                addGround(0f, 460f); addGround(580f, 340f); addGround(1040f, 300f); addGround(1460f, 360f); addGround(1940f, 660f)
                addPlat(470f, 360f, 120f); addPlat(860f, 330f, 130f); addPlat(1400f, 340f, 140f); addPlat(1990f, 360f, 150f); addPlat(2200f, 330f, 130f); addPlat(2400f, 360f, 120f)
                checkpoints.add(700f); checkpoints.add(2050f)
                spawns.add(SpawnDef(r[0], 280f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 660f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 1100f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[0], 1500f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[1], 2100f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[2], 2320f, GROUND_Y, hs, spec.dmg, 6))
            }
            5 -> {
                addGround(0f, 700f); addGround(830f, 320f); addGround(1280f, 340f); addGround(1700f, 300f); addGround(2130f, 470f)
                addPlat(720f, 360f, 130f); addPlat(1050f, 380f, 120f); addPlat(1290f, 340f, 130f); addPlat(1670f, 320f, 130f); addPlat(2280f, 350f, 140f)
                checkpoints.add(600f); checkpoints.add(1820f)
                spawns.add(SpawnDef(r[0], 300f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 420f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 950f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[2], 1350f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[0], 1800f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[2], 2250f, GROUND_Y, hs, spec.dmg, 6))
            }
            else -> {
                addGround(0f, 500f); addGround(640f, 420f); addGround(1120f, 340f); addGround(1540f, 360f); addGround(1980f, 620f)
                addPlat(520f, 380f, 140f); addPlat(700f, 350f, 130f); addPlat(1000f, 330f, 130f); addPlat(1500f, 360f, 140f); addPlat(1820f, 330f, 130f); addPlat(2240f, 360f, 140f)
                checkpoints.add(760f); checkpoints.add(2060f)
                spawns.add(SpawnDef(r[0], 280f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[1], 700f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 800f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[0], 1250f, GROUND_Y, hs, spec.dmg, 5))
                spawns.add(SpawnDef(r[2], 1690f, GROUND_Y, hs, spec.dmg, 6))
                spawns.add(SpawnDef(r[1], 2200f, GROUND_Y, hs, spec.dmg, 6))
            }
        }
        bossTriggerX = -1f
    }

    private fun spawnEnemies() {
        enemies.clear()
        boss = null
        for ((i, s) in spawns.withIndex()) {
            if (i in deadAtCheckpoint) continue
            val sy = if (s.kind.ai == Ai.FLYER || s.kind.ai == Ai.CASTER) s.y else safeY(s.x, s.y, s.kind.h)
            val ehp = s.kind.hp * s.hpMul * ngHpMul() * modHpMul
            val e = Enemy(
                s.kind, s.x, sy, ehp, ehp, (s.dmg * ngDmgMul()).toInt(),
                max(1, (s.coins * spec.rarity.coinMul * ngCoinMul()).toInt()), i, s.x, sy
            )
            e.active = s.triggerX < 0f
            if (s.kind.ai == Ai.FLYER) e.dir = 1
            if (s.kind.boss) {
                boss = e
                e.dir = -1
                e.timer = 1.8f
            }
            enemies.add(e)
            addIndex = max(addIndex, i + 1)
        }
    }

    fun spawnAdd(kind: EnemyKind, x: Float, y: Float, hpMul: Float, dmg: Int) {
        if (kind.boss) return
        val sx = clampf(x, 40f, levelW - 40f)
        val ehp = kind.hp * hpMul * ngHpMul() * modHpMul
        val e = Enemy(
            kind, sx, safeY(sx, y, kind.h), ehp, ehp, (dmg * ngDmgMul()).toInt(),
            max(1, (kind.coins * spec.rarity.coinMul * ngCoinMul()).toInt()), addIndex, sx, y
        )
        addIndex++
        e.active = true
        pendingAdds.add(e)
    }

    fun groundWave(e: Enemy, dir: Int, power: Float) {
        val r = 18f * power
        shots.add(Shot(e.x + dir * 40f, GROUND_Y - 16f, dir * 280f * power, 0f, r, e.dmg, 2.4f, true))
    }

    fun bossTelegraph(e: Enemy, atk: Atk) {
        val col = e.kind.eye
        when (atk) {
            Atk.SLAM -> {
                addRing(e.x, GROUND_Y - 4f, 12f, 120f, 0.4f, col, 4f)
                addRing(e.x, e.y - e.kind.h * 0.5f, 10f, 70f, 0.35f, e.kind.accent, 3f)
            }
            Atk.PILLARS -> {
                for (i in -1..1) {
                    val ex = clampf(px + i * 150f, 60f, levelW - 60f)
                    addRing(ex, GROUND_Y - 6f, 6f, 46f, 0.35f, col, 3f)
                }
            }
            Atk.TELEPORT -> burst(e.x, e.y - e.kind.h * 0.5f, 14, e.kind.accent)
            else -> addRing(e.x, e.y - e.kind.h * 0.5f, 10f, 78f, 0.32f, col, 3f)
        }
    }

    fun tryThrowPlatform(e: Enemy): Boolean {
        if (thrown.isNotEmpty()) return false
        var best: RectX? = null
        var bestD = 760f
        for (s in solids) {
            if (s.h > 30f) continue
            if (s.w < 90f || s.w > 220f) continue
            val d = abs((s.x + s.w * 0.5f) - e.x)
            if (d < bestD) {
                bestD = d
                best = s
            }
        }
        val p = best ?: return false
        solids.remove(p)
        thrown.add(ThrownPlat(p.w, p.h, p.x + p.w * 0.5f, p.y, p.x, p.y, dmg = e.dmg))
        msg = e.kind.title() + " RIPS THE FLOOR UP"
        msgTimer = 1.6f
        msgColor = e.kind.eye
        addRing(p.x + p.w * 0.5f, p.y, 10f, 120f, 0.45f, e.kind.eye, 4f)
        shake = max(shake, 6f)
        return true
    }

    private fun updateThrown(dt: Float) {
        var i = 0
        while (i < thrown.size) {
            val t = thrown[i]
            when (t.state) {
                0 -> {
                    t.timer -= dt
                    if (t.timer <= 0f) {
                        t.state = 1
                        t.timer = 1.5f
                        val dx = px - t.x
                        t.vx = clampf(dx * 1.5f, -720f, 720f)
                        t.vy = -300f
                        burst(t.x, t.y, 12, world.accent)
                    }
                }
                1 -> {
                    t.timer -= dt
                    t.vy += 1000f * dt
                    t.x += t.vx * dt
                    t.y += t.vy * dt
                    t.rot += 420f * dt
                    if (!t.hitPlayer && abs(t.x - px) < t.w * 0.5f + 16f && abs(t.y - (py - 22f)) < t.h + 34f) {
                        t.hitPlayer = true
                        hurt(t.dmg, t.x)
                        shake = max(shake, 10f)
                    }
                    if (t.timer <= 0f || t.y > GROUND_Y + 40f) {
                        t.state = 2
                        t.timer = 0.55f
                    }
                }
                else -> {
                    t.timer -= dt
                    t.x = moveToward(t.x, t.homeX + t.w * 0.5f, 900f * dt)
                    t.y = moveToward(t.y, t.homeY, 900f * dt)
                    t.rot = moveToward(t.rot, 0f, 720f * dt)
                    if (t.timer <= 0f) {
                        solids.add(RectX(t.homeX, t.homeY, t.w, t.h))
                        burst(t.homeX + t.w * 0.5f, t.homeY, 10, world.accent)
                        thrown.removeAt(i)
                        continue
                    }
                }
            }
            i++
        }
    }

    fun update(dt: Float) {
        tick++
        if (state != GameState.PLAY) return
        if (hitStop > 0f) {
            hitStop = max(0f, hitStop - dt)
            return
        }
        time += dt
        playAcc += dt
        if (playAcc >= 1f) {
            val whole = playAcc.toInt()
            playAcc -= whole
            ctl.save.playSeconds += whole
            playSaveAcc += whole
            if (playSaveAcc >= 10) {
                playSaveAcc = 0
                SaveStore.save(ctl.ctx, ctl.save)
            }
        }
        if (comboT > 0f) {
            comboT -= dt
            if (comboT <= 0f) combo = 0
        }
        if (relicProcT > 0f) relicProcT = max(0f, relicProcT - dt)
        if (artCd > 0f) artCd = max(0f, artCd - dt)
        if (artFlash > 0f) artFlash = max(0f, artFlash - dt * 2.4f)
        if (artQueued) {
            artQueued = false
            if (artMeter >= ART_MAX && artCd <= 0f) castSwordArt()
        }
        if (invuln > 0f) invuln -= dt
        if (atkTimer > 0f) atkTimer -= dt
        if (atkCd > 0f) atkCd -= dt
        if (stun > 0f) stun -= dt
        if (hitFlash > 0f) hitFlash = max(0f, hitFlash - dt * 2.6f)
        if (shake > 0f) shake = max(0f, shake - dt * 32f)
        if (msgTimer > 0f) {
            msgTimer -= dt
            if (msgTimer <= 0f) msg = ""
        }
        if (swingAge < 1f) swingAge += dt * 5.2f
        if (pSquash != 0f) pSquash = moveToward(pSquash, 0f, dt * 6.5f)
        if (pFlash > 0f) pFlash = max(0f, pFlash - dt * 4.5f)
        if (hpPulse > 0f) hpPulse = max(0f, hpPulse - dt * 2.4f)
        if (bossIntroT > 0f) bossIntroT = max(0f, bossIntroT - dt * 1.6f)
        if (bossPhaseT > 0f) bossPhaseT = max(0f, bossPhaseT - dt * 1.8f)
        if (checkpointFxT > 0f) {
            checkpointFxT += dt
            if (checkpointFxT > 0.9f) {
                checkpointFxT = 0f
                checkpointFxIdx = -1
            }
        }

        if (bossDeathTimer > 0f) {
            bossDeathTimer -= dt
            if (bossDeathTimer <= 0f) {
                bossDeathTimer = 0f
                if (awaitingRush) {
                    awaitingRush = false
                    advanceRush()
                } else if (!keyGiven && spec.kind == LevelKind.BOSS && !ctl.save.hasKey(spec.world)) {
                    keyGiven = true
                    ctl.playAnimThen(Content.keyAnimKind(spec.world)) { completeLevel() }
                    return
                }
            }
        }

        var bfi = 0
        while (bfi < breakables.size) {
            val bb = breakables[bfi]
            if (bb.flash > 0f) bb.flash = max(0f, bb.flash - dt)
            bfi++
        }
        updatePlayer(dt)
        updateEnemies(dt)
        updateThrown(dt)
        updateShots(dt)
        updateCoins(dt)
        updateParticles(dt)
        updateFx(dt)
        drainAdds()
        val lookAhead = facing * 42f + clampf(pvx, -260f, 260f) * 0.18f
        camFocus += (px + lookAhead - camFocus) * min(1f, dt * 5.2f)

        for (i in checkpoints.indices) {
            if (i > checkpointIdx && px > checkpoints[i]) {
                checkpointIdx = i
                checkpointX = checkpoints[i]
                msg = "CHECKPOINT"
                msgTimer = 1.5f
                msgColor = world.accent
                Sound.play("checkpoint")
                hp = min(hpMax, hp + hpMax * 0.35f)
                deadAtCheckpoint = enemies.filter { !it.alive && it.index < spawns.size }.map { it.index }.toSet()
                burst(px, py - 20f, 14, world.accent)
                checkpointFxIdx = i
                checkpointFxT = 0.001f
                addRing(checkpointX, GROUND_Y - 78f, 10f, 72f, 0.5f, world.accent, 4f)
                addRing(checkpointX, GROUND_Y - 6f, 10f, 56f, 0.36f, world.accent, 3f)
            }
        }

        if (!completed && px > exitX - 24f) {
            val b = boss
            val bossBlocks = b != null && b.alive && spec.kind != LevelKind.NORMAL
            if (!bossBlocks) completeLevel()
        }

        val b = boss
        if (b != null && b.alive && b.active && px < arenaLockX) px = arenaLockX
    }

    private fun drainAdds() {
        if (pendingAdds.isEmpty()) return
        var aliveCount = 0
        for (e in enemies) if (e.alive) aliveCount++
        val it = pendingAdds.iterator()
        while (it.hasNext() && aliveCount < 40) {
            enemies.add(it.next())
            aliveCount++
            it.remove()
        }
    }

    private fun advanceRush() {
        rushIdx++
        if (rushIdx >= rush.size) {
            completeLevel()
            return
        }
        val kind = rush[rushIdx]
        val mul = 0.85f + 0.08f * rushIdx
        val tf = trueFinal && kind === EnemyKind.FINAL
        val hpv = kind.hp * mul * (if (tf) 1.45f else 1f)
        val dmv = kind.dmg + spec.world + rushIdx + (if (tf) 5 else 0)
        val e = Enemy(kind, 1400f, GROUND_Y, hpv, hpv, dmv, kind.coins, addIndex, 1400f, GROUND_Y)
        addIndex++
        e.active = true
        e.dir = -1
        e.timer = 1.6f
        e.throwCd = 3f
        enemies.add(e)
        boss = e
        bossDead = false
        bossIntroT = 1f
        shake = max(shake, 12f)
        msg = bossName(kind)
        msgTimer = 0.8f
        msgColor = if (kind === EnemyKind.VESPER || kind === EnemyKind.FINAL) 0xFFFF5C7A else 0xFFFFB84D
        addRing(e.x, e.y - kind.h * 0.5f, 24f, 200f, 0.6f, msgColor, 7f)
    }

    private fun updatePlayer(dt: Float) {
        val affSpd = if (spec.world in ch.favoured) 1.08f else 1f
        var moveSpeed = ch.speed * affSpd
        if (inSprint) moveSpeed *= 1.55f
        val icy = spec.world == 3 && pOnGround
        if (icy) moveSpeed *= 1.14f
        var dirIn = 0
        if (inLeft) dirIn -= 1
        if (inRight) dirIn += 1
        if (padX < -0.3f) dirIn = -1 else if (padX > 0.3f) dirIn = 1
        if (stun <= 0f) {
            val accel = if (icy) 1100f else 2600f
            if (dirIn != 0) {
                pvx = moveToward(pvx, dirIn * moveSpeed, accel * dt)
                if (atkTimer <= 0f) facing = dirIn
            } else {
                pvx = moveToward(pvx, 0f, (if (icy) 620f else 3000f) * dt)
            }
        } else {
            pvx = moveToward(pvx, 0f, 700f * dt)
        }
        if (sprintSfxCd > 0f) sprintSfxCd -= dt
        if (inSprint && pOnGround && abs(pvx) > 180f && sprintSfxCd <= 0f) {
            sprintSfxCd = 0.9f
            Sound.play("dash")
        }

        if (jumpQueued) {
            jumpQueued = false
            if (pOnGround || coyote > 0f) {
                pvy = -ch.jump * modJumpMul
                pOnGround = false
                coyote = 0f
                jumps = 1
                pSquash = 1f
                burst(px, py, 6, 0xFF8FA3A8)
                Sound.play("jump")
                if (tutorialStep == 1) tutorialStep = 2
            } else if (hasDoubleJump() && jumps < 2) {
                pvy = -ch.jump * 0.92f * modJumpMul
                jumps = 2
                pSquash = 1f
                burst(px, py - 10f, 10, ch.c1)
                addRing(px, py - 18f, 8f, 38f, 0.26f, ch.c1, 3f)
                Sound.play("jump")
                if (relic?.id == "gale" && !ch.doubleJump) procRelic("SKY STEP")
            }
        }
        if (tutorialStep == 0 && (inLeft || inRight)) tutorialStep = 1
        // 2.18: the tutorial is five steps; step 3 teaches SPRINT and advances when it is held.
        if (tutorialStep == 3 && inSprint) tutorialStep = 4

        if (inAttack && atkCd <= 0f && stun <= 0f) {
            atkCd = attackCooldown()
            atkTimer = 0.24f
            swingAge = 0f
            swingId++
            Sound.play("slash")
            if (tutorialStep == 2) tutorialStep = 3
            doSwordHit()
        }

        pvy += 1500f * dt
        if (pvy > 1100f) pvy = 1100f
        val w = 28f
        val h = 44f

        px += pvx * dt
        for (sol in solids) {
            if (aabb(px, py, w, h, sol)) {
                if (pvx > 0f) px = sol.x - w * 0.5f
                else if (pvx < 0f) px = sol.x + sol.w + w * 0.5f
                pvx = 0f
            }
        }
        if (px < 16f) px = 16f
        if (px > levelW - 16f) px = levelW - 16f

        val wasGround = pOnGround
        py += pvy * dt
        pOnGround = false
        var onHazard = false
        for (sol in solids) {
            if (aabb(px, py, w, h, sol)) {
                if (pvy > 0f) {
                    py = sol.y
                    pvy = 0f
                    pOnGround = true
                } else if (pvy < 0f) {
                    py = sol.y + sol.h + 44f
                    pvy = 0f
                }
            }
        }
        for (hz in hazards) {
            if (px + w * 0.4f > hz.x && px - w * 0.4f < hz.x + hz.w && abs(py - hz.y) < 16f) onHazard = true
        }
        if (onHazard && invuln <= 0f) {
            hurt(max(6, spec.dmg - 2), px - facing * 20f)
            burst(px, GROUND_Y - 8f, 10, if (spec.world == 2) 0xFFFF7A3C else 0xFFB07CFF)
        }
        if (pOnGround) {
            if (!wasGround) {
                burst(px, py, 4, 0xFF6C7E84)
                pSquash = -1f
                addRing(px, py - 2f, 8f, 36f, 0.26f, 0xFF8FA3A8, 2.5f)
            }
            coyote = 0.1f
            jumps = 0
        } else if (coyote > 0f) {
            coyote -= dt
        }
        if (py > 620f) hurtFall()
        if (abs(pvx) > 20f && pOnGround) walkAnim += dt * 11f
    }

    private fun hurtFall() {
        if (state != GameState.PLAY) return
        fallCount++
        hp -= (11f + spec.dmg * 0.5f) * ch.dmgTakenMul
        hitFlash = 0.45f
        shake = 12f
        px = checkpointX
        py = GROUND_Y - 4f
        pvx = 0f
        pvy = 0f
        invuln = 1.2f
        burst(px, py - 20f, 12, 0xFFFF5C7A)
        if (hp <= 0f) {
            hp = 0f
            if (!tryRelicRevive()) die()
        }
    }

    private fun doSwordHit() {
        val sid = swordId()
        val reach = (66f * ch.reachMul + equippedSword().world * 2f) * Swords.reachMul(ctl.save, sid) *
            (if (usingMaster()) 1.18f else 1f)
        val left = if (facing > 0) px + 2f else px - 2f - reach
        val right = left + reach
        val top = py - 76f
        val bottom = py - 2f
        var hitAny = false
        val dmgBase = swordDamage()
        val elem = Swords.elemOf(sid)
        // 2.18: the Master Sword is every blade at once. It gets the WEAK x2 bonus against any
        // foe weakness, is never IMMUNE, and applies the status of that weakness.
        val allElem = sid == "master"
        val critChance = (ch.crit + Swords.critBonus(ctl.save, sid)).coerceAtMost(0.75f)
        val knockMul = ch.knockbackMul * (1f + Swords.knockBonus(ctl.save, sid))
        for (e in enemies) {
            if (!e.alive || !e.active) continue
            if (e.hitId == swingId) continue
            val ex1 = e.x - e.kind.w * 0.5f
            val ex2 = e.x + e.kind.w * 0.5f
            val ey1 = e.y - e.kind.h
            val ey2 = e.y
            if (ex2 > left && ex1 < right && ey2 > top && ey1 < bottom) {
                e.hitId = swingId
                var d = dmgBase
                var crit = false
                if (critChance > 0f && rnd.nextFloat() < critChance) {
                    d *= 2f
                    crit = true
                }
                val weakHit = if (allElem) e.kind.weak != Elem.NONE else (elem != Elem.NONE && e.kind.weak == elem)
                val immuneHit = !allElem && elem != Elem.NONE && e.kind.elem == elem
                val procElem = if (allElem) (if (e.kind.weak != Elem.NONE) e.kind.weak else Elem.NONE) else elem
                if (weakHit) d *= 2f
                if (immuneHit) d *= 0.45f
                if (e.vuln > 0f) d *= 2f
                e.hp -= d
                e.flash = 0.18f
                e.hitT = 0.2f
                val dmgN = max(1, d.toInt())
                floatTexts.add(
                    FloatText(
                        e.x + (fxRnd.nextFloat() - 0.5f) * 16f, e.y - e.kind.h - 8f, dmgN.toString(),
                        if (crit) 0xFFFFE27A else 0xFFFFFFFF, crit, if (crit) 0.8f else 0.58f, if (crit) 0.8f else 0.58f
                    )
                )
                if (weakHit) floatTexts.add(FloatText(e.x, e.y - e.kind.h - 28f, "WEAK", procElem.tint, true, 0.75f, 0.75f))
                if (immuneHit) floatTexts.add(FloatText(e.x, e.y - e.kind.h - 28f, "IMMUNE", 0xFF8FA3A8, false, 0.7f, 0.7f))
                while (floatTexts.size > 28) floatTexts.removeAt(0)
                if (!immuneHit) {
                    when (procElem) {
                        Elem.FIRE -> {
                            e.burn = 2.8f
                            if (e.burnTick <= 0f) e.burnTick = 0.4f
                        }
                        Elem.WATER -> e.chillT = max(e.chillT, 2.6f)
                        Elem.NATURE -> e.rootT = max(e.rootT, if (e.kind.boss) 0.7f else 1.6f)
                        Elem.LIGHTNING -> {
                            e.stunT = max(e.stunT, if (e.kind.boss) 0.45f else 1.1f)
                            chainShock(e, dmgBase * 0.5f)
                        }
                        else -> {
                        }
                    }
                }
                if (ch.burn) {
                    e.burn = 2.6f
                    if (e.burnTick <= 0f) e.burnTick = 0.4f
                }
                if (!e.kind.boss) {
                    e.vx = facing * 300f * knockMul
                    if (e.kind.ai == Ai.FLYER) e.vy = -80f
                } else {
                    e.vx += facing * 34f * (1f + Swords.knockBonus(ctl.save, sid) * 0.5f)
                }
                hitAny = true
                if (artMeter < ART_MAX) artMeter += 1
                combo++
                comboT = 2.2f
                if (combo > maxCombo) maxCombo = combo
                Sound.play(if (crit || weakHit) "crit" else "hit")
                hitFlash = max(hitFlash, if (crit) 0.2f else 0.08f)
                shake = max(shake, if (crit) 6f else 3f)
                burst(e.x, e.y - e.kind.h * 0.5f, if (crit) 12 else 6, if (crit) 0xFFFFE27A else world.accent)
                if (crit) addRing(e.x, e.y - e.kind.h * 0.5f, 10f, 48f, 0.24f, 0xFFFFE27A, 3.5f)
                if (e.hp <= 0f) killEnemy(e)
            }
        }
        // breakable blocks and chests
        var bi = 0
        while (bi < breakables.size) {
            val b = breakables[bi]
            bi++
            if (!b.alive) continue
            if (b.x + b.w < left || b.x > right || b.y + b.h < top || b.y > bottom) continue
            b.hp -= dmgBase * 0.6f
            b.flash = 0.18f
            Sound.play("hit")
            burst(b.x + b.w * 0.5f, b.y + b.h * 0.5f, 5, world.accent)
            if (b.hp <= 0f) breakOpen(b)
            hitAny = true
        }
        if (hitAny) atkCd += 0.04f
    }

    // 2.19: Sword Art - spends the full gauge for a wide burst in the blade's element.
    // It follows every element rule the sword follows: x2 on a weakness, x0.45 on an immune
    // body, statuses applied, and the Master Sword uses the foe's own weakness and is never
    // immune.
    private fun castSwordArt() {
        artMeter = 0
        artCd = 0.45f
        artFlash = 1f
        hitStop = 0.07f
        shake = max(shake, 10f)
        Sound.play("art")
        val sid = swordId()
        val allElem = sid == "master"
        val elem = Swords.elemOf(sid)
        val dmgBase = swordDamage() * 2.4f
        val tint = artTint()
        val cx = px
        val cy = py - 24f
        addRing(cx, cy, 18f, 320f, 0.55f, tint, 7f)
        addRing(cx, cy, 10f, 200f, 0.42f, 0xFFFFFFFF, 3.5f)
        burst(cx, cy, 30, tint)
        msg = artName()
        msgTimer = 1.7f
        msgColor = tint
        val reachR = 360f
        val snapshot = enemies.toList()
        for (e in snapshot) {
            if (!e.alive || !e.active) continue
            if (abs(e.x - px) > reachR) continue
            var d = dmgBase
            val weakHit = if (allElem) e.kind.weak != Elem.NONE else (elem != Elem.NONE && e.kind.weak == elem)
            val immuneHit = !allElem && elem != Elem.NONE && e.kind.elem == elem
            val procElem = if (allElem) (if (e.kind.weak != Elem.NONE) e.kind.weak else Elem.NONE) else elem
            if (weakHit) d *= 2f
            if (immuneHit) d *= 0.45f
            if (e.vuln > 0f) d *= 2f
            e.hp -= d
            e.flash = 0.22f
            e.hitT = 0.24f
            val dmgN = max(1, d.toInt())
            floatTexts.add(FloatText(e.x, e.y - e.kind.h - 8f, dmgN.toString(), 0xFFFFE27A, true, 0.8f, 0.8f))
            if (weakHit) floatTexts.add(FloatText(e.x, e.y - e.kind.h - 26f, "WEAK", procElem.tint, true, 0.75f, 0.75f))
            if (immuneHit) floatTexts.add(FloatText(e.x, e.y - e.kind.h - 26f, "IMMUNE", 0xFF8FA3A8, false, 0.7f, 0.7f))
            if (!immuneHit) {
                when (procElem) {
                    Elem.FIRE -> {
                        e.burn = 2.8f
                        if (e.burnTick <= 0f) e.burnTick = 0.4f
                    }
                    Elem.WATER -> e.chillT = max(e.chillT, 2.6f)
                    Elem.NATURE -> e.rootT = max(e.rootT, if (e.kind.boss) 0.9f else 1.8f)
                    Elem.LIGHTNING -> {
                        e.stunT = max(e.stunT, if (e.kind.boss) 0.6f else 1.4f)
                        chainShock(e, dmgBase * 0.5f)
                    }
                    else -> {
                    }
                }
            }
            if (ch.burn) {
                e.burn = 2.6f
                if (e.burnTick <= 0f) e.burnTick = 0.4f
            }
            if (e.hp <= 0f) killEnemy(e)
        }
        var bi = 0
        while (bi < breakables.size) {
            val b = breakables[bi]
            bi++
            if (!b.alive) continue
            if (abs((b.x + b.w * 0.5f) - px) > reachR) continue
            b.hp -= dmgBase * 0.8f
            b.flash = 0.18f
            if (b.hp <= 0f) breakOpen(b)
        }
        while (floatTexts.size > 30) floatTexts.removeAt(0)
    }

    private fun chainShock(src: Enemy, dmg: Float) {
        var best: Enemy? = null
        var bestD = 130f
        for (o in enemies) {
            if (o === src || !o.alive || !o.active) continue
            val dd = abs(o.x - src.x) + abs(o.y - src.y) * 0.4f
            if (dd < bestD) {
                bestD = dd
                best = o
            }
        }
        val t = best ?: return
        t.hp -= dmg
        t.flash = 0.15f
        t.stunT = max(t.stunT, 0.5f)
        addRing((src.x + t.x) * 0.5f, (src.y + t.y) * 0.5f, 8f, 60f, 0.2f, Elem.LIGHTNING.tint, 3f)
        if (t.hp <= 0f) killEnemy(t)
    }

    private fun breakOpen(b: Breakable) {
        b.alive = false
        burst(b.x + b.w * 0.5f, b.y + b.h * 0.5f, 16, world.accent)
        addRing(b.x + b.w * 0.5f, b.y + b.h * 0.5f, 8f, 54f, 0.3f, world.accent, 3.5f)
        shake = max(shake, 4f)
        Sound.play("break")
        val base = if (b.secret) 45 else if (b.chest) 22 else 10
        val n = if (b.chest) 5 else 3
        for (i in 0 until n) {
            coins.add(Coin(b.x + b.w * 0.5f, b.y + b.h * 0.5f, (rnd.nextFloat() - 0.5f) * 190f, -160f - rnd.nextFloat() * 130f, max(1, base / n + (if (i < base % n) 1 else 0))))
        }
        if (b.chest) {
            msg = if (b.secret) "SECRET CHEST" else "HIDDEN CACHE"
            msgTimer = 1.8f
            msgColor = 0xFFFFB84D
            Sound.play("chest")
            if (b.secret) {
                val unowned = Relics.list.filter { r -> ctl.save.relics.none { it == r.name } }
                if (unowned.isNotEmpty() && rnd.nextFloat() < 0.4f) {
                    val pick = unowned[rnd.nextInt(unowned.size)]
                    if (ctl.grantRelic(pick.name)) {
                        msg = "RELIC: " + pick.name.uppercase()
                        msgTimer = 2.4f
                    }
                }
            }
        }
    }

    private fun killEnemy(e: Enemy) {
        if (!e.alive) return
        e.alive = false
        kills++
        ctl.save.totalKills++
        burst(e.x, e.y - e.kind.h * 0.5f, 18, world.accent)
        corpses.add(Corpse(e.kind, e.x, e.y, e.dir, e.phase, 0.42f, 0.42f, world.stone, world.accent))
        while (corpses.size > 14) corpses.removeAt(0)
        addRing(
            e.x, e.y - e.kind.h * 0.5f, 8f, if (e.kind.boss) 130f else 46f,
            if (e.kind.boss) 0.5f else 0.3f, world.accent, if (e.kind.boss) 7f else 3.5f
        )
        shake = max(shake, 5f)
        val n = 1 + rnd.nextInt(3) + (if (e.kind.boss) 7 else 0)
        val total = e.coins
        for (i in 0 until n) {
            val v = max(1, total / n + (if (i < total % n) 1 else 0))
            coins.add(Coin(e.x, e.y - e.kind.h * 0.5f, (rnd.nextFloat() - 0.5f) * 190f, -160f - rnd.nextFloat() * 130f, v))
        }
        val leech = ch.lifesteal + Swords.leechBonus(ctl.save, swordId())
        if (leech > 0f && hp < hpMax) {
            hp = min(hpMax, hp + leech)
            if (hp < hpMax - 0.01f && relic?.id == "vamp" && relicProcT <= 0f) procRelic("BLOOD FEAST")
        }
        if (relic?.id == "vamp") {
            if (hp < hpMax) hp = min(hpMax, hp + 2f)
            if (relicProcT <= 0f) procRelic("BLOOD FEAST")
        }
        if (e.kind.boss) {
            bossDead = true
            shake = 16f
            hitFlash = 0.5f
            hitStop = max(hitStop, if (e.kind.h >= 100f) 0.45f else 0.3f)
            Sound.play("death")
            burst(e.x, e.y - e.kind.h * 0.5f, 36, 0xFF9FF7EA)
            msg = e.kind.title() + " DEFEATED"
            msgTimer = 2.2f
            msgColor = 0xFFFFB84D
            if (spec.kind == LevelKind.FINAL) {
                if (rushIdx < rush.size - 1) {
                    awaitingRush = true
                    bossDeathTimer = 1.5f
                } else {
                    bossDeathTimer = 1.2f
                }
            } else if (spec.kind == LevelKind.BOSS) {
                bossDeathTimer = 1.1f
            } else {
                bossDeathTimer = 0.8f
            }
            for (o in enemies) {
                if (o !== e && o.alive && !o.kind.boss) {
                    o.alive = false
                    burst(o.x, o.y - o.kind.h * 0.5f, 6, world.accent)
                }
            }
        }
    }

    // Every enemy stays inside the playable world. Touching a side boundary turns it
    // around exactly like a wall, and a boss never leaves its arena.
    fun clampEnemyX(e: Enemy) {
        val half = e.kind.w * 0.5f
        val minX = if (e.kind.boss) max(half, arenaLockX + half) else half
        val maxX = max(minX, levelW - half)
        if (e.x < minX) {
            e.x = minX
            if (e.vx < 0f) e.vx = 0f
            e.dir = 1
        } else if (e.x > maxX) {
            e.x = maxX
            if (e.vx > 0f) e.vx = 0f
            e.dir = -1
        }
    }

    // An enemy that fell out of the world is put back on the nearest ground inside the
    // level instead of being deleted, so every spawned foe can still be killed.
    private fun respawnEnemyInLevel(e: Enemy) {
        val half = e.kind.w * 0.5f
        val minX = if (e.kind.boss) max(half, arenaLockX + half) else half
        val maxX = max(minX, levelW - half)
        var bestX = clampf(e.homeX, minX, maxX)
        var bestY = GROUND_Y
        var bestD = Float.MAX_VALUE
        val minW = e.kind.w + 24f
        for (s in solids) {
            if (abs(s.y - GROUND_Y) > 1f || s.w < minW) continue
            val lo = max(s.x + half, minX)
            val hi = min(s.x + s.w - half, maxX)
            if (hi < lo) continue
            val cx = clampf(e.x, lo, hi)
            val d = abs(cx - e.x)
            if (d < bestD) {
                bestD = d
                bestX = cx
                bestY = s.y
            }
        }
        if (bestD == Float.MAX_VALUE) bestY = safeY(bestX, GROUND_Y, e.kind.h)
        e.x = bestX
        e.y = bestY
        e.vx = 0f
        e.vy = 0f
        e.onGround = true
        e.state = 0
        e.stuckT = 0f
        e.hitWall = false
        e.timer = max(e.timer, 0.8f)
        burst(e.x, e.y - e.kind.h * 0.5f, 6, world.accent)
    }

    fun moveEnemy(e: Enemy, dt: Float) {
        e.vy += 1500f * dt
        if (e.vy > 1100f) e.vy = 1100f
        val w = e.kind.w
        val h = e.kind.h
        e.hitWall = false
        e.x += e.vx * dt
        for (sol in solids) {
            if (aabb(e.x, e.y, w, h, sol)) {
                if (e.vx > 0f) e.x = sol.x - w * 0.5f
                else if (e.vx < 0f) e.x = sol.x + sol.w + w * 0.5f
                e.vx = 0f
                e.hitWall = true
            }
        }
        clampEnemyX(e)
        e.y += e.vy * dt
        e.onGround = false
        for (sol in solids) {
            if (aabb(e.x, e.y, w, h, sol)) {
                if (e.vy > 0f) {
                    e.y = sol.y
                    e.vy = 0f
                    e.onGround = true
                } else if (e.vy < 0f) {
                    e.y = sol.y + sol.h + h
                    e.vy = 0f
                }
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        var i = 0
        while (i < enemies.size) {
            val e = enemies[i]
            i++
            if (!e.alive) continue
            if (!e.active) {
                if (e.kind.boss && px > bossTriggerX) {
                    e.active = true
                    msg = bossName(e.kind)
                    msgTimer = 0.8f
                    msgColor = 0xFFFF5C7A
                    shake = max(shake, 9f)
                    bossIntroT = 1f
                    Sound.play("boss_roar")
                    addRing(e.x, e.y - e.kind.h * 0.5f, 20f, 180f, 0.6f, 0xFFFF5C7A, 7f)
                    addRing(e.x, e.y - e.kind.h * 0.5f, 10f, 120f, 0.75f, world.accent, 4f)
                } else {
                    continue
                }
            }
            if (!ctl.save.seenEnemies.contains(e.kind.key())) {
                ctl.save.seenEnemies.add(e.kind.key())
                ctl.touch()
            }
            if (e.stunT > 0f) e.stunT = max(0f, e.stunT - dt)
            if (e.rootT > 0f) e.rootT = max(0f, e.rootT - dt)
            if (e.chillT > 0f) e.chillT = max(0f, e.chillT - dt)
            if (e.kind.boss && !e.enraged && e.alive && e.hp <= e.maxHp * 0.5f) {
                e.enraged = true
                e.phase = max(e.phase, 1)
                e.dmg = (e.dmg * 1.2f).toInt()
                msg = e.kind.title() + " - ENRAGED"
                msgTimer = 2.0f
                msgColor = 0xFFFF5C7A
                shake = max(shake, 9f)
                Sound.play("phase")
                addRing(e.x, e.y - e.kind.h * 0.5f, 16f, 150f, 0.5f, 0xFFFF5C7A, 5f)
            }
            if (e.flash > 0f) e.flash -= dt
            if (e.hitT > 0f) e.hitT = max(0f, e.hitT - dt)
            if (e.introT > 0f) e.introT = max(0f, e.introT - dt)
            e.walkT += dt
            if (e.vuln > 0f) e.vuln -= dt
            if (e.burn > 0f) {
                e.burn -= dt
                e.burnTick -= dt
                if (e.burnTick <= 0f) {
                    e.burnTick = 0.45f
                    e.hp -= 3.5f + spec.world
                    burst(e.x, e.y - e.kind.h * 0.6f, 3, 0xFFFF8A3D)
                    if (e.hp <= 0f) {
                        killEnemy(e)
                        continue
                    }
                }
            }
            stepEnemy(this, e, dt)
            if (e.alive) {
                clampEnemyX(e)
                if (e.kind.ai != Ai.FLYER && e.kind.ai != Ai.CASTER && e.y > GROUND_Y + 170f) {
                    respawnEnemyInLevel(e)
                }
            }
            if (e.alive) {
                val cy = e.y - e.kind.h * 0.5f
                if (abs(px - e.x) < (e.kind.w * 0.7f + 28f) * 0.5f && abs((py - 22f) - cy) < (e.kind.h * 0.8f + 44f) * 0.5f) {
                    hurt(e.dmg, e.x)
                }
            }
        }
    }

    private fun updateShots(dt: Float) {
        var i = 0
        while (i < shots.size) {
            val s = shots[i]
            s.life -= dt
            var dead = s.life <= 0f
            if (s.kind == 2) {
                s.y += s.vy * dt
                if (s.y > GROUND_Y + 6f) {
                    dead = true
                    burst(s.x, GROUND_Y - 6f, 8, if (spec.world == 3) 0xFFB5ECFF else 0xFFFF7A3C)
                }
            } else {
                s.x += s.vx * dt
                if (!s.ground) s.y += s.vy * dt
                if (s.x < -40f || s.x > levelW + 40f) dead = true
                if (!dead && !s.ground) {
                    for (sol in solids) {
                        if (s.x > sol.x && s.x < sol.x + sol.w && s.y > sol.y && s.y < sol.y + sol.h) {
                            dead = true
                            break
                        }
                    }
                }
            }
            if (!dead) {
                val hit = if (s.kind == 2) {
                    abs(s.x - px) < s.r + 14f && s.y > py - 96f && s.y < py + 10f
                } else {
                    abs(s.x - px) < s.r + 14f && abs(s.y - (py - 22f)) < s.r + 22f
                }
                if (hit) {
                    hurt(s.dmg, s.x)
                    dead = true
                }
            }
            if (dead) shots.removeAt(i) else i++
        }
    }

    private fun updateCoins(dt: Float) {
        var i = 0
        while (i < coins.size) {
            val coin = coins[i]
            coin.age += dt
            val dx = px - coin.x
            val dy = (py - 24f) - coin.y
            val d = sqrt(dx * dx + dy * dy)
            if (d < 150f && coin.age > 0.25f) {
                val pull = 620f * dt
                coin.vx = moveToward(coin.vx, dx / max(d, 1f) * 430f, pull)
                coin.vy = moveToward(coin.vy, dy / max(d, 1f) * 430f, pull)
                coin.x += coin.vx * dt
                coin.y += coin.vy * dt
            } else {
                coin.vy += 1100f * dt
                coin.x += coin.vx * dt
                coin.y += coin.vy * dt
                if (coin.y > GROUND_Y - 8f) {
                    coin.y = GROUND_Y - 8f
                    coin.vy = -coin.vy * 0.35f
                    coin.vx *= 0.7f
                }
            }
            if (d < 26f) {
                val gain = max(1, (coin.value * relicCoinMul() * modCoinMul).toInt())
                coinsRun += gain
                ctl.save.coins += gain
                Sound.play("coin")
                burst(coin.x, coin.y, 3, 0xFFFFD54A)
                coinFlies.add(CoinFly(coin.x, coin.y, 0f))
                while (coinFlies.size > 16) coinFlies.removeAt(0)
                coins.removeAt(i)
                continue
            }
            if (coin.age > 16f || coin.y > 720f) {
                coins.removeAt(i)
                continue
            }
            i++
        }
    }

    private fun updateFx(dt: Float) {
        var i = 0
        while (i < floatTexts.size) {
            val f = floatTexts[i]
            f.life -= dt
            f.y -= 46f * dt
            if (f.life <= 0f) floatTexts.removeAt(i) else i++
        }
        i = 0
        while (i < coinFlies.size) {
            val f = coinFlies[i]
            f.age += dt
            if (f.age > 0.5f) coinFlies.removeAt(i) else i++
        }
        i = 0
        while (i < rings.size) {
            val r = rings[i]
            r.life -= dt
            if (r.life <= 0f) rings.removeAt(i) else i++
        }
        i = 0
        while (i < corpses.size) {
            val cc = corpses[i]
            cc.life -= dt
            if (cc.life <= 0f) corpses.removeAt(i) else i++
        }
    }

    fun addRing(x: Float, y: Float, r0: Float, r1: Float, life: Float, color: Long, width: Float) {
        rings.add(RingFx(x, y, r0, r1, life, life, color, width))
        while (rings.size > 24) rings.removeAt(0)
    }

    private fun updateParticles(dt: Float) {
        var i = 0
        while (i < particles.size) {
            val p = particles[i]
            p.life -= dt
            p.vy += p.gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.life <= 0f) particles.removeAt(i) else i++
        }
    }

    fun burst(x: Float, y: Float, n: Int, color: Long) {
        for (i in 0 until n) {
            val a = rnd.nextFloat() * 6.283f
            val sp = 60f + rnd.nextFloat() * 230f
            val life = 0.25f + rnd.nextFloat() * 0.35f
            particles.add(Particle(x, y, cos(a) * sp, sin(a) * sp, life, life, 2f + rnd.nextFloat() * 3f, color))
        }
        while (particles.size > 260) particles.removeAt(0)
    }

    fun hurt(amount: Int, fromX: Float) {
        if (invuln > 0f || state != GameState.PLAY) return
        var dmg = amount * ch.dmgTakenMul * modDmgTakenMul
        if (spec.world in ch.weakWorlds) dmg *= 1.2f
        if (spec.world in ch.favoured) dmg *= 0.92f
        dmg *= relicDefenseMul()
        if (ctl.save.assistMode) dmg *= 0.5f
        hp -= dmg
        invuln = 0.95f
        stun = 0.16f
        hitFlash = 0.4f
        shake = max(shake, 9f)
        pFlash = 1f
        hpPulse = 1f
        hitCount++
        combo = 0
        comboT = 0f
        Sound.play("hurt")
        if (ctl.save.vibrate) Sound.vibrate(55)
        if (relic?.id == "colossus" && relicProcT <= 0f) procRelic("STONE SKIN")
        pvx = if (px < fromX) -300f else 300f
        pvy = -240f
        burst(px, py - 24f, 10, 0xFFFF5C7A)
        addRing(px, py - 22f, 8f, 52f, 0.28f, 0xFFFF4D6D, 4f)
        if (hp <= 0f) {
            hp = 0f
            if (!tryRelicRevive()) die()
        }
    }

    fun procRelic(name: String) {
        relicProc = name
        relicProcT = 1.5f
        Sound.play("proc")
    }

    private fun tryRelicRevive(): Boolean {
        if (relic?.id != "system" || reviveUsed) return false
        reviveUsed = true
        hp = hpMax * 0.5f
        invuln = 2.2f
        stun = 0f
        pvy = -220f
        procRelic("SECOND CHANCE")
        msg = "SYSTEM CORE - REVIVED"
        msgTimer = 2.4f
        msgColor = 0xFFFF5C7A
        burst(px, py - 24f, 28, 0xFFFF5C7A)
        addRing(px, py - 22f, 12f, 130f, 0.55f, 0xFFFF5C7A, 5f)
        addRing(px, py - 22f, 8f, 80f, 0.4f, 0xFFFFE27A, 3f)
        return true
    }

    private fun die() {
        state = GameState.DEAD
        ctl.save.totalDeaths++
        ctl.touch()
        Sound.play("death")
        shake = 14f
        burst(px, py - 24f, 26, 0xFFFF5C7A)
    }

    fun respawn() {
        hp = hpMax
        px = checkpointX
        py = GROUND_Y - 4f
        pvx = 0f
        pvy = 0f
        pOnGround = false
        invuln = 1.4f
        stun = 0f
        shots.clear()
        coins.clear()
        pendingAdds.clear()
        bossDead = false
        bossDeathTimer = 0f
        awaitingRush = false
        keyGiven = false
        if (spec.kind == LevelKind.FINAL) {
            deadAtCheckpoint = emptySet()
            rushIdx = 0
        }
        spawnEnemies()
        if (spec.kind == LevelKind.FINAL) {
            boss = enemies.firstOrNull { it.kind.boss }
            boss?.active = true
        }
        state = GameState.PLAY
        jumpQueued = false
        atkTimer = 0f
        atkCd = 0f
        artMeter = 0
        artQueued = false
        artCd = 0f
        artFlash = 0f
        clearFx()
    }

    private fun clearFx() {
        floatTexts.clear()
        coinFlies.clear()
        rings.clear()
        corpses.clear()
        pSquash = 0f
        pFlash = 0f
        hpPulse = 0f
        bossIntroT = 0f
        bossPhaseT = 0f
        checkpointFxIdx = -1
        checkpointFxT = 0f
    }

    fun restartLevel() {
        deadAtCheckpoint = emptySet()
        checkpointIdx = -1
        checkpointX = 130f
        time = 0f
        kills = 0
        coinsRun = 0
        combo = 0
        comboT = 0f
        maxCombo = 0
        hitCount = 0
        score = 0
        endlessBonus = 0
        hitStop = 0f
        for (b in breakables) {
            b.alive = true
            b.hp = b.maxHp
        }
        bossDead = false
        bossDeathTimer = 0f
        awaitingRush = false
        keyGiven = false
        completed = false
        questDoneLine = ""
        questTitleDone = ""
        shots.clear()
        coins.clear()
        particles.clear()
        pendingAdds.clear()
        thrown.clear()
        addIndex = 0
        if (spec.kind == LevelKind.FINAL) rushIdx = 0
        spawnEnemies()
        hp = hpMax
        px = 130f
        py = GROUND_Y - 4f
        pvx = 0f
        pvy = 0f
        facing = 1
        invuln = 0.6f
        stun = 0f
        state = GameState.PLAY
        jumpQueued = false
        atkTimer = 0f
        atkCd = 0f
        artMeter = 0
        artQueued = false
        artCd = 0f
        artFlash = 0f
        clearFx()
    }

    fun completeLevel() {
        if (completed) return
        completed = true
        val s = ctl.save
        s.completed.add(spec.id)
        if (spec.id < 50 && spec.id == s.unlockedLevel) s.unlockedLevel = spec.id + 1
        if (spec.kind == LevelKind.BOSS && spec.num == 10 && spec.id < 60 && !s.hasKey(spec.world)) {
            s.keysMask = s.keysMask or (1 shl spec.world)
            s.keys = s.keyCount()
            keysGot = 1
            if (ctl.grantSwordForWorld(spec.world)) {
                swordGot = Content.swordForWorld(spec.world).id
                Sound.play("key")
            }
        }
        if (spec.kind == LevelKind.BOSS && spec.num == 10 && spec.id < 60) {
            val rel = Content.worldRelic(spec.world)
            if (ctl.grantRelic(rel)) relicGot = rel
        }
        if (MapContent.isSecret(spec.id)) {
            val rel = Relics.legendaryHuntRelic(spec.world)
            if (ctl.grantRelic(rel)) relicGot = rel
        }
        if (spec.id == Content.FINAL_ID && !s.finalCleared) {
            s.finalCleared = true
            s.endingPending = true
            ctl.grantMasterSword()
        }
        if (spec.id == Content.ENDLESS_ID) {
            s.endlessDepth = s.endlessDepth + 1
        }
        // 2.21: VESPER turns at World III level 5 (id 25), as the story and the Hub quote say.
        // Saves that already cleared it (or are past World III) under the old id 35 trigger get
        // the scene queued once by SaveStore.parse.
        if (spec.id == 25 && !s.betrayalSeen) {
            s.betrayalPending = true
        }
        val prev = s.bestTimes[spec.id]
        if (prev == null || time < prev) s.bestTimes[spec.id] = time
        if (spec.kind == LevelKind.BOSS && hitCount == 0 && spec.id < 60) s.flagHitlessBoss = true
        if (maxCombo >= 5) s.flagCombo5 = true
        val timeBonus = max(0, 240 - time.toInt()) * 2
        val noHitBonus = if (hitCount == 0 && spec.kind != LevelKind.NORMAL) 200 else 0
        score = coinsRun + kills * 10 + maxCombo * 25 + timeBonus + noHitBonus
        val prevScore = s.bestScores[spec.id] ?: 0
        if (score > prevScore) s.bestScores[spec.id] = score
        val prevCombo = s.bestCombos[spec.id] ?: 0
        if (maxCombo > prevCombo) s.bestCombos[spec.id] = maxCombo
        if (spec.id == Daily.ID) {
            s.dailyLog.add(0, ctl.todayKey() + "|" + score + "|" + time.toInt() + "|" + maxCombo)
            while (s.dailyLog.size > 60) s.dailyLog.removeAt(s.dailyLog.size - 1)
        }
        if (spec.id == Daily.ID) Daily.onCleared(ctl)
        Daily.addKills(ctl, kills)
        if (spec.id == Content.ENDLESS_ID) {
            if (s.endlessDepth > 0 && s.endlessDepth % 3 == 0) {
                endlessBonus = 100 * s.endlessDepth + 100
                s.coins += endlessBonus
            }
        }
        Sound.play("victory")
        if (s.activeQuest.isNotEmpty()) {
            val q = Content.questById(s.activeQuest)
            if (q != null) {
                var done = false
                if (q.id == "mythic") {
                    s.questProgress += kills
                    done = s.mythicReady && s.questProgress >= q.killTarget
                } else if (q.levelId == spec.id && q.id !in s.doneQuests) {
                    if (q.clearTarget) {
                        done = true
                    } else {
                        s.questProgress += kills
                        done = s.questProgress >= q.killTarget
                    }
                }
                if (done) {
                    s.doneQuests.add(q.id)
                    s.claimQuest = q.id
                    s.activeQuest = ""
                    s.questProgress = 0
                    questDoneLine = q.rewardLine + " - claim it in the Hub"
                    questTitleDone = q.title
                }
            }
        }
        ctl.checkAchievements(this)
        ctl.touch()
        state = GameState.CLEARED
    }
}
