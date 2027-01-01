package com.kazemieh.vajehban

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import android.widget.Toast
import androidx.core.content.edit
import com.kazemieh.vajehban.domain.usecase.DailyWordUseCase
import kotlinx.coroutines.*
import org.koin.core.context.GlobalContext

class WordWidget : AppWidgetProvider() {
    companion object {
        const val OPEN = "com.kazemieh.vajehban.OPEN_WIDGET"
        private const val PINNED = "com.kazemieh.vajehban.PINNED"
        private const val SETTINGS = "word_widgets"

        fun request(context: Context, kind: String, meaning: Boolean) {
            val manager = AppWidgetManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
                val callback = Intent(context, WordWidget::class.java).setAction(PINNED)
                    .putExtra("kind", kind).putExtra("meaning", meaning)
                val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val result = PendingIntent.getBroadcast(context, android.os.SystemClock.elapsedRealtime().toInt(),
                    callback, PendingIntent.FLAG_ONE_SHOT or mutable)
                if (manager.requestPinAppWidget(ComponentName(context, WordWidget::class.java), null, result)) return
            }
            Toast.makeText(context, R.string.widget_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PINNED) {
            super.onReceive(context, intent)
            return
        }
        val manager = AppWidgetManager.getInstance(context)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (id !in manager.getAppWidgetIds(ComponentName(context, WordWidget::class.java))) return
        context.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE).edit {
            putString("kind$id", intent.getStringExtra("kind"))
            putBoolean("meaning$id", intent.getBooleanExtra("meaning", false))
        }
        onUpdate(context, manager, intArrayOf(id))
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, newOptions: android.os.Bundle,
    ) {
        onUpdate(context, manager, intArrayOf(id))
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        context.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE).edit {
            appWidgetIds.forEach { remove("kind$it").remove("meaning$it") }
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = context.getSharedPreferences(SETTINGS, Context.MODE_PRIVATE)
                val word = if (ids.any { prefs.getString("kind$it", null) == "daily" }) {
                    try {
                        withTimeoutOrNull(4500) { GlobalContext.get().get<DailyWordUseCase>().invoke() }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) { null }
                } else null
                for (id in ids) {
                    val kind = prefs.getString("kind$id", "add")
                    val view = RemoteViews(context.packageName, R.layout.word_widget)
                    val title = when (kind) {
                        "daily" -> word?.let { listOfNotNull(it.article, it.de).joinToString(" ") }
                            ?: context.getString(R.string.widget_day)
                        "review" -> context.getString(R.string.widget_review)
                        else -> context.getString(R.string.widget_add)
                    }
                    val subtitle = if (kind == "daily" && word != null && prefs.getBoolean("meaning$id", false))
                        word.fa else context.getString(R.string.app_name)
                    val width = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
                    val size = when {
                        width in 1..179 -> 16f
                        width >= 280 -> 24f
                        else -> 20f
                    }
                    view.setTextViewTextSize(R.id.widget_title, android.util.TypedValue.COMPLEX_UNIT_SP, size)
                    view.setTextViewText(R.id.widget_title, title)
                    view.setTextViewText(R.id.widget_subtitle, subtitle)
                    val height = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
                    val showSubtitle = height !in 1..59
                    view.setViewVisibility(R.id.widget_subtitle, if (showSubtitle) android.view.View.VISIBLE else android.view.View.GONE)
                    view.setContentDescription(R.id.widget_root, if (showSubtitle && subtitle != title) "$title، $subtitle" else title)
                    val open = Intent(context, MainActivity::class.java).setAction(OPEN).putExtra("kind", kind)
                    view.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, id, open,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                    manager.updateAppWidget(id, view)
                }
            } finally {
                pending?.finish()
            }
        }
    }
}
