package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "verses",
  primaryKeys = ["versionId", "bookId", "chapter", "verse"],
  indices = [
    Index(value = ["versionId", "bookId", "chapter"]),
    Index(value = ["bookId", "chapter", "verse"]),
  ],
)
data class VerseEntity(
  val versionId: String,
  val bookId: Int,
  val chapter: Int,
  val verse: Int,
  val text: String,
)

@Entity(tableName = "version_meta")
data class VersionMetaEntity(
  @PrimaryKey val versionId: String,
  val code: String,
  val name: String,
  val language: String,
  val description: String,
  val verseCount: Int,
  val chapterCount: Int,
  val isComplete: Boolean,
  val isCustom: Boolean,
  val updatedAt: Long,
)

@Entity(
  tableName = "bookmarks",
  primaryKeys = ["bookId", "chapter", "verse"],
)
data class BookmarkEntity(
  val bookId: Int,
  val chapter: Int,
  val verse: Int,
  val versionId: String,
  val verseText: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "highlights",
  primaryKeys = ["bookId", "chapter", "verse"],
)
data class HighlightEntity(
  val bookId: Int,
  val chapter: Int,
  val verse: Int,
  val colorId: String,
  val versionId: String,
  val verseText: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "notes",
  primaryKeys = ["bookId", "chapter", "verse"],
)
data class NoteEntity(
  val bookId: Int,
  val chapter: Int,
  val verse: Int,
  val versionId: String,
  val verseText: String,
  val content: String,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "reading_history",
  primaryKeys = ["bookId", "chapter"],
)
data class ReadingHistoryEntity(
  val bookId: Int,
  val chapter: Int,
  val versionId: String,
  val visitedAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "plan_progress",
  primaryKeys = ["planId", "dayNumber"],
)
data class PlanProgressEntity(
  val planId: String,
  val dayNumber: Int,
  val completed: Boolean,
  val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "devotional_completions")
data class DevotionalCompletionEntity(
  @PrimaryKey val devotionalId: String,
  val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "devotional_journal")
data class DevotionalJournalEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val devotionalId: String,
  val title: String,
  val content: String,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)
