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

@Database(
    entities = [
        ProjectEntity::class,
        ProjectTaskEntity::class,
        BucketListEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    abstract fun bucketListDao(): BucketListDao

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

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nyugdij.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
