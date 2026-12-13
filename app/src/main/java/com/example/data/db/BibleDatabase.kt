package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    VerseEntity::class,
    VersionMetaEntity::class,
    BookmarkEntity::class,
    HighlightEntity::class,
    NoteEntity::class,
    ReadingHistoryEntity::class,
    PlanProgressEntity::class,
    DevotionalCompletionEntity::class,
    DevotionalJournalEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class BibleDatabase : RoomDatabase() {
  abstract fun bibleDao(): BibleDao

  companion object {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `devotional_completions` (
            `devotionalId` TEXT NOT NULL,
            `completedAt` INTEGER NOT NULL,
            PRIMARY KEY(`devotionalId`)
          )
          """.trimIndent()
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `devotional_journal` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `devotionalId` TEXT NOT NULL,
            `title` TEXT NOT NULL,
            `content` TEXT NOT NULL,
            `createdAt` INTEGER NOT NULL,
            `updatedAt` INTEGER NOT NULL
          )
          """.trimIndent()
        )
      }
    }

    @Volatile
    private var INSTANCE: BibleDatabase? = null

    fun getInstance(context: Context): BibleDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          BibleDatabase::class.java,
          "palavra_bible.db",
        )
          .addMigrations(MIGRATION_1_2)
          .fallbackToDestructiveMigration(true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
