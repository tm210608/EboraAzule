package com.talaveracity.app.domain.repository

import com.talaveracity.app.domain.model.Plan
import com.talaveracity.app.domain.model.ScheduledReminder
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de repositorio Offline-First (SSOT) para planes de ocio, rutas y recordatorios.
 */
interface PlanRepository {
    fun observePlans(): Flow<List<Plan>>
    suspend fun refreshPlans(): Result<Unit>
    suspend fun getPlanById(id: String): Plan?
    fun observeSavedPlans(): Flow<List<Plan>>
    suspend fun toggleSavePlan(plan: Plan)
    suspend fun isPlanSaved(id: String): Boolean
    fun observeScheduledReminders(): Flow<List<ScheduledReminder>>
    suspend fun scheduleReminder(reminder: ScheduledReminder)
    suspend fun deleteReminder(planId: String)
}
