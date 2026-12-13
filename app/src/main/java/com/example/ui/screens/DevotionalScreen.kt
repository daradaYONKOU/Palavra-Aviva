package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.DevotionalJournalEntity
import com.example.data.db.VerseEntity
import com.example.data.model.BibleCatalog
import com.example.data.model.DevotionalCatalog
import com.example.data.model.DevotionalEntry
import com.example.ui.audio.UiSound
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.HudBackdrop
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudSegmentedProgress
import com.example.ui.components.VersionBadge
import com.example.ui.components.gameClickable
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.ReadingFont
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevotionalScreen(
  activeVersionId: String,
  completedIds: Set<String>,
  journalEntries: List<DevotionalJournalEntity>,
  onFetchVerse: suspend (Int, Int, Int, String) -> VerseEntity?,
  onToggleCompleted: (String, Boolean) -> Unit,
  onSaveJournal: (Long, String, String, String) -> Unit,
  onDeleteJournal: (Long) -> Unit,
  onOpenChapter: (Int, Int, Int?) -> Unit,
  onCopyVerse: (VerseEntity) -> Unit,
  onShareVerse: (VerseEntity) -> Unit,
  onBookmarkVerse: (VerseEntity) -> Unit,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var selectedDevotional by remember {
    mutableStateOf(DevotionalCatalog.forDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR)))
  }
  var verseVersionId by remember(activeVersionId) { mutableStateOf(activeVersionId) }
  var loadedVerse by remember { mutableStateOf<VerseEntity?>(null) }

  var showJournalSheet by remember { mutableStateOf(false) }
  var editingJournal by remember { mutableStateOf<DevotionalJournalEntity?>(null) }

  LaunchedEffect(selectedDevotional, verseVersionId) {
    loadedVerse = onFetchVerse(
      selectedDevotional.bookId,
      selectedDevotional.chapter,
      selectedDevotional.verse,
      verseVersionId,
    )
  }

  val isCompleted = completedIds.contains(selectedDevotional.id)
  val totalDone = completedIds.size
  val totalDevotionals = DevotionalCatalog.devotionals.size
  val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")) }

  HudBackdrop(modifier = modifier) {
    Column(modifier = Modifier.fillMaxSize()) {
      // --- Top Bar with Back to Launch Menu ---
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          modifier = Modifier
            .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
            .gameClickable(sound = UiSound.BACK, onClick = onBackToMenu)
            .testTag("devotional_back_menu"),
          shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "MENU",
              style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "DEVOCIONAL",
            style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.8.sp),
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "$totalDone de $totalDevotionals concluídos",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
      ) {
        listOf("HOJE", "DIÁRIO", "ARQUIVO").forEachIndexed { idx, label ->
          Tab(
            selected = selectedTab == idx,
            onClick = { selectedTab = idx },
            text = {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
              )
            },
            modifier = Modifier.testTag("devotional_tab_$idx"),
          )
        }
      }

      when (selectedTab) {
        // --- HOJE ---
        0 -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            // Hero Verse Card
            item {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(
                  1.dp,
                  MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                ),
                color = Color(0xFF0E131D),
              ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                  Image(
                    painter = painterResource(id = R.drawable.img_hero_devotional),
                    contentDescription = stringResource(R.string.cd_hero_bible),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                  )
                  Box(
                    modifier = Modifier
                      .matchParentSize()
                      .background(
                        Brush.verticalGradient(
                          listOf(Color(0xD90A0E16), Color(0xEB0A0E16))
                        )
                      ),
                  )
                  Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      VersionBadge(code = selectedDevotional.theme)
                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ACF", "NVI", "AA").forEach { code ->
                          val sel = verseVersionId == code
                          Surface(
                            modifier = Modifier
                              .clip(CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp))
                              .gameClickable(sound = UiSound.TAB) { verseVersionId = code },
                            shape = CutCornerShape(topStart = 5.dp, bottomEnd = 5.dp),
                            color = if (sel) MaterialTheme.colorScheme.primary else Color(0x55182232),
                          ) {
                            Text(
                              text = code,
                              style = MaterialTheme.typography.labelSmall,
                              color = if (sel) Color(0xFF191103) else Color(0xFFE2E8F0),
                              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                          }
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                      text = selectedDevotional.title.uppercase(),
                      style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = RajdhaniFontFamily,
                        letterSpacing = 1.2.sp,
                      ),
                      color = Color(0xFFF3F6FB),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (loadedVerse != null) {
                      Text(
                        text = "“${loadedVerse!!.text}”",
                        style = MaterialTheme.typography.bodyLarge.copy(
                          fontFamily = ReadingFont.LORA.family,
                          fontSize = 17.sp,
                          lineHeight = 27.sp,
                        ),
                        color = Color(0xFFF8FAFC),
                      )
                      Spacer(modifier = Modifier.height(8.dp))
                      Text(
                        text = "${BibleCatalog.formatReference(loadedVerse!!.bookId, loadedVerse!!.chapter, loadedVerse!!.verse)} · ${loadedVerse!!.versionId}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF0BC5E),
                      )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      OutlinedButton(
                        onClick = {
                          onOpenChapter(
                            selectedDevotional.bookId,
                            selectedDevotional.chapter,
                            selectedDevotional.verse,
                          )
                        },
                        border = BorderStroke(1.dp, Color(0xFF4CC9F0)),
                      ) {
                        Icon(
                          Icons.AutoMirrored.Outlined.MenuBook,
                          contentDescription = null,
                          tint = Color(0xFF4CC9F0),
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("LER CAPÍTULO", color = Color(0xFF4CC9F0))
                      }
                      loadedVerse?.let { v ->
                        Row {
                          IconButton(onClick = { onBookmarkVerse(v) }) {
                            Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Favoritar", tint = Color.White)
                          }
                          IconButton(onClick = { onCopyVerse(v) }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copiar", tint = Color.White)
                          }
                          IconButton(onClick = { onShareVerse(v) }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Compartilhar", tint = Color.White)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            // Reflection
            item {
              DevotionalTextCard(
                index = "01",
                heading = "REFLEXÃO",
                body = selectedDevotional.reflection,
                accent = MaterialTheme.colorScheme.primary,
              )
            }

            // Practical Application
            item {
              DevotionalTextCard(
                index = "02",
                heading = "APLICAÇÃO PRÁTICA",
                body = selectedDevotional.application,
                accent = MaterialTheme.colorScheme.secondary,
              )
            }

            // Guided Prayer
            item {
              DevotionalTextCard(
                index = "03",
                heading = "ORAÇÃO DO DIA",
                body = selectedDevotional.prayer,
                accent = MaterialTheme.colorScheme.tertiary,
                italic = true,
              )
            }

            // Complete + Write in Journal Actions
            item {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp))
                    .gameClickable(sound = UiSound.CONFIRM) {
                      onToggleCompleted(selectedDevotional.id, !isCompleted)
                    }
                    .testTag("devotional_complete_button"),
                  shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                  color = if (isCompleted) {
                    MaterialTheme.colorScheme.tertiaryContainer
                  } else {
                    MaterialTheme.colorScheme.primary
                  },
                  border = if (isCompleted) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
                  } else null,
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 14.dp, horizontal = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                      contentDescription = null,
                      tint = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = if (isCompleted) "DEVOCIONAL CONCLUÍDO" else "MARCAR COMO CONCLUÍDO",
                      style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.4.sp),
                      color = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onPrimary,
                    )
                  }
                }

                OutlinedButton(
                  onClick = {
                    editingJournal = null
                    showJournalSheet = true
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("devotional_write_journal"),
                ) {
                  Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("REGISTRAR NO MEU DIÁRIO")
                }
              }
            }
          }
        }

        // --- DIÁRIO ---
        1 -> {
          Column(modifier = Modifier.fillMaxSize()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "REGISTROS (${journalEntries.size})",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.3.sp),
                color = MaterialTheme.colorScheme.secondary,
              )
              Button(
                onClick = {
                  editingJournal = null
                  showJournalSheet = true
                },
                modifier = Modifier.testTag("devotional_new_journal"),
              ) {
                Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("NOVA NOTA")
              }
            }

            if (journalEntries.isEmpty()) {
              EmptyStudyState(
                title = "Diário vazio",
                subtitle = "Escreva aqui suas orações, aprendizados e respostas do dia.",
              )
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(journalEntries, key = { it.id }) { entry ->
                  EditorialCard(
                    accentBar = true,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = entry.title.uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                          )
                          Text(
                            text = dateFormat.format(Date(entry.updatedAt)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                        IconButton(onClick = {
                          editingJournal = entry
                          showJournalSheet = true
                        }) {
                          Icon(Icons.Outlined.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteJournal(entry.id) }) {
                          Icon(Icons.Outlined.DeleteOutline, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                      }
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // --- ARQUIVO ---
        2 -> {
          val ratio = if (totalDevotionals == 0) 0f else totalDone.toFloat() / totalDevotionals
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = "PROGRESSO DOS DEVOCIONAIS",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                    color = MaterialTheme.colorScheme.secondary,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  HudSegmentedProgress(progress = ratio, segments = 10)
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "$totalDone / $totalDevotionals CONCLUÍDOS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            items(DevotionalCatalog.devotionals, key = { it.id }) { dev ->
              val done = completedIds.contains(dev.id)
              val active = selectedDevotional.id == dev.id
              EditorialCard(
                accentBar = true,
                accentColor = if (done) MaterialTheme.colorScheme.tertiary else if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .gameClickable(sound = UiSound.CLICK) {
                    selectedDevotional = dev
                    selectedTab = 0
                  },
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      VersionBadge(code = "DIA ${dev.dayIndex.toString().padStart(2, '0')}", highlighted = active)
                      Text(
                        text = dev.theme.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                      )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = dev.title,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = BibleCatalog.formatReference(dev.bookId, dev.chapter, dev.verse),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (done) {
                    Icon(
                      Icons.Filled.CheckCircle,
                      contentDescription = "Concluído",
                      tint = MaterialTheme.colorScheme.tertiary,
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

  if (showJournalSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(editingJournal, selectedDevotional) {
      mutableStateOf(editingJournal?.title ?: selectedDevotional.title)
    }
    var content by remember(editingJournal) {
      mutableStateOf(editingJournal?.content ?: "")
    }
    ModalBottomSheet(
      onDismissRequest = { showJournalSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = if (editingJournal == null) "NOVA REFLEXÃO NO DIÁRIO" else "EDITAR REFLEXÃO",
          style = MaterialTheme.typography.headlineSmall,
        )
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Título") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          label = { Text("Suas anotações e oração") },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 140.dp)
            .testTag("devotional_journal_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = { showJournalSheet = false }) { Text("CANCELAR") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (content.isNotBlank()) {
                onSaveJournal(
                  editingJournal?.id ?: 0L,
                  editingJournal?.devotionalId ?: selectedDevotional.id,
                  title,
                  content,
                )
              }
              showJournalSheet = false
            },
            modifier = Modifier.testTag("devotional_journal_save"),
          ) {
            Text("SALVAR")
          }
        }
      }
    }
  }
}

@Composable
private fun DevotionalTextCard(
  index: String,
  heading: String,
  body: String,
  accent: Color,
  italic: Boolean = false,
) {
  EditorialCard(
    accentBar = true,
    accentColor = accent,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      HudSectionHeader(index = index, title = heading)
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge.copy(
          fontFamily = if (italic) ReadingFont.LORA.family else MaterialTheme.typography.bodyLarge.fontFamily,
          lineHeight = 25.sp,
          fontWeight = FontWeight.Normal,
        ),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
