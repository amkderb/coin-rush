package com.ace.coinrush

// The map's own view of the campaign: what a world holds, what the engine will
// actually spawn on a level, how many stars a clear earns, the five milestones
// behind each banner's ring, and the one secret trial every world hides.
// Kept beside Content so the level data and every existing save key stay as they are.

object MapContent {

    const val SECRET_BASE = 101

    // One hidden trial per world. Its id sits above the 1..50 range so no normal
    // level, quest, unlock rule or save key moves, and it grants no gate key.
    val secretLevels: List<LevelSpec> = listOf(
        LevelSpec(101, 0, 10, "The Sealed Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.45f, 18, 91001L, "warden"),
        LevelSpec(102, 1, 10, "Rootbound Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.55f, 20, 91002L, "hound"),
        LevelSpec(103, 2, 10, "Cinder Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.65f, 22, 91003L, "warden"),
        LevelSpec(104, 3, 10, "Rimebound Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.75f, 24, 91004L, "hound"),
        LevelSpec(105, 4, 10, "Sovereign Trial", LevelKind.MINI, QuestRarity.LEGENDARY, 1800f, 1.90f, 26, 91005L, "colossus")
    )

    fun isSecret(id: Int): Boolean = id >= SECRET_BASE

    fun secretLevel(world: Int): LevelSpec = secretLevels.getOrElse(world) { secretLevels[0] }

    // Content.level for every normal level, the hidden trial for its own ids.
    fun level(id: Int): LevelSpec =
        if (isSecret(id)) secretLevels.firstOrNull { it.id == id } ?: Content.level(id) else Content.level(id)

    // The secret node only exists once that world's legendary trial is done.
    fun secretUnlocked(save: SaveData, world: Int): Boolean =
        ("q_" + (world * 10 + 5)) in save.doneQuests

    // The boss a level ends with, as the engine builds it.
    fun bossOf(spec: LevelSpec): EnemyKind = when (spec.boss) {
        "warden" -> EnemyKind.WARDEN
        "hound" -> EnemyKind.HOUND
        else -> EnemyKind.COLOSSUS
    }

    // The enemies this level actually puts on screen, mirroring Engine.buildNormal
    // and Engine.buildArena so the preview never promises the wrong things.
    fun enemyKinds(spec: LevelSpec): List<EnemyKind> = when (spec.kind) {
        LevelKind.BOSS -> listOf(bossOf(spec))
        LevelKind.MINI -> listOf(EnemyKind.SLIME, EnemyKind.BONE, bossOf(spec))
        else -> {
            val out = ArrayList<EnemyKind>()
            out.add(EnemyKind.SLIME)
            if (spec.num >= 2) out.add(EnemyKind.BONE)
            if (spec.num >= 4) out.add(EnemyKind.WRAITH)
            out
        }
    }

    // Stars come from how many tries a level took: a clean first clear is three,
    // up to three tries is two, more than that is one.
    fun stars(attempts: Int): Int = when {
        attempts <= 0 -> 0
        attempts == 1 -> 3
        attempts <= 3 -> 2
        else -> 1
    }

    fun levelsDone(save: SaveData, world: Int): Int = (1..10).count { (world * 10 + it) in save.completed }

    // Five real milestones per world, the x/5 ring on each banner.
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

    fun stageLabel(spec: LevelSpec): String =
        if (isSecret(spec.id)) "SECRET" else Content.world(spec.world).roman + "-" + spec.num
}
