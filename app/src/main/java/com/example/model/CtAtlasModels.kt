package com.example.model

import androidx.annotation.DrawableRes

enum class CtPlane(
    val displayName: String,
    val shortBadge: String,
    val axisDescription: String,
    val topLabel: String,
    val bottomLabel: String,
    val leftLabel: String,
    val rightLabel: String
) {
    AXIAL(
        displayName = "Axial",
        shortBadge = "AXIAL",
        axisDescription = "Corte transversal perpendicular al eje longitudinal (visto desde los pies)",
        topLabel = "A",
        bottomLabel = "P",
        leftLabel = "D",
        rightLabel = "I"
    ),
    CORONAL(
        displayName = "Coronal",
        shortBadge = "CORONAL",
        axisDescription = "Corte frontal paralelo a la sutura coronal (separa anterior de posterior)",
        topLabel = "S",
        bottomLabel = "Inf",
        leftLabel = "D",
        rightLabel = "I"
    ),
    SAGITAL(
        displayName = "Sagital",
        shortBadge = "SAGITAL",
        axisDescription = "Corte longitudinal anteroposterior (perfil medio o paramediano)",
        topLabel = "S",
        bottomLabel = "Inf",
        leftLabel = "A",
        rightLabel = "P"
    )
}

enum class WindowPreset(
    val label: String,
    val dicomTag: String,
    val contrast: Float,
    val brightnessOffset: Float,
    val inverted: Boolean = false
) {
    STANDARD("Estándar", "W:400 L:40", 1.0f, 0f),
    CEREBRO("Cerebro", "W:80 L:40", 1.32f, -10f),
    HUESO("Hueso", "W:2000 L:500", 0.78f, 18f),
    PULMON("Pulmón", "W:1500 L:-600", 1.15f, 34f),
    MEDIASTINO("Mediastino", "W:350 L:50", 1.26f, -14f),
    INVERTIDO("Negatoscopio", "INV", 1.05f, 0f, inverted = true)
}

data class AnatomicalPin(
    val id: String,
    val number: Int,
    val xFraction: Float,
    val yFraction: Float,
    val name: String,
    val hounsfieldRange: String,
    val description: String,
    val teachingPearl: String,
    val pinColorHex: Long = 0xFF22D3EE
)

data class CtSlice(
    val id: String,
    val plane: CtPlane,
    @DrawableRes val drawableResId: Int? = null,
    val customUriString: String? = null,
    val sliceLevelLabel: String,
    val recommendedWindow: WindowPreset,
    val pins: List<AnatomicalPin>
)

data class CtRegionStudy(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val clinicalContext: String,
    val slices: Map<CtPlane, CtSlice>
)

enum class SheetThemeStyle(val label: String, val subtitle: String) {
    DARK_SLIDE("Diapositiva PACS", "Fondo oscuro ideal para proyector y presentaciones"),
    PRINT_WHITE("Apunte Imprimible", "Fondo blanco de alto contraste para PDF e impresión")
}

enum class SheetLayoutMode(val label: String, val subtitle: String) {
    TRIPLE_MPR("Lámina Triple MPR", "Axial + Coronal + Sagital juntos en formato clase"),
    SINGLE_PLANE("Lámina Monoplano", "Corte único grande con leyenda clínica detallada")
}

data class SheetConfig(
    val title: String,
    val subtitle: String,
    val authorLine: String,
    val layoutMode: SheetLayoutMode = SheetLayoutMode.TRIPLE_MPR,
    val themeStyle: SheetThemeStyle = SheetThemeStyle.DARK_SLIDE,
    val includeAnswers: Boolean = true,
    val includeHounsfield: Boolean = true,
    val includePearls: Boolean = true,
    val singlePlane: CtPlane = CtPlane.AXIAL
)

data class ExportedSheetRecord(
    val id: String,
    val fileName: String,
    val filePath: String,
    val mimeType: String,
    val formatLabel: String,
    val title: String,
    val createdAtMillis: Long,
    val sizeBytes: Long
)

data class HounsfieldEntry(
    val tissue: String,
    val rangeLabel: String,
    val representativeUh: Int,
    val appearance: String,
    val clinicalExample: String,
    val swatchColorHex: Long
)

data class QuizQuestion(
    val id: String,
    val regionTitle: String,
    val slice: CtSlice,
    val targetPin: AnatomicalPin,
    val options: List<String>,
    val correctOption: String
)
