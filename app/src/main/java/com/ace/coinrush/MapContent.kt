package com.ace.coinrush

object MapContent {

    const val SECRET_BASE = 101

    val secretLevels: List<LevelSpec> = listOf(
        LevelSpec(101, 0, 10, "The Sealed Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.45f, 18, 91001L, "warden"),
        LevelSpec(102, 1, 10, "Rootbound Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.55f, 20, 91002L, "root_warden"),
        LevelSpec(103, 2, 10, "Cinder Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.65f, 22, 91003L, "ember_golem"),
        LevelSpec(104, 3, 10, "Rimebound Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.75f, 24, 91004L, "sentinel"),
        LevelSpec(105, 4, 10, "Sovereign Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.90f, 26, 91005L, "champion")
    )

    fun isSecret(id: Int): Boolean = id >= SECRET_BASE && id < 200

    fun isFinal(id: Int): Boolean = id == Content.FINAL_ID

    fun isEndless(id: Int): Boolean = id == Content.ENDLESS_ID

    fun secretLevel(world: Int): LevelSpec = secretLevels.getOrElse(world) { secretLevels[0] }

    fun level(id: Int): LevelSpec = when {
        isFinal(id) -> Content.finalLevel()
        isEndless(id) -> Content.endlessLevel(0)
        isSecret(id) -> secretLevels.firstOrNull { it.id == id } ?: Content.level(id)
        else -> Content.level(id)
    }

    fun secretUnlocked(save: SaveData, world: Int): Boolean =
        ("q_" + (world * 10 + 5)) in save.doneQuests

    fun bossOf(spec: LevelSpec): EnemyKind = when (spec.boss) {
        "warden" -> EnemyKind.WARDEN
        "hound" -> EnemyKind.HOUND
        "colossus" -> EnemyKind.COLOSSUS
        "root_warden" -> EnemyKind.ROOT_WARDEN
        "hydra" -> EnemyKind.MARSH_HYDRA
        "overlord" -> EnemyKind.DROWNED_OVERLORD
        "ember_golem" -> EnemyKind.EMBER_GOLEM
        "twin_ash" -> EnemyKind.TWIN_ASH
        "tyrant" -> EnemyKind.MAGMA_TYRANT
        "sentinel" -> EnemyKind.GLACIAL_SENTINEL
        "frozen_twin" -> EnemyKind.FROZEN_TWIN
        "sovereign" -> EnemyKind.WINTER_SOVEREIGN
        "champion" -> EnemyKind.SHADOW_CHAMPION
        "keeper" -> EnemyKind.CITADEL_KEEPER
        "warlord" -> EnemyKind.SHADOW_WARLORD
        "vesper" -> EnemyKind.VESPER
        else -> EnemyKind.COLOSSUS
    }

    fun worldBossKind(world: Int): EnemyKind = when (world) {
        0 -> EnemyKind.COLOSSUS
        1 -> EnemyKind.DROWNED_OVERLORD
        2 -> EnemyKind.MAGMA_TYRANT
        3 -> EnemyKind.WINTER_SOVEREIGN
        else -> EnemyKind.SHADOW_WARLORD
    }

    fun roster(world: Int): List<EnemyKind> = when (world) {
        1 -> listOf(EnemyKind.VINE, EnemyKind.BOG, EnemyKind.BEAST)
        2 -> listOf(EnemyKind.IMP, EnemyKind.MAGMA_HOUND, EnemyKind.ASH_ARCHER)
        3 -> listOf(EnemyKind.FROST, EnemyKind.ICE_GOLEM, EnemyKind.SNOW_STALKER)
        4 -> listOf(EnemyKind.SHADOW_KNIGHT, EnemyKind.VOID_CASTER, EnemyKind.NIGHT_HOUND)
        else -> listOf(EnemyKind.SLIME, EnemyKind.BONE, EnemyKind.WRAITH)
    }

    // Preview icons use the five base silhouettes, so every world's card shows its
    // enemies instead of a blank row.
    private fun iconKind(k: EnemyKind): EnemyKind = when {
        k.boss -> if (k.h >= 120f) EnemyKind.COLOSSUS else if (k.h >= 90f) EnemyKind.WARDEN else EnemyKind.HOUND
        k.ai == Ai.FLYER || k.ai == Ai.CASTER -> EnemyKind.WRAITH
        k.ai == Ai.HOPPER -> EnemyKind.SLIME
        else -> EnemyKind.BONE
    }

    fun enemyKinds(spec: LevelSpec): List<EnemyKind> {
        val r = roster(spec.world)
        val raw = when (spec.kind) {
            LevelKind.BOSS, LevelKind.FINAL -> listOf(bossOf(spec))
            LevelKind.MINI -> listOf(r[0], r[1], bossOf(spec))
            else -> {
                val out = ArrayList<EnemyKind>()
                out.add(r[0])
                if (spec.num >= 2) out.add(r[1])
                if (spec.num >= 4) out.add(r[2])
                out
            }
        }
        return raw.map { iconKind(it) }
    }

    // Normal levels spawn this many foes (see GameEngine.buildNormal); kill quests
    // read the same number so their target can never exceed what the level holds.
    fun normalEnemyCount(num: Int): Int = 5 + num / 2

    fun stars(attempts: Int): Int = when {
        attempts <= 0 -> 0
        attempts == 1 -> 3
        attempts <= 3 -> 2
        else -> 1
    }

    fun levelsDone(save: SaveData, world: Int): Int = (1..10).count { (world * 10 + it) in save.completed }

    // 2.21: stars earned across a world's ten stages (3 a stage, 30 max).
    fun worldStars(save: SaveData, world: Int): Int = (1..10).sumOf { n -> save.starsOf(world * 10 + n) }

    fun worldTrials(save: SaveData, world: Int): Int {
        val base = world * 10
        var n = 0
        if ((base + 1) in save.completed) n++
        if ((1..5).all { (base + it) in save.completed }) n++
        if ((base + 8) in save.completed || (base + 9) in save.completed) n++
        if ((base + 10) in save.completed) n++
        if (("q_" + (base + 5)) in save.doneQuests) n++
        return n
    }

    fun stageLabel(spec: LevelSpec): String = when {
        spec.id == Content.FINAL_ID -> "FINAL"
        spec.id == Content.ENDLESS_ID -> "ENDLESS"
        isSecret(spec.id) -> "SECRET"
        else -> Content.world(spec.world).roman + "-" + spec.num
    }
}
