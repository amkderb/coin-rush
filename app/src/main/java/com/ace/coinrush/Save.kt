package com.ace.coinrush

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object SaveStore {
    private const val PREFS = "coinrush_save"
    private const val KEY = "data"

    fun load(ctx: Context): SaveData {
        val d = SaveData()
        try {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            if (raw.isNullOrEmpty()) return d
            val j = JSONObject(raw)
            d.character = j.optString("character", "shadow")
            d.charChosen = j.optBoolean("charChosen", false)
            d.unlockedLevel = j.optInt("unlockedLevel", 1).coerceIn(1, 50)
            val comp = j.optJSONArray("completed")
            if (comp != null) for (i in 0 until comp.length()) d.completed.add(comp.getInt(i))
            d.coins = j.optInt("coins", 0)
            d.keys = j.optInt("keys", 0)
            d.keysMask = j.optInt("keysMask", 0)
            val sw = j.optJSONArray("swords")
            if (sw != null && sw.length() > 0) {
                d.swords.clear()
                for (i in 0 until sw.length()) {
                    val o = sw.getJSONObject(i)
                    d.swords.add(SwordInst(o.optString("id", "ashen"), o.optInt("tier", 0)))
                }
            }
            d.activeSword = j.optInt("activeSword", 0).coerceIn(0, maxOf(0, d.swords.size - 1))
            d.discardedOld = j.optBoolean("discardedOld", false)
            d.loginCount = j.optInt("loginCount", 0)
            d.lastLogin = j.optString("lastLogin", "")
            d.mythicAt = j.optInt("mythicAt", 0)
            d.mythicReady = j.optBoolean("mythicReady", false)
            d.activeQuest = j.optString("activeQuest", "")
            d.questProgress = j.optInt("questProgress", 0)
            val dq = j.optJSONArray("doneQuests")
            if (dq != null) for (i in 0 until dq.length()) d.doneQuests.add(dq.getString(i))
            val rel = j.optJSONArray("relics")
            if (rel != null) for (i in 0 until rel.length()) d.relics.add(rel.getString(i))
            d.bonusHp = j.optInt("bonusHp", 0)
            d.bonusDmg = j.optDouble("bonusDmg", 0.0).toFloat()
            d.seenIntro = j.optBoolean("seenIntro", false)
            d.totalKills = j.optInt("totalKills", 0)
            val hasUpg = j.has("upgDmg") || j.has("upgSpd") || j.has("upgRng")
            d.upgDmg = j.optInt("upgDmg", 0).coerceIn(0, Content.MAX_UPG)
            d.upgSpd = j.optInt("upgSpd", 0).coerceIn(0, Content.MAX_UPG)
            d.upgRng = j.optInt("upgRng", 0).coerceIn(0, Content.MAX_UPG)
            if (!hasUpg) {
                // Old saves kept one per-sword tier (0..3) that was the damage upgrade.
                val legacy = d.swords.maxOfOrNull { it.tier } ?: 0
                if (legacy > 0) d.upgDmg = legacy.coerceIn(0, Content.MAX_UPG)
            }
            // Map records. An old save has neither object and simply starts empty.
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
        } catch (e: Exception) {
            return SaveData()
        }
        return d
    }

    fun save(ctx: Context, d: SaveData) {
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
            j.put("bonusHp", d.bonusHp)
            j.put("bonusDmg", d.bonusDmg.toDouble())
            j.put("seenIntro", d.seenIntro)
            j.put("totalKills", d.totalKills)
            j.put("upgDmg", d.upgDmg)
            j.put("upgSpd", d.upgSpd)
            j.put("upgRng", d.upgRng)
            val att = JSONObject()
            for (e in d.attempts) att.put(e.key.toString(), e.value)
            j.put("attempts", att)
            val bc = JSONObject()
            for (e in d.bestCoins) bc.put(e.key.toString(), e.value)
            j.put("bestCoins", bc)
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, j.toString()).apply()
        } catch (e: Exception) {
            // ignore write errors
        }
    }
}
