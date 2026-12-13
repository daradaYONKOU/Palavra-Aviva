package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.audio.LocalUiSoundManager
import com.example.ui.audio.UiSound
import com.example.ui.theme.LocalIsDarkReadingTheme
import com.example.ui.theme.RajdhaniFontFamily

/**
 * Tactile game-menu clickable modifier:
 * snappy spring press scale + low-latency UI click sound + optional subtle haptic tick.
 */
fun Modifier.gameClickable(
  sound: UiSound = UiSound.CLICK,
  enabled: Boolean = true,
  hapticsEnabled: Boolean = true,
  onClick: () -> Unit,
): Modifier = composed {
  val soundManager = LocalUiSoundManager.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.97f else 1f,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
    label = "game_press_scale",
  )

  this
    .graphicsLayer {
      scaleX = scale
      scaleY = scale
    }
    .clickable(
      interactionSource = interactionSource,
      indication = ripple(bounded = true),
      enabled = enabled,
      onClick = {
        soundManager.play(sound)
        if (hapticsEnabled) {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onClick()
      },
    )
}

/**
 * Subtle atmospheric game-menu background with radial glow and delicate geometric grid lines.
 */
@Composable
fun HudBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val isDark = LocalIsDarkReadingTheme.current
  val bg = MaterialTheme.colorScheme.background
  val gold = MaterialTheme.colorScheme.primary
  val cyan = MaterialTheme.colorScheme.secondary

  Box(modifier = modifier.fillMaxSize().background(bg)) {
    if (isDark) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        // Subtle ambient top-right cyan halo & bottom-left amber warmth
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(cyan.copy(alpha = 0.09f), Color.Transparent),
            center = Offset(size.width * 0.92f, size.height * 0.06f),
            radius = size.width * 0.85f,
          )
        )
        drawRect(
          brush = Brush.radialGradient(
            colors = listOf(gold.copy(alpha = 0.07f), Color.Transparent),
            center = Offset(size.width * 0.08f, size.height * 0.72f),
            radius = size.width * 0.9f,
          )
        )
        // Ultra-faint modern HUD grid
        val step = 64.dp.toPx()
        var x = 0f
        while (x < size.width) {
          drawLine(
            color = Color.White.copy(alpha = 0.022f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1f,
          )
          x += step
        }
        var y = 0f
        while (y < size.height) {
          drawLine(
            color = Color.White.copy(alpha = 0.022f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f,
          )
          y += step
        }
      }
    }
    content()
  }
}

@Composable
fun HudSectionHeader(
  index: String,
  title: String,
  modifier: Modifier = Modifier,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = index,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = RajdhaniFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
      ),
      color = MaterialTheme.colorScheme.secondary,
    )
    Box(
      modifier = Modifier
        .size(width = 10.dp, height = 2.dp)
        .background(MaterialTheme.colorScheme.primary),
    )
    Text(
      text = title.uppercase(),
      style = MaterialTheme.typography.labelLarge.copy(
        fontFamily = RajdhaniFontFamily,
        letterSpacing = 1.6.sp,
      ),
      color = MaterialTheme.colorScheme.onBackground,
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .height(1.dp)
        .background(
          Brush.horizontalGradient(
            listOf(
              MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
              Color.Transparent,
            )
          )
        ),
    )
    trailing?.invoke()
  }
}

@Composable
fun HudSegmentedProgress(
  progress: Float,
  modifier: Modifier = Modifier,
  segments: Int = 10,
) {
  val clamped = progress.coerceIn(0f, 1f)
  val filled = (clamped * segments).toInt()
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    repeat(segments) { idx ->
      val active = idx < filled || (clamped > 0f && idx == 0)
      Box(
        modifier = Modifier
          .weight(1f)
          .height(5.dp)
          .clip(CutCornerShape(topStart = 2.dp, bottomEnd = 2.dp))
          .background(
            if (active) {
              Brush.horizontalGradient(
                listOf(
                  MaterialTheme.colorScheme.primary,
                  MaterialTheme.colorScheme.secondary,
                )
              )
            } else {
              Brush.horizontalGradient(
                listOf(
                  MaterialTheme.colorScheme.outlineVariant,
                  MaterialTheme.colorScheme.outlineVariant,
                )
              )
            }
          ),
      )
    }
  }
}

@Composable
fun VersionBadge(
  code: String,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
) {
  val bg = if (highlighted) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.secondaryContainer
  }
  val fg = if (highlighted) {
    MaterialTheme.colorScheme.onPrimary
  } else {
    MaterialTheme.colorScheme.onSecondaryContainer
  }
  Surface(
    modifier = modifier,
    shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
    color = bg,
    border = if (!highlighted) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)) else null,
  ) {
    Text(
      text = code.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = RajdhaniFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
      ),
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

/**
 * Chamfered dark-glass HUD panel with optional glowing left accent rail.
 */
@Composable
fun EditorialCard(
  modifier: Modifier = Modifier,
  accentBar: Boolean = false,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  content: @Composable () -> Unit,
) {
  val shape = MaterialTheme.shapes.medium
  Surface(
    modifier = modifier.then(
      if (accentBar) {
        Modifier.drawWithContent {
          drawContent()
          drawLine(
            color = accentColor,
            start = Offset(0f, 14.dp.toPx()),
            end = Offset(0f, size.height - 6.dp.toPx()),
            strokeWidth = 3.5.dp.toPx(),
          )
        }
      } else {
        Modifier
      }
    ),
    shape = shape,
    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
    border = BorderStroke(
      1.dp,
      Brush.linearGradient(
        listOf(
          MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        )
      ),
    ),
    tonalElevation = 0.dp,
  ) {
    content()
  }
}

@Composable
fun EmptyStudyState(
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 28.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .size(164.dp)
        .clip(MaterialTheme.shapes.large)
        .background(MaterialTheme.colorScheme.surfaceContainerLow),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_study_empty),
        contentDescription = stringResource(id = R.string.cd_empty_study),
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
      )
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(
      text = title.uppercase(),
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}
