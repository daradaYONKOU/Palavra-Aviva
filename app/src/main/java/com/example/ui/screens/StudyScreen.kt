package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import com.example.ui.audio.UiSound
import com.example.ui.components.HudBackdrop
import com.example.ui.components.HudSegmentedProgress
import com.example.ui.components.gameClickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.BookmarkEntity
import com.example.data.db.HighlightEntity
import com.example.data.db.NoteEntity
import com.example.data.db.PlanProgressEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.model.BibleCatalog
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.NoteEditorSheet
import com.example.ui.components.VersionBadge
import com.example.ui.theme.HighlightColor
import com.example.ui.theme.LocalIsDarkReadingTheme
import com.example.ui.theme.ReadingFont

@Composable
fun StudyScreen(
  initialTab: Int = 0,
  bookmarks: List<BookmarkEntity>,
  highlights: List<HighlightEntity>,
  notes: List<NoteEntity>,
  planProgress: List<PlanProgressEntity>,
  versionMetas: List<VersionMetaEntity>,
  onOpenChapter: (Int, Int, Int?) -> Unit,
  onDeleteBookmark: (BookmarkEntity) -> Unit,
  onDeleteHighlight: (HighlightEntity) -> Unit,
  onSaveNote: (Int, Int, Int, String, String, String) -> Unit,
  onDeleteNote: (NoteEntity) -> Unit,
  onTogglePlanDay: (String, Int, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
  var highlightFilter by remember { mutableStateOf<String?>(null) }
  var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
  val isDark = LocalIsDarkReadingTheme.current

  val tabs = listOf(
    stringResource(R.string.tab_bookmarks),
    stringResource(R.string.tab_highlights),
    stringResource(R.string.tab_notes),
    stringResource(R.string.tab_plans),
  )

  HudBackdrop(modifier = modifier) {
    Column(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(top = 16.dp, bottom = 8.dp),
      ) {
        Text(
          text = "MEU ESTUDO",
          style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 1.8.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Favoritos, destaques, anotações e planos salvos neste aparelho",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.background,
    ) {
      tabs.forEachIndexed { idx, label ->
        Tab(
          selected = selectedTab == idx,
          onClick = { selectedTab = idx },
          text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          modifier = Modifier.testTag("study_tab_$idx"),
        )
      }
    }

    when (selectedTab) {
      // --- FAVORITOS ---
      0 -> {
        if (bookmarks.isEmpty()) {
          EmptyStudyState(
            title = "Nenhum favorito ainda",
            subtitle = "Toque em qualquer versículo durante a leitura e escolha Favoritar para guardá-lo aqui.",
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(bookmarks, key = { "${it.bookId}_${it.chapter}_${it.verse}" }) { bm ->
              val ref = BibleCatalog.formatReference(bm.bookId, bm.chapter, bm.verse)
              val code = versionMetas.find { it.versionId == bm.versionId }?.code ?: bm.versionId
              EditorialCard(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable { onOpenChapter(bm.bookId, bm.chapter, bm.verse) },
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = ref,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.weight(1f),
                    )
                    VersionBadge(code = code)
                    IconButton(onClick = { onDeleteBookmark(bm) }) {
                      Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  Text(
                    text = "“${bm.verseText}”",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = ReadingFont.LORA.family,
                      fontSize = 15.sp,
                      lineHeight = 23.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // --- DESTAQUES ---
      1 -> {
        val filtered = remember(highlights, highlightFilter) {
          if (highlightFilter == null) highlights else highlights.filter { it.colorId == highlightFilter }
        }
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FilterChip(
              selected = highlightFilter == null,
              onClick = { highlightFilter = null },
              label = { Text("Todas (${highlights.size})") },
            )
            HighlightColor.entries.forEach { hc ->
              FilterChip(
                selected = highlightFilter == hc.id,
                onClick = { highlightFilter = if (highlightFilter == hc.id) null else hc.id },
                label = { Text(hc.label) },
                leadingIcon = {
                  Box(
                    modifier = Modifier
                      .size(12.dp)
                      .clip(CircleShape)
                      .background(hc.swatchColor),
                  )
                },
              )
            }
          }
          if (filtered.isEmpty()) {
            EmptyStudyState(
              title = "Nenhum destaque",
              subtitle = "Marque trechos importantes com cores suaves para encontrá-los facilmente em seu estudo.",
            )
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(filtered, key = { "${it.bookId}_${it.chapter}_${it.verse}" }) { hl ->
                val hc = HighlightColor.fromId(hl.colorId)
                val bg = if (hc != null) (if (isDark) hc.darkColor else hc.lightColor) else MaterialTheme.colorScheme.surfaceContainerLow
                val ref = BibleCatalog.formatReference(hl.bookId, hl.chapter, hl.verse)
                val code = versionMetas.find { it.versionId == hl.versionId }?.code ?: hl.versionId
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onOpenChapter(hl.bookId, hl.chapter, hl.verse) },
                  color = bg,
                  shape = MaterialTheme.shapes.medium,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = ref,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                      )
                      VersionBadge(code = code)
                      IconButton(onClick = { onDeleteHighlight(hl) }) {
                        Icon(
                          Icons.Outlined.DeleteOutline,
                          contentDescription = stringResource(R.string.cd_delete),
                          tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                    Text(
                      text = "“${hl.verseText}”",
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = ReadingFont.LORA.family,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                      ),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // --- ANOTAÇÕES ---
      2 -> {
        if (notes.isEmpty()) {
          EmptyStudyState(
            title = "Seu caderno está em branco",
            subtitle = "Toque em um versículo na leitura e escolha Anotar para registrar reflexões e orações.",
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(notes, key = { "${it.bookId}_${it.chapter}_${it.verse}" }) { note ->
              val ref = BibleCatalog.formatReference(note.bookId, note.chapter, note.verse)
              val code = versionMetas.find { it.versionId == note.versionId }?.code ?: note.versionId
              EditorialCard(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable { onOpenChapter(note.bookId, note.chapter, note.verse) },
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = ref,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.weight(1f),
                    )
                    VersionBadge(code = code)
                    IconButton(onClick = { editingNote = note }) {
                      Icon(
                        Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.cd_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    IconButton(onClick = { onDeleteNote(note) }) {
                      Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  if (note.verseText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = "“${note.verseText}”",
                      style = MaterialTheme.typography.bodySmall.copy(fontFamily = ReadingFont.LORA.family),
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // --- PLANOS DE LEITURA ---
      3 -> {
        val progressMap = remember(planProgress) {
          planProgress.associateBy { "${it.planId}_${it.dayNumber}" }
        }
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          items(BibleCatalog.readingPlans, key = { it.id }) { plan ->
            val completedCount = plan.days.count { progressMap["${plan.id}_${it.dayNumber}"]?.completed == true }
            val ratio = if (plan.days.isEmpty()) 0f else completedCount.toFloat() / plan.days.size
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                  )
                  VersionBadge(code = plan.category)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = plan.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                HudSegmentedProgress(
                  progress = ratio,
                  segments = plan.days.size.coerceAtMost(10),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "$completedCount de ${plan.days.size} dias concluídos",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                plan.days.forEach { day ->
                  val isDone = progressMap["${plan.id}_${day.dayNumber}"]?.completed == true
                  val book = BibleCatalog.bookById(day.bookId)
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onOpenChapter(day.bookId, day.chapter, null) }
                      .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    IconButton(
                      onClick = { onTogglePlanDay(plan.id, day.dayNumber, !isDone) },
                      modifier = Modifier
                        .size(40.dp)
                        .testTag("plan_${plan.id}_day_${day.dayNumber}"),
                    ) {
                      Icon(
                        imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = if (isDone) "Desmarcar" else "Marcar como lido",
                        tint = if (isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                      )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "Dia ${day.dayNumber} · ${book.name} ${day.chapter}",
                        style = MaterialTheme.typography.labelLarge.copy(
                          fontWeight = FontWeight.SemiBold,
                          textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = day.title,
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
  }
  }

  editingNote?.let { n ->
    NoteEditorSheet(
      bookId = n.bookId,
      chapter = n.chapter,
      verse = n.verse,
      verseText = n.verseText,
      initialNote = n.content,
      onSave = { content ->
        onSaveNote(n.bookId, n.chapter, n.verse, n.versionId, n.verseText, content)
      },
      onDismiss = { editingNote = null },
    )
  }
}
