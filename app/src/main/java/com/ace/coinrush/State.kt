package com.ace.coinrush

import android.content.Context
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

    fun touch() {
        version++
        SaveStore.save(ctx, save)
    }

    fun go(s: Screen) {
        screen = s
    }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun onLaunch() {
        val today = todayKey()
        if (save.lastLogin != today) {
            if (save.lastLogin.isEmpty()) save.loginCount = 1 else save.loginCount += 1
            save.lastLogin = today
            if (save.loginCount - save.mythicAt >= 5) save.mythicReady = true
            touch()
        }
    }

    fun launchLevel(id: Int) {
        val spec = Content.level(id)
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
            if (anim == "w1_intro") {
                save.seenIntro = true
                touch()
            }
            val after = step
            step = {
                animKind = anim
                onAnimDone = after
                screen = Screen.ANIM
            }
        }
        step()
    }

    fun playAnimThen(kind: String, then: () -> Unit) {
        animKind = kind
        onAnimDone = {
            screen = Screen.GAME
            then()
        }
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
}
