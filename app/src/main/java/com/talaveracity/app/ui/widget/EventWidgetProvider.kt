package com.talaveracity.app.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.talaveracity.app.MainActivity
import com.talaveracity.app.R
import com.talaveracity.app.domain.repository.CulturalRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EventWidgetProvider : AppWidgetProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun culturalRepository(): CulturalRepository
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.event_widget_layout)

        // Al pulsar el widget, abrir la app
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_event_name, pendingIntent)

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val repository = entryPoint.culturalRepository()

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val newsResult = repository.getOfficialNews()
                val event = newsResult.getOrNull()?.firstOrNull()
                    ?: repository.getEvents().getOrNull()?.firstOrNull()

                if (event != null) {
                    views.setTextViewText(R.id.widget_event_name, event.title)
                    views.setTextViewText(
                        R.id.widget_event_date,
                        "${event.sourceName} • ${event.location} • ${event.date}"
                    )
                } else {
                    views.setTextViewText(R.id.widget_event_name, "Actualidad de Talavera y Comarca")
                    views.setTextViewText(R.id.widget_event_date, "Toca para abrir TalaveraCity")
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
