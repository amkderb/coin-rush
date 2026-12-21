package com.ace.coinrush

import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject

object SaveStore {
    private const val PREFS = "coinrush_save"
    private const val KEY = "data"

    fun activeSlot(ctx: Context): Int = try {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("active_slot", 0).coerceIn(0, 2)
    } catch (e: Exception) {
        0
    }

    fun setActiveSlot(ctx: Context, slot: Int) {
        try {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("active_slot", slot.coerceIn(0, 2)).apply()
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun keyFor(slot: Int): String = if (slot <= 0) KEY else "data_p" + slot

    private fun intSet(j: JSONObject, name: String): MutableSet<Int> {
        val out = mutableSetOf<Int>()
        val a = j.optJSONArray(name) ?: return out
        for (i in 0 until a.length()) out.add(a.optInt(i, 0))
        return out
    }

    private fun strSet(j: JSONObject, name: String): MutableSet<String> {
        val out = mutableSetOf<String>()
        val a = j.optJSONArray(name) ?: return out
        for (i in 0 until a.length()) out.add(a.optString(i, ""))
        return out
    }

    fun loadSlot(ctx: Context, slot: Int): SaveData {
        val raw = try {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(keyFor(slot), null)
        } catch (e: Exception) {
            null
        }
        if (raw.isNullOrEmpty()) return SaveData()
        return parse(raw)
    }

    fun load(ctx: Context): SaveData = loadSlot(ctx, activeSlot(ctx))

    fun parse(raw: String): SaveData {
        val d = SaveData()
        try {
            val j = JSONObject(raw)
            d.character = j.optString("character", "shadow")
            d.charChosen = j.optBoolean("charChosen", false)
            d.unlockedLevel = j.optInt("unlockedLevel", 1).coerceIn(1, 50)
            d.completed.addAll(intSet(j, "completed"))
            d.coins = j.optInt("coins", 0).coerceAtLeast(0)
            d.keys = j.optInt("keys", 0).coerceIn(0, 5)
            d.keysMask = j.optInt("keysMask", 0) and 0x1F
            val sw = j.optJSONArray("swords")
            if (sw != null && sw.length() > 0) {
                d.swords.clear()
                for (i in 0 until sw.length()) {
                    val o = sw.optJSONObject(i) ?: continue
                    val id = Content.migrateSwordId(o.optString("id", "ashen"))
                    if (Content.swords.none { it.id == id }) continue
                    if (d.swords.any { it.id == id }) continue
                    d.swords.add(SwordInst(id, o.optInt("tier", 0)))
                }
            }
            if (d.swords.isEmpty()) d.swords.add(SwordInst("ashen", 0))
            if (d.swords.none { it.id == "ashen" }) d.swords.add(0, SwordInst("ashen", 0))
            val storedSword = j.optInt("activeSword", 0)
            val masterOwned = j.optBoolean("masterSword", false)
            d.activeSword = storedSword.coerceIn(if (masterOwned) -1 else 0, maxOf(0, d.swords.size - 1))
            d.discardedOld = j.optBoolean("discardedOld", false)
            d.loginCount = j.optInt("loginCount", 0)
            d.lastLogin = j.optString("lastLogin", "")
            d.todayLogins = j.optInt("todayLogins", 0).coerceIn(0, 6)
            d.mythicAt = j.optInt("mythicAt", 0)
            d.mythicReady = j.optBoolean("mythicReady", false)
            d.activeQuest = j.optString("activeQuest", "")
            d.questProgress = j.optInt("questProgress", 0).coerceAtLeast(0)
            d.doneQuests.addAll(strSet(j, "doneQuests"))
            val loadedRelics = strSet(j, "relics")
            for (r in loadedRelics) {
                val canon = Relics.canonicalRelicName(r)
                if (canon != null && canon !in d.relics && d.relics.size < Relics.list.size) d.relics.add(canon)
            }
            d.equippedRelic = j.optString("equippedRelic", "")
            if (d.equippedRelic.isNotEmpty()) {
                val ce = Relics.canonicalRelicName(d.equippedRelic)
                d.equippedRelic = if (ce != null && ce in d.relics) ce else ""
            }
            if (d.equippedRelic.isEmpty() && d.relics.isNotEmpty()) d.equippedRelic = d.relics[0]
            d.claimQuest = j.optString("claimQuest", "")
            if (d.claimQuest.isNotEmpty() && Content.questById(d.claimQuest) == null) d.claimQuest = ""
            d.seenSwordCuts.addAll(intSet(j, "seenSwordCuts"))
            for (w in 0..4) {
                if (w !in d.seenSwordCuts) continue
                val sid = Content.swordForWorld(w).id
                if (sid == "ashen") continue
                if (d.swords.any { it.id == sid }) continue
                if (d.discardedOld || d.swords.size >= 5) continue
                d.swords.add(SwordInst(sid, 0))
                d.seenSwordCuts.remove(w)
            }
            d.bonusHp = j.optInt("bonusHp", 0).coerceIn(0, 400)
            d.bonusDmg = j.optDouble("bonusDmg", 0.0).toFloat().coerceIn(0f, 2f)
            d.seenIntro = j.optBoolean("seenIntro", false)
            d.totalKills = j.optInt("totalKills", 0)
            d.playSeconds = j.optInt("playSeconds", 0).coerceAtLeast(0)
            d.totalDeaths = j.optInt("totalDeaths", 0).coerceAtLeast(0)
            val upgObj = j.optJSONObject("upg")
            if (upgObj != null) {
                val keys = upgObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = upgObj.optInt(k, 0).coerceIn(0, Content.MAX_UPG)
                    if (v > 0 && k.contains(":")) d.upg[k] = v
                }
            }
            if (d.upg.isEmpty()) {
                // old saves kept three global tracks: they now belong to the Ashen Fang
                val legacyEdge = maxOf(
                    j.optInt("upgDmg", 0),
                    d.swords.maxOfOrNull { it.tier } ?: 0
                ).coerceIn(0, Content.MAX_UPG)
                val legacySpd = j.optInt("upgSpd", 0).coerceIn(0, Content.MAX_UPG)
                val legacyRng = j.optInt("upgRng", 0).coerceIn(0, Content.MAX_UPG)
                if (legacyEdge > 0) d.setTier("ashen", "edge", legacyEdge)
                if (legacySpd > 0) d.setTier("ashen", "draw", legacySpd)
                if (legacyRng > 0) d.setTier("ashen", "reach", legacyRng)
            }
            val att = j.optJSONObject("attempts")
            if (att != null) {
                val keys = att.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lid = k.toIntOrNull()
                    if (lid != null && lid > 0) d.attempts[lid] = att.optInt(k, 0).coerceIn(0, 9999)
                }
            }
            val bc = j.optJSONObject("bestCoins")
            if (bc != null) {
                val keys = bc.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lid = k.toIntOrNull()
                    if (lid != null && lid > 0) d.bestCoins[lid] = bc.optInt(k, 0).coerceAtLeast(0)
                }
            }
            val bt = j.optJSONObject("bestTimes")
            if (bt != null) {
                val keys = bt.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lid = k.toIntOrNull()
                    if (lid != null && lid > 0) d.bestTimes[lid] = bt.optDouble(k, 0.0).toFloat()
                }
            }
            d.seenIntros.addAll(intSet(j, "seenIntros"))
            d.seenBossIntros.addAll(intSet(j, "seenBossIntros"))
            if (d.seenIntro) d.seenIntros.add(0)
            if (10 in d.completed) d.seenBossIntros.add(0)
            d.betrayalSeen = j.optBoolean("betrayalSeen", false)
            d.betrayalPending = j.optBoolean("betrayalPending", false)
            d.finalCleared = j.optBoolean("finalCleared", false)
            d.endingSeen = j.optBoolean("endingSeen", false)
            d.endingPending = j.optBoolean("endingPending", false)
            // 2.21: VESPER's betrayal moved from World IV level 5 (id 35) to World III level 5
            // (id 25). A save that already cleared 25 or anything past it (World III, IV, V or
            // the final gate) without seeing the scene gets it queued once here, so the move
            // can never cost an older save the betrayal. Saves inside the NG+ reset keep the
            // clean slate because their completed set starts again from level 1.
            if (!d.betrayalSeen && !d.betrayalPending) {
                val pastWorldIII = (25..50).any { it in d.completed } || d.finalCleared
                if (pastWorldIII) d.betrayalPending = true
            }
            d.masterSword = j.optBoolean("masterSword", false)
            d.masterEnchanted = j.optBoolean("masterEnchanted", false)
            d.endlessDepth = j.optInt("endlessDepth", 0).coerceAtLeast(0)
            d.lastLevel = j.optInt("lastLevel", 0).coerceAtLeast(0)
            d.soundOn = j.optBoolean("soundOn", true)
            d.musicOn = j.optBoolean("musicOn", true)
            d.leftHanded = j.optBoolean("leftHanded", false)
            d.btnScale = j.optDouble("btnScale", 1.0).toFloat().coerceIn(0.8f, 1.3f)
            d.vibrate = j.optBoolean("vibrate", true)
            d.reduceFlash = j.optBoolean("reduceFlash", false)
            d.tutorialDone = j.optBoolean("tutorialDone", false)
            val bs = j.optJSONObject("bestScores")
            if (bs != null) {
                val keys = bs.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lid = k.toIntOrNull()
                    if (lid != null) d.bestScores[lid] = bs.optInt(k, 0).coerceAtLeast(0)
                }
            }
            d.seenEnemies.addAll(strSet(j, "seenEnemies"))
            d.unlockedAch.addAll(strSet(j, "unlockedAch"))
            d.dailyDate = j.optString("dailyDate", "")
            d.dailyStreak = j.optInt("dailyStreak", 0).coerceAtLeast(0)
            d.dailyLastClear = j.optString("dailyLastClear", "")
            d.weeklyKey = j.optString("weeklyKey", "")
            d.weeklyKills = j.optInt("weeklyKills", 0).coerceAtLeast(0)
            d.weeklyClaimed = j.optBoolean("weeklyClaimed", false)
            d.flagHitlessBoss = j.optBoolean("flagHitlessBoss", false)
            d.flagCombo5 = j.optBoolean("flagCombo5", false)
            d.ngPlus = j.optBoolean("ngPlus", false)
            val ngd = j.optString("ngDifficulty", "normal")
            d.ngDifficulty = if (NgPlus.isValid(ngd)) ngd else "normal"
            d.sfxVol = j.optDouble("sfxVol", 1.0).toFloat().coerceIn(0f, 1f)
            d.musicVol = j.optDouble("musicVol", 1.0).toFloat().coerceIn(0f, 1f)
            d.colorBlind = j.optBoolean("colorBlind", false)
            d.assistMode = j.optBoolean("assistMode", false)
            d.shakeScale = j.optDouble("shakeScale", 1.0).toFloat().coerceIn(0f, 1.5f)
            val lg = j.optString("lang", "en")
            d.lang = if (lg == "ar") "ar" else "en"
            val bco = j.optJSONObject("bestCombos")
            if (bco != null) {
                val keys = bco.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val lid = k.toIntOrNull()
                    if (lid != null) d.bestCombos[lid] = bco.optInt(k, 0).coerceAtLeast(0)
                }
            }
            val dl = j.optJSONArray("dailyLog")
            if (dl != null) {
                for (i in 0 until dl.length()) {
                    val e = dl.optString(i, "")
                    if (e.isNotEmpty()) d.dailyLog.add(e)
                }
            }
            d.ctrlJump = j.optInt("ctrlJump", 96)
            d.ctrlAttack = j.optInt("ctrlAttack", 99)
            d.ctrlSprint = j.optInt("ctrlSprint", 97)
            d.ctrlPause = j.optInt("ctrlPause", 108)
            d.ctrlLeft = j.optInt("ctrlLeft", 21)
            d.ctrlRight = j.optInt("ctrlRight", 22)
            d.ctrlArt = j.optInt("ctrlArt", 100)
        } catch (e: Exception) {
            return SaveData()
        }
        return d
    }

    fun save(ctx: Context, d: SaveData) {
        saveSlot(ctx, activeSlot(ctx), d)
    }

    fun saveSlot(ctx: Context, slot: Int, d: SaveData) {
        try {
            val j = JSONObject()
            j.put("character", d.character)
            j.put("charChosen", d.charChosen)
            j.put("unlockedLevel", d.unlockedLevel)
            val comp = JSONArray()
            for (v in d.completed) comp.put(v)
            j.put("completed", comp)
            j.put("coins", d.coins)
            j.put("keys", d.keys)
            j.put("keysMask", d.keysMask)
            val sw = JSONArray()
            for (s in d.swords) {
                val o = JSONObject()
                o.put("id", s.id)
                o.put("tier", s.tier)
                sw.put(o)
            }
            j.put("swords", sw)
            j.put("activeSword", d.activeSword)
            j.put("discardedOld", d.discardedOld)
            j.put("loginCount", d.loginCount)
            j.put("lastLogin", d.lastLogin)
            j.put("todayLogins", d.todayLogins)
            j.put("mythicAt", d.mythicAt)
            j.put("mythicReady", d.mythicReady)
            j.put("activeQuest", d.activeQuest)
            j.put("questProgress", d.questProgress)
            val dq = JSONArray()
            for (q in d.doneQuests) dq.put(q)
            j.put("doneQuests", dq)
            val rel = JSONArray()
            for (r in d.relics) rel.put(r)
            j.put("relics", rel)
            j.put("equippedRelic", d.equippedRelic)
            j.put("claimQuest", d.claimQuest)
            val ssc = JSONArray()
            for (v in d.seenSwordCuts) ssc.put(v)
            j.put("seenSwordCuts", ssc)
            j.put("bonusHp", d.bonusHp)
            j.put("bonusDmg", d.bonusDmg.toDouble())
            j.put("seenIntro", d.seenIntro)
            j.put("totalKills", d.totalKills)
            j.put("playSeconds", d.playSeconds)
            j.put("totalDeaths", d.totalDeaths)
            val upgObj = JSONObject()
            for ((k, v) in d.upg) if (v > 0) upgObj.put(k, v)
            j.put("upg", upgObj)
            val att = JSONObject()
            for (e in d.attempts) att.put(e.key.toString(), e.value)
            j.put("attempts", att)
            val bc = JSONObject()
            for (e in d.bestCoins) bc.put(e.key.toString(), e.value)
            j.put("bestCoins", bc)
            val bt = JSONObject()
            for (e in d.bestTimes) bt.put(e.key.toString(), e.value.toDouble())
            j.put("bestTimes", bt)
            val si = JSONArray()
            for (v in d.seenIntros) si.put(v)
            j.put("seenIntros", si)
            val sb = JSONArray()
            for (v in d.seenBossIntros) sb.put(v)
            j.put("seenBossIntros", sb)
            j.put("betrayalSeen", d.betrayalSeen)
            j.put("betrayalPending", d.betrayalPending)
            j.put("finalCleared", d.finalCleared)
            j.put("endingSeen", d.endingSeen)
            j.put("endingPending", d.endingPending)
            j.put("masterSword", d.masterSword)
            j.put("masterEnchanted", d.masterEnchanted)
            j.put("endlessDepth", d.endlessDepth)
            j.put("lastLevel", d.lastLevel)
            j.put("soundOn", d.soundOn)
            j.put("musicOn", d.musicOn)
            j.put("leftHanded", d.leftHanded)
            j.put("btnScale", d.btnScale.toDouble())
            j.put("vibrate", d.vibrate)
            j.put("reduceFlash", d.reduceFlash)
            j.put("tutorialDone", d.tutorialDone)
            val bsOut = JSONObject()
            for (e in d.bestScores) bsOut.put(e.key.toString(), e.value)
            j.put("bestScores", bsOut)
            val se = JSONArray()
            for (v in d.seenEnemies) se.put(v)
            j.put("seenEnemies", se)
            val ua = JSONArray()
            for (v in d.unlockedAch) ua.put(v)
            j.put("unlockedAch", ua)
            j.put("dailyDate", d.dailyDate)
            j.put("dailyStreak", d.dailyStreak)
            j.put("dailyLastClear", d.dailyLastClear)
            j.put("weeklyKey", d.weeklyKey)
            j.put("weeklyKills", d.weeklyKills)
            j.put("weeklyClaimed", d.weeklyClaimed)
            j.put("flagHitlessBoss", d.flagHitlessBoss)
            j.put("flagCombo5", d.flagCombo5)
            j.put("ngPlus", d.ngPlus)
            j.put("ngDifficulty", d.ngDifficulty)
            j.put("sfxVol", d.sfxVol.toDouble())
            j.put("musicVol", d.musicVol.toDouble())
            j.put("colorBlind", d.colorBlind)
            j.put("assistMode", d.assistMode)
            j.put("shakeScale", d.shakeScale.toDouble())
            j.put("lang", d.lang)
            val bcoOut = JSONObject()
            for (e in d.bestCombos) bcoOut.put(e.key.toString(), e.value)
            j.put("bestCombos", bcoOut)
            val dlOut = JSONArray()
            for (e in d.dailyLog) dlOut.put(e)
            j.put("dailyLog", dlOut)
            j.put("ctrlJump", d.ctrlJump)
            j.put("ctrlAttack", d.ctrlAttack)
            j.put("ctrlSprint", d.ctrlSprint)
            j.put("ctrlPause", d.ctrlPause)
            j.put("ctrlLeft", d.ctrlLeft)
            j.put("ctrlRight", d.ctrlRight)
            j.put("ctrlArt", d.ctrlArt)
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(keyFor(slot), j.toString()).apply()
        } catch (e: Exception) {
            // ignore write errors
        }
    }

    fun clearSlot(ctx: Context, slot: Int) {
        try {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(keyFor(slot)).apply()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun clear(ctx: Context) {
        clearSlot(ctx, activeSlot(ctx))
    }

    // Export / import to a file in the app's own storage (no cloud, no permissions).
    private fun exportFile(ctx: Context, slot: Int): java.io.File {
        val dir = java.io.File(ctx.filesDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return java.io.File(dir, "coinrush_slot" + (slot + 1) + ".json")
    }

    fun exportSlot(ctx: Context, slot: Int): String {
        try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(keyFor(slot), null) ?: return ""
            val f = exportFile(ctx, slot)
            f.writeText(raw)
            return f.name
        } catch (e: Exception) {
            return ""
        }
    }

    fun importSlot(ctx: Context, slot: Int): Boolean {
        try {
            val f = exportFile(ctx, slot)
            if (!f.exists()) return false
            val raw = f.readText()
            if (raw.isEmpty()) return false
            val j = JSONObject(raw)
            if (!j.has("character")) return false
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(keyFor(slot), raw).apply()
            return true
        } catch (e: Exception) {
            return false
        }
    }

    // 2.11: a backup that can leave the phone and come back: share sheet or clipboard.
    fun shareSlot(ctx: Context, slot: Int): Boolean {
        return try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(keyFor(slot), null)
            if (raw.isNullOrEmpty()) return false
            val i = Intent(Intent.ACTION_SEND)
            i.type = "text/plain"
            i.putExtra(Intent.EXTRA_SUBJECT, "Coin Rush backup slot " + (slot + 1))
            i.putExtra(Intent.EXTRA_TEXT, raw)
            val chooser = Intent.createChooser(i, "Coin Rush backup")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(chooser)
            true
        } catch (e: Exception) {
            false
        }
    }

    // 2.17: plain-text share sheet (records card).
    fun shareText(ctx: Context, subject: String, body: String): Boolean {
        return try {
            val i = Intent(Intent.ACTION_SEND)
            i.type = "text/plain"
            i.putExtra(Intent.EXTRA_SUBJECT, subject)
            i.putExtra(Intent.EXTRA_TEXT, body)
            val chooser = Intent.createChooser(i, subject)
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(chooser)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun copySlot(ctx: Context, slot: Int): Boolean {
        return try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(keyFor(slot), null)
            if (raw.isNullOrEmpty()) return false
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
            cm.setPrimaryClip(ClipData.newPlainText("Coin Rush backup", raw))
            true
        } catch (e: Exception) {
            false
        }
    }

    fun pasteSlot(ctx: Context, slot: Int): Boolean {
        return try {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
            val clip = cm.primaryClip ?: return false
            if (clip.itemCount <= 0) return false
            val raw = clip.getItemAt(0).coerceToText(ctx)?.toString() ?: return false
            if (raw.isEmpty()) return false
            val j = JSONObject(raw)
            if (!j.has("character")) return false
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(keyFor(slot), raw).apply()
            true
        } catch (e: Exception) {
            false
        }
    }

    // 2.21: the slot line reads hero, stage progress, play time, coins and the real run
    // state: NEW GAME+ with its difficulty only when ngPlus is set (2.20 showed NG+ off
    // finalCleared by mistake), or Story cleared on a normal finished run. Translated here
    // because the line mixes names and numbers; callers show it as it comes.
    fun slotSummary(ctx: Context, slot: Int): String {
        val raw = try {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(keyFor(slot), null)
        } catch (e: Exception) {
            null
        }
        if (raw.isNullOrEmpty()) return tr("EMPTY")
        return try {
            val j = JSONObject(raw)
            val hero = tr(Content.char(j.optString("character", "shadow")).name)
            val done = j.optJSONArray("completed")?.length() ?: 0
            val secs = j.optInt("playSeconds", 0).coerceAtLeast(0)
            val coins = j.optInt("coins", 0)
            val ng = j.optBoolean("ngPlus", false)
            val cleared = j.optBoolean("finalCleared", false)
            val diff = j.optString("ngDifficulty", "normal")
            val sb = StringBuilder()
            sb.append(hero)
            sb.append("  ·  ").append(ltr(done.toString() + "/50"))
            sb.append("  ·  ").append(ltr(fmtPlayTime(secs)))
            sb.append("  ·  ").append(ltr(coins.toString())).append(" ").append(tr("coins"))
            if (ng) sb.append("  ·  ").append(tr("NEW GAME+ ")).append(tr(NgPlus.byId(diff).label))
            else if (cleared) sb.append("  ·  ").append(tr("Story cleared"))
            sb.toString()
        } catch (e: Exception) {
            tr("EMPTY")
        }
    }
}
