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
        drawStr("RISE FROM THE GATE", cx, 104f, 12f, Color(0xFF9FB2B6), 1, false)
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
                    Text("Coins " + save.coins + "   -   Keys " + save.keyCount() + "/5", color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (save.finalCleared) Text("Story cleared - Endless Trial open", color = Color(0xFF57E389), fontSize = 11.sp)
                    else if (save.keyCount() > 0) Text("Gate keys " + save.keyCount() + " of 5", color = Color(0xFF57E389), fontSize = 11.sp)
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
            Text("v" + Content.GAME_VERSION, color = Color(0xFF5C7074), fontSize = 10.sp)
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
                    HeroCard(ch, i == picked, { picked = i }, Modifier.width(238.dp).fillMaxHeight())
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeonButton("BACK", Color(0xFF9FB2B6), { ctl.go(if (ctl.save.charChosen) Screen.WORLDS else Screen.MENU) })
                Spacer(Modifier.width(12.dp))
                val ch = Content.chars[picked]
                Text("Selected: " + ch.name + " - " + ch.passive, color = c(ch.c1), fontSize = 12.sp, modifier = Modifier.weight(1f))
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
            Text("Favoured: " + ch.favoured.joinToString(", ") { Content.world(it).name }, color = Color(0xFFFFD98A), fontSize = 9.sp, textAlign = TextAlign.Center)
            if (ch.weakWorlds.isNotEmpty()) {
                Text("Weak in: " + ch.weakWorlds.joinToString(", ") { Content.world(it).name }, color = Color(0xFFFF8478), fontSize = 9.sp, textAlign = TextAlign.Center)
            }
        }
    }
}
