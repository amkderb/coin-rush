package com.ace.coinrush

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HeroEmblem(ch: CharSpec, size: Dp, facing: Int = 1) {
    val trans = rememberInfiniteTransition(label = "emblem")
    val bob by trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "bob"
    )
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(c(ch.c1).copy(alpha = 0.14f), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(c(ch.c1).copy(alpha = 0.3f), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(2f))
        val sc = w / 52f
        drawHeroScaled(ch, w * 0.5f, h * 0.82f + sin(bob * PI * 2).toFloat() * 1.5f, facing, bob * 6f, true, sc)
    }
}

@Composable
fun GameTitle(width: Dp) {
    val trans = rememberInfiniteTransition(label = "title")
    val t by trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart), label = "ts"
    )
    val pA = remember { Path() }
    Canvas(Modifier.size(width, 130.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val time = t * 14f
        // far parallax pillars
        var i = 0
        while (i < 5) {
            val bx = ((i * 92f - time * 6f) % (w + 90f) + w + 90f) % (w + 90f) - 45f
            val bh = 30f + (i % 3) * 16f
            drawRoundRect(Color(0x260C4447), topLeft = Offset(bx, h - bh), size = Size(38f, bh), cornerRadius = CornerRadius(8f, 8f))
            i++
        }
        // mid parallax arches
        i = 0
        while (i < 3) {
            val bx = ((i * 170f - time * 14f) % (w + 200f) + w + 200f) % (w + 200f) - 100f
            drawRoundRect(Color(0x3835E0C8), topLeft = Offset(bx, 24f), size = Size(84f, 106f), cornerRadius = CornerRadius(42f, 42f), style = Stroke(2f))
            drawRoundRect(Color(0x180C4447), topLeft = Offset(bx + 10f, 34f), size = Size(64f, 96f), cornerRadius = CornerRadius(32f, 32f))
            i++
        }
        // drifting embers
        i = 0
        while (i < 16) {
            val ex = ((i * 61f + time * (10f + (i % 4) * 5f)) % (w + 40f)) - 20f
            val ey = h - ((i * 37f + time * (14f + (i % 3) * 8f)) % (h + 20f))
            drawCircle(Color(0xFF59F2DE).copy(alpha = 0.14f + (i % 3) * 0.06f), radius = 1.2f + (i % 3) * 0.7f, center = Offset(ex, ey))
            i++
        }
        // layered title with glow pulse
        val pulse = 0.55f + 0.45f * sin(time * 2.2f)
        drawStr("COIN RUSH", cx, 68f, 66f, Color(0xFF35E0C8).copy(alpha = 0.14f * pulse), 1, true)
        drawStr("COIN RUSH", cx, 65f, 62f, Color(0xFF35E0C8).copy(alpha = 0.30f + 0.12f * pulse), 1, true)
        drawStr("COIN RUSH", cx, 63f, 60f, Color(0xFFF2FBFA), 1, true)
        // shine sweep
        val sx = -70f + ((time * 0.9f) % 1f) * (w + 140f)
        pA.reset()
        pA.moveTo(sx - 26f, 16f)
        pA.lineTo(sx - 12f, 16f)
        pA.lineTo(sx + 38f, 98f)
        pA.lineTo(sx + 22f, 98f)
        pA.close()
        drawPath(pA, Color(0x55E8FFFA))
        drawLine(Color(0xFF35E0C8).copy(alpha = 0.30f), Offset(sx - 52f, 14f), Offset(sx + 8f, 100f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawStr("R I S E   F R O M   T H E   G A T E", cx, 104f, 12f, Color(0xFF9FB2B6), 1, false)
    }
}

@Composable
fun MenuScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val ch = Content.char(save.character)
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF040C0E), Color(0xFF0C2426), Color(0xFF35E0C8), 32)
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gx = w * 0.24f
            drawRoundRect(Color(0x33224748), topLeft = Offset(gx - 110f, h * 0.12f), size = Size(220f, h * 0.9f), cornerRadius = CornerRadius(110f, 110f))
            drawRoundRect(Color(0x5535E0C8), topLeft = Offset(gx - 110f, h * 0.12f), size = Size(220f, h * 0.9f), cornerRadius = CornerRadius(110f, 110f), style = Stroke(2f))
            drawRect(Color(0x0D9FF7EA), topLeft = Offset(gx - 34f, h * 0.18f), size = Size(68f, h * 0.8f))
        }
        Column(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTitle(360.dp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeroEmblem(ch, 96.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(ch.name, color = c(ch.c1), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Text(ch.role, color = Color(0xFF9FB2B6), fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Coins " + save.coins + "   ·   Keys " + save.keys + "/5", color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (save.keys > 0) Text("World 1 cleared", color = Color(0xFF57E389), fontSize = 11.sp)
                }
            }
        }
        Column(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 44.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NeonButton(if (save.charChosen) "PLAY" else "START", Color(0xFF35E0C8), {
                if (!save.charChosen) ctl.go(Screen.CHAR_SELECT) else ctl.go(Screen.WORLDS)
            }, Modifier.width(220.dp), fontSize = 20.sp)
            NeonButton("QUEST HUB", Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, Modifier.width(200.dp))
            NeonButton("SHOP", Color(0xFFFFB84D), { ctl.go(Screen.SHOP) }, Modifier.width(200.dp))
            NeonButton("INVENTORY", Color(0xFF9FB2B6), { ctl.go(Screen.INVENTORY) }, Modifier.width(200.dp))
            Text("v0.1 · Phase 1", color = Color(0xFF5C7074), fontSize = 10.sp)
        }
    }
}

@Composable
fun CharSelectScreen(ctl: AppController) {
    val v = ctl.version
    var picked by remember { mutableIntStateOf(Content.chars.indexOfFirst { it.id == ctl.save.character }.let { if (it < 0) 1 else it }) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF050B10), Color(0xFF101C2A), Color(0xFF8B7CFF), 20)
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("CHOOSE YOUR HERO", color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                Text("Swipe for all 7", color = Color(0xFF7E9296), fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for ((i, ch) in Content.chars.withIndex()) {
                    val selected = i == picked
                    HeroCard(ch, selected, { picked = i }, Modifier.width(238.dp).fillMaxHeight())
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeonButton("BACK", Color(0xFF9FB2B6), { ctl.go(if (ctl.save.charChosen) Screen.WORLDS else Screen.MENU) })
                Spacer(Modifier.width(12.dp))
                val ch = Content.chars[picked]
                Text("Selected: " + ch.name + " — " + ch.passive, color = c(ch.c1), fontSize = 12.sp, modifier = Modifier.weight(1f))
                NeonButton(if (ctl.save.charChosen) "CONFIRM HERO" else "BEGIN", Color(0xFF35E0C8), {
                    ctl.save.character = ch.id
                    ctl.save.charChosen = true
                    ctl.touch()
                    ctl.go(Screen.WORLDS)
                }, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun HeroCard(ch: CharSpec, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val border = if (selected) c(ch.c1) else Color(0x334E6368)
    val bg = if (selected) Color(0xEE102229) else Color(0xCC0A1418)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(if (selected) 2.5.dp else 1.dp, border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeroEmblem(ch, 58.dp)
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(ch.name, color = if (selected) c(ch.c1) else Color(0xFFE8F4F3), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, lineHeight = 15.sp)
                    Text(ch.role, color = Color(0xFF8FA3A8), fontSize = 9.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            StatBar("HP", ch.hp / 170f, c(ch.c1))
            StatBar("SPD", ch.speed / 225f, c(ch.c1))
            StatBar("DMG", (ch.dmg + (if (ch.crit > 0f) 0.15f else 0f)) / 1.3f, c(ch.c1))
            StatBar("ATK", (0.58f - ch.atkCd) / 0.36f, c(ch.c1))
            StatBar("JMP", ch.jump / 660f, c(ch.c1))
            Spacer(Modifier.height(4.dp))
            Text(ch.passive, color = Color(0xFF57E389), fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center)
            Text(ch.weakness, color = Color(0xFFFF8478), fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(2.dp))
            val fav = ch.favoured.joinToString(", ") { Content.world(it).name }
            Text("Favoured: " + fav, color = Color(0xFFFFD98A), fontSize = 9.sp, textAlign = TextAlign.Center)
            if (ch.weakWorlds.isNotEmpty()) {
                val weak = ch.weakWorlds.joinToString(", ") { Content.world(it).name }
                Text("Weak in: " + weak, color = Color(0xFFFF8478), fontSize = 9.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun WorldSelectScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    var selWorld by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF040C0E), Color(0xFF0B1F22), c(Content.world(selWorld).accent).copy(alpha = 0.8f), 18)
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("WORLD SELECT", color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                Text("Coins " + save.coins, color = Color(0xFFFFE08A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(14.dp))
                Text("Hero: " + Content.char(save.character).name, color = c(Content.char(save.character).c1), fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.width(178.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (w in Content.worlds) {
                        val unlocked = Content.worldUnlocked(save, w.id)
                        val sel = selWorld == w.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (sel) c(w.accent).copy(alpha = 0.20f) else Color(0xAA0A1418))
                                .border(if (sel) 2.dp else 1.dp, if (sel) c(w.accent) else Color(0x334E6368), RoundedCornerShape(10.dp))
                                .clickable { selWorld = w.id }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(w.roman, color = c(w.accent), fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.width(24.dp))
                            Column(Modifier.weight(1f)) {
                                Text(w.name, color = if (unlocked) Color(0xFFE8F4F3) else Color(0xFF77858A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(w.tagline, color = Color(0xFF6F8388), fontSize = 8.sp, maxLines = 1)
                            }
                            if (!unlocked) Glyph("lock", Color(0xFF9FB2B6), 15.dp)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f).fillMaxSize()) {
                    val w = Content.world(selWorld)
                    val unlocked = Content.worldUnlocked(save, selWorld)
                    if (selWorld == 0) {
                        LevelGrid(ctl, save, w)
                    } else if (unlocked) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text("WORLD " + w.roman + " — " + w.name, color = c(w.accent), fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                            Spacer(Modifier.height(6.dp))
                            Text("Key claimed. This world opens in Phase 2.", color = Color(0xFFE8F4F3), fontSize = 14.sp, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text("10 levels, 2 mini bosses and a world boss are being forged.", color = Color(0xFF9FB2B6), fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                    } else {
                        Panel(Modifier.align(Alignment.Center).width(340.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Glyph("lock", Color(0xFF9FB2B6), 44.dp)
                                Spacer(Modifier.height(8.dp))
                                Text("WORLD " + w.roman + " — " + w.name, color = c(w.accent), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                                Spacer(Modifier.height(6.dp))
                                val prev = Content.world(selWorld - 1)
                                Text("Locked. Defeat the World " + prev.roman + " boss to claim Gate Key " + prev.roman + ".", color = Color(0xFFCFE0E4), fontSize = 12.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Glyph("key", if (save.keys >= selWorld) Color(0xFFFFB84D) else Color(0xFF44565B), 20.dp)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Keys held: " + save.keys + " / 5", color = Color(0xFFFFB84D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonButton("MENU", Color(0xFF9FB2B6), { ctl.go(Screen.MENU) })
                NeonButton("QUEST HUB", Color(0xFFB07CFF), { ctl.go(Screen.HUB) })
                NeonButton("HERO", Color(0xFF8B7CFF), { ctl.go(Screen.CHAR_SELECT) })
                NeonButton("INVENTORY", Color(0xFFFFB84D), { ctl.go(Screen.INVENTORY) })
                Text("World 1 levels are open. Clear them to earn coins and trials.", color = Color(0xFF6F8388), fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun LevelGrid(ctl: AppController, save: SaveData, w: WorldSpec) {
    val v = ctl.version
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("WORLD I — ASHEN GATE", color = c(w.accent), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
            if (save.keys > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph("key", Color(0xFFFFB84D), 16.dp)
                    Spacer(Modifier.width(4.dp))
                    Text("Gate Key I owned", color = Color(0xFFFFB84D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        val lv = Content.levelsOf(0)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0 until 2) {
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (col in 0 until 5) {
                        val spec = lv[row * 5 + col]
                        LevelTile(spec, spec.id <= save.unlockedLevel, spec.id in save.completed, Modifier.weight(1f).fillMaxSize()) {
                            if (spec.id <= save.unlockedLevel) ctl.launchLevel(spec.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LevelTile(spec: LevelSpec, unlocked: Boolean, done: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val rc = c(spec.rarity.color)
    val bg = if (unlocked) Color(0xDD0C1A1F) else Color(0xAA0A1013)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(if (done) 2.dp else 1.2.dp, if (unlocked) rc.copy(alpha = if (done) 1f else 0.7f) else Color(0xFF33454A), RoundedCornerShape(12.dp))
            .clickable(enabled = unlocked) { onClick() }
            .padding(6.dp)
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (spec.kind == LevelKind.BOSS) {
                    Text("BOSS", color = if (unlocked) Color(0xFFFFB84D) else Color(0xFF5F7075), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                } else if (spec.kind == LevelKind.MINI) {
                    Text("MINI", color = if (unlocked) Color(0xFFFF7A3C) else Color(0xFF5F7075), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text(spec.rarity.label.uppercase(), color = if (unlocked) rc else Color(0xFF5F7075), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                if (done) Text("OK", color = Color(0xFF57E389), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                else if (!unlocked) Glyph("lock", Color(0xFF5F7075), 12.dp)
            }
            Text("" + spec.num, color = if (unlocked) Color(0xFFF2FBFA) else Color(0xFF5F7075), fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text(spec.title, color = if (unlocked) Color(0xFFB8C6CA) else Color(0xFF5F7075), fontSize = 8.sp, maxLines = 1)
        }
    }
}
