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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ToggleRow(label: String, on: Boolean, color: Color, onTap: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (on) color.copy(alpha = 0.16f) else Color(0xCC0A1418))
            .border(1.dp, if (on) color.copy(alpha = 0.8f) else Color(0x44506A70), RoundedCornerShape(10.dp))
            .clickable { Sound.play("click"); onTap() }
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(if (on) tr("ON") else tr("OFF"), color = if (on) color else Color(0xFF7E9296), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SliderCard(title: String, note: String, value: Float, range: ClosedFloatingPointRange<Float>, onDone: (Float) -> Unit) {
    var cur by remember { mutableFloatStateOf(value) }
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
            .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column {
            Text(title + "  " + ltr(((cur * 100).toInt()).toString() + "%"), color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(
                value = cur,
                onValueChange = { cur = it },
                onValueChangeFinished = { onDone(cur) },
                valueRange = range
            )
            if (note.isNotEmpty()) Text(tr(note), color = Color(0xFF8FA3A8), fontSize = 9.sp)
        }
    }
}

private fun keyLabel(code: Int): String = when (code) {
    96 -> "A"
    97 -> "B"
    99 -> "X"
    100 -> "Y"
    108 -> "START"
    21 -> "D-PAD LEFT"
    22 -> "D-PAD RIGHT"
    62 -> "SPACE"
    29 -> "A KEY"
    32 -> "D KEY"
    66 -> "ENTER"
    111 -> "ESC"
    40 -> "L"
    else -> "KEY " + code
}

@Composable
fun RemapRow(ctl: AppController, id: String, label: String) {
    val save = ctl.save
    val code = when (id) {
        "left" -> save.ctrlLeft
        "right" -> save.ctrlRight
        "jump" -> save.ctrlJump
        "attack" -> save.ctrlAttack
        "sprint" -> save.ctrlSprint
        "art" -> save.ctrlArt
        else -> save.ctrlPause
    }
    val waiting = ctl.remapTarget == id
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(if (waiting) Color(0x3335E0C8) else Color(0xCC0A1418))
            .border(1.dp, if (waiting) Color(0xFF35E0C8) else Color(0x44506A70), RoundedCornerShape(8.dp))
            .clickable(interactionSource = isrc, indication = null) { Sound.play("click"); ctl.remapTarget = id }
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr(label), color = Color(0xFFE8F4F3), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(if (waiting) tr("PRESS A KEY...") else tr(keyLabel(code)), color = if (waiting) Color(0xFF35E0C8) else Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    var confirmReset by remember { mutableStateOf(false) }
    var confirmSlot by remember { mutableStateOf(-1) }
    var confirmPaste by remember { mutableStateOf(false) }
    var confirmImport by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF070B10), Color(0xFF131C26), Color(0xFF9FB2B6), 14)
        if (confirmReset) {
            ConfirmAsk(tr("RESET EVERYTHING?"), tr("Your coins, swords, keys, relics, records and settings in this slot will be wiped. This cannot be undone."), tr("RESET SAVE"), Color(0xFFFF5C7A), {
                confirmReset = false
                ctl.resetSave()
            }, { confirmReset = false })
        } else if (confirmSlot >= 0) {
            ConfirmAsk(tr("LOAD SLOT ") + (confirmSlot + 1) + "?", tr("Your current slot is saved first. Records and settings switch to the chosen slot."), tr("SWITCH"), Color(0xFF35E0C8), {
                val target = confirmSlot
                confirmSlot = -1
                ctl.switchSlot(target)
            }, { confirmSlot = -1 })
        } else if (confirmPaste) {
            ConfirmAsk(tr("PASTE BACKUP INTO THIS SLOT?"), tr("This replaces everything in the selected slot with the clipboard backup. This cannot be undone."), tr("PASTE"), Color(0xFFB07CFF), {
                confirmPaste = false
                val ok = ctl.pasteBackup()
                ctl.notifyToast(if (ok) tr("BACKUP PASTED INTO THIS SLOT") else tr("CLIPBOARD IS NOT A COIN RUSH BACKUP"))
            }, { confirmPaste = false })
        } else if (confirmImport) {
            ConfirmAsk(tr("IMPORT BACKUP INTO THIS SLOT?"), tr("This replaces everything in the selected slot with the export file on this phone. This cannot be undone."), tr("IMPORT"), Color(0xFFFFB84D), {
                confirmImport = false
                val ok = ctl.importSlot()
                ctl.notifyToast(if (ok) tr("SLOT IMPORTED") else tr("NO EXPORT FILE FOR THIS SLOT"))
            }, { confirmImport = false })
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("SETTINGS"), color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.weight(1f))
                    Text(ltr("v" + Content.GAME_VERSION), color = Color(0xFF5C7074), fontSize = 10.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToggleRow(tr("SOUND EFFECTS"), save.soundOn, Color(0xFF35E0C8)) {
                            save.soundOn = !save.soundOn
                            ctl.syncPrefs()
                            ctl.touch()
                        }
                        ToggleRow(tr("MUSIC"), save.musicOn, Color(0xFF57E389)) {
                            save.musicOn = !save.musicOn
                            ctl.syncPrefs()
                            ctl.touch()
                        }
                        ToggleRow(tr("LEFT-HANDED CONTROLS"), save.leftHanded, Color(0xFFB07CFF)) {
                            save.leftHanded = !save.leftHanded
                            ctl.touch()
                        }
                        ToggleRow(tr("VIBRATION ON HIT"), save.vibrate, Color(0xFFFFB84D)) {
                            save.vibrate = !save.vibrate
                            ctl.touch()
                        }
                        ToggleRow(tr("REDUCED FLASH"), save.reduceFlash, Color(0xFFFFE08A)) {
                            save.reduceFlash = !save.reduceFlash
                            ctl.touch()
                        }
                        ToggleRow(tr("COLOUR-BLIND PALETTE"), save.colorBlind, Color(0xFF56B4E9)) {
                            save.colorBlind = !save.colorBlind
                            ctl.syncPrefs()
                            ctl.touch()
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text(tr("LANGUAGE"), color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    NeonButton(tr("ENGLISH"), if (save.lang != "ar") Color(0xFF35E0C8) else Color(0xFF9FB2B6), {
                                        save.lang = "en"
                                        ctl.syncPrefs()
                                        ctl.touch()
                                    }, Modifier.weight(1f), fontSize = 11.sp)
                                    NeonButton(tr("العربية"), if (save.lang == "ar") Color(0xFF35E0C8) else Color(0xFF9FB2B6), {
                                        save.lang = "ar"
                                        ctl.syncPrefs()
                                        ctl.touch()
                                    }, Modifier.weight(1f), fontSize = 11.sp)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(tr("Arabic switches every screen to right-to-left."), color = Color(0xFF8FA3A8), fontSize = 9.sp)
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text(tr("SAVE SLOTS"), color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                for (sl in 0..2) {
                                    val active = sl == ctl.slot
                                    Box(
                                        Modifier.fillMaxWidth().padding(bottom = 4.dp).clip(RoundedCornerShape(8.dp))
                                            .background(if (active) Color(0x3335E0C8) else Color(0xCC0A1418))
                                            .border(1.dp, if (active) Color(0xFF35E0C8) else Color(0x44506A70), RoundedCornerShape(8.dp))
                                            .clickable { if (!active) confirmSlot = sl }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(tr("SLOT ") + (sl + 1), color = Color(0xFFE8F4F3), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.width(8.dp))
                                            // 2.21: slotSummary now carries hero, progress, time, coins and the
                                            // real NG+ state, already translated; two lines hold it in the
                                            // narrow left column.
                                            Text(SaveStore.slotSummary(ctl.ctx, sl), color = if (active) Color(0xFF9FF7EA) else Color(0xFF9FB2B6), fontSize = 9.sp, lineHeight = 11.sp, modifier = Modifier.weight(1f), maxLines = 2)
                                            if (active) Text(tr("ACTIVE"), color = Color(0xFF35E0C8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    NeonButton(tr("EXPORT"), Color(0xFF57E389), {
                                        val nm = ctl.exportSlot()
                                        ctl.notifyToast(if (nm.isEmpty()) tr("EXPORT FAILED") else tr("EXPORTED ") + nm + tr(" TO APP FILES"))
                                    }, Modifier.weight(1f), fontSize = 10.sp)
                                    NeonButton(tr("IMPORT"), Color(0xFFFFB84D), { confirmImport = true }, Modifier.weight(1f), fontSize = 10.sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    NeonButton(tr("SHARE"), Color(0xFF56B4E9), {
                                        val ok = ctl.shareBackup()
                                        ctl.notifyToast(if (ok) tr("BACKUP SHARED") else tr("NOTHING TO SHARE IN THIS SLOT"))
                                    }, Modifier.weight(1f), fontSize = 10.sp)
                                    NeonButton(tr("COPY"), Color(0xFF35E0C8), {
                                        val ok = ctl.copyBackup()
                                        ctl.notifyToast(if (ok) tr("BACKUP COPIED") else tr("NOTHING TO COPY IN THIS SLOT"))
                                    }, Modifier.weight(1f), fontSize = 10.sp)
                                    NeonButton(tr("PASTE"), Color(0xFFB07CFF), { confirmPaste = true }, Modifier.weight(1f), fontSize = 10.sp)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(tr("Share or copy this slot as text, or paste a backup into it."), color = Color(0xFF8FA3A8), fontSize = 9.sp)
                            }
                        }
                        // 2.13: breathing room so the backup row scrolls fully clear of the bottom bar
                        Spacer(Modifier.height(14.dp))
                    }
                    Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleRow(tr("ASSIST MODE"), save.assistMode, Color(0xFF57E389)) {
                            save.assistMode = !save.assistMode
                            ctl.touch()
                        }
                        Text(tr("Assist mode halves the damage you take in every run."), color = Color(0xFF8FA3A8), fontSize = 9.sp)
                        SliderCard(tr("BUTTON SIZE"), "Scales the on-screen move, jump and attack buttons.", save.btnScale, 0.8f..1.2f) {
                            save.btnScale = it
                            ctl.touch()
                        }
                        SliderCard(tr("SCREEN SHAKE"), "Scales how hard the screen shakes on hits and boss slams.", save.shakeScale, 0f..1.5f) {
                            save.shakeScale = it
                            ctl.touch()
                        }
                        SliderCard(tr("SFX VOLUME"), "", save.sfxVol, 0f..1f) {
                            save.sfxVol = it
                            ctl.syncPrefs()
                            ctl.touch()
                            Sound.play("coin")
                        }
                        SliderCard(tr("MUSIC VOLUME"), "", save.musicVol, 0f..1f) {
                            save.musicVol = it
                            ctl.syncPrefs()
                            ctl.touch()
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text(tr("NEW GAME+ DIFFICULTY"), color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                DifficultyBar(save.ngDifficulty, {
                                    save.ngDifficulty = it
                                    ctl.touch()
                                })
                                Spacer(Modifier.height(4.dp))
                                val t = NgPlus.byId(save.ngDifficulty)
                                Text(
                                    (if (save.ngPlus) tr("Active now: ") else tr("Applies once NG+ starts: ")) + tr(t.label) +
                                        tr("  -  enemy HP x") + fmt1(t.hpMul) + tr(", damage x") + fmt1(t.dmgMul) + tr(", coins x") + fmt1(t.coinMul),
                                    color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(tr("CONTROLS"), color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(tr("Controller D-pad / stick, A jump, X attack, B sprint, Y Sword Art, Start pause. Keyboard: arrows/WASD, Space, J, K, L, Esc. Tap a row then press the new key."), color = Color(0xFF8FA3A8), fontSize = 9.sp)
                                RemapRow(ctl, "left", "MOVE LEFT")
                                RemapRow(ctl, "right", "MOVE RIGHT")
                                RemapRow(ctl, "jump", "JUMP")
                                RemapRow(ctl, "attack", "ATTACK")
                                RemapRow(ctl, "sprint", "SPRINT")
                                RemapRow(ctl, "art", "SWORD ART")
                                RemapRow(ctl, "pause", "PAUSE")
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text(tr("TUTORIAL"), color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(if (save.tutorialDone) tr("Tutorial complete.") else tr("Tutorial runs in World I - Level 1."), color = Color(0xFF8FA3A8), fontSize = 10.sp)
                                Spacer(Modifier.height(5.dp))
                                NeonButton(tr("REPLAY TUTORIAL"), Color(0xFF35E0C8), {
                                    save.tutorialDone = false
                                    ctl.touch()
                                    ctl.notifyToast(tr("TUTORIAL WILL RUN ON WORLD I - LEVEL 1"))
                                }, Modifier.fillMaxWidth(), fontSize = 10.sp)
                            }
                        }
                        NeonButton(tr("RESET SAVE"), Color(0xFFFF5C7A), { confirmReset = true }, Modifier.fillMaxWidth(), fontSize = 12.sp)
                        Spacer(Modifier.height(14.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 2.17: opened from a paused run, this reads RESUME and goes back to the run.
                    NeonButton(tr(if (ctl.settingsFrom == Screen.GAME) "RESUME" else "BACK"), Color(0xFF9FB2B6), { ctl.leaveSettings() }, fontSize = 12.sp)
                    if (ctl.settingsFrom != Screen.GAME) {
                        NeonButton(tr("HUB"), Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, fontSize = 12.sp)
                        NeonButton(tr("RECORDS"), Color(0xFF35E0C8), { ctl.go(Screen.RECORDS) }, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SubScreenFrame(title: String, color: Color, onBack: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF050B10), Color(0xFF101C2A), color, 14)
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                NeonButton(tr("BACK"), Color(0xFF9FB2B6), onBack, fontSize = 11.sp)
            }
            Spacer(Modifier.height(6.dp))
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                content()
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun LoreScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val unlockedCount = Lore.entries.count { it.unlocked(save) }
    SubScreenFrame(tr("STORY LOG") + "  " + unlockedCount + "/" + Lore.entries.size, Color(0xFF35E0C8), { ctl.go(Screen.MENU) }) {
        for (e in Lore.entries) {
            val open = e.unlocked(save)
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (open) Color(0xDD0B1519) else Color(0x88081013))
                    .border(1.dp, if (open) Color(0x5535E0C8) else Color(0x333A4A50), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Text(if (open) tr(e.title) else tr("LOCKED ENTRY"), color = if (open) Color(0xFF35E0C8) else Color(0xFF56686C), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    if (open) {
                        Spacer(Modifier.height(2.dp))
                        Text(tr(e.body), color = Color(0xFFCFE0E4), fontSize = 10.sp, lineHeight = 14.sp)
                    }
                }
            }
        }
        // 2.4: the art licences (CC-BY) ask for credit, so it lives in the app now
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xDD0B1519))
                .border(1.dp, Color(0x4435E0C8), RoundedCornerShape(10.dp)).padding(10.dp)
        ) {
            Text(tr("ART CREDITS"), color = Color(0xFF35E0C8), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(3.dp))
            Text(
                tr("Hero knight sprites: Knight of Finlandia / Knight in Templar Colors and Orc sprite sheet by Master484 (CC-BY 3.0).\n" +
                    "Enemy sprites: Redshrike, Emcee Flesher, Ansimuz, Calciumtrice, surt, Balmer, Puffolotti, Sparky (OpenGameArt, CC-BY 3.0).\n" +
                    "Sunken Forest background kit by ArtByte (CC-BY).\n" +
                    "Free Ice Forest pack by LudicArts (CC-BY).\n" +
                    "Kenney 1-bit Platformer Pack (CC0).\n" +
                    "Music and sound: synthesised in the app with Kotlin and Jetpack Compose."),
                color = Color(0xFFCFE0E4), fontSize = 10.sp, lineHeight = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(tr("Coin Rush is a personal project. Each asset above is used under its own free licence."), color = Color(0xFF8FA3A8), fontSize = 9.sp)
        }
    }
}

@Composable
fun BestiaryScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val seen = EnemyKind.all.count { save.seenEnemies.contains(it.key()) }
    SubScreenFrame(tr("BESTIARY") + "  " + seen + "/" + EnemyKind.all.size, Color(0xFFFF7A3C), { ctl.go(Screen.MENU) }) {
        // 2.8: the element rule in one line, right above the creatures it applies to
        Text(tr("WEAK x2 damage  -  IMMUNE x0.45"), color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        for (k in EnemyKind.all) {
            val open = save.seenEnemies.contains(k.key())
            val nm = if (k.title().isNotEmpty()) k.title() else k.key().replace('_', ' ')
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (open) Color(0xDD0B1519) else Color(0x88081013))
                    .border(1.dp, if (open) c(k.accent).copy(alpha = 0.5f) else Color(0x333A4A50), RoundedCornerShape(10.dp))
                    .padding(9.dp)
            ) {
                if (!open) {
                    Text(tr("? ? ?   -   not yet encountered"), color = Color(0xFF56686C), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.size(30.dp)) {
                            drawEnemyIcon(k, size.width * 0.5f, size.height * 0.55f, size.minDimension * 0.40f, c(k.accent))
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tr(nm), color = c(k.accent), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                            Text(tr("BODY: ") + tr(k.elem.label) + (if (k.elem != Elem.NONE) tr(" (IMMUNE)") else "") +
                                    tr("   WEAK: ") + tr(k.weak.label) + (if (k.elem != Elem.NONE) tr("   IMMUNE: ") + tr(k.elem.label) else ""),
                                color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold
                            )
                            Text(tr(bestiaryTip(k)), color = Color(0xFFCFE0E4), fontSize = 10.sp, lineHeight = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val done = Achievements.list.count { save.unlockedAch.contains(it.id) }
    SubScreenFrame(tr("ACHIEVEMENTS") + "  " + done + "/" + Achievements.list.size, Color(0xFFFFE08A), { ctl.go(Screen.MENU) }) {
        for (a in Achievements.list) {
            val open = save.unlockedAch.contains(a.id)
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (open) Color(0xDD1A1608) else Color(0x88081013))
                    .border(1.dp, if (open) Color(0xAAFFE08A) else Color(0x333A4A50), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph("star", if (open) Color(0xFFFFE08A) else Color(0xFF3A474C), 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(a.name), color = if (open) Color(0xFFFFE08A) else Color(0xFF7E9296), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Text(tr(a.desc), color = if (open) Color(0xFFCFE0E4) else Color(0xFF56686C), fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        // 2.21: every award shows the coins it pays, unlocked or not
                        Text(ltr("+" + a.coins) + " " + tr("coins"), color = if (open) Color(0xFFFFE08A) else Color(0xFF8A9A9E), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Spacer(Modifier.height(2.dp))
                        Text(if (open) tr("UNLOCKED") else tr("LOCKED"), color = if (open) Color(0xFF57E389) else Color(0xFF56686C), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ToastHost(ctl: AppController) {
    val msg = ctl.achToast
    val key = ctl.achToastT
    val isrc = remember { MutableInteractionSource() }
    if (msg.isEmpty()) return
    Box(
        Modifier.fillMaxWidth().padding(top = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xF00A1418))
                .border(2.dp, Color(0xFFFFE08A), RoundedCornerShape(6.dp))
                .clickable(interactionSource = isrc, indication = null) { ctl.achToast = "" }
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(tr(msg), color = Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
    androidx.compose.runtime.LaunchedEffect(key) {
        kotlinx.coroutines.delay(3200)
        if (ctl.achToastT == key) ctl.achToast = ""
    }
}

@Composable
fun DifficultyBar(selected: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (t in NgPlus.tiers) {
            val on = t.id == selected
            val col = when (t.id) {
                "easy" -> Color(0xFF57E389)
                "normal" -> Color(0xFF35E0C8)
                "hard" -> Color(0xFFFFB84D)
                "expert" -> Color(0xFFFF7A3C)
                else -> Color(0xFFFF5C7A)
            }
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(4.dp))
                    .background(if (on) col.copy(alpha = 0.30f) else Color(0xCC0A1418))
                    .border(if (on) 2.dp else 1.dp, if (on) col else Color(0x44506A70), RoundedCornerShape(4.dp))
                    .clickable { Sound.play("click"); onPick(t.id) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(tr(t.label), color = if (on) col else Color(0xFF9FB2B6), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
fun NgPlusSheet(ctl: AppController, onClose: () -> Unit) {
    val v = ctl.version
    val save = ctl.save
    val tier = NgPlus.byId(save.ngDifficulty)
    // 2.19: New Game+ now resets the story, so it asks first and names what is kept.
    var confirm by remember { mutableStateOf(false) }
    if (confirm) {
        ConfirmAsk(
            tr("BEGIN NEW GAME+?"),
            tr("The story restarts at World I, and enemies hit at ") + tr(tier.label) + tr(" strength. You keep coins, blades, upgrades, relics, records and awards. Levels, keys and story scenes reset."),
            tr("START"), Color(0xFFFF5C7A), {
                confirm = false
                if (ctl.activateNgPlus()) {
                    Sound.play("merge")
                    ctl.notifyToast(tr("NEW GAME+ ACTIVE  -  ") + tr(NgPlus.byId(save.ngDifficulty).label))
                    ctl.leaveLevel()
                    ctl.openMap()
                }
                onClose()
            }, { confirm = false }
        )
        return
    }
    Box(Modifier.fillMaxSize().background(Color(0xB8030709)), contentAlignment = Alignment.Center) {
        Panel(Modifier.width(460.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("NEW GAME+  DIFFICULTY"), color = Color(0xFFFF5C7A), fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(4.dp))
                Text(tr("Pick how hard the second run hits. Everything you own carries over and the story starts again at World I."), color = Color(0xFFCFE0E4), fontSize = 11.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                DifficultyBar(save.ngDifficulty, {
                    save.ngDifficulty = it
                    ctl.touch()
                })
                Spacer(Modifier.height(6.dp))
                Text(
                    tr(tier.label) + tr(":  enemy HP x") + fmt1(tier.hpMul) + tr("   damage x") + fmt1(tier.dmgMul) + tr("   coins x") + fmt1(tier.coinMul),
                    color = Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonButton(tr("START NG+"), Color(0xFFFF5C7A), { confirm = true }, fontSize = 13.sp)
                    NeonButton(tr("CANCEL"), Color(0xFF9FB2B6), onClose, fontSize = 12.sp)
                }
            }
        }
    }
}
