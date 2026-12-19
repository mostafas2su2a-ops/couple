package com.couple.widget

import android.animation.ObjectAnimator
import android.app.Activity
import android.app.AlertDialog
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var p: SharedPreferences
    private lateinit var col: LinearLayout
    private val moods = listOf("😴" to "نايم/ة", "🥰" to "واحشني", "😔" to "محتاج/ة كلمة", "😫" to "طفشان",
        "🍿" to "بتفرج", "😋" to "جعان/ة", "🤯" to "مضغوط/ة", "🤗" to "محتاج/ة حضن")
    private val prayers = listOf("فجر", "ظهر", "عصر", "مغرب", "عشاء")
    private val step = 10

    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        p = getSharedPreferences("cw", 0)
        if (p.getString("name", null) == null) setup() else main()
    }

    override fun onResume() {
        super.onResume()
        if (p.getString("name", null) != null && ::col.isInitialized) sync()
    }

    private fun setup() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(80), dp(24), dp(24)) }
        val n = EditText(this).apply { hint = "اسمك" }
        val c = EditText(this).apply { hint = "كود الربط (حروف إنجليزي/أرقام، نفس الكود عند الاتنين)" }
        val go = Button(this).apply { text = "ابدأ" }
        go.setOnClickListener {
            val code = c.text.toString().lowercase().filter { it in 'a'..'z' || it in '0'..'9' }
            if (n.text.isBlank() || code.isEmpty()) return@setOnClickListener
            val uid = (1..10).map { "abcdefghijklmnopqrstuvwxyz0123456789".random() }.joinToString("")
            p.edit().putString("name", n.text.toString().trim()).putString("code", code).putString("uid", uid).apply()
            main()
        }
        l.addView(TextView(this).apply { text = "أهلاً 💜"; textSize = 26f })
        l.addView(n); l.addView(c); l.addView(go)
        setContentView(l)
    }

    private fun main() {
        col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(40), dp(16), dp(24)) }
        setContentView(ScrollView(this).apply { addView(col) })
        build(); sync()
    }

    private fun sync() {
        Thread {
            Sync.push(this); Sync.pull(this)
            runOnUiThread { build(); WidgetProvider.refreshAll(this) }
        }.start()
    }

    private fun save() {
        WidgetProvider.refreshAll(this)
        Thread { Sync.push(this) }.start()
        build()
    }

    private fun half(em: String, lb: String, ago: String, c1: Int, c2: Int, r: FloatArray): View {
        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(dp(8), dp(8), dp(8), dp(8))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2)).apply { cornerRadii = r }
        }
        l.addView(TextView(this).apply { text = em; textSize = 46f; gravity = Gravity.CENTER })
        l.addView(TextView(this).apply { text = lb; setTextColor(Color.WHITE); textSize = 15f; gravity = Gravity.CENTER; setTypeface(null, 1) })
        l.addView(TextView(this).apply { text = ago; setTextColor(0xCCFFFFFF.toInt()); textSize = 11f })
        return l
    }

    private fun build() {
        col.removeAllViews()
        val d = Sync.today()
        if (p.getString("date", "") != d) p.edit().putString("date", d).putInt("mask", 0).apply()
        val rr = dp(26).toFloat()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; layoutDirection = View.LAYOUT_DIRECTION_LTR }
        val lp = LinearLayout.LayoutParams(0, dp(170), 1f)
        row.addView(half(p.getString("p_emoji", "💤")!!, p.getString("p_label", "مستني شريكك")!!, Sync.ago(p.getLong("p_ts", 0)),
            0xFFD86D86.toInt(), 0xFFB8486A.toInt(), floatArrayOf(rr, rr, 0f, 0f, 0f, 0f, rr, rr)), lp)
        row.addView(half(p.getString("emoji", "🙂")!!, p.getString("label", "اختار مودك")!!, Sync.ago(p.getLong("ts", 0)),
            0xFF8B6FD6.toInt(), 0xFF6A4FB8.toInt(), floatArrayOf(0f, 0f, rr, rr, rr, rr, 0f, 0f)), LinearLayout.LayoutParams(0, dp(170), 1f))
        col.addView(row)
        col.addView(title("مودي دلوقتي"))
        val g = GridLayout(this).apply { columnCount = 4 }
        moods.forEach { (e, l) ->
            g.addView(Button(this).apply {
                text = "$e\n$l"; textSize = 11f; isAllCaps = false
                setOnClickListener { setMood(e, l) }
            }, GridLayout.LayoutParams().apply { width = (resources.displayMetrics.widthPixels - dp(32)) / 4; height = dp(80) })
        }
        col.addView(g)
        val em = EditText(this).apply { hint = "😍"; gravity = Gravity.CENTER }
        val lb = EditText(this).apply { hint = "أو اكتب أي حاجة..." }
        val send = Button(this).apply { text = "ابعت"; setOnClickListener { setMood(em.text.toString().trim(), lb.text.toString().trim()) } }
        col.addView(LinearLayout(this).apply {
            addView(em, LinearLayout.LayoutParams(dp(60), -2)); addView(lb, LinearLayout.LayoutParams(0, -2, 1f)); addView(send)
        })
        col.addView(title("صلوات النهارده"))
        val mask = p.getInt("mask", 0)
        val pr = LinearLayout(this)
        prayers.forEachIndexed { i, n ->
            val on = mask and (1 shl i) != 0
            pr.addView(Button(this).apply {
                text = (if (on) "✅\n" else "🕌\n") + n; isAllCaps = false
                setOnClickListener { toggle(i) }
            }, LinearLayout.LayoutParams(0, dp(80), 1f))
        }
        col.addView(pr)
        val pm = if (p.getString("p_date", "") == d) Integer.bitCount(p.getInt("p_mask", 0)) else 0
        col.addView(TextView(this).apply { text = "أنا: ${Integer.bitCount(mask)}/5     ${p.getString("p_name", "شريكك")}: $pm/5" })
        col.addView(title("السكور"))
        val sc = p.getInt("score", 0)
        col.addView(TextView(this).apply { text = "$sc ⭐   (${p.getString("p_name", "شريكك")}: ${p.getInt("p_score", 0)})"; textSize = 26f })
        col.addView(ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max = step; progress = sc % step })
        col.addView(TextView(this).apply { text = "باقي ${step - sc % step} للجايزة الجاية 🎁" })
        col.addView(Button(this).apply { text = "🐱 شوف القط"; setOnClickListener { cat("القط بيرقصلك 💃") } })
    }

    private fun title(t: String) = TextView(this).apply { text = t; textSize = 16f; setPadding(0, dp(18), 0, dp(6)) }

    private fun setMood(e: String, l: String) {
        if (e.isEmpty() && l.isEmpty()) return
        p.edit().putString("emoji", e.ifEmpty { "💬" }).putString("label", l).putLong("ts", System.currentTimeMillis()).apply()
        save()
    }

    private fun toggle(i: Int) {
        val mask = p.getInt("mask", 0)
        val on = mask and (1 shl i) == 0
        var sc = p.getInt("score", 0) + if (on) 1 else -1
        if (sc < 0) sc = 0
        p.edit().putInt("mask", mask xor (1 shl i)).putInt("score", sc).apply()
        save()
        if (on && sc > 0 && sc % step == 0) cat("جايزة! وصلت $sc نقطة 🎉")
    }

    private fun cat(t: String) {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(dp(24), dp(24), dp(24), dp(24)) }
        val c = TextView(this).apply { text = "🐱"; textSize = 100f; gravity = Gravity.CENTER }
        l.addView(c); l.addView(TextView(this).apply { text = t; textSize = 20f; gravity = Gravity.CENTER })
        listOf(ObjectAnimator.ofFloat(c, "rotation", -15f, 15f), ObjectAnimator.ofFloat(c, "translationY", 0f, -dp(30).toFloat())).forEach {
            it.duration = 400; it.repeatCount = ObjectAnimator.INFINITE; it.repeatMode = ObjectAnimator.REVERSE; it.start()
        }
        AlertDialog.Builder(this).setView(l).setPositiveButton("تمام", null).show()
    }
}
