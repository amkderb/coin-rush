package com.ace.coinrush

import android.content.Context
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppController(val ctx: Context) {
    init {
        SpriteBank.init(ctx)
        Sound.init(ctx)
    }

    var save: SaveData = SaveStore.load(ctx)
    var slot by mutableIntStateOf(SaveStore.activeSlot(ctx))
    var remapTarget by mutableStateOf("")
    var version by mutableIntStateOf(0)
    var achToast by mutableStateOf("")
    var achToastT by mutableIntStateOf(0)
    var screen by mutableStateOf(Screen.MENU)
    var levelId by mutableIntStateOf(1)
    var script: List<Line> = emptyList()
    var onScriptDone: () -> Unit = {}
    var animKind by mutableStateOf("")
    var onAnimDone: () -> Unit = {}
    var engine: GameEngine? = null
    var mapWorld by mutableIntStateOf(-1)
    // 2.21: the menu NEXT line jumps straight to that stage's world path and preview.
    var mapFocusLevel by mutableIntStateOf(0)
    var mapOpenFinal by mutableStateOf(false)
    var charFrom: Screen = Screen.MENU
    var settingsFrom: Screen = Screen.MENU
    val mapScroll = ScrollState(0)
    val pathScroll = ScrollState(0)

    fun touch() {
        version++
        SaveStore.save(ctx, save)
    }

    fun go(s: Screen) {
        if (s == Screen.WORLDS) {
            mapWorld = -1
            mapFocusLevel = 0
            mapOpenFinal = false
        }
        // 2.17: Settings opened over a paused run returns to that run, not the main menu.
        if (s == Screen.SETTINGS) settingsFrom = if (screen == Screen.GAME) Screen.GAME else Screen.MENU
        screen = s
    }

    // 2.17: leave Settings back to the paused run it was opened from (or the main menu).
    fun leaveSettings() {
        if (settingsFrom == Screen.GAME && engine != null) screen = Screen.GAME else screen = Screen.MENU
    }

    // 2.5: pause a live run safely, clearing held inputs so nothing stays pressed.
    private fun pauseRunIfPlaying() {
        val eng = engine ?: return
        if (eng.state == GameState.PLAY) {
            eng.inLeft = false
            eng.inRight = false
            eng.inSprint = false
            eng.inAttack = false
            eng.jumpQueued = false
            eng.state = GameState.PAUSED
        }
    }

    // 2.5: leaving the app puts the run on the pause screen; it picks up from there on return.
    fun onAppPaused() {
        if (screen == Screen.GAME) pauseRunIfPlaying()
    }

    // 2.5: the phone's Back button walks the screens (resume a run, skip cutscenes, return to menu)
    // instead of closing the app. False lets the system handle it (the main menu).
    fun handleBack(): Boolean {
        if (remapTarget.isNotEmpty()) {
            remapTarget = ""
            return true
        }
        val eng = engine
        when (screen) {
            Screen.GAME -> {
                if (eng != null) {
                    if (eng.state == GameState.PLAY) {
                        pauseRunIfPlaying()
                    } else if (eng.state == GameState.PAUSED) {
                        eng.state = GameState.PLAY
                    }
                }
                return true
            }
            Screen.TEXT -> {
                onScriptDone()
                return true
            }
            Screen.ANIM -> {
                onAnimDone()
                return true
            }
            Screen.SETTINGS -> {
                leaveSettings()
                return true
            }
            Screen.MENU -> return false
            else -> {
                go(Screen.MENU)
                return true
            }
        }
    }

    fun openMap() {
        go(Screen.WORLDS)
    }

    // 2.21: open the world path zoomed on one stage with its preview card already up.
    fun openNextStage(worldId: Int, levelId: Int) {
        mapWorld = worldId.coerceIn(0, 4)
        mapFocusLevel = levelId
        mapOpenFinal = false
        screen = Screen.WORLDS
    }

    // 2.21: open the map with the Final Gate sheet up (menu says the gate is open).
    fun openFinalGate() {
        mapWorld = -1
        mapFocusLevel = 0
        mapOpenFinal = true
        screen = Screen.WORLDS
    }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun resetSave() {
        SaveStore.clearSlot(ctx, slot)
        save = SaveData()
        engine = null
        screen = Screen.MENU
        syncPrefs()
        touch()
    }

    // 2.16: Gauntlet seed hook. Launching the activity with --ez seed_ngplus_full true writes
    // the end-game save Ace is on (NG+ Impossible, all five keys, 22285 coins, every world
    // cleared) into slot 0, so the Gauntlet can open the World Map and Gate Keys panel in that
    // exact state and check the header and the sheet. Only an explicit intent extra reaches it.
    fun seedNgPlusFull() {
        val d = SaveData()
        d.character = "shadow"
        d.charChosen = true
        d.unlockedLevel = 50
        for (i in 1..50) d.completed.add(i)
        d.completed.add(Content.FINAL_ID)
        d.coins = 22285
        d.keys = 5
        d.keysMask = 0x1F
        d.swords.clear()
        for (id in listOf("ashen", "forest", "flame", "frost", "shadow")) {
            d.swords.add(SwordInst(id, Content.MAX_UPG))
        }
        d.activeSword = 0
        for (w in 0..4) d.seenSwordCuts.add(w)
        d.masterSword = true
        d.masterEnchanted = true
        d.betrayalSeen = true
        d.seenIntro = true
        d.tutorialDone = true
        d.finalCleared = true
        d.endingSeen = true
        d.ngPlus = true
        d.ngDifficulty = "impossible"
        d.loginCount = 7
        d.endlessDepth = 3
        d.lang = "en"
        d.bestCoins[1] = 180
        d.bestTimes[1] = 41.2f
        SaveStore.setActiveSlot(ctx, 0)
        slot = 0
        save = d
        engine = null
        syncPrefs()
        touch()
    }

    fun syncPrefs() {
        Lang.setFrom(save)
        Palette.cb = save.colorBlind
        Sound.sync(save)
    }

    // 2.19: Gauntlet seed hook for the New Game+ restart check. Writes a save that has just
    // finished the story (all 50 stages, final gate and all five keys cleared) with 1234 coins,
    // all five blades, some forge tiers and relics, but has NOT started New Game+ yet. Only an
    // explicit intent extra reaches it.
    fun seedNgPlusReady() {
        val d = SaveData()
        d.character = "shadow"
        d.charChosen = true
        d.unlockedLevel = 50
        for (i in 1..50) d.completed.add(i)
        d.completed.add(Content.FINAL_ID)
        d.coins = 1234
        d.keys = 5
        d.keysMask = 0x1F
        d.swords.clear()
        for (id in listOf("ashen", "forest", "flame", "frost", "shadow")) d.swords.add(SwordInst(id, 0))
        d.upg["ashen:edge"] = 2
        d.upg["flame:crit"] = 1
        d.activeSword = 0
        for (w in 0..4) d.seenSwordCuts.add(w)
        d.relics.add("Colossus Core")
        d.relics.add("Ember Core")
        d.equippedRelic = "Ember Core"
        d.betrayalSeen = true
        d.seenIntro = true
        d.tutorialDone = true
        d.finalCleared = true
        d.endingSeen = true
        d.masterSword = true
        d.loginCount = 12
        d.totalKills = 420
        d.endlessDepth = 6
        d.lang = "en"
        SaveStore.setActiveSlot(ctx, 0)
        slot = 0
        save = d
        engine = null
        syncPrefs()
        touch()
    }

    // 2.20: Gauntlet seed hook for the Records check. A save with known lifetime numbers:
    // 1h 30m played and 7 deaths, plus a few cleared stages. Only an explicit intent extra reaches it.
    fun seedRecords() {
        val d = SaveData()
        d.character = "shadow"
        d.charChosen = true
        d.unlockedLevel = 6
        for (i in 1..4) d.completed.add(i)
        for (i in 1..4) {
            d.attempts[i] = if (i == 4) 3 else 1
            d.bestTimes[i] = 30f + i * 4f
            d.bestScores[i] = 400 + i * 50
            d.bestCombos[i] = 4 + i
        }
        d.attempts[5] = 2
        d.coins = 360
        d.totalKills = 88
        d.playSeconds = 5400
        d.totalDeaths = 7
        d.seenIntro = true
        d.tutorialDone = true
        d.lang = "en"
        SaveStore.setActiveSlot(ctx, 0)
        slot = 0
        save = d
        engine = null
        syncPrefs()
        touch()
    }

    // 2.21: Gauntlet seed hook for the menu NEXT line, its tap into the world path preview and
    // the richer save-slot lines. Slot 0: World I levels 1-2 cleared, World I level 3 next,
    // 1h 30m played, 360 coins. Slot 1: Ranger on NG+ Hard with 7 stages, 420 coins, 1h 30m.
    fun seed221() {
        val d = SaveData()
        d.character = "shadow"
        d.charChosen = true
        d.unlockedLevel = 3
        for (i in 1..2) d.completed.add(i)
        d.attempts[1] = 1
        d.attempts[2] = 1
        d.coins = 360
        d.playSeconds = 5400
        d.totalDeaths = 7
        d.betrayalSeen = true
        d.seenIntro = true
        d.seenIntros.add(0)
        d.seenSwordCuts.add(0)
        d.tutorialDone = true
        d.lang = "en"
        SaveStore.saveSlot(ctx, 0, d)
        val d1 = SaveData()
        d1.character = "ranger"
        d1.charChosen = true
        d1.unlockedLevel = 8
        for (i in 1..7) d1.completed.add(i)
        d1.coins = 420
        d1.playSeconds = 5400
        d1.finalCleared = true
        d1.ngPlus = true
        d1.ngDifficulty = "hard"
        d1.betrayalSeen = true
        d1.seenIntro = true
        d1.tutorialDone = true
        d1.lang = "en"
        SaveStore.saveSlot(ctx, 1, d1)
        SaveStore.setActiveSlot(ctx, 0)
        slot = 0
        save = SaveStore.loadSlot(ctx, 0)
        engine = null
        syncPrefs()
        touch()
    }

    // 2.21: Gauntlet seed hook for the betrayal compatibility fallback. A save that cleared all
    // of World III (ids 1-30) before 2.21 never saw VESPER turn, because 2.20 fired the scene
    // at id 35. Written without the seen/pending flags and read back through SaveStore.parse,
    // which must queue the scene so the Hub offers it.
    fun seedBetray221() {
        val d = SaveData()
        d.character = "shadow"
        d.charChosen = true
        d.unlockedLevel = 31
        for (i in 1..30) d.completed.add(i)
        d.betrayalSeen = false
        d.betrayalPending = false
        d.keysMask = 0x07
        d.keys = 3
        d.coins = 500
        d.seenIntro = true
        d.tutorialDone = true
        d.lang = "en"
        SaveStore.saveSlot(ctx, 0, d)
        SaveStore.setActiveSlot(ctx, 0)
        slot = 0
        save = SaveStore.loadSlot(ctx, 0)
        engine = null
        syncPrefs()
        touch()
    }

    fun switchSlot(i: Int) {
        val target = i.coerceIn(0, 2)
        if (target == slot) return
        SaveStore.saveSlot(ctx, slot, save)
        SaveStore.setActiveSlot(ctx, target)
        slot = target
        save = SaveStore.loadSlot(ctx, target)
        engine = null
        syncPrefs()
        touch()
        screen = Screen.MENU
    }

    fun exportSlot(): String {
        SaveStore.saveSlot(ctx, slot, save)
        return SaveStore.exportSlot(ctx, slot)
    }

    fun shareBackup(): Boolean {
        SaveStore.save(ctx, save)
        return SaveStore.shareSlot(ctx, slot)
    }

    // 2.17: Records can be shared as a short plain-text card.
    fun shareRecords(): Boolean {
        val s = save
        val cleared50 = (1..50).count { it in s.completed }
        val starSum = (1..50).sumOf { s.starsOf(it) }
        val hero = Content.char(s.character).name
        // 2.18: the shared card speaks Arabic when the game is in Arabic.
        val txt = if (Lang.arabic) {
            "Coin Rush v" + Content.GAME_VERSION + "  -  " + tr(hero) + "\n" +
                tr("Stages ") + ltr(cleared50.toString()) + "/50  -  " + tr("Stars ") + ltr(starSum.toString()) + "/150\n" +
                tr("Foes slain ") + ltr(s.totalKills.toString()) + "  -  " + tr("Endless best ") + ltr(s.endlessDepth.toString()) + " (" + tr(endlessRank(s.endlessDepth)) + ")\n" +
                tr("Coins ") + ltr(s.coins.toString()) + "  -  " + tr("Gate keys ") + ltr(s.keyCount().toString()) + "/5  -  " + tr("Daily streak ") + ltr(s.dailyStreak.toString()) + "\n" +
                tr("Time played ") + ltr(fmtPlayTime(s.playSeconds)) + "  -  " + tr("Deaths ") + ltr(s.totalDeaths.toString())
        } else {
            "Coin Rush v" + Content.GAME_VERSION + "  -  " + hero + "\n" +
                "Stages " + cleared50 + "/50  -  Stars " + starSum + "/150\n" +
                "Foes slain " + s.totalKills + "  -  Endless best " + s.endlessDepth + " (" + endlessRank(s.endlessDepth) + ")\n" +
                "Coins " + s.coins + "  -  Gate keys " + s.keyCount() + "/5  -  Daily streak " + s.dailyStreak + "\n" +
                "Time played " + fmtPlayTime(s.playSeconds) + "  -  Deaths " + s.totalDeaths
        }
        return SaveStore.shareText(ctx, tr("Coin Rush records"), txt)
    }

    fun copyBackup(): Boolean {
        SaveStore.save(ctx, save)
        return SaveStore.copySlot(ctx, slot)
    }

    fun pasteBackup(): Boolean {
        val ok = SaveStore.pasteSlot(ctx, slot)
        if (ok) {
            save = SaveStore.loadSlot(ctx, slot)
            engine = null
            syncPrefs()
            touch()
        }
        return ok
    }

    fun importSlot(): Boolean {
        val ok = SaveStore.importSlot(ctx, slot)
        if (ok) {
            save = SaveStore.loadSlot(ctx, slot)
            engine = null
            syncPrefs()
            touch()
        }
        return ok
    }

    fun applyRemap(target: String, code: Int) {
        when (target) {
            "jump" -> save.ctrlJump = code
            "attack" -> save.ctrlAttack = code
            "sprint" -> save.ctrlSprint = code
            "art" -> save.ctrlArt = code
            "pause" -> save.ctrlPause = code
            "left" -> save.ctrlLeft = code
            "right" -> save.ctrlRight = code
        }
        remapTarget = ""
        touch()
    }

    // 2.19: New Game+ really restarts the story. The hunter keeps everything they earned
    // (coins, blades and their forge tracks, relics, bonuses, hero, records, awards, bestiary)
    // while the levels, gate keys, story scenes and the final gate reset for the second run.
    fun activateNgPlus(): Boolean {
        if (!save.finalCleared || save.ngPlus) return false
        save.ngPlus = true
        save.completed.clear()
        save.unlockedLevel = 1
        save.keysMask = 0
        save.keys = 0
        save.seenIntros.clear()
        save.seenBossIntros.clear()
        save.seenIntro = false
        save.betrayalSeen = false
        save.betrayalPending = false
        save.finalCleared = false
        save.endingSeen = false
        save.endingPending = false
        save.activeQuest = ""
        save.questProgress = 0
        save.claimQuest = ""
        save.lastLevel = 0
        engine = null
        touch()
        return true
    }

    fun checkAchievements(eng: GameEngine? = null) {
        if (eng != null) {
            if (eng.maxCombo >= 5) save.flagCombo5 = true
            if (eng.hitCount == 0 && eng.spec.kind == LevelKind.BOSS && eng.spec.id < 60) save.flagHitlessBoss = true
        }
        val fresh = Achievements.newlyUnlocked(save)
        if (fresh.isEmpty()) return
        var reward = 0
        for (a in fresh) {
            save.unlockedAch.add(a.id)
            reward += a.coins
        }
        // 2.21: awards pay coins once, on unlock; the toast and the Awards screen show it.
        save.coins += reward
        achToast = fresh.joinToString("  ·  ") { it.name } + "  +" + reward + " coins"
        achToastT++
        touch()
    }

    fun notifyToast(text: String) {
        achToast = text
        achToastT++
    }

    fun launchDaily() {
        val spec = Daily.specFor(todayKey())
        save.attempts[spec.id] = (save.attempts[spec.id] ?: 0) + 1
        save.lastLevel = spec.id
        touch()
        engine = GameEngine(this, spec)
        script = emptyList()
        screen = Screen.GAME
    }

    fun onLaunch() {
        val today = todayKey()
        if (save.lastLogin != today) {
            save.lastLogin = today
            save.todayLogins = 1
            if (save.loginCount == 0) save.loginCount = 1 else save.loginCount += 1
        } else {
            save.todayLogins = (save.todayLogins + 1).coerceAtMost(6)
            save.loginCount += 1
        }
        if (save.loginCount - save.mythicAt >= 5) save.mythicReady = true
        touch()
        syncPrefs()
    }

    fun remainingMythicLogins(): Int = (5 - (save.loginCount - save.mythicAt)).coerceAtLeast(0)

    fun launchLevel(id: Int) {
        val spec = MapContent.level(id)
        save.attempts[id] = (save.attempts[id] ?: 0) + 1
        save.lastLevel = id
        touch()
        engine = GameEngine(this, spec)
        val lines = Content.introText(id, save)
        val anims = ArrayList<String>()
        val anim = Content.introAnim(id, save)
        if (anim != null) {
            if (anim.startsWith("w") && anim.endsWith("_intro")) save.seenIntros.add(spec.world)
            if (anim.startsWith("boss_w")) save.seenBossIntros.add(spec.world)
            if (anim == "w1_intro") save.seenIntro = true
            anims.add(anim)
        }
        val firstOfWorld = spec.world in 0..4 && Content.levelsOf(spec.world).firstOrNull()?.id == spec.id
        if (firstOfWorld && spec.id < 60 && spec.world !in save.seenSwordCuts) {
            save.seenSwordCuts.add(spec.world)
            grantSwordForWorld(spec.world)
            anims.add(swordAnimKind(spec.world))
        }
        touch()
        var step: () -> Unit = { screen = Screen.GAME }
        for (k in anims.indices.reversed()) {
            val kind = anims[k]
            val after = step
            step = {
                animKind = kind
                onAnimDone = after
                screen = Screen.ANIM
            }
        }
        if (lines.isNotEmpty()) {
            val after = step
            step = {
                script = lines
                onScriptDone = after
                screen = Screen.TEXT
            }
        }
        step()
    }

    fun launchEndless() {
        val depth = save.endlessDepth
        val spec = Content.endlessLevel(depth)
        save.lastLevel = Content.ENDLESS_ID
        save.attempts[Content.ENDLESS_ID] = (save.attempts[Content.ENDLESS_ID] ?: 0) + 1
        touch()
        engine = GameEngine(this, spec)
        script = Content.introText(Content.ENDLESS_ID, save)
        val after = { screen = Screen.GAME }
        if (script.isEmpty()) {
            after()
        } else {
            onScriptDone = after
            screen = Screen.TEXT
        }
    }

    fun playAnimThen(kind: String, then: () -> Unit) {
        animKind = kind
        onAnimDone = {
            screen = Screen.GAME
            then()
        }
        screen = Screen.ANIM
    }

    fun playAnimGo(kind: String, done: Screen, then: () -> Unit = {}) {
        animKind = kind
        onAnimDone = { screen = done; then() }
        screen = Screen.ANIM
    }

    fun leaveLevel() {
        engine = null
    }

    fun acceptQuest(q: Quest) {
        save.activeQuest = q.id
        save.questProgress = 0
        touch()
    }

    fun ownsSword(id: String): Boolean = save.swords.any { it.id == id }

    fun grantSwordForWorld(world: Int): Boolean {
        val sw = Content.swordForWorld(world)
        if (ownsSword(sw.id)) return false
        if (save.swords.size >= 5) return false
        save.swords.add(SwordInst(sw.id, 0))
        save.activeSword = save.swords.size - 1
        return true
    }

    fun grantRelic(name: String): Boolean {
        val canon = Relics.canonicalRelicName(name) ?: return false
        if (save.relics.any { Relics.canonicalRelicName(it) == canon }) return false
        if (save.relics.size >= Relics.list.size) return false
        save.relics.add(canon)
        if (save.equippedRelic.isEmpty() || Relics.bySaveName(save.equippedRelic) == null) save.equippedRelic = canon
        touch()
        return true
    }

    fun claimQuestReward(): String {
        val id = save.claimQuest
        if (id.isEmpty()) return ""
        val q = Content.questById(id)
        if (q == null) {
            save.claimQuest = ""
            touch()
            return ""
        }
        save.coins += q.rewardCoins
        save.bonusHp += q.rewardHp
        save.bonusDmg += q.rewardDmg
        if (q.relic != null) grantRelic(q.relic)
        if (q.id == "mythic") {
            save.mythicReady = false
            save.mythicAt = save.loginCount
        }
        save.claimQuest = ""
        touch()
        return q.rewardLine
    }

    // The Master Sword is forged, not awarded: MERGE appears once all five blades are held.
    fun mergeMasterSword(): Boolean {
        if (!save.hasAllSwords() || save.masterSword) return false
        save.masterEnchanted = Swords.allTracksMaxed(save)
        save.masterSword = true
        save.activeSword = -1
        touch()
        checkAchievements()
        return true
    }

    // Kept so older callers stay harmless: clearing the final gate no longer hands out
    // the Master Sword, the merge does.
    fun grantMasterSword() {
        if (save.hasAllSwords()) mergeMasterSword()
    }
}
