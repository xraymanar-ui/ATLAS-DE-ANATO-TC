package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnatomicalPin
import com.example.model.CtPlane
import com.example.model.WindowPreset
import com.example.ui.AtlasUiState
import com.example.ui.components.CtViewport

@Composable
fun AtlasScreen(
    state: AtlasUiState,
    bookmarkedPinIds: Set<String>,
    onSelectStudy: (String) -> Unit,
    onSelectPlane: (CtPlane) -> Unit,
    onToggleTripleMpr: (Boolean) -> Unit,
    onSelectPin: (AnatomicalPin) -> Unit,
    onSelectPinFromPlane: (CtPlane, AnatomicalPin) -> Unit,
    onApplyWindowPreset: (WindowPreset) -> Unit,
    onUpdateManualWindow: (Float, Float) -> Unit,
    onTogglePins: () -> Unit,
    onToggleCompass: () -> Unit,
    onToggleBookmarksOnly: () -> Unit,
    onToggleBookmarkPin: (String) -> Unit,
    onCreateSheetClick: (singlePlaneOnly: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showWindowControls by remember { mutableStateOf(false) }

    val displayedPins = remember(state.activeSlice, state.showBookmarksOnly, bookmarkedPinIds) {
        if (state.showBookmarksOnly) {
            state.activeSlice.pins.filter { it.id in bookmarkedPinIds }
        } else {
            state.activeSlice.pins
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Region Selector Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "REGIÓN ANATÓMICA",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.studies.forEach { study ->
                        val selected = study.id == state.selectedStudyId
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectStudy(study.id) },
                            label = {
                                Text(
                                    text = study.title,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            leadingIcon = {
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = study.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("region_chip_${study.id}")
                        )
                    }
                }
                Text(
                    text = state.activeStudy.clinicalContext,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Plane Switcher & MPR 3-Plane Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CtPlane.entries.forEach { plane ->
                    val isSelected = !state.isTripleMprMode && state.selectedPlane == plane
                    ElevatedFilterChip(
                        selected = isSelected,
                        onClick = { onSelectPlane(plane) },
                        label = {
                            Text(
                                text = plane.displayName,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plane_tab_${plane.name.lowercase()}")
                    )
                }
                ElevatedFilterChip(
                    selected = state.isTripleMprMode,
                    onClick = { onToggleTripleMpr(!state.isTripleMprMode) },
                    label = { Text("3 Planos", maxLines = 1) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = "Vista triple MPR",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("plane_tab_triple_mpr")
                )
            }
        }

        // Main CT Viewport (Single Plane or Triple MPR)
        item {
            AnimatedContent(
                targetState = state.isTripleMprMode,
                label = "viewport_mode"
            ) { tripleMode ->
                if (tripleMode) {
                    TripleMprViewCard(
                        state = state,
                        onPinClick = onSelectPinFromPlane,
                        onOpenSinglePlane = onSelectPlane
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CtViewport(
                                slice = state.activeSlice,
                                contrast = state.manualContrast,
                                brightnessOffset = state.manualBrightness,
                                inverted = state.inverted,
                                selectedPinId = state.activePin?.id,
                                showPins = state.showPins,
                                showOrientationCompass = state.showCompass,
                                enableZoomPan = true,
                                onPinClick = onSelectPin,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp)
                            )
                        }

                        // Slice level & Toolbar row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.activeSlice.sliceLevelLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${state.windowPreset.label} · ${state.windowPreset.dicomTag} · Pellizcá para zoom",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onTogglePins,
                                    modifier = Modifier.testTag("toggle_pins_button")
                                ) {
                                    Icon(
                                        imageVector = if (state.showPins) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = "Mostrar u ocultar marcadores",
                                        tint = if (state.showPins) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = onToggleCompass,
                                    modifier = Modifier.testTag("toggle_compass_button")
                                ) {
                                    Icon(
                                        imageVector = if (state.showCompass) Icons.Filled.Explore else Icons.Outlined.Explore,
                                        contentDescription = "Mostrar u ocultar brújula radiológica",
                                        tint = if (state.showCompass) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { showWindowControls = !showWindowControls },
                                    modifier = Modifier.testTag("toggle_window_controls_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = "Ventana TC (Brillo y Contraste)",
                                        tint = if (showWindowControls) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Window / Level Presets & Sliders
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WindowPreset.entries.forEach { preset ->
                        val active = state.windowPreset == preset
                        FilterChip(
                            selected = active,
                            onClick = { onApplyWindowPreset(preset) },
                            label = {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("window_preset_${preset.name.lowercase()}")
                        )
                    }
                }

                AnimatedVisibility(visible = showWindowControls) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "AJUSTE FINO DE VENTANA (WL / WW)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Contraste (WW): ${String.format("%.2f", state.manualContrast)}x",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = state.manualContrast,
                                onValueChange = { onUpdateManualWindow(it, state.manualBrightness) },
                                valueRange = 0.5f..2.0f,
                                colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = "Nivel / Brillo (WL): ${state.manualBrightness.toInt()}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = state.manualBrightness,
                                onValueChange = { onUpdateManualWindow(state.manualContrast, it) },
                                valueRange = -80f..80f,
                                colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.secondary)
                            )
                        }
                    }
                }
            }
        }

        // Selected Pin Detailed Card (El Profe Explica)
        state.activePin?.let { pin ->
            item {
                val isBookmarked = pin.id in bookmarkedPinIds
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = Color(pin.pinColorHex).copy(alpha = 0.5f),
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(pin.pinColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pin.number.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF070B12),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pin.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "${state.selectedPlane.shortBadge} · ${pin.hounsfieldRange}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onToggleBookmarkPin(pin.id) },
                                modifier = Modifier.testTag("bookmark_pin_button")
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Guardar estructura para repasar",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = pin.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "PERLA DEL PROFE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = pin.teachingPearl,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Direct CTA to Generate PDF / Presentation Slide
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onCreateSheetClick(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("create_triple_sheet_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Lámina 3 Planos PDF",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { onCreateSheetClick(true) },
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("create_single_sheet_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Solo ${state.selectedPlane.displayName}")
                }
            }
        }

        // Anatomical Legend List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ESTRUCTURAS DEL CORTE (${state.selectedPlane.shortBadge})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilterChip(
                    selected = state.showBookmarksOnly,
                    onClick = onToggleBookmarksOnly,
                    label = { Text("Guardadas") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                )
            }
        }

        if (displayedPins.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "No hay estructuras guardadas en este corte todavía. Tocá el ícono de marcador en una estructura para añadirla.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(displayedPins, key = { it.id }) { pin ->
                val isSelected = pin.id == state.activePin?.id
                val pinColor = Color(pin.pinColorHex)
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) pinColor else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectPin(pin) }
                        .testTag("legend_pin_${pin.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(pinColor.copy(alpha = if (isSelected) 1f else 0.2f))
                                .border(1.5.dp, pinColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pin.number.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color(0xFF070B12) else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pin.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = pin.hounsfieldRange,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (pin.id in bookmarkedPinIds) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "Marcado",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun TripleMprViewCard(
    state: AtlasUiState,
    onPinClick: (CtPlane, AnatomicalPin) -> Unit,
    onOpenSinglePlane: (CtPlane) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 680.dp
        val planes = listOf(CtPlane.AXIAL, CtPlane.CORONAL, CtPlane.SAGITAL)

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                planes.forEach { plane ->
                    val slice = state.activeStudy.slices[plane] ?: return@forEach
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CtViewport(
                            slice = slice,
                            contrast = state.manualContrast,
                            brightnessOffset = state.manualBrightness,
                            inverted = state.inverted,
                            selectedPinId = state.activePin?.id,
                            showPins = state.showPins,
                            showOrientationCompass = state.showCompass,
                            enableZoomPan = false,
                            onPinClick = { pin -> onPinClick(plane, pin) }
                        )
                        Text(
                            text = "Abrir ${plane.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable { onOpenSinglePlane(plane) }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                planes.forEach { plane ->
                    val slice = state.activeStudy.slices[plane] ?: return@forEach
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CtViewport(
                                slice = slice,
                                contrast = state.manualContrast,
                                brightnessOffset = state.manualBrightness,
                                inverted = state.inverted,
                                selectedPinId = state.activePin?.id,
                                showPins = state.showPins,
                                showOrientationCompass = false,
                                enableZoomPan = false,
                                onPinClick = { pin -> onPinClick(plane, pin) },
                                modifier = Modifier.size(148.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "PLANO ${plane.shortBadge}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = slice.sliceLevelLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${slice.pins.size} referencias anatómicas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = { onOpenSinglePlane(plane) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Ampliar", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
