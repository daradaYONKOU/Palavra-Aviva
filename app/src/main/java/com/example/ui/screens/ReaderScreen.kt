package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CutCornerShape
import com.example.ui.audio.UiSound
import com.example.ui.components.HudBackdrop
import com.example.ui.components.gameClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.HighlightEntity
import com.example.data.db.NoteEntity
import com.example.data.db.VerseEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.db.VersionStats
import com.example.data.model.BibleCatalog
import com.example.data.prefs.ReaderSettings
import com.example.ui.ChapterUiState
import com.example.ui.VersionCompareItem
import com.example.ui.components.AppearanceSettingsSheet
import com.example.ui.components.BookChapterVersePickerSheet
import com.example.ui.components.NoteEditorSheet
import com.example.ui.components.VerseActionSheet
import com.example.ui.components.VerseCompareSheet
import com.example.ui.components.VersionBadge
import com.example.ui.components.VersionPickerSheet
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HighlightColor
import com.example.ui.theme.LocalIsDarkReadingTheme
import com.example.ui.theme.ReadingFont
import com.example.ui.theme.ReadingSpacing
import kotlinx.coroutines.delay

@Composable
fun ReaderScreen(
  state: ChapterUiState,
  settings: ReaderSettings,
  versionMetas: List<VersionMetaEntity>,
  versionStats: Map<String, VersionStats>,
  bookmarkedVerses: Set<Int>,
  highlights: Map<Int, HighlightEntity>,
  notes: Map<Int, NoteEntity>,
  verseComparison: List<VersionCompareItem>,
  onLoadVerseNumbers: suspend (Int, Int) -> List<Int>,
  onSelectChapter: (Int, Int, Int?) -> Unit,
  onPrevChapter: () -> Unit,
  onNextChapter: () -> Unit,
  onRetryRemote: () -> Unit,
  onSelectVersion: (String) -> Unit,
  onToggleCompareMode: (Boolean) -> Unit,
  onSelectSecondaryVersion: (String) -> Unit,
  onLoadVerseComparison: (Int, Int, Int) -> Unit,
  onToggleBookmark: (VerseEntity) -> Unit,
  onSetHighlight: (VerseEntity, String?) -> Unit,
  onSaveNote: (Int, Int, Int, String, String, String) -> Unit,
  onCopyVerse: (VerseEntity) -> Unit,
  onShareVerse: (VerseEntity) -> Unit,
  onThemeChange: (AppThemeMode) -> Unit,
  onFontChange: (ReadingFont) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onSpacingChange: (ReadingSpacing) -> Unit,
  onParagraphModeChange: (Boolean) -> Unit,
  onClearTargetScroll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val book = BibleCatalog.bookById(state.bookId)
  val isDark = LocalIsDarkReadingTheme.current
  val primaryCode = versionMetas.find { it.versionId == state.versionId }?.code
    ?: BibleCatalog.versions.find { it.id == state.versionId }?.code
    ?: state.versionId
  val secondaryCode = versionMetas.find { it.versionId == state.secondaryVersionId }?.code
    ?: BibleCatalog.versions.find { it.id == state.secondaryVersionId }?.code
    ?: state.secondaryVersionId

  val secondaryMap = remember(state.secondaryVerses) {
    state.secondaryVerses.associateBy { it.verse }
  }

  var showBookPicker by remember { mutableStateOf(false) }
  var showVersionPicker by remember { mutableStateOf(false) }
  var showSecondaryVersionPicker by remember { mutableStateOf(false) }
  var showAppearanceSheet by remember { mutableStateOf(false) }
  var actionVerse by remember { mutableStateOf<VerseEntity?>(null) }
  var noteVerse by remember { mutableStateOf<VerseEntity?>(null) }
  var compareVerse by remember { mutableStateOf<VerseEntity?>(null) }

  var flashedVerse by remember { mutableStateOf<Int?>(null) }

  val listState = rememberLazyListState()

  LaunchedEffect(state.bookId, state.chapter, state.targetVerseScroll, state.verses.size) {
    val targetV = state.targetVerseScroll
    if (targetV != null && state.verses.isNotEmpty()) {
      val idx = state.verses.indexOfFirst { it.verse == targetV }
      if (idx >= 0) {
        listState.animateScrollToItem(idx + 1)
        flashedVerse = targetV
        onClearTargetScroll()
        delay(2600)
        if (flashedVerse == targetV) flashedVerse = null
      }
    } else if (targetV == null && state.verses.isNotEmpty()) {
      listState.scrollToItem(0)
    }
  }

  HudBackdrop(modifier = modifier) {
    Column(modifier = Modifier.fillMaxSize()) {
      // --- Top Reader Bar ---
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
      ) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              modifier = Modifier
                .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
                .gameClickable(sound = UiSound.CLICK) { showBookPicker = true }
                .testTag("reader_book_picker_button"),
              shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${book.name} ${state.chapter}".uppercase(),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "▾",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            Surface(
              modifier = Modifier
                .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                .gameClickable(sound = UiSound.CLICK) { showVersionPicker = true }
                .testTag("reader_version_picker_button"),
              shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "$primaryCode ▾",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
              onClick = { onToggleCompareMode(!state.isCompareMode) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("reader_compare_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                contentDescription = stringResource(R.string.cd_compare),
                tint = if (state.isCompareMode) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
            }

            IconButton(
              onClick = { showAppearanceSheet = true },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("reader_appearance_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.TextFields,
                contentDescription = stringResource(R.string.cd_font_settings),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (state.isCompareMode) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "Paralelo:",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                VersionBadge(code = primaryCode, highlighted = true)
                Text("×", style = MaterialTheme.typography.labelMedium)
                Surface(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showSecondaryVersionPicker = true }
                    .testTag("reader_secondary_version_button"),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = "$secondaryCode ▾",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
              Text(
                text = "Fechar",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .clickable { onToggleCompareMode(false) }
                  .padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }

      // --- Main Scripture Canvas ---
      AnimatedContent(
        targetState = Triple(state.bookId, state.chapter, state.versionId),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = Modifier.weight(1f),
        label = "chapter_transition",
      ) { _ ->
        when {
          state.isLoadingRemote && state.verses.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(
                  text = "Carregando ${book.name} ${state.chapter} ($primaryCode)...",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          state.verses.isEmpty() -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.CloudOff,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(44.dp),
                )
                Text(
                  text = "${book.name} ${state.chapter} ainda não está salvo offline",
                  style = MaterialTheme.typography.headlineSmall,
                  textAlign = TextAlign.Center,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = state.remoteError
                    ?: "Conecte-se à internet para carregar este capítulo ou baixe a versão completa em Versões.",
                  style = MaterialTheme.typography.bodyMedium,
                  textAlign = TextAlign.Center,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Button(onClick = onRetryRemote, modifier = Modifier.testTag("reader_retry_button")) {
                    Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tentar carregar")
                  }
                  if (state.versionId != "ACF") {
                    OutlinedButton(onClick = { onSelectVersion("ACF") }) {
                      Text("Abrir em ACF")
                    }
                  }
                }
              }
            }
          }

          else -> {
            val fontSize = settings.fontSizeSp.sp
            val lineHeight = (settings.fontSizeSp * settings.readingSpacing.multiplier).sp
            val readingFamily = settings.readingFont.family
            val isSparseSeed = state.verses.size <= 10 &&
              (state.verses.firstOrNull()?.verse ?: 1) > 1 ||
              (state.bookId == 1 && state.chapter == 1 && state.verses.size == 5) ||
              (state.bookId == 43 && state.chapter == 3 && state.verses.size == 3) ||
              (state.bookId == 43 && state.chapter == 14 && state.verses.size == 7) ||
              (state.bookId == 50 && state.chapter == 4 && state.verses.size == 10)

            LazyColumn(
              state = listState,
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = 24.dp,
                bottom = 96.dp,
              ),
            ) {
              // Chapter Title Header
              item(key = "header") {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = book.testament.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = MaterialTheme.colorScheme.secondary,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = book.name,
                    style = MaterialTheme.typography.displayLarge.copy(
                      fontFamily = readingFamily,
                      fontSize = 32.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "Capítulo ${state.chapter} · $primaryCode",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(14.dp))
                  Box(
                    modifier = Modifier
                      .width(56.dp)
                      .height(2.dp)
                      .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                  )
                }
              }

              if (settings.paragraphMode && !state.isCompareMode) {
                item(key = "paragraph_block") {
                  val annotated = buildAnnotatedString {
                    state.verses.forEachIndexed { idx, v ->
                      val hl = HighlightColor.fromId(highlights[v.verse]?.colorId)
                      val bg = if (hl != null) {
                        if (isDark) hl.darkColor else hl.lightColor
                      } else {
                        Color.Transparent
                      }
                      withStyle(
                        SpanStyle(
                          color = MaterialTheme.colorScheme.secondary,
                          fontSize = (settings.fontSizeSp * 0.68f).sp,
                          fontWeight = FontWeight.Bold,
                          baselineShift = BaselineShift.Superscript,
                          background = bg,
                        )
                      ) {
                        append("${v.verse} ")
                      }
                      withStyle(
                        SpanStyle(
                          color = MaterialTheme.colorScheme.onBackground,
                          background = bg,
                        )
                      ) {
                        append(v.text)
                      }
                      if (idx < state.verses.lastIndex) append("  ")
                    }
                  }
                  Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = readingFamily,
                      fontSize = fontSize,
                      lineHeight = lineHeight,
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { actionVerse = state.verses.first() },
                  )
                }
              } else {
                items(state.verses, key = { "${it.versionId}_${it.bookId}_${it.chapter}_${it.verse}" }) { verse ->
                  val hl = HighlightColor.fromId(highlights[verse.verse]?.colorId)
                  val highlightBg = if (hl != null) {
                    if (isDark) hl.darkColor else hl.lightColor
                  } else {
                    Color.Transparent
                  }
                  val isBookmarked = bookmarkedVerses.contains(verse.verse)
                  val note = notes[verse.verse]

                  val isFlashed = flashedVerse == verse.verse
                  val effectiveBg = when {
                    isFlashed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                    else -> highlightBg
                  }

                  Surface(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = if (state.isCompareMode) 6.dp else 4.dp)
                      .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                      .gameClickable(sound = UiSound.CLICK) { actionVerse = verse }
                      .testTag("verse_row_${verse.verse}"),
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    color = effectiveBg,
                    border = if (isFlashed) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null,
                  ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.Top,
                    ) {
                      Text(
                        text = buildAnnotatedString {
                          withStyle(
                            SpanStyle(
                              color = MaterialTheme.colorScheme.secondary,
                              fontSize = (settings.fontSizeSp * 0.72f).sp,
                              fontWeight = FontWeight.Bold,
                              baselineShift = BaselineShift.Superscript,
                            )
                          ) {
                            append("${verse.verse} ")
                          }
                          append(verse.text)
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                          fontFamily = readingFamily,
                          fontSize = fontSize,
                          lineHeight = lineHeight,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                      )
                      if (isBookmarked || note != null) {
                        Column(
                          modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                          verticalArrangement = Arrangement.spacedBy(4.dp),
                          horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                          if (isBookmarked) {
                            Icon(
                              Icons.Filled.Bookmark,
                              contentDescription = "Favoritado",
                              tint = MaterialTheme.colorScheme.primary,
                              modifier = Modifier.size(15.dp),
                            )
                          }
                          if (note != null) {
                            Icon(
                              Icons.Outlined.EditNote,
                              contentDescription = "Tem anotação",
                              tint = MaterialTheme.colorScheme.secondary,
                              modifier = Modifier
                                .size(17.dp)
                                .clickable { noteVerse = verse },
                            )
                          }
                        }
                      }
                    }

                    if (state.isCompareMode) {
                      val secVerse = secondaryMap[verse.verse]
                      Spacer(modifier = Modifier.height(6.dp))
                      Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                      ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                          Text(
                            text = secondaryCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                          )
                          Spacer(modifier = Modifier.height(2.dp))
                          Text(
                            text = secVerse?.text
                              ?: if (state.isLoadingSecondary) "Carregando..." else "Versículo indisponível offline",
                            style = MaterialTheme.typography.bodyMedium.copy(
                              fontFamily = readingFamily,
                              fontSize = (settings.fontSizeSp * 0.88f).sp,
                              lineHeight = (settings.fontSizeSp * 0.88f * 1.55f).sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                    }
                  }
                }
              }

              // Helpful prompt when reading a curated partial seed chapter
              if (isSparseSeed) {
                item(key = "seed_notice") {
                  Surface(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(top = 24.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  ) {
                    Column(
                      modifier = Modifier.padding(16.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                      Text(
                        text = "Trecho essencial incluso offline",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = "Baixe a versão completa em Versões ou carregue o capítulo integral agora.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      Spacer(modifier = Modifier.height(10.dp))
                      OutlinedButton(
                        onClick = onRetryRemote,
                        modifier = Modifier.testTag("load_full_chapter_button"),
                      ) {
                        Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Carregar capítulo completo")
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // --- Floating Chapter Navigation Pills ---
    Row(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val hasPrev = !(state.bookId == 1 && state.chapter == 1)
      val hasNext = !(state.bookId == 66 && state.chapter == 22)

      Surface(
        modifier = Modifier
          .size(48.dp)
          .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
          .gameClickable(sound = UiSound.TAB, enabled = hasPrev, onClick = onPrevChapter)
          .testTag("reader_prev_chapter"),
        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
        border = BorderStroke(
          1.dp,
          if (hasPrev) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
          else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = 2.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.AutoMirrored.Outlined.NavigateBefore,
            contentDescription = stringResource(R.string.cd_prev_chapter),
            tint = if (hasPrev) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
          )
        }
      }

      Surface(
        modifier = Modifier
          .size(48.dp)
          .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
          .gameClickable(sound = UiSound.TAB, enabled = hasNext, onClick = onNextChapter)
          .testTag("reader_next_chapter"),
        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
        border = BorderStroke(
          1.dp,
          if (hasNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
          else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = 2.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.AutoMirrored.Outlined.NavigateNext,
            contentDescription = stringResource(R.string.cd_next_chapter),
            tint = if (hasNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
          )
        }
      }
    }
  }

  // --- Bottom Sheets ---
  if (showBookPicker) {
    BookChapterVersePickerSheet(
      currentBookId = state.bookId,
      currentChapter = state.chapter,
      onLoadVerseNumbers = onLoadVerseNumbers,
      onSelect = { b, c, v -> onSelectChapter(b, c, v) },
      onDismiss = { showBookPicker = false },
    )
  }

  if (showVersionPicker) {
    VersionPickerSheet(
      title = "Versão Principal",
      activeVersionId = state.versionId,
      versionMetas = versionMetas,
      versionStats = versionStats,
      showCompareToggle = true,
      isCompareMode = state.isCompareMode,
      onToggleCompare = onToggleCompareMode,
      onSelect = onSelectVersion,
      onDismiss = { showVersionPicker = false },
    )
  }

  if (showSecondaryVersionPicker) {
    VersionPickerSheet(
      title = "Segunda Versão (Paralelo)",
      activeVersionId = state.secondaryVersionId,
      versionMetas = versionMetas,
      versionStats = versionStats,
      onSelect = onSelectSecondaryVersion,
      onDismiss = { showSecondaryVersionPicker = false },
    )
  }

  if (showAppearanceSheet) {
    AppearanceSettingsSheet(
      settings = settings,
      onThemeChange = onThemeChange,
      onFontChange = onFontChange,
      onFontSizeChange = onFontSizeChange,
      onSpacingChange = onSpacingChange,
      onParagraphModeChange = onParagraphModeChange,
      onDismiss = { showAppearanceSheet = false },
    )
  }

  actionVerse?.let { v ->
    VerseActionSheet(
      verse = v,
      versionCode = primaryCode,
      isBookmarked = bookmarkedVerses.contains(v.verse),
      currentHighlightId = highlights[v.verse]?.colorId,
      hasNote = notes.containsKey(v.verse),
      onSelectHighlight = { colorId ->
        onSetHighlight(v, colorId)
        actionVerse = null
      },
      onToggleBookmark = {
        onToggleBookmark(v)
        actionVerse = null
      },
      onOpenNote = { noteVerse = v },
      onOpenCompare = {
        compareVerse = v
        onLoadVerseComparison(v.bookId, v.chapter, v.verse)
      },
      onCopy = { onCopyVerse(v) },
      onShare = { onShareVerse(v) },
      onDismiss = { actionVerse = null },
    )
  }

  noteVerse?.let { v ->
    NoteEditorSheet(
      bookId = v.bookId,
      chapter = v.chapter,
      verse = v.verse,
      verseText = v.text,
      initialNote = notes[v.verse]?.content ?: "",
      onSave = { content ->
        onSaveNote(v.bookId, v.chapter, v.verse, v.versionId, v.text, content)
      },
      onDismiss = { noteVerse = null },
    )
  }

  compareVerse?.let { v ->
    VerseCompareSheet(
      bookId = v.bookId,
      chapter = v.chapter,
      verse = v.verse,
      items = verseComparison,
      onUseVersion = { vid -> onSelectVersion(vid) },
      onDismiss = { compareVerse = null },
    )
  }
}
