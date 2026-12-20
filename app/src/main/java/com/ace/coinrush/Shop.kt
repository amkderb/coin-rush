package com.ace.coinrush

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A blocky blade for the forge cards, drawn from rectangles so it matches the tiles.
fun DrawScope.drawPixelSword(id: String, col: Color, cx: Float, cy: Float, r: Float) {
    val u = r / 8f
    drawRect(col.copy(alpha = 0.18f), Offset(cx - r, cy - r), Size(r * 2f, r * 2f))
    drawRect(Color(0xFFDDE6EA), Offset(cx - u, cy - r * 0.95f), Size(u * 2f, r * 1.3f))
    drawRect(col, Offset(cx - u * 0.5f, cy - r * 0.95f), Size(u, r * 1.3f))
    drawRect(Color(0xFFDDE6EA), Offset(cx - u * 0.5f, cy - r * 1.25f), Size(u, u * 1.4f))
    drawRect(Color(0xFF1B2A2E), Offset(cx - u * 2.6f, cy + r * 0.35f), Size(u * 5.2f, u * 1.1f))
    drawRect(col, Offset(cx - u * 2.6f, cy + r * 0.35f), Size(u * 5.2f, u * 0.5f))
    drawRect(Color(0xFF2E1A12), Offset(cx - u * 0.8f, cy + r * 0.5f), Size(u * 1.6f, u * 2.6f))
    drawRect(col.copy(alpha = 0.7f), Offset(cx - u * 0.8f, cy + r * 0.5f), Size(u * 0.6f, u * 2.6f))
    if (id == "master") {
        drawRect(Color(0xFFFFE08A), Offset(cx - u * 1.2f, cy - r * 0.55f), Size(u * 2.4f, u * 1.2f))
    }
    if (id == "shadow") {
        drawRect(col.copy(alpha = 0.40f), Offset(cx - u * 3.2f, cy - r * 0.7f), Size(u * 6.4f, u * 0.6f))
    }
}

@Composable
fun ShopScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val accent = Color(0xFFFFB84D)
    val hero = Content.char(save.character)
    val swordId = save.activeSwordId()
    // 2.8: forge any blade you hold without leaving the shop (it used to follow the equipped
    // sword only, so upgrading the Forest Blade meant a trip to the Inventory and back).
    var pick by remember { mutableStateOf(swordId) }
    val held = save.swords.map { it.id }
    val shopId = if (pick in held) pick else swordId
    val sw = Content.sword(shopId)
    val tracks = Swords.tracksOf(shopId)
    val ready = Swords.masterReady(save)
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF0B0A07), Color(0xFF1B160C), accent, 22)
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("THE FORGE  -  SHOP"),
                    color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1, softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(tr("COINS"), color = Color(0xFF9FB2B6), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(tr("") + save.coins, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1, softWrap = false)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr(sw.name).uppercase() + "  [" + tr(Swords.elemOf(shopId).label) + "]",
                    color = c(sw.color), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.weight(1f))
                Text(Swords.trackLine(save, shopId), color = Color(0xFF8FA3A8), fontSize = 10.sp, maxLines = 1)
            }
            if (held.size > 1) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                    Text(tr("BLADE"), color = Color(0xFF7E9296), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    for (bid in held) {
                        val bsw = Content.sword(bid)
                        val on = bid == shopId
                        val bc = c(bsw.color)
                        Box(
                            Modifier.clip(RoundedCornerShape(4.dp))
                                .background(if (on) bc.copy(alpha = 0.30f) else Color(0xCC0A1418))
                                .border(if (on) 2.dp else 1.dp, if (on) bc else Color(0x44506A70), RoundedCornerShape(4.dp))
                                .clickable { Sound.play("click"); pick = bid }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(tr(bsw.name), color = if (on) bc else Color(0xFFCFE0E4), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (tid in tracks) {
                    val u = Swords.track(tid)
                    if (u != null) {
                        ShopCard(
                            u = u,
                            swordId = shopId,
                            tier = Swords.tierOf(save, shopId, tid),
                            coins = save.coins,
                            hero = hero,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onBuy = {
                                if (Swords.buy(save, shopId, tid)) ctl.touch()
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                NeonButton(tr("BACK"), Color(0xFF9FB2B6), { ctl.go(Screen.MENU) }, fontSize = 12.sp)
                NeonButton(tr("HUB"), Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, fontSize = 12.sp)
                NeonButton(tr("INVENTORY"), Color(0xFF9FB2B6), { ctl.go(Screen.INVENTORY) }, fontSize = 12.sp)
                if (ready) {
                    NeonButton(tr("MERGE THE FIVE"), Color(0xFFFFE08A), {
                        if (ctl.mergeMasterSword()) {
                            Sound.play("merge")
                            ctl.notifyToast(tr("MASTER SWORD FORGED"))
                            ctl.go(Screen.INVENTORY)
                        }
                    }, fontSize = 12.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    when {
                        save.masterSword -> tr("Master Sword forged: its tracks show the best tier of all five blades")
                        ready -> tr("All five blades held. Merge them into the Master Sword.")
                        else -> tr("Upgrades are per sword. Buy them on the blade you fight with.")
                    },
                    color = Color(0xFFB8C6CA), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ShopCard(
    u: Swords.Track,
    swordId: String,
    tier: Int,
    coins: Int,
    hero: CharSpec,
    modifier: Modifier = Modifier,
    onBuy: () -> Unit
) {
    val col = c(u.color)
    val pulse = remember { Animatable(0f) }
    var seenTier by remember { mutableIntStateOf(tier) }
    LaunchedEffect(tier) {
        if (tier > seenTier) {
            pulse.snapTo(1f)
            pulse.animateTo(0f, tween(480, easing = FastOutSlowInEasing))
        }
        seenTier = tier
    }
    val flash = pulse.value
    val maxed = tier >= Content.MAX_UPG
    val cost = if (maxed) -1 else u.costs.getOrElse(tier) { -1 }
    val afford = !maxed && cost > 0 && coins >= cost
    Box(
        modifier = modifier
            .graphicsLayer {
                val sc = 1f + 0.04f * flash
                scaleX = sc
                scaleY = sc
            }
            .background(Color(0xE60B1519), PX_CORNER)
            .border((if (flash > 0.1f) 3.dp else 2.dp), col.copy(alpha = 0.55f + 0.45f * flash), PX_CORNER)
            .padding(10.dp)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.minDimension * 0.40f
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    pxFrame(cx - r, cy - r, r * 2f, r * 2f, col.copy(alpha = 0.75f), Color.Transparent, 3f)
                    drawPixelSword(swordId, col, cx, cy, r * 0.82f)
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(tr(u.name), color = col, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, maxLines = 1)
            Text(
                tr(u.stat) + tr("  TIER ") + tier + "/" + Content.MAX_UPG,
                color = Color(0xFF9FB2B6), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1
            )
            Spacer(Modifier.height(3.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (i in 0 until Content.MAX_UPG) {
                    Box(
                        Modifier.weight(1f).height(9.dp)
                            .background(if (i < tier) col else Color(0xFF223034), PX_CORNER)
                            .border(1.dp, if (i < tier) col else Color(0xFF344448), PX_CORNER)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                Swords.effectLine(u.id, tier, hero),
                color = Color(0xFFF2FBFA), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, maxLines = 2
            )
            if (maxed) {
                Box(
                    Modifier.padding(top = 3.dp)
                        .background(Color(0x33FFE08A), PX_CORNER)
                        .border(2.dp, Color(0xFFFFE08A), PX_CORNER)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(tr("MAXED"), color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                tr(u.blurb),
                color = Color(0xFF8FA3A8), fontSize = 8.sp, lineHeight = 10.sp,
                textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(4.dp))
            if (maxed) {
                Text(tr("All tiers forged"), color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            } else {
                NeonButton(tr("BUY  ") + cost,
                    if (afford) col else Color(0xFF4A5A5E),
                    onBuy,
                    Modifier.fillMaxWidth(),
                    enabled = afford,
                    fontSize = 12.sp
                )
                if (!afford) {
                    Text(tr("Need ") + (cost - coins) + tr(" more coins"),
                        color = Color(0xFFFF7A8A), fontSize = 9.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
