package com.talaveracity.app.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.talaveracity.app.MainActivity
import com.talaveracity.app.R
import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.PlanMomento
import com.talaveracity.app.domain.repository.PlanRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class WidgetDisplayModel(
    val header: String,
    val title: String,
    val metadata: String
)

object WidgetPlanFormatter {

    fun selectFeaturedPlan(plans: List<Plan>): Plan? {
        if (plans.isEmpty()) return null
        return plans.firstOrNull { it.isFeatured }
            ?: plans.firstOrNull {
                it.momento == PlanMomento.HOY ||
                    it.momento == PlanMomento.ESTA_NOCHE ||
                    it.momento == PlanMomento.ESTE_FINDE
            }
            ?: plans.firstOrNull()
    }

    fun formatPlanForWidget(plan: Plan?): WidgetDisplayModel {
        if (plan == null) {
            return WidgetDisplayModel(
                header = "TUVERAH · PLANES",
                title = "Planes en Talavera y comarca que no fallan.",
                metadata = "Toca para ver qué hacer hoy"
            )
        }
        val momentoTag = plan.momento.label.uppercase()
        val timeOrDuration = plan.scheduleLabel.ifBlank { plan.durationLabel }.trim()
        val metadata = listOf(plan.zona.label, timeOrDuration)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        return WidgetDisplayModel(
            header = "TUVERAH · $momentoTag",
            title = plan.title,
            metadata = metadata
        )
    }
}

class EventWidgetProvider : AppWidgetProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun planRepository(): PlanRepository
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

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_event_name, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_event_date, pendingIntent)

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val repository = entryPoint.planRepository()

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val plans = runCatching {
                    withTimeoutOrNull(4_000L) {
                        repository.observePlans().firstOrNull()
                    }
                }.getOrNull().orEmpty()

                val selectedPlan = WidgetPlanFormatter.selectFeaturedPlan(plans)
                val formatted = WidgetPlanFormatter.formatPlanForWidget(selectedPlan)

                views.setTextViewText(R.id.widget_title, formatted.header)
                views.setTextViewText(R.id.widget_event_name, formatted.title)
                views.setTextViewText(R.id.widget_event_date, formatted.metadata)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
