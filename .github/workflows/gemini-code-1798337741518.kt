package com.example.pixelbrightness

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.RemoteViews
import kotlin.math.roundToInt

class BrightnessWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAllWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        // Pixelで暗転しすぎないよう10%は26/255に設定
        const val LEVEL_LOW = 26      // 約10%
        const val LEVEL_MID = 128     // 約50%
        const val LEVEL_HIGH = 255    // 100%

        fun updateAllWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context),
            appWidgetIds: IntArray = appWidgetManager.getAppWidgetIds(
                ComponentName(context, BrightnessWidgetProvider::class.java)
            )
        ) {
            val currentBrightness = try {
                Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS
                )
            } catch (_: Exception) {
                128
            }
            val percent = ((currentBrightness / 255f) * 100).roundToInt().coerceIn(0, 100)

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_brightness)
                views.setTextViewText(R.id.tv_status, "現在の輝度: ${percent}%")

                views.setOnClickPendingIntent(
                    R.id.btn_low,
                    createActionIntent(context, appWidgetId, LEVEL_LOW, 1)
                )
                views.setOnClickPendingIntent(
                    R.id.btn_mid,
                    createActionIntent(context, appWidgetId, LEVEL_MID, 2)
                )
                views.setOnClickPendingIntent(
                    R.id.btn_high,
                    createActionIntent(context, appWidgetId, LEVEL_HIGH, 3)
                )

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun createActionIntent(
            context: Context,
            widgetId: Int,
            targetBrightness: Int,
            slotCode: Int
        ): PendingIntent {
            val intent = Intent(context, BrightnessActionActivity::class.java).apply {
                action = "com.example.pixelbrightness.ACTION_SET_$slotCode"
                putExtra("extra_brightness", targetBrightness)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            return PendingIntent.getActivity(
                context,
                widgetId * 10 + slotCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}