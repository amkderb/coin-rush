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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Canvas(Modifier.size(size).clip(CircleShape)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(c(ch.c1).copy(alpha = 0.14f), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(c(ch.c1).copy(alpha = 0.3f), radius = w * 0.48f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(2f))
        // Fit the whole hero (and its class overlay) inside the circle with margin on every side.
        val sc = w / 76f
        drawHeroScaled(ch, w * 0.5f, h * 0.86f + sin(bob * PI * 2).toFloat() * 1.2f, facing, bob * 6f, true, sc, moving = false)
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
    Box(contentAlignment = Alignment.BottomCenter) {
    Canvas(Modifier.size(width, 130.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val time = t * 14f
        var i = 0
        while (i < 5) {
            val bx = ((i * 92f - time * 6f) % (w + 90f) + w + 90f) % (w + 90f) - 45f
            val bh = 30f + (i % 3) * 16f
            drawRoundRect(Color(0x260C4447), topLeft = Offset(bx, h - bh), size = Size(38f, bh), cornerRadius = CornerRadius(8f, 8f))
            i++
        }
        i = 0
        while (i < 3) {
            val bx = ((i * 170f - time * 14f) % (w + 200f) + w + 200f) % (w + 200f) - 100f
            drawRoundRect(Color(0x3835E0C8), topLeft = Offset(bx, 24f), size = Size(84f, 106f), cornerRadius = CornerRadius(42f, 42f), style = Stroke(2f))
            drawRoundRect(Color(0x180C4447), topLeft = Offset(bx + 10f, 34f), size = Size(64f, 96f), cornerRadius = CornerRadius(32f, 32f))
            i++
        }
        i = 0
        while (i < 16) {
            val ex = ((i * 61f + time * (10f + (i % 4) * 5f)) % (w + 40f)) - 20f
            val ey = h - ((i * 37f + time * (14f + (i % 3) * 8f)) % (h + 20f))
            drawCircle(Color(0xFF59F2DE).copy(alpha = 0.14f + (i % 3) * 0.06f), radius = 1.2f + (i % 3) * 0.7f, center = Offset(ex, ey))
            i++
        }
        val pulse = 0.55f + 0.45f * sin(time * 2.2f)
        drawStr("COIN RUSH", cx, 68f, 66f, Color(0xFF35E0C8).copy(alpha = 0.14f * pulse), 1, true)
        drawStr("COIN RUSH", cx, 65f, 62f, Color(0xFF35E0C8).copy(alpha = 0.30f + 0.12f * pulse), 1, true)
        drawStr("COIN RUSH", cx, 63f, 60f, Color(0xFFF2FBFA), 1, true)
        val sx = -70f + ((time * 0.9f) % 1f) * (w + 140f)
        pA.reset()
        pA.moveTo(sx - 26f, 16f)
        pA.lineTo(sx - 12f, 16f)
        pA.lineTo(sx + 38f, 98f)
        pA.lineTo(sx + 22f, 98f)
        pA.close()
        drawPath(pA, Color(0x55E8FFFA))
        drawLine(Color(0xFF35E0C8).copy(alpha = 0.30f), Offset(sx - 52f, 14f), Offset(sx + 8f, 100f), strokeWidth = 10f, cap = StrokeCap.Round)
        if (!Lang.arabic) drawStr("RISE FROM THE GATE", cx, 104f, 12f, Color(0xFF9FB2B6), 1, false)
    }
    if (Lang.arabic) {
        Text(tr("RISE FROM THE GATE"), color = Color(0xFF9FB2B6), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 18.dp))
    }
    }
}

@Composable
fun MenuScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val ch = Content.char(save.character)
    var dailyOpen by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF040C0E), Color(0xFF0C2426), Color(0xFF35E0C8), 32)
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(0.56f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                GameTitle(340.dp)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xCC0A1519))
                            .border(1.2.dp, c(ch.c1).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .padding(6.dp)
                    ) {
                        HeroEmblem(ch, 124.dp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(tr(ch.name), color = c(ch.c1), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Text(tr(ch.role), color = Color(0xFF9FB2B6), fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(tr("Coins ") + save.coins + "   -   " + tr("Gate keys ") + save.keyCount() + "/5",
                            color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold
                        )
                        if (save.finalCleared) {
                            Spacer(Modifier.height(2.dp))
                            Text(tr("Story cleared - Endless Trial open"), color = Color(0xFF57E389), fontSize = 11.sp)
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.weight(0.44f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NeonButton(tr(if (save.charChosen) "PLAY" else "START"), Color(0xFF35E0C8), {
                    if (!save.charChosen) ctl.go(Screen.CHAR_SELECT) else ctl.go(Screen.WORLDS)
                }, Modifier.fillMaxWidth(0.90f), fontSize = 18.sp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth(0.92f)) {
                    NeonButton(tr("QUEST HUB"), Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, Modifier.weight(1f), fontSize = 11.sp)
                    NeonButton(tr("SHOP"), Color(0xFFFFB84D), { ctl.go(Screen.SHOP) }, Modifier.weight(1f), fontSize = 11.sp)
                }
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth(0.92f)) {
                    NeonButton(tr("INVENTORY"), Color(0xFF9FB2B6), { ctl.go(Screen.INVENTORY) }, Modifier.weight(1f), fontSize = 11.sp)
                    NeonButton(tr("HERO"), Color(0xFF8B7CFF), {
                        ctl.charFrom = Screen.MENU
                        ctl.go(Screen.CHAR_SELECT)
                    }, Modifier.weight(1f), fontSize = 11.sp)
                }
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth(0.92f)) {
                    NeonButton(tr(if (Daily.doneToday(save, ctl.todayKey())) "DAILY DONE" else "DAILY"), Color(0xFF57E389), {
                        dailyOpen = true
                    }, Modifier.weight(1f), fontSize = 10.sp)
                    NeonButton(tr("RECORDS"), Color(0xFF35E0C8), { ctl.go(Screen.RECORDS) }, Modifier.weight(1f), fontSize = 10.sp)
                    NeonButton(tr("SETTINGS"), Color(0xFF9FB2B6), { ctl.go(Screen.SETTINGS) }, Modifier.weight(1f), fontSize = 10.sp)
                }
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth(0.92f)) {
                    NeonButton(tr("LORE"), Color(0xFF35E0C8), { ctl.go(Screen.LORE) }, Modifier.weight(1f), fontSize = 9.sp)
                    NeonButton(tr("BESTIARY"), Color(0xFFFF7A3C), { ctl.go(Screen.BESTIARY) }, Modifier.weight(1f), fontSize = 9.sp)
                    NeonButton(tr("AWARDS"), Color(0xFFFFE08A), { ctl.go(Screen.ACHIEVEMENTS) }, Modifier.weight(1f), fontSize = 9.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(tr("Daily streak ") + ltr(save.dailyStreak.toString()) + (if (save.ngPlus) "  -  " + tr("NEW GAME+") else "") + "  -  " + ltr("v" + Content.GAME_VERSION),
                    color = Color(0xFF5C7074), fontSize = 9.sp
                )
                // 2.8: one glance tells you where the story stands next.
                val nextLv = Content.levels.firstOrNull { it.id !in save.completed && it.id <= save.unlockedLevel && Content.worldUnlocked(save, it.world) }
                val nextLine = when {
                    save.finalCleared -> tr("The story is done - Endless Trial awaits")
                    nextLv == null && save.keyCount() >= 5 -> tr("Final Gate open - bring every blade")
                    nextLv == null -> ""
                    else -> tr("NEXT: ") + tr("World ") + Content.world(nextLv.world).roman + " · " + nextLv.num + " · " + tr(nextLv.title)
                }
                if (nextLine.isNotEmpty()) {
                    // 2.21: the NEXT line is a shortcut: tap it to open that stage's world path
                    // with its preview card up (or the Final Gate sheet once five keys are held).
                    val jumpLv = if (save.finalCleared) null else nextLv
                    val jumpFinal = !save.finalCleared && jumpLv == null && save.keyCount() >= 5
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                if (jumpLv != null || jumpFinal) Modifier
                                    .background(Color(0x2235E0C8))
                                    .border(1.dp, Color(0x9935E0C8), RoundedCornerShape(8.dp))
                                    .clickable {
                                        Sound.play("click")
                                        if (jumpLv != null) ctl.openNextStage(jumpLv.world, jumpLv.id) else ctl.openFinalGate()
                                    }
                                else Modifier
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(nextLine, color = Color(0xFF35E0C8), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            if (jumpLv != null || jumpFinal) {
                                Spacer(Modifier.width(5.dp))
                                Glyph(if (Lang.arabic) "left" else "right", Color(0xFF35E0C8), 10.dp)
                            }
                        }
                    }
                }
            }
        }
        if (dailyOpen) DailyBrief(ctl) { dailyOpen = false }
    }
}

@Composable
fun CharSelectScreen(ctl: AppController) {
    val v = ctl.version
    val perPage = 3
    val pages = (Content.chars.size + perPage - 1) / perPage
    val initial = Content.chars.indexOfFirst { it.id == ctl.save.character }.let { if (it < 0) 1 else it }
    var picked by remember { mutableIntStateOf(initial) }
    var page by remember { mutableIntStateOf(initial / perPage) }
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF050B10), Color(0xFF101C2A), Color(0xFF8B7CFF), 20)
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("CHOOSE YOUR HERO"), color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                NeonButton(tr("PREV"), Color(0xFF9FB2B6), { page = (page - 1 + pages) % pages }, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                Text(tr("Page ") + (page + 1) + " / " + pages, color = Color(0xFF9FB2B6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                NeonButton(tr("NEXT"), Color(0xFF35E0C8), { page = (page + 1) % pages }, fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val first = page * perPage
                val count = minOf(perPage, Content.chars.size - first)
                if (count == 1) Spacer(Modifier.weight(1f))
                for (slot in 0 until count) {
                    val idx = first + slot
                    val ch = Content.chars[idx]
                    HeroCard(ch, idx == picked, { picked = idx }, Modifier.weight(1f).fillMaxHeight())
                }
                if (count == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeonButton(tr("BACK"), Color(0xFF9FB2B6), { ctl.go(if (ctl.save.charChosen) Screen.WORLDS else Screen.MENU) })
                Spacer(Modifier.width(12.dp))
                val ch = Content.chars[picked]
                Text(tr("Selected: ") + tr(ch.name) + " - " + tr(ch.passive),
                    color = c(ch.c1), fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 2
                )
                NeonButton(tr(if (ctl.save.charChosen) "CONFIRM HERO" else "BEGIN"), Color(0xFF35E0C8), {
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
    val border = if (selected) c(ch.c1) else Color(0x44506A70)
    val bg = if (selected) Color(0xEE102229) else Color(0xCC0A1418)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(if (selected) 3.dp else 1.dp, border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                HeroEmblem(ch, 92.dp)
            }
            Text(
                tr(ch.name), color = if (selected) c(ch.c1) else Color(0xFFE8F4F3),
                fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                lineHeight = 17.sp, textAlign = TextAlign.Center, maxLines = 1
            )
            Text(tr(ch.role), color = Color(0xFF8FA3A8), fontSize = 10.sp, maxLines = 1)
            Spacer(Modifier.height(5.dp))
            StatBar(tr("HP"), ch.hp / 170f, c(ch.c1))
            StatBar(tr("SPD"), ch.speed / 225f, c(ch.c1))
            StatBar(tr("DMG"), (ch.dmg + (if (ch.crit > 0f) 0.15f else 0f)) / 1.3f, c(ch.c1))
            StatBar(tr("ATK"), (0.58f - ch.atkCd) / 0.36f, c(ch.c1))
            StatBar(tr("JMP"), ch.jump / 660f, c(ch.c1))
            Spacer(Modifier.height(4.dp))
            Text(tr(ch.passive), color = Color(0xFF57E389), fontSize = 10.sp, lineHeight = 12.sp, textAlign = TextAlign.Center, maxLines = 2)
            Text(tr(ch.weakness), color = Color(0xFFFF8478), fontSize = 9.sp, lineHeight = 11.sp, textAlign = TextAlign.Center, maxLines = 2)
            if (ch.weakWorlds.isNotEmpty()) {
                Text(tr("Weak in: ") + ch.weakWorlds.joinToString(", ") { tr(Content.world(it).name) }, color = Color(0xFFFF8478), fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 1)
            }
        }
        if (selected) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(c(ch.c1).copy(alpha = 0.22f))
                    .border(1.2.dp, c(ch.c1), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(tr("SELECTED"), color = c(ch.c1), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

