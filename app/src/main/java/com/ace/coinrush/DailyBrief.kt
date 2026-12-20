package com.ace.coinrush

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 2.4: the DAILY button used to drop you straight into today's stage with no idea what
// modifier, layout or reward was waiting. This card shows it first and starts on tap.
@Composable
fun DailyBrief(ctl: AppController, onClose: () -> Unit) {
    val save = ctl.save
    val today = ctl.todayKey()
    val spec = Daily.specFor(today)
    val mod = Daily.modFor(spec.dailyMod)
    val done = Daily.doneToday(save, today)
    val reward = Daily.rewardForStreak(save.dailyStreak + (if (done) 0 else 1))
    val w = Content.world(spec.world)
    val isrc = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color(0xC7030709))
            .clickable(interactionSource = isrc, indication = null) { onClose() },
        contentAlignment = Alignment.Center
    ) {
        Panel(Modifier.width(440.dp).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("DAILY CHALLENGE"), color = Color(0xFF57E389), fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                Spacer(Modifier.height(4.dp))
                Text(tr("Today: ") + tr(w.name) + "  -  " + tr("layout ") + spec.num + "/7", color = Color(0xFFCFE0E4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xEE0B1519))
                        .border(1.dp, Color(0x6657E389), RoundedCornerShape(8.dp)).padding(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr(mod.name), color = Color(0xFFFFE08A), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Text(tr(mod.desc), color = Color(0xFFCFE0E4), fontSize = 10.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(3.dp))
                        Text(tr("Enemy HP x") + fmt1(spec.hpMul) + "   -   " + tr("Damage ") + spec.dmg, color = Color(0xFF9FB2B6), fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (done) tr("Cleared today. Replay for fun, the reward already counted.")
                    else tr("Reward ") + reward + tr(" coins  -  streak ") + save.dailyStreak + " -> " + (save.dailyStreak + 1),
                    color = if (done) Color(0xFF57E389) else Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(tr("One clear a day keeps the streak. The layout and modifier change every week."), color = Color(0xFF7E9296), fontSize = 9.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    NeonButton(if (done) tr("REPLAY") else tr("START"), Color(0xFF57E389), {
                        onClose()
                        ctl.launchDaily()
                    }, fontSize = 14.sp)
                    NeonButton(tr("BACK"), Color(0xFF9FB2B6), onClose, fontSize = 12.sp)
                }
            }
        }
    }
}
