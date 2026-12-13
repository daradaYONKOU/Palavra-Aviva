package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class VersionStats(
  val versionId: String,
  val verseCount: Int,
  val chapterCount: Int,
)

@Dao
interface BibleDao {

  // --- Verses ---
  @Query(
    """
    SELECT * FROM verses
    WHERE versionId = :versionId AND bookId = :bookId AND chapter = :chapter
    ORDER BY verse ASC
    """
  )
  fun observeChapter(versionId: String, bookId: Int, chapter: Int): Flow<List<VerseEntity>>

  @Query(
    """
    SELECT * FROM verses
    WHERE versionId = :versionId AND bookId = :bookId AND chapter = :chapter
    ORDER BY verse ASC
    """
  )
  suspend fun getChapter(versionId: String, bookId: Int, chapter: Int): List<VerseEntity>

  @Query(
    """
    SELECT * FROM verses
    WHERE bookId = :bookId AND chapter = :chapter AND verse = :verse
    ORDER BY versionId ASC
    """
  )
  suspend fun getVerseAcrossVersions(bookId: Int, chapter: Int, verse: Int): List<VerseEntity>

  @Query(
    """
    SELECT * FROM verses
    WHERE versionId = :versionId AND bookId = :bookId AND chapter = :chapter AND verse = :verse
    LIMIT 1
    """
  )
  suspend fun getSingleVerse(versionId: String, bookId: Int, chapter: Int, verse: Int): VerseEntity?

  @Query(
    """
    SELECT COUNT(*) FROM verses
    WHERE versionId = :versionId AND bookId = :bookId AND chapter = :chapter
    """
  )
  suspend fun countChapterVerses(versionId: String, bookId: Int, chapter: Int): Int

  @Query(
    """
    SELECT * FROM verses
    WHERE versionId = :versionId AND text LIKE '%' || :query || '%'
    ORDER BY bookId ASC, chapter ASC, verse ASC
    LIMIT :limit
    """
  )
  suspend fun searchInVersion(versionId: String, query: String, limit: Int = 120): List<VerseEntity>

  @Query(
    """
    SELECT * FROM verses
    WHERE text LIKE '%' || :query || '%'
    ORDER BY bookId ASC, chapter ASC, verse ASC
    LIMIT :limit
    """
  )
  suspend fun searchAllVersions(query: String, limit: Int = 120): List<VerseEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVerses(verses: List<VerseEntity>)

  @Query("DELETE FROM verses WHERE versionId = :versionId")
  suspend fun deleteVersesForVersion(versionId: String)

  @Query(
    """
    SELECT versionId,
           COUNT(*) AS verseCount,
           COUNT(DISTINCT (bookId * 1000 + chapter)) AS chapterCount
    FROM verses
    GROUP BY versionId
    """
  )
  fun observeVersionStats(): Flow<List<VersionStats>>

  @Query(
    """
    SELECT COUNT(*) FROM verses WHERE versionId = :versionId
    """
  )
  suspend fun countVersesForVersion(versionId: String): Int

  // --- Version Meta ---
  @Query("SELECT * FROM version_meta ORDER BY isCustom ASC, code ASC")
  fun observeVersionMetas(): Flow<List<VersionMetaEntity>>

  @Query("SELECT * FROM version_meta WHERE versionId = :versionId LIMIT 1")
  suspend fun getVersionMeta(versionId: String): VersionMetaEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVersionMeta(meta: VersionMetaEntity)

  @Query("DELETE FROM version_meta WHERE versionId = :versionId")
  suspend fun deleteVersionMeta(versionId: String)

  @Transaction
  suspend fun replaceVersionData(meta: VersionMetaEntity, verses: List<VerseEntity>) {
    deleteVersesForVersion(meta.versionId)
    verses.chunked(800).forEach { chunk ->
      insertVerses(chunk)
    }
    insertVersionMeta(meta)
  }

  // --- Bookmarks ---
  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  fun observeBookmarks(): Flow<List<BookmarkEntity>>

  @Query("SELECT * FROM bookmarks WHERE bookId = :bookId AND chapter = :chapter")
  fun observeChapterBookmarks(bookId: Int, chapter: Int): Flow<List<BookmarkEntity>>

  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  suspend fun getAllBookmarks(): List<BookmarkEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE bookId = :bookId AND chapter = :chapter AND verse = :verse")
  suspend fun deleteBookmark(bookId: Int, chapter: Int, verse: Int)

  // --- Highlights ---
  @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
  fun observeHighlights(): Flow<List<HighlightEntity>>

  @Query("SELECT * FROM highlights WHERE bookId = :bookId AND chapter = :chapter")
  fun observeChapterHighlights(bookId: Int, chapter: Int): Flow<List<HighlightEntity>>

  @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
  suspend fun getAllHighlights(): List<HighlightEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHighlight(highlight: HighlightEntity)

  @Query("DELETE FROM highlights WHERE bookId = :bookId AND chapter = :chapter AND verse = :verse")
  suspend fun deleteHighlight(bookId: Int, chapter: Int, verse: Int)

  // --- Notes ---
  @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
  fun observeNotes(): Flow<List<NoteEntity>>

  @Query("SELECT * FROM notes WHERE bookId = :bookId AND chapter = :chapter")
  fun observeChapterNotes(bookId: Int, chapter: Int): Flow<List<NoteEntity>>

  @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
  suspend fun getAllNotes(): List<NoteEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertNote(note: NoteEntity)

  @Query("DELETE FROM notes WHERE bookId = :bookId AND chapter = :chapter AND verse = :verse")
  suspend fun deleteNote(bookId: Int, chapter: Int, verse: Int)

  // --- History ---
  @Query("SELECT * FROM reading_history ORDER BY visitedAt DESC LIMIT 20")
  fun observeRecentHistory(): Flow<List<ReadingHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHistory(entry: ReadingHistoryEntity)

  @Query("DELETE FROM reading_history")
  suspend fun clearHistory()

  // --- Reading Plans ---
  @Query("SELECT * FROM plan_progress")
  fun observeAllPlanProgress(): Flow<List<PlanProgressEntity>>

  @Query("SELECT * FROM plan_progress")
  suspend fun getAllPlanProgress(): List<PlanProgressEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPlanProgress(progress: PlanProgressEntity)

  // --- Devotionals ---
  @Query("SELECT * FROM devotional_completions ORDER BY completedAt DESC")
  fun observeDevotionalCompletions(): Flow<List<DevotionalCompletionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDevotionalCompletion(entry: DevotionalCompletionEntity)

  @Query("DELETE FROM devotional_completions WHERE devotionalId = :devotionalId")
  suspend fun deleteDevotionalCompletion(devotionalId: String)

  @Query("SELECT * FROM devotional_journal ORDER BY updatedAt DESC")
  fun observeDevotionalJournal(): Flow<List<DevotionalJournalEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDevotionalJournal(entry: DevotionalJournalEntity)

  @Query("DELETE FROM devotional_journal WHERE id = :id")
  suspend fun deleteDevotionalJournal(id: Long)
}
