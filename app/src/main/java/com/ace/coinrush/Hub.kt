package com.ace.coinrush

import androidx.compose.animation.core.Animatable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VesperScene(accent: Color, gone: Boolean = false) {
    val trans = rememberInfiniteTransition(label = "vesper")
    val t by trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val tt = t * 6.283f
        val base = if (gone) Color(0xFFFF5C7A) else accent
        drawRect(Brush.verticalGradient(listOf(Color(0xFF06100F), Color(0xFF0E211F)), startY = 0f, endY = h))
        drawRoundRect(base.copy(alpha = 0.45f), topLeft = Offset(cx - w * 0.30f, h * 0.06f), size = Size(w * 0.60f, h * 0.94f), cornerRadius = CornerRadius(w * 0.30f, w * 0.30f), style = Stroke(3f))
        drawRect(base.copy(alpha = 0.10f), topLeft = Offset(cx - w * 0.22f, h * 0.14f), size = Size(w * 0.44f, h * 0.86f))
        var pi = 0
        while (pi < 2) {
            val px = if (pi == 0) w * 0.10f else w * 0.90f
            drawRect(Color(0x880A1518), topLeft = Offset(px - 12f, h * 0.08f), size = Size(24f, h * 0.9f))
            drawRect(base.copy(alpha = 0.35f), topLeft = Offset(px - 12f, h * 0.08f), size = Size(24f, h * 0.9f), style = Stroke(1.6f))
            pi++
        }
        var ri = 0
        while (ri < 3) {
            val rr = w * (0.16f + ri * 0.06f)
            val rot = tt * (10f + ri * 8f) * (if (gone) -1f else 1f)
            withTransform({ rotate(rot, pivot = Offset(cx, h * 0.5f)) }) {
                drawArc(
                    base.copy(alpha = 0.28f + ri * 0.08f), 10f + ri * 30f, 110f, false,
                    topLeft = Offset(cx - rr, h * 0.5f - rr), size = Size(rr * 2f, rr * 2f),
                    style = Stroke(2f + ri, cap = StrokeCap.Round)
                )
                drawArc(
                    base.copy(alpha = 0.16f), 190f + ri * 20f, 60f, false,
                    topLeft = Offset(cx - rr * 0.86f, h * 0.5f - rr * 0.86f), size = Size(rr * 1.72f, rr * 1.72f),
                    style = Stroke(1.6f, cap = StrokeCap.Round)
                )
            }
            ri++
        }
        drawOval(base.copy(alpha = 0.14f), topLeft = Offset(cx - w * 0.24f, h * 0.84f), size = Size(w * 0.48f, h * 0.1f))
        var wi = 0
        while (wi < 9) {
            val wx = cx + sin(tt + wi * 1.3f) * w * 0.26f
            val wy = h * 0.92f - ((t + wi * 0.11f) % 1f) * h * 0.62f
            val wa = (1f - ((t + wi * 0.11f) % 1f)) * 0.5f
            drawCircle(base.copy(alpha = wa), radius = 2f + (wi % 3) * 1.3f, center = Offset(wx, wy))
            wi++
        }
        val bob = sin(tt * 2f) * h * 0.018f
        val vy = h * 0.48f + bob
        val sway = sin(tt) * w * 0.012f
        drawCircle(base.copy(alpha = if (gone) 0.10f else 0.16f), radius = w * 0.30f, center = Offset(cx, vy + h * 0.04f))
        drawOval(base.copy(alpha = 0.22f), topLeft = Offset(cx - w * 0.13f, vy + h * 0.26f), size = Size(w * 0.26f, h * 0.05f))
        val cloak = Path()
        cloak.moveTo(cx - w * 0.18f + sway, vy + h * 0.34f)
        cloak.quadraticTo(cx - w * 0.21f + sway * 2f, vy - h * 0.10f, cx, vy - h * 0.25f)
        cloak.quadraticTo(cx + w * 0.21f + sway * 2f, vy - h * 0.10f, cx + w * 0.18f + sway, vy + h * 0.34f)
        var j = 0
        while (j < 5) {
            val tx = cx + w * 0.18f + sway - j * w * 0.072f
            cloak.quadraticTo(tx - w * 0.034f, vy + h * 0.38f + sin(tt * 3f + j) * h * 0.03f, tx - w * 0.068f, vy + h * 0.34f)
            j++
        }
        cloak.close()
        drawPath(cloak, Color(0xFF0A1318))
        drawPath(cloak, base.copy(alpha = 0.85f), style = Stroke(2.6f))
        val inner = Path()
        inner.moveTo(cx - w * 0.09f + sway, vy + h * 0.28f)
        inner.quadraticTo(cx - w * 0.10f + sway, vy - h * 0.04f, cx, vy - h * 0.16f)
        inner.quadraticTo(cx + w * 0.10f + sway, vy - h * 0.04f, cx + w * 0.09f + sway, vy + h * 0.28f)
        inner.close()
        drawPath(inner, Brush.verticalGradient(listOf(base.copy(alpha = 0.45f), Color(0xFF10242A)), startY = vy - h * 0.16f, endY = vy + h * 0.28f))
        drawPath(inner, base.copy(alpha = 0.6f), style = Stroke(1.6f))
        val pulse = 0.5f + 0.5f * sin(tt * 3f)
        drawCircle(base.copy(alpha = 0.30f + 0.25f * pulse), radius = w * 0.055f, center = Offset(cx, vy + h * 0.05f))
        drawCircle(base.copy(alpha = 0.9f), radius = w * 0.026f, center = Offset(cx, vy + h * 0.05f), style = Stroke(2f))
        drawCircle(Color(0xFFFFF3D0).copy(alpha = 0.8f), radius = w * 0.009f, center = Offset(cx, vy + h * 0.05f))
        val headY = vy - h * 0.13f
        drawCircle(Color(0xFF05090B), radius = w * 0.082f, center = Offset(cx, headY))
        drawRoundRect(base.copy(alpha = 0.8f), topLeft = Offset(cx - w * 0.055f, headY - h * 0.105f), size = Size(w * 0.11f, h * 0.022f), cornerRadius = CornerRadius(3f, 3f))
        val eyeY = headY - h * 0.018f
        drawCircle(base.copy(alpha = 0.30f + 0.2f * pulse), radius = w * 0.018f, center = Offset(cx - w * 0.032f, eyeY))
        drawCircle(base.copy(alpha = 0.30f + 0.2f * pulse), radius = w * 0.018f, center = Offset(cx + w * 0.032f, eyeY))
        drawRoundRect(base, topLeft = Offset(cx - w * 0.047f, eyeY - 2f), size = Size(w * 0.032f, h * 0.012f), cornerRadius = CornerRadius(2f, 2f))
        drawRoundRect(base, topLeft = Offset(cx + w * 0.015f, eyeY - 2f), size = Size(w * 0.032f, h * 0.012f), cornerRadius = CornerRadius(2f, 2f))
        drawCircle(Color(0xFFFFF3D0).copy(alpha = 0.7f), radius = 1.6f, center = Offset(cx - w * 0.033f, eyeY))
        drawCircle(Color(0xFFFFF3D0).copy(alpha = 0.7f), radius = 1.6f, center = Offset(cx + w * 0.029f, eyeY))
        drawCircle(base.copy(alpha = 0.85f), radius = w * 0.010f, center = Offset(cx, headY - h * 0.062f), style = Stroke(1.8f))
        drawVesperSprite(cx, vy + h * 0.38f, h * 0.68f)
        var hi = -1
        while (hi <= 1) {
            val hx = cx + hi * w * 0.21f + sway
            val hy = vy + h * 0.02f + sin(tt * 2f + hi) * h * 0.025f
            drawCircle(base.copy(alpha = 0.22f), radius = w * 0.035f, center = Offset(hx, hy))
            drawCircle(base, radius = w * 0.014f, center = Offset(hx, hy))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.006f, center = Offset(hx - 2f, hy - 2f))
            hi += 2
        }
        var si = 0
        while (si < 5) {
            val a = tt * 0.7f + si * 1.257f
            val d = w * 0.25f
            val px = cx + cos(a) * d
            val py = vy + sin(a) * d * 0.34f
            drawCircle(base.copy(alpha = 0.6f), radius = 3f + (si % 2) * 1.6f, center = Offset(px, py))
            si++
        }
        if (gone) {
            drawRect(Brush.verticalGradient(listOf(Color(0x55330008), Color(0xAA1A0308)), startY = 0f, endY = h), topLeft = Offset.Zero, size = Size(w, h))
            drawPath(cloak, Color(0x66000000))
            drawPath(cloak, Color(0xFFFF4D5E).copy(alpha = 0.5f), style = Stroke(2.6f))
            val crack = Path()
            crack.moveTo(cx - w * 0.20f, h * 0.22f)
            crack.lineTo(cx - w * 0.05f, h * 0.40f)
            crack.lineTo(cx - w * 0.11f, h * 0.50f)
            crack.lineTo(cx + w * 0.06f, h * 0.66f)
            crack.lineTo(cx + w * 0.01f, h * 0.78f)
            crack.lineTo(cx + w * 0.20f, h * 0.94f)
            drawPath(crack, Color(0xFFFF4D5E).copy(alpha = 0.8f), style = Stroke(5f, cap = StrokeCap.Round))
            drawPath(crack, Color(0xCC000000), style = Stroke(2f, cap = StrokeCap.Round))
            drawCircle(Color(0xFFFF4D5E).copy(alpha = 0.25f + 0.15f * pulse), radius = w * 0.028f, center = Offset(cx - w * 0.032f, eyeY))
            drawCircle(Color(0xFFFF4D5E).copy(alpha = 0.25f + 0.15f * pulse), radius = w * 0.028f, center = Offset(cx + w * 0.032f, eyeY))
            drawRoundRect(Color(0xFFFF4D5E), topLeft = Offset(cx - w * 0.047f, eyeY - 2f), size = Size(w * 0.032f, h * 0.012f), cornerRadius = CornerRadius(2f, 2f))
            drawRoundRect(Color(0xFFFF4D5E), topLeft = Offset(cx + w * 0.015f, eyeY - 2f), size = Size(w * 0.032f, h * 0.012f), cornerRadius = CornerRadius(2f, 2f))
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
        Text(tr(label.uppercase()), color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RewardChip(text: String, color: Color) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HubScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val gone = save.betrayalSeen
    val active = Content.questById(save.activeQuest)
    val claimQ = Content.questById(save.claimQuest)
    val offer = if (gone) null else Content.offerQuest(save)
    val accent = if (gone) Color(0xFFFF5C7A) else Color(0xFF35E0C8)
    var ngSheet by remember { mutableStateOf(false) }
    var dailyOpen by remember { mutableStateOf(false) }
    var claimBurst by remember { mutableIntStateOf(0) }
    var claimLine by remember { mutableStateOf("") }
    var claimCol by remember { mutableStateOf(0xFFB07CFF) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF07100F), Color(0xFF122422), accent, 20)
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            // 2.16: the same one-row header pattern as the World Map, now single-line so long
            // values (coins, day count, Arabic labels) cannot wrap the row into a tall stack.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("QUEST HUB"), color = Color(0xFFF2FBFA), fontSize = 20.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    maxLines = 1, softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(tr("Coins ") + save.coins, color = Color(0xFFFFE08A), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                Spacer(Modifier.width(14.dp))
                Text(tr("Keys ") + save.keyCount() + "/5", color = Color(0xFFFFB84D), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                Spacer(Modifier.width(14.dp))
                Text(tr("Day ") + save.loginCount, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(0.37f).fillMaxHeight()) {
                    Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).border(1.2.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))) {
                        VesperScene(if (save.mythicReady) Color(0xFFB07CFF) else accent, gone)
                        if (!gone && save.mythicReady) {
                            Text(tr("MYTHIC READY"),
                                color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
                                    .clip(RoundedCornerShape(8.dp)).background(Color(0xCC1A1030))
                                    .border(1.dp, Color(0xFFB07CFF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xCC0A1418))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)).padding(7.dp)
                    ) {
                        Text(
                            if (gone) tr("VESPER - TRAITOR. He turned on you at the third gate and vanished.")
                            else tr(Content.vesperLine(save)),
                            color = Color(0xFFE8F4F3),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonButton(tr("MAP"), Color(0xFF9FB2B6), { ctl.go(Screen.WORLDS) }, Modifier.weight(1f), fontSize = 12.sp)
                        NeonButton(tr("HERO"), Color(0xFF8B7CFF), {
                            ctl.charFrom = Screen.HUB
                            ctl.go(Screen.CHAR_SELECT)
                        }, Modifier.weight(1f), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonButton(tr("SHOP"), Color(0xFFFFB84D), { ctl.go(Screen.SHOP) }, Modifier.weight(1f), fontSize = 12.sp)
                        NeonButton(tr("INVENTORY"), Color(0xFF9FB2B6), { ctl.go(Screen.INVENTORY) }, Modifier.weight(1f), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonButton(tr("MENU"), Color(0xFF9FB2B6), { ctl.go(Screen.MENU) }, Modifier.weight(1f), fontSize = 12.sp)
                        Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Panel(Modifier.weight(0.63f).fillMaxHeight()) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (gone) tr("THE SYSTEM - no emissary, no trials") else tr("VESPER - Emissary of the System"),
                                color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f)
                            )
                            if (!gone) {
                                RarityChip(if (save.mythicReady) "Mythic" else "Emissary", if (save.mythicReady) Color(0xFFB07CFF) else accent)
                            } else {
                                RarityChip("Traitor", Color(0xFFFF5C7A))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        // 2.21: a save whose betrayal is queued (the old id 35 trigger, or any
                        // save that was already past World III when 2.21 moved it to id 25) can
                        // watch VESPER turn right here instead of having to clear another stage.
                        if (save.betrayalPending && !gone) {
                            Text(tr("VESPER has turned. He will not answer again."), color = Color(0xFFFF5C7A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            NeonButton(tr("VESPER TURNS"), Color(0xFFFF5C7A), {
                                ctl.playAnimGo("betrayal", Screen.HUB) {
                                    save.betrayalSeen = true
                                    save.betrayalPending = false
                                    ctl.touch()
                                }
                            }, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                        }
                        val toMythic = ctl.remainingMythicLogins()
                        Text(
                            if (save.mythicReady) tr("MYTHIC trial ready - every 5 logins grants one.")
                            else tr("Mythic trial in ") + toMythic + tr(" login") + (if (toMythic == 1) "" else tr("s")) + tr(". Up to 6 logins a day count (") + save.todayLogins + tr("/6 today)."),
                            color = if (save.mythicReady) Color(0xFFFF5C7A) else Color(0xFF9FB2B6), fontSize = 11.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        if (claimQ != null) {
                            QuestCard(claimQ, "REWARD READY", if (claimQ.clearTarget) 1 else claimQ.killTarget, tr("The trial is done. Claim what VESPER promised.")) {
                                NeonButton(tr("CLAIM REWARD"), c(claimQ.rarity.color), {
                                    val line = ctl.claimQuestReward()
                                    claimCol = claimQ.rarity.color
                                    claimBurst += 1
                                    claimLine = line
                                }, fontSize = 15.sp)
                            }
                        } else if (gone && active == null) {
                            Text(tr("VESPER is gone. No new trials are offered."), color = Color(0xFFCFE0E4), fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(tr("The keys he did not take still open the final gate. Finish what he started."), color = Color(0xFFFFE08A), fontSize = 11.sp)
                        } else if (active != null) {
                            val whereLine = if (active.levelId > 0) {
                                val spec = MapContent.level(active.levelId)
                                tr("Enter: World ") + Content.world(spec.world).roman + tr(" - Level ") + spec.num + " - " + tr(spec.title)
                            } else {
                                tr("Any world counts toward this trial.")
                            }
                            QuestCard(active, "ACTIVE TRIAL", save.questProgress, whereLine) {
                                Text(tr("Finish the trial, then come back to claim the reward."), color = Color(0xFF35E0C8), fontSize = 11.sp)
                            }
                        } else if (offer != null) {
                            QuestCard(offer, "NEXT TRIAL", 0, tr("Offered by VESPER")) {
                                NeonButton(tr("ACCEPT TRIAL"), c(offer.rarity.color), { ctl.acceptQuest(offer) }, fontSize = 16.sp)
                            }
                        } else {
                            Text(tr("Every open trial is complete."), color = Color(0xFFCFE0E4), fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        if (save.keyCount() >= 5) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NeonButton(tr("ENTER THE FINAL GATE"), Color(0xFFFFB84D), { ctl.launchLevel(Content.FINAL_ID) }, fontSize = 12.sp)
                                if (save.finalCleared) {
                                    NeonButton(tr("ENDLESS TRIAL"), Color(0xFFFF5C7A), { ctl.launchEndless() }, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        // Daily challenge and weekly hunt
                        Daily.ensureWeek(save, ctl.todayKey())
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val dailyDone = Daily.doneToday(save, ctl.todayKey())
                            NeonButton(tr(if (dailyDone) "DAILY DONE" else "DAILY CHALLENGE"), Color(0xFF57E389), { dailyOpen = true }, fontSize = 11.sp)
                            Text(tr("Streak ") + save.dailyStreak + tr("  -  reward ") + Daily.rewardForStreak(save.dailyStreak + (if (dailyDone) 0 else 1)) + tr(" coins"),
                                color = Color(0xFF9FB2B6), fontSize = 10.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tr("WEEKLY HUNT: ") + save.weeklyKills + "/" + Daily.WEEKLY_TARGET + tr(" foes") +
                                    (if (save.weeklyClaimed) tr("  -  cleared, +") + Daily.WEEKLY_REWARD + tr(" coins claimed") else tr("  -  finish for ") + Daily.WEEKLY_REWARD + tr(" coins")),
                                color = if (save.weeklyClaimed) Color(0xFF57E389) else Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (save.finalCleared && !save.ngPlus) {
                                NeonButton(tr("START NEW GAME+"), Color(0xFFFF5C7A), { ngSheet = true }, fontSize = 11.sp)
                            } else if (save.ngPlus) {
                                Text(tr("NEW GAME+ ACTIVE - ") + tr(NgPlus.byId(save.ngDifficulty).label), color = Color(0xFFFF5C7A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            NeonButton(tr("STORY LOG"), Color(0xFF35E0C8), { ctl.go(Screen.LORE) }, fontSize = 11.sp)
                            NeonButton(tr("BESTIARY"), Color(0xFFFF7A3C), { ctl.go(Screen.BESTIARY) }, fontSize = 11.sp)
                            NeonButton(tr("AWARDS"), Color(0xFFFFE08A), { ctl.go(Screen.ACHIEVEMENTS) }, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Glyph("key", if (save.keyCount() > 0) Color(0xFFFFB84D) else Color(0xFF44565B), 18.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Gate keys: ") + save.keyCount() + "/5", color = Color(0xFFFFB84D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Text(tr("Relics: ") + save.relics.size + "/8", color = Color(0xFFB07CFF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Text(tr("Bonus HP +") + ltr(save.bonusHp.toString()) + tr("  -  DMG +") + ltr((save.bonusDmg * 100).toInt().toString() + "%"), color = Color(0xFF57E389), fontSize = 11.sp)
                        }
                        val eqRel = Relics.bySaveName(save.equippedRelic)
                        if (eqRel != null) {
                            Text(tr("Equipped relic: ") + tr(eqRel.name) + " - " + tr(eqRel.desc), color = c(eqRel.color), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (ngSheet) NgPlusSheet(ctl) { ngSheet = false }
        if (dailyOpen) DailyBrief(ctl) { dailyOpen = false }
        if (claimLine.isNotEmpty()) {
            ClaimBurstOverlay(claimBurst, claimLine, c(claimCol)) { claimLine = "" }
        }
    }
}

@Composable
fun QuestCard(q: Quest, label: String, progress: Int, extra: String, action: @Composable () -> Unit) {
    val rc = c(q.rarity.color)
    val trans = rememberInfiniteTransition(label = "qglow")
    val pulse by trans.animateFloat(
        0.45f, 1f,
        infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse), label = "qp"
    )
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0xEE0B1519))
            .border(1.6.dp, rc.copy(alpha = 0.45f + 0.5f * pulse), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.verticalGradient(listOf(rc.copy(alpha = 0.14f + 0.08f * pulse), Color.Transparent)), size = size)
            var i = 0
            while (i < 5) {
                val px = size.width * (0.1f + i * 0.2f)
                val py = size.height - 6f - (i % 2) * 4f
                drawCircle(rc.copy(alpha = 0.30f + 0.25f * pulse), radius = 2.2f, center = Offset(px, py))
                i++
            }
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RarityChip(q.rarity.label, rc)
                Spacer(Modifier.width(8.dp))
                Text(tr(label), color = Color(0xFFE8F4F3), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(tr(q.title), color = rc, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text(tr(q.desc), color = Color(0xFFCFE0E4), fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            val target = if (q.clearTarget) 1 else q.killTarget.coerceAtLeast(1)
            val frac = (progress.toFloat() / target).coerceIn(0f, 1f)
            Box(Modifier.fillMaxWidth().height(11.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1B2A2E)).border(1.dp, rc.copy(alpha = 0.35f), RoundedCornerShape(6.dp))) {
                Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(Brush.horizontalGradient(listOf(rc.copy(alpha = 0.7f), rc))))
            }
            Spacer(Modifier.height(3.dp))
            Text(
                if (q.clearTarget) (if (progress >= 1) tr("Progress: 1 / 1 complete") else tr("Progress: 0 / 1 - clear the stage"))
                else tr("Progress: ") + ltr(progress.coerceAtMost(target).toString() + " / " + target) + tr(" slain"),
                color = Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(tr("REWARD PREVIEW"), color = Color(0xFF7E9296), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (q.rewardCoins > 0) RewardChip(ltr(q.rewardCoins.toString()) + tr(" coins"), Color(0xFFFFE08A))
                if (q.rewardHp > 0) RewardChip(ltr("+" + q.rewardHp) + tr(" HP"), Color(0xFF57E389))
                if (q.rewardDmg > 0f) RewardChip(ltr("+" + (q.rewardDmg * 100f + 0.5f).toInt() + "%") + tr(" DMG"), Color(0xFFFF8478))
            }
            if (q.relic != null) {
                Spacer(Modifier.height(4.dp))
                val rs = Relics.bySaveName(q.relic)
                val rname = Relics.canonicalRelicName(q.relic) ?: q.relic
                RewardChip(tr("Relic: ") + tr(rname) + (if (rs != null) " - " + tr(rs.desc) else ""), if (rs != null) c(rs.color) else Color(0xFFB07CFF))
            }
            if (extra.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(extra, color = Color(0xFF35E0C8), fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            action()
        }
    }
}

@Composable
fun ClaimBurstOverlay(trigger: Int, text: String, color: Color, onDone: () -> Unit) {
    val anim = remember(trigger) { Animatable(0f) }
    LaunchedEffect(trigger) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(1300))
        onDone()
    }
    val p = anim.value
    if (p <= 0.001f || p >= 0.999f) return
    val fade = 1f - p
    Box(Modifier.fillMaxSize().background(Color(0x55030709)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            val r = size.minDimension * 0.13f
            drawCircle(color.copy(alpha = fade * 0.55f), radius = r * (0.5f + p * 3.2f), center = Offset(cx, cy), style = Stroke(6f * fade + 1.5f))
            drawCircle(color.copy(alpha = fade * 0.22f), radius = r * (0.4f + p * 2.0f), center = Offset(cx, cy))
            var i = 0
            while (i < 16) {
                val a = i * 0.393f + p * 2.4f
                val d = r * (0.6f + p * 3.4f)
                drawCircle(Color(0xFFFFD54A).copy(alpha = fade), radius = 3.5f + (i % 3), center = Offset(cx + cos(a) * d, cy + sin(a) * d * 0.7f))
                i++
            }
            drawStar(cx, cy, r * (0.8f + 0.45f * (1f - p)), color.copy(alpha = fade))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.graphicsLayer { alpha = fade; scaleX = 0.8f + 0.2f * p; scaleY = 0.8f + 0.2f * p }) {
            Text(tr("QUEST CLAIMED"), color = Color(0xFFF2FBFA), fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(6.dp))
            Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 48.dp))
        }
    }
}
