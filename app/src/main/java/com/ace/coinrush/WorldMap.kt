package com.ace.coinrush

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WorldMapScreen(ctl: AppController) {
    val save = ctl.save
    val scope = rememberCoroutineScope()
    var shown by remember { mutableIntStateOf(ctl.mapWorld) }
    val zoom = remember { Animatable(if (ctl.mapWorld >= 0) 1f else 0f) }
    var toast by remember { mutableStateOf("") }
    var finalOpen by remember { mutableStateOf(false) }

    val trans = rememberInfiniteTransition(label = "map")
    val tState = trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart), label = "mapt"
    )
    LaunchedEffect(toast) {
        if (toast.isNotEmpty()) {
            delay(2800)
            toast = ""
        }
    }

    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF040B0E), Color(0xFF0A181B), Color(0xFF35E0C8), 22)
        Column(
            Modifier.fillMaxSize().graphicsLayer {
                alpha = 1f - 0.94f * zoom.value
                scaleX = 1f + 0.06f * zoom.value
                scaleY = 1f + 0.06f * zoom.value
            }
        ) {
            MapHeader(save)
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(ctl.mapScroll).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(2.dp))
                for (w in Content.worlds) {
                    WorldBanner(save, w, tState, ctl.mapScroll) { lockLine ->
                        if (lockLine == null) {
                            shown = w.id
                            ctl.mapWorld = w.id
                            scope.launch {
                                zoom.snapTo(0f)
                                zoom.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
                            }
                        } else {
                            toast = lockLine
                        }
                    }
                }
                FinalGateCard(ctl, save, tState) {
                    finalOpen = true
                }
                if (save.finalCleared) {
                    EndlessCard(ctl, save, tState)
                }
                Text(
                    "tap a world to walk its path - clear all ten to open the boss gate",
                    color = Color(0xFF5C7074), fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(Modifier.height(26.dp))
            }
        }
        if (toast.isNotEmpty()) {
            Text(
                toast,
                color = Color(0xFFF2FBFA), fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xEE0A1418))
                    .border(1.dp, Color(0x6635E0C8), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        if (shown >= 0) {
            WorldPathScreen(ctl, shown, zoom.value) {
                scope.launch {
                    zoom.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    shown = -1
                    ctl.mapWorld = -1
                }
            }
        }
        if (finalOpen && shown < 0) {
            FinalGateSheet(ctl, save, tState) { finalOpen = false }
        }
        MapBackButton {
            if (shown >= 0) {
                scope.launch {
                    zoom.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                    shown = -1
                    ctl.mapWorld = -1
                }
            } else if (finalOpen) {
                finalOpen = false
            } else {
                ctl.go(Screen.MENU)
            }
        }
    }
}

@Composable
fun BoxScope.MapBackButton(onClick: () -> Unit) {
    Box(
        Modifier
            .align(Alignment.TopStart)
            .padding(start = 10.dp, top = 7.dp)
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0A1418))
                .border(1.5.dp, Color(0x9935E0C8), RoundedCornerShape(10.dp))
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Glyph("left", Color(0xFF35E0C8), 14.dp)
                Spacer(Modifier.width(5.dp))
                Text("BACK", color = Color(0xFFF2FBFA), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            }
        }
    }
}

@Composable
fun MapHeader(save: SaveData) {
    Row(
        Modifier.fillMaxWidth().padding(start = 116.dp, end = 16.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "WORLD MAP", color = Color(0xFFF2FBFA), fontSize = 19.sp,
            fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
        )
        Spacer(Modifier.width(16.dp))
        KeySlots(save)
        Spacer(Modifier.weight(1f))
        Text("Coins " + save.coins, color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(14.dp))
        Text(
            Content.char(save.character).name,
            color = c(Content.char(save.character).c1), fontSize = 12.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun KeySlots(save: SaveData) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 0 until 5) {
            val has = (save.keysMask and (1 shl i)) != 0
            Box(
                Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (has) Color(0x2EFFB84D) else Color(0x220A1418))
                    .border(1.dp, if (has) Color(0xFFFFB84D) else Color(0x33405A60), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                Glyph("key", if (has) Color(0xFFFFB84D) else Color(0xFF44565B), 16.dp)
            }
            Spacer(Modifier.width(4.dp))
        }
        Spacer(Modifier.width(4.dp))
        Text(
            "KEYS " + save.keyCount() + "/5",
            color = Color(0xFFFFB84D), fontSize = 10.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WorldBanner(
    save: SaveData,
    w: WorldSpec,
    tState: State<Float>,
    scroll: ScrollState,
    onTap: (String?) -> Unit
) {
    val unlocked = Content.worldUnlocked(save, w.id)
    val done = MapContent.levelsDone(save, w.id)
    val trials = MapContent.worldTrials(save, w.id)
    val accent = c(w.accent)
    val held = save.keyCount()
    val prev = Content.world((w.id - 1).coerceAtLeast(0))
    val lockLine = if (unlocked) null else
        "sealed - needs Gate Key " + prev.roman + ", you hold " + held + " of 5"

    Box(
        Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF08111A))
            .border(1.4.dp, accent.copy(alpha = if (unlocked) 0.55f else 0.26f), RoundedCornerShape(18.dp))
            .clickable { onTap(lockLine) }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sc = scroll.value.toFloat() * 0.22f + w.id * 46f * density
            drawWorldScene(w, sc, tState.value, true)
            val mx = size.width * 0.60f
            val my = size.height * 0.40f
            val mr = 40f * density
            drawCircle(Color(0xCC081014), radius = mr, center = Offset(mx, my))
            drawCircle(accent.copy(alpha = if (unlocked) 0.75f else 0.35f), radius = mr, center = Offset(mx, my), style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f * density))
            if (unlocked) {
                drawDecorTree(w.id, w.id, mx, my + mr * 0.82f, mr * 1.62f, 0.96f)
            }
            if (!unlocked) drawSeal(size.width, size.height, tState.value, density)
        }
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text("WORLD " + w.roman, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(
                w.name, color = Color(0xFFF2FBFA), fontSize = 21.sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
            )
            Text(w.tagline, color = Color(0xFFAFC0C4), fontSize = 10.sp, maxLines = 1)
            Spacer(Modifier.height(7.dp))
            if (unlocked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TinyBar(done / 10f, accent)
                    Spacer(Modifier.width(6.dp))
                    Text("$done/10 levels", color = Color(0xFFCFE0E4), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    TinyBar(trials / 5f, Color(0xFFFFB84D))
                    Spacer(Modifier.width(6.dp))
                    Text("$trials/5 trials", color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph("lock", Color(0xFFFFB84D), 14.dp)
                    Spacer(Modifier.width(5.dp))
                    Text("LOCKED - needs Gate Key " + prev.roman, color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (unlocked) {
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(64.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    drawProgressRing(
                        size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.45f,
                        done / 10f, trials / 5f, accent, density
                    )
                }
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "$done", color = Color(0xFFF2FBFA), fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
                    )
                    Text("/10", color = Color(0xFF9FB2B6), fontSize = 8.sp)
                }
            }
        } else {
            Column(
                Modifier.align(Alignment.CenterEnd).padding(end = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xCC0A1418))
                        .border(1.4.dp, Color(0x88FFB84D), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Glyph("lock", Color(0xFFFFB84D), 24.dp)
                }
                Spacer(Modifier.height(3.dp))
                Text("LOCKED", color = Color(0xFFFFB84D), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TinyBar(frac: Float, color: Color) {
    Box(Modifier.width(52.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF1B2A2E))) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(color))
    }
}

@Composable
fun FinalGateCard(ctl: AppController, save: SaveData, tState: State<Float>, onTap: () -> Unit) {
    val keys = save.keyCount()
    val ready = Content.finalUnlocked(save)
    val gold = Color(0xFFFFB84D)
    Box(
        Modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF080C10))
            .border(1.4.dp, if (ready) gold.copy(alpha = 0.75f) else Color(0x33405A60), RoundedCornerShape(18.dp))
            .clickable { onTap() }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val u = density
            val bw = size.width
            val bh = size.height
            drawRect(
                Brush.verticalGradient(listOf(Color(0xFF0A1014), Color(0xFF05080A)), startY = 0f, endY = bh),
                topLeft = Offset.Zero, size = Size(bw, bh)
            )
            drawBossGate(bw * 0.5f, bh * 0.78f, ready, tState.value, if (ready) gold else Color(0xFF9FB2B6), u)
            for (i in 0 until 5) {
                val cx = bw * 0.5f + (i - 2) * 34f * u
                val cy = bh * 0.22f
                val has = (save.keysMask and (1 shl i)) != 0
                val col = if (has) gold else Color(0xFF44565B)
                drawCircle(Color(0x3310181C), radius = 13f * u, center = Offset(cx, cy))
                drawCircle(col, radius = 13f * u, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1.6f * u))
                drawKeyhole(cx, cy - 4f * u, 6f * u, col, u)
            }
        }
        Column(Modifier.align(Alignment.TopStart).padding(14.dp)) {
            Text(
                if (save.finalCleared) "THE FINAL GATE - CLEARED" else "THE FINAL LEVEL",
                color = if (ready) gold else Color(0xFF9FB2B6),
                fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
            )
            Text(
                if (ready) "five bosses, then VESPER, then the first hunter" else "$keys of 5 gate keys held",
                color = Color(0xFFCFE0E4), fontSize = 10.sp
            )
            Text(
                when {
                    save.finalCleared -> "the story is done - endless trial unlocked"
                    ready -> "tap to enter - bring every blade"
                    else -> "one key from each world boss opens it"
                },
                color = if (ready) Color(0xFFFFE08A) else Color(0xFF6F8388), fontSize = 10.sp, maxLines = 2
            )
        }
    }
}

@Composable
fun EndlessCard(ctl: AppController, save: SaveData, tState: State<Float>) {
    val red = Color(0xFFFF5C7A)
    Box(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0B070C))
            .border(1.4.dp, red.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .clickable { ctl.launchEndless() }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val u = density
            val bw = size.width
            val bh = size.height
            drawRect(
                Brush.horizontalGradient(listOf(Color(0xFF1A0810), Color(0xFF07050A), Color(0xFF1A0810))),
                topLeft = Offset.Zero, size = Size(bw, bh)
            )
            var i = 0
            while (i < 9) {
                val px = (i * 137f + tState.value * 40f) % bw
                val py = bh * 0.2f + ((i * 53f) % (bh * 0.7f))
                drawCircle(red.copy(alpha = 0.35f), radius = 2f * u, center = Offset(px, py))
                i++
            }
            drawCircle(red.copy(alpha = 0.14f), radius = 54f * u, center = Offset(bw * 0.12f, bh * 0.5f))
            drawCircle(red, radius = 14f * u, center = Offset(bw * 0.12f, bh * 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f * u))
            drawCircle(red.copy(alpha = 0.7f), radius = 5f * u, center = Offset(bw * 0.12f, bh * 0.5f))
        }
        Column(Modifier.align(Alignment.CenterStart).padding(start = 92.dp)) {
            Text("THE ENDLESS TRIAL", color = red, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text("depth " + save.endlessDepth + " cleared - every run hits harder", color = Color(0xFFCFE0E4), fontSize = 10.sp)
            Text("tap to go deeper", color = Color(0xFFFFE08A), fontSize = 10.sp)
        }
    }
}

@Composable
fun FinalGateSheet(ctl: AppController, save: SaveData, tState: State<Float>, onClose: () -> Unit) {
    val keys = save.keyCount()
    val ready = Content.finalUnlocked(save)
    val gold = Color(0xFFFFB84D)
    val pulse = 0.55f + 0.45f * kotlin.math.sin(tState.value * 6.283f)
    Box(
        Modifier.fillMaxSize().background(Color(0xB8030709)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .width(520.dp)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xF2080C10))
                .border(2.dp, if (ready) gold.copy(alpha = 0.55f + 0.35f * pulse) else Color(0x55405A60), RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            ) {
                Text(
                    if (save.finalCleared) "THE FINAL GATE - CLEARED" else "THE FINAL GATE",
                    color = if (ready) gold else Color(0xFF9FB2B6),
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    for (i in 0 until 5) {
                        val has = (save.keysMask and (1 shl i)) != 0
                        val col = if (has) gold else Color(0xFF44565B)
                        Box(
                            Modifier.padding(horizontal = 4.dp).size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (has) Color(0x2EFFB84D) else Color(0x220A1418))
                                .border(1.2.dp, col, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph("key", col, 20.dp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("$keys of 5 gate keys held", color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Five world bosses, then VESPER the traitor, then the First Hunter who wore all five crowns.",
                    color = Color(0xFFCFE0E4), fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        save.finalCleared -> "The story is done. The Endless Trial waits on the map."
                        ready -> "All five keys answer. Every blade you kept goes in with you."
                        else -> "One key from each world boss opens this gate."
                    },
                    color = if (ready) Color(0xFFFFE08A) else Color(0xFF6F8388), fontSize = 11.sp
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (ready) {
                        NeonButton("ENTER THE FINAL GATE", gold, {
                            onClose()
                            ctl.launchLevel(Content.FINAL_ID)
                        }, fontSize = 13.sp)
                    }
                    NeonButton("CLOSE", Color(0xFF9FB2B6), onClose, fontSize = 12.sp)
                }
            }
        }
    }
}
