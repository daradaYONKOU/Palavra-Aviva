package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import com.example.ui.audio.UiSound
import com.example.ui.components.HudBackdrop
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.gameClickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.VerseEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.model.BibleCatalog
import com.example.ui.SearchUiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.EmptyStudyState
import com.example.ui.components.VersionBadge
import com.example.ui.theme.ReadingFont

@Composable
fun SearchScreen(
  state: SearchUiState,
  activeVersionId: String,
  versionMetas: List<VersionMetaEntity>,
  onQueryChange: (String) -> Unit,
  onToggleAllVersions: (Boolean) -> Unit,
  onTestamentFilterChange: (String) -> Unit,
  onOpenChapter: (Int, Int, Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeCode = remember(activeVersionId, versionMetas) {
    versionMetas.find { it.versionId == activeVersionId }?.code ?: activeVersionId
  }
  val suggestions = remember {
    listOf("pastor", "amor", "paz", "luz", "refúgio", "coração", "fé", "oração")
  }

  HudBackdrop(modifier = modifier) {
    Column(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(top = 16.dp, bottom = 8.dp),
      ) {
        Text(
          text = "BUSCAR",
          style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 1.8.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Pesquise palavras ou digite uma referência direta",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      Spacer(modifier = Modifier.height(14.dp))
      OutlinedTextField(
        value = state.query,
        onValueChange = onQueryChange,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("search_query_input"),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (state.query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
            }
          }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = !state.searchAllVersions,
          onClick = { onToggleAllVersions(false) },
          label = { Text("Apenas $activeCode") },
          modifier = Modifier.testTag("search_scope_current"),
        )
        FilterChip(
          selected = state.searchAllVersions,
          onClick = { onToggleAllVersions(true) },
          label = { Text("Todas offline") },
          modifier = Modifier.testTag("search_scope_all"),
        )
        FilterChip(
          selected = state.testamentFilter == "ALL",
          onClick = { onTestamentFilterChange("ALL") },
          label = { Text("Todos") },
        )
        FilterChip(
          selected = state.testamentFilter == "OLD",
          onClick = { onTestamentFilterChange("OLD") },
          label = { Text("AT") },
        )
        FilterChip(
          selected = state.testamentFilter == "NEW",
          onClick = { onTestamentFilterChange("NEW") },
          label = { Text("NT") },
        )
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Direct reference jump card (e.g. "João 3:16" or "Sl 23")
      state.parsedReference?.let { parsed ->
        item(key = "direct_ref") {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(MaterialTheme.shapes.medium)
              .gameClickable(sound = UiSound.CONFIRM) {
                onOpenChapter(parsed.book.id, parsed.chapter, parsed.verse)
              }
              .testTag("search_direct_ref_card"),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Ir direto para referência",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
                Text(
                  text = BibleCatalog.formatReference(parsed.book.id, parsed.chapter, parsed.verse),
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Icon(
                Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }
      }

      if (state.query.trim().length < 2) {
        item(key = "suggestions") {
          Column(modifier = Modifier.padding(top = 8.dp)) {
            Text(
              text = "Sugestões de busca",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              suggestions.forEach { term ->
                FilterChip(
                  selected = false,
                  onClick = { onQueryChange(term) },
                  label = { Text(term) },
                )
              }
            }
            Spacer(modifier = Modifier.height(16.dp))
            EmptyStudyState(
              title = "Busque nas Escrituras",
              subtitle = "Pesquisa instantânea em todos os capítulos salvos offline. Para pesquisar a Bíblia inteira, baixe uma versão completa na aba Versões.",
            )
          }
        }
      } else if (state.isSearching) {
        item(key = "loading") {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
          }
        }
      } else if (state.results.isEmpty() && state.parsedReference == null) {
        item(key = "empty_results") {
          EmptyStudyState(
            title = "Nenhum resultado encontrado",
            subtitle = "Tente outra palavra ou baixe a versão completa na aba Versões para pesquisar todos os 66 livros offline.",
          )
        }
      } else if (state.results.isNotEmpty()) {
        item(key = "count") {
          Text(
            text = "${state.results.size} ${if (state.results.size == 1) "versículo encontrado" else "versículos encontrados"}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 2.dp),
          )
        }
        items(
          state.results,
          key = { "${it.versionId}_${it.bookId}_${it.chapter}_${it.verse}" },
        ) { verse ->
          SearchResultCard(
            verse = verse,
            query = state.query.trim(),
            versionCode = versionMetas.find { it.versionId == verse.versionId }?.code
              ?: verse.versionId,
            onClick = { onOpenChapter(verse.bookId, verse.chapter, verse.verse) },
          )
        }
      }
    }
  }
  }
}

@Composable
private fun SearchResultCard(
  verse: VerseEntity,
  query: String,
  versionCode: String,
  onClick: () -> Unit,
) {
  val ref = BibleCatalog.formatReference(verse.bookId, verse.chapter, verse.verse)
  val highlightBg = MaterialTheme.colorScheme.secondaryContainer
  val highlightFg = MaterialTheme.colorScheme.onSecondaryContainer

  val highlightedText = remember(verse.text, query, highlightBg, highlightFg) {
    buildAnnotatedString {
      val lowerText = verse.text.lowercase()
      val lowerQuery = query.lowercase()
      var start = 0
      while (lowerQuery.isNotEmpty()) {
        val idx = lowerText.indexOf(lowerQuery, start)
        if (idx < 0) {
          append(verse.text.substring(start))
          break
        }
        append(verse.text.substring(start, idx))
        pushStyle(SpanStyle(background = highlightBg, color = highlightFg, fontWeight = FontWeight.Bold))
        append(verse.text.substring(idx, idx + query.length))
        pop()
        start = idx + query.length
      }
    }
  }

  EditorialCard(
    accentBar = true,
    accentColor = MaterialTheme.colorScheme.secondary,
    modifier = Modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.medium)
      .gameClickable(sound = UiSound.CLICK, onClick = onClick),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = ref,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        VersionBadge(code = versionCode)
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = highlightedText,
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
