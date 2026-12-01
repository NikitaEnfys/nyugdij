package com.nikitaenfys.nyugdij.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nikitaenfys.nyugdij.data.bucket.BucketListDao
import com.nikitaenfys.nyugdij.data.bucket.BucketListEntity
import com.nikitaenfys.nyugdij.data.project.ProjectDao
import com.nikitaenfys.nyugdij.data.project.ProjectEntity
import com.nikitaenfys.nyugdij.data.project.ProjectTaskEntity
import com.nikitaenfys.nyugdij.data.tour.TourCompanionEntity
import com.nikitaenfys.nyugdij.data.tour.TourDao
import com.nikitaenfys.nyugdij.data.tour.TourEntity
import com.nikitaenfys.nyugdij.data.tour.TourPlaceEntity

@Database(
    entities = [
        ProjectEntity::class,
        ProjectTaskEntity::class,
        BucketListEntity::class,
        TourEntity::class,
        TourPlaceEntity::class,
        TourCompanionEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    abstract fun bucketListDao(): BucketListDao
    abstract fun tourDao(): TourDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE project_tasks ADD COLUMN taskType TEXT")
                db.execSQL("ALTER TABLE project_tasks ADD COLUMN estimatedCost REAL")
                db.execSQL("ALTER TABLE project_tasks ADD COLUMN purchasePlace TEXT")
                db.execSQL("ALTER TABLE project_tasks ADD COLUMN purchaseUrl TEXT")
                db.execSQL("ALTER TABLE project_tasks ADD COLUMN notes TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bucket_list_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL,
                        completed INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tours (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        origin TEXT NOT NULL,
                        destination TEXT NOT NULL,
                        distanceKm REAL,
                        fuelConsumptionL100Km REAL,
                        fuelPricePerLiter REAL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tour_places (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tourId INTEGER NOT NULL,
                        kind TEXT NOT NULL,
                        name TEXT NOT NULL,
                        address TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        orderIndex INTEGER NOT NULL,
                        FOREIGN KEY(tourId) REFERENCES tours(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_tour_places_tourId ON tour_places(tourId)",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tour_companions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tourId INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        FOREIGN KEY(tourId) REFERENCES tours(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_tour_companions_tourId ON tour_companions(tourId)",
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tours ADD COLUMN originLat REAL")
                db.execSQL("ALTER TABLE tours ADD COLUMN originLon REAL")
                db.execSQL("ALTER TABLE tours ADD COLUMN destinationLat REAL")
                db.execSQL("ALTER TABLE tours ADD COLUMN destinationLon REAL")
                db.execSQL("ALTER TABLE tour_places ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE tour_places ADD COLUMN longitude REAL")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nyugdij.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
