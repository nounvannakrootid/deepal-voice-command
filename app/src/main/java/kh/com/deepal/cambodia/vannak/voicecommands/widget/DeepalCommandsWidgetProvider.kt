package kh.com.deepal.cambodia.vannak.voicecommands.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kh.com.deepal.cambodia.vannak.voicecommands.MainActivity
import kh.com.deepal.cambodia.vannak.voicecommands.R

/**
 * Home-screen "quick commands" widget: 6 curated commands laid out as a
 * 3x2 grid of card-styled cells (same color/text hierarchy as the in-app
 * GridCommandCard: Khmer bold amber title, Chinese white subtitle),
 * each tappable to speak instantly. The header opens the app.
 *
 * RemoteViews can't host actual Compose code, so these cards are plain
 * View-based drawables/TextViews rather than a shared composable - the
 * styling is matched by hand instead of reused.
 */
class DeepalCommandsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_deepal_commands)

            val openAppIntent = PendingIntent.getActivity(
                context, widgetId,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_header, openAppIntent)

            bindSpeakCell(context, views, widgetId, cellIndex = 1, viewId = R.id.widget_cell_1, phrase = "你好深蓝")
            bindSpeakCell(context, views, widgetId, cellIndex = 2, viewId = R.id.widget_cell_2, phrase = "退下")
            bindSpeakCell(context, views, widgetId, cellIndex = 3, viewId = R.id.widget_cell_3, phrase = "打开空调")
            bindSpeakCell(context, views, widgetId, cellIndex = 4, viewId = R.id.widget_cell_4, phrase = "关闭空调")
            bindSpeakCell(context, views, widgetId, cellIndex = 5, viewId = R.id.widget_cell_5, phrase = "播放音乐")
            bindSpeakCell(context, views, widgetId, cellIndex = 6, viewId = R.id.widget_cell_6, phrase = "暂停播放")

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun bindSpeakCell(
        context: Context,
        views: RemoteViews,
        widgetId: Int,
        cellIndex: Int,
        viewId: Int,
        phrase: String
    ) {
        val intent = Intent(context, SpeakService::class.java).apply {
            putExtra(SpeakService.EXTRA_TEXT, phrase)
        }
        // requestCode must be unique per (widget instance, cell) pair so
        // each cell's PendingIntent doesn't collide with the others.
        val requestCode = widgetId * 10 + cellIndex
        val pendingIntent = PendingIntent.getService(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(viewId, pendingIntent)
    }
}
