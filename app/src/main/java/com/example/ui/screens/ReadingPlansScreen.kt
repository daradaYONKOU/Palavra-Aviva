package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.PlanProgressEntity
import com.example.data.model.BibleCatalog
import com.example.ui.audio.UiSound
import com.example.ui.components.EditorialCard
import com.example.ui.components.HudBackdrop
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudSegmentedProgress
import com.example.ui.components.VersionBadge
import com.example.ui.components.gameClickable

@Composable
fun ReadingPlansScreen(
  planProgress: List<PlanProgressEntity>,
  onTogglePlanDay: (String, Int, Boolean) -> Unit,
  onOpenChapter: (Int, Int, Int?) -> Unit,
  onBackToMenu: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progressMap = remember(planProgress) {
    planProgress.associateBy { "${it.planId}_${it.dayNumber}" }
  }
  val totalDays = remember { BibleCatalog.readingPlans.sumOf { it.days.size } }
  val totalDone = remember(progressMap) { progressMap.values.count { it.completed } }
  val overallRatio = if (totalDays == 0) 0f else totalDone.toFloat() / totalDays

  var expandedPlanId by remember { mutableStateOf(BibleCatalog.readingPlans.firstOrNull()?.id) }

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
            .testTag("plans_back_menu"),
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
              tint = MaterialTheme.colorScheme.tertiary,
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
            text = "PLANO DE LEITURA",
            style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.6.sp),
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "$totalDone de $totalDays leituras concluídas",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // --- Overall Progress Summary ---
        item {
          EditorialCard(
            accentBar = true,
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              HudSectionHeader(index = "00", title = "Progresso geral")
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
              ) {
                Text(
                  text = "${(overallRatio * 100).toInt()}%",
                  style = MaterialTheme.typography.displaySmall,
                  color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                  text = "$totalDone / $totalDays DIAS",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              HudSegmentedProgress(progress = overallRatio, segments = 12)
            }
          }
        }

        // --- Reading Plans Catalog ---
        items(BibleCatalog.readingPlans, key = { it.id }) { plan ->
          val completedCount = plan.days.count {
            progressMap["${plan.id}_${it.dayNumber}"]?.completed == true
          }
          val ratio = if (plan.days.isEmpty()) 0f else completedCount.toFloat() / plan.days.size
          val isExpanded = expandedPlanId == plan.id

          EditorialCard(
            accentBar = true,
            accentColor = if (completedCount == plan.days.size) {
              MaterialTheme.colorScheme.tertiary
            } else {
              MaterialTheme.colorScheme.primary
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(CutCornerShape(6.dp))
                  .gameClickable(sound = UiSound.CLICK) {
                    expandedPlanId = if (isExpanded) null else plan.id
                  }
                  .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    VersionBadge(code = plan.category, highlighted = completedCount == plan.days.size)
                    Text(
                      text = "$completedCount / ${plan.days.size}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = plan.title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, letterSpacing = 0.8.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = plan.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(
                  imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }

              Spacer(modifier = Modifier.height(10.dp))
              HudSegmentedProgress(progress = ratio, segments = plan.days.size.coerceAtMost(10))

              AnimatedVisibility(visible = isExpanded) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  plan.days.forEach { day ->
                    val isDone = progressMap["${plan.id}_${day.dayNumber}"]?.completed == true
                    val book = BibleCatalog.bookById(day.bookId)
                    Surface(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
                        .gameClickable(sound = UiSound.CLICK) {
                          onOpenChapter(day.bookId, day.chapter, null)
                        },
                      shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                      color = MaterialTheme.colorScheme.surfaceContainer,
                      border = BorderStroke(
                        1.dp,
                        if (isDone) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant,
                      ),
                    ) {
                      Row(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        IconButton(
                          onClick = { onTogglePlanDay(plan.id, day.dayNumber, !isDone) },
                          modifier = Modifier
                            .size(40.dp)
                            .testTag("dedicated_plan_${plan.id}_day_${day.dayNumber}"),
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
                            text = "DIA ${day.dayNumber.toString().padStart(2, '0')} · ${book.name.uppercase()} ${day.chapter}",
                            style = MaterialTheme.typography.labelLarge.copy(
                              fontWeight = FontWeight.Bold,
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
                        Icon(
                          Icons.AutoMirrored.Outlined.MenuBook,
                          contentDescription = "Abrir na Bíblia",
                          tint = MaterialTheme.colorScheme.secondary,
                          modifier = Modifier
                            .padding(end = 8.dp)
                            .size(18.dp),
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
}
