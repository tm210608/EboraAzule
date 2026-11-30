package com.talaveracity.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SavedEventEntity::class,
        CachedEventEntity::class,
        CachedPlanEntity::class,
        SavedPlanEntity::class,
        ScheduledReminderEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class TalaveraCityDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun planDao(): PlanDao

    companion object {
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_plans` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `momento` TEXT NOT NULL,
                        `vibrasCsv` TEXT NOT NULL,
                        `coste` TEXT NOT NULL,
                        `priceLabel` TEXT NOT NULL,
                        `location` TEXT NOT NULL,
                        `zona` TEXT NOT NULL,
                        `durationLabel` TEXT NOT NULL,
                        `scheduleLabel` TEXT NOT NULL,
                        `imageUrl` TEXT,
                        `localImageKey` TEXT,
                        `latitude` REAL,
                        `longitude` REAL,
                        `sourceName` TEXT NOT NULL,
                        `sourceUrl` TEXT,
                        `origen` TEXT NOT NULL,
                        `linkedPoiId` TEXT,
                        `isFeatured` INTEGER NOT NULL,
                        `publishedOrEventTimestamp` INTEGER NOT NULL,
                        `highlightsText` TEXT NOT NULL,
                        `practicalTip` TEXT NOT NULL,
                        `isOutdoor` INTEGER NOT NULL,
                        `cachedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_plans` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `momento` TEXT NOT NULL,
                        `vibrasCsv` TEXT NOT NULL,
                        `coste` TEXT NOT NULL,
                        `priceLabel` TEXT NOT NULL,
                        `location` TEXT NOT NULL,
                        `zona` TEXT NOT NULL,
                        `durationLabel` TEXT NOT NULL,
                        `scheduleLabel` TEXT NOT NULL,
                        `imageUrl` TEXT,
                        `localImageKey` TEXT,
                        `latitude` REAL,
                        `longitude` REAL,
                        `sourceName` TEXT NOT NULL,
                        `sourceUrl` TEXT,
                        `origen` TEXT NOT NULL,
                        `linkedPoiId` TEXT,
                        `isFeatured` INTEGER NOT NULL,
                        `publishedOrEventTimestamp` INTEGER NOT NULL,
                        `highlightsText` TEXT NOT NULL,
                        `practicalTip` TEXT NOT NULL,
                        `isOutdoor` INTEGER NOT NULL,
                        `savedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scheduled_reminders` (
                        `planId` TEXT NOT NULL,
                        `planTitle` TEXT NOT NULL,
                        `zoneLabel` TEXT NOT NULL,
                        `triggerAtMillis` INTEGER NOT NULL,
                        `scheduleLabel` TEXT NOT NULL,
                        PRIMARY KEY(`planId`)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
