package com.couple.widget

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Sync {
    private fun base(code: String) =
        "https://firestore.googleapis.com/v1/projects/${Config.PROJECT_ID}/databases/(default)/documents/links/$code/people"

    fun today(): String {
        val c = java.util.Calendar.getInstance()
        return "${c.get(java.util.Calendar.YEAR)}-${c.get(java.util.Calendar.MONTH) + 1}-${c.get(java.util.Calendar.DAY_OF_MONTH)}"
    }

    fun ago(ts: Long): String {
        if (ts <= 0) return ""
        val m = (System.currentTimeMillis() - ts) / 60000
        if (m < 1) return "دلوقتي"
        if (m < 60) return "$m دقيقة"
        val h = m / 60
        return if (h < 24) "$h ساعة" else "${h / 24} يوم"
    }

    private fun s(v: String) = "{\"stringValue\":${JSONObject.quote(v)}}"
    private fun i(n: Long) = "{\"integerValue\":\"$n\"}"

    fun push(ctx: Context) {
        try {
            val p = ctx.getSharedPreferences("cw", 0)
            val code = p.getString("code", "") ?: return
            val uid = p.getString("uid", "") ?: return
            val body = "{\"fields\":{" +
                "\"name\":${s(p.getString("name", "")!!)}," +
                "\"emoji\":${s(p.getString("emoji", "")!!)}," +
                "\"label\":${s(p.getString("label", "")!!)}," +
                "\"date\":${s(p.getString("date", "")!!)}," +
                "\"ts\":${i(p.getLong("ts", 0))}," +
                "\"score\":${i(p.getInt("score", 0).toLong())}," +
                "\"mask\":${i(p.getInt("mask", 0).toLong())}}}"
            val c = URL("${base(code)}/$uid").openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            c.setRequestProperty("Content-Type", "application/json")
            c.doOutput = true
            c.outputStream.use { it.write(body.toByteArray()) }
            c.responseCode
            c.disconnect()
        } catch (e: Exception) { }
    }

    fun pull(ctx: Context) {
        try {
            val p = ctx.getSharedPreferences("cw", 0)
            val code = p.getString("code", "") ?: return
            val uid = p.getString("uid", "") ?: return
            val c = URL("${base(code)}?pageSize=10").openConnection() as HttpURLConnection
            val txt = c.inputStream.bufferedReader().readText()
            c.disconnect()
            val docs = JSONObject(txt).optJSONArray("documents") ?: return
            for (k in 0 until docs.length()) {
                val d = docs.getJSONObject(k)
                if (d.getString("name").endsWith("/$uid")) continue
                val f = d.getJSONObject("fields")
                fun str(n: String) = f.optJSONObject(n)?.optString("stringValue", "") ?: ""
                fun num(n: String) = f.optJSONObject(n)?.optString("integerValue", "0")?.toLongOrNull() ?: 0L
                p.edit().putString("p_name", str("name")).putString("p_emoji", str("emoji"))
                    .putString("p_label", str("label")).putString("p_date", str("date"))
                    .putLong("p_ts", num("ts")).putInt("p_score", num("score").toInt())
                    .putInt("p_mask", num("mask").toInt()).apply()
                return
            }
        } catch (e: Exception) { }
    }
}
