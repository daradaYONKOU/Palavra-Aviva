package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Drafts
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BibleBook
import com.example.data.model.BibleCatalog
import com.example.data.model.BookCategory
import com.example.data.model.Testament
import com.example.ui.audio.UiSound

@Composable
private fun categoryAccent(category: BookCategory): Color = when (category) {
  BookCategory.LAW -> MaterialTheme.colorScheme.primary
  BookCategory.OT_HISTORY -> Color(0xFFD6A25E)
  BookCategory.POETRY -> MaterialTheme.colorScheme.tertiary
  BookCategory.PROPHETS -> Color(0xFFE58A6E)
  BookCategory.GOSPELS -> MaterialTheme.colorScheme.secondary
  BookCategory.NT_HISTORY -> Color(0xFFF0BC5E)
  BookCategory.LETTERS -> Color(0xFFA78BFA)
  BookCategory.PROPHECY -> Color(0xFFF5C96B)
}

private fun iconForBook(book: BibleBook): ImageVector = when (book.id) {
  // Lei
  1 -> Icons.Outlined.Public               // Gênesis
  2 -> Icons.Outlined.Explore              // Êxodo
  3 -> Icons.Outlined.LocalFireDepartment  // Levítico
  4 -> Icons.Outlined.FormatListNumbered   // Números
  5 -> Icons.Outlined.Balance              // Deuteronômio
  // História AT
  6 -> Icons.Outlined.Shield               // Josué
  7 -> Icons.Outlined.Balance              // Juízes
  8 -> Icons.Outlined.FavoriteBorder       // Rute
  9, 10 -> Icons.Outlined.WorkspacePremium // 1-2 Samuel
  11, 12 -> Icons.Outlined.AccountBalance  // 1-2 Reis
  13, 14 -> Icons.Outlined.HistoryEdu      // 1-2 Crônicas
  15, 16 -> Icons.Outlined.AutoStories     // Esdras, Neemias
  17 -> Icons.Outlined.WorkspacePremium    // Ester
  // Poesia
  18 -> Icons.Outlined.Psychology          // Jó
  19 -> Icons.Outlined.MusicNote           // Salmos
  20 -> Icons.Outlined.Lightbulb           // Provérbios
  21 -> Icons.Outlined.HourglassBottom     // Eclesiastes
  22 -> Icons.Outlined.Favorite            // Cânticos
  // Profetas
  23 -> Icons.Outlined.WbSunny             // Isaías
  24, 25 -> Icons.Outlined.EditNote        // Jeremias, Lamentações
  26 -> Icons.Outlined.Visibility          // Ezequiel
  27 -> Icons.Outlined.AutoAwesome         // Daniel
  32 -> Icons.Outlined.Waves               // Jonas
  in 28..39 -> Icons.Outlined.Campaign     // Profetas menores
  // Evangelho
  40 -> Icons.Outlined.WorkspacePremium    // Mateus
  41 -> Icons.Outlined.Bolt                // Marcos
  42 -> Icons.Outlined.Favorite            // Lucas
  43 -> Icons.Outlined.WbSunny             // João
  // História NT
  44 -> Icons.Outlined.LocalFireDepartment // Atos
  // Cartas
  45, 46, 47 -> Icons.Outlined.MailOutline // Romanos, 1-2 Coríntios
  48, 49, 50, 51 -> Icons.Outlined.MarkEmailRead // Gl, Ef, Fp, Cl
  52, 53, 54, 55, 56, 57 -> Icons.Outlined.Drafts // Ts, Tm, Tt, Fm
  in 58..65 -> Icons.Outlined.MailOutline  // Hebreus..Judas
  // Profecia
  66 -> Icons.Outlined.AutoAwesome         // Apocalipse
  else -> Icons.AutoMirrored.Outlined.MenuBook
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookChapterVersePickerSheet(
  currentBookId: Int,
  currentChapter: Int,
  onLoadVerseNumbers: suspend (Int, Int) -> List<Int>,
  onSelect: (bookId: Int, chapter: Int, verse: Int?) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember { mutableIntStateOf(if (currentBookId <= 39) 0 else 1) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedBook by remember { mutableStateOf<BibleBook?>(null) }
  var selectedChapter by remember { mutableStateOf<Int?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 460.dp, max = 660.dp)
        .padding(bottom = 16.dp),
    ) {
      when {
        // =====================================================================
        // PASSO 1: ESCOLHER LIVRO (Quadrados com ícone + nome embaixo por divisão)
        // =====================================================================
        selectedBook == null -> {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "ESCOLHER LIVRO",
                style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.4.sp),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Organizado por divisão literária",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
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
            shape = MaterialTheme.shapes.small,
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
                text = { Text("ANTIGO TEST.") },
                modifier = Modifier.testTag("picker_tab_ot"),
              )
              Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("NOVO TEST.") },
                modifier = Modifier.testTag("picker_tab_nt"),
              )
            }
          }

          val normQ = remember(searchQuery) { BibleCatalog.normalize(searchQuery) }
          val groupedCategories = remember(selectedTab, normQ) {
            val activeTestament = if (selectedTab == 0) Testament.OLD else Testament.NEW
            val matching = BibleCatalog.books.filter { book ->
              if (normQ.isNotBlank()) {
                BibleCatalog.normalize(book.name).contains(normQ) ||
                  BibleCatalog.normalize(book.displayAbbrev).contains(normQ) ||
                  BibleCatalog.normalize(book.category.label).contains(normQ) ||
                  book.aliases.any { BibleCatalog.normalize(it).contains(normQ) }
              } else {
                book.testament == activeTestament
              }
            }
            BookCategory.entries
              .filter { cat -> matching.any { it.category == cat } }
              .map { cat -> cat to matching.filter { it.category == cat } }
          }

          LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            groupedCategories.forEachIndexed { catIdx, (category, books) ->
              item(key = "cat_${category.id}") {
                val accent = categoryAccent(category)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  HudSectionHeader(
                    index = (catIdx + 1).toString().padStart(2, '0'),
                    title = category.label,
                    trailing = {
                      Text(
                        text = "${books.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                      )
                    },
                  )
                  // 4-column grid of square icon tiles with book name underneath
                  val rows = books.chunked(4)
                  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowBooks ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                      ) {
                        rowBooks.forEach { book ->
                          BookSquareTile(
                            book = book,
                            accent = accent,
                            isCurrent = book.id == currentBookId,
                            onClick = { selectedBook = book },
                            modifier = Modifier.weight(1f),
                          )
                        }
                        repeat(4 - rowBooks.size) {
                          Spacer(modifier = Modifier.weight(1f))
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // =====================================================================
        // PASSO 2: ESCOLHER CAPÍTULO
        // =====================================================================
        selectedChapter == null -> {
          val book = selectedBook!!
          val accent = categoryAccent(book.category)

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = { selectedBook = null }) {
              Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Surface(
              modifier = Modifier.size(38.dp),
              shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
              color = accent.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = iconForBook(book),
                  contentDescription = null,
                  tint = accent,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = book.name.uppercase(),
                style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.1.sp),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${book.category.label} · Escolha o capítulo",
                style = MaterialTheme.typography.bodySmall,
                color = accent,
              )
            }
            IconButton(onClick = onDismiss) {
              Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
            }
          }

          LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 58.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items((1..book.chapters).toList()) { chapterNum ->
              val isCurrent = book.id == currentBookId && chapterNum == currentChapter
              Surface(
                modifier = Modifier
                  .size(54.dp)
                  .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                  .gameClickable(sound = UiSound.CLICK) {
                    selectedChapter = chapterNum
                  }
                  .testTag("chapter_num_$chapterNum"),
                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                color = if (isCurrent) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                  width = 1.dp,
                  color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "$chapterNum",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // =====================================================================
        // PASSO 3: ESCOLHER VERSÍCULO (e ir direto até ele!)
        // =====================================================================
        else -> {
          val book = selectedBook!!
          val chapter = selectedChapter!!
          val accent = categoryAccent(book.category)

          var verseNumbers by remember(book.id, chapter) { mutableStateOf<List<Int>>(emptyList()) }
          var isLoading by remember(book.id, chapter) { mutableStateOf(true) }

          LaunchedEffect(book.id, chapter) {
            isLoading = true
            verseNumbers = onLoadVerseNumbers(book.id, chapter)
            isLoading = false
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = { selectedChapter = null }) {
              Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${book.name} $chapter".uppercase(),
                style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.1.sp),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Escolha o versículo para ir direto",
                style = MaterialTheme.typography.bodySmall,
                color = accent,
              )
            }
            IconButton(onClick = onDismiss) {
              Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
            }
          }

          Button(
            onClick = {
              onSelect(book.id, chapter, null)
              onDismiss()
            },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 8.dp)
              .testTag("picker_open_whole_chapter"),
            shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
          ) {
            Text(
              text = "ABRIR CAPÍTULO INTEIRO",
              style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
            )
          }

          when {
            isLoading -> {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(220.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(28.dp), color = accent)
                  Text(
                    text = "Carregando versículos...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            verseNumbers.isEmpty() -> {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 28.dp, vertical = 40.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "Este capítulo ainda não está salvo offline. Toque em \"Abrir capítulo inteiro\" acima para lê-lo.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }

            else -> {
              LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 54.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(verseNumbers) { verseNum ->
                  Surface(
                    modifier = Modifier
                      .size(50.dp)
                      .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                      .gameClickable(sound = UiSound.CONFIRM) {
                        onSelect(book.id, chapter, verseNum)
                        onDismiss()
                      }
                      .testTag("verse_num_$verseNum"),
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = "$verseNum",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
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

@Composable
private fun BookSquareTile(
  book: BibleBook,
  accent: Color,
  isCurrent: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
      .gameClickable(sound = UiSound.CLICK, onClick = onClick)
      .testTag("book_item_${book.abbrev}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f),
      shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
      color = if (isCurrent) {
        accent.copy(alpha = 0.24f)
      } else {
        MaterialTheme.colorScheme.surfaceContainerLow
      },
      border = BorderStroke(
        width = if (isCurrent) 1.5.dp else 1.dp,
        color = if (isCurrent) accent else accent.copy(alpha = 0.35f),
      ),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = iconForBook(book),
          contentDescription = book.name,
          tint = if (isCurrent) accent else accent.copy(alpha = 0.9f),
          modifier = Modifier.size(28.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(5.dp))
    Text(
      text = book.name,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.2.sp,
        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
      ),
      color = if (isCurrent) accent else MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
