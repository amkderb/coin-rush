package com.ace.coinrush

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun InventoryScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    var discardIdx by remember { mutableIntStateOf(-1) }
    val route = Content.masterRoute(save)
    val routeColor = when (route) {
        Content.MasterRoute.LOST -> Color(0xFFFF7A8A)
        Content.MasterRoute.NORMAL -> Color(0xFF57E389)
        Content.MasterRoute.ENCHANTED -> Color(0xFFFFE08A)
        else -> Color(0xFF8FA3A8)
    }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF0A0C10), Color(0xFF171D26), Color(0xFFFFB84D), 16)
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("INVENTORY"), color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xCC1A1608))
                        .border(1.dp, Color(0x88FFB84D), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(tr("Coins ") + save.coins, color = Color(0xFFFFE08A), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("5 SWORD SLOTS  ·  8 RELIC SLOTS"), color = Color(0xFF7E9296), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.weight(1f))
                Text(tr(Content.masterRouteLine(save)), color = routeColor, fontSize = 10.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.weight(1f).fillMaxWidth()) {
                val ch = Content.char(save.character)
                val eqSw = equippedSwordOf(save)
                Column(Modifier.weight(0.30f).fillMaxHeight()) {
                    HeroPreviewCard(save, ch, eqSw)
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    Modifier.weight(0.39f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    for (i in 0 until 5) {
                        val inst = save.swords.getOrNull(i)
                        if (inst != null) {
                            InvSwordCard(ctl, inst.id, i, i == save.activeSword && save.activeSword >= 0, save.swords.size > 1 && i != save.activeSword) {
                                discardIdx = i
                            }
                        } else {
                            EmptyInvSlot(
                                tr("World ") + Content.world(i).roman + tr(" sword - ") + tr(Content.world(i).name),
                                tr("Beat that world's boss to claim it")
                            )
                        }
                    }
                    if (save.masterSword) {
                        InvSwordCard(ctl, "master", -1, save.activeSword < 0, false) {}
                    } else {
                        EmptyInvSlot(tr("Master Sword"), if (route == Content.MasterRoute.LOST) tr("Forfeited - a blade was thrown away") else tr("Clear the final gate with every blade kept"))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    Modifier.weight(0.31f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    val total = Relics.list.size
                    for (i in 0 until total) {
                        val rel = save.relics.getOrNull(i)
                        if (rel != null) {
                            RelicSlotCard(ctl, rel, save.equippedRelic == rel, i)
                        } else {
                            EmptyInvSlot(tr("Relic slot ") + (i + 1), tr("Bosses, secret trials and legendary quests drop relics"))
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                NeonButton(tr("BACK"), Color(0xFF9FB2B6), { ctl.go(Screen.WORLDS) }, fontSize = 11.sp)
                NeonButton(tr("HUB"), Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, fontSize = 11.sp)
                NeonButton(tr("MENU"), Color(0xFF9FB2B6), { ctl.go(Screen.MENU) }, fontSize = 11.sp)
                NeonButton(tr("SHOP"), Color(0xFFFFB84D), { ctl.go(Screen.SHOP) }, fontSize = 11.sp)
                if (Swords.masterReady(save)) {
                    NeonButton(tr("MERGE THE FIVE"), Color(0xFFFFE08A), {
                        if (ctl.mergeMasterSword()) {
                            Sound.play("merge")
                            ctl.notifyToast(tr("MASTER SWORD FORGED"))
                            ctl.touch()
                        }
                    }, fontSize = 11.sp)
                }
                Spacer(Modifier.weight(1f))
                val eqRel = Relics.bySaveName(save.equippedRelic)
                Text(
                    if (eqRel != null) tr("Relic: ") + tr(eqRel.name) + " - " + tr(eqRel.desc) else tr("No relic equipped"),
                    color = if (eqRel != null) c(eqRel.color) else Color(0xFF7E9296), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, modifier = Modifier.weight(1f)
                )
            }
        }
        if (discardIdx in save.swords.indices) {
            DiscardConfirm(ctl, discardIdx) { discardIdx = -1 }
        }
    }
}

private fun equippedSwordOf(save: SaveData): SwordSpec {
    if (save.activeSword < 0 && save.masterSword) return Content.sword("master")
    val inst = save.swords.getOrNull(save.activeSword) ?: save.swords.firstOrNull()
    return Content.sword(inst?.id ?: "ashen")
}

@Composable
fun HeroPreviewCard(save: SaveData, ch: CharSpec, sw: SwordSpec) {
    val eqRel = Relics.bySaveName(save.equippedRelic)
    val swDmg = if (sw.id == "master") {
        (if (save.masterEnchanted) 52f else 34f) * Swords.edgeMul(save, "master")
    } else {
        sw.base * Swords.edgeMul(save, sw.id) * if (save.masterSword && save.masterEnchanted) 1.1f else 1f
    }
    val hpShown = ((ch.hp + save.bonusHp).toFloat() * (if (eqRel?.id == "forest") 1.25f else 1f)).toInt()
    val trans = rememberPulse()
    Box(
        Modifier.fillMaxWidth().fillMaxHeight().clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xEE10222A), Color(0xEE0A1318))))
            .border(1.4.dp, c(ch.c1).copy(alpha = 0.55f + 0.25f * trans), RoundedCornerShape(16.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp)
        ) {
            Text(tr("HERO"), color = c(ch.c1), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            HeroEmblem(ch, 86.dp)
            Text(tr(ch.name), color = Color(0xFFF2FBFA), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center, maxLines = 1)
            Text(tr(ch.role), color = Color(0xFF9FB2B6), fontSize = 10.sp, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(tr(ch.passive), color = Color(0xFF57E389), fontSize = 9.sp, textAlign = TextAlign.Center, lineHeight = 11.sp, maxLines = 2)
            Spacer(Modifier.height(6.dp))
            Text(tr("EQUIPPED BLADE"), color = Color(0xFF7E9296), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xB30A1418))
                    .border(1.dp, c(sw.color).copy(alpha = 0.7f), RoundedCornerShape(12.dp)).padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SwordArt(sw.id, c(sw.color), Modifier.size(44.dp))
                    Spacer(Modifier.width(6.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(sw.name), color = c(sw.color), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1)
                        Text(tr("Hit ") + fmt1(swDmg), color = Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(tr("HP ") + "\u2066" + hpShown + "\u2069" + tr("  DMG x") + "\u2066" + fmt1(ch.dmg * (1f + save.bonusDmg) * (if (eqRel?.id == "ember") 1.2f else 1f)) + "\u2069", color = Color(0xFF9FB2B6), fontSize = 9.sp, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(tr("BLADE TRACKS"), color = Color(0xFF7E9296), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            for (tid in Swords.tracksOf(sw.id)) {
                SwordTrackRow(trackLabel(tid), Swords.tierOf(save, sw.id, tid), Swords.track(tid)?.color ?: 0xFF8FA3A8)
            }
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xCC0A1418))
                    .border(1.dp, if (eqRel != null) c(eqRel.color).copy(alpha = 0.7f) else Color(0x33405A60), RoundedCornerShape(12.dp)).padding(8.dp)
            ) {
                Column {
                    Text(tr("EQUIPPED RELIC"), color = Color(0xFF7E9296), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    if (eqRel != null) {
                        Text(tr(eqRel.name), color = c(eqRel.color), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1)
                        Text(tr(eqRel.desc), color = Color(0xFFCFE0E4), fontSize = 9.sp, lineHeight = 11.sp)
                    } else {
                        Text(tr("None - equip one from the relic slots"), color = Color(0xFF8FA3A8), fontSize = 9.sp, lineHeight = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberPulse(): Float {
    val tr = rememberInfiniteTransition(label = "pulse")
    val x by tr.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
        label = "p"
    )
    return x
}

@Composable
fun TierStars(label: String, tier: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = Color(0xFF9FB2B6), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.width(26.dp))
        Canvas(Modifier.width(54.dp).height(10.dp)) {
            val step = size.width / 5f
            var i = 0
            while (i < 5) {
                val cx = step * i + step * 0.5f
                if (i < tier) drawStar(cx, size.height * 0.5f, size.height * 0.46f, color)
                else drawStar(cx, size.height * 0.5f, size.height * 0.42f, Color(0xFF3A474C))
                i++
            }
        }
        Spacer(Modifier.width(4.dp))
        Text(tier.toString() + "/5", color = if (tier >= 5) Color(0xFFFFE08A) else Color(0xFF8FA3A8), fontSize = 8.sp, maxLines = 1)
    }
}

fun trackLabel(id: String): String = tr(when (id) {
    "edge" -> "DMG"
    "draw" -> "SPD"
    "reach" -> "RNG"
    "crit" -> "CRIT"
    "leech" -> "LIFE"
    else -> "KNOCK"
})

@Composable
fun SwordTrackRow(label: String, tier: Int, color: Long) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
        Text(label, color = Color(0xFF9FB2B6), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.width(38.dp))
        Canvas(Modifier.weight(1f).height(8.dp)) {
            val step = size.width / 5f
            var i = 0
            while (i < 5) {
                drawRect(if (i < tier) c(color) else Color(0xFF223034), Offset(i * step + 1f, 1f), Size(step - 2f, size.height - 2f))
                i++
            }
        }
        Spacer(Modifier.width(3.dp))
        Text(tier.toString() + "/5", color = if (tier >= 5) Color(0xFFFFE08A) else Color(0xFF8FA3A8), fontSize = 8.sp, maxLines = 1)
    }
}

@Composable
fun InvSwordCard(ctl: AppController, id: String, index: Int, active: Boolean, canDiscard: Boolean, onDiscard: () -> Unit) {
    val save = ctl.save
    val sw = Content.sword(id)
    val col = c(sw.color)
    val dmg = if (id == "master") {
        (if (save.masterEnchanted) 52f else 34f) * Swords.edgeMul(save, "master")
    } else {
        sw.base * Swords.edgeMul(save, id) * if (save.masterSword && save.masterEnchanted) 1.1f else 1f
    }
    val pulse = rememberPulse()
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) Color(0xEE0F2126) else Color(0xDD0C1418))
            .border(if (active) 2.dp else 1.dp, if (active) col.copy(alpha = 0.7f + 0.3f * pulse) else Color(0x44506A70), RoundedCornerShape(14.dp))
            .padding(8.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SwordArt(id, col, Modifier.size(40.dp))
                Spacer(Modifier.width(7.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr(sw.name), color = col, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                        if (active) {
                            Spacer(Modifier.width(5.dp))
                            Box(
                                Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0x2E57E389)).padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(tr("EQUIPPED"), color = Color(0xFF57E389), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                    Text(tr(sw.desc), color = Color(0xFF8FA3A8), fontSize = 9.sp, lineHeight = 11.sp)
                    Text(tr("Hit ") + fmt1(dmg) + "  -  " + tr(Swords.elemOf(id).label), color = Color(0xFFCFE0E4), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(3.dp))
            for (tid in Swords.tracksOf(id)) {
                SwordTrackRow(trackLabel(tid), Swords.tierOf(save, id, tid), Swords.track(tid)?.color ?: 0xFF8FA3A8)
            }
            if (!active || canDiscard) {
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    if (!active) {
                        NeonButton(tr("EQUIP"), Color(0xFF35E0C8), {
                            ctl.save.activeSword = index
                            ctl.touch()
                        }, fontSize = 9.sp, modifier = Modifier.weight(1f))
                    }
                    if (canDiscard) {
                        NeonButton(tr("THROW AWAY"), Color(0xFFFF5C7A), onDiscard, fontSize = 8.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun RelicSlotCard(ctl: AppController, name: String, equipped: Boolean, slot: Int) {
    val save = ctl.save
    val rel = Relics.bySaveName(name)
    if (rel == null) {
        EmptyInvSlot(tr("Relic slot ") + (slot + 1), tr("Bosses, secret trials and legendary quests drop relics"))
        return
    }
    val col = c(rel.color)
    val pulse = rememberPulse()
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (equipped) Color(0xEE161024) else Color(0xDD0C1418))
            .border(if (equipped) 2.dp else 1.dp, if (equipped) col.copy(alpha = 0.7f + 0.3f * pulse) else Color(0x44506A70), RoundedCornerShape(14.dp))
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RelicArt(rel.id, col, Modifier.size(36.dp))
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(rel.name), color = col, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                    if (equipped) {
                        Spacer(Modifier.width(4.dp))
                        Box(
                            Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0x2E57E389)).padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(tr("EQUIPPED"), color = Color(0xFF57E389), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
                Text(tr(rel.effect), color = Color(0xFFFFE08A), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(tr(rel.desc), color = Color(0xFFCFE0E4), fontSize = 9.sp, lineHeight = 11.sp)
            }
            if (!equipped) {
                Spacer(Modifier.width(4.dp))
                NeonButton(tr("EQUIP"), Color(0xFFB07CFF), {
                    ctl.save.equippedRelic = rel.name
                    ctl.touch()
                }, fontSize = 8.sp)
            }
        }
    }
}

@Composable
fun EmptyInvSlot(title: String, sub: String) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0x660A1013))
            .border(1.dp, Color(0x33405A60), RoundedCornerShape(14.dp))
            .padding(9.dp)
    ) {
        Column {
            Text(title, color = Color(0xFF7E9296), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(sub, color = Color(0xFF56686C), fontSize = 9.sp, maxLines = 2)
        }
    }
}

@Composable
fun DiscardConfirm(ctl: AppController, idx: Int, onClose: () -> Unit) {
    val save = ctl.save
    val sw = Content.sword(save.swords.getOrNull(idx)?.id ?: "ashen")
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color(0xD2030709)).clickable(interactionSource = isrc, indication = null) { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Panel(Modifier.width(320.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("THROW AWAY ") + tr(sw.name).uppercase() + "?", color = Color(0xFFFF5C7A), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(tr("This forfeits the Master Sword route for good."), color = Color(0xFFCFE0E4), fontSize = 12.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeonButton(tr("KEEP IT"), Color(0xFF35E0C8), onClose)
                    NeonButton(tr("THROW AWAY"), Color(0xFFFF5C7A), {
                        if (idx in save.swords.indices && idx != save.activeSword) {
                            save.swords.removeAt(idx)
                            if (save.activeSword > idx) save.activeSword -= 1
                            if (save.activeSword >= save.swords.size) save.activeSword = save.swords.size - 1
                            save.discardedOld = true
                            ctl.touch()
                        }
                        onClose()
                    })
                }
            }
        }
    }
}

@Composable
fun SwordArt(id: String, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawSwordEmblem(id, color, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.48f)
    }
}

@Composable
fun RelicArt(id: String, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRelicEmblem(id, color, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.46f)
    }
}

private fun DrawScope.drawSwordEmblem(id: String, col: Color, cx: Float, cy: Float, r: Float) {
    drawCircle(col.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
    drawCircle(col.copy(alpha = 0.35f), radius = r, center = Offset(cx, cy), style = Stroke(1.6f))
    withTransform({
        translate(cx, cy)
        rotate(-38f, pivot = Offset.Zero)
        scale(r / 60f, r / 60f, pivot = Offset.Zero)
    }) {
        val blade = Path()
        when (id) {
            "ashen" -> {
                blade.moveTo(-4f, 16f); blade.lineTo(-8f, -8f); blade.lineTo(-5f, -42f); blade.lineTo(0f, -52f)
                blade.lineTo(5f, -42f); blade.lineTo(8f, -8f); blade.lineTo(4f, 16f); blade.close()
            }
            "forest" -> {
                blade.moveTo(-4f, 16f); blade.quadraticTo(-18f, -12f, -5f, -36f); blade.lineTo(0f, -52f)
                blade.quadraticTo(17f, -18f, 4f, 16f); blade.close()
            }
            "flame" -> {
                blade.moveTo(-5f, 16f); blade.quadraticTo(-13f, 0f, -3f, -12f); blade.quadraticTo(-12f, -28f, -2f, -40f)
                blade.lineTo(0f, -54f); blade.quadraticTo(12f, -32f, 4f, -18f); blade.quadraticTo(12f, -2f, 5f, 16f); blade.close()
            }
            "frost" -> {
                blade.moveTo(-5f, 16f); blade.lineTo(-10f, -8f); blade.lineTo(-4f, -30f); blade.lineTo(0f, -54f)
                blade.lineTo(6f, -28f); blade.lineTo(11f, -6f); blade.lineTo(5f, 16f); blade.close()
            }
            "shadow" -> {
                blade.moveTo(-6f, 16f); blade.lineTo(-13f, -10f); blade.lineTo(-9f, -40f); blade.lineTo(4f, -52f)
                blade.lineTo(15f, -34f); blade.lineTo(9f, -8f); blade.lineTo(6f, 16f); blade.close()
            }
            else -> {
                blade.moveTo(-5f, 16f); blade.lineTo(-10f, -8f); blade.lineTo(-6f, -42f); blade.lineTo(0f, -56f)
                blade.lineTo(6f, -42f); blade.lineTo(10f, -8f); blade.lineTo(5f, 16f); blade.close()
            }
        }
        drawPath(blade, col)
        drawPath(blade, Color.White.copy(alpha = 0.55f), style = Stroke(1.6f))
        drawLine(Color.White.copy(alpha = 0.8f), Offset(0f, 8f), Offset(0f, -42f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawRoundRect(Color(0xFF1B2A2E), topLeft = Offset(-3f, 16f), size = Size(6f, 20f), cornerRadius = CornerRadius(2f, 2f))
        if (id == "shadow") {
            drawArc(col, 180f, 180f, false, topLeft = Offset(-17f, 8f), size = Size(34f, 26f), style = Stroke(4f, cap = StrokeCap.Round))
        } else if (id == "master") {
            drawLine(col, Offset(-18f, 16f), Offset(0f, 8f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawLine(col, Offset(18f, 16f), Offset(0f, 8f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFE08A), radius = 4f, center = Offset(0f, 8f))
        } else {
            drawRoundRect(col, topLeft = Offset(-14f, 12f), size = Size(28f, 5f), cornerRadius = CornerRadius(2.5f, 2.5f))
        }
        if (id == "forest") {
            drawCircle(col.copy(alpha = 0.65f), radius = 2.6f, center = Offset(0f, -22f))
        }
        if (id == "flame") {
            drawCircle(Color(0xFFFFC46A), radius = 2.2f, center = Offset(0f, -30f))
        }
        if (id == "frost") {
            drawLine(Color.White.copy(alpha = 0.7f), Offset(-3f, -10f), Offset(3f, -30f), strokeWidth = 1.2f)
        }
    }
}

fun DrawScope.drawRelicEmblem(id: String, col: Color, cx: Float, cy: Float, r: Float) {
    drawCircle(col.copy(alpha = 0.15f), radius = r, center = Offset(cx, cy))
    drawCircle(col.copy(alpha = 0.35f), radius = r, center = Offset(cx, cy), style = Stroke(1.6f))
    val rr = r * 0.62f
    when (id) {
        "colossus" -> {
            val p = Path()
            var i = 0
            while (i < 6) {
                val a = i * 1.047f - 1.57f
                val px = cx + kotlin.math.cos(a) * rr
                val py = cy + kotlin.math.sin(a) * rr
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
                i++
            }
            p.close()
            drawPath(p, col.copy(alpha = 0.45f))
            drawPath(p, col, style = Stroke(2f))
            drawCircle(col, radius = rr * 0.32f, center = Offset(cx, cy))
        }
        "forest" -> {
            val p = Path()
            p.moveTo(cx, cy + rr)
            p.quadraticTo(cx - rr * 1.2f, cy - rr * 0.1f, cx, cy - rr)
            p.quadraticTo(cx + rr * 1.2f, cy - rr * 0.1f, cx, cy + rr)
            p.close()
            drawPath(p, col.copy(alpha = 0.5f))
            drawPath(p, col, style = Stroke(2f))
            drawLine(Color.White.copy(alpha = 0.75f), Offset(cx, cy + rr * 0.7f), Offset(cx, cy - rr * 0.7f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        }
        "ember" -> {
            val p = Path()
            p.moveTo(cx, cy - rr)
            p.quadraticTo(cx + rr * 0.9f, cy - rr * 0.1f, cx + rr * 0.35f, cy + rr * 0.6f)
            p.quadraticTo(cx, cy + rr, cx - rr * 0.35f, cy + rr * 0.6f)
            p.quadraticTo(cx - rr * 0.9f, cy - rr * 0.1f, cx, cy - rr)
            p.close()
            drawPath(p, col.copy(alpha = 0.55f))
            drawPath(p, col, style = Stroke(2f))
            drawCircle(Color(0xFFFFF1C4), radius = rr * 0.28f, center = Offset(cx, cy + rr * 0.15f))
        }
        "frost" -> {
            val p = Path()
            p.moveTo(cx - rr * 0.9f, cy + rr * 0.4f)
            p.lineTo(cx - rr * 0.6f, cy - rr * 0.2f)
            p.lineTo(cx - rr * 0.2f, cy - rr * 0.7f)
            p.lineTo(cx, cy - rr)
            p.lineTo(cx + rr * 0.2f, cy - rr * 0.7f)
            p.lineTo(cx + rr * 0.6f, cy - rr * 0.2f)
            p.lineTo(cx + rr * 0.9f, cy + rr * 0.4f)
            p.close()
            drawPath(p, col.copy(alpha = 0.45f))
            drawPath(p, col, style = Stroke(2f))
            drawLine(Color.White.copy(alpha = 0.7f), Offset(cx - rr * 0.5f, cy + rr * 0.3f), Offset(cx + rr * 0.5f, cy + rr * 0.3f), strokeWidth = 1.6f)
        }
        "shadow" -> {
            val p = Path()
            p.moveTo(cx, cy - rr)
            p.lineTo(cx + rr * 0.85f, cy)
            p.lineTo(cx, cy + rr)
            p.lineTo(cx - rr * 0.85f, cy)
            p.close()
            drawPath(p, Color(0xCC0A0614))
            drawPath(p, col, style = Stroke(2.2f))
            drawCircle(col, radius = rr * 0.26f, center = Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = rr * 0.10f, center = Offset(cx - rr * 0.06f, cy - rr * 0.06f))
        }
        "system" -> {
            drawCircle(col.copy(alpha = 0.35f), radius = rr, center = Offset(cx, cy), style = Stroke(3f))
            drawCircle(col, radius = rr * 0.45f, center = Offset(cx, cy), style = Stroke(2.4f))
            drawCircle(col, radius = rr * 0.18f, center = Offset(cx, cy))
            var i = 0
            while (i < 4) {
                val a = i * 1.571f + 0.6f
                drawCircle(Color.White.copy(alpha = 0.7f), radius = 1.6f, center = Offset(cx + kotlin.math.cos(a) * rr * 0.72f, cy + kotlin.math.sin(a) * rr * 0.72f))
                i++
            }
        }
        "gale" -> {
            val p = Path()
            p.moveTo(cx - rr * 0.5f, cy + rr)
            p.quadraticTo(cx - rr * 0.1f, cy + rr * 0.1f, cx + rr * 0.7f, cy - rr)
            p.quadraticTo(cx + rr * 0.2f, cy + rr * 0.2f, cx - rr * 0.5f, cy + rr)
            p.close()
            drawPath(p, col.copy(alpha = 0.55f))
            drawPath(p, col, style = Stroke(1.8f))
            drawLine(Color.White.copy(alpha = 0.75f), Offset(cx - rr * 0.3f, cy + rr * 0.6f), Offset(cx + rr * 0.45f, cy - rr * 0.65f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        }
        else -> {
            val p = Path()
            p.moveTo(cx - rr * 0.55f, cy - rr * 0.8f)
            p.lineTo(cx + rr * 0.55f, cy - rr * 0.8f)
            p.quadraticTo(cx + rr * 0.25f, cy + rr * 0.3f, cx, cy + rr)
            p.quadraticTo(cx - rr * 0.25f, cy + rr * 0.3f, cx - rr * 0.55f, cy - rr * 0.8f)
            p.close()
            drawPath(p, col.copy(alpha = 0.55f))
            drawPath(p, col, style = Stroke(2f))
            drawCircle(Color(0xFFFFF1F3), radius = rr * 0.14f, center = Offset(cx - rr * 0.12f, cy - rr * 0.35f))
        }
    }
}
