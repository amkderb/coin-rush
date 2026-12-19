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
    val save: SaveData = SaveStore.load(ctx)
    var version by mutableIntStateOf(0)
    var screen by mutableStateOf(Screen.MENU)
    var levelId by mutableIntStateOf(1)
    var script: List<Line> = emptyList()
    var onScriptDone: () -> Unit = {}
    var animKind: String = ""
    var onAnimDone: () -> Unit = {}
    var engine: GameEngine? = null
    var mapWorld by mutableIntStateOf(-1)
    val mapScroll = ScrollState(0)
    val pathScroll = ScrollState(0)

    fun touch() {
        version++
        SaveStore.save(ctx, save)
    }

    fun go(s: Screen) {
        if (s == Screen.WORLDS) mapWorld = -1
        screen = s
    }

    fun openMap() {
        go(Screen.WORLDS)
    }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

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
    }

    fun remainingMythicLogins(): Int = (5 - (save.loginCount - save.mythicAt)).coerceAtLeast(0)

    fun launchLevel(id: Int) {
        val spec = MapContent.level(id)
        save.attempts[id] = (save.attempts[id] ?: 0) + 1
        save.lastLevel = id
        touch()
        engine = GameEngine(this, spec)
        var step: () -> Unit = { screen = Screen.GAME }
        val lines = Content.introText(id, save)
        if (lines.isNotEmpty()) {
            val after = step
            step = {
                script = lines
                onScriptDone = after
                screen = Screen.TEXT
            }
        }
        val anim = Content.introAnim(id, save)
        if (anim != null) {
            if (anim.startsWith("w") && anim.endsWith("_intro")) save.seenIntros.add(spec.world)
            if (anim.startsWith("boss_w")) save.seenBossIntros.add(spec.world)
            if (anim == "w1_intro") save.seenIntro = true
            touch()
            val after = step
            step = {
                animKind = anim
                onAnimDone = after
                screen = Screen.ANIM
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

    fun grantMasterSword() {
        if (Content.masterRoute(save) == Content.MasterRoute.LOST) return
        save.masterSword = true
        save.masterEnchanted = Content.masterRoute(save) == Content.MasterRoute.ENCHANTED
    }
}
