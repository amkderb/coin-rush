package com.ace.coinrush

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
        Sound.sync(ctl.save)
        Sound.startMusic(eng.spec.world)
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
    DisposableEffect(eng) {
        onDispose { Sound.stopMusic() }
    }
    var showQuest by remember { mutableStateOf(false) }
    val version = ctl.version
    val fxCache = remember(eng) { RenderCache() }
    val btnS = remember(eng, version) { ctl.save.btnScale }
    val bandH = (72f * maxOf(1f, btnS)).dp
    Box(Modifier.fillMaxSize().background(Color(0xFF05090C))) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Canvas(Modifier.fillMaxSize()) {
                    // These snapshot reads MUST stay inside the draw scope. eng.tick is bumped
                    // every frame by the game loop above, so reading it here invalidates the
                    // canvas and repaints each tick. Removing them freezes the game (the 2.2 bug).
                    val frameTick = eng.tick
                    val gameState = eng.state
                    if (frameTick >= 0) {
                        when (gameState) {
                            GameState.PLAY, GameState.PAUSED, GameState.DEAD, GameState.CLEARED -> {
                                drawGame(eng, fxCache)
                                drawEnemyBars(eng)
                                drawHudBig(eng, fxCache)
                            }
                        }
                    }
                }
                // 2.3: the quest star sits beside the pause button, clear of the stage title
                Box(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 58.dp)) {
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
                if (eng.spec.id == 1 && !ctl.save.tutorialDone && eng.state == GameState.PLAY) {
                    // 2.19: the tutorial card now floats top-centre, clear of the HP/ART bars on
                    // the left, the clock/best/blade column on the right and the hero on the ground.
                    TutorialHint(ctl, eng, Modifier.align(Alignment.TopCenter).padding(top = 62.dp))
                }
            }
            GameControls(eng, bandH)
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
fun TutorialHint(ctl: AppController, eng: GameEngine, modifier: Modifier = Modifier) {
    // tutorialStep is a plain var on the engine; observe it through tick so the card advances.
    val step by remember(eng) { derivedStateOf { if (eng.tick >= 0) eng.tutorialStep else 0 } }
    val title = when (step) {
        0 -> "MOVE"
        1 -> "JUMP"
        2 -> "ATTACK"
        3 -> "SPRINT"
        else -> "ELEMENTS & THE FORGE"
    }
    val body = when (step) {
        0 -> "Hold LEFT / RIGHT to run through the Ashen Gate."
        1 -> "Tap JUMP to leap gaps. Hold toward a ledge to land on it."
        2 -> "Hold ATTACK to swing your blade. Every sword has its own element."
        3 -> "Hold SPRINT with LEFT or RIGHT to burst forward. Clear the widest gaps and outrun charging foes."
        else -> "Each blade carries an element: WEAK hits deal x2, IMMUNE hits deal x0.45. Spend coins in THE FORGE to upgrade each sword. Special chests hide off the trail."
    }
    Panel(modifier.width(if (step >= 4) 380.dp else 300.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(tr("TUTORIAL  ") + (step + 1).coerceAtMost(5) + "/5  -  " + tr(title), color = Color(0xFF35E0C8), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(4.dp))
            Text(tr(body), color = Color(0xFFE8F4F3), fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
            if (step >= 4) {
                Spacer(Modifier.height(5.dp))
                // 2.19: the Sword Art is taught alongside the elements on the closing card.
                Text(tr("Land hits to fill ART, then tap ART for an elemental Sword Art burst."), color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 13.sp)
                Spacer(Modifier.height(8.dp))
                NeonButton(tr("GOT IT"), Color(0xFF35E0C8), {
                    ctl.save.tutorialDone = true
                    ctl.touch()
                }, fontSize = 12.sp)
            }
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
            .clickable(interactionSource = isrc, indication = null) { Sound.play("click"); onClick() },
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
            .clickable(interactionSource = isrc, indication = null) { Sound.play("click"); onClick() },
        contentAlignment = Alignment.Center
    ) {
        Glyph(glyph, color, 18.dp)
    }
}

@Composable
fun GameControls(eng: GameEngine, bandHeight: Dp) {
    val s = eng.ctl.save.btnScale.coerceIn(0.8f, 1.2f)
    val lefty = eng.ctl.save.leftHanded
    // 2.19: derived so the ART button only recomposes when it flips between charging and ready
    val artReady by remember(eng) { derivedStateOf { if (eng.tick >= 0) eng.artMeter >= ART_MAX && eng.artCd <= 0f else false } }
    val moveRow: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy((12 * s).dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ControlButton("left", (58 * s).dp, Color(0xFF9FB2B6), { eng.inLeft = true }, { eng.inLeft = false })
            ControlButton("right", (58 * s).dp, Color(0xFF9FB2B6), { eng.inRight = true }, { eng.inRight = false })
        }
    }
    val actRow: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy((10 * s).dp),
            verticalAlignment = Alignment.Bottom
        ) {
            ControlButton("sprint", (48 * s).dp, c(eng.world.accent), { eng.inSprint = true }, { eng.inSprint = false })
            // 2.19: Sword Art button lights up gold once the gauge is full
            ControlButton("art", (52 * s).dp, if (artReady) Color(0xFFFFE08A) else c(eng.world.accent), { eng.artQueued = true }, {}, filled = artReady, label = "ART")
            ControlButton("jump", (58 * s).dp, Color(0xFF9FB2B6), { eng.jumpQueued = true }, {})
            ControlButton("attack", (64 * s).dp, c(Content.char(eng.ctl.save.character).c1), { eng.inAttack = true }, { eng.inAttack = false }, filled = true)
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(bandHeight)
            .background(Brush.verticalGradient(listOf(Color(0xD9050A0C), Color(0xF7050A0C))))
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c(eng.world.accent).copy(alpha = 0.6f)))
        if (!lefty) {
            Box(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 5.dp)) { moveRow() }
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 5.dp)) { actRow() }
        } else {
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 5.dp)) { moveRow() }
            Box(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 5.dp)) { actRow() }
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
                Text(tr("CURRENT TRIAL"), color = Color(0xFF35E0C8), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(6.dp))
                if (q == null) {
                    Text(
                        if (save.betrayalSeen) tr("No trial. The System no longer speaks through VESPER.")
                        else tr("No active trial. Visit VESPER in the Hub to accept a quest."),
                        color = Color(0xFFCFE0E4), fontSize = 13.sp, textAlign = TextAlign.Center
                    )
                } else {
                    Text(tr(q.rarity.label.uppercase()) + " - " + tr(q.title), color = c(q.rarity.color), fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(4.dp))
                    Text(tr(q.desc), color = Color(0xFFCFE0E4), fontSize = 12.sp, textAlign = TextAlign.Center)
                    if (!q.clearTarget) {
                        Spacer(Modifier.height(4.dp))
                        Text(tr("Progress: ") + save.questProgress + " / " + q.killTarget + " slain", color = Color(0xFFFFE08A), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(tr("Reward: ") + tr(q.rewardLine), color = Color(0xFF9FB2B6), fontSize = 11.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(8.dp))
                Text(tr("This stage: ") + tr(MapContent.stageLabel(eng.spec)) + " - " + tr(eng.spec.rarity.label) + tr(" trial"),
                    color = Color(0xFF7E9296), fontSize = 11.sp
                )
                Text(tr("Keys ") + save.keyCount() + "/5   -   " + tr("Coins ") + save.coins + "   -   " + tr("Sword: ") + tr(eng.equippedSword().name),
                    color = Color(0xFFFFE08A), fontSize = 11.sp
                )
                Spacer(Modifier.height(10.dp))
                NeonButton(tr("CLOSE"), Color(0xFF35E0C8), onClose)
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
fun ConfirmAsk(title: String, body: String, confirmLabel: String, color: Color, onYes: () -> Unit, onNo: () -> Unit) {
    Scrim {
        Panel(Modifier.width(320.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(body, color = Color(0xFFCFE0E4), fontSize = 11.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonButton(tr("CANCEL"), Color(0xFF9FB2B6), onNo, fontSize = 12.sp)
                    NeonButton(confirmLabel, color, onYes, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(ctl: AppController, eng: GameEngine) {
    var confirm by remember { mutableStateOf("") }
    if (confirm == "restart") {
        ConfirmAsk(tr("RESTART LEVEL?"), tr("All progress in this run is lost, including coins picked up on the way."), tr("RESTART"), Color(0xFFFFB84D), {
            confirm = ""
            eng.restartLevel()
        }, { confirm = "" })
        return
    }
    if (confirm == "quit") {
        ConfirmAsk(tr("QUIT TO WORLD MAP?"), tr("This run ends now. Coins you picked up stay in your pouch."), tr("QUIT"), Color(0xFFFF5C7A), {
            confirm = ""
            ctl.touch()
            ctl.leaveLevel()
            ctl.openMap()
        }, { confirm = "" })
        return
    }
    Scrim {
        Panel(Modifier.width(420.dp).padding(vertical = 2.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("PAUSED"), color = Color(0xFF35E0C8), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Text(tr("Sword: ") + tr(eng.equippedSword().name) + "   -   " + tr("Keys ") + ctl.save.keyCount() + "/5   -   " + tr("Coins ") + ctl.save.coins + (if (ctl.save.assistMode) "   -   " + tr("ASSIST ON") else ""),
                    color = Color(0xFFFFE08A), fontSize = 10.sp
                )
                if (ctl.save.swords.size > 1 || ctl.save.masterSword) {
                    Spacer(Modifier.height(5.dp))
                    Text(tr("SWITCH SWORD"), color = Color(0xFF7E9296), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    SwordSwapGrid(ctl)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    NeonButton(tr("RESUME"), Color(0xFF35E0C8), { eng.state = GameState.PLAY }, Modifier.weight(1f), fontSize = 12.sp)
                    NeonButton(tr("RESTART"), Color(0xFFFFB84D), { confirm = "restart" }, Modifier.weight(1f), fontSize = 12.sp)
                    // 2.17: change volume, assist mode and controls without quitting the run.
                    NeonButton(tr("SETTINGS"), Color(0xFF9FB2B6), { ctl.go(Screen.SETTINGS) }, Modifier.weight(1f), fontSize = 11.sp)
                    NeonButton(tr("QUIT"), Color(0xFFFF5C7A), { confirm = "quit" }, Modifier.weight(1f), fontSize = 12.sp)
                }
            }
        }
    }
}

private data class SwordChoice(val name: String, val elem: String, val tint: Long, val index: Int)

@Composable
fun SwordSwapGrid(ctl: AppController) {
    val save = ctl.save
    val names = ArrayList<SwordChoice>()
    for (i in save.swords.indices) {
        val swId = save.swords[i].id
        val el = Swords.elemOf(swId)
        names.add(SwordChoice(Content.sword(swId).name, if (el == Elem.NONE) "" else el.label, el.tint, i))
    }
    if (save.masterSword) names.add(SwordChoice(if (save.masterEnchanted) "Master+" else "Master", "ALL ELEMENTS", 0xFFFFE08A, -1))
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        var i = 0
        while (i < names.size) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (k in 0 until 3) {
                    if (i + k < names.size) {
                        val pick = names[i + k]
                        SwordChip(pick.name, pick.elem, pick.tint, pick.index == save.activeSword) {
                            save.activeSword = pick.index
                            ctl.touch()
                        }
                    }
                }
            }
            i += 3
        }
    }
}

@Composable
fun SwordChip(name: String, elem: String, tint: Long, active: Boolean, onClick: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier
            .background(if (active) Color(0xEE35E0C8) else Color(0x66101A1E), RoundedCornerShape(4.dp))
            .border(1.dp, if (active) Color(0xFF9FF7EA) else Color(0x55405A60), RoundedCornerShape(4.dp))
            .clickable(interactionSource = isrc, indication = null) { Sound.play("click"); onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(tr(name), color = if (active) Color(0xFF04120F) else Color(0xFFCFE0E4), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            // 2.18: the blade's element sits under its name so the right one can be picked mid-fight.
            if (elem.isNotEmpty()) Text(tr(elem), color = if (active) Color(0xFF04120F) else c(tint), fontSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
fun DeadOverlay(ctl: AppController, eng: GameEngine) {
    var confirm by remember { mutableStateOf("") }
    if (confirm == "restart") {
        ConfirmAsk(tr("RESTART LEVEL?"), tr("Start again from the first room of this stage."), tr("RESTART"), Color(0xFFFFB84D), {
            confirm = ""
            eng.restartLevel()
        }, { confirm = "" })
        return
    }
    if (confirm == "quit") {
        ConfirmAsk(tr("QUIT TO WORLD MAP?"), tr("Leave this stage and keep what you collected."), tr("QUIT"), Color(0xFFFF5C7A), {
            confirm = ""
            ctl.touch()
            ctl.leaveLevel()
            ctl.openMap()
        }, { confirm = "" })
        return
    }
    Scrim {
        Panel(Modifier.width(340.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("YOU DIED"), color = Color(0xFFFF4D6D), fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(4.dp))
                Text(tr("The System offers another chance."), color = Color(0xFF9FB2B6), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                NeonButton(tr("RETRY FROM CHECKPOINT"), Color(0xFF35E0C8), { eng.respawn() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton(tr("RESTART LEVEL"), Color(0xFFFFB84D), { confirm = "restart" }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NeonButton(tr("QUIT TO WORLD MAP"), Color(0xFFFF5C7A), { confirm = "quit" }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun ClearedOverlay(ctl: AppController, eng: GameEngine) {
    val save = ctl.save
    val isFinal = eng.spec.id == Content.FINAL_ID
    val isEndless = eng.spec.id == Content.ENDLESS_ID
    val isDaily = eng.spec.id == Daily.ID
    val nextId = eng.spec.id + 1
    val canNext = !isFinal && !isEndless && !isDaily && eng.spec.id < 50 && nextId <= save.unlockedLevel
    val bestScore = save.bestScores[eng.spec.id] ?: eng.score
    LaunchedEffect(eng) {
        val prev = save.bestCoins[eng.spec.id] ?: 0
        if (eng.coinsRun > prev) {
            save.bestCoins[eng.spec.id] = eng.coinsRun
            ctl.touch()
        }
    }
    Scrim {
        Panel(Modifier.width(440.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    tr(if (isFinal) "THE STORY ENDS" else if (isEndless) "ENDLESS TRIAL CLEARED" else if (isDaily) "DAILY CHALLENGE CLEARED" else "STAGE CLEAR"),
                    color = Color(0xFFFFE08A), fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
                )
                Text(tr(MapContent.stageLabel(eng.spec)) + " - " + tr(eng.spec.title), color = Color(0xFFCFE0E4), fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                val secs = eng.time.toInt()
                val mm = secs / 60
                val ss = secs % 60
                Text(tr("Coins +") + eng.coinsRun + tr("   -   Foes ") + eng.kills + tr("   -   Time ") + mm + ":" + (if (ss < 10) "0" else "") + ss,
                    color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(tr("STYLE x") + eng.maxCombo + tr("   -   SCORE ") + eng.score + tr("   -   BEST ") + bestScore,
                    color = Color(0xFF9FF7EA), fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                if (isEndless) {
                    Spacer(Modifier.height(4.dp))
                    Text(tr("DEPTH ") + save.endlessDepth + tr("   -   RANK ") + endlessRank(save.endlessDepth) + (if (eng.endlessBonus > 0) tr("   -   MILESTONE +") + eng.endlessBonus + tr(" COINS") else ""),
                        color = Color(0xFFFFB84D), fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                }
                if (eng.keysGot > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(tr("GATE KEY ") + eng.world.roman + tr(" CLAIMED") + if (save.keyCount() < 5) tr(" - WORLD ") + Content.world(eng.spec.world + 1).roman + tr(" OPEN") else tr(" - THE FINAL GATE IS OPEN"),
                        color = Color(0xFFFFB84D), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                }
                if (eng.swordGot.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(tr("BLADE CLAIMED: ") + tr(Content.sword(eng.swordGot).name).uppercase(), color = Color(0xFF57E389), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (isFinal) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr(if (save.masterSword) {
                            if (save.masterEnchanted) "THE ENCHANTED MASTER SWORD IS YOURS" else "THE MASTER SWORD IS YOURS"
                        } else {
                            "You threw a blade away, so the Master Sword will never answer."
                        }),
                        color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                }
                if (eng.questTitleDone.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(tr("QUEST COMPLETE"), color = Color(0xFF57E389), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(tr(eng.questTitleDone), color = Color(0xFF57E389), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(tr(eng.questDoneLine), color = Color(0xFF9FB2B6), fontSize = 10.sp, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(10.dp))
                if (save.betrayalPending) {
                    Text(tr("VESPER has turned. He will not answer again."), color = Color(0xFFFF5C7A), fontSize = 11.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                }
                if (save.endingPending) {
                    Text(tr("The final gate is behind you. Watch how it ends."), color = Color(0xFFFFE08A), fontSize = 11.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (save.betrayalPending) {
                        NeonButton(tr("VESPER TURNS"), Color(0xFFFF5C7A), {
                            ctl.playAnimGo("betrayal", Screen.HUB) {
                                save.betrayalSeen = true
                                save.betrayalPending = false
                                ctl.leaveLevel()
                                ctl.touch()
                            }
                        }, fontSize = 12.sp)
                    } else if (save.endingPending) {
                        NeonButton(tr("WATCH THE ENDING"), Color(0xFFFFE08A), {
                            ctl.playAnimGo("ending", Screen.HUB) {
                                save.endingSeen = true
                                save.endingPending = false
                                ctl.leaveLevel()
                                ctl.touch()
                            }
                        }, fontSize = 12.sp)
                    } else if (canNext) {
                        NeonButton(tr("NEXT LEVEL"), Color(0xFF35E0C8), {
                            ctl.launchLevel(nextId)
                        })
                    } else if (isEndless) {
                        NeonButton(tr("GO DEEPER"), Color(0xFFFF5C7A), {
                            ctl.launchEndless()
                        })
                    }
                    NeonButton(tr("HUB"), Color(0xFFB07CFF), {
                        ctl.leaveLevel()
                        ctl.go(Screen.HUB)
                    })
                    NeonButton(tr("WORLD MAP"), Color(0xFFFFB84D), {
                        ctl.leaveLevel()
                        ctl.openMap()
                    })
                }
            }
        }
    }
}
