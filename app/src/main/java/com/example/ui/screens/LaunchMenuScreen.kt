package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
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
import com.example.data.db.VersionMetaEntity
import com.example.data.model.BibleCatalog
import com.example.data.model.DevotionalCatalog
import com.example.ui.audio.UiSound
import com.example.ui.components.HudSegmentedProgress
import com.example.ui.components.gameClickable
import com.example.ui.theme.RajdhaniFontFamily
import kotlinx.coroutines.delay
import java.util.Calendar

/**
 * Modern dark game-style Start Menu presented when the app opens,
 * letting the user choose between Bíblia, Devocional, and Plano de Leitura.
 */
@Composable
fun LaunchMenuScreen(
  activeVersionId: String,
  lastBookId: Int,
  lastChapter: Int,
  soundEnabled: Boolean,
  versionMetas: List<VersionMetaEntity>,
  completedDevotionals: Set<String>,
  planProgress: List<PlanProgressEntity>,
  onToggleSound: (Boolean) -> Unit,
  onEnterBible: () -> Unit,
  onEnterDevotional: () -> Unit,
  onEnterPlans: () -> Unit,
  onEnterSearch: () -> Unit,
  onEnterVersions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeCode = remember(activeVersionId, versionMetas) {
    versionMetas.find { it.versionId == activeVersionId }?.code
      ?: BibleCatalog.versions.find { it.id == activeVersionId }?.code
      ?: activeVersionId
  }
  val lastBook = BibleCatalog.bookById(lastBookId)
  val todayDevotional = remember {
    DevotionalCatalog.forDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
  }
  val devDoneToday = completedDevotionals.contains(todayDevotional.id)

  val totalPlanDays = remember { BibleCatalog.readingPlans.sumOf { it.days.size } }
  val completedPlanDays = remember(planProgress) { planProgress.count { it.completed } }
  val overallPlanRatio = if (totalPlanDays == 0) 0f else completedPlanDays.toFloat() / totalPlanDays

  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay(40)
    visible = true
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF090C12)),
  ) {
    // Full-bleed atmospheric cinematic dark background
    Image(
      painter = painterResource(id = R.drawable.img_hero_dark_hud),
      contentDescription = stringResource(R.string.cd_hero_bible),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0xD6080B11),
              Color(0xC2090C12),
              Color(0xF0080B11),
              Color(0xFA07090E),
            )
          )
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 22.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // --- Top Bar ---
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.secondary),
          )
          Text(
            text = "OFFLINE // $activeCode",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = RajdhaniFontFamily,
              letterSpacing = 1.6.sp,
            ),
            color = MaterialTheme.colorScheme.secondary,
          )
        }

        Surface(
          modifier = Modifier
            .size(44.dp)
            .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
            .gameClickable(sound = UiSound.TOGGLE) { onToggleSound(!soundEnabled) }
            .testTag("launch_sound_toggle"),
          shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
          color = Color(0xBB151C28),
          border = BorderStroke(
            1.dp,
            if (soundEnabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
            else Color(0x44FFFFFF),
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
              tint = if (soundEnabled) MaterialTheme.colorScheme.secondary else Color(0xFF94A3B8),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      // --- Game Title Emblem ---
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "SELECIONE UMA ÁREA",
          style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = RajdhaniFontFamily,
            letterSpacing = 2.6.sp,
          ),
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "BÍBLIA AVIVA",
          style = MaterialTheme.typography.displayLarge.copy(
            fontFamily = RajdhaniFontFamily,
            fontSize = 40.sp,
            lineHeight = 42.sp,
            letterSpacing = 2.4.sp,
          ),
          maxLines = 1,
          color = Color(0xFFF5F8FD),
        )
        Text(
          text = "Bíblia · Devocional · Planos · Uso Pessoal",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFB4C0D3),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Box(
          modifier = Modifier
            .width(72.dp)
            .height(3.dp)
            .background(
              Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
              )
            ),
        )
      }

      Spacer(modifier = Modifier.height(28.dp))

      // --- 3 Main Area Cards ---
      AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          LaunchAreaCard(
            index = "01",
            title = "BÍBLIA",
            subtitle = "Várias versões, busca, comparação paralela, favoritos e anotações.",
            statusText = "CONTINUAR: ${lastBook.name.uppercase()} $lastChapter · $activeCode",
            icon = Icons.AutoMirrored.Outlined.MenuBook,
            accent = MaterialTheme.colorScheme.primary,
            onClick = onEnterBible,
            modifier = Modifier.testTag("launch_area_bible"),
          )

          LaunchAreaCard(
            index = "02",
            title = "DEVOCIONAL",
            subtitle = "Versículo do dia, reflexão guiada, oração e diário pessoal.",
            statusText = if (devDoneToday) {
              "CONCLUÍDO HOJE ✓ · ${todayDevotional.theme.uppercase()}"
            } else {
              "HOJE: ${todayDevotional.title.uppercase()}"
            },
            icon = Icons.Outlined.AutoAwesome,
            accent = MaterialTheme.colorScheme.secondary,
            onClick = onEnterDevotional,
            modifier = Modifier.testTag("launch_area_devotional"),
          )

          LaunchAreaCard(
            index = "03",
            title = "PLANO DE LEITURA",
            subtitle = "Metas diárias organizadas com progresso salvo offline.",
            statusText = "$completedPlanDays DE $totalPlanDays LEITURAS CONCLUÍDAS",
            icon = Icons.Outlined.TaskAlt,
            accent = MaterialTheme.colorScheme.tertiary,
            progress = overallPlanRatio,
            onClick = onEnterPlans,
            modifier = Modifier.testTag("launch_area_plans"),
          )
        }
      }

      Spacer(modifier = Modifier.height(26.dp))

      // --- Secondary Footer Quick Actions ---
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FooterQuickChip(
          icon = Icons.Outlined.Search,
          label = "BUSCAR",
          onClick = onEnterSearch,
          modifier = Modifier
            .weight(1f)
            .testTag("launch_quick_search"),
        )
        FooterQuickChip(
          icon = Icons.Outlined.LibraryBooks,
          label = "VERSÕES & AJUSTES",
          onClick = onEnterVersions,
          modifier = Modifier
            .weight(1f)
            .testTag("launch_quick_versions"),
        )
      }
    }
  }
}

@Composable
private fun LaunchAreaCard(
  index: String,
  title: String,
  subtitle: String,
  statusText: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  progress: Float? = null,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp))
      .gameClickable(sound = UiSound.CONFIRM, onClick = onClick)
      .drawWithContent {
        drawContent()
        drawLine(
          color = accent,
          start = Offset(0f, 18.dp.toPx()),
          end = Offset(0f, size.height - 6.dp.toPx()),
          strokeWidth = 4.dp.toPx(),
        )
      },
    shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp),
    color = Color(0xDC111722),
    border = BorderStroke(
      width = 1.dp,
      brush = Brush.horizontalGradient(
        listOf(accent.copy(alpha = 0.78f), Color(0x33475569))
      ),
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          modifier = Modifier.size(48.dp),
          shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
          color = accent.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accent,
              modifier = Modifier.size(24.dp),
            )
          }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "$index // ÁREA",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = RajdhaniFontFamily,
              letterSpacing = 1.6.sp,
            ),
            color = accent,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontFamily = RajdhaniFontFamily,
              letterSpacing = 1.8.sp,
            ),
            color = Color(0xFFF3F6FB),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
          contentDescription = "Entrar em $title",
          tint = accent,
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFFB3C0D4),
        lineHeight = 18.sp,
      )

      if (progress != null) {
        Spacer(modifier = Modifier.height(10.dp))
        HudSegmentedProgress(progress = progress, segments = 10)
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = statusText,
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = RajdhaniFontFamily,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.1.sp,
        ),
        color = accent.copy(alpha = 0.92f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun FooterQuickChip(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
      .gameClickable(sound = UiSound.CLICK, onClick = onClick),
    shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
    color = Color(0xCC121824),
    border = BorderStroke(1.dp, Color(0x4464748B)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontFamily = RajdhaniFontFamily,
          letterSpacing = 1.1.sp,
        ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
