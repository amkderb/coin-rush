package com.ace.coinrush

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun fmtTimeStr(secs: Int): String {
    val m = secs / 60
    val s = secs % 60
    return m.toString() + ":" + (if (s < 10) "0" else "") + s
}

// 2.20: lifetime play time reads as 1h 30m, 5m 30s or 20s.
fun fmtPlayTime(secs: Int): String {
    val t = if (secs < 0) 0 else secs
    val h = t / 3600
    val m = (t % 3600) / 60
    val s = t % 60
    return if (h > 0) h.toString() + "h " + (if (m < 10) "0" else "") + m + "m"
    else if (m > 0) m.toString() + "m " + (if (s < 10) "0" else "") + s + "s"
    else s.toString() + "s"
}

// 2.3 local leaderboards: best time, best score and best combo for every stage you have
// touched, plus your own past daily runs (newest first) with their score and combo.
@Composable
fun RecordsScreen(ctl: AppController) {
    val v = ctl.version
    val save = ctl.save
    SubScreenFrame(tr("RECORDS"), Color(0xFF35E0C8), { ctl.go(Screen.MENU) }) {
        // 2.4: overall totals above the per-stage list
        val cleared50 = (1..50).count { it in save.completed }
        val starSum = (1..50).sumOf { save.starsOf(it) }
        val tries = save.attempts.values.sum()
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xDD0B1519))
                .border(1.dp, Color(0x8835E0C8), RoundedCornerShape(8.dp)).padding(10.dp)
        ) {
            Text(tr("OVERALL"), color = Color(0xFF35E0C8), fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(3.dp))
            Text(
                tr("STAGES CLEARED ") + cleared50 + "/50   -   " + tr("STARS ") + starSum + "/150" +
                    (if (save.finalCleared) "   -   " + tr("FINAL CLEARED") else ""),
                color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
            Text(
                tr("TRIES ") + tries + "   -   " + tr("FOES SLAIN ") + save.totalKills + "   -   " + tr("DAILY STREAK ") + save.dailyStreak + "   -   " + tr("DAILY RUNS ") + save.dailyLog.size,
                color = Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
            Text(
                tr("ENDLESS BEST ") + save.endlessDepth + " (" + endlessRank(save.endlessDepth) + ")" +
                    "   -   " + tr("ACHIEVEMENTS ") + save.unlockedAch.size + "/" + Achievements.list.size +
                    "   -   " + tr("BESTIARY ") + EnemyKind.all.count { save.seenEnemies.contains(it.key()) } + "/" + EnemyKind.all.size,
                color = Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
            Text(
                tr("TIME PLAYED ") + ltr(fmtPlayTime(save.playSeconds)) +
                    "   -   " + tr("DEATHS ") + save.totalDeaths,
                color = Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // 2.17: share a short plain-text card of these records through the phone's share sheet.
            NeonButton(tr("SHARE RECORDS"), Color(0xFF56B4E9), {
                if (!ctl.shareRecords()) ctl.notifyToast(tr("NOTHING TO SHARE YET"))
            }, fontSize = 10.sp)
            Text(tr("Stars: 3 = cleared on the first try, 2 = in 2-3 tries, 1 = in 4 or more."), color = Color(0xFF7E9296), fontSize = 9.sp, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(2.dp))
        var any = false
        for (id in (1..50) + (101..105)) {
            val att = save.attempts[id] ?: 0
            val comp = id in save.completed
            if (att <= 0 && !comp) continue
            any = true
            val spec = MapContent.level(id)
            val time = save.bestTimes[id]
            val score = save.bestScores[id] ?: 0
            val combo = save.bestCombos[id] ?: 0
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xDD0B1519))
                    .border(1.dp, Color(0x4435E0C8), RoundedCornerShape(8.dp)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (Lang.arabic) tr(spec.title) + "  " + ltr(tr(MapContent.stageLabel(spec)))
                        else tr(MapContent.stageLabel(spec)) + "  " + tr(spec.title),
                        color = if (comp) Color(0xFF9FF7EA) else Color(0xFFE8F4F3), fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1
                    )
                    Text(
                        tr("BEST TIME") + " " + ltr(if (time != null && time > 0f) fmtTimeStr(time.toInt()) else "-") +
                            "   " + tr("BEST SCORE") + " " + ltr(score.toString()) +
                            "   " + tr("BEST COMBO") + " " + ltr("x" + combo),
                        color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    val st = save.starsOf(id)
                    if (comp) {
                        Text("\u2605".repeat(st) + "\u2606".repeat(3 - st), color = Color(0xFFFFE08A), fontSize = 12.sp)
                    } else {
                        Text(tr("NOT CLEARED"), color = Color(0xFF8FA3A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(tr("ATTEMPTS") + " " + ltr(att.toString()), color = Color(0xFF7E9296), fontSize = 9.sp)
                }
            }
        }
        if (!any) {
            Text(tr("No records yet."), color = Color(0xFF7E9296), fontSize = 11.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(tr("DAILY RUNS"), color = Color(0xFF57E389), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        if (save.dailyLog.isEmpty()) {
            Text(tr("No runs yet."), color = Color(0xFF7E9296), fontSize = 11.sp)
        }
        for (line in save.dailyLog) {
            val p = line.split("|")
            if (p.size < 4) continue
            // 2.18: a daily run reads Today / Yesterday instead of a raw 2026-12-21 key
            val todayKey = ctl.todayKey()
            val yKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86400000L))
            val dayLabel = when (p[0]) {
                todayKey -> tr("Today")
                yKey -> tr("Yesterday")
                else -> p[0]
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xAA0B1519)).padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(dayLabel, color = Color(0xFFCFE0E4), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(tr("SCORE") + " " + ltr(p[1]) + "   " + tr("TIME") + " " + ltr(fmtTimeStr(p[2].toIntOrNull() ?: 0)) + "   " + tr("COMBO") + " " + ltr("x" + p[3]), color = Color(0xFFFFE08A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
