package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.BibleViewModel
import com.example.ui.audio.LocalUiSoundManager
import com.example.ui.audio.UiSound
import com.example.ui.audio.UiSoundManager
import com.example.ui.components.gameClickable
import com.example.ui.screens.DevotionalScreen
import com.example.ui.screens.LaunchMenuScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ReadingPlansScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.VersionsScreen
import com.example.ui.theme.PalavraTheme
import com.example.ui.theme.RajdhaniFontFamily

object AppRoutes {
  const val MENU = "menu"
  const val READER = "reader"
  const val SEARCH = "search"
  const val STUDY = "study"
  const val VERSIONS = "versions"
  const val DEVOTIONAL = "devotional"
  const val PLANS = "plans"
}

private data class NavDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
  val sound: UiSound = UiSound.TAB,
)

private val bibleAreaDestinations = listOf(
  NavDestination(
    route = AppRoutes.MENU,
    labelRes = R.string.nav_menu,
    selectedIcon = Icons.Filled.GridView,
    unselectedIcon = Icons.Outlined.GridView,
    testTag = "nav_menu",
    sound = UiSound.BACK,
  ),
  NavDestination(
    route = AppRoutes.READER,
    labelRes = R.string.nav_read,
    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
    testTag = "nav_bible",
  ),
  NavDestination(
    route = AppRoutes.SEARCH,
    labelRes = R.string.nav_search,
    selectedIcon = Icons.Filled.Search,
    unselectedIcon = Icons.Outlined.Search,
    testTag = "nav_search",
  ),
  NavDestination(
    route = AppRoutes.STUDY,
    labelRes = R.string.nav_study,
    selectedIcon = Icons.Filled.Bookmarks,
    unselectedIcon = Icons.Outlined.Bookmarks,
    testTag = "nav_study",
  ),
  NavDestination(
    route = AppRoutes.VERSIONS,
    labelRes = R.string.nav_versions,
    selectedIcon = Icons.Filled.LibraryBooks,
    unselectedIcon = Icons.Outlined.LibraryBooks,
    testTag = "nav_versions",
  ),
)

private val bibleAreaRoutes = setOf(
  AppRoutes.READER,
  AppRoutes.SEARCH,
  AppRoutes.STUDY,
  AppRoutes.VERSIONS,
)

class MainActivity : ComponentActivity() {

  private val viewModel: BibleViewModel by viewModels {
    val app = application as PalavraApp
    BibleViewModel.Factory(app.repository, app.preferences)
  }

  private val soundManager = UiSoundManager()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val settings by viewModel.settings.collectAsStateWithLifecycle()
      LaunchedEffect(settings.soundEnabled) {
        soundManager.enabled = settings.soundEnabled
      }
      CompositionLocalProvider(LocalUiSoundManager provides soundManager) {
        PalavraTheme(themeMode = settings.themeMode) {
          PalavraRoot(viewModel = viewModel)
        }
      }
    }
  }

  override fun onDestroy() {
    soundManager.release()
    super.onDestroy()
  }
}

@Composable
private fun PalavraRoot(viewModel: BibleViewModel) {
  val context = LocalContext.current
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.MENU
  val snackbarHostState = remember { SnackbarHostState() }

  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val chapterState by viewModel.chapterState.collectAsStateWithLifecycle()
  val versionMetas by viewModel.versionMetas.collectAsStateWithLifecycle()
  val versionStats by viewModel.versionStats.collectAsStateWithLifecycle()
  val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
  val highlights by viewModel.highlights.collectAsStateWithLifecycle()
  val notes by viewModel.notes.collectAsStateWithLifecycle()
  val planProgress by viewModel.planProgress.collectAsStateWithLifecycle()
  val completedDevotionals by viewModel.completedDevotionals.collectAsStateWithLifecycle()
  val devotionalJournal by viewModel.devotionalJournal.collectAsStateWithLifecycle()
  val searchState by viewModel.searchState.collectAsStateWithLifecycle()
  val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
  val verseComparison by viewModel.verseComparison.collectAsStateWithLifecycle()
  val chapterBookmarks by viewModel.chapterBookmarks.collectAsStateWithLifecycle()
  val chapterHighlights by viewModel.chapterHighlights.collectAsStateWithLifecycle()
  val chapterNotes by viewModel.chapterNotes.collectAsStateWithLifecycle()

  val activity = context as? ComponentActivity
  DisposableEffect(currentRoute, settings.keepScreenOn) {
    if (currentRoute == AppRoutes.READER && settings.keepScreenOn) {
      activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose {
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  fun returnToMenu() {
    navController.navigate(AppRoutes.MENU) {
      popUpTo(navController.graph.findStartDestination().id) {
        inclusive = false
      }
      launchSingleTop = true
    }
  }

  fun navigateArea(route: String) {
    if (route == AppRoutes.MENU) {
      returnToMenu()
      return
    }
    navController.navigate(route) {
      popUpTo(AppRoutes.MENU) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun openChapterAndRead(bookId: Int, chapter: Int, verse: Int?) {
    viewModel.openChapter(bookId, chapter, verse)
    navController.navigate(AppRoutes.READER) {
      launchSingleTop = true
    }
  }

  val showBibleDock = currentRoute in bibleAreaRoutes

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp && showBibleDock

    if (useRail) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxHeight(),
        ) {
          bibleAreaDestinations.forEach { dest ->
            val selected = currentRoute == dest.route
            val label = stringResource(dest.labelRes)
            NavigationRailItem(
              selected = selected,
              onClick = { navigateArea(dest.route) },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = label,
                )
              },
              label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              modifier = Modifier.testTag(dest.testTag),
            )
          }
        }
        Scaffold(
          modifier = Modifier.weight(1f),
          containerColor = MaterialTheme.colorScheme.background,
          snackbarHost = { SnackbarHost(snackbarHostState) },
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
          ) {
            AppNavHost(
              navController = navController,
              viewModel = viewModel,
              settings = settings,
              chapterState = chapterState,
              versionMetas = versionMetas,
              versionStats = versionStats,
              bookmarks = bookmarks,
              highlights = highlights,
              notes = notes,
              planProgress = planProgress,
              completedDevotionals = completedDevotionals,
              devotionalJournal = devotionalJournal,
              searchState = searchState,
              downloadState = downloadState,
              verseComparison = verseComparison,
              chapterBookmarks = chapterBookmarks,
              chapterHighlights = chapterHighlights,
              chapterNotes = chapterNotes,
              onOpenChapter = ::openChapterAndRead,
              onNavigateArea = ::navigateArea,
              onReturnToMenu = ::returnToMenu,
              modifier = Modifier.widthIn(max = 880.dp),
            )
          }
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = if (currentRoute == AppRoutes.MENU) {
          WindowInsets(0, 0, 0, 0)
        } else {
          WindowInsets.statusBars
        },
        bottomBar = {
          if (showBibleDock) {
            HudBottomDock(
              currentRoute = currentRoute,
              hapticsEnabled = settings.hapticsEnabled,
              onNavigate = ::navigateArea,
            )
          }
        },
      ) { innerPadding ->
        val applyNavPadding = currentRoute == AppRoutes.DEVOTIONAL || currentRoute == AppRoutes.PLANS
        AppNavHost(
          navController = navController,
          viewModel = viewModel,
          settings = settings,
          chapterState = chapterState,
          versionMetas = versionMetas,
          versionStats = versionStats,
          bookmarks = bookmarks,
          highlights = highlights,
          notes = notes,
          planProgress = planProgress,
          completedDevotionals = completedDevotionals,
          devotionalJournal = devotionalJournal,
          searchState = searchState,
          downloadState = downloadState,
          verseComparison = verseComparison,
          chapterBookmarks = chapterBookmarks,
          chapterHighlights = chapterHighlights,
          chapterNotes = chapterNotes,
          onOpenChapter = ::openChapterAndRead,
          onNavigateArea = ::navigateArea,
          onReturnToMenu = ::returnToMenu,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .then(
              if (applyNavPadding) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
              else Modifier
            ),
        )
      }
    }
  }
}

@Composable
private fun HudBottomDock(
  currentRoute: String,
  hapticsEnabled: Boolean,
  onNavigate: (String) -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 10.dp, vertical = 8.dp),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        bibleAreaDestinations.forEach { dest ->
          val selected = currentRoute == dest.route
          val label = stringResource(dest.labelRes)
          val contentColor by animateColorAsState(
            targetValue = if (selected) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            label = "dock_item_color",
          )

          Column(
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
              .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                else Color.Transparent
              )
              .gameClickable(
                sound = dest.sound,
                hapticsEnabled = hapticsEnabled,
                onClick = { onNavigate(dest.route) },
              )
              .padding(vertical = 8.dp, horizontal = 2.dp)
              .testTag(dest.testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Box(
              modifier = Modifier
                .width(if (selected) 20.dp else 0.dp)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.primary),
            )
            Icon(
              imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
              contentDescription = label,
              tint = contentColor,
              modifier = Modifier.size(21.dp),
            )
            Text(
              text = label.uppercase(),
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = RajdhaniFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 0.9.sp,
              ),
              color = contentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AppNavHost(
  navController: androidx.navigation.NavHostController,
  viewModel: BibleViewModel,
  settings: com.example.data.prefs.ReaderSettings,
  chapterState: com.example.ui.ChapterUiState,
  versionMetas: List<com.example.data.db.VersionMetaEntity>,
  versionStats: Map<String, com.example.data.db.VersionStats>,
  bookmarks: List<com.example.data.db.BookmarkEntity>,
  highlights: List<com.example.data.db.HighlightEntity>,
  notes: List<com.example.data.db.NoteEntity>,
  planProgress: List<com.example.data.db.PlanProgressEntity>,
  completedDevotionals: Set<String>,
  devotionalJournal: List<com.example.data.db.DevotionalJournalEntity>,
  searchState: com.example.ui.SearchUiState,
  downloadState: com.example.ui.VersionDownloadState?,
  verseComparison: List<com.example.ui.VersionCompareItem>,
  chapterBookmarks: Set<Int>,
  chapterHighlights: Map<Int, com.example.data.db.HighlightEntity>,
  chapterNotes: Map<Int, com.example.data.db.NoteEntity>,
  onOpenChapter: (Int, Int, Int?) -> Unit,
  onNavigateArea: (String) -> Unit,
  onReturnToMenu: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  NavHost(
    navController = navController,
    startDestination = AppRoutes.MENU,
    modifier = modifier,
  ) {
    // --- Start Launcher Menu (Choose area: Bíblia, Devocional, Plano de Leitura) ---
    composable(AppRoutes.MENU) {
      LaunchMenuScreen(
        activeVersionId = settings.activeVersionId,
        lastBookId = settings.lastBookId,
        lastChapter = settings.lastChapter,
        soundEnabled = settings.soundEnabled,
        versionMetas = versionMetas,
        completedDevotionals = completedDevotionals,
        planProgress = planProgress,
        onToggleSound = viewModel::setSoundEnabled,
        onEnterBible = { onNavigateArea(AppRoutes.READER) },
        onEnterDevotional = { onNavigateArea(AppRoutes.DEVOTIONAL) },
        onEnterPlans = { onNavigateArea(AppRoutes.PLANS) },
        onEnterSearch = { onNavigateArea(AppRoutes.SEARCH) },
        onEnterVersions = { onNavigateArea(AppRoutes.VERSIONS) },
      )
    }

    // --- Dedicated Devotional Area ---
    composable(AppRoutes.DEVOTIONAL) {
      DevotionalScreen(
        activeVersionId = settings.activeVersionId,
        completedIds = completedDevotionals,
        journalEntries = devotionalJournal,
        onFetchVerse = viewModel::getVerseForDevotional,
        onToggleCompleted = viewModel::toggleDevotionalCompleted,
        onSaveJournal = viewModel::saveDevotionalJournal,
        onDeleteJournal = viewModel::deleteDevotionalJournal,
        onOpenChapter = onOpenChapter,
        onCopyVerse = { v -> viewModel.copyVerse(context, v) },
        onShareVerse = { v -> viewModel.shareVerse(context, v) },
        onBookmarkVerse = viewModel::toggleBookmark,
        onBackToMenu = onReturnToMenu,
      )
    }

    // --- Dedicated Reading Plans Area ---
    composable(AppRoutes.PLANS) {
      ReadingPlansScreen(
        planProgress = planProgress,
        onTogglePlanDay = viewModel::togglePlanDay,
        onOpenChapter = onOpenChapter,
        onBackToMenu = onReturnToMenu,
      )
    }

    // --- Bible Area Screens ---
    composable(AppRoutes.READER) {
      ReaderScreen(
        state = chapterState,
        settings = settings,
        versionMetas = versionMetas,
        versionStats = versionStats,
        bookmarkedVerses = chapterBookmarks,
        highlights = chapterHighlights,
        notes = chapterNotes,
        verseComparison = verseComparison,
        onLoadVerseNumbers = viewModel::loadPickerVerseNumbers,
        onSelectChapter = { b, c, v -> viewModel.openChapter(b, c, v) },
        onPrevChapter = viewModel::goPreviousChapter,
        onNextChapter = viewModel::goNextChapter,
        onRetryRemote = viewModel::retryLoadChapter,
        onSelectVersion = viewModel::selectActiveVersion,
        onToggleCompareMode = viewModel::toggleCompareMode,
        onSelectSecondaryVersion = viewModel::setSecondaryCompareVersion,
        onLoadVerseComparison = viewModel::loadVerseComparison,
        onToggleBookmark = viewModel::toggleBookmark,
        onSetHighlight = viewModel::setHighlight,
        onSaveNote = viewModel::saveNote,
        onCopyVerse = { v -> viewModel.copyVerse(context, v) },
        onShareVerse = { v -> viewModel.shareVerse(context, v) },
        onThemeChange = viewModel::setThemeMode,
        onFontChange = viewModel::setReadingFont,
        onFontSizeChange = viewModel::setFontSize,
        onSpacingChange = viewModel::setReadingSpacing,
        onParagraphModeChange = viewModel::setParagraphMode,
        onClearTargetScroll = viewModel::clearTargetVerseScroll,
      )
    }

    composable(AppRoutes.SEARCH) {
      SearchScreen(
        state = searchState,
        activeVersionId = settings.activeVersionId,
        versionMetas = versionMetas,
        onQueryChange = viewModel::updateSearchQuery,
        onToggleAllVersions = viewModel::toggleSearchAllVersions,
        onTestamentFilterChange = viewModel::setSearchTestamentFilter,
        onOpenChapter = onOpenChapter,
      )
    }

    composable(AppRoutes.STUDY) {
      StudyScreen(
        initialTab = 0,
        bookmarks = bookmarks,
        highlights = highlights,
        notes = notes,
        planProgress = planProgress,
        versionMetas = versionMetas,
        onOpenChapter = onOpenChapter,
        onDeleteBookmark = viewModel::toggleBookmarkDirect,
        onDeleteHighlight = viewModel::deleteHighlight,
        onSaveNote = viewModel::saveNote,
        onDeleteNote = viewModel::deleteNote,
        onTogglePlanDay = viewModel::togglePlanDay,
      )
    }

    composable(AppRoutes.VERSIONS) {
      VersionsScreen(
        settings = settings,
        versionMetas = versionMetas,
        versionStats = versionStats,
        downloadState = downloadState,
        onSelectActiveVersion = viewModel::selectActiveVersion,
        onDownloadFullVersion = viewModel::downloadFullVersion,
        onRemoveVersionCache = viewModel::removeVersionCache,
        onImportCustomJson = viewModel::importCustomJson,
        onBuildBackupJson = viewModel::buildBackupJson,
        onRestoreBackupJson = viewModel::restoreBackup,
        onThemeChange = viewModel::setThemeMode,
        onFontChange = viewModel::setReadingFont,
        onFontSizeChange = viewModel::setFontSize,
        onSpacingChange = viewModel::setReadingSpacing,
        onParagraphModeChange = viewModel::setParagraphMode,
        onKeepScreenOnChange = viewModel::setKeepScreenOn,
        onSoundEnabledChange = viewModel::setSoundEnabled,
        onHapticsEnabledChange = viewModel::setHapticsEnabled,
        onClearHistory = viewModel::clearHistory,
        onNotify = viewModel::notifyMessage,
      )
    }
  }
}
