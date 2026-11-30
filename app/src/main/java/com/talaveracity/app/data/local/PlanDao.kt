package com.talaveracity.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    @Query("SELECT * FROM cached_plans ORDER BY isFeatured DESC, publishedOrEventTimestamp DESC")
    fun observeCachedPlans(): Flow<List<CachedPlanEntity>>

    @Query("SELECT * FROM cached_plans ORDER BY isFeatured DESC, publishedOrEventTimestamp DESC")
    suspend fun getCachedPlansOnce(): List<CachedPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedPlans(plans: List<CachedPlanEntity>)

    @Query("DELETE FROM cached_plans WHERE origen = :origen")
    suspend fun deleteCachedPlansByOrigin(origen: String)

    @Transaction
    suspend fun replaceCachedPlansByOrigin(origen: String, plans: List<CachedPlanEntity>) {
        deleteCachedPlansByOrigin(origen)
        if (plans.isNotEmpty()) {
            insertCachedPlans(plans)
        }
    }

    @Query("SELECT * FROM saved_plans ORDER BY savedAt DESC")
    fun observeSavedPlans(): Flow<List<SavedPlanEntity>>

    @Query("SELECT * FROM saved_plans ORDER BY savedAt DESC")
    suspend fun getSavedPlansOnce(): List<SavedPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlan(plan: SavedPlanEntity)

    @Query("DELETE FROM saved_plans WHERE id = :id")
    suspend fun deleteSavedPlanById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_plans WHERE id = :id)")
    suspend fun isPlanSaved(id: String): Boolean

    @Query("SELECT * FROM scheduled_reminders ORDER BY triggerAtMillis ASC")
    fun observeScheduledReminders(): Flow<List<ScheduledReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ScheduledReminderEntity)

    @Query("DELETE FROM scheduled_reminders WHERE planId = :planId")
    suspend fun deleteReminderByPlanId(planId: String)
}
