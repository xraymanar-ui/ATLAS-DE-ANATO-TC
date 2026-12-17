package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CtAtlasRepository
import com.example.data.UserPrefsRepository
import com.example.export.SheetExporter
import com.example.model.AnatomicalPin
import com.example.model.CtPlane
import com.example.model.CtRegionStudy
import com.example.model.CtSlice
import com.example.model.ExportedSheetRecord
import com.example.model.QuizQuestion
import com.example.model.SheetConfig
import com.example.model.SheetLayoutMode
import com.example.model.SheetThemeStyle
import com.example.model.WindowPreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AtlasUiState(
    val studies: List<CtRegionStudy> = CtAtlasRepository.studies,
    val selectedStudyId: String = CtAtlasRepository.studies.first().id,
    val selectedPlane: CtPlane = CtPlane.AXIAL,
    val isTripleMprMode: Boolean = false,
    val selectedPinId: String? = CtAtlasRepository.studies.first().slices[CtPlane.AXIAL]?.pins?.firstOrNull()?.id,
    val windowPreset: WindowPreset = WindowPreset.CEREBRO,
    val manualContrast: Float = WindowPreset.CEREBRO.contrast,
    val manualBrightness: Float = WindowPreset.CEREBRO.brightnessOffset,
    val inverted: Boolean = false,
    val showPins: Boolean = true,
    val showCompass: Boolean = true,
    val showBookmarksOnly: Boolean = false
) {
    val activeStudy: CtRegionStudy
        get() = studies.firstOrNull { it.id == selectedStudyId } ?: studies.first()

    val activeSlice: CtSlice
        get() = activeStudy.slices[selectedPlane] ?: activeStudy.slices.values.first()

    val activePin: AnatomicalPin?
        get() = activeSlice.pins.firstOrNull { it.id == selectedPinId } ?: activeSlice.pins.firstOrNull()
}

data class StudioUiState(
    val sourceStudyId: String = CtAtlasRepository.studies.first().id,
    val isCustomImageMode: Boolean = false,
    val customSlice: CtSlice? = null,
    val pendingTapCoord: Pair<Float, Float>? = null,
    val config: SheetConfig = SheetConfig(
        title = "Cráneo y Encéfalo · TC Multiplanar",
        subtitle = "Neuroanatomía en cortes Axial, Coronal y Sagital",
        authorLine = "Cátedra de Diagnóstico por Imágenes"
    ),
    val previewBitmap: Bitmap? = null,
    val isRenderingPreview: Boolean = false,
    val isExporting: Boolean = false,
    val exportedSheets: List<ExportedSheetRecord> = emptyList(),
    val statusMessage: String? = null
)

data class QuizUiState(
    val regionFilterId: String? = null,
    val questions: List<QuizQuestion> = CtAtlasRepository.generateQuizQuestions(count = 8),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val score: Int = 0,
    val currentStreak: Int = 0,
    val isFinished: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPrefsRepository(application)

    val bookmarkedPins: StateFlow<Set<String>> = prefsRepo.bookmarkedPins
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val bestQuizStreak: StateFlow<Int> = prefsRepo.bestQuizStreak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _atlasState = MutableStateFlow(AtlasUiState())
    val atlasState: StateFlow<AtlasUiState> = _atlasState.asStateFlow()

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private var previewJob: Job? = null

    init {
        viewModelScope.launch {
            val savedAuthor = prefsRepo.authorLine.first()
            val savedTheme = prefsRepo.preferredSheetTheme.first()
            val files = SheetExporter.listExportedSheets(getApplication())
            _studioState.update { state ->
                state.copy(
                    config = state.config.copy(
                        authorLine = savedAuthor,
                        themeStyle = savedTheme
                    ),
                    exportedSheets = files
                )
            }
            schedulePreviewRender()
        }
    }

    // --- ATLAS ACTIONS ---

    fun selectStudy(studyId: String) {
        val study = CtAtlasRepository.studies.firstOrNull { it.id == studyId } ?: return
        val currentPlane = _atlasState.value.selectedPlane
        val slice = study.slices[currentPlane] ?: study.slices.values.first()
        _atlasState.update {
            it.copy(
                selectedStudyId = studyId,
                selectedPinId = slice.pins.firstOrNull()?.id,
                windowPreset = slice.recommendedWindow,
                manualContrast = slice.recommendedWindow.contrast,
                manualBrightness = slice.recommendedWindow.brightnessOffset,
                inverted = slice.recommendedWindow.inverted
            )
        }
    }

    fun selectPlane(plane: CtPlane) {
        val slice = _atlasState.value.activeStudy.slices[plane] ?: return
        _atlasState.update {
            it.copy(
                selectedPlane = plane,
                isTripleMprMode = false,
                selectedPinId = slice.pins.firstOrNull()?.id,
                windowPreset = slice.recommendedWindow,
                manualContrast = slice.recommendedWindow.contrast,
                manualBrightness = slice.recommendedWindow.brightnessOffset,
                inverted = slice.recommendedWindow.inverted
            )
        }
    }

    fun toggleTripleMpr(enabled: Boolean) {
        _atlasState.update { it.copy(isTripleMprMode = enabled) }
    }

    fun selectPin(pin: AnatomicalPin) {
        _atlasState.update { it.copy(selectedPinId = pin.id) }
    }

    fun selectPinFromAnyPlane(plane: CtPlane, pin: AnatomicalPin) {
        _atlasState.update {
            it.copy(
                selectedPlane = plane,
                selectedPinId = pin.id
            )
        }
    }

    fun applyWindowPreset(preset: WindowPreset) {
        _atlasState.update {
            it.copy(
                windowPreset = preset,
                manualContrast = preset.contrast,
                manualBrightness = preset.brightnessOffset,
                inverted = preset.inverted
            )
        }
    }

    fun updateManualWindow(contrast: Float, brightness: Float) {
        _atlasState.update {
            it.copy(
                manualContrast = contrast,
                manualBrightness = brightness
            )
        }
    }

    fun toggleShowPins() {
        _atlasState.update { it.copy(showPins = !it.showPins) }
    }

    fun toggleShowCompass() {
        _atlasState.update { it.copy(showCompass = !it.showCompass) }
    }

    fun toggleShowBookmarksOnly() {
        _atlasState.update { it.copy(showBookmarksOnly = !it.showBookmarksOnly) }
    }

    fun toggleBookmarkPin(pinId: String) {
        viewModelScope.launch {
            prefsRepo.toggleBookmarkPin(pinId)
        }
    }

    fun sendActiveStudyToStudio(singlePlaneOnly: Boolean) {
        val atlas = _atlasState.value
        val study = atlas.activeStudy
        _studioState.update { state ->
            state.copy(
                sourceStudyId = study.id,
                isCustomImageMode = false,
                config = state.config.copy(
                    title = if (singlePlaneOnly) {
                        "${study.title} · Corte ${atlas.selectedPlane.displayName}"
                    } else {
                        "${study.title} · Atlas Multiplanar TC"
                    },
                    subtitle = if (singlePlaneOnly) {
                        atlas.activeSlice.sliceLevelLabel
                    } else {
                        study.subtitle
                    },
                    layoutMode = if (singlePlaneOnly) SheetLayoutMode.SINGLE_PLANE else SheetLayoutMode.TRIPLE_MPR,
                    singlePlane = atlas.selectedPlane
                )
            )
        }
        schedulePreviewRender()
    }

    // --- STUDIO / PDF GENERATOR ACTIONS ---

    fun selectStudioStudy(studyId: String) {
        val study = CtAtlasRepository.studies.firstOrNull { it.id == studyId } ?: return
        _studioState.update { state ->
            state.copy(
                sourceStudyId = studyId,
                isCustomImageMode = false,
                config = state.config.copy(
                    title = "${study.title} · Atlas Multiplanar TC",
                    subtitle = study.subtitle
                )
            )
        }
        schedulePreviewRender()
    }

    fun importCustomCtImage(uri: Uri) {
        val custom = CtSlice(
            id = "custom_${System.currentTimeMillis()}",
            plane = CtPlane.AXIAL,
            drawableResId = null,
            customUriString = uri.toString(),
            sliceLevelLabel = "Imagen tomográfica personalizada del docente",
            recommendedWindow = WindowPreset.STANDARD,
            pins = emptyList()
        )
        _studioState.update { state ->
            state.copy(
                isCustomImageMode = true,
                customSlice = custom,
                pendingTapCoord = null,
                config = state.config.copy(
                    title = "Caso Clínico TC · Lámina Docente",
                    subtitle = "Corte personalizado · Tocá la imagen para marcar estructuras",
                    layoutMode = SheetLayoutMode.SINGLE_PLANE,
                    singlePlane = CtPlane.AXIAL
                )
            )
        }
        schedulePreviewRender()
    }

    fun setCustomPlane(plane: CtPlane) {
        val current = _studioState.value.customSlice ?: return
        _studioState.update { state ->
            state.copy(
                customSlice = current.copy(plane = plane),
                config = state.config.copy(singlePlane = plane)
            )
        }
        schedulePreviewRender()
    }

    fun setPendingCustomPinCoord(xFraction: Float, yFraction: Float) {
        _studioState.update { it.copy(pendingTapCoord = xFraction to yFraction) }
    }

    fun clearPendingCustomPinCoord() {
        _studioState.update { it.copy(pendingTapCoord = null) }
    }

    fun addCustomPin(name: String, hounsfield: String, description: String, pearl: String) {
        val coord = _studioState.value.pendingTapCoord ?: return
        val current = _studioState.value.customSlice ?: return
        val nextNum = current.pins.size + 1
        val colors = listOf(0xFF22D3EE, 0xFFF59E0B, 0xFF10B981, 0xFFF43F5E, 0xFFA78BFA, 0xFF38BDF8)
        val newPin = AnatomicalPin(
            id = "cp_${System.currentTimeMillis()}",
            number = nextNum,
            xFraction = coord.first,
            yFraction = coord.second,
            name = name.trim(),
            hounsfieldRange = hounsfield.ifBlank { "Estándar" },
            description = description.ifBlank { "Estructura anatómica señalada en corte ${current.plane.displayName.lowercase()}." },
            teachingPearl = pearl.trim(),
            pinColorHex = colors[(nextNum - 1) % colors.size]
        )
        _studioState.update { state ->
            state.copy(
                customSlice = current.copy(pins = current.pins + newPin),
                pendingTapCoord = null
            )
        }
        schedulePreviewRender()
    }

    fun removeLastCustomPin() {
        val current = _studioState.value.customSlice ?: return
        if (current.pins.isEmpty()) return
        _studioState.update { state ->
            state.copy(customSlice = current.copy(pins = current.pins.dropLast(1)))
        }
        schedulePreviewRender()
    }

    fun updateSheetConfig(transform: (SheetConfig) -> SheetConfig) {
        val updated = transform(_studioState.value.config)
        _studioState.update { it.copy(config = updated) }
        viewModelScope.launch {
            prefsRepo.setAuthorLine(updated.authorLine)
            prefsRepo.setPreferredSheetTheme(updated.themeStyle)
        }
        schedulePreviewRender()
    }

    private fun activeStudioSlices(): Map<CtPlane, CtSlice> {
        val state = _studioState.value
        return if (state.isCustomImageMode && state.customSlice != null) {
            mapOf(state.customSlice.plane to state.customSlice)
        } else {
            val study = CtAtlasRepository.studies.firstOrNull { it.id == state.sourceStudyId }
                ?: CtAtlasRepository.studies.first()
            study.slices
        }
    }

    private fun schedulePreviewRender() {
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            delay(180)
            _studioState.update { it.copy(isRenderingPreview = true) }
            val slices = activeStudioSlices()
            val config = _studioState.value.config
            val bmp = SheetExporter.renderPreviewBitmap(getApplication(), slices, config)
            _studioState.update { it.copy(previewBitmap = bmp, isRenderingPreview = false) }
        }
    }

    fun exportPdf(onReady: (ExportedSheetRecord) -> Unit) {
        viewModelScope.launch {
            _studioState.update { it.copy(isExporting = true, statusMessage = null) }
            val slices = activeStudioSlices()
            val config = _studioState.value.config
            val record = SheetExporter.exportPdf(getApplication(), slices, config)
            val updatedList = SheetExporter.listExportedSheets(getApplication())
            _studioState.update {
                it.copy(
                    isExporting = false,
                    exportedSheets = updatedList,
                    statusMessage = "PDF guardado en Descargas/ElProfeTC"
                )
            }
            onReady(record)
        }
    }

    fun exportPngSlide(onReady: (ExportedSheetRecord) -> Unit) {
        viewModelScope.launch {
            _studioState.update { it.copy(isExporting = true, statusMessage = null) }
            val slices = activeStudioSlices()
            val config = _studioState.value.config
            val record = SheetExporter.exportSlidePng(getApplication(), slices, config)
            val updatedList = SheetExporter.listExportedSheets(getApplication())
            _studioState.update {
                it.copy(
                    isExporting = false,
                    exportedSheets = updatedList,
                    statusMessage = "Diapositiva PNG 16:9 guardada en Descargas/ElProfeTC"
                )
            }
            onReady(record)
        }
    }

    fun deleteExportedSheet(record: ExportedSheetRecord) {
        SheetExporter.deleteExportedSheet(record.filePath)
        _studioState.update {
            it.copy(exportedSheets = SheetExporter.listExportedSheets(getApplication()))
        }
    }

    fun clearStudioStatusMessage() {
        _studioState.update { it.copy(statusMessage = null) }
    }

    // --- QUIZ ACTIONS ---

    fun startQuiz(regionFilterId: String? = _quizState.value.regionFilterId) {
        _quizState.value = QuizUiState(
            regionFilterId = regionFilterId,
            questions = CtAtlasRepository.generateQuizQuestions(regionFilterId, count = 8)
        )
    }

    fun submitQuizOption(option: String) {
        val state = _quizState.value
        if (state.selectedOption != null) return
        val question = state.currentQuestion ?: return
        val isCorrect = option == question.correctOption
        val newStreak = if (isCorrect) state.currentStreak + 1 else 0
        val newScore = if (isCorrect) state.score + 1 else state.score

        _quizState.update {
            it.copy(
                selectedOption = option,
                score = newScore,
                currentStreak = newStreak
            )
        }
        if (newStreak > 0) {
            viewModelScope.launch {
                prefsRepo.updateBestStreak(newStreak)
            }
        }
    }

    fun nextQuizQuestion() {
        _quizState.update { state ->
            val nextIdx = state.currentIndex + 1
            if (nextIdx >= state.questions.size) {
                state.copy(isFinished = true)
            } else {
                state.copy(currentIndex = nextIdx, selectedOption = null)
            }
        }
    }
}
