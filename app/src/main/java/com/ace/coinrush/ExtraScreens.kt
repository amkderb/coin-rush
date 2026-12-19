package com.ace.coinrush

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
            Text(if (on) "ON" else "OFF", color = if (on) color else Color(0xFF7E9296), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingsScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    var confirmReset by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(save.btnScale) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF070B10), Color(0xFF131C26), Color(0xFF9FB2B6), 14)
        if (confirmReset) {
            ConfirmAsk("RESET EVERYTHING?", "Your coins, swords, keys, relics, records and settings will be wiped. This cannot be undone.", "RESET SAVE", Color(0xFFFF5C7A), {
                confirmReset = false
                ctl.resetSave()
            }, { confirmReset = false })
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("SETTINGS", color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.weight(1f))
                    Text("v" + Content.GAME_VERSION, color = Color(0xFF5C7074), fontSize = 10.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToggleRow("SOUND EFFECTS", save.soundOn, Color(0xFF35E0C8)) {
                            save.soundOn = !save.soundOn
                            Sound.sync(save)
                            ctl.touch()
                        }
                        ToggleRow("MUSIC", save.musicOn, Color(0xFF57E389)) {
                            save.musicOn = !save.musicOn
                            Sound.sync(save)
                            ctl.touch()
                        }
                        ToggleRow("LEFT-HANDED CONTROLS", save.leftHanded, Color(0xFFB07CFF)) {
                            save.leftHanded = !save.leftHanded
                            ctl.touch()
                        }
                        ToggleRow("VIBRATION ON HIT", save.vibrate, Color(0xFFFFB84D)) {
                            save.vibrate = !save.vibrate
                            ctl.touch()
                        }
                        ToggleRow("REDUCED FLASH", save.reduceFlash, Color(0xFFFFE08A)) {
                            save.reduceFlash = !save.reduceFlash
                            ctl.touch()
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text("BUTTON SIZE  " + ((scale * 100).toInt()) + "%", color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = scale,
                                    onValueChange = { scale = it },
                                    onValueChangeFinished = {
                                        save.btnScale = scale
                                        ctl.touch()
                                    },
                                    valueRange = 0.8f..1.2f
                                )
                                Text("Scales the on-screen move, jump and attack buttons.", color = Color(0xFF8FA3A8), fontSize = 9.sp)
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text("TUTORIAL", color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(if (save.tutorialDone) "Tutorial complete." else "Tutorial runs in World I - Level 1.", color = Color(0xFF8FA3A8), fontSize = 10.sp)
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                                .border(1.dp, Color(0x44506A70), RoundedCornerShape(10.dp)).padding(10.dp)
                        ) {
                            Column {
                                Text("NEW GAME+ DIFFICULTY", color = Color(0xFFE8F4F3), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                DifficultyBar(save.ngDifficulty, {
                                    save.ngDifficulty = it
                                    ctl.touch()
                                })
                                Spacer(Modifier.height(4.dp))
                                val t = NgPlus.byId(save.ngDifficulty)
                                Text(
                                    (if (save.ngPlus) "Active now: " else "Applies once NG+ starts: ") + t.label +
                                        "  -  enemy HP x" + fmt1(t.hpMul) + ", damage x" + fmt1(t.dmgMul) + ", coins x" + fmt1(t.coinMul),
                                    color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        NeonButton("RESET SAVE", Color(0xFFFF5C7A), { confirmReset = true }, Modifier.fillMaxWidth(), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonButton("BACK", Color(0xFF9FB2B6), { ctl.go(Screen.MENU) }, fontSize = 12.sp)
                    NeonButton("HUB", Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, fontSize = 12.sp)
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
                NeonButton("BACK", Color(0xFF9FB2B6), onBack, fontSize = 11.sp)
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
    SubScreenFrame("STORY LOG  " + unlockedCount + "/" + Lore.entries.size, Color(0xFF35E0C8), { ctl.go(Screen.MENU) }) {
        for (e in Lore.entries) {
            val open = e.unlocked(save)
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (open) Color(0xDD0B1519) else Color(0x88081013))
                    .border(1.dp, if (open) Color(0x5535E0C8) else Color(0x333A4A50), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Text(if (open) e.title else "LOCKED ENTRY", color = if (open) Color(0xFF35E0C8) else Color(0xFF56686C), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    if (open) {
                        Spacer(Modifier.height(2.dp))
                        Text(e.body, color = Color(0xFFCFE0E4), fontSize = 10.sp, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun BestiaryScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val seen = EnemyKind.all.count { save.seenEnemies.contains(it.key()) }
    SubScreenFrame("BESTIARY  " + seen + "/" + EnemyKind.all.size, Color(0xFFFF7A3C), { ctl.go(Screen.MENU) }) {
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
                    Text("? ? ?   -   not yet encountered", color = Color(0xFF56686C), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Column {
                        Text(nm, color = c(k.accent), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Text(
                            "BODY: " + k.elem.label + (if (k.elem != Elem.NONE) " (IMMUNE)" else "") +
                                "   WEAK: " + k.weak.label + (if (k.elem != Elem.NONE) "   IMMUNE: " + k.elem.label else ""),
                            color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold
                        )
                        Text(bestiaryTip(k), color = Color(0xFFCFE0E4), fontSize = 10.sp, lineHeight = 13.sp)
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
    SubScreenFrame("ACHIEVEMENTS  " + done + "/" + Achievements.list.size, Color(0xFFFFE08A), { ctl.go(Screen.MENU) }) {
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
                        Text(a.name, color = if (open) Color(0xFFFFE08A) else Color(0xFF7E9296), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Text(a.desc, color = if (open) Color(0xFFCFE0E4) else Color(0xFF56686C), fontSize = 10.sp)
                    }
                    Text(if (open) "UNLOCKED" else "LOCKED", color = if (open) Color(0xFF57E389) else Color(0xFF56686C), fontSize = 9.sp, fontWeight = FontWeight.Bold)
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
            Text(msg, color = Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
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
                Text(t.label, color = if (on) col else Color(0xFF9FB2B6), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
fun NgPlusSheet(ctl: AppController, onClose: () -> Unit) {
    val v = ctl.version
    val save = ctl.save
    val tier = NgPlus.byId(save.ngDifficulty)
    Box(Modifier.fillMaxSize().background(Color(0xB8030709)), contentAlignment = Alignment.Center) {
        Panel(Modifier.width(460.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("NEW GAME+  DIFFICULTY", color = Color(0xFFFF5C7A), fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(4.dp))
                Text("Pick how hard the second run hits. Everything you own carries over.", color = Color(0xFFCFE0E4), fontSize = 11.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                DifficultyBar(save.ngDifficulty, {
                    save.ngDifficulty = it
                    ctl.touch()
                })
                Spacer(Modifier.height(6.dp))
                Text(
                    tier.label + ":  enemy HP x" + fmt1(tier.hpMul) + "   damage x" + fmt1(tier.dmgMul) + "   coins x" + fmt1(tier.coinMul),
                    color = Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonButton("START NG+", Color(0xFFFF5C7A), {
                        if (ctl.activateNgPlus()) {
                            Sound.play("merge")
                            ctl.notifyToast("NEW GAME+ ACTIVE  -  " + NgPlus.byId(save.ngDifficulty).label)
                        }
                        onClose()
                    }, fontSize = 13.sp)
                    NeonButton("CANCEL", Color(0xFF9FB2B6), onClose, fontSize = 12.sp)
                }
            }
        }
    }
}
