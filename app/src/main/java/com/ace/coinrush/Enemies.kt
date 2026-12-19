package com.ace.coinrush

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class Ai { HOPPER, WALKER, FLYER, ARCHER, CHARGER, CASTER, BRUTE, TWIN, HYDRA, GOLEM, BOSS, VESPER, FINAL }

enum class Atk { SLAM, WAVE, VOLLEY, SUMMON, PILLARS, BLIZZARD, SPIKES, TELEPORT, CHARGE }

class EnemyKind(
    val ai: Ai,
    val w: Float,
    val h: Float,
    val hp: Float,
    val dmg: Int,
    val speed: Float,
    val coins: Int,
    val body: Long,
    val accent: Long,
    val eye: Long,
    val boss: Boolean = false,
    // What the boss is made of (it resists that element) and the one element that breaks it.
    val elem: Elem = Elem.NONE,
    val weak: Elem = Elem.NONE
) {
    fun title(): String = when (this) {
        WARDEN -> "GATE WARDEN"
        HOUND -> "TWIN FANG"
        COLOSSUS -> "THE GATE COLOSSUS"
        ROOT_WARDEN -> "ROOT WARDEN"
        MARSH_HYDRA -> "MARSH HYDRA"
        DROWNED_OVERLORD -> "THE DROWNED OVERLORD"
        EMBER_GOLEM -> "EMBER GOLEM"
        TWIN_ASH -> "TWIN BLADES OF ASH"
        MAGMA_TYRANT -> "THE MAGMA TYRANT"
        GLACIAL_SENTINEL -> "GLACIAL SENTINEL"
        FROZEN_TWIN -> "THE FROZEN TWIN"
        WINTER_SOVEREIGN -> "THE WINTER SOVEREIGN"
        SHADOW_CHAMPION -> "SHADOW CHAMPION"
        CITADEL_KEEPER -> "CITADEL KEEPER"
        SHADOW_WARLORD -> "THE SHADOW WARLORD"
        VESPER -> "VESPER, THE TRAITOR"
        FINAL -> "THE FIRST HUNTER"
        else -> ""
    }

    fun key(): String = when (this) {
        SLIME -> "SLIME"
        BONE -> "BONE"
        WRAITH -> "WRAITH"
        WARDEN -> "WARDEN"
        HOUND -> "HOUND"
        COLOSSUS -> "COLOSSUS"
        VINE -> "VINE"
        BOG -> "BOG"
        BEAST -> "BEAST"
        ROOT_WARDEN -> "ROOT_WARDEN"
        MARSH_HYDRA -> "MARSH_HYDRA"
        DROWNED_OVERLORD -> "DROWNED_OVERLORD"
        IMP -> "IMP"
        MAGMA_HOUND -> "MAGMA_HOUND"
        ASH_ARCHER -> "ASH_ARCHER"
        EMBER_GOLEM -> "EMBER_GOLEM"
        TWIN_ASH -> "TWIN_ASH"
        MAGMA_TYRANT -> "MAGMA_TYRANT"
        FROST -> "FROST"
        ICE_GOLEM -> "ICE_GOLEM"
        SNOW_STALKER -> "SNOW_STALKER"
        GLACIAL_SENTINEL -> "GLACIAL_SENTINEL"
        FROZEN_TWIN -> "FROZEN_TWIN"
        WINTER_SOVEREIGN -> "WINTER_SOVEREIGN"
        SHADOW_KNIGHT -> "SHADOW_KNIGHT"
        VOID_CASTER -> "VOID_CASTER"
        NIGHT_HOUND -> "NIGHT_HOUND"
        SHADOW_CHAMPION -> "SHADOW_CHAMPION"
        CITADEL_KEEPER -> "CITADEL_KEEPER"
        SHADOW_WARLORD -> "SHADOW_WARLORD"
        VESPER -> "VESPER"
        else -> "FINAL"
    }

    fun isWorldBoss(): Boolean = this === COLOSSUS || this === DROWNED_OVERLORD || this === MAGMA_TYRANT ||
        this === WINTER_SOVEREIGN || this === SHADOW_WARLORD

    fun worldOf(): Int = when (this) {
        VINE, BOG, BEAST, ROOT_WARDEN, MARSH_HYDRA, DROWNED_OVERLORD -> 1
        IMP, MAGMA_HOUND, ASH_ARCHER, EMBER_GOLEM, TWIN_ASH, MAGMA_TYRANT -> 2
        FROST, ICE_GOLEM, SNOW_STALKER, GLACIAL_SENTINEL, FROZEN_TWIN, WINTER_SOVEREIGN -> 3
        VESPER, FINAL, SHADOW_KNIGHT, VOID_CASTER, NIGHT_HOUND, SHADOW_CHAMPION, CITADEL_KEEPER, SHADOW_WARLORD -> 4
        else -> 0
    }

    companion object {
        val SLIME = EnemyKind(Ai.HOPPER, 36f, 30f, 27f, 8, 55f, 4, 0xFF1E3D40, 0xFF59F2DE, 0xFFFFF7C0)
        val BONE = EnemyKind(Ai.WALKER, 34f, 48f, 44f, 11, 78f, 6, 0xFFE9F2F4, 0xFF59F2DE, 0xFFFF7A3C)
        val WRAITH = EnemyKind(Ai.FLYER, 36f, 42f, 24f, 8, 40f, 6, 0xFF14282B, 0xFF59F2DE, 0xFFB8FFF2)
        val WARDEN = EnemyKind(Ai.BRUTE, 70f, 88f, 140f, 12, 65f, 45, 0xFF3A4A52, 0xFF59F2DE, 0xFFFF5C7A, true, Elem.GROUND, Elem.LIGHTNING)
        val HOUND = EnemyKind(Ai.TWIN, 90f, 56f, 180f, 14, 130f, 60, 0xFF342B44, 0xFF59F2DE, 0xFFFF7A3C, true, Elem.GROUND, Elem.LIGHTNING)
        val COLOSSUS = EnemyKind(Ai.BOSS, 114f, 130f, 320f, 16, 50f, 120, 0xFF1E3D40, 0xFF59F2DE, 0xFFFFB84D, true, Elem.GROUND, Elem.LIGHTNING)
        val VINE = EnemyKind(Ai.WALKER, 40f, 44f, 34f, 10, 68f, 5, 0xFF1D3D2B, 0xFF57E389, 0xFFC8FF9B)
        val BOG = EnemyKind(Ai.FLYER, 38f, 44f, 30f, 9, 46f, 6, 0xFF12281B, 0xFF57E389, 0xFFD9FFE0)
        val BEAST = EnemyKind(Ai.CHARGER, 74f, 56f, 70f, 13, 120f, 8, 0xFF2C4A32, 0xFF7CF5A8, 0xFFFFD27A)
        val ROOT_WARDEN = EnemyKind(Ai.BRUTE, 78f, 94f, 210f, 14, 62f, 55, 0xFF2B4A2E, 0xFF7CF5A8, 0xFFE8FFC2, true, Elem.WATER, Elem.NATURE)
        val MARSH_HYDRA = EnemyKind(Ai.HYDRA, 96f, 96f, 240f, 15, 44f, 65, 0xFF24402C, 0xFF57E389, 0xFFFFE27A, true, Elem.WATER, Elem.NATURE)
        val DROWNED_OVERLORD = EnemyKind(Ai.BOSS, 122f, 140f, 460f, 18, 52f, 150, 0xFF123026, 0xFF7CF5A8, 0xFF9BFFD0, true, Elem.WATER, Elem.NATURE)
        val IMP = EnemyKind(Ai.HOPPER, 34f, 38f, 30f, 10, 96f, 5, 0xFF43221A, 0xFFFF7A3C, 0xFFFFE27A)
        val MAGMA_HOUND = EnemyKind(Ai.CHARGER, 72f, 52f, 68f, 13, 138f, 8, 0xFF3A1A12, 0xFFFF7A3C, 0xFFFFB067)
        val ASH_ARCHER = EnemyKind(Ai.ARCHER, 34f, 46f, 40f, 9, 58f, 7, 0xFF2A2028, 0xFFFFB067, 0xFFFFE27A)
        val EMBER_GOLEM = EnemyKind(Ai.GOLEM, 96f, 112f, 250f, 15, 48f, 60, 0xFF42211A, 0xFFFF7A3C, 0xFFFFD27A, true, Elem.FIRE, Elem.WATER)
        val TWIN_ASH = EnemyKind(Ai.TWIN, 92f, 58f, 230f, 15, 145f, 65, 0xFF2E1712, 0xFFFFB067, 0xFFFF8A3D, true, Elem.FIRE, Elem.WATER)
        val MAGMA_TYRANT = EnemyKind(Ai.BOSS, 126f, 146f, 520f, 19, 54f, 170, 0xFF3A120A, 0xFFFF7A3C, 0xFFFFD27A, true, Elem.FIRE, Elem.WATER)
        val FROST = EnemyKind(Ai.FLYER, 38f, 44f, 32f, 11, 48f, 6, 0xFF15283C, 0xFF7AD7FF, 0xFFEAF7FF)
        val ICE_GOLEM = EnemyKind(Ai.WALKER, 66f, 80f, 115f, 13, 50f, 8, 0xFF23415F, 0xFFB5ECFF, 0xFF7AD7FF)
        val SNOW_STALKER = EnemyKind(Ai.CHARGER, 70f, 50f, 66f, 12, 152f, 8, 0xFF1B3350, 0xFFB5ECFF, 0xFF9BDFFF)
        val GLACIAL_SENTINEL = EnemyKind(Ai.BRUTE, 80f, 96f, 230f, 14, 60f, 55, 0xFF22405C, 0xFFB5ECFF, 0xFFD9F4FF, true, Elem.WATER, Elem.FIRE)
        val FROZEN_TWIN = EnemyKind(Ai.TWIN, 92f, 58f, 240f, 15, 148f, 65, 0xFF1B3350, 0xFFB5ECFF, 0xFF9BDFFF, true, Elem.WATER, Elem.FIRE)
        val WINTER_SOVEREIGN = EnemyKind(Ai.BOSS, 124f, 144f, 540f, 19, 52f, 175, 0xFF0F2B4A, 0xFFB5ECFF, 0xFFEAF7FF, true, Elem.WATER, Elem.FIRE)
        val SHADOW_KNIGHT = EnemyKind(Ai.WALKER, 46f, 56f, 82f, 14, 92f, 9, 0xFF2C2147, 0xFFB07CFF, 0xFFFF5C7A)
        val VOID_CASTER = EnemyKind(Ai.CASTER, 38f, 50f, 48f, 12, 52f, 8, 0xFF1A142C, 0xFFB07CFF, 0xFFD1B3FF)
        val NIGHT_HOUND = EnemyKind(Ai.CHARGER, 78f, 54f, 76f, 14, 160f, 9, 0xFF181026, 0xFFB07CFF, 0xFFFF6A7A)
        val SHADOW_CHAMPION = EnemyKind(Ai.TWIN, 96f, 60f, 250f, 16, 152f, 70, 0xFF241A3C, 0xFFD1B3FF, 0xFFFF5C7A, true, Elem.LIGHTNING, Elem.GROUND)
        val CITADEL_KEEPER = EnemyKind(Ai.GOLEM, 100f, 116f, 270f, 16, 50f, 65, 0xFF1E1634, 0xFFB07CFF, 0xFFD1B3FF, true, Elem.LIGHTNING, Elem.GROUND)
        val SHADOW_WARLORD = EnemyKind(Ai.BOSS, 128f, 148f, 580f, 20, 56f, 190, 0xFF1E1038, 0xFFB07CFF, 0xFFFF5C7A, true, Elem.LIGHTNING, Elem.GROUND)
        val VESPER = EnemyKind(Ai.VESPER, 100f, 122f, 620f, 21, 120f, 240, 0xFF0A1318, 0xFFFF4D5E, 0xFFFF8A9A, true, Elem.WATER, Elem.LIGHTNING)
        val FINAL = EnemyKind(Ai.FINAL, 140f, 156f, 900f, 22, 58f, 400, 0xFF140C22, 0xFFFF5C7A, 0xFFFFF0A8, true, Elem.NONE, Elem.NONE)

        val all: List<EnemyKind> = listOf(
            SLIME, BONE, WRAITH, WARDEN, HOUND, COLOSSUS,
            VINE, BOG, BEAST, ROOT_WARDEN, MARSH_HYDRA, DROWNED_OVERLORD,
            IMP, MAGMA_HOUND, ASH_ARCHER, EMBER_GOLEM, TWIN_ASH, MAGMA_TYRANT,
            FROST, ICE_GOLEM, SNOW_STALKER, GLACIAL_SENTINEL, FROZEN_TWIN, WINTER_SOVEREIGN,
            SHADOW_KNIGHT, VOID_CASTER, NIGHT_HOUND, SHADOW_CHAMPION, CITADEL_KEEPER, SHADOW_WARLORD,
            VESPER, FINAL
        )
    }
}

fun bossSequence(kind: EnemyKind): List<Atk> = when (kind) {
    EnemyKind.COLOSSUS -> listOf(Atk.SLAM, Atk.VOLLEY, Atk.CHARGE, Atk.SLAM, Atk.VOLLEY)
    EnemyKind.DROWNED_OVERLORD -> listOf(Atk.SUMMON, Atk.WAVE, Atk.VOLLEY, Atk.SLAM, Atk.SUMMON, Atk.WAVE)
    EnemyKind.MAGMA_TYRANT -> listOf(Atk.PILLARS, Atk.WAVE, Atk.SLAM, Atk.VOLLEY, Atk.PILLARS)
    EnemyKind.WINTER_SOVEREIGN -> listOf(Atk.SPIKES, Atk.BLIZZARD, Atk.CHARGE, Atk.VOLLEY, Atk.BLIZZARD)
    EnemyKind.SHADOW_WARLORD -> listOf(Atk.VOLLEY, Atk.TELEPORT, Atk.PILLARS, Atk.CHARGE, Atk.BLIZZARD)
    EnemyKind.VESPER -> listOf(Atk.TELEPORT, Atk.VOLLEY, Atk.CHARGE, Atk.TELEPORT, Atk.SLAM)
    EnemyKind.FINAL -> listOf(
        Atk.VOLLEY, Atk.WAVE, Atk.PILLARS, Atk.BLIZZARD, Atk.SPIKES,
        Atk.SUMMON, Atk.TELEPORT, Atk.SLAM, Atk.CHARGE, Atk.VOLLEY
    )
    else -> listOf(Atk.SLAM, Atk.VOLLEY)
}

fun bossVulnTime(kind: EnemyKind): Float = when (kind) {
    EnemyKind.VESPER -> 1.1f
    EnemyKind.FINAL -> 1.5f
    EnemyKind.COLOSSUS -> 2.1f
    else -> 1.8f
}

fun bossPause(kind: EnemyKind): Float = when (kind) {
    EnemyKind.VESPER -> 0.55f
    EnemyKind.FINAL -> 0.7f
    EnemyKind.SHADOW_WARLORD -> 0.85f
    else -> 1.1f
}

private fun ang(dy: Float, dx: Float): Float = atan2(dy, dx)

fun stepEnemy(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.stunT > 0f || e.rootT > 0f) {
        e.vx = 0f
        if (e.kind.ai != Ai.FLYER && e.kind.ai != Ai.CASTER) eng.moveEnemy(e, dt)
        return
    }
    val d = if (e.chillT > 0f) dt * 0.45f else dt
    when (e.kind.ai) {
        Ai.HOPPER -> aiHopper(eng, e, d)
        Ai.WALKER -> aiWalker(eng, e, d)
        Ai.FLYER -> aiFlyer(eng, e, d)
        Ai.ARCHER -> aiArcher(eng, e, d)
        Ai.CHARGER -> aiCharger(eng, e, d)
        Ai.CASTER -> aiCaster(eng, e, d)
        Ai.BRUTE -> aiBrute(eng, e, d)
        Ai.TWIN -> aiTwin(eng, e, d)
        Ai.HYDRA -> aiHydra(eng, e, d)
        Ai.GOLEM -> aiGolem(eng, e, d)
        Ai.BOSS, Ai.VESPER -> aiPatternBoss(eng, e, d)
        Ai.FINAL -> aiFinalBoss(eng, e, d)
    }
}

// Enemies never walk into a hole. At a lip they either clear the gap with a jump or turn
// around and stay on the ledge, and a fall is caught before it becomes one.
fun keepUnstuck(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.ledgeCd > 0f) e.ledgeCd -= dt
    if (!e.onGround) return
    val half = e.kind.w * 0.5f
    val aheadX = e.x + e.dir * (half + 12f)
    if (eng.solidAt(aheadX, e.y + 8f)) {
        if (e.hitWall) e.stuckT += dt else e.stuckT = 0f
        if (e.stuckT > 0.4f) {
            e.stuckT = 0f
            e.dir = -e.dir
        }
        return
    }
    var probe = 16f
    var landing = false
    while (probe <= 144f) {
        if (eng.solidAt(e.x + e.dir * (half + probe), e.y + 8f)) {
            landing = true
            break
        }
        probe += 8f
    }
    // Only the AIs that keep the jump's horizontal speed can clear a gap. Everyone
    // else turns at the lip, so no enemy ever leaps into a pit.
    val canJump = e.kind.ai == Ai.WALKER || e.kind.ai == Ai.HOPPER || e.kind.ai == Ai.ARCHER
    val jumpVx = max(e.kind.speed * 1.2f, 190f)
    val jumpReach = jumpVx * (2f * 470f / 1500f) - 8f
    if (landing && canJump && probe <= min(112f, jumpReach)) {
        if (e.ledgeCd <= 0f) {
            e.vy = -470f
            e.onGround = false
            e.ledgeCd = 0.85f
        }
        e.vx = e.dir * jumpVx
    } else {
        e.dir = -e.dir
        e.vx = 0f
        e.stuckT = 0f
        e.ledgeCd = 0.4f
    }
}

private fun maybeThrow(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.kind.boss || e.kind.h >= 70f) {
        e.throwCd -= dt
        if (e.throwCd <= 0f && abs(eng.px - e.x) < 700f) {
            if (eng.tryThrowPlatform(e)) e.throwCd = 6.5f + (e.index % 3)
            else e.throwCd = 1.5f
        }
    }
}

private fun aiHopper(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.onGround) {
        if (e.timer <= 0f) {
            e.timer = 1.2f - (e.kind.worldOf() * 0.05f)
            e.dir = if (eng.px > e.x) 1 else -1
            // A hop only launches when the ground continues under the landing spot.
            val hopReach = e.kind.speed * 0.4f
            if (eng.solidAt(e.x + e.dir * (e.kind.w * 0.5f + hopReach + 10f), e.y + 8f)) {
                e.vy = -300f
                e.onGround = false
            } else {
                e.dir = -e.dir
                e.timer = 0.4f
            }
        }
        e.vx = e.dir * e.kind.speed
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun aiWalker(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.onGround) {
        if (abs(eng.px - e.x) < 320f) e.dir = if (eng.px > e.x) 1 else -1
        val near = abs(eng.px - e.x) < 90f
        e.vx = e.dir * e.kind.speed * if (near) 1.35f else 1f
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun aiFlyer(eng: GameEngine, e: Enemy, dt: Float) {
    e.timer += dt
    e.x = e.homeX + sin(e.timer * 1.25f + e.index) * 55f
    e.y = e.homeY + sin(e.timer * 2.05f + e.index) * 18f
    val travel = cos(e.timer * 1.25f + e.index) * 55f * 1.25f
    if (travel > 6f) e.dir = 1 else if (travel < -6f) e.dir = -1
    e.vx = 0f
    e.vy = 0f
    e.shootCd -= dt
    if (e.shootCd <= 0f && abs(eng.px - e.x) < 560f) {
        e.shootCd = 2.2f
        val a = ang((eng.py - 26f) - e.y, eng.px - e.x)
        val sp = 195f + eng.spec.num * 7f
        eng.shots.add(Shot(e.x, e.y - 10f, cos(a) * sp, sin(a) * sp, 9f, max(4, eng.spec.dmg - 2)))
        eng.burst(e.x, e.y - 10f, 4, e.kind.eye)
    }
}

private fun aiArcher(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.onGround) {
        val dx = eng.px - e.x
        e.dir = if (dx > 0f) 1 else -1
        e.vx = when {
            abs(dx) < 170f -> -e.dir * e.kind.speed
            abs(dx) > 380f -> e.dir * e.kind.speed
            else -> 0f
        }
    }
    e.shootCd -= dt
    if (e.shootCd <= 0f && abs(eng.px - e.x) < 640f) {
        e.shootCd = 1.9f
        val a = ang((eng.py - 24f) - (e.y - 30f), eng.px - e.x)
        eng.shots.add(Shot(e.x, e.y - 30f, cos(a) * 330f, sin(a) * 330f, 7f, e.dmg))
        eng.burst(e.x + e.dir * 12f, e.y - 30f, 3, e.kind.eye)
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun aiCharger(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed
        e.timer -= dt
        if (e.timer <= 0f && e.onGround && abs(eng.px - e.x) < 520f) {
            e.state = 1
            e.timer = 0.3f
            e.vx = 0f
        }
    } else if (e.state == 1) {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            e.state = 2
            e.timer = 0.55f
            e.vx = e.dir * e.kind.speed * 3.1f
        }
    } else {
        e.timer -= dt
        if (e.timer <= 0f || e.hitWall) {
            e.state = 0
            e.timer = 1.6f
            e.vx = 0f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
    maybeThrow(eng, e, dt)
}

private fun aiCaster(eng: GameEngine, e: Enemy, dt: Float) {
    e.timer += dt
    e.x = e.homeX + sin(e.timer * 0.8f + e.index) * 40f
    e.y = e.homeY + sin(e.timer * 1.6f + e.index) * 14f
    e.dir = if (eng.px > e.x) 1 else -1
    e.vx = 0f
    e.vy = 0f
    e.shootCd -= dt
    if (e.shootCd <= 0f && abs(eng.px - e.x) < 520f) {
        e.shootCd = 2.6f
        val a = ang((eng.py - 20f) - (e.y - 12f), eng.px - e.x)
        eng.shots.add(Shot(e.x, e.y - 12f, cos(a) * 240f, sin(a) * 240f, 11f, e.dmg))
        eng.burst(e.x, e.y - 12f, 5, e.kind.eye)
    }
}

private fun aiBrute(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed
        e.timer -= dt
        if (e.timer <= 0f && e.onGround && abs(eng.px - e.x) < 240f) {
            e.state = 1
            e.timer = 0.55f
            e.vx = 0f
        }
    } else {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = 2.1f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
    maybeThrow(eng, e, dt)
}

private fun aiTwin(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed
        e.timer -= dt
        if (e.timer <= 0f && e.onGround) {
            e.state = 1
            e.timer = 0.35f
            e.vx = 0f
        }
    } else if (e.state == 1) {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            e.state = 2
            e.timer = 0.6f
            e.vy = -420f
            e.vx = e.dir * e.kind.speed * 2.2f
        }
    } else {
        e.timer -= dt
        if (e.timer <= 0f || e.onGround) {
            e.state = 0
            e.timer = 1.4f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
    maybeThrow(eng, e, dt)
}

private fun aiHydra(eng: GameEngine, e: Enemy, dt: Float) {
    e.dir = if (eng.px > e.x) 1 else -1
    e.vx = e.dir * e.kind.speed * 0.6f
    e.shootCd -= dt
    if (e.shootCd <= 0f) {
        e.shootCd = 2.4f
        for (k in -1..1) {
            val a = ang((eng.py - 22f) - (e.y - 60f), eng.px - (e.x + k * 30f))
            eng.shots.add(Shot(e.x + k * 30f, e.y - 60f, cos(a) * 210f, sin(a) * 210f, 8f, e.dmg))
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
    maybeThrow(eng, e, dt)
}

private fun aiGolem(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed
        e.timer -= dt
        if (e.timer <= 0f && e.onGround && abs(eng.px - e.x) < 420f) {
            e.state = 1
            e.timer = 0.6f
        }
    } else {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = 2.0f
            eng.groundWave(e, e.dir, 1.3f)
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
    maybeThrow(eng, e, dt)
}

private fun aiPatternBoss(eng: GameEngine, e: Enemy, dt: Float) {
    val seq = bossSequence(e.kind)
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 1
            e.timer = bossPause(e.kind)
            e.actionCount = (e.actionCount + 1) % seq.size
            eng.bossTelegraph(e, seq[e.actionCount])
        }
    } else if (e.state == 1) {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            when (seq[e.actionCount]) {
                Atk.SLAM -> {
                    eng.addRing(e.x, GROUND_Y - 4f, 12f, 150f, 0.4f, e.kind.eye, 5f)
                    if (abs(eng.px - e.x) < 170f) eng.hurt(e.dmg, e.x)
                    eng.shake = max(eng.shake, 9f)
                }
                Atk.WAVE -> eng.groundWave(e, e.dir, 1.2f)
                Atk.VOLLEY -> {
                    for (k in -1..1) {
                        val a = ang((eng.py - 24f) - (e.y - 60f), eng.px - (e.x + k * 26f))
                        eng.shots.add(Shot(e.x + k * 26f, e.y - 60f, cos(a) * 280f, sin(a) * 280f, 9f, e.dmg))
                    }
                }
                Atk.SUMMON -> {
                    eng.spawnAdd(EnemyKind.SLIME, e.x - 90f, GROUND_Y, 0.7f, e.dmg / 2)
                    eng.spawnAdd(EnemyKind.SLIME, e.x + 90f, GROUND_Y, 0.7f, e.dmg / 2)
                }
                Atk.PILLARS -> {
                    for (k in -1..1) {
                        val px2 = clampf(eng.px + k * 150f, 60f, eng.levelW - 60f)
                        eng.shots.add(Shot(px2, GROUND_Y - 16f, 0f, -420f, 20f, e.dmg, 1.1f, false, 2))
                    }
                }
                Atk.BLIZZARD -> {
                    for (k in 0 until 5) {
                        val a = -1.2f + k * 0.6f
                        eng.shots.add(Shot(e.x, e.y - 60f, cos(a) * 220f, sin(a) * 220f, 9f, e.dmg))
                    }
                }
                Atk.SPIKES -> {
                    for (k in 0 until 3) {
                        eng.spawnAdd(EnemyKind.FROST, e.x + (k - 1) * 120f, 300f, 0.8f, e.dmg / 2)
                    }
                }
                Atk.TELEPORT -> {
                    e.x = clampf(eng.px + (if (eng.px > e.x) -160f else 160f), 200f, eng.levelW - 200f)
                    eng.burst(e.x, e.y - e.kind.h * 0.5f, 16, e.kind.accent)
                }
                Atk.CHARGE -> {
                    e.vx = e.dir * e.kind.speed * 3f
                    e.timer = 0.8f
                    return
                }
            }
            e.vuln = bossVulnTime(e.kind)
            e.state = 2
            e.timer = bossVulnTime(e.kind)
        }
    } else {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = 1.3f
        }
    }
    eng.moveEnemy(e, dt)
}

private fun aiFinalBoss(eng: GameEngine, e: Enemy, dt: Float) {
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 1
            e.timer = 0.6f
            e.actionCount = (e.actionCount + 1) % 10
            eng.bossTelegraph(e, Atk.VOLLEY)
        }
    } else if (e.state == 1) {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            val seq = bossSequence(e.kind)
            val atk = seq[e.actionCount % seq.size]
            if (atk == Atk.PILLARS || atk == Atk.BLIZZARD) {
                for (k in 0 until 6) {
                    val a = -1.4f + k * 0.56f
                    eng.shots.add(Shot(e.x, e.y - 70f, cos(a) * 240f, sin(a) * 240f, 10f, e.dmg))
                }
            } else if (atk == Atk.SUMMON) {
                eng.spawnAdd(EnemyKind.SHADOW_KNIGHT, e.x - 100f, GROUND_Y, 0.8f, e.dmg / 2)
                eng.spawnAdd(EnemyKind.SHADOW_KNIGHT, e.x + 100f, GROUND_Y, 0.8f, e.dmg / 2)
            } else if (atk == Atk.TELEPORT) {
                e.x = clampf(eng.px + (if (eng.px > e.x) -180f else 180f), 220f, eng.levelW - 220f)
            } else {
                eng.bossTelegraph(e, atk)
                eng.groundWave(e, e.dir, 1.4f)
            }
            e.vuln = bossVulnTime(e.kind)
            e.state = 2
            e.timer = bossVulnTime(e.kind)
            if (e.hp < e.maxHp * 0.5f && e.phase == 0) e.phase = 1
        }
    } else {
        e.timer -= dt
        e.vx = 0f
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = 1.1f
            if (e.phase == 1) e.timer = 0.8f
        }
    }
    eng.moveEnemy(e, dt)
}

private fun DrawScopeUnused(e: Enemy): Float = e.hp * 0f
