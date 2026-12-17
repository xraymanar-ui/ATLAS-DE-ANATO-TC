package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.CtAtlasRepository
import com.example.model.CtPlane
import com.example.model.ExportedSheetRecord
import com.example.model.SheetConfig
import com.example.model.SheetLayoutMode
import com.example.model.SheetThemeStyle
import com.example.ui.StudioUiState
import com.example.ui.components.CtViewport
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioScreen(
    state: StudioUiState,
    onSelectStudy: (String) -> Unit,
    onImportCustomImage: (android.net.Uri) -> Unit,
    onSetCustomPlane: (CtPlane) -> Unit,
    onTapCustomCoordinate: (Float, Float) -> Unit,
    onCancelPendingPin: () -> Unit,
    onConfirmCustomPin: (name: String, uh: String, desc: String, pearl: String) -> Unit,
    onRemoveLastCustomPin: () -> Unit,
    onUpdateConfig: ((SheetConfig) -> SheetConfig) -> Unit,
    onExportPdf: ((ExportedSheetRecord) -> Unit) -> Unit,
    onExportPng: ((ExportedSheetRecord) -> Unit) -> Unit,
    onDeleteRecord: (ExportedSheetRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportCustomImage(uri)
        }
    }

    var lastCreatedRecord by remember { mutableStateOf<ExportedSheetRecord?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Intro
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ESTUDIO DE LÁMINAS Y DIAPOSITIVAS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Generá láminas anatómicas en PDF o diapositiva 16:9 listas para imprimir o proyectar en clase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Source Selector: Bundled 3-Plane Regions + Custom CT Photo Picker
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "1. ORIGEN DE IMÁGENES TC",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CtAtlasRepository.studies.forEach { study ->
                            FilterChip(
                                selected = !state.isCustomImageMode && state.sourceStudyId == study.id,
                                onClick = { onSelectStudy(study.id) },
                                label = { Text(study.title) },
                                modifier = Modifier.testTag("studio_source_${study.id}")
                            )
                        }
                        FilterChip(
                            selected = state.isCustomImageMode,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            label = { Text("Subir TC propia") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = "Importar imagen TC",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("studio_import_custom_image")
                        )
                    }

                    // Custom Image Interactive Pin Placement Editor
                    AnimatedVisibility(visible = state.isCustomImageMode && state.customSlice != null) {
                        state.customSlice?.let { customSlice ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Text(
                                    text = "Tocá cualquier punto de tu imagen TC para agregar un marcador anatómico numerado.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CtPlane.entries.forEach { plane ->
                                        FilterChip(
                                            selected = customSlice.plane == plane,
                                            onClick = { onSetCustomPlane(plane) },
                                            label = { Text(plane.displayName) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CtViewport(
                                        slice = customSlice,
                                        enableZoomPan = false,
                                        onTapCoordinate = onTapCustomCoordinate,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 360.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${customSlice.pins.size} marcadores añadidos",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (customSlice.pins.isNotEmpty()) {
                                            OutlinedButton(onClick = onRemoveLastCustomPin) {
                                                Icon(
                                                    imageVector = Icons.Filled.Undo,
                                                    contentDescription = "Quitar último marcador",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text("Quitar último")
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                        ) {
                                            Text("Cambiar imagen")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Configuration: Title, Layout, Theme Style, Exam Mode
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. DISEÑO Y CONTENIDO DE LA LÁMINA",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = state.config.title,
                        onValueChange = { value -> onUpdateConfig { it.copy(title = value) } },
                        label = { Text("Título de la lámina") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_title_input")
                    )

                    OutlinedTextField(
                        value = state.config.subtitle,
                        onValueChange = { value -> onUpdateConfig { it.copy(subtitle = value) } },
                        label = { Text("Subtítulo o nivel de corte") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.config.authorLine,
                        onValueChange = { value -> onUpdateConfig { it.copy(authorLine = value) } },
                        label = { Text("Cátedra / Docente") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Layout selector
                    if (!state.isCustomImageMode) {
                        Text(
                            text = "Distribución de planos",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SheetLayoutMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.config.layoutMode == mode,
                                    onClick = { onUpdateConfig { it.copy(layoutMode = mode) } },
                                    label = { Text(mode.label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("layout_${mode.name.lowercase()}")
                                )
                            }
                        }
                        AnimatedVisibility(visible = state.config.layoutMode == SheetLayoutMode.SINGLE_PLANE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CtPlane.entries.forEach { plane ->
                                    FilterChip(
                                        selected = state.config.singlePlane == plane,
                                        onClick = { onUpdateConfig { it.copy(singlePlane = plane) } },
                                        label = { Text(plane.displayName) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Theme Style selector
                    Text(
                        text = "Estilo visual de salida",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SheetThemeStyle.entries.forEach { style ->
                            FilterChip(
                                selected = state.config.themeStyle == style,
                                onClick = { onUpdateConfig { it.copy(themeStyle = style) } },
                                label = { Text(style.label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_${style.name.lowercase()}")
                            )
                        }
                    }

                    // Pedagogical switches
                    SettingSwitchRow(
                        title = "Incluir respuestas (Modo Atlas)",
                        subtitle = "Desactivalo para generar una lámina de examen con líneas en blanco",
                        checked = state.config.includeAnswers,
                        onCheckedChange = { checked ->
                            onUpdateConfig { it.copy(includeAnswers = checked) }
                        }
                    )
                    SettingSwitchRow(
                        title = "Mostrar Unidades Hounsfield (UH)",
                        subtitle = "Etiquetas de densidad tomográfica en cada referencia",
                        checked = state.config.includeHounsfield,
                        onCheckedChange = { checked ->
                            onUpdateConfig { it.copy(includeHounsfield = checked) }
                        }
                    )
                    if (state.config.layoutMode == SheetLayoutMode.SINGLE_PLANE || state.isCustomImageMode) {
                        SettingSwitchRow(
                            title = "Incluir Perlas del Profe",
                            subtitle = "Tips clínicos y criterios rápidos de interpretación",
                            checked = state.config.includePearls,
                            onCheckedChange = { checked ->
                                onUpdateConfig { it.copy(includePearls = checked) }
                            }
                        )
                    }
                }
            }
        }

        // Live Sheet Preview
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3. VISTA PREVIA EN VIVO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (state.isRenderingPreview) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    val previewBmp = state.previewBitmap
                    if (previewBmp != null) {
                        val ratio = previewBmp.width.toFloat() / previewBmp.height.toFloat()
                        Image(
                            bitmap = previewBmp.asImageBitmap(),
                            contentDescription = "Vista previa de la lámina anatómica",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(12.dp)
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    // Export CTA buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onExportPdf { record -> lastCreatedRecord = record }
                            },
                            enabled = !state.isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("export_pdf_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Exportar PDF")
                        }

                        OutlinedButton(
                            onClick = {
                                onExportPng { record -> lastCreatedRecord = record }
                            },
                            enabled = !state.isExporting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("export_png_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Slideshow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Diapositiva PNG")
                        }
                    }

                    AnimatedVisibility(visible = state.statusMessage != null && lastCreatedRecord != null) {
                        lastCreatedRecord?.let { record ->
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = state.statusMessage ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        TextButton(onClick = { shareExportedFile(context, record) }) {
                                            Text("Compartir")
                                        }
                                        TextButton(onClick = { openExportedFile(context, record) }) {
                                            Text("Abrir")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Exported History
        if (state.exportedSheets.isNotEmpty()) {
            item {
                Text(
                    text = "LÁMINAS EXPORTADAS (${state.exportedSheets.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(state.exportedSheets, key = { it.id }) { record ->
                val dateLabel = remember(record.createdAtMillis) {
                    SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(record.createdAtMillis))
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = if (record.formatLabel == "PDF") Icons.Filled.PictureAsPdf else Icons.Filled.Image,
                                contentDescription = record.formatLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.fileName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1
                            )
                            Text(
                                text = "${record.formatLabel} · $dateLabel · ${record.sizeBytes / 1024} KB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { openExportedFile(context, record) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Abrir archivo"
                            )
                        }
                        IconButton(onClick = { shareExportedFile(context, record) }) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Compartir lámina"
                            )
                        }
                        IconButton(onClick = { onDeleteRecord(record) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Eliminar lámina"
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Dialog to label a tapped coordinate on custom imported CT image
    state.pendingTapCoord?.let {
        AddCustomPinDialog(
            nextNumber = (state.customSlice?.pins?.size ?: 0) + 1,
            onDismiss = onCancelPendingPin,
            onConfirm = onConfirmCustomPin
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AddCustomPinDialog(
    nextNumber: Int,
    onDismiss: () -> Unit,
    onConfirm: (name: String, uh: String, desc: String, pearl: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var uh by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var pearl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo marcador #$nextNumber") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Estructura anatómica *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uh,
                    onValueChange = { uh = it },
                    label = { Text("Densidad UH (ej. +40 a +60 UH)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descripción breve") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pearl,
                    onValueChange = { pearl = it },
                    label = { Text("Perla docente (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, uh, desc, pearl) },
                enabled = name.isNotBlank()
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private fun shareExportedFile(context: Context, record: ExportedSheetRecord) {
    val file = File(record.filePath)
    if (!file.exists()) return
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = record.mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, record.title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir lámina para clase"))
}

private fun openExportedFile(context: Context, record: ExportedSheetRecord) {
    val file = File(record.filePath)
    if (!file.exists()) return
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, record.mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        shareExportedFile(context, record)
    }
}
