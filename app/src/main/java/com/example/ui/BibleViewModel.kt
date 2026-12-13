package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.BookmarkEntity
import com.example.data.db.DevotionalJournalEntity
import com.example.data.db.HighlightEntity
import com.example.data.db.NoteEntity
import com.example.data.db.PlanProgressEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.VerseEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.db.VersionStats
import com.example.data.model.BibleCatalog
import com.example.data.model.BibleVersionInfo
import com.example.data.model.ParsedReference
import com.example.data.prefs.ReaderSettings
import com.example.data.prefs.UserPreferences
import com.example.data.repository.BibleRepository
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ReadingFont
import com.example.ui.theme.ReadingSpacing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStream
import java.util.Calendar

data class ChapterTarget(
  val bookId: Int = 19,
  val chapter: Int = 23,
  val highlightVerse: Int? = null,
)

data class VersionDownloadState(
  val versionId: String,
  val progress: Float,
  val statusMessage: String,
)

data class VersionCompareItem(
  val versionId: String,
  val versionCode: String,
  val versionName: String,
  val text: String?,
  val isLoading: Boolean = false,
)

data class ChapterUiState(
  val bookId: Int = 19,
  val chapter: Int = 23,
  val versionId: String = "ACF",
  val verses: List<VerseEntity> = emptyList(),
  val isLoadingRemote: Boolean = false,
  val remoteError: String? = null,
  val isCompareMode: Boolean = false,
  val secondaryVersionId: String = "NVI",
  val secondaryVerses: List<VerseEntity> = emptyList(),
  val isLoadingSecondary: Boolean = false,
  val targetVerseScroll: Int? = null,
)

data class SearchUiState(
  val query: String = "",
  val searchAllVersions: Boolean = false,
  val testamentFilter: String = "ALL", // ALL, OLD, NEW
  val parsedReference: ParsedReference? = null,
  val results: List<VerseEntity> = emptyList(),
  val isSearching: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class BibleViewModel(
  private val repository: BibleRepository,
  private val preferences: UserPreferences,
) : ViewModel() {

  private val _isReady = MutableStateFlow(false)
  val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

  val settings: StateFlow<ReaderSettings> = preferences.settingsFlow
    .stateIn(viewModelScope, SharingStarted.Eagerly, ReaderSettings())

  val versionMetas: StateFlow<List<VersionMetaEntity>> = repository.versionMetas
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val versionStats: StateFlow<Map<String, VersionStats>> = repository.versionStats
    .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.versionId } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val highlights: StateFlow<List<HighlightEntity>> = repository.highlights
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notes: StateFlow<List<NoteEntity>> = repository.notes
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val recentHistory: StateFlow<List<ReadingHistoryEntity>> = repository.recentHistory
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val planProgress: StateFlow<List<PlanProgressEntity>> = repository.planProgress
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val completedDevotionals: StateFlow<Set<String>> = repository.devotionalCompletions
    .combine(MutableStateFlow(Unit)) { list, _ -> list.map { it.devotionalId }.toSet() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val devotionalJournal: StateFlow<List<DevotionalJournalEntity>> = repository.devotionalJournal
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _target = MutableStateFlow(ChapterTarget(19, 23, null))
  val target: StateFlow<ChapterTarget> = _target.asStateFlow()

  private val _chapterState = MutableStateFlow(ChapterUiState())
  val chapterState: StateFlow<ChapterUiState> = _chapterState.asStateFlow()

  private val _dailyVerse = MutableStateFlow<VerseEntity?>(null)
  val dailyVerse: StateFlow<VerseEntity?> = _dailyVerse.asStateFlow()

  private val _searchState = MutableStateFlow(SearchUiState())
  val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

  private val _downloadState = MutableStateFlow<VersionDownloadState?>(null)
  val downloadState: StateFlow<VersionDownloadState?> = _downloadState.asStateFlow()

  private val _verseComparison = MutableStateFlow<List<VersionCompareItem>>(emptyList())
  val verseComparison: StateFlow<List<VersionCompareItem>> = _verseComparison.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  val chapterBookmarks: StateFlow<Set<Int>> = _target.flatMapLatest { t ->
    repository.observeChapterBookmarks(t.bookId, t.chapter)
  }.combine(MutableStateFlow(Unit)) { list, _ ->
    list.map { it.verse }.toSet()
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val chapterHighlights: StateFlow<Map<Int, HighlightEntity>> = _target.flatMapLatest { t ->
    repository.observeChapterHighlights(t.bookId, t.chapter)
  }.combine(MutableStateFlow(Unit)) { list, _ ->
    list.associateBy { it.verse }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val chapterNotes: StateFlow<Map<Int, NoteEntity>> = _target.flatMapLatest { t ->
    repository.observeChapterNotes(t.bookId, t.chapter)
  }.combine(MutableStateFlow(Unit)) { list, _ ->
    list.associateBy { it.verse }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  private var chapterJob: Job? = null
  private var secondaryJob: Job? = null
  private var searchJob: Job? = null
  private var initializedFromPrefs = false

  init {
    viewModelScope.launch {
      preferences.ensureDarkDefaultMigration()
      repository.ensureSeeded()
      _isReady.value = true
      refreshDailyVerse(settings.value.activeVersionId)
    }

    viewModelScope.launch {
      preferences.settingsFlow.collect { pref ->
        if (!initializedFromPrefs) {
          initializedFromPrefs = true
          _target.value = ChapterTarget(pref.lastBookId, pref.lastChapter, null)
          val defaultSecondary = if (pref.activeVersionId == "NVI") "ACF" else "NVI"
          _chapterState.value = _chapterState.value.copy(
            secondaryVersionId = defaultSecondary
          )
        }
        loadChapter(
          versionId = pref.activeVersionId,
          bookId = _target.value.bookId,
          chapter = _target.value.chapter,
          targetVerse = _target.value.highlightVerse,
          recordInHistory = false,
        )
        refreshDailyVerse(pref.activeVersionId)
      }
    }
  }

  private fun refreshDailyVerse(preferredVersionId: String) {
    viewModelScope.launch {
      val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
      val ref = BibleCatalog.dailyVerses[dayOfYear % BibleCatalog.dailyVerses.size]
      val verse = repository.getSingleVerse(preferredVersionId, ref.bookId, ref.chapter, ref.verse)
        ?: repository.getSingleVerse("ACF", ref.bookId, ref.chapter, ref.verse)
        ?: repository.getSingleVerse("NVI", ref.bookId, ref.chapter, ref.verse)
      _dailyVerse.value = verse
    }
  }

  fun openChapter(bookId: Int, chapter: Int, highlightVerse: Int? = null) {
    val book = BibleCatalog.bookById(bookId)
    val clampedChapter = chapter.coerceIn(1, book.chapters)
    _target.value = ChapterTarget(bookId, clampedChapter, highlightVerse)
    viewModelScope.launch {
      preferences.setLastRead(bookId, clampedChapter)
      repository.recordHistory(bookId, clampedChapter, settings.value.activeVersionId)
    }
    loadChapter(
      versionId = settings.value.activeVersionId,
      bookId = bookId,
      chapter = clampedChapter,
      targetVerse = highlightVerse,
      recordInHistory = true,
    )
    if (_chapterState.value.isCompareMode) {
      loadSecondaryChapter(_chapterState.value.secondaryVersionId, bookId, clampedChapter)
    }
  }

  fun clearTargetVerseScroll() {
    _chapterState.value = _chapterState.value.copy(targetVerseScroll = null)
  }

  fun goPreviousChapter() {
    val curBook = _target.value.bookId
    val curCh = _target.value.chapter
    if (curCh > 1) {
      openChapter(curBook, curCh - 1)
    } else if (curBook > 1) {
      val prevBook = BibleCatalog.bookById(curBook - 1)
      openChapter(prevBook.id, prevBook.chapters)
    }
  }

  fun goNextChapter() {
    val curBook = BibleCatalog.bookById(_target.value.bookId)
    val curCh = _target.value.chapter
    if (curCh < curBook.chapters) {
      openChapter(curBook.id, curCh + 1)
    } else if (curBook.id < 66) {
      openChapter(curBook.id + 1, 1)
    }
  }

  fun retryLoadChapter() {
    loadChapter(
      versionId = settings.value.activeVersionId,
      bookId = _target.value.bookId,
      chapter = _target.value.chapter,
      targetVerse = null,
      forceRemote = true,
      recordInHistory = false,
    )
  }

  private fun loadChapter(
    versionId: String,
    bookId: Int,
    chapter: Int,
    targetVerse: Int? = null,
    forceRemote: Boolean = false,
    recordInHistory: Boolean = false,
  ) {
    chapterJob?.cancel()
    chapterJob = viewModelScope.launch {
      val local = repository.getChapterLocal(versionId, bookId, chapter)
      _chapterState.value = _chapterState.value.copy(
        bookId = bookId,
        chapter = chapter,
        versionId = versionId,
        verses = local,
        isLoadingRemote = false,
        remoteError = null,
        targetVerseScroll = targetVerse,
      )

      if (recordInHistory && local.isNotEmpty()) {
        repository.recordHistory(bookId, chapter, versionId)
      }

      if (local.isEmpty() || forceRemote) {
        val versionInfo = BibleCatalog.versions.find { it.id == versionId }
        if (versionInfo?.bollsCode != null) {
          _chapterState.value = _chapterState.value.copy(isLoadingRemote = true, remoteError = null)
          val result = repository.fetchAndCacheChapter(versionId, bookId, chapter)
          result.fold(
            onSuccess = { fetched ->
              _chapterState.value = _chapterState.value.copy(
                verses = fetched,
                isLoadingRemote = false,
                remoteError = null,
              )
              if (recordInHistory) {
                repository.recordHistory(bookId, chapter, versionId)
              }
            },
            onFailure = { err ->
              _chapterState.value = _chapterState.value.copy(
                isLoadingRemote = false,
                remoteError = err.message ?: "Não foi possível carregar este capítulo online.",
              )
            }
          )
        } else if (local.isEmpty()) {
          _chapterState.value = _chapterState.value.copy(
            isLoadingRemote = false,
            remoteError = "Este capítulo ainda não está salvo offline nesta versão. Baixe a versão completa na aba Versões.",
          )
        }
      }
    }
  }

  fun toggleCompareMode(enabled: Boolean) {
    var sec = _chapterState.value.secondaryVersionId
    if (sec == settings.value.activeVersionId) {
      sec = if (sec == "ACF") "NVI" else "ACF"
    }
    _chapterState.value = _chapterState.value.copy(
      isCompareMode = enabled,
      secondaryVersionId = sec,
    )
    if (enabled) {
      loadSecondaryChapter(sec, _target.value.bookId, _target.value.chapter)
    }
  }

  fun setSecondaryCompareVersion(versionId: String) {
    _chapterState.value = _chapterState.value.copy(secondaryVersionId = versionId)
    if (_chapterState.value.isCompareMode) {
      loadSecondaryChapter(versionId, _target.value.bookId, _target.value.chapter)
    }
  }

  private fun loadSecondaryChapter(versionId: String, bookId: Int, chapter: Int) {
    secondaryJob?.cancel()
    secondaryJob = viewModelScope.launch {
      val local = repository.getChapterLocal(versionId, bookId, chapter)
      _chapterState.value = _chapterState.value.copy(
        secondaryVerses = local,
        isLoadingSecondary = local.isEmpty(),
      )
      if (local.isEmpty()) {
        val result = repository.fetchAndCacheChapter(versionId, bookId, chapter)
        result.fold(
          onSuccess = { fetched ->
            _chapterState.value = _chapterState.value.copy(
              secondaryVerses = fetched,
              isLoadingSecondary = false,
            )
          },
          onFailure = {
            _chapterState.value = _chapterState.value.copy(isLoadingSecondary = false)
          }
        )
      }
    }
  }

  fun selectActiveVersion(versionId: String) {
    viewModelScope.launch {
      preferences.setActiveVersion(versionId)
      val code = versionMetas.value.find { it.versionId == versionId }?.code
        ?: BibleCatalog.versions.find { it.id == versionId }?.code
        ?: versionId
      _messages.emit("Versão ativa alterada para $code")
    }
  }

  fun loadVerseComparison(bookId: Int, chapter: Int, verse: Int) {
    viewModelScope.launch {
      val allMetas = versionMetas.value
      val catalogIds = BibleCatalog.versions.map { it.id } + allMetas.filter { it.isCustom }.map { it.versionId }
      val distinctIds = catalogIds.distinct()
      val localMap = repository.getVerseAcrossVersions(bookId, chapter, verse).associateBy { it.versionId }

      val items = distinctIds.map { vid ->
        val info = BibleCatalog.versions.find { it.id == vid }
        val meta = allMetas.find { it.versionId == vid }
        VersionCompareItem(
          versionId = vid,
          versionCode = meta?.code ?: info?.code ?: vid,
          versionName = meta?.name ?: info?.name ?: vid,
          text = localMap[vid]?.text,
          isLoading = localMap[vid] == null && info?.bollsCode != null,
        )
      }
      _verseComparison.value = items

      // Try to fetch missing verses for online-capable versions in parallel/sequence
      items.forEach { item ->
        if (item.text == null) {
          val info = BibleCatalog.versions.find { it.id == item.versionId }
          if (info?.bollsCode != null) {
            val res = repository.fetchAndCacheChapter(item.versionId, bookId, chapter)
            val found = res.getOrNull()?.find { it.verse == verse }?.text
            _verseComparison.value = _verseComparison.value.map { existing ->
              if (existing.versionId == item.versionId) {
                existing.copy(text = found, isLoading = false)
              } else {
                existing
              }
            }
          }
        }
      }
    }
  }

  // --- Downloads & Custom Import ---
  fun downloadFullVersion(versionInfo: BibleVersionInfo) {
    if (_downloadState.value != null) {
      viewModelScope.launch { _messages.emit("Aguarde o download em andamento concluir.") }
      return
    }
    viewModelScope.launch {
      _downloadState.value = VersionDownloadState(versionInfo.id, 0.02f, "Iniciando download...")
      val result = repository.downloadFullVersion(versionInfo) { progress, msg ->
        _downloadState.value = VersionDownloadState(versionInfo.id, progress, msg)
      }
      _downloadState.value = null
      result.fold(
        onSuccess = { count ->
          _messages.emit("${versionInfo.code} baixada offline ($count versículos)!")
          if (settings.value.activeVersionId == versionInfo.id) {
            loadChapter(versionInfo.id, _target.value.bookId, _target.value.chapter)
          }
        },
        onFailure = { err ->
          _messages.emit(err.message ?: "Falha ao baixar ${versionInfo.code}.")
        }
      )
    }
  }

  fun importCustomJson(code: String, name: String, language: String, stream: InputStream) {
    viewModelScope.launch {
      _downloadState.value = VersionDownloadState("CUSTOM", 0.35f, "Importando arquivo JSON...")
      val result = repository.importCustomBibleJson(code, name, language, stream)
      _downloadState.value = null
      result.fold(
        onSuccess = { meta ->
          preferences.setActiveVersion(meta.versionId)
          _messages.emit("Versão ${meta.code} importada (${meta.verseCount} versículos)!")
        },
        onFailure = { err ->
          _messages.emit("Erro ao importar: ${err.message ?: "formato inválido"}")
        }
      )
    }
  }

  fun removeVersionCache(versionId: String, isCustom: Boolean) {
    viewModelScope.launch {
      repository.removeVersionCache(versionId, isCustom)
      if (isCustom && settings.value.activeVersionId == versionId) {
        preferences.setActiveVersion("ACF")
      }
      _messages.emit("Cache local removido com segurança.")
      if (settings.value.activeVersionId == versionId) {
        loadChapter("ACF", _target.value.bookId, _target.value.chapter)
      }
    }
  }

  // --- Search ---
  fun updateSearchQuery(query: String) {
    val parsed = BibleCatalog.parseReference(query)
    _searchState.value = _searchState.value.copy(query = query, parsedReference = parsed)
    searchJob?.cancel()
    if (query.trim().length < 2) {
      _searchState.value = _searchState.value.copy(results = emptyList(), isSearching = false)
      return
    }
    searchJob = viewModelScope.launch {
      delay(240)
      runSearch()
    }
  }

  fun toggleSearchAllVersions(all: Boolean) {
    _searchState.value = _searchState.value.copy(searchAllVersions = all)
    if (_searchState.value.query.trim().length >= 2) {
      searchJob?.cancel()
      searchJob = viewModelScope.launch { runSearch() }
    }
  }

  fun setSearchTestamentFilter(filter: String) {
    _searchState.value = _searchState.value.copy(testamentFilter = filter)
    if (_searchState.value.query.trim().length >= 2) {
      searchJob?.cancel()
      searchJob = viewModelScope.launch { runSearch() }
    }
  }

  private suspend fun runSearch() {
    val st = _searchState.value
    _searchState.value = st.copy(isSearching = true)
    val versionFilter = if (st.searchAllVersions) null else settings.value.activeVersionId
    val rawResults = repository.searchVerses(st.query, versionFilter, 180)
    val filtered = when (st.testamentFilter) {
      "OLD" -> rawResults.filter { it.bookId <= 39 }
      "NEW" -> rawResults.filter { it.bookId >= 40 }
      else -> rawResults
    }
    _searchState.value = _searchState.value.copy(results = filtered, isSearching = false)
  }

  // --- Personal Study Actions ---
  fun toggleBookmark(verse: VerseEntity) {
    val currentlyBookmarked = bookmarks.value.any {
      it.bookId == verse.bookId && it.chapter == verse.chapter && it.verse == verse.verse
    }
    viewModelScope.launch {
      repository.toggleBookmark(
        bookId = verse.bookId,
        chapter = verse.chapter,
        verse = verse.verse,
        versionId = verse.versionId,
        text = verse.text,
        currentlyBookmarked = currentlyBookmarked,
      )
      _messages.emit(if (currentlyBookmarked) "Favorito removido" else "Versículo salvo nos favoritos")
    }
  }

  fun toggleBookmarkDirect(bookmark: BookmarkEntity) {
    viewModelScope.launch {
      repository.deleteBookmark(bookmark.bookId, bookmark.chapter, bookmark.verse)
      _messages.emit("Favorito removido")
    }
  }

  fun setHighlight(verse: VerseEntity, colorId: String?) {
    viewModelScope.launch {
      repository.setHighlight(
        bookId = verse.bookId,
        chapter = verse.chapter,
        verse = verse.verse,
        colorId = colorId,
        versionId = verse.versionId,
        text = verse.text,
      )
    }
  }

  fun deleteHighlight(h: HighlightEntity) {
    viewModelScope.launch {
      repository.deleteHighlight(h.bookId, h.chapter, h.verse)
      _messages.emit("Destaque removido")
    }
  }

  fun saveNote(bookId: Int, chapter: Int, verse: Int, versionId: String, verseText: String, content: String) {
    viewModelScope.launch {
      repository.saveNote(bookId, chapter, verse, versionId, verseText, content)
      _messages.emit(if (content.isBlank()) "Anotação removida" else "Anotação salva")
    }
  }

  fun deleteNote(note: NoteEntity) {
    viewModelScope.launch {
      repository.deleteNote(note.bookId, note.chapter, note.verse)
      _messages.emit("Anotação excluída")
    }
  }

  fun togglePlanDay(planId: String, dayNumber: Int, completed: Boolean) {
    viewModelScope.launch {
      repository.togglePlanDay(planId, dayNumber, completed)
    }
  }

  fun toggleDevotionalCompleted(devotionalId: String, completed: Boolean) {
    viewModelScope.launch {
      repository.toggleDevotionalCompleted(devotionalId, completed)
      _messages.emit(if (completed) "Devocional concluído!" else "Devocional desmarcado")
    }
  }

  fun saveDevotionalJournal(id: Long = 0, devotionalId: String, title: String, content: String) {
    viewModelScope.launch {
      repository.saveDevotionalJournal(id, devotionalId, title, content)
      _messages.emit("Reflexão salva no diário")
    }
  }

  fun deleteDevotionalJournal(id: Long) {
    viewModelScope.launch {
      repository.deleteDevotionalJournal(id)
      _messages.emit("Registro excluído do diário")
    }
  }

  suspend fun getVerseForDevotional(bookId: Int, chapter: Int, verse: Int, preferredVersionId: String): VerseEntity? {
    return repository.getSingleVerse(preferredVersionId, bookId, chapter, verse)
      ?: repository.getSingleVerse("ACF", bookId, chapter, verse)
      ?: repository.getSingleVerse("NVI", bookId, chapter, verse)
      ?: repository.getSingleVerse("AA", bookId, chapter, verse)
  }

  /**
   * Returns sorted verse numbers for a chapter (from local Room first; fetches online if empty).
   */
  suspend fun loadPickerVerseNumbers(bookId: Int, chapter: Int): List<Int> {
    val active = settings.value.activeVersionId
    val local = repository.getChapterLocal(active, bookId, chapter)
    if (local.isNotEmpty()) {
      return local.map { it.verse }.sorted()
    }
    val fetched = repository.fetchAndCacheChapter(active, bookId, chapter).getOrNull()
    if (!fetched.isNullOrEmpty()) {
      return fetched.map { it.verse }.sorted()
    }
    // Fallback to any built-in seed version if available offline
    val fallback = repository.getChapterLocal("ACF", bookId, chapter)
      .ifEmpty { repository.getChapterLocal("NVI", bookId, chapter) }
      .ifEmpty { repository.getChapterLocal("AA", bookId, chapter) }
    return fallback.map { it.verse }.sorted()
  }

  fun clearHistory() {
    viewModelScope.launch {
      repository.clearHistory()
      _messages.emit("Histórico limpo")
    }
  }

  // --- Backup Export / Restore ---
  suspend fun buildBackupJson(): String = repository.exportPersonalBackupJson()

  fun restoreBackup(json: String) {
    viewModelScope.launch {
      val result = repository.restorePersonalBackupJson(json)
      result.fold(
        onSuccess = { count -> _messages.emit("Backup restaurado ($count registros).") },
        onFailure = { err -> _messages.emit("Erro ao restaurar backup: ${err.message}") },
      )
    }
  }

  // --- Reader Preferences ---
  fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { preferences.setThemeMode(mode) }
  fun setReadingFont(font: ReadingFont) = viewModelScope.launch { preferences.setReadingFont(font) }
  fun setFontSize(sizeSp: Float) = viewModelScope.launch { preferences.setFontSize(sizeSp) }
  fun setReadingSpacing(spacing: ReadingSpacing) = viewModelScope.launch { preferences.setReadingSpacing(spacing) }
  fun setParagraphMode(enabled: Boolean) = viewModelScope.launch { preferences.setParagraphMode(enabled) }
  fun setKeepScreenOn(enabled: Boolean) = viewModelScope.launch { preferences.setKeepScreenOn(enabled) }
  fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { preferences.setSoundEnabled(enabled) }
  fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { preferences.setHapticsEnabled(enabled) }

  // --- System Share & Copy Helpers ---
  fun copyVerse(context: Context, verse: VerseEntity) {
    val ref = BibleCatalog.formatReference(verse.bookId, verse.chapter, verse.verse)
    val versionCode = versionMetas.value.find { it.versionId == verse.versionId }?.code ?: verse.versionId
    val formatted = "“${verse.text}”\n— $ref ($versionCode)"
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Versículo", formatted))
    viewModelScope.launch { _messages.emit("Versículo copiado") }
  }

  fun shareVerse(context: Context, verse: VerseEntity) {
    val ref = BibleCatalog.formatReference(verse.bookId, verse.chapter, verse.verse)
    val versionCode = versionMetas.value.find { it.versionId == verse.versionId }?.code ?: verse.versionId
    val formatted = "“${verse.text}”\n— $ref ($versionCode)"
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, formatted)
    }
    context.startActivity(Intent.createChooser(intent, "Compartilhar versículo"))
  }

  fun notifyMessage(msg: String) {
    viewModelScope.launch { _messages.emit(msg) }
  }

  class Factory(
    private val repository: BibleRepository,
    private val preferences: UserPreferences,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return BibleViewModel(repository, preferences) as T
    }
  }
}
