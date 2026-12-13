package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.example.ui.audio.LocalUiSoundManager
import com.example.ui.audio.UiSound
import com.example.ui.components.HudBackdrop
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.gameClickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.VersionMetaEntity
import com.example.data.db.VersionStats
import com.example.data.model.BibleCatalog
import com.example.data.model.BibleVersionInfo
import com.example.data.prefs.ReaderSettings
import com.example.ui.VersionDownloadState
import com.example.ui.components.EditorialCard
import com.example.ui.components.VersionBadge
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ReadingFont
import com.example.ui.theme.ReadingSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlin.math.roundToInt

@Composable
fun VersionsScreen(
  settings: ReaderSettings,
  versionMetas: List<VersionMetaEntity>,
  versionStats: Map<String, VersionStats>,
  downloadState: VersionDownloadState?,
  onSelectActiveVersion: (String) -> Unit,
  onDownloadFullVersion: (BibleVersionInfo) -> Unit,
  onRemoveVersionCache: (String, Boolean) -> Unit,
  onImportCustomJson: (String, String, String, InputStream) -> Unit,
  onBuildBackupJson: suspend () -> String,
  onRestoreBackupJson: (String) -> Unit,
  onThemeChange: (AppThemeMode) -> Unit,
  onFontChange: (ReadingFont) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onSpacingChange: (ReadingSpacing) -> Unit,
  onParagraphModeChange: (Boolean) -> Unit,
  onKeepScreenOnChange: (Boolean) -> Unit,
  onSoundEnabledChange: (Boolean) -> Unit,
  onHapticsEnabledChange: (Boolean) -> Unit,
  onClearHistory: () -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val soundManager = LocalUiSoundManager.current
  val scope = rememberCoroutineScope()

  var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
  var importCode by remember { mutableStateOf("MINHA") }
  var importName by remember { mutableStateOf("Bíblia Pessoal") }
  var importLang by remember { mutableStateOf("Português") }
  var confirmDeleteVersion by remember { mutableStateOf<Triple<String, String, Boolean>?>(null) }

  val importBibleLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      pendingImportUri = uri
    }
  }

  val exportBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null) {
      scope.launch {
        try {
          val json = onBuildBackupJson()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(json.toByteArray(Charsets.UTF_8))
            }
          }
          onNotify("Backup pessoal salvo com sucesso!")
        } catch (e: Exception) {
          onNotify("Erro ao exportar backup: ${e.message}")
        }
      }
    }
  }

  val restoreBackupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      scope.launch {
        try {
          val json = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
          }
          if (!json.isNullOrBlank()) {
            onRestoreBackupJson(json)
          } else {
            onNotify("Arquivo de backup vazio.")
          }
        } catch (e: Exception) {
          onNotify("Erro ao ler backup: ${e.message}")
        }
      }
    }
  }

  val customVersions = remember(versionMetas) {
    versionMetas.filter { it.isCustom }
  }

  HudBackdrop(modifier = modifier) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
    // --- Library Hero Header ---
    item {
      Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
          text = "Versões & Ajustes",
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Acervo pessoal e offline da Bíblia Sagrada",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(MaterialTheme.shapes.large),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_versions_library),
            contentDescription = stringResource(R.string.cd_versions_library),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.horizontalGradient(
                  listOf(Color(0xD9201410), Color(0x88201410))
                )
              ),
          )
          Column(
            modifier = Modifier
              .align(Alignment.CenterStart)
              .padding(18.dp),
          ) {
            Text(
              text = "Biblioteca Pessoal",
              style = MaterialTheme.typography.titleLarge,
              color = Color(0xFFFFF8EC),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Baixe traduções completas para ler sem internet ou importe seus arquivos JSON.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFEBE0CC),
            )
          }
        }
      }
    }

    // --- Active Download Banner ---
    if (downloadState != null) {
      item(key = "download_progress") {
        EditorialCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = downloadState.statusMessage,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "${(downloadState.progress * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
              progress = { downloadState.progress.coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            )
          }
        }
      }
    }

    // --- Available Versions Catalog ---
    item {
      Text(
        text = "Traduções disponíveis",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
    }

    items(BibleCatalog.versions, key = { it.id }) { info ->
      val meta = versionMetas.find { it.versionId == info.id }
      val stats = versionStats[info.id]
      val isActive = settings.activeVersionId == info.id
      val isComplete = meta?.isComplete == true
      val cachedChapters = stats?.chapterCount ?: 0
      val verseCount = stats?.verseCount ?: 0
      val isDownloadingThis = downloadState?.versionId == info.id

      VersionCard(
        code = info.code,
        name = info.name,
        language = info.language,
        description = info.description,
        isActive = isActive,
        isComplete = isComplete,
        cachedChapters = cachedChapters,
        verseCount = verseCount,
        canDownloadFull = info.fullDownloadUrl != null,
        isDownloading = isDownloadingThis,
        canDeleteCache = cachedChapters > 0 && (!info.isBuiltInBase || isComplete || cachedChapters > 8),
        onUseClick = { onSelectActiveVersion(info.id) },
        onDownloadClick = { onDownloadFullVersion(info) },
        onDeleteClick = { confirmDeleteVersion = Triple(info.id, info.code, false) },
        modifier = Modifier.padding(horizontal = 20.dp),
      )
    }

    // --- Custom Imported Versions ---
    if (customVersions.isNotEmpty()) {
      item {
        Text(
          text = "Versões importadas por você",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
      items(customVersions, key = { it.versionId }) { meta ->
        val stats = versionStats[meta.versionId]
        VersionCard(
          code = meta.code,
          name = meta.name,
          language = meta.language,
          description = meta.description,
          isActive = settings.activeVersionId == meta.versionId,
          isComplete = meta.isComplete,
          cachedChapters = stats?.chapterCount ?: meta.chapterCount,
          verseCount = stats?.verseCount ?: meta.verseCount,
          canDownloadFull = false,
          isDownloading = false,
          canDeleteCache = true,
          onUseClick = { onSelectActiveVersion(meta.versionId) },
          onDownloadClick = {},
          onDeleteClick = { confirmDeleteVersion = Triple(meta.versionId, meta.code, true) },
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }

    // --- Personal Import & Backup Tools ---
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Ferramentas pessoais",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        EditorialCard(modifier = Modifier.fillMaxWidth()) {
          Column {
            ToolRow(
              icon = Icons.Outlined.FileUpload,
              title = "Importar Bíblia em JSON",
              subtitle = "Adicione outra versão local (formato abrev/chapters)",
              onClick = { importBibleLauncher.launch(arrayOf("application/json", "*/*")) },
              modifier = Modifier.testTag("import_bible_json_button"),
            )
            ToolRow(
              icon = Icons.Outlined.FileDownload,
              title = "Exportar backup pessoal",
              subtitle = "Salve favoritos, destaques, anotações e planos",
              onClick = { exportBackupLauncher.launch("biblia_aviva_backup.json") },
              modifier = Modifier.testTag("export_backup_button"),
            )
            ToolRow(
              icon = Icons.Outlined.Restore,
              title = "Restaurar backup pessoal",
              subtitle = "Recupere anotações e marcações de um arquivo JSON",
              onClick = { restoreBackupLauncher.launch(arrayOf("application/json", "*/*")) },
              modifier = Modifier.testTag("restore_backup_button"),
            )
            ToolRow(
              icon = Icons.Outlined.History,
              title = "Limpar histórico de leitura",
              subtitle = "Remove apenas a lista de capítulos recentes",
              onClick = onClearHistory,
            )
          }
        }
      }
    }

    // --- Appearance & Reading Preferences ---
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            Icons.Outlined.Palette,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        EditorialCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text("Tema visual", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Tipografia da Bíblia", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                  modifier = Modifier.weight(1f),
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text("Tamanho da letra", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("${settings.fontSizeSp.roundToInt()} pt", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
              value = settings.fontSizeSp,
              onValueChange = onFontSizeChange,
              valueRange = 14f..28f,
              steps = 13,
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Espaçamento", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ReadingSpacing.entries.forEach { sp ->
                FilterChip(
                  selected = settings.readingSpacing == sp,
                  onClick = { onSpacingChange(sp) },
                  label = { Text(sp.label) },
                  modifier = Modifier.weight(1f),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Texto corrido (parágrafos)", style = MaterialTheme.typography.titleSmall)
                Text("Agrupa versículos em blocos contínuos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(checked = settings.paragraphMode, onCheckedChange = onParagraphModeChange)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Manter tela ligada", style = MaterialTheme.typography.titleSmall)
                Text("Evita apagar a tela durante a leitura", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = settings.keepScreenOn,
                onCheckedChange = {
                  soundManager.play(UiSound.TOGGLE)
                  onKeepScreenOnChange(it)
                },
              )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Sons de menu (click)", style = MaterialTheme.typography.titleSmall)
                Text("Efeitos sutis ao tocar nos botões e abas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = settings.soundEnabled,
                onCheckedChange = { enabled ->
                  onSoundEnabledChange(enabled)
                  if (enabled) {
                    soundManager.enabled = true
                    soundManager.play(UiSound.CONFIRM)
                  }
                },
                modifier = Modifier.testTag("settings_sound_switch"),
              )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Resposta tátil", style = MaterialTheme.typography.titleSmall)
                Text("Vibração leve ao navegar pelos menus", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Switch(
                checked = settings.hapticsEnabled,
                onCheckedChange = {
                  soundManager.play(UiSound.TOGGLE)
                  onHapticsEnabledChange(it)
                },
                modifier = Modifier.testTag("settings_haptics_switch"),
              )
            }
          }
        }
      }
    }
  }
  }

  // --- Custom JSON Bible Import Dialog ---
  pendingImportUri?.let { uri ->
    AlertDialog(
      onDismissRequest = { pendingImportUri = null },
      title = { Text("Importar versão JSON") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Defina os dados desta tradução pessoal para aparecer na sua biblioteca.",
            style = MaterialTheme.typography.bodySmall,
          )
          OutlinedTextField(
            value = importCode,
            onValueChange = { importCode = it.take(8) },
            label = { Text("Sigla (ex: NTLH, ARC)") },
            singleLine = true,
          )
          OutlinedTextField(
            value = importName,
            onValueChange = { importName = it },
            label = { Text("Nome completo") },
            singleLine = true,
          )
          OutlinedTextField(
            value = importLang,
            onValueChange = { importLang = it },
            label = { Text("Idioma") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val stream = context.contentResolver.openInputStream(uri)
            if (stream != null) {
              onImportCustomJson(importCode, importName, importLang, stream)
            } else {
              onNotify("Não foi possível abrir o arquivo selecionado.")
            }
            pendingImportUri = null
          },
        ) {
          Text("Importar")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingImportUri = null }) {
          Text("Cancelar")
        }
      },
    )
  }

  // --- Confirm Cache Delete Dialog ---
  confirmDeleteVersion?.let { (vid, code, isCustom) ->
    AlertDialog(
      onDismissRequest = { confirmDeleteVersion = null },
      title = { Text("Remover dados de $code?") },
      text = {
        Text(
          text = if (isCustom) {
            "Esta versão importada será removida do aparelho. Suas anotações, destaques e favoritos permanecerão intactos."
          } else {
            "Os capítulos baixados serão removidos para liberar espaço. Você poderá baixar novamente quando quiser. Suas anotações permanecerão seguras."
          }
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRemoveVersionCache(vid, isCustom)
            confirmDeleteVersion = null
          }
        ) {
          Text("Remover")
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmDeleteVersion = null }) {
          Text("Cancelar")
        }
      },
    )
  }
}

@Composable
private fun VersionCard(
  code: String,
  name: String,
  language: String,
  description: String,
  isActive: Boolean,
  isComplete: Boolean,
  cachedChapters: Int,
  verseCount: Int,
  canDownloadFull: Boolean,
  isDownloading: Boolean,
  canDeleteCache: Boolean,
  onUseClick: () -> Unit,
  onDownloadClick: () -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val statusText = when {
    isComplete -> "Completa offline · $verseCount vers."
    cachedChapters > 0 -> "$cachedChapters capítulos salvos offline"
    else -> "Online sob demanda"
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    color = if (isActive) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    } else {
      MaterialTheme.colorScheme.surfaceContainerLow
    },
    border = BorderStroke(
      width = if (isActive) 1.5.dp else 1.dp,
      color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        VersionBadge(code = code, highlighted = isActive)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "$language · $statusText",
            style = MaterialTheme.typography.labelSmall,
            color = if (isComplete) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (canDeleteCache) {
          IconButton(onClick = onDeleteClick) {
            Icon(
              Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.cd_delete),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 18.sp,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isActive) {
          OutlinedButton(onClick = onUseClick, enabled = false) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ativa")
          }
        } else {
          Button(
            onClick = onUseClick,
            modifier = Modifier.testTag("use_version_$code"),
          ) {
            Text("Usar agora")
          }
        }

        if (canDownloadFull && !isComplete) {
          OutlinedButton(
            onClick = onDownloadClick,
            enabled = !isDownloading,
            modifier = Modifier.testTag("download_version_$code"),
          ) {
            Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isDownloading) "Baixando..." else "Baixar completa")
          }
        }
      }
    }
  }
}

@Composable
private fun ToolRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .gameClickable(sound = UiSound.CLICK, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
