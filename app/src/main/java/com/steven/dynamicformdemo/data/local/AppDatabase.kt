package com.steven.dynamicformdemo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.steven.dynamicformdemo.data.local.dao.FormDefinitionDao
import com.steven.dynamicformdemo.data.local.dao.FormDraftDao
import com.steven.dynamicformdemo.data.local.dao.PendingSubmissionDao
import com.steven.dynamicformdemo.data.local.dao.SigningJobDao
import com.steven.dynamicformdemo.data.local.entities.FormDefinitionEntity
import com.steven.dynamicformdemo.data.local.entities.FormDraftEntity
import com.steven.dynamicformdemo.data.local.entities.PendingSubmissionEntity
import com.steven.dynamicformdemo.data.local.entities.SigningJobEntity

@Database(
    entities = [
        FormDefinitionEntity::class,
        SigningJobEntity::class,
        PendingSubmissionEntity::class,
        FormDraftEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun formDefinitionDao(): FormDefinitionDao

    abstract fun signingJobDao(): SigningJobDao

    abstract fun pendingSubmissionDao(): PendingSubmissionDao

    abstract fun formDraftDao(): FormDraftDao

    companion object {
        private const val DATABASE_NAME = "signing_app.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(
            context: Context
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val existingInstance = INSTANCE

                if (existingInstance != null) {
                    existingInstance
                } else {
                    val newInstance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        DATABASE_NAME
                    )
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                        .build()

                    INSTANCE = newInstance

                    newInstance
                }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(
                db: SupportSQLiteDatabase
            ) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `form_drafts` (
                        `draftId` TEXT NOT NULL,
                        `formId` TEXT NOT NULL,
                        `formTitle` TEXT NOT NULL,
                        `formVersion` INTEGER NOT NULL,
                        `jobId` TEXT,
                        `sourceType` TEXT NOT NULL,
                        `answersJson` TEXT NOT NULL,
                        `createdAtUtc` TEXT NOT NULL,
                        `updatedAtUtc` TEXT NOT NULL,
                        PRIMARY KEY(`draftId`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_form_drafts_formId`
                    ON `form_drafts` (`formId`)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_form_drafts_updatedAtUtc`
                    ON `form_drafts` (`updatedAtUtc`)
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(
                db: SupportSQLiteDatabase
            ) {
                // Preserve the exact optional Stage-3 client assertion payload
                // for offline retries. Existing rows become legacy/no-context
                // rows and are not retroactively upgraded with invented facts.
                db.execSQL(
                    "ALTER TABLE `pending_submissions` ADD COLUMN `evidenceJson` TEXT"
                )
            }
        }
    }
}
