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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive

val CONTROLS_BAND_HEIGHT = 72.dp

@Composable
fun GameScreen(ctl: AppController) {
    val eng = ctl.engine
    if (eng == null) {
        LaunchedEffect(Unit) { ctl.openMap() }
        return
    }
    LaunchedEffect(eng) {
        var last = 0L
        while (isActive) {
            withFrameNanos { now ->
                val prev = last
                last = now
                if (prev != 0L) {
                    val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    eng.update(dt)
                }
            }
        }
    }
    var showQuest by remember { mutableStateOf(false) }
    val fxCache = remember(eng) { RenderCache() }
    Box(Modifier.fillMaxSize().background(Color(0xFF05090C))) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Canvas(Modifier.fillMaxSize()) {
                    val frameTick = eng.tick
                    val frameState = eng.state
                    drawGame(eng, fxCache)
                    drawEnemyBars(eng)
                    drawHudBig(eng, fxCache)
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
                            eng.jumpQueued = false
                            eng.state = GameState.PAUSED
                        }
                    }
                }
            }
            GameControls(eng, CONTROLS_BAND_HEIGHT)
        }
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
fun GameControls(eng: GameEngine, bandHeight: Dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(bandHeight)
            .background(Brush.verticalGradient(listOf(Color(0xD9050A0C), Color(0xF7050A0C))))
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c(eng.world.accent).copy(alpha = 0.6f)))
        Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ControlButton("left", 58.dp, Color(0xFF9FB2B6), { eng.inLeft = true }, { eng.inLeft = false })
            ControlButton("right", 58.dp, Color(0xFF9FB2B6), { eng.inRight = true }, { eng.inRight = false })
        }
        Row(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ControlButton("sprint", 48.dp, c(eng.world.accent), { eng.inSprint = true }, { eng.inSprint = false })
            ControlButton("jump", 58.dp, Color(0xFF9FB2B6), { eng.jumpQueued = true }, {})
            ControlButton("attack", 64.dp, c(Content.char(eng.ctl.save.character).c1), { eng.inAttack = true }, { eng.inAttack = false }, filled = true)
        }
    }
}

@Composable
fun QuestPopup(ctl: AppController, eng: GameEngine, onClose: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    val save = ctl.save
    Box(
        Modifier.fillMaxSize().background(Color(0x9903080A))
            .clickable(interactionSource = isrc, indication = null) { onClose() },
        contentAlignment = Alignment.Center
    ) {
        val q = Content.questById(save.activeQuest)
        Panel(Modifier.width(360.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CURRENT TRIAL", color = Color(0xFF35E0C8), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(6.dp))
                if (q == null) {
                    Text(
                        if (save.betrayalSeen) "No trial. The System no longer speaks through VESPER."
                        else "No active trial. Visit VESPER in the Hub to accept a quest.",
                        color = Color(0xFFCFE0E4), fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                } else {
                    Text(q.rarity.label.uppercase() + " - " + q.title, color = c(q.rarity.color), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(4.dp))
                    Text(q.desc, color = Color(0xFFCFE0E4), fontSize = 12.sp, textAlign = TextAlign.Center)
                    if (!q.clearTarget) {
                        Spacer(Modifier.height(4.dp))
                        Text("Progress: " + save.questProgress + " / " + q.killTarget + " slain", color = Color(0xFFFFE08A), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Reward: " + q.rewardLine, color = Color(0xFF9FB2B6), fontSize = 11.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "This stage: " + MapContent.stageLabel(eng.spec) + " - " + eng.spec.rarity.label + " trial",
                    color = Color(0xFF7E9296), fontSize = 11.sp
                )
                Text(
                    "Keys " + save.keyCount() + "/5   -   Coins " + save.coins + "   -   Sword " + eng.equippedSword().name,
                    color = Color(0xFFFFE08A), fontSize = 11.sp
                )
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
        Panel(Modifier.width(380.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PAUSED", color = Color(0xFF35E0C8), fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sword: " + eng.equippedSword().name + "   -   Keys " + ctl.save.keyCount() + "/5",
                    color = Color(0xFFFFE08A), fontSize = 11.sp
                )
                Spacer(Modifier.height(10.dp))
                if (ctl.save.swords.size > 1 || ctl.save.masterSword) {
                    Text("SWITCH SWORD", color = Color(0xFF7E9296), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    SwordSwapRow(ctl)
                    Spacer(Modifier.height(10.dp))
                }
                NeonButton("RESUME", Color(0xFF35E0C8), { eng.state = GameState.PLAY }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton("RESTART LEVEL", Color(0xFFFFB84D), { eng.restartLevel() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton("QUIT TO WORLD MAP", Color(0xFFFF5C7A), {
                    ctl.touch()
                    ctl.leaveLevel()
                    ctl.openMap()
                }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun SwordSwapRow(ctl: AppController) {
    val save = ctl.save
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in save.swords.indices) {
            val sw = Content.sword(save.swords[i].id)
            SwordChip(sw.name, i == save.activeSword) {
                save.activeSword = i
                ctl.touch()
            }
        }
        if (save.masterSword) {
            SwordChip(if (save.masterEnchanted) "Master+" else "Master", save.activeSword < 0) {
                save.activeSword = -1
                ctl.touch()
            }
        }
    }
}

@Composable
fun SwordChip(name: String, active: Boolean, onClick: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier
            .background(if (active) Color(0xEE35E0C8) else Color(0x66101A1E), RoundedCornerShape(8.dp))
            .border(1.dp, if (active) Color(0xFF9FF7EA) else Color(0x55405A60), RoundedCornerShape(8.dp))
            .clickable(interactionSource = isrc, indication = null) { onClick() }
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(name, color = if (active) Color(0xFF04120F) else Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
                    ctl.openMap()
                }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun ClearedOverlay(ctl: AppController, eng: GameEngine) {
    val save = ctl.save
    LaunchedEffect(eng) {
        val prev = save.bestCoins[eng.spec.id] ?: 0
        if (eng.coinsRun > prev) {
            save.bestCoins[eng.spec.id] = eng.coinsRun
            ctl.touch()
        }
    }
    val isFinal = eng.spec.id == Content.FINAL_ID
    val isEndless = eng.spec.id == Content.ENDLESS_ID
    val nextId = eng.spec.id + 1
    val canNext = !isFinal && !isEndless && eng.spec.id < 50 && nextId <= save.unlockedLevel
    Scrim {
        Panel(Modifier.width(440.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (isFinal) "THE STORY ENDS" else if (isEndless) "ENDLESS TRIAL CLEARED" else "STAGE CLEAR",
                    color = Color(0xFFFFE08A), fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
                )
                Text(MapContent.stageLabel(eng.spec) + " - " + eng.spec.title, color = Color(0xFFCFE0E4), fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                val secs = eng.time.toInt()
                val mm = secs / 60
                val ss = secs % 60
                Text(
                    "Coins +" + eng.coinsRun + "   -   Foes " + eng.kills + "   -   Time " + mm + ":" + (if (ss < 10) "0" else "") + ss,
                    color = Color(0xFFFFE08A), fontSize = 13.sp, fontWeight = FontWeight.Bold
                )
                if (eng.keysGot > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "GATE KEY " + eng.world.roman + " CLAIMED" + if (save.keyCount() < 5) " - WORLD " + Content.world(eng.spec.world + 1).roman + " OPEN" else " - THE FINAL GATE IS OPEN",
                        color = Color(0xFFFFB84D), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                }
                if (eng.swordGot.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("BLADE CLAIMED: " + Content.sword(eng.swordGot).name.uppercase(), color = Color(0xFF57E389), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (isFinal) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (save.masterSword) {
                            if (save.masterEnchanted) "THE ENCHANTED MASTER SWORD IS YOURS" else "THE MASTER SWORD IS YOURS"
                        } else {
                            "You threw a blade away, so the Master Sword will never answer."
                        },
                        color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                }
                if (eng.questTitleDone.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("QUEST COMPLETE", color = Color(0xFF57E389), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(eng.questTitleDone, color = Color(0xFF57E389), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(eng.questDoneLine, color = Color(0xFF9FB2B6), fontSize = 10.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(12.dp))
                if (save.betrayalPending) {
                    Text("VESPER has turned. He will not answer again.", color = Color(0xFFFF5C7A), fontSize = 11.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                }
                if (save.endingPending) {
                    Text("The final gate is behind you. Watch how it ends.", color = Color(0xFFFFE08A), fontSize = 11.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (save.betrayalPending) {
                        NeonButton("VESPER TURNS", Color(0xFFFF5C7A), {
                            ctl.playAnimGo("betrayal", Screen.HUB) {
                                save.betrayalSeen = true
                                save.betrayalPending = false
                                ctl.leaveLevel()
                                ctl.touch()
                            }
                        }, fontSize = 12.sp)
                    } else if (save.endingPending) {
                        NeonButton("WATCH THE ENDING", Color(0xFFFFE08A), {
                            ctl.playAnimGo("ending", Screen.HUB) {
                                save.endingSeen = true
                                save.endingPending = false
                                ctl.leaveLevel()
                                ctl.touch()
                            }
                        }, fontSize = 12.sp)
                    } else if (canNext) {
                        NeonButton("NEXT LEVEL", Color(0xFF35E0C8), {
                            ctl.launchLevel(nextId)
                        })
                    } else if (isEndless) {
                        NeonButton("GO DEEPER", Color(0xFFFF5C7A), {
                            ctl.launchEndless()
                        })
                    }
                    NeonButton("HUB", Color(0xFFB07CFF), {
                        ctl.leaveLevel()
                        ctl.go(Screen.HUB)
                    })
                    NeonButton("WORLD MAP", Color(0xFFFFB84D), {
                        ctl.leaveLevel()
                        ctl.openMap()
                    })
                }
            }
        }
    }
}
