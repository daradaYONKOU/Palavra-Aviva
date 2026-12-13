package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.PlanProgressEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.VerseEntity
import com.example.data.db.VersionMetaEntity
import com.example.data.model.BibleCatalog
import com.example.ui.audio.UiSound
import com.example.ui.components.EditorialCard
import com.example.ui.components.HudBackdrop
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudSegmentedProgress
import com.example.ui.components.VersionBadge
import com.example.ui.components.gameClickable
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.ReadingFont
import java.util.Calendar

@Composable
fun HomeScreen(
  dailyVerse: VerseEntity?,
  activeVersionId: String,
  lastBookId: Int,
  lastChapter: Int,
  soundEnabled: Boolean,
  versionMetas: List<VersionMetaEntity>,
  recentHistory: List<ReadingHistoryEntity>,
  planProgress: List<PlanProgressEntity>,
  bookmarksCount: Int,
  notesCount: Int,
  highlightsCount: Int,
  onToggleSound: (Boolean) -> Unit,
  onOpenChapter: (Int, Int, Int?) -> Unit,
  onSelectVersion: (String) -> Unit,
  onCopyVerse: (VerseEntity) -> Unit,
  onShareVerse: (VerseEntity) -> Unit,
  onBookmarkVerse: (VerseEntity) -> Unit,
  onNavigateToSearch: () -> Unit,
  onNavigateToStudy: () -> Unit,
  onNavigateToPlans: () -> Unit,
  onNavigateToVersions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val greeting = remember {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    when {
      hour < 12 -> "SESSÃO MATINAL"
      hour < 18 -> "SESSÃO DA TARDE"
      else -> "SESSÃO NOTURNA"
    }
  }
  val activeCode = remember(activeVersionId, versionMetas) {
    versionMetas.find { it.versionId == activeVersionId }?.code
      ?: BibleCatalog.versions.find { it.id == activeVersionId }?.code
      ?: activeVersionId
  }
  val lastBook = BibleCatalog.bookById(lastBookId)
  val completedByPlan = remember(planProgress) {
    planProgress.filter { it.completed }.groupBy { it.planId }
  }

  HudBackdrop(modifier = modifier) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // --- Top Game-Menu Status Header ---
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondary),
              )
              Text(
                text = "$greeting // OFFLINE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = MaterialTheme.colorScheme.secondary,
              )
            }
            Text(
              text = "BÍBLIA AVIVA",
              style = MaterialTheme.typography.displayLarge.copy(
                letterSpacing = 1.8.sp,
                fontSize = 28.sp,
              ),
              maxLines = 1,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            // Sound toggle button
            Surface(
              modifier = Modifier
                .size(44.dp)
                .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                .gameClickable(sound = UiSound.TOGGLE) { onToggleSound(!soundEnabled) }
                .testTag("home_sound_toggle"),
              shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              border = BorderStroke(
                1.dp,
                if (soundEnabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outlineVariant,
              ),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (soundEnabled) {
                    Icons.AutoMirrored.Outlined.VolumeUp
                  } else {
                    Icons.AutoMirrored.Outlined.VolumeOff
                  },
                  contentDescription = if (soundEnabled) "Desativar sons" else "Ativar sons",
                  tint = if (soundEnabled) {
                    MaterialTheme.colorScheme.secondary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                  modifier = Modifier.size(20.dp),
                )
              }
            }

            // Active Version Pill
            Surface(
              modifier = Modifier
                .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                .gameClickable(sound = UiSound.CLICK, onClick = onNavigateToVersions)
                .testTag("home_active_version_pill"),
              shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = activeCode,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "▾",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }

      // --- Cinematic Dark HUD Hero Banner (Versículo do Dia) ---
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(
            1.dp,
            Brush.linearGradient(
              listOf(
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                MaterialTheme.colorScheme.outlineVariant,
              )
            ),
          ),
          color = Color(0xFF0C1018),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_dark_hud),
              contentDescription = stringResource(R.string.cd_hero_bible),
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color(0xE6090C12),
                      Color(0xB8090C12),
                      Color(0x55090C12),
                    )
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "01 // ${stringResource(R.string.verse_of_the_day).uppercase()}",
                  style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                  color = Color(0xFF4CC9F0),
                )
                if (dailyVerse != null) {
                  VersionBadge(
                    code = versionMetas.find { it.versionId == dailyVerse.versionId }?.code
                      ?: dailyVerse.versionId,
                  )
                }
              }
              Spacer(modifier = Modifier.height(14.dp))
              if (dailyVerse != null) {
                Text(
                  text = "“${dailyVerse.text}”",
                  style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = ReadingFont.LORA.family,
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                  ),
                  color = Color(0xFFF4F7FC),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = BibleCatalog.formatReference(dailyVerse.bookId, dailyVerse.chapter, dailyVerse.verse).uppercase(),
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = RajdhaniFontFamily,
                    letterSpacing = 1.4.sp,
                  ),
                  color = Color(0xFFF0BC5E),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    modifier = Modifier
                      .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
                      .gameClickable(sound = UiSound.CONFIRM) {
                        onOpenChapter(dailyVerse.bookId, dailyVerse.chapter, dailyVerse.verse)
                      }
                      .testTag("home_daily_read_button"),
                    shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                    color = Color(0xFFF0BC5E),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = Color(0xFF191103),
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = "LER AGORA",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.3.sp),
                        color = Color(0xFF191103),
                      )
                    }
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudMiniIconButton(
                      icon = Icons.Outlined.BookmarkBorder,
                      contentDescription = stringResource(R.string.cd_bookmark),
                      onClick = { onBookmarkVerse(dailyVerse) },
                    )
                    HudMiniIconButton(
                      icon = Icons.Outlined.ContentCopy,
                      contentDescription = stringResource(R.string.cd_copy),
                      onClick = { onCopyVerse(dailyVerse) },
                    )
                    HudMiniIconButton(
                      icon = Icons.Outlined.Share,
                      contentDescription = stringResource(R.string.cd_share),
                      onClick = { onShareVerse(dailyVerse) },
                    )
                  }
                }
              } else {
                Text(
                  text = "Inicie sua leitura diária pela Bíblia.",
                  style = MaterialTheme.typography.bodyLarge,
                  color = Color(0xFFF4F7FC),
                )
              }
            }
          }
        }
      }

      // --- Primary Game-Menu Action (Continuar Leitura) ---
      item {
        Column(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HudSectionHeader(index = "02", title = "Continuar leitura")
          EditorialCard(
            accentBar = true,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .fillMaxWidth()
              .clip(MaterialTheme.shapes.medium)
              .gameClickable(sound = UiSound.CONFIRM) {
                onOpenChapter(lastBookId, lastChapter, null)
              }
              .testTag("home_continue_reading_card"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                modifier = Modifier.size(48.dp),
                shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${lastBook.name} $lastChapter".uppercase(),
                  style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.0.sp),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Versão $activeCode · ${lastBook.testament.label}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      // --- Quick Menu 2x2 Grid (Game Menu Navigation) ---
      item {
        Column(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HudSectionHeader(index = "03", title = "Menu principal")
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GameMenuTile(
              index = "A",
              title = "Escrituras",
              subtitle = "66 livros",
              icon = Icons.AutoMirrored.Outlined.MenuBook,
              accent = MaterialTheme.colorScheme.primary,
              onClick = { onOpenChapter(lastBookId, lastChapter, null) },
              modifier = Modifier.weight(1f),
            )
            GameMenuTile(
              index = "B",
              title = "Buscar",
              subtitle = "Ref. ou palavra",
              icon = Icons.Outlined.Search,
              accent = MaterialTheme.colorScheme.secondary,
              onClick = onNavigateToSearch,
              modifier = Modifier.weight(1f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GameMenuTile(
              index = "C",
              title = "Meu Estudo",
              subtitle = "${bookmarksCount + notesCount + highlightsCount} registros",
              icon = Icons.Outlined.Bookmarks,
              accent = MaterialTheme.colorScheme.tertiary,
              onClick = onNavigateToStudy,
              modifier = Modifier.weight(1f),
            )
            GameMenuTile(
              index = "D",
              title = "Versões",
              subtitle = "Offline & JSON",
              icon = Icons.Outlined.LibraryBooks,
              accent = MaterialTheme.colorScheme.secondary,
              onClick = onNavigateToVersions,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // --- Quick Stats Strip ---
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HudStatBox(
            label = "FAVORITOS",
            value = bookmarksCount,
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          HudStatBox(
            label = "DESTAQUES",
            value = highlightsCount,
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
          HudStatBox(
            label = "NOTAS",
            value = notesCount,
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // --- Quick Version Switcher ---
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HudSectionHeader(
            index = "04",
            title = "Troca rápida de versão",
            modifier = Modifier.padding(horizontal = 20.dp),
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            BibleCatalog.versions.take(6).forEach { v ->
              val selected = activeVersionId == v.id
              Surface(
                modifier = Modifier
                  .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                  .gameClickable(sound = UiSound.TAB) { onSelectVersion(v.id) }
                  .testTag("home_version_chip_${v.code}"),
                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                color = if (selected) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.surfaceContainerHigh
                },
                border = BorderStroke(
                  1.dp,
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
                ),
              ) {
                Text(
                  text = v.code,
                  style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                  color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
              }
            }
          }
        }
      }

      // --- Reading Plans ---
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HudSectionHeader(
            index = "05",
            title = "Planos de leitura",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = {
              Text(
                text = "VER TODOS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .clip(CutCornerShape(6.dp))
                  .gameClickable(sound = UiSound.CLICK, onClick = onNavigateToPlans)
                  .padding(horizontal = 6.dp, vertical = 4.dp),
              )
            },
          )
          Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            BibleCatalog.readingPlans.take(2).forEach { plan ->
              val doneCount = completedByPlan[plan.id]?.size ?: 0
              val progress = if (plan.days.isEmpty()) 0f else doneCount.toFloat() / plan.days.size
              EditorialCard(
                accentBar = true,
                accentColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .gameClickable(sound = UiSound.CLICK, onClick = onNavigateToPlans),
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = plan.title,
                      style = MaterialTheme.typography.titleSmall,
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
                  Spacer(modifier = Modifier.height(12.dp))
                  HudSegmentedProgress(progress = progress, segments = plan.days.size.coerceAtMost(10))
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "$doneCount / ${plan.days.size} CONCLUÍDOS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }
      }

      // --- Recent Reading History ---
      if (recentHistory.isNotEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HudSectionHeader(
              index = "06",
              title = "Histórico recente",
              modifier = Modifier.padding(horizontal = 20.dp),
            )
            LazyRow(
              contentPadding = PaddingValues(horizontal = 20.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(recentHistory.take(10), key = { "${it.bookId}_${it.chapter}" }) { entry ->
                val b = BibleCatalog.bookById(entry.bookId)
                EditorialCard(
                  modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .gameClickable(sound = UiSound.CLICK) {
                      onOpenChapter(entry.bookId, entry.chapter, null)
                    },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = "${b.displayAbbrev.uppercase()} ${entry.chapter}",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = versionMetas.find { it.versionId == entry.versionId }?.code
                        ?: entry.versionId,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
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

@Composable
private fun HudMiniIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .size(40.dp)
      .clip(CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp))
      .gameClickable(sound = UiSound.CLICK, onClick = onClick),
    shape = CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp),
    color = Color(0x99161E2C),
    border = BorderStroke(1.dp, Color(0x664CC9F0)),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = Color(0xFFF3F6FB),
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun GameMenuTile(
  index: String,
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  EditorialCard(
    accentBar = true,
    accentColor = accent,
    modifier = modifier
      .clip(MaterialTheme.shapes.medium)
      .gameClickable(sound = UiSound.CLICK, onClick = onClick),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(22.dp),
        )
        Text(
          text = index,
          style = MaterialTheme.typography.labelSmall,
          color = accent.copy(alpha = 0.7f),
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, letterSpacing = 0.9.sp),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun HudStatBox(
  label: String,
  value: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  EditorialCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value.toString().padStart(2, '0'),
        style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.2.sp),
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
