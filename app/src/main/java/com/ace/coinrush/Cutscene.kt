package com.ace.coinrush

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TextCutscene(ctl: AppController) {
    val lines = ctl.script
    var index by remember { mutableIntStateOf(0) }
    var shown by remember { mutableIntStateOf(0) }
    val line = lines.getOrNull(index)
    val full = if (line == null) "" else tr(line.text)
    LaunchedEffect(index, full) {
        shown = 0
        while (shown < full.length) {
            delay(24)
            shown += 1
        }
    }
    if (line == null) {
        LaunchedEffect(Unit) { ctl.onScriptDone() }
        return
    }
    val accent = c(line.color)
    val advance = {
        if (shown < full.length) {
            shown = full.length
        } else if (index < lines.size - 1) {
            index += 1
        } else {
            ctl.onScriptDone()
        }
    }
    val isrc = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize().clickable(interactionSource = isrc, indication = null) { advance() }) {
        AmbientBackdrop(Color(0xFF050C0F), Color(0xFF0C2224), accent)
        Row(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(tr("STORY"), color = accent.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
            Box(Modifier.background(Color(0x55203034), RoundedCornerShape(8.dp)).clickable { ctl.onScriptDone() }.padding(horizontal = 12.dp, vertical = 5.dp)) {
                Text(tr("SKIP"), color = Color(0xFFB8C6CA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 28.dp, vertical = 20.dp)) {
            Box(Modifier.fillMaxWidth().background(Color(0xF00A1418), RoundedCornerShape(18.dp)).padding(18.dp)) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VesperFace(accent)
                        Spacer(Modifier.width(10.dp))
                        Text(tr(line.who), color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    }
                    Spacer(Modifier.height(8.dp))
                    val visible = full.substring(0, shown.coerceIn(0, full.length))
                    Text(visible, color = Color(0xFFE8F4F3), fontSize = 17.sp, lineHeight = 24.sp, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (shown < full.length) "..." else if (index < lines.size - 1) tr("TAP TO CONTINUE") else tr("TAP TO BEGIN"),
                        color = accent.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun VesperFace(color: Color) {
    Canvas(Modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        drawCircle(color.copy(alpha = 0.18f), w * 0.5f, Offset(w * 0.5f, h * 0.5f))
        val hood = Path()
        hood.moveTo(w * 0.2f, h * 0.86f)
        hood.quadraticTo(w * 0.16f, h * 0.2f, w * 0.5f, h * 0.1f)
        hood.quadraticTo(w * 0.84f, h * 0.2f, w * 0.8f, h * 0.86f)
        hood.close()
        drawPath(hood, Color(0xFF101C20))
        drawCircle(Color(0xFF060B0D), w * 0.2f, Offset(w * 0.5f, h * 0.46f))
        drawRoundRect(color, Offset(w * 0.36f, h * 0.42f), Size(w * 0.1f, h * 0.05f), CornerRadius(2f, 2f))
        drawRoundRect(color, Offset(w * 0.54f, h * 0.42f), Size(w * 0.1f, h * 0.05f), CornerRadius(2f, 2f))
    }
}

fun animDuration(kind: String): Float = when {
    kind == "betrayal" -> 9f
    kind == "final_intro" -> 10f
    kind == "ending" -> 15f
    kind.startsWith("boss_w") -> 7f
    kind.startsWith("key_w") -> 5.6f
    kind.startsWith("sword_w") -> 8.2f
    kind.endsWith("_intro") -> 10f
    else -> 8f
}

@Composable
fun AnimCutscene(ctl: AppController) {
    val kind = ctl.animKind
    val dur = animDuration(kind)
    var t by remember(kind) { mutableFloatStateOf(0f) }
    val done by remember(kind) { derivedStateOf { t >= dur - 0.5f } }
    LaunchedEffect(kind) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    t = (t + dt).coerceAtMost(dur + 0.5f)
                }
                last = now
            }
        }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF03070A))) {
        Canvas(Modifier.fillMaxSize()) {
            drawAnimScene(kind, t, dur)
        }
        ArabicSceneTitles(kind, t)
        Box(Modifier.align(Alignment.TopEnd).padding(14.dp)) {
            Box(Modifier.background(Color(0x44203034), RoundedCornerShape(8.dp)).clickable { ctl.onAnimDone() }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text(tr("SKIP"), color = Color(0xFFB8C6CA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (done) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)) {
                NeonButton(tr("CONTINUE"), Color(0xFF35E0C8), { ctl.onAnimDone() })
            }
        }
    }
}

// 2.10: the pixel font has no Arabic glyphs, so the animated cutscene titles are drawn
// as Compose text in Arabic over the same beat the English pixel title used to take.
@Composable
private fun ArabicSceneTitles(kind: String, t: Float) {
    if (!Lang.arabic) return
    var pre = ""
    var big = ""
    var sub = ""
    var foot = ""
    when {
        kind == "betrayal" && t >= 6.4f -> {
            big = tr("BETRAYAL"); sub = tr("The Emissary serves only the System.")
        }
        kind == "final_intro" && t >= 6.4f -> {
            big = tr("THE FINAL GATE"); sub = tr("Five kings. One traitor. One hunter. Then nothing.")
        }
        kind == "ending" && t >= 6.0f -> {
            big = tr("THE END"); sub = tr("Five worlds. Five keys. One hunt.")
            if (t >= 10f) foot = tr("Endless Trial unlocked. Every blade kept, if you kept them.")
        }
        kind.startsWith("boss_w") && t >= 4.4f -> {
            val w = Content.world(worldOfKind(kind))
            big = tr(MapContent.worldBossKind(worldOfKind(kind)).title())
            sub = tr("Guardian of Gate Key ") + w.roman
        }
        kind.startsWith("key_w") && t >= 2.8f -> {
            val w = Content.world(worldOfKind(kind))
            big = tr("GATE KEY ") + w.roman
            sub = tr(w.name) + tr(" IS OPEN")
        }
        kind.startsWith("sword_w") && t >= 6.5f -> {
            val w = Content.world(worldOfKind(kind))
            pre = tr("WORLD ") + w.roman
            big = tr(Content.swordForWorld(worldOfKind(kind)).name)
            sub = tr("A blade answers your call")
        }
        kind.endsWith("_intro") && t >= 8.0f -> {
            val w = Content.world(worldOfKind(kind))
            pre = tr("WORLD ") + w.roman
            big = tr(w.name)
            sub = tr(w.tagline)
        }
    }
    if (big.isEmpty()) return
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(horizontal = 26.dp).background(Color(0xE605090B), RoundedCornerShape(12.dp)).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (pre.isNotEmpty()) Text(pre, color = Color(0xFFFFE08A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(big, color = Color(0xFFF2FBFA), fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
            if (sub.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(sub, color = Color(0xFFCFE0E4), fontSize = 13.sp, textAlign = TextAlign.Center)
            }
            if (foot.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(foot, color = Color(0xFF9FF7EA), fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

private fun DrawScope.drawAnimScene(kind: String, t: Float, dur: Float) {
    val sc = size.height / VIEW_H
    val viewW = size.width / sc
    scale(sc, sc, pivot = Offset.Zero) {
        when {
            kind == "betrayal" -> sceneBetrayal(t, viewW)
            kind == "final_intro" -> sceneFinalIntro(t, viewW)
            kind == "ending" -> sceneEnding(t, viewW)
            kind.startsWith("boss_w") -> sceneBossIntroFor(t, viewW, worldOfKind(kind))
            kind.startsWith("key_w") -> sceneKeyFor(t, viewW, worldOfKind(kind))
            kind.startsWith("sword_w") -> sceneSwordFor(t, viewW, worldOfKind(kind))
            kind.endsWith("_intro") -> sceneWorldIntro(t, viewW, worldOfKind(kind))
            else -> sceneWorldIntro(t, viewW, 0)
        }
    }
}
