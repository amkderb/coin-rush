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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ShopScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    val accent = Color(0xFFFFB84D)
    val hero = Content.char(save.character)
    val eqSw = if (save.activeSword < 0 && save.masterSword) Content.sword("master")
        else Content.sword(save.swords.getOrNull(save.activeSword)?.id ?: "ashen")
    Box(Modifier.fillMaxSize()) {
        AmbientBackdrop(Color(0xFF0B0A07), Color(0xFF1B160C), accent, 22)
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "THE FORGE — SHOP",
                    color = Color(0xFFF2FBFA), fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text("COINS", color = Color(0xFF9FB2B6), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("" + save.coins, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                }
            }
            Text(
                "Sword upgrades for " + eqSw.name + " (equipped). Coins come from levels and trials.",
                color = Color(0xFF8FA3A8), fontSize = 10.sp, maxLines = 1
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (u in Content.upgrades) {
                    val tier = Content.upgradeTier(save, u.id)
                    ShopCard(
                        u = u,
                        tier = tier,
                        coins = save.coins,
                        hero = hero,
                        swordId = eqSw.id,
                        swordColor = eqSw.color,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onBuy = {
                            val cur = Content.upgradeTier(save, u.id)
                            val cost = Content.upgradeCost(u, cur)
                            if (cur < Content.MAX_UPG && cost > 0 && save.coins >= cost) {
                                save.coins -= cost
                                Content.upgradeTierSet(save, u.id, cur + 1)
                                ctl.touch()
                            }
                        }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                NeonButton("BACK", Color(0xFF9FB2B6), { ctl.go(Screen.MENU) }, fontSize = 12.sp)
                NeonButton("HUB", Color(0xFFB07CFF), { ctl.go(Screen.HUB) }, fontSize = 12.sp)
                NeonButton("INVENTORY", Color(0xFF9FB2B6), { ctl.go(Screen.INVENTORY) }, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    when (Content.masterRoute(save)) {
                        Content.MasterRoute.LOST -> "Master Sword route: lost"
                        Content.MasterRoute.NORMAL -> "Master Sword route: normal blade"
                        Content.MasterRoute.ENCHANTED -> "Master Sword route: enchanted blade ready"
                        else -> "Master Sword route: open"
                    },
                    color = Color(0xFFB8C6CA), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
fun ShopCard(
    u: Content.UpgradeSpec,
    tier: Int,
    coins: Int,
    hero: CharSpec,
    swordId: String,
    swordColor: Long,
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
    val cost = Content.upgradeCost(u, tier)
    val afford = !maxed && cost > 0 && coins >= cost
    Box(
        modifier = modifier
            .graphicsLayer {
                val sc = 1f + 0.05f * flash
                scaleX = sc
                scaleY = sc
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(col.copy(alpha = 0.14f + 0.30f * flash), Color(0xE60B1519))
                )
            )
            .border(1.5.dp, col.copy(alpha = 0.55f + 0.45f * flash), RoundedCornerShape(16.dp))
            .padding(10.dp)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.minDimension * 0.46f
                    drawCircle(col.copy(alpha = 0.15f + 0.30f * flash), radius = r, center = Offset(size.width * 0.5f, size.height * 0.5f))
                    drawCircle(col.copy(alpha = 0.35f + 0.4f * flash), radius = r, center = Offset(size.width * 0.5f, size.height * 0.5f), style = Stroke(1.8f))
                }
                SwordArt(swordId, c(swordColor), Modifier.fillMaxSize().padding(6.dp))
            }
            Spacer(Modifier.height(3.dp))
            Text(u.name, color = col, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1)
            Text(
                u.stat + "  ·  TIER " + tier + " / " + Content.MAX_UPG,
                color = Color(0xFF9FB2B6), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1
            )
            Spacer(Modifier.height(3.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until Content.MAX_UPG) {
                    Box(
                        Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(3.dp))
                            .background(if (i < tier) col else Color(0xFF223034))
                            .border(0.8.dp, if (i < tier) col else Color(0xFF344448), RoundedCornerShape(3.dp))
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                Content.upgradeEffectLine(u.id, tier, hero),
                color = Color(0xFFF2FBFA), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, maxLines = 2
            )
            if (maxed) {
                Box(
                    Modifier.padding(top = 3.dp).clip(RoundedCornerShape(7.dp))
                        .background(Color(0x33FFE08A)).border(1.dp, Color(0xFFFFE08A), RoundedCornerShape(7.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("MAXED", color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    Content.upgradeNextLine(u.id, tier, hero),
                    color = col, fontSize = 10.sp,
                    textAlign = TextAlign.Center, maxLines = 1
                )
            }
            Text(
                u.blurb,
                color = Color(0xFF8FA3A8), fontSize = 8.sp, lineHeight = 10.sp,
                textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.height(4.dp))
            if (maxed) {
                Text("All tiers forged", color = Color(0xFFFFE08A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            } else {
                NeonButton(
                    "BUY  " + cost,
                    if (afford) col else Color(0xFF4A5A5E),
                    onBuy,
                    Modifier.fillMaxWidth(),
                    enabled = afford,
                    fontSize = 12.sp
                )
                if (!afford) {
                    Text(
                        "Need " + (cost - coins) + " more coins",
                        color = Color(0xFFFF7A8A), fontSize = 9.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SwordPreview(color: Color, tier: Int, flash: Float, modifier: Modifier = Modifier) {
    val trans = rememberInfiniteTransition(label = "swordPrev")
    val t by trans.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart), label = "t"
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val phase = t * 2f * PI.toFloat()
        val sway = sin(phase) * 0.09f
        val bob = sin(phase + 1f) * 2.5f
        val glowR = w * 0.22f * (1f + 0.10f * flash + 0.03f * sin(phase))
        drawCircle(color.copy(alpha = 0.14f + 0.30f * flash), radius = glowR, center = Offset(cx, cy))
        drawCircle(color.copy(alpha = 0.34f + 0.46f * flash), radius = glowR, center = Offset(cx, cy), style = Stroke(1.8f))
        val ang = -0.62f + sway
        val dx = cos(ang)
        val dy = sin(ang)
        val len = h * 0.34f
        val nx = -dy
        val ny = dx
        val bw = 4f + tier * 0.7f
        val tipX = cx + dx * len + bob * 0.2f
        val tipY = cy + dy * len + bob
        val midX = cx + dx * len * 0.28f
        val midY = cy + dy * len * 0.28f + bob
        val hiltX = cx - dx * len * 0.5f
        val hiltY = cy - dy * len * 0.5f + bob
        val blade = Path()
        blade.moveTo(tipX, tipY)
        blade.lineTo(midX + nx * bw, midY + ny * bw)
        blade.lineTo(hiltX + nx * bw, hiltY + ny * bw)
        blade.lineTo(hiltX - nx * bw, hiltY - ny * bw)
        blade.lineTo(midX - nx * bw, midY - ny * bw)
        blade.close()
        drawPath(blade, Color(0xFFE9F5F7))
        drawPath(blade, color.copy(alpha = 0.92f), style = Stroke(1.5f))
        drawLine(
            color,
            Offset(hiltX, hiltY),
            Offset(tipX - dx * len * 0.14f, tipY - dy * len * 0.14f),
            strokeWidth = 1.4f, cap = StrokeCap.Round
        )
        val guardX = hiltX
        val guardY = hiltY
        drawLine(
            Color(0xFFDDE6EA),
            Offset(guardX + nx * 9f, guardY + ny * 9f),
            Offset(guardX - nx * 9f, guardY - ny * 9f),
            strokeWidth = 3.6f, cap = StrokeCap.Round
        )
        drawLine(
            color,
            Offset(guardX, guardY),
            Offset(guardX - dx * len * 0.2f, guardY - dy * len * 0.2f),
            strokeWidth = 3.6f, cap = StrokeCap.Round
        )
        drawCircle(color, 3.2f, Offset(guardX - dx * len * 0.24f, guardY - dy * len * 0.24f))
        val n = Content.MAX_UPG
        val gap = w * 0.1f
        val startX = cx - gap * (n - 1) * 0.5f
        val sy = h * 0.9f
        for (i in 0 until n) {
            val on = i < tier
            val sx = startX + i * gap
            if (on) {
                drawCircle(color.copy(alpha = 0.25f + 0.35f * flash), radius = 7f, center = Offset(sx, sy))
                drawStar(sx, sy, 6.5f, color)
            } else {
                drawStar(sx, sy, 5.5f, Color(0xFF2A3438))
            }
        }
    }
}
