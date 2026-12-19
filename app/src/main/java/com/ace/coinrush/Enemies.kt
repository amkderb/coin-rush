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
    val boss: Boolean = false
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
        val WARDEN = EnemyKind(Ai.BRUTE, 70f, 88f, 140f, 12, 65f, 45, 0xFF3A4A52, 0xFF59F2DE, 0xFFFF5C7A, true)
        val HOUND = EnemyKind(Ai.TWIN, 90f, 56f, 180f, 14, 130f, 60, 0xFF342B44, 0xFF59F2DE, 0xFFFF7A3C, true)
        val COLOSSUS = EnemyKind(Ai.BOSS, 114f, 130f, 320f, 16, 50f, 120, 0xFF1E3D40, 0xFF59F2DE, 0xFFFFB84D, true)
        val VINE = EnemyKind(Ai.WALKER, 40f, 44f, 34f, 10, 68f, 5, 0xFF1D3D2B, 0xFF57E389, 0xFFC8FF9B)
        val BOG = EnemyKind(Ai.FLYER, 38f, 44f, 30f, 9, 46f, 6, 0xFF12281B, 0xFF57E389, 0xFFD9FFE0)
        val BEAST = EnemyKind(Ai.CHARGER, 74f, 56f, 70f, 13, 120f, 8, 0xFF2C4A32, 0xFF7CF5A8, 0xFFFFD27A)
        val ROOT_WARDEN = EnemyKind(Ai.BRUTE, 78f, 94f, 210f, 14, 62f, 55, 0xFF2B4A2E, 0xFF7CF5A8, 0xFFE8FFC2, true)
        val MARSH_HYDRA = EnemyKind(Ai.HYDRA, 96f, 96f, 240f, 15, 44f, 65, 0xFF24402C, 0xFF57E389, 0xFFFFE27A, true)
        val DROWNED_OVERLORD = EnemyKind(Ai.BOSS, 122f, 140f, 460f, 18, 52f, 150, 0xFF123026, 0xFF7CF5A8, 0xFF9BFFD0, true)
        val IMP = EnemyKind(Ai.HOPPER, 34f, 38f, 30f, 10, 96f, 5, 0xFF43221A, 0xFFFF7A3C, 0xFFFFE27A)
        val MAGMA_HOUND = EnemyKind(Ai.CHARGER, 72f, 52f, 68f, 13, 138f, 8, 0xFF3A1A12, 0xFFFF7A3C, 0xFFFFB067)
        val ASH_ARCHER = EnemyKind(Ai.ARCHER, 34f, 46f, 40f, 9, 58f, 7, 0xFF2A2028, 0xFFFFB067, 0xFFFFE27A)
        val EMBER_GOLEM = EnemyKind(Ai.GOLEM, 96f, 112f, 250f, 15, 48f, 60, 0xFF42211A, 0xFFFF7A3C, 0xFFFFD27A, true)
        val TWIN_ASH = EnemyKind(Ai.TWIN, 92f, 58f, 230f, 15, 145f, 65, 0xFF2E1712, 0xFFFFB067, 0xFFFF8A3D, true)
        val MAGMA_TYRANT = EnemyKind(Ai.BOSS, 126f, 146f, 520f, 19, 54f, 170, 0xFF3A120A, 0xFFFF7A3C, 0xFFFFD27A, true)
        val FROST = EnemyKind(Ai.FLYER, 38f, 44f, 32f, 11, 48f, 6, 0xFF15283C, 0xFF7AD7FF, 0xFFEAF7FF)
        val ICE_GOLEM = EnemyKind(Ai.WALKER, 66f, 80f, 115f, 13, 50f, 8, 0xFF23415F, 0xFFB5ECFF, 0xFF7AD7FF)
        val SNOW_STALKER = EnemyKind(Ai.CHARGER, 70f, 50f, 66f, 12, 152f, 8, 0xFF1B3350, 0xFFB5ECFF, 0xFF9BDFFF)
        val GLACIAL_SENTINEL = EnemyKind(Ai.BRUTE, 80f, 96f, 230f, 14, 60f, 55, 0xFF22405C, 0xFFB5ECFF, 0xFFD9F4FF, true)
        val FROZEN_TWIN = EnemyKind(Ai.TWIN, 92f, 58f, 240f, 15, 148f, 65, 0xFF1B3350, 0xFFB5ECFF, 0xFF9BDFFF, true)
        val WINTER_SOVEREIGN = EnemyKind(Ai.BOSS, 124f, 144f, 540f, 19, 52f, 175, 0xFF0F2B4A, 0xFFB5ECFF, 0xFFEAF7FF, true)
        val SHADOW_KNIGHT = EnemyKind(Ai.WALKER, 46f, 56f, 82f, 14, 92f, 9, 0xFF2C2147, 0xFFB07CFF, 0xFFFF5C7A)
        val VOID_CASTER = EnemyKind(Ai.CASTER, 38f, 50f, 48f, 12, 52f, 8, 0xFF1A142C, 0xFFB07CFF, 0xFFD1B3FF)
        val NIGHT_HOUND = EnemyKind(Ai.CHARGER, 78f, 54f, 76f, 14, 160f, 9, 0xFF181026, 0xFFB07CFF, 0xFFFF6A7A)
        val SHADOW_CHAMPION = EnemyKind(Ai.TWIN, 96f, 60f, 250f, 16, 152f, 70, 0xFF241A3C, 0xFFD1B3FF, 0xFFFF5C7A, true)
        val CITADEL_KEEPER = EnemyKind(Ai.GOLEM, 100f, 116f, 270f, 16, 50f, 65, 0xFF1E1634, 0xFFB07CFF, 0xFFD1B3FF, true)
        val SHADOW_WARLORD = EnemyKind(Ai.BOSS, 128f, 148f, 580f, 20, 56f, 190, 0xFF1E1038, 0xFFB07CFF, 0xFFFF5C7A, true)
        val VESPER = EnemyKind(Ai.VESPER, 100f, 122f, 620f, 21, 120f, 240, 0xFF0A1318, 0xFFFF4D5E, 0xFFFF8A9A, true)
        val FINAL = EnemyKind(Ai.FINAL, 140f, 156f, 900f, 22, 58f, 400, 0xFF140C22, 0xFFFF5C7A, 0xFFFFF0A8, true)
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
    when (e.kind.ai) {
        Ai.HOPPER -> aiHopper(eng, e, dt)
        Ai.WALKER -> aiWalker(eng, e, dt)
        Ai.FLYER -> aiFlyer(eng, e, dt)
        Ai.ARCHER -> aiArcher(eng, e, dt)
        Ai.CHARGER -> aiCharger(eng, e, dt)
        Ai.CASTER -> aiCaster(eng, e, dt)
        Ai.BRUTE -> aiBrute(eng, e, dt)
        Ai.TWIN -> aiTwin(eng, e, dt)
        Ai.HYDRA -> aiHydra(eng, e, dt)
        Ai.GOLEM -> aiGolem(eng, e, dt)
        Ai.BOSS, Ai.VESPER -> aiPatternBoss(eng, e, dt)
        Ai.FINAL -> aiFinalBoss(eng, e, dt)
    }
}

// Nothing may stand on a ledge forever: walk off, hop down, and climb out of a
// corner instead of grinding against a wall.
fun keepUnstuck(eng: GameEngine, e: Enemy, dt: Float) {
    if (!e.onGround) return
    val aheadX = e.x + e.dir * (e.kind.w * 0.5f + 18f)
    val groundAhead = eng.solidAt(aheadX, e.y + 6f)
    if (!groundAhead) {
        e.vy = -180f
        e.onGround = false
        e.stuckT = 0f
        return
    }
    if (e.hitWall) e.stuckT += dt else e.stuckT = 0f
    if (e.stuckT > 0.45f) {
        e.vy = -460f
        e.onGround = false
        e.stuckT = 0f
        e.dir = -e.dir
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
            e.vy = -300f
            e.onGround = false
            e.dir = if (eng.px > e.x) 1 else -1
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
        e.vx = 0f
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 2
            e.dir = if (eng.px > e.x) 1 else -1
            val dx = clampf((eng.px - e.x) * 1.1f, -260f, 260f)
            e.vx = dx * 1.15f
            e.vy = -520f
            e.onGround = false
        }
    } else if (e.state == 2) {
        if (e.onGround) {
            e.state = 0
            e.timer = 1.3f
            e.vx = 0f
            eng.shake = max(eng.shake, 4f)
            eng.burst(e.x, GROUND_Y, 8, e.kind.accent)
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun aiCaster(eng: GameEngine, e: Enemy, dt: Float) {
    e.timer += dt
    e.dir = if (eng.px > e.x) 1 else -1
    val want = if (eng.px > e.x) -150f else 150f
    e.x = e.homeX + want * 0.35f + sin(e.timer * 1.1f) * 26f
    e.y = e.homeY - 40f + sin(e.timer * 1.9f) * 16f
    e.vx = 0f
    e.vy = 0f
    e.shootCd -= dt
    if (e.shootCd <= 0f) {
        e.shootCd = 2.0f
        val baseA = ang((eng.py - 24f) - e.y, eng.px - e.x)
        for (i in -1..1) {
            val a = baseA + i * 0.24f
            eng.shots.add(Shot(e.x, e.y - 8f, cos(a) * 220f, sin(a) * 220f, 8f, max(5, e.dmg - 2)))
        }
        eng.burst(e.x, e.y - 8f, 8, e.kind.accent)
    }
    if (abs(eng.px - e.x) < 70f && e.state == 0) {
        e.state = 1
        e.homeX = clampf(eng.px + (if (eng.px > e.x) -220f else 220f), 140f, eng.levelW - 140f)
        eng.burst(e.x, e.y - 10f, 10, e.kind.accent)
    }
    if (e.state == 1 && abs(eng.px - e.x) > 90f) e.state = 0
}

private fun aiBrute(eng: GameEngine, e: Enemy, dt: Float) {
    val enraged = e.hp < e.maxHp * 0.5f
    if (enraged && e.phase == 0) {
        e.phase = 1
        eng.shake = max(eng.shake, 12f)
        eng.burst(e.x, e.y - e.kind.h * 0.5f, 26, 0xFFFF5C7A)
        eng.bossPhaseT = 1f
        eng.addRing(e.x, e.y - e.kind.h * 0.5f, 24f, 210f, 0.6f, 0xFFFF5C7A, 8f)
    }
    maybeThrow(eng, e, dt)
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed * (if (e.vuln > 0f) 0.35f else 1f)
        e.timer -= dt
        if (e.timer <= 0f && e.onGround) {
            e.actionCount++
            if (abs(eng.px - e.x) < 230f) {
                e.state = 1
                e.timer = 0.55f
                e.vx = 0f
            } else {
                e.state = 2
                e.timer = 0.8f
            }
        }
    } else if (e.state == 1) {
        e.vx = 0f
        e.timer -= dt
        if (e.timer <= 0f) {
            eng.groundWave(e, -1, 1.05f)
            eng.groundWave(e, 1, 1.05f)
            eng.shake = max(eng.shake, 12f)
            eng.burst(e.x, GROUND_Y, 22, e.kind.accent)
            eng.addRing(e.x, GROUND_Y - 4f, 14f, 130f, 0.34f, e.kind.accent, 5f)
            e.vuln = if (enraged) 1.4f else 1.8f
            e.state = 4
            e.timer = 1.3f
        }
    } else if (e.state == 2) {
        e.vx = e.dir * 320f
        e.timer -= dt
        if (e.timer <= 0f || e.hitWall) {
            e.state = 4
            e.timer = 0.85f
            e.vx = 0f
        }
    } else {
        e.vx = moveToward(e.vx, 0f, 1200f * dt)
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = if (enraged) 1.4f else 2.0f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun aiTwin(eng: GameEngine, e: Enemy, dt: Float) {
    val enraged = e.hp < e.maxHp * 0.5f
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed * (if (e.vuln > 0f) 0.3f else 1f)
        e.timer -= dt
        if (e.timer <= 0f && e.onGround && abs(eng.px - e.x) < 620f) {
            e.state = 1
            e.timer = if (enraged) 0.22f else 0.3f
            e.vx = 0f
        }
    } else if (e.state == 1) {
        e.vx = 0f
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 2
            e.dir = if (eng.px > e.x) 1 else -1
            val dx = clampf((eng.px - e.x) * 1.1f, -280f, 280f)
            e.vx = dx * (if (enraged) 1.35f else 1.15f)
            e.vy = -540f
            e.onGround = false
        }
    } else if (e.state == 2) {
        if (e.onGround) {
            e.state = 4
            e.timer = if (enraged) 0.5f else 0.7f
            e.vx = 0f
            e.vuln = if (enraged) 0.9f else 1.2f
            eng.shake = max(eng.shake, 5f)
            eng.groundWave(e, -1, 0.9f)
            eng.groundWave(e, 1, 0.9f)
            eng.burst(e.x, GROUND_Y, 8, e.kind.accent)
        }
    } else {
        e.vx = moveToward(e.vx, 0f, 1500f * dt)
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = if (enraged) 1.0f else 1.4f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun aiHydra(eng: GameEngine, e: Enemy, dt: Float) {
    maybeThrow(eng, e, dt)
    if (e.vuln > 0f) {
        e.vx = 0f
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = 1.4f
        }
        eng.moveEnemy(e, dt)
        return
    }
    e.state = 0
    e.dir = if (eng.px > e.x) 1 else -1
    e.vx = 0f
    e.timer -= dt
    if (e.timer <= 0f) {
        e.timer = 2.6f
        e.actionCount++
        for (i in 0 until 3) {
            val baseA = ang((eng.py - 24f) - (e.y - 60f), eng.px - e.x)
            val a = baseA + (i - 1) * 0.26f
            eng.shots.add(Shot(e.x, e.y - 60f, cos(a) * 235f, sin(a) * 235f, 10f, max(5, e.dmg - 3)))
        }
        eng.burst(e.x, e.y - 60f, 12, e.kind.eye)
        if (e.actionCount % 3 == 0) eng.spawnAdd(EnemyKind.BOG, e.x - 60f, GROUND_Y - 40f, 1f, e.dmg)
        e.vuln = 1.6f
    }
    eng.moveEnemy(e, dt)
}

private fun aiGolem(eng: GameEngine, e: Enemy, dt: Float) {
    maybeThrow(eng, e, dt)
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * e.kind.speed * (if (e.vuln > 0f) 0.4f else 1f)
        e.timer -= dt
        if (e.timer <= 0f && e.onGround) {
            e.actionCount++
            if (abs(eng.px - e.x) > 300f) {
                e.state = 2
                e.timer = 0.7f
            } else {
                e.state = 1
                e.timer = 0.5f
                e.vx = 0f
            }
        }
    } else if (e.state == 1) {
        e.vx = 0f
        e.timer -= dt
        if (e.timer <= 0f) {
            eng.groundWave(e, -1, 1.1f)
            eng.groundWave(e, 1, 1.1f)
            eng.shake = max(eng.shake, 14f)
            eng.burst(e.x, GROUND_Y, 26, e.kind.accent)
            eng.addRing(e.x, GROUND_Y - 4f, 18f, 175f, 0.42f, e.kind.accent, 6f)
            e.vuln = 1.7f
            e.state = 4
            e.timer = 1.1f
        }
    } else if (e.state == 2) {
        e.vx = 0f
        e.timer -= dt
        if (e.timer <= 0f) {
            val baseA = ang((eng.py - 24f) - (e.y - 74f), eng.px - e.x)
            for (i in 0 until 3) {
                val a = baseA + (i - 1) * 0.22f
                eng.shots.add(Shot(e.x, e.y - 74f, cos(a) * 215f, sin(a) * 215f, 11f, max(5, e.dmg - 3)))
            }
            eng.burst(e.x, e.y - 74f, 12, e.kind.accent)
            e.state = 4
            e.timer = 0.8f
        }
    } else {
        e.vx = moveToward(e.vx, 0f, 1400f * dt)
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = 1.7f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun bossExec(eng: GameEngine, e: Enemy, atk: Atk) {
    val k = e.kind
    when (atk) {
        Atk.SLAM -> {
            eng.groundWave(e, -1, 1.15f)
            eng.groundWave(e, 1, 1.15f)
            eng.shake = max(eng.shake, 16f)
            eng.burst(e.x, GROUND_Y, 30, k.eye)
            eng.addRing(e.x, GROUND_Y - 4f, 18f, 200f, 0.44f, k.accent, 7f)
        }
        Atk.WAVE -> {
            for (i in 0 until 3) {
                eng.shots.add(Shot(e.x - 40f, GROUND_Y - 16f, -260f - i * 60f, 0f, 18f, e.dmg, 2.6f, true))
                eng.shots.add(Shot(e.x + 40f, GROUND_Y - 16f, 260f + i * 60f, 0f, 18f, e.dmg, 2.6f, true))
            }
            eng.shake = max(eng.shake, 13f)
            eng.burst(e.x, GROUND_Y, 26, k.accent)
        }
        Atk.VOLLEY -> {
            val n = if (k === EnemyKind.FINAL) 7 else 5
            val baseA = ang((eng.py - 24f) - (e.y - e.kind.h * 0.55f), eng.px - e.x)
            for (i in 0 until n) {
                val a = baseA + (i - (n - 1) / 2f) * 0.2f
                eng.shots.add(Shot(e.x, e.y - e.kind.h * 0.55f, cos(a) * 225f, sin(a) * 225f, 11f, max(5, e.dmg - 3)))
            }
            eng.burst(e.x, e.y - e.kind.h * 0.55f, 14, k.eye)
        }
        Atk.SUMMON -> {
            val add = when (k.worldOf()) {
                1 -> EnemyKind.BOG
                2 -> EnemyKind.IMP
                3 -> EnemyKind.FROST
                else -> EnemyKind.SHADOW_KNIGHT
            }
            eng.spawnAdd(add, e.x - 90f, GROUND_Y - 30f, 1f, e.dmg)
            eng.spawnAdd(add, e.x + 90f, GROUND_Y - 30f, 1f, e.dmg)
            eng.burst(e.x, e.y - 40f, 20, k.accent)
        }
        Atk.PILLARS -> {
            val base = eng.px
            for (i in -1..1) {
                val ex = clampf(base + i * 150f, 60f, eng.levelW - 60f)
                eng.shots.add(Shot(ex, 40f, 0f, 700f, 16f, e.dmg, 1.6f, false, 2))
            }
            eng.shake = max(eng.shake, 10f)
        }
        Atk.BLIZZARD -> {
            for (i in 0 until 6) {
                val ex = eng.camFocus - 260f + i * 110f
                eng.shots.add(Shot(clampf(ex, 40f, eng.levelW - 40f), 30f, 0f, 430f, 12f, max(4, e.dmg - 4), 2.2f, false, 2))
            }
        }
        Atk.SPIKES -> {
            for (i in 0 until 4) {
                val ex = clampf(eng.px + (i - 1) * 110f, 40f, eng.levelW - 40f)
                eng.shots.add(Shot(ex, GROUND_Y - 14f, 0f, 0f, 20f, e.dmg, 1.4f, true))
            }
            eng.burst(eng.px, GROUND_Y - 6f, 12, k.accent)
        }
        Atk.TELEPORT -> {
            val nx = clampf(eng.px + (if (eng.px > e.x) -190f else 190f), 120f, eng.levelW - 120f)
            eng.burst(e.x, e.y - e.kind.h * 0.5f, 16, k.accent)
            e.x = nx
            e.dir = if (eng.px > e.x) 1 else -1
            eng.burst(e.x, e.y - e.kind.h * 0.5f, 16, k.eye)
            val baseA = ang((eng.py - 24f) - (e.y - 60f), eng.px - e.x)
            for (i in -1..1) {
                eng.shots.add(Shot(e.x, e.y - 60f, cos(baseA + i * 0.22f) * 300f, sin(baseA + i * 0.22f) * 300f, 9f, max(5, e.dmg - 4)))
            }
        }
        Atk.CHARGE -> Unit
    }
}

private fun bossWindup(atk: Atk): Float = when (atk) {
    Atk.PILLARS -> 0.7f
    Atk.BLIZZARD -> 0.75f
    Atk.SPIKES -> 0.5f
    Atk.TELEPORT -> 0.35f
    Atk.CHARGE -> 0.45f
    Atk.SLAM, Atk.WAVE, Atk.VOLLEY, Atk.SUMMON -> 0.55f
}

private fun aiPatternBoss(eng: GameEngine, e: Enemy, dt: Float) {
    val k = e.kind
    maybeThrow(eng, e, dt)
    if (e.state == 0) {
        e.dir = if (eng.px > e.x) 1 else -1
        e.vx = e.dir * k.speed * (if (e.vuln > 0f) 0.25f else 1f)
        e.timer -= dt
        if (e.timer <= 0f && e.onGround) {
            val seq = bossSequence(k)
            val atk = seq[e.actionCount % seq.size]
            e.actionCount++
            e.vx = 0f
            e.state = 10 + atk.ordinal
            e.timer = bossWindup(atk)
            eng.bossTelegraph(e, atk)
        }
    } else if (e.state in 10..40) {
        e.vx = moveToward(e.vx, 0f, 900f * dt)
        e.timer -= dt
        if (e.timer <= 0f) {
            val atk = atkOfState(e.state)
            if (atk == Atk.CHARGE) {
                e.state = 95
                e.timer = 0.62f
                e.dir = if (eng.px > e.x) 1 else -1
                e.vx = e.dir * 520f
                eng.shake = max(eng.shake, 8f)
            } else {
                bossExec(eng, e, atk)
                e.state = 90
                e.timer = bossPause(k)
                e.vuln = bossVulnTime(k)
            }
        }
    } else if (e.state == 95) {
        e.timer -= dt
        if (e.timer <= 0f || e.hitWall) {
            e.vx = 0f
            e.state = 90
            e.timer = bossPause(k)
            e.vuln = bossVulnTime(k)
            eng.shake = max(eng.shake, 7f)
        }
    } else {
        e.vx = moveToward(e.vx, 0f, 1300f * dt)
        e.timer -= dt
        if (e.timer <= 0f) {
            e.state = 0
            e.timer = if (k === EnemyKind.VESPER) 0.55f else 0.9f
        }
    }
    keepUnstuck(eng, e, dt)
    eng.moveEnemy(e, dt)
}

private fun atkOfState(state: Int): Atk {
    val idx = state - 10
    val all = Atk.values()
    return if (idx in all.indices) all[idx] else Atk.SLAM
}

private fun aiFinalBoss(eng: GameEngine, e: Enemy, dt: Float) {
    val frac = (e.hp / e.maxHp).coerceIn(0f, 1f)
    val phase = when {
        frac > 0.8f -> 0
        frac > 0.6f -> 1
        frac > 0.4f -> 2
        frac > 0.2f -> 3
        else -> 4
    }
    if (phase != e.phase) {
        e.phase = phase
        e.vuln = 2.2f
        eng.bossPhaseT = 1f
        eng.shake = max(eng.shake, 16f)
        eng.burst(e.x, e.y - e.kind.h * 0.5f, 32, 0xFFFFE27A)
        eng.addRing(e.x, e.y - e.kind.h * 0.5f, 26f, 260f, 0.7f, 0xFFFFE27A, 9f)
    }
    aiPatternBoss(eng, e, dt)
}
