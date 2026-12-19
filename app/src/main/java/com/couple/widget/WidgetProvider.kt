package com.couple.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class WidgetProvider : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, awm: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        Thread {
            try { Sync.pull(ctx) } catch (e: Exception) { }
            for (id in ids) render(ctx, awm, id)
            pending.finish()
        }.start()
    }

    companion object {
        fun refreshAll(ctx: Context) {
            val awm = AppWidgetManager.getInstance(ctx)
            for (id in awm.getAppWidgetIds(ComponentName(ctx, WidgetProvider::class.java))) render(ctx, awm, id)
        }

        fun render(ctx: Context, awm: AppWidgetManager, id: Int) {
            val p = ctx.getSharedPreferences("cw", 0)
            val v = RemoteViews(ctx.packageName, R.layout.widget)
            v.setTextViewText(R.id.m_em, p.getString("emoji", "🙂"))
            v.setTextViewText(R.id.m_lb, p.getString("label", "اختار مودك"))
            v.setTextViewText(R.id.m_ago, Sync.ago(p.getLong("ts", 0)))
            v.setTextViewText(R.id.y_em, p.getString("p_emoji", "💤"))
            v.setTextViewText(R.id.y_lb, p.getString("p_label", "مستني شريكك"))
            v.setTextViewText(R.id.y_ago, Sync.ago(p.getLong("p_ts", 0)))
            val pi = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            v.setOnClickPendingIntent(R.id.root, pi)
            awm.updateAppWidget(id, v)
        }
    }
}
