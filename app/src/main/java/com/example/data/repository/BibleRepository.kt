package com.example.data.repository

import com.example.data.db.BibleDao
import com.example.data.db.BookmarkEntity
import com.example.data.db.DevotionalCompletionEntity
import com.example.data.db.DevotionalJournalEntity
import com.example.data.db.HighlightEntity
import com.example.data.db.NoteEntity
import com.example.data.db.PlanProgressEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.SeedScriptures
import com.example.data.db.VerseEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.db.VersionStats
import com.example.data.model.BibleCatalog
import com.example.data.model.BibleVersionInfo
import com.example.data.remote.BibleRemoteDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream

class BibleRepository(
  private val dao: BibleDao,
  private val remote: BibleRemoteDataSource = BibleRemoteDataSource(),
) {

  val versionMetas: Flow<List<VersionMetaEntity>> = dao.observeVersionMetas()
  val versionStats: Flow<List<VersionStats>> = dao.observeVersionStats()
  val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
  val highlights: Flow<List<HighlightEntity>> = dao.observeHighlights()
  val notes: Flow<List<NoteEntity>> = dao.observeNotes()
  val recentHistory: Flow<List<ReadingHistoryEntity>> = dao.observeRecentHistory()
  val planProgress: Flow<List<PlanProgressEntity>> = dao.observeAllPlanProgress()
  val devotionalCompletions: Flow<List<DevotionalCompletionEntity>> = dao.observeDevotionalCompletions()
  val devotionalJournal: Flow<List<DevotionalJournalEntity>> = dao.observeDevotionalJournal()

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    val existingAcf = dao.countVersesForVersion("ACF")
    if (existingAcf == 0) {
      val seeds = SeedScriptures.allSeedVerses()
      seeds.chunked(500).forEach { dao.insertVerses(it) }
    }
    // Ensure catalog metadata entries exist without overwriting downloaded/complete status
    BibleCatalog.versions.forEach { info ->
      val current = dao.getVersionMeta(info.id)
      if (current == null) {
        val count = dao.countVersesForVersion(info.id)
        val chapters = if (count > 0) 8 else 0
        dao.insertVersionMeta(
          VersionMetaEntity(
            versionId = info.id,
            code = info.code,
            name = info.name,
            language = info.language,
            description = info.description,
            verseCount = count,
            chapterCount = chapters,
            isComplete = false,
            isCustom = false,
            updatedAt = System.currentTimeMillis(),
          )
        )
      }
    }
  }

  fun observeChapter(versionId: String, bookId: Int, chapter: Int): Flow<List<VerseEntity>> =
    dao.observeChapter(versionId, bookId, chapter)

  fun observeChapterBookmarks(bookId: Int, chapter: Int): Flow<List<BookmarkEntity>> =
    dao.observeChapterBookmarks(bookId, chapter)

  fun observeChapterHighlights(bookId: Int, chapter: Int): Flow<List<HighlightEntity>> =
    dao.observeChapterHighlights(bookId, chapter)

  fun observeChapterNotes(bookId: Int, chapter: Int): Flow<List<NoteEntity>> =
    dao.observeChapterNotes(bookId, chapter)

  suspend fun getChapterLocal(versionId: String, bookId: Int, chapter: Int): List<VerseEntity> =
    dao.getChapter(versionId, bookId, chapter)

  suspend fun getSingleVerse(versionId: String, bookId: Int, chapter: Int, verse: Int): VerseEntity? =
    dao.getSingleVerse(versionId, bookId, chapter, verse)

  suspend fun getVerseAcrossVersions(bookId: Int, chapter: Int, verse: Int): List<VerseEntity> =
    dao.getVerseAcrossVersions(bookId, chapter, verse)

  /**
   * Ensures a chapter is available locally, fetching from Bolls.life if the version supports it.
   * Returns Result with the verses fetched or a descriptive Portuguese error.
   */
  suspend fun fetchAndCacheChapter(
    versionId: String,
    bookId: Int,
    chapter: Int,
  ): Result<List<VerseEntity>> {
    val versionInfo = BibleCatalog.versions.find { it.id == versionId }
    val bollsCode = versionInfo?.bollsCode
      ?: return Result.failure(
        IllegalStateException("Esta versão não possui leitura avulsa online. Baixe a versão completa em Versões.")
      )

    val result = remote.fetchChapterFromBolls(versionId, bollsCode, bookId, chapter)
    result.onSuccess { verses ->
      withContext(Dispatchers.IO) {
        dao.insertVerses(verses)
      }
    }
    return result
  }

  suspend fun downloadFullVersion(
    versionInfo: BibleVersionInfo,
    onProgress: (Float, String) -> Unit,
  ): Result<Int> {
    val url = versionInfo.fullDownloadUrl
      ?: return Result.failure(
        IllegalStateException("Download completo não disponível para ${versionInfo.code}. Os capítulos podem ser lidos e salvos sob demanda.")
      )

    val parsed = remote.downloadFullBibleJson(versionInfo.id, url, onProgress)
    return parsed.mapCatching { (verses, chapterCount) ->
      onProgress(0.92f, "Salvando offline no dispositivo...")
      val meta = VersionMetaEntity(
        versionId = versionInfo.id,
        code = versionInfo.code,
        name = versionInfo.name,
        language = versionInfo.language,
        description = versionInfo.description,
        verseCount = verses.size,
        chapterCount = chapterCount,
        isComplete = true,
        isCustom = false,
        updatedAt = System.currentTimeMillis(),
      )
      withContext(Dispatchers.IO) {
        dao.replaceVersionData(meta, verses)
      }
      onProgress(1f, "Concluído!")
      verses.size
    }
  }

  suspend fun importCustomBibleJson(
    code: String,
    name: String,
    language: String,
    stream: InputStream,
  ): Result<VersionMetaEntity> = withContext(Dispatchers.IO) {
    runCatching {
      val cleanCode = code.trim().uppercase().replace(Regex("[^A-Z0-9]"), "").take(8).ifBlank { "IMP" }
      val versionId = "CUSTOM_$cleanCode"
      val (verses, chapterCount) = remote.parseThiagoBodrukStream(versionId, stream)
      val meta = VersionMetaEntity(
        versionId = versionId,
        code = cleanCode,
        name = name.trim().ifBlank { "Versão Importada ($cleanCode)" },
        language = language.trim().ifBlank { "Português" },
        description = "Versão pessoal importada de arquivo JSON local.",
        verseCount = verses.size,
        chapterCount = chapterCount,
        isComplete = chapterCount >= 1100,
        isCustom = true,
        updatedAt = System.currentTimeMillis(),
      )
      dao.replaceVersionData(meta, verses)
      meta
    }
  }

  suspend fun removeVersionCache(versionId: String, isCustom: Boolean) = withContext(Dispatchers.IO) {
    dao.deleteVersesForVersion(versionId)
    if (isCustom) {
      dao.deleteVersionMeta(versionId)
    } else {
      val info = BibleCatalog.versions.find { it.id == versionId }
      if (info != null) {
        if (info.isBuiltInBase) {
          val seedForVersion = SeedScriptures.allSeedVerses().filter { it.versionId == versionId }
          seedForVersion.chunked(500).forEach { dao.insertVerses(it) }
        }
        dao.insertVersionMeta(
          VersionMetaEntity(
            versionId = info.id,
            code = info.code,
            name = info.name,
            language = info.language,
            description = info.description,
            verseCount = if (info.isBuiltInBase) dao.countVersesForVersion(versionId) else 0,
            chapterCount = if (info.isBuiltInBase) 8 else 0,
            isComplete = false,
            isCustom = false,
            updatedAt = System.currentTimeMillis(),
          )
        )
      }
    }
  }

  suspend fun searchVerses(query: String, versionId: String?, limit: Int = 120): List<VerseEntity> =
    withContext(Dispatchers.IO) {
      val cleaned = query.trim()
      if (cleaned.length < 2) return@withContext emptyList()
      if (versionId != null) {
        dao.searchInVersion(versionId, cleaned, limit)
      } else {
        dao.searchAllVersions(cleaned, limit)
      }
    }

  suspend fun toggleBookmark(
    bookId: Int,
    chapter: Int,
    verse: Int,
    versionId: String,
    text: String,
    currentlyBookmarked: Boolean,
  ) {
    if (currentlyBookmarked) {
      dao.deleteBookmark(bookId, chapter, verse)
    } else {
      dao.upsertBookmark(
        BookmarkEntity(
          bookId = bookId,
          chapter = chapter,
          verse = verse,
          versionId = versionId,
          verseText = text,
        )
      )
    }
  }

  suspend fun setHighlight(
    bookId: Int,
    chapter: Int,
    verse: Int,
    colorId: String?,
    versionId: String,
    text: String,
  ) {
    if (colorId == null) {
      dao.deleteHighlight(bookId, chapter, verse)
    } else {
      dao.upsertHighlight(
        HighlightEntity(
          bookId = bookId,
          chapter = chapter,
          verse = verse,
          colorId = colorId,
          versionId = versionId,
          verseText = text,
        )
      )
    }
  }

  suspend fun saveNote(
    bookId: Int,
    chapter: Int,
    verse: Int,
    versionId: String,
    verseText: String,
    content: String,
  ) {
    val trimmed = content.trim()
    if (trimmed.isEmpty()) {
      dao.deleteNote(bookId, chapter, verse)
    } else {
      dao.upsertNote(
        NoteEntity(
          bookId = bookId,
          chapter = chapter,
          verse = verse,
          versionId = versionId,
          verseText = verseText,
          content = trimmed,
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun deleteNote(bookId: Int, chapter: Int, verse: Int) =
    dao.deleteNote(bookId, chapter, verse)

  suspend fun deleteBookmark(bookId: Int, chapter: Int, verse: Int) =
    dao.deleteBookmark(bookId, chapter, verse)

  suspend fun deleteHighlight(bookId: Int, chapter: Int, verse: Int) =
    dao.deleteHighlight(bookId, chapter, verse)

  suspend fun recordHistory(bookId: Int, chapter: Int, versionId: String) {
    dao.upsertHistory(
      ReadingHistoryEntity(
        bookId = bookId,
        chapter = chapter,
        versionId = versionId,
        visitedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun clearHistory() = dao.clearHistory()

  suspend fun togglePlanDay(planId: String, dayNumber: Int, completed: Boolean) {
    dao.upsertPlanProgress(
      PlanProgressEntity(
        planId = planId,
        dayNumber = dayNumber,
        completed = completed,
        completedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun toggleDevotionalCompleted(devotionalId: String, completed: Boolean) {
    if (completed) {
      dao.upsertDevotionalCompletion(DevotionalCompletionEntity(devotionalId = devotionalId))
    } else {
      dao.deleteDevotionalCompletion(devotionalId)
    }
  }

  suspend fun saveDevotionalJournal(
    id: Long,
    devotionalId: String,
    title: String,
    content: String,
  ) {
    val trimmed = content.trim()
    if (trimmed.isEmpty()) return
    dao.upsertDevotionalJournal(
      DevotionalJournalEntity(
        id = id,
        devotionalId = devotionalId,
        title = title.trim().ifBlank { "Reflexão pessoal" },
        content = trimmed,
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteDevotionalJournal(id: Long) = dao.deleteDevotionalJournal(id)

  // --- Personal Backup Export & Import (Bookmarks, Highlights, Notes, Plan Progress) ---
  suspend fun exportPersonalBackupJson(): String = withContext(Dispatchers.IO) {
    val root = JSONObject()
    root.put("app", "Bíblia Aviva")
    root.put("backupVersion", 1)
    root.put("exportedAt", System.currentTimeMillis())

    val bookmarksArr = JSONArray()
    dao.getAllBookmarks().forEach { b ->
      bookmarksArr.put(
        JSONObject().apply {
          put("bookId", b.bookId)
          put("chapter", b.chapter)
          put("verse", b.verse)
          put("versionId", b.versionId)
          put("verseText", b.verseText)
          put("createdAt", b.createdAt)
        }
      )
    }
    root.put("bookmarks", bookmarksArr)

    val highlightsArr = JSONArray()
    dao.getAllHighlights().forEach { h ->
      highlightsArr.put(
        JSONObject().apply {
          put("bookId", h.bookId)
          put("chapter", h.chapter)
          put("verse", h.verse)
          put("colorId", h.colorId)
          put("versionId", h.versionId)
          put("verseText", h.verseText)
          put("createdAt", h.createdAt)
        }
      )
    }
    root.put("highlights", highlightsArr)

    val notesArr = JSONArray()
    dao.getAllNotes().forEach { n ->
      notesArr.put(
        JSONObject().apply {
          put("bookId", n.bookId)
          put("chapter", n.chapter)
          put("verse", n.verse)
          put("versionId", n.versionId)
          put("verseText", n.verseText)
          put("content", n.content)
          put("createdAt", n.createdAt)
          put("updatedAt", n.updatedAt)
        }
      )
    }
    root.put("notes", notesArr)

    val plansArr = JSONArray()
    dao.getAllPlanProgress().forEach { p ->
      plansArr.put(
        JSONObject().apply {
          put("planId", p.planId)
          put("dayNumber", p.dayNumber)
          put("completed", p.completed)
          put("completedAt", p.completedAt)
        }
      )
    }
    root.put("planProgress", plansArr)

    root.toString(2)
  }

  suspend fun restorePersonalBackupJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
    runCatching {
      val root = JSONObject(jsonString)
      var restoredCount = 0

      root.optJSONArray("bookmarks")?.let { arr ->
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          dao.upsertBookmark(
            BookmarkEntity(
              bookId = o.getInt("bookId"),
              chapter = o.getInt("chapter"),
              verse = o.getInt("verse"),
              versionId = o.optString("versionId", "ACF"),
              verseText = o.optString("verseText", ""),
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            )
          )
          restoredCount++
        }
      }

      root.optJSONArray("highlights")?.let { arr ->
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          dao.upsertHighlight(
            HighlightEntity(
              bookId = o.getInt("bookId"),
              chapter = o.getInt("chapter"),
              verse = o.getInt("verse"),
              colorId = o.getString("colorId"),
              versionId = o.optString("versionId", "ACF"),
              verseText = o.optString("verseText", ""),
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            )
          )
          restoredCount++
        }
      }

      root.optJSONArray("notes")?.let { arr ->
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          dao.upsertNote(
            NoteEntity(
              bookId = o.getInt("bookId"),
              chapter = o.getInt("chapter"),
              verse = o.getInt("verse"),
              versionId = o.optString("versionId", "ACF"),
              verseText = o.optString("verseText", ""),
              content = o.getString("content"),
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
              updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
            )
          )
          restoredCount++
        }
      }

      root.optJSONArray("planProgress")?.let { arr ->
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          dao.upsertPlanProgress(
            PlanProgressEntity(
              planId = o.getString("planId"),
              dayNumber = o.getInt("dayNumber"),
              completed = o.getBoolean("completed"),
              completedAt = o.optLong("completedAt", System.currentTimeMillis()),
            )
          )
          restoredCount++
        }
      }
      restoredCount
    }
  }
}
