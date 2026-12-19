package com.ace.coinrush

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameScreen(ctl: AppController) {
    val eng = ctl.engine
    if (eng == null) {
        LaunchedEffect(Unit) { ctl.go(Screen.WORLDS) }
        return
    }
    LaunchedEffect(eng) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.045f)
                    eng.update(dt)
                }
                last = now
            }
        }
    }
    var showQuest by remember { mutableStateOf(false) }
    val fxCache = remember(eng) { RenderCache() }
    Box(Modifier.fillMaxSize().background(Color(0xFF05090C))) {
        Canvas(Modifier.fillMaxSize()) {
            val viewW = size.width / (size.height / VIEW_H)
            drawGame(eng, fxCache)
            drawHud(eng, viewW, fxCache)
        }
        Box(Modifier.align(Alignment.TopCenter).padding(top = 6.dp)) {
            StarButton { showQuest = !showQuest }
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 12.dp)) {
            SmallIconButton("pause", Color(0xFFB8C6CA)) {
                if (eng.state == GameState.PLAY) {
                    eng.inLeft = false
                    eng.inRight = false
                    eng.inSprint = false
                    eng.inAttack = false
                    eng.state = GameState.PAUSED
                }
            }
        }
        GameControls(eng)
        if (showQuest) {
            QuestPopup(ctl, eng) { showQuest = false }
        }
        when (eng.state) {
            GameState.PAUSED -> PauseOverlay(ctl, eng)
            GameState.DEAD -> DeadOverlay(ctl, eng)
            GameState.CLEARED -> ClearedOverlay(ctl, eng)
            else -> Unit
        }
    }
}

@Composable
fun StarButton(onClick: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(Color(0x55203034), CircleShape)
            .border(1.5.dp, Color(0x66FFE27A), CircleShape)
            .clickable(interactionSource = isrc, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Glyph("star", Color(0xBBFFE27A), 24.dp)
    }
}

@Composable
fun SmallIconButton(glyph: String, color: Color, onClick: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(Color(0x88101A1E), CircleShape)
            .border(1.dp, color.copy(alpha = 0.5f), CircleShape)
            .clickable(interactionSource = isrc, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Glyph(glyph, color, 18.dp)
    }
}

@Composable
fun GameControls(eng: GameEngine) {
    Box(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ControlButton("left", 66.dp, Color(0xFF9FB2B6), { eng.inLeft = true }, { eng.inLeft = false })
            ControlButton("right", 66.dp, Color(0xFF9FB2B6), { eng.inRight = true }, { eng.inRight = false })
        }
        Row(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ControlButton("sprint", 56.dp, c(eng.world.accent), { eng.inSprint = true }, { eng.inSprint = false })
            ControlButton("jump", 64.dp, Color(0xFF9FB2B6), { eng.jumpQueued = true }, {})
            ControlButton("attack", 74.dp, c(eng.ch.c1), { eng.inAttack = true }, { eng.inAttack = false }, filled = true)
        }
    }
}

@Composable
fun QuestPopup(ctl: AppController, eng: GameEngine, onClose: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color(0x9903080A))
            .clickable(interactionSource = isrc, indication = null) { onClose() },
        contentAlignment = Alignment.Center
    ) {
        val q = Content.questById(ctl.save.activeQuest)
        Panel(Modifier.width(340.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CURRENT TRIAL", color = Color(0xFF35E0C8), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(6.dp))
                if (q == null) {
                    Text("No active trial. Visit VESPER in the Hub to accept a quest.", color = Color(0xFFCFE0E4), fontSize = 13.sp, textAlign = TextAlign.Center)
                } else {
                    Text(q.rarity.label.uppercase() + " — " + q.title, color = c(q.rarity.color), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(4.dp))
                    Text(q.desc, color = Color(0xFFCFE0E4), fontSize = 12.sp, textAlign = TextAlign.Center)
                    if (!q.clearTarget) {
                        Spacer(Modifier.height(4.dp))
                        Text("Progress: " + ctl.save.questProgress + " / " + q.killTarget + " slain", color = Color(0xFFFFE08A), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Reward: " + q.rewardLine, color = Color(0xFF9FB2B6), fontSize = 11.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(10.dp))
                Text("This stage: " + eng.world.roman + "-" + eng.spec.num + " · " + eng.spec.rarity.label + " trial", color = Color(0xFF7E9296), fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                NeonButton("CLOSE", Color(0xFF35E0C8), onClose)
            }
        }
    }
}

@Composable
fun Scrim(content: @Composable () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color(0xD2030709))
            .clickable(interactionSource = isrc, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun PauseOverlay(ctl: AppController, eng: GameEngine) {
    Scrim {
        Panel(Modifier.width(320.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PAUSED", color = Color(0xFF35E0C8), fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(12.dp))
                NeonButton("RESUME", Color(0xFF35E0C8), { eng.state = GameState.PLAY }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton("RESTART LEVEL", Color(0xFFFFB84D), { eng.restartLevel() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton("QUIT TO WORLD MAP", Color(0xFFFF5C7A), {
                    ctl.touch()
                    ctl.leaveLevel()
                    ctl.go(Screen.WORLDS)
                }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun DeadOverlay(ctl: AppController, eng: GameEngine) {
    Scrim {
        Panel(Modifier.width(340.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("YOU DIED", color = Color(0xFFFF4D6D), fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(4.dp))
                Text("The System offers another chance.", color = Color(0xFF9FB2B6), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                NeonButton("RETRY FROM CHECKPOINT", Color(0xFF35E0C8), { eng.respawn() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton("RESTART LEVEL", Color(0xFFFFB84D), { eng.restartLevel() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton("QUIT TO WORLD MAP", Color(0xFFFF5C7A), {
                    ctl.touch()
                    ctl.leaveLevel()
                    ctl.go(Screen.WORLDS)
                }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun ClearedOverlay(ctl: AppController, eng: GameEngine) {
    Scrim {
        Panel(Modifier.width(420.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("STAGE CLEAR", color = Color(0xFFFFE08A), fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Text(eng.world.roman + "-" + eng.spec.num + " · " + eng.spec.title, color = Color(0xFFCFE0E4), fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                val secs = eng.time.toInt()
                val mm = secs / 60
                val ss = secs % 60
                Text(
                    "Coins +" + eng.coinsRun + "   ·   Foes " + eng.kills + "   ·   Time " + mm + ":" + (if (ss < 10) "0" else "") + ss,
                    color = Color(0xFFFFE08A), fontSize = 13.sp, fontWeight = FontWeight.Bold
                )
                if (eng.spec.kind == LevelKind.BOSS) {
                    Spacer(Modifier.height(6.dp))
                    Text("GATE KEY " + eng.world.roman + " CLAIMED — WORLD " + (if (eng.spec.world + 1 < Content.worlds.size) Content.world(eng.spec.world + 1).roman else "?") + " UNLOCKED", color = Color(0xFFFFB84D), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
                if (eng.questTitleDone.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("QUEST COMPLETE", color = Color(0xFF57E389), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(eng.questTitleDone, color = Color(0xFF57E389), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(eng.questDoneLine, color = Color(0xFF9FB2B6), fontSize = 11.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (eng.spec.world == 0 && eng.spec.num < 10) {
                        NeonButton("NEXT LEVEL", Color(0xFF35E0C8), {
                            ctl.launchLevel(eng.spec.id + 1)
                        })
                    }
                    NeonButton("HUB", Color(0xFFB07CFF), {
                        ctl.leaveLevel()
                        ctl.go(Screen.HUB)
                    })
                    NeonButton("WORLD MAP", Color(0xFFFFB84D), {
                        ctl.leaveLevel()
                        ctl.go(Screen.WORLDS)
                    })
                }
            }
        }
    }
}
