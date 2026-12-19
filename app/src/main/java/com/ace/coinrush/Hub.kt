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
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VesperScene(accent: Color) {
    val trans = rememberInfiniteTransition(label = "vesper")
    val t by trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        drawRect(Brush.verticalGradient(listOf(Color(0xFF06100F), Color(0xFF0E211F)), startY = 0f, endY = h))
        drawRoundRect(Color(0x5535E0C8), topLeft = Offset(cx - w * 0.28f, h * 0.1f), size = Size(w * 0.56f, h * 0.9f), cornerRadius = CornerRadius(w * 0.28f, w * 0.28f), style = Stroke(3f))
        drawRect(Color(0x2235E0C8), topLeft = Offset(cx - w * 0.2f, h * 0.16f), size = Size(w * 0.4f, h * 0.84f))
        for (i in 0 until 2) {
            val lx = if (i == 0) w * 0.12f else w * 0.88f
            val ly = h * 0.24f + sin(t * PI * 2 + i) * 4f
            drawCircle(accent.copy(alpha = 0.22f), radius = 30f, center = Offset(lx, ly))
            drawCircle(Color(0xFFFFD98A), radius = 7f, center = Offset(lx, ly))
            drawLine(Color(0xFF33454A), Offset(lx, 0f), Offset(lx, ly - 8f), strokeWidth = 2f)
        }
        val bob = sin(t * PI * 4).toFloat() * 7f
        val vy = h * 0.52f + bob
        drawCircle(accent.copy(alpha = 0.14f), radius = w * 0.32f, center = Offset(cx, vy))
        val cloak = Path()
        cloak.moveTo(cx - w * 0.16f, vy + h * 0.32f)
        cloak.quadraticTo(cx - w * 0.19f, vy - h * 0.09f, cx, vy - h * 0.22f)
        cloak.quadraticTo(cx + w * 0.19f, vy - h * 0.09f, cx + w * 0.16f, vy + h * 0.32f)
        for (i in 0 until 5) {
            val tx = cx + w * 0.16f - i * w * 0.064f
            cloak.quadraticTo(tx - w * 0.03f, vy + h * 0.36f + sin(t * PI * 6 + i).toFloat() * 5f, tx - w * 0.06f, vy + h * 0.32f)
        }
        cloak.close()
        drawPath(cloak, Color(0xFF0A1318))
        drawPath(cloak, accent.copy(alpha = 0.4f), style = Stroke(2.5f))
        drawCircle(Color(0xFF05090B), radius = w * 0.075f, center = Offset(cx, vy - h * 0.09f))
        drawRoundRect(accent, topLeft = Offset(cx - w * 0.05f, vy - h * 0.105f), size = Size(w * 0.035f, h * 0.014f), cornerRadius = CornerRadius(2f, 2f))
        drawRoundRect(accent, topLeft = Offset(cx + w * 0.015f, vy - h * 0.105f), size = Size(w * 0.035f, h * 0.014f), cornerRadius = CornerRadius(2f, 2f))
        val ox = cx + w * 0.24f
        val oy = vy - h * 0.02f + sin(t * PI * 2).toFloat() * 8f
        drawCircle(accent.copy(alpha = 0.25f), radius = 20f, center = Offset(ox, oy))
        drawCircle(accent, radius = 8f, center = Offset(ox, oy))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = 3f, center = Offset(ox - 2f, oy - 2f))
        for (i in 0 until 18) {
            val ex = (i * 97f + w * 0.5f) % w
            val ey = h - (((i * 53f + t * 5f * (40f + (i % 4) * 22f)) % (h + 40f)))
            drawCircle(accent.copy(alpha = 0.18f), radius = 1.5f + (i % 3), center = Offset(ex, ey))
        }
    }
}

@Composable
fun RarityChip(label: String, color: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(label.uppercase(), color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HubScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val active = Content.questById(save.activeQuest)
    val offer = Content.offerQuest(save)
    val accent = Color(0xFF35E0C8)
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF07100F), Color(0xFF122422), accent, 20)
        Column(Modifier.fillMaxSize().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("QUEST HUB", color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                Text("Coins " + save.coins, color = Color(0xFFFFE08A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(14.dp))
                Text("Login day " + save.loginCount, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(0.40f).fillMaxHeight()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        VesperScene(if (save.mythicReady) Color(0xFFB07CFF) else accent)
                        Text(
                            Content.vesperLine(save),
                            color = Color(0xFFE8F4F3),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xCC0A1418))
                                .padding(8.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonButton("MAP", Color(0xFF9FB2B6), { ctl.go(Screen.WORLDS) })
                        NeonButton("INVENTORY", Color(0xFFFFB84D), { ctl.go(Screen.INVENTORY) })
                        NeonButton("MENU", Color(0xFF9FB2B6), { ctl.go(Screen.MENU) })
                    }
                }
                Spacer(Modifier.width(12.dp))
                Panel(Modifier.weight(0.60f).fillMaxHeight()) {
                    Column(Modifier.fillMaxSize()) {
                        Text("VESPER — Emissary of the System", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Spacer(Modifier.height(4.dp))
                        val toMythic = (5 - (save.loginCount - save.mythicAt)).coerceAtLeast(0)
                        Text(
                            if (save.mythicReady) "MYTHIC trial ready — every 5 logins grants one."
                            else "Mythic trial in " + toMythic + " login" + (if (toMythic == 1) "" else "s") + " (logins are counted once a day).",
                            color = if (save.mythicReady) Color(0xFFFF5C7A) else Color(0xFF9FB2B6), fontSize = 11.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        if (active != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RarityChip(active.rarity.label, c(active.rarity.color))
                                Spacer(Modifier.width(8.dp))
                                Text("ACTIVE TRIAL", color = Color(0xFFE8F4F3), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(active.title, color = c(active.rarity.color), fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                            Text(active.desc, color = Color(0xFFCFE0E4), fontSize = 12.sp)
                            if (!active.clearTarget) {
                                Spacer(Modifier.height(4.dp))
                                val prog = save.questProgress.coerceAtMost(active.killTarget)
                                val frac = prog.toFloat() / active.killTarget
                                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF1B2A2E))) {
                                    Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(c(active.rarity.color)))
                                }
                                Spacer(Modifier.height(2.dp))
                                Text("Progress: " + prog + " / " + active.killTarget, color = Color(0xFFFFE08A), fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Reward: " + active.rewardLine, color = Color(0xFF9FB2B6), fontSize = 11.sp)
                            if (active.levelId > 0) {
                                Text("Enter: World I · Level " + active.levelId + " — " + Content.level(active.levelId).title, color = accent, fontSize = 11.sp)
                            } else {
                                Text("Any World I level counts toward this trial.", color = accent, fontSize = 11.sp)
                            }
                        } else if (offer != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RarityChip(offer.rarity.label, c(offer.rarity.color))
                                Spacer(Modifier.width(8.dp))
                                Text("NEXT TRIAL", color = Color(0xFFE8F4F3), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(offer.title, color = c(offer.rarity.color), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                            Text(offer.desc, color = Color(0xFFCFE0E4), fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Reward: " + offer.rewardLine, color = Color(0xFF9FB2B6), fontSize = 11.sp)
                            if (offer.rarity == QuestRarity.LEGENDARY && offer.relic != null) {
                                Text("Legendary trials drop relics and power-ups.", color = Color(0xFFFFB84D), fontSize = 11.sp)
                            }
                            if (offer.rarity == QuestRarity.MYTHIC) {
                                Text("Mythic trials drop the rarest relics and power-ups.", color = Color(0xFFFF5C7A), fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            NeonButton("ACCEPT TRIAL", c(offer.rarity.color), { ctl.acceptQuest(offer) }, fontSize = 16.sp)
                        } else {
                            Text("Every World I trial is complete. The next worlds are still being forged.", color = Color(0xFFCFE0E4), fontSize = 13.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Glyph("key", if (save.keys > 0) Color(0xFFFFB84D) else Color(0xFF44565B), 18.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Gate keys: " + save.keys + "/5", color = Color(0xFFFFB84D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(14.dp))
                            Text("Relics: " + save.relics.size, color = Color(0xFFB07CFF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(14.dp))
                            Text("Bonus HP +" + save.bonusHp + "  ·  DMG +" + (save.bonusDmg * 100).toInt() + "%", color = Color(0xFF57E389), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    var discardIdx by remember { mutableIntStateOf(-1) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF0A0C10), Color(0xFF171D26), Color(0xFFFFB84D), 16)
        Column(Modifier.fillMaxSize().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("INVENTORY — 10 SLOTS", color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                Text("Coins " + save.coins, color = Color(0xFFFFE08A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Master Sword route: keep all 5 world swords un-upgraded for the normal blade, or max all 5 before the reward for the enchanted one. Throw any old sword away and the route is lost.",
                color = Color(0xFF8FA3A8), fontSize = 10.sp, maxLines = 2
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(0.56f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0 until 5) {
                        val inst = save.swords.getOrNull(i)
                        if (inst != null) {
                            val sw = Content.sword(inst.id)
                            val isActive = i == save.activeSword
                            SwordCard(
                                sw = sw, tier = inst.tier, coins = save.coins, isActive = isActive,
                                canDiscard = save.swords.size > 1 && !isActive,
                                onEquip = {
                                    save.activeSword = i
                                    ctl.touch()
                                },
                                onUpgrade = {
                                    val cost = Content.upgradeCost(sw, inst.tier)
                                    if (inst.tier < Content.MAX_TIER && save.coins >= cost) {
                                        save.coins -= cost
                                        inst.tier += 1
                                        ctl.touch()
                                    }
                                },
                                onDiscard = { discardIdx = i }
                            )
                        } else {
                            EmptySlot("World " + Content.world(i).roman + " sword — " + Content.world(i).name, "Opens in a later phase")
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(0.44f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0 until 5) {
                        val rel = save.relics.getOrNull(i)
                        if (rel != null) {
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xDD140F1E))
                                    .border(1.2.dp, Color(0xFFB07CFF), RoundedCornerShape(12.dp)).padding(10.dp)
                            ) {
                                Column {
                                    Text(rel, color = Color(0xFFD1B3FF), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                                    Text("Relic from a legendary or mythic trial", color = Color(0xFF8FA3A8), fontSize = 10.sp)
                                }
                            }
                        } else {
                            EmptySlot("Relic slot " + (i + 1), "Legendary and mythic trials drop relics")
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonButton("BACK", Color(0xFF9FB2B6), { ctl.go(Screen.WORLDS) })
                NeonButton("HUB", Color(0xFFB07CFF), { ctl.go(Screen.HUB) })
                NeonButton("MENU", Color(0xFF9FB2B6), { ctl.go(Screen.MENU) })
                val eq = save.swords.getOrNull(save.activeSword)
                Text(
                    if (eq != null) "Equipped: " + Content.sword(eq.id).name + " (tier " + eq.tier + "/3)" else "No sword equipped",
                    color = Color(0xFFFFE08A), fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
        if (discardIdx >= 0 && discardIdx < save.swords.size) {
            val sw = Content.sword(save.swords[discardIdx].id)
            val isrc = remember { MutableInteractionSource() }
            Box(
                Modifier.fillMaxSize().background(Color(0xD2030709)).clickable(interactionSource = isrc, indication = null) { discardIdx = -1 },
                contentAlignment = Alignment.Center
            ) {
                Panel(Modifier.width(320.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("THROW AWAY " + sw.name.uppercase() + "?", color = Color(0xFFFF5C7A), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text("This forfeits the Master Sword route for good.", color = Color(0xFFCFE0E4), fontSize = 12.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeonButton("KEEP IT", Color(0xFF35E0C8), { discardIdx = -1 })
                            NeonButton("THROW AWAY", Color(0xFFFF5C7A), {
                                if (discardIdx in save.swords.indices && discardIdx != save.activeSword) {
                                    save.swords.removeAt(discardIdx)
                                    if (save.activeSword > discardIdx) save.activeSword -= 1
                                    save.activeSword = save.activeSword.coerceIn(0, maxOf(0, save.swords.size - 1))
                                    save.discardedOld = true
                                    ctl.touch()
                                }
                                discardIdx = -1
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SwordCard(
    sw: SwordSpec,
    tier: Int,
    coins: Int,
    isActive: Boolean,
    canDiscard: Boolean,
    onEquip: () -> Unit,
    onUpgrade: () -> Unit,
    onDiscard: () -> Unit
) {
    val col = c(sw.color)
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (isActive) Color(0xE60F2126) else Color(0xCC0C1418))
            .border(if (isActive) 2.dp else 1.dp, if (isActive) col else Color(0x44506A70), RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(46.dp)) {
                val w = size.width
                drawCircle(col.copy(alpha = 0.18f), w * 0.46f, Offset(w * 0.5f, w * 0.5f))
                drawLine(Color(0xFFDDE6EA), Offset(w * 0.24f, w * 0.78f), Offset(w * 0.76f, w * 0.22f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
                drawLine(col, Offset(w * 0.3f, w * 0.56f), Offset(w * 0.48f, w * 0.7f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(col, Offset(w * 0.2f, w * 0.86f), Offset(w * 0.3f, w * 0.74f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(sw.name, color = col, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    if (isActive) {
                        Spacer(Modifier.width(6.dp))
                        Text("EQUIPPED", color = Color(0xFF57E389), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(sw.desc, color = Color(0xFF8FA3A8), fontSize = 9.sp, maxLines = 1)
                Spacer(Modifier.height(2.dp))
                val dmg = Content.swordDamage(sw, tier)
                val stars = "+".repeat(tier) + "-".repeat(Content.MAX_TIER - tier)
                Text("Tier " + tier + "/3  " + stars + "   DMG " + dmg.toInt() + (if (tier >= Content.MAX_TIER) "  MAXED" else ""), color = if (tier >= Content.MAX_TIER) Color(0xFFFFE08A) else Color(0xFFCFE0E4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (tier < Content.MAX_TIER) {
                    val cost = Content.upgradeCost(sw, tier)
                    NeonButton("UPGRADE " + cost, if (coins >= cost) Color(0xFFFFB84D) else Color(0xFF4A5A5E), onUpgrade, enabled = coins >= cost, fontSize = 11.sp)
                } else {
                    Text("MAX TIER", color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!isActive) NeonButton("EQUIP", Color(0xFF35E0C8), onEquip, fontSize = 10.sp)
                    if (canDiscard) NeonButton("THROW AWAY", Color(0xFFFF5C7A), onDiscard, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun EmptySlot(title: String, sub: String) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0x660A1013))
            .border(1.dp, Color(0x33405A60), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(title, color = Color(0xFF7E9296), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Color(0xFF56686C), fontSize = 10.sp)
        }
    }
}
