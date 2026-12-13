package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.ui.audio.UiSound
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FormatColorReset
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.VerseEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.db.VersionStats
import com.example.data.model.BibleBook
import com.example.data.model.BibleCatalog
import com.example.data.model.Testament
import com.example.data.prefs.ReaderSettings
import com.example.ui.VersionCompareItem
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HighlightColor
import com.example.ui.theme.ReadingFont
import com.example.ui.theme.ReadingSpacing
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookChapterPickerSheet(
  currentBookId: Int,
  currentChapter: Int,
  onSelect: (Int, Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember {
    mutableStateOf(if (currentBookId <= 39) 0 else 1)
  }
  var searchQuery by remember { mutableStateOf("") }
  var selectedBookForChapters by remember { mutableStateOf<BibleBook?>(null) }

  val filteredBooks = remember(selectedTab, searchQuery) {
    val normQ = BibleCatalog.normalize(searchQuery)
    BibleCatalog.books.filter { book ->
      if (normQ.isNotBlank()) {
        BibleCatalog.normalize(book.name).contains(normQ) ||
          BibleCatalog.normalize(book.displayAbbrev).contains(normQ) ||
          book.aliases.any { BibleCatalog.normalize(it).contains(normQ) }
      } else {
        if (selectedTab == 0) book.testament == Testament.OLD else book.testament == Testament.NEW
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 420.dp, max = 600.dp)
        .padding(bottom = 16.dp),
    ) {
      if (selectedBookForChapters == null) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Escolher Livro",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
          }
        }

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("book_picker_search"),
          placeholder = { Text("Filtrar livro (ex: Salmos, João)") },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotBlank()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
        )

        AnimatedVisibility(visible = searchQuery.isBlank()) {
          TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(horizontal = 20.dp),
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              text = { Text("Antigo Test.") },
            )
            Tab(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              text = { Text("Novo Test.") },
            )
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
          items(filteredBooks, key = { it.id }) { book ->
            val isCurrent = book.id == currentBookId
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable { selectedBookForChapters = book }
                .testTag("book_item_${book.abbrev}"),
              color = if (isCurrent) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
              } else {
                MaterialTheme.colorScheme.surface
              },
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  modifier = Modifier.size(40.dp),
                  shape = RoundedCornerShape(10.dp),
                  color = if (isCurrent) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                  },
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = book.displayAbbrev,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = if (isCurrent) {
                        MaterialTheme.colorScheme.onPrimary
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                    )
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = book.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = if (book.chapters == 1) "1 capítulo" else "${book.chapters} capítulos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      } else {
        val book = selectedBookForChapters!!
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = { selectedBookForChapters = null }) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = book.name,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Selecione o capítulo",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
          }
        }

        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 56.dp),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items((1..book.chapters).toList()) { chapterNum ->
            val isCurrent = book.id == currentBookId && chapterNum == currentChapter
            Surface(
              modifier = Modifier
                .size(52.dp)
                .clip(MaterialTheme.shapes.small)
                .gameClickable(sound = UiSound.CLICK) {
                  onSelect(book.id, chapterNum)
                  onDismiss()
                }
                .testTag("chapter_num_$chapterNum"),
              color = if (isCurrent) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.surfaceContainerLow
              },
              border = BorderStroke(
                width = 1.dp,
                color = if (isCurrent) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.outlineVariant
                },
              ),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "$chapterNum",
                  style = MaterialTheme.typography.titleSmall,
                  color = if (isCurrent) {
                    MaterialTheme.colorScheme.onPrimary
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionPickerSheet(
  title: String = "Selecionar Versão",
  activeVersionId: String,
  versionMetas: List<VersionMetaEntity>,
  versionStats: Map<String, VersionStats>,
  showCompareToggle: Boolean = false,
  isCompareMode: Boolean = false,
  onToggleCompare: (Boolean) -> Unit = {},
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
        }
      }

      if (showCompareToggle) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable {
              onToggleCompare(!isCompareMode)
              onDismiss()
            }
            .testTag("toggle_parallel_compare"),
          color = if (isCompareMode) {
            MaterialTheme.colorScheme.secondaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceContainerLow
          },
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isCompareMode) "Fechar leitura paralela" else "Comparar versões no capítulo",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Exibe duas traduções versículo a versículo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      val displayList = remember(versionMetas) {
        val builtins = BibleCatalog.versions.map { info ->
          val meta = versionMetas.find { it.versionId == info.id }
          Triple(info.id, info.code, meta?.name ?: info.name) to (meta?.isComplete == true)
        }
        val customs = versionMetas.filter { it.isCustom }.map { meta ->
          Triple(meta.versionId, meta.code, meta.name) to meta.isComplete
        }
        builtins + customs
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 420.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      ) {
        items(displayList, key = { it.first.first }) { (triple, isComplete) ->
          val (vid, code, name) = triple
          val stats = versionStats[vid]
          val selected = vid == activeVersionId
          val statusLabel = when {
            isComplete -> "Completa offline"
            (stats?.chapterCount ?: 0) > 0 -> "${stats!!.chapterCount} cap. offline"
            else -> "Online sob demanda"
          }
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 3.dp)
              .clip(MaterialTheme.shapes.small)
              .gameClickable(sound = UiSound.CONFIRM) {
                onSelect(vid)
                onDismiss()
              }
              .testTag("pick_version_$code"),
            color = if (selected) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
              MaterialTheme.colorScheme.surface
            },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              VersionBadge(code = code, highlighted = selected)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = name,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = statusLabel,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (selected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = stringResource(R.string.cd_version_active),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsSheet(
  settings: ReaderSettings,
  onThemeChange: (AppThemeMode) -> Unit,
  onFontChange: (ReadingFont) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onSpacingChange: (ReadingSpacing) -> Unit,
  onParagraphModeChange: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Aparência da Leitura",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Text("Tema", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AppThemeMode.entries.forEach { mode ->
          FilterChip(
            selected = settings.themeMode == mode,
            onClick = { onThemeChange(mode) },
            label = { Text(mode.label) },
            modifier = Modifier.testTag("theme_chip_${mode.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      Text("Fonte", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ReadingFont.entries.forEach { font ->
          FilterChip(
            selected = settings.readingFont == font,
            onClick = { onFontChange(font) },
            label = { Text(font.label, fontFamily = font.family) },
            modifier = Modifier
              .weight(1f)
              .testTag("font_chip_${font.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Tamanho do texto", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
          text = "${settings.fontSizeSp.roundToInt()} pt",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Slider(
        value = settings.fontSizeSp,
        onValueChange = onFontSizeChange,
        valueRange = 14f..28f,
        steps = 13,
        modifier = Modifier.testTag("font_size_slider"),
      )

      Spacer(modifier = Modifier.height(10.dp))
      Text("Espaçamento entre linhas", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ReadingSpacing.entries.forEach { spacing ->
          FilterChip(
            selected = settings.readingSpacing == spacing,
            onClick = { onSpacingChange(spacing) },
            label = { Text(spacing.label) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onParagraphModeChange(!settings.paragraphMode) }
          .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Modo parágrafo contínuo", style = MaterialTheme.typography.titleSmall)
          Text(
            text = "Exibe os versículos em texto corrido",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = settings.paragraphMode,
          onCheckedChange = onParagraphModeChange,
          modifier = Modifier.testTag("paragraph_mode_switch"),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseActionSheet(
  verse: VerseEntity,
  versionCode: String,
  isBookmarked: Boolean,
  currentHighlightId: String?,
  hasNote: Boolean,
  onSelectHighlight: (String?) -> Unit,
  onToggleBookmark: () -> Unit,
  onOpenNote: () -> Unit,
  onOpenCompare: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val reference = BibleCatalog.formatReference(verse.bookId, verse.chapter, verse.verse)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = reference,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        VersionBadge(code = versionCode)
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "“${verse.text}”",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = "Destacar versículo",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HighlightColor.entries.forEach { hc ->
          val selected = currentHighlightId == hc.id
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(hc.swatchColor)
              .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              )
              .clickable {
                onSelectHighlight(if (selected) null else hc.id)
              }
              .testTag("highlight_color_${hc.id}"),
            contentAlignment = Alignment.Center,
          ) {
            if (selected) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = hc.label,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
        IconButton(
          onClick = { onSelectHighlight(null) },
          modifier = Modifier
            .size(48.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .testTag("highlight_clear"),
        ) {
          Icon(
            imageVector = Icons.Outlined.FormatColorReset,
            contentDescription = "Limpar destaque",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ActionTile(
          icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
          label = if (isBookmarked) "Salvo" else "Favoritar",
          onClick = onToggleBookmark,
          modifier = Modifier
            .weight(1f)
            .testTag("verse_action_bookmark"),
        )
        ActionTile(
          icon = Icons.Outlined.EditNote,
          label = if (hasNote) "Editar nota" else "Anotar",
          onClick = {
            onDismiss()
            onOpenNote()
          },
          modifier = Modifier
            .weight(1f)
            .testTag("verse_action_note"),
        )
        ActionTile(
          icon = Icons.AutoMirrored.Outlined.CompareArrows,
          label = "Comparar",
          onClick = {
            onDismiss()
            onOpenCompare()
          },
          modifier = Modifier
            .weight(1f)
            .testTag("verse_action_compare"),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            onCopy()
            onDismiss()
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("verse_action_copy"),
        ) {
          Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Copiar")
        }
        Button(
          onClick = {
            onShare()
            onDismiss()
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("verse_action_share"),
        ) {
          Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Compartilhar")
        }
      }
    }
  }
}

@Composable
private fun ActionTile(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(MaterialTheme.shapes.small)
      .gameClickable(sound = UiSound.CLICK, onClick = onClick),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorSheet(
  bookId: Int,
  chapter: Int,
  verse: Int,
  verseText: String,
  initialNote: String,
  onSave: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var content by remember(initialNote) { mutableStateOf(initialNote) }
  val reference = BibleCatalog.formatReference(bookId, chapter, verse)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Text(
        text = "Anotação · $reference",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "“$verseText”",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(14.dp))
      OutlinedTextField(
        value = content,
        onValueChange = { content = it },
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 140.dp)
          .testTag("note_editor_input"),
        placeholder = { Text("Escreva sua reflexão, aplicação ou estudo pessoal...") },
        shape = MaterialTheme.shapes.medium,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(onClick = onDismiss) {
          Text("Cancelar")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = {
            onSave(content)
            onDismiss()
          },
          modifier = Modifier.testTag("note_editor_save"),
        ) {
          Text("Salvar anotação")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseCompareSheet(
  bookId: Int,
  chapter: Int,
  verse: Int,
  items: List<VersionCompareItem>,
  onUseVersion: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val reference = BibleCatalog.formatReference(bookId, chapter, verse)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 580.dp)
        .padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "Comparar Versões",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = reference,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
        }
      }

      LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items, key = { it.versionId }) { item ->
          EditorialCard(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                onUseVersion(item.versionId)
                onDismiss()
              },
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                VersionBadge(code = item.versionCode, highlighted = item.text != null)
                Text(
                  text = item.versionName,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              when {
                item.text != null -> {
                  Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = ReadingFont.LORA.family,
                      fontSize = 16.sp,
                      lineHeight = 25.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                item.isLoading -> {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "Buscando tradução...",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                else -> {
                  Text(
                    text = "Indisponível offline no momento. Baixe na aba Versões.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
