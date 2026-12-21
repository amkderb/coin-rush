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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.sin

// One world's path: ten nodes strung on a glowing trail, mini bosses with a
// double ring, the boss gate at the end, the hero walking it, and the node
// preview card that opens on a tap.

private fun pathX(i: Float, wPx: Float): Float = wPx * 0.5f + sin(i * 0.92f) * wPx * 0.205f

private fun pathY(i: Float, u: Float): Float = (PATH_TOP_DP + i * PATH_GAP_DP) * u

private fun gatePos(wPx: Float, u: Float): Offset =
    Offset(pathX(10f, wPx), pathY(10f, u) + 34f * u)

private fun secretPos(wPx: Float, u: Float): Offset =
    Offset(pathX(5.6f, wPx) + wPx * 0.155f, pathY(5.6f, u) + 40f * u)

private fun fmtTime(v: Float?): String {
    if (v == null) return "-"
    val secs = v.toInt()
    val ss = secs % 60
    return (secs / 60).toString() + ":" + (if (ss < 10) "0" else "") + ss
}

@Composable
fun WorldPathScreen(ctl: AppController, worldId: Int, enter: Float, onBack: () -> Unit) {
    val save = ctl.save
    val w = Content.world(worldId)
    val accent = c(w.accent)
    val levels = Content.levelsOf(worldId)
    val done = MapContent.levelsDone(save, worldId)
    val trials = MapContent.worldTrials(save, worldId)
    val stars = MapContent.worldStars(save, worldId)
    // 2.21: arriving from the menu's NEXT line opens that stage's preview straight away and
    // scrolls the trail so its node sits in view.
    val focusId = ctl.mapFocusLevel
    val focusHere = focusId in 1..50 && MapContent.level(focusId).world == worldId
    var selected by remember { mutableIntStateOf(if (focusHere) focusId else 0) }
    val dens = LocalDensity.current.density
    LaunchedEffect(worldId) {
        if (focusHere) {
            val idx = (focusId - worldId * 10 - 1).coerceIn(0, 9)
            val target = ((PATH_TOP_DP + (idx - 1).coerceAtLeast(0) * PATH_GAP_DP) * dens).toInt()
            ctl.pathScroll.scrollTo(target)
            ctl.mapFocusLevel = 0
        }
    }
    val ch = Content.char(save.character)

    val trans = rememberInfiniteTransition(label = "path")
    val tState = trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart), label = "pt"
    )

    Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val zoom = 1.32f - 0.32f * enter
            withTransform({ scale(zoom, zoom, pivot = center) }) {
                drawWorldScene(w, 0f, tState.value, false)
            }
            drawRect(Color(0xB305090B))
        }
        Column(Modifier.fillMaxSize()) {
            // 2.16: single-line texts with the title column taking the leftover width, so a
            // long world name or an Arabic header can never wrap into a tall stack or push the
            // right-hand stats over the title.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeonButton(tr("BACK"), Color(0xFF9FB2B6), onBack, fontSize = 11.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr("WORLD ") + w.roman, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Text(
                        tr(w.name), color = Color(0xFFF2FBFA), fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                        maxLines = 1, softWrap = false,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(tr("levels") + " " + ltr("$done/10") + " · " + tr("trials") + " " + ltr("$trials/5") + " · " + tr("stars") + " " + ltr("$stars/30"), color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Text(tr("keys ") + ltr(Integer.bitCount(save.keysMask and 0x1F).toString() + "/5") + " · " + tr("coins ") + ltr(save.coins.toString()),
                        color = Color(0xFF9FB2B6), fontSize = 10.sp, maxLines = 1, softWrap = false
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                PathScroll(ctl, save, levels, worldId, tState, ch) { selected = it }
            }
        }
        if (selected > 0) {
            NodePreview(ctl, save, w, MapContent.level(selected)) { selected = 0 }
        }
    }
}

@Composable
private fun PathScroll(
    ctl: AppController,
    save: SaveData,
    levels: List<LevelSpec>,
    worldId: Int,
    tState: State<Float>,
    ch: CharSpec,
    onSelect: (Int) -> Unit
) {
    val contentH = (PATH_TOP_DP + 10f * PATH_GAP_DP + PATH_GATE_EXTRA_DP).dp
    val secretOpen = MapContent.secretUnlocked(save, worldId)
    val comingSoon = levels.isEmpty() || levels[0].title == "Coming Soon"
    val allDone = levels.isNotEmpty() && levels.all { it.id in save.completed }
    val firstOpen = levels.indexOfFirst { it.id !in save.completed && it.id <= save.unlockedLevel }
    val target = when {
        allDone -> 10f
        comingSoon -> 0f
        firstOpen >= 0 -> firstOpen.toFloat()
        else -> 0f
    }
    val markerState = animateFloatAsState(target, tween(900), label = "marker")

    Box(Modifier.fillMaxSize().verticalScroll(ctl.pathScroll)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(contentH)
                .pointerInput(levels, secretOpen) {
                    detectTapGestures { off ->
                        val wPx = size.width.toFloat()
                        val u = density
                        var best = -1
                        var bestD = Float.MAX_VALUE
                        for (i in levels.indices) {
                            val d = Offset(pathX(i.toFloat(), wPx), pathY(i.toFloat(), u)) - off
                            val dd = d.getDistance()
                            if (dd < bestD) {
                                bestD = dd
                                best = i
                            }
                        }
                        if (best >= 0 && bestD < 36f * u) {
                            onSelect(levels[best].id)
                        } else if (secretOpen) {
                            val d = secretPos(wPx, u) - off
                            if (d.getDistance() < 34f * u) onSelect(MapContent.secretLevel(worldId).id)
                        }
                    }
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val u = density
                val t = tState.value
                val wPx = size.width
                if (levels.isEmpty()) return@Canvas
                val pts = ArrayList<Offset>(11)
                for (i in levels.indices) pts.add(Offset(pathX(i.toFloat(), wPx), pathY(i.toFloat(), u)))
                val gate = gatePos(wPx, u)
                val all = ArrayList<Offset>(pts)
                all.add(gate)
                val cols = ArrayList<Color>(11)
                cols.add(trailColor(levels[0].rarity))
                for (l in levels) cols.add(trailColor(l.rarity))
                cols.add(trailColor(QuestRarity.LEGENDARY))
                val reached = ArrayList<Boolean>(11)
                for (l in levels) reached.add(l.id in save.completed)
                reached.add(allDone)

                drawTrail(all, cols, reached, t, u)

                if (secretOpen) {
                    drawDashedLink(pts.getOrElse(5) { pts[0] }, secretPos(wPx, u), Color(0xFFFFB84D), u, t * 30f * u)
                }

                for (i in levels.indices) {
                    val l = levels[i]
                    val p = pts[i]
                    val isDone = l.id in save.completed
                    val isOpen = !comingSoon && l.id <= save.unlockedLevel
                    val isNext = !comingSoon && i == firstOpen
                    val col = trailColor(l.rarity)
                    val r = when (l.kind) {
                        LevelKind.BOSS -> 32f * u
                        LevelKind.MINI -> 26f * u
                        else -> 22f * u
                    }
                    if (l.kind == LevelKind.MINI) {
                        drawCircle(col.copy(alpha = 0.40f), radius = r + 6f * u, center = p, style = androidx.compose.ui.graphics.drawscope.Stroke(1.6f * u))
                    }
                    if (l.kind == LevelKind.BOSS) {
                        drawCircle(col.copy(alpha = 0.30f), radius = r + 8f * u, center = p, style = androidx.compose.ui.graphics.drawscope.Stroke(1.8f * u))
                    }
                    drawPathNode(p.x, p.y, r, col, isDone, isNext, !isOpen, t, u)
                    when {
                        l.kind == LevelKind.BOSS && !isDone -> drawSkull(p.x, p.y + 1f * u, r * 0.46f, col, u)
                        l.kind == LevelKind.BOSS -> drawCheck(p.x, p.y, r * 0.9f, Color(0xFFB9FFD0), u)
                        isDone -> drawCheck(p.x, p.y, r * 0.9f, Color(0xFFB9FFD0), u)
                        !isOpen -> drawMapLock(p.x, p.y, r * 0.8f, Color(0xFF8FA3A8), u)
                        else -> drawStr(l.num.toString(), p.x, p.y + 7f * u, 17f * u, Color(0xFFF2FBFA), 1, true)
                    }
                    val attempts = save.attemptsOf(l.id)
                    if (attempts > 0 && isDone) {
                        drawStarRow(p.x, p.y + r + 11f * u, 3.6f * u, save.starsOf(l.id), u)
                    }
                    if (l.kind == LevelKind.MINI || l.kind == LevelKind.BOSS) {
                        val label = if (l.kind == LevelKind.BOSS) "WORLD BOSS" else "MINI BOSS"
                        drawStr(label, p.x, p.y + r + 26f * u, 9f * u, if (isOpen) col else Color(0xFF6F8388), 1, true)
                    }
                    val bt = save.bestTimes[l.id]
                    if (bt != null) {
                        val ty = if (l.kind == LevelKind.MINI || l.kind == LevelKind.BOSS) p.y + r + 39f * u else p.y + r + 23f * u
                        drawStr(fmtTime(bt), p.x, ty, 8f * u, Color(0xFFCFE0E4), 1, false)
                    }
                }

                drawBossGate(gate.x, gate.y, allDone, t, Color(0xFFFFB84D), u)
                drawStr(
                    if (allDone) "CLEARED · KEY " + romanOf(worldId) else MapContent.levelsDone(save, worldId).toString() + "/10 to open",
                    gate.x, gate.y + 62f * u, 9f * u,
                    if (allDone) Color(0xFFFFE08A) else Color(0xFF9FB2B6), 1, true
                )

                if (secretOpen) {
                    val sp = secretPos(wPx, u)
                    drawSecretNode(sp.x, sp.y, 21f * u, true, t, u)
                    val secretId = MapContent.secretLevel(worldId).id
                    if (secretId in save.completed) drawCheck(sp.x, sp.y, 18f * u, Color(0xFFB9FFD0), u)
                    drawStr("SECRET", sp.x, sp.y + 32f * u, 9f * u, Color(0xFFFFB84D), 1, true)
                }

                val mi = markerState.value.coerceIn(0f, 10f)
                val i0 = floor(mi).toInt().coerceIn(0, 10)
                val f = mi - i0
                val from = if (i0 >= 10) gate else pts[i0]
                val to = if (i0 + 1 >= 10) gate else pts[i0 + 1]
                val mx = from.x + (to.x - from.x) * f
                val my = from.y + (to.y - from.y) * f
                drawHeroMarker(ch, mx - 30f * u, my + 6f * u, t, u)
            }
        }
    }
}

private fun romanOf(worldId: Int): String = Content.world(worldId).roman

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMapLock(
    cx: Float, cy: Float, r: Float, col: Color, u: Float
) {
    drawRoundRect(col, Offset(cx - r * 0.55f, cy - r * 0.1f), Size(r * 1.1f, r * 0.85f), androidx.compose.ui.geometry.CornerRadius(r * 0.2f, r * 0.2f))
    drawArc(col, 180f, 180f, false, Offset(cx - r * 0.4f, cy - r * 0.7f), Size(r * 0.8f, r * 1.0f), style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.22f))
}

@Composable
private fun NodePreview(ctl: AppController, save: SaveData, w: WorldSpec, spec: LevelSpec, onClose: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    val secret = MapContent.isSecret(spec.id)
    val comingSoon = spec.title == "Coming Soon"
    val done = spec.id in save.completed
    val canPlay = secret || (!comingSoon && spec.id <= save.unlockedLevel)
    val col = if (secret) Color(0xFFFFB84D) else trailColor(spec.rarity)
    val attempts = save.attemptsOf(spec.id)
    val stars = save.starsOf(spec.id)
    val goLine = if (secret) tr("SECRET TRIAL") else tr("WORLD ") + ltr(w.roman) + " · " + ltr(spec.num.toString() + "/10")
    val kindLine = when (spec.kind) {
        LevelKind.BOSS -> tr("world boss")
        LevelKind.MINI -> tr("mini boss")
        else -> tr("stage ") + spec.num
    }
    // 2.8: a boss or mini boss card now names the element that breaks it and the one it shrugs off,
    // so the right blade can be picked before the fight instead of after losing to it.
    val bossK = if (spec.kind == LevelKind.BOSS || spec.kind == LevelKind.MINI || spec.kind == LevelKind.FINAL) MapContent.bossOf(spec) else null
    val weakTxt = if (bossK != null && bossK.weak != Elem.NONE) tr("Weak: ") + tr(bossK.weak.label) else ""
    val immTxt = if (bossK != null && bossK.elem != Elem.NONE) tr("Immune: ") + tr(bossK.elem.label) else ""

    Box(
        Modifier.fillMaxSize().background(Color(0xC7030709))
            .clickable(interactionSource = isrc, indication = null) { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Panel(Modifier.width(392.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (secret) {
                        RarityChip("Secret", Color(0xFFFFB84D))
                    } else {
                        RarityChip(spec.rarity.label, c(spec.rarity.color))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(goLine, color = Color(0xFF9FB2B6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    if (done) {
                        Spacer(Modifier.width(8.dp))
                        Text(tr("CLEARED"), color = Color(0xFF57E389), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(spec.title),
                    color = col, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Enemies"), color = Color(0xFF7E9296), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    for (k in MapContent.enemyKinds(spec)) {
                        Canvas(Modifier.size(20.dp).padding(1.dp)) {
                            drawEnemyIcon(k, size.width * 0.5f, size.height * 0.5f, size.minDimension * 0.42f, c(w.accent))
                        }
                        Spacer(Modifier.width(5.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        kindLine,
                        color = Color(0xFF9FB2B6), fontSize = 9.sp
                    )
                }
                if (weakTxt.isNotEmpty() || immTxt.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (weakTxt.isNotEmpty()) Text(weakTxt, color = Color(0xFF57E389), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        if (weakTxt.isNotEmpty() && immTxt.isNotEmpty()) Spacer(Modifier.width(12.dp))
                        if (immTxt.isNotEmpty()) Text(immTxt, color = Color(0xFFFF8478), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                // 2.18: name the blade in hand and how its element fares against this stage's boss
                val sidNow = save.activeSwordId()
                val bladeAll = sidNow == "master"
                val bladeElem = Swords.elemOf(sidNow)
                val bladeElemTxt = if (bladeAll) "ALL ELEMENTS" else bladeElem.label
                val bladeLine = tr("Your blade: ") + tr(Content.sword(sidNow).name) + "  -  " + tr(bladeElemTxt)
                var vsTxt = ""
                var vsCol = Color(0xFF9FB2B6)
                if (bossK != null) {
                    val weakHere = if (bladeAll) bossK.weak != Elem.NONE else (bladeElem != Elem.NONE && bossK.weak == bladeElem)
                    val immHere = !bladeAll && bladeElem != Elem.NONE && bossK.elem == bladeElem
                    when {
                        weakHere -> { vsTxt = tr("WEAK x2 here"); vsCol = Color(0xFF57E389) }
                        immHere -> { vsTxt = tr("IMMUNE x0.45 here"); vsCol = Color(0xFFFF8478) }
                        else -> { vsTxt = tr("no bonus here") }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(bladeLine, color = Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    if (vsTxt.isNotEmpty()) {
                        Spacer(Modifier.width(10.dp))
                        Text(vsTxt, color = vsCol, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("Best time ") + fmtTime(save.bestTimes[spec.id]), color = Color(0xFFCFE0E4), fontSize = 11.sp)
                    Spacer(Modifier.width(14.dp))
                    Text(tr("Coins ") + (save.bestCoins[spec.id] ?: 0), color = Color(0xFFFFE08A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(14.dp))
                    for (i in 0 until 3) {
                        Glyph("star", if (i < stars) Color(0xFFFFB84D) else Color(0xFF3A474C), 11.dp)
                        Spacer(Modifier.width(2.dp))
                    }
                    Text(
                        if (attempts == 0) tr("no tries yet") else "$attempts " + tr(if (attempts == 1) "try" else "tries"),
                        color = Color(0xFF9FB2B6), fontSize = 10.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
                when {
                    comingSoon -> Text(tr("This stage is not open yet."),
                        color = Color(0xFFCFE0E4), fontSize = 11.sp, textAlign = TextAlign.Center
                    )
                    !canPlay -> Text(tr("Clear the level before it on the trail first."),
                        color = Color(0xFFCFE0E4), fontSize = 11.sp, textAlign = TextAlign.Center
                    )
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SpringPlay(true, col) {
                            ctl.launchLevel(spec.id)
                            onClose()
                        }
                        if (done && spec.kind == LevelKind.BOSS) {
                            Spacer(Modifier.height(6.dp))
                            NeonButton(tr("REFIGHT BOSS"), Color(0xFFFFB84D), {
                                ctl.launchLevel(spec.id)
                                onClose()
                            }, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                NeonButton(tr("CLOSE"), Color(0xFF9FB2B6), onClose, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun SpringPlay(enabled: Boolean, color: Color, onClick: () -> Unit) {
    val isrc = remember { MutableInteractionSource() }
    val pressed by isrc.collectIsPressedAsState()
    var appear by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appear = true }
    val pop by animateFloatAsState(
        if (appear) 1f else 0.45f,
        spring(dampingRatio = 0.34f, stiffness = 380f), label = "playpop"
    )
    val press by animateFloatAsState(
        if (pressed) 0.94f else 1f,
        spring(dampingRatio = 0.42f, stiffness = 900f), label = "playpress"
    )
    Box(
        Modifier
            .graphicsLayer { scaleX = pop * press; scaleY = pop * press }
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.55f), Color(0xEE0A1418))))
            .border(2.dp, color, RoundedCornerShape(16.dp))
            .clickable(interactionSource = isrc, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 42.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glyph(if (Lang.arabic) "left" else "right", Color(0xFFF2FBFA), 16.dp)
            Spacer(Modifier.width(10.dp))
            Text(tr("PLAY"), color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        }
    }
}
