package com.example.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.CtPlane
import com.example.model.CtSlice
import com.example.model.ExportedSheetRecord
import com.example.model.SheetConfig
import com.example.model.SheetLayoutMode
import com.example.model.SheetThemeStyle
import com.example.ui.components.loadCtBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

object SheetExporter {

    private const val FOLDER_LAMINAS = "laminas"

    private data class SheetPalette(
        val background: Int,
        val cardBg: Int,
        val cardBorder: Int,
        val titleText: Int,
        val bodyText: Int,
        val mutedText: Int,
        val accent: Int,
        val secondaryAccent: Int,
        val pearlBg: Int
    )

    private fun paletteFor(style: SheetThemeStyle): SheetPalette {
        return when (style) {
            SheetThemeStyle.DARK_SLIDE -> SheetPalette(
                background = Color.parseColor("#070B12"),
                cardBg = Color.parseColor("#111927"),
                cardBorder = Color.parseColor("#24324A"),
                titleText = Color.parseColor("#F8FAFC"),
                bodyText = Color.parseColor("#CBD5E1"),
                mutedText = Color.parseColor("#94A3B8"),
                accent = Color.parseColor("#22D3EE"),
                secondaryAccent = Color.parseColor("#F59E0B"),
                pearlBg = Color.parseColor("#0B2A36")
            )
            SheetThemeStyle.PRINT_WHITE -> SheetPalette(
                background = Color.parseColor("#FFFFFF"),
                cardBg = Color.parseColor("#F8FAFC"),
                cardBorder = Color.parseColor("#CBD5E1"),
                titleText = Color.parseColor("#0F172A"),
                bodyText = Color.parseColor("#334155"),
                mutedText = Color.parseColor("#64748B"),
                accent = Color.parseColor("#0E7490"),
                secondaryAccent = Color.parseColor("#D97706"),
                pearlBg = Color.parseColor("#ECFEFF")
            )
        }
    }

    suspend fun renderPreviewBitmap(
        context: Context,
        slices: Map<CtPlane, CtSlice>,
        config: SheetConfig
    ): Bitmap = withContext(Dispatchers.Default) {
        val isTriple = config.layoutMode == SheetLayoutMode.TRIPLE_MPR && slices.size > 1
        val width = if (isTriple) 1600 else 1240
        val height = if (isTriple) 960 else 1680

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val loadedBitmaps = loadSliceBitmaps(context, slices, maxDim = 900)
        drawSheetCanvas(canvas, width, height, slices, loadedBitmaps, config)
        bitmap
    }

    suspend fun exportPdf(
        context: Context,
        slices: Map<CtPlane, CtSlice>,
        config: SheetConfig,
        alsoSaveToDownloads: Boolean = true
    ): ExportedSheetRecord = withContext(Dispatchers.IO) {
        val isTriple = config.layoutMode == SheetLayoutMode.TRIPLE_MPR && slices.size > 1
        val pageWidth = if (isTriple) 1600 else 1240
        val pageHeight = if (isTriple) 960 else 1680

        val loadedBitmaps = loadSliceBitmaps(context, slices, maxDim = 1024)
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        drawSheetCanvas(page.canvas, pageWidth, pageHeight, slices, loadedBitmaps, config)
        pdfDocument.finishPage(page)

        val dir = File(context.filesDir, FOLDER_LAMINAS).apply { mkdirs() }
        val safeName = sanitizeFilename(config.title)
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "${safeName}_${timestamp}.pdf"
        val outFile = File(dir, fileName)

        FileOutputStream(outFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()

        if (alsoSaveToDownloads) {
            saveCopyToDownloads(context, outFile, fileName, "application/pdf")
        }

        ExportedSheetRecord(
            id = fileName,
            fileName = fileName,
            filePath = outFile.absolutePath,
            mimeType = "application/pdf",
            formatLabel = "PDF",
            title = config.title,
            createdAtMillis = System.currentTimeMillis(),
            sizeBytes = outFile.length()
        )
    }

    suspend fun exportSlidePng(
        context: Context,
        slices: Map<CtPlane, CtSlice>,
        config: SheetConfig,
        alsoSaveToDownloads: Boolean = true
    ): ExportedSheetRecord = withContext(Dispatchers.IO) {
        val width = 1920
        val height = 1080
        val loadedBitmaps = loadSliceBitmaps(context, slices, maxDim = 1024)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val slideConfig = if (config.layoutMode == SheetLayoutMode.SINGLE_PLANE) {
            config
        } else {
            config
        }
        drawSheetCanvas(canvas, width, height, slices, loadedBitmaps, slideConfig, forceWideSlide = true)

        val dir = File(context.filesDir, FOLDER_LAMINAS).apply { mkdirs() }
        val safeName = sanitizeFilename(config.title)
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "${safeName}_slide_${timestamp}.png"
        val outFile = File(dir, fileName)

        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        bitmap.recycle()

        if (alsoSaveToDownloads) {
            saveCopyToDownloads(context, outFile, fileName, "image/png")
        }

        ExportedSheetRecord(
            id = fileName,
            fileName = fileName,
            filePath = outFile.absolutePath,
            mimeType = "image/png",
            formatLabel = "PNG 16:9",
            title = config.title,
            createdAtMillis = System.currentTimeMillis(),
            sizeBytes = outFile.length()
        )
    }

    fun listExportedSheets(context: Context): List<ExportedSheetRecord> {
        val dir = File(context.filesDir, FOLDER_LAMINAS)
        if (!dir.exists()) return emptyList()
        return dir.listFiles()
            ?.filter { it.isFile && (it.extension.equals("pdf", true) || it.extension.equals("png", true)) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                val isPdf = file.extension.equals("pdf", true)
                ExportedSheetRecord(
                    id = file.name,
                    fileName = file.name,
                    filePath = file.absolutePath,
                    mimeType = if (isPdf) "application/pdf" else "image/png",
                    formatLabel = if (isPdf) "PDF" else "PNG 16:9",
                    title = file.nameWithoutExtension.replace("_", " "),
                    createdAtMillis = file.lastModified(),
                    sizeBytes = file.length()
                )
            } ?: emptyList()
    }

    fun deleteExportedSheet(filePath: String): Boolean {
        return try {
            File(filePath).delete()
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun loadSliceBitmaps(
        context: Context,
        slices: Map<CtPlane, CtSlice>,
        maxDim: Int
    ): Map<CtPlane, Bitmap> {
        val result = mutableMapOf<CtPlane, Bitmap>()
        slices.forEach { (plane, slice) ->
            loadCtBitmap(context, slice.drawableResId, slice.customUriString, maxDim)?.let { bmp ->
                result[plane] = bmp
            }
        }
        return result
    }

    private fun drawSheetCanvas(
        canvas: Canvas,
        width: Int,
        height: Int,
        slices: Map<CtPlane, CtSlice>,
        bitmaps: Map<CtPlane, Bitmap>,
        config: SheetConfig,
        forceWideSlide: Boolean = false
    ) {
        val palette = paletteFor(config.themeStyle)
        canvas.drawColor(palette.background)

        val margin = 48f
        val headerHeight = 118f
        val footerHeight = 52f

        drawHeader(canvas, width, margin, headerHeight, config, palette)

        val contentTop = margin + headerHeight + 16f
        val contentBottom = height - margin - footerHeight - 14f
        val contentRect = RectF(margin, contentTop, width - margin, contentBottom)

        val effectiveTriple = config.layoutMode == SheetLayoutMode.TRIPLE_MPR && slices.size > 1
        if (effectiveTriple) {
            drawTripleMprLayout(canvas, contentRect, slices, bitmaps, config, palette)
        } else {
            val targetSlice = slices[config.singlePlane] ?: slices.values.firstOrNull()
            if (targetSlice != null) {
                val bmp = bitmaps[targetSlice.plane]
                if (forceWideSlide || width > height) {
                    drawSinglePlaneWideLayout(canvas, contentRect, targetSlice, bmp, config, palette)
                } else {
                    drawSinglePlanePortraitLayout(canvas, contentRect, targetSlice, bmp, config, palette)
                }
            }
        }

        drawFooter(canvas, width, height, margin, footerHeight, config, palette)
    }

    private fun drawHeader(
        canvas: Canvas,
        width: Int,
        margin: Float,
        headerHeight: Float,
        config: SheetConfig,
        palette: SheetPalette
    ) {
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.accent }
        canvas.drawRoundRect(
            RectF(margin, margin, margin + 8f, margin + headerHeight - 16f),
            4f,
            4f,
            accentPaint
        )

        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val modeTag = if (config.includeAnswers) "ATLAS ANATÓMICO TC · LÁMINA DOCENTE" else "EVALUACIÓN PRÁCTICA TC · SIN RESPUESTAS"
        canvas.drawText(modeTag, margin + 24f, margin + 24f, tagPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.titleText
            textSize = 38f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(config.title.ifBlank { "Lámina Anatómica TC" }, margin + 24f, margin + 68f, titlePaint)

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.mutedText
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val subLine = buildString {
            if (config.subtitle.isNotBlank()) append(config.subtitle)
            if (config.authorLine.isNotBlank()) {
                if (isNotEmpty()) append("  ·  ")
                append(config.authorLine)
            }
        }
        canvas.drawText(subLine, margin + 24f, margin + 100f, subPaint)

        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val rightPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.mutedText
            textSize = 18f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("EL PROFE TC PRO · $dateStr", width - margin, margin + 28f, rightPaint)

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardBorder
            strokeWidth = 2f
        }
        canvas.drawLine(margin, margin + headerHeight, width - margin, margin + headerHeight, dividerPaint)
    }

    private fun drawTripleMprLayout(
        canvas: Canvas,
        area: RectF,
        slices: Map<CtPlane, CtSlice>,
        bitmaps: Map<CtPlane, Bitmap>,
        config: SheetConfig,
        palette: SheetPalette
    ) {
        val planes = listOf(CtPlane.AXIAL, CtPlane.CORONAL, CtPlane.SAGITAL)
        val gap = 24f
        val colWidth = (area.width() - gap * 2f) / 3f

        planes.forEachIndexed { idx, plane ->
            val colLeft = area.left + idx * (colWidth + gap)
            val colRect = RectF(colLeft, area.top, colLeft + colWidth, area.bottom)
            val slice = slices[plane] ?: return@forEachIndexed
            val bmp = bitmaps[plane]

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.cardBg }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.cardBorder
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            canvas.drawRoundRect(colRect, 18f, 18f, cardPaint)
            canvas.drawRoundRect(colRect, 18f, 18f, borderPaint)

            val pad = 16f
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent
                textSize = 20f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            canvas.drawText("PLANO ${plane.shortBadge}", colRect.left + pad, colRect.top + 32f, badgePaint)

            val imgSize = min(colWidth - pad * 2f, area.height() * 0.50f)
            val imgLeft = colRect.left + (colWidth - imgSize) / 2f
            val imgTop = colRect.top + 44f
            val imgRect = RectF(imgLeft, imgTop, imgLeft + imgSize, imgTop + imgSize)

            drawCtPanel(canvas, imgRect, slice, bmp)

            val legendTop = imgRect.bottom + 14f
            val itemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.titleText
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val uhPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.mutedText
                textSize = 15f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }

            var y = legendTop
            val maxItems = slice.pins.size
            val availableH = colRect.bottom - legendTop - 12f
            val rowStep = (availableH / maxItems.coerceAtLeast(1)).coerceIn(28f, 44f)

            slice.pins.forEach { pin ->
                if (y + rowStep > colRect.bottom - 6f) return@forEach
                val badgeCx = colRect.left + pad + 13f
                val badgeCy = y + 14f
                val pinCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pin.pinColorHex.toInt() }
                canvas.drawCircle(badgeCx, badgeCy, 12f, pinCirclePaint)

                val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#070B12")
                    textSize = 14f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(pin.number.toString(), badgeCx, badgeCy + 5f, numPaint)

                val textLeft = badgeCx + 20f
                val labelText = if (config.includeAnswers) {
                    pin.name
                } else {
                    "___________________________"
                }
                val maxChars = 34
                val clipped = if (labelText.length > maxChars) labelText.take(maxChars - 1) + "…" else labelText
                canvas.drawText(clipped, textLeft, y + 18f, itemPaint)

                if (config.includeAnswers && config.includeHounsfield) {
                    canvas.drawText(pin.hounsfieldRange, textLeft, y + 35f, uhPaint)
                }
                y += rowStep
            }
        }
    }

    private fun drawSinglePlaneWideLayout(
        canvas: Canvas,
        area: RectF,
        slice: CtSlice,
        bmp: Bitmap?,
        config: SheetConfig,
        palette: SheetPalette
    ) {
        val imgSize = min(area.height() - 56f, area.width() * 0.44f)
        val imgRect = RectF(area.left, area.top + 38f, area.left + imgSize, area.top + 38f + imgSize)

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("PLANO ${slice.plane.shortBadge} · ${slice.sliceLevelLabel}", area.left, area.top + 24f, badgePaint)
        drawCtPanel(canvas, imgRect, slice, bmp)

        val legendRect = RectF(imgRect.right + 28f, area.top + 38f, area.right, area.bottom)
        drawDetailedLegend(canvas, legendRect, slice, config, palette)
    }

    private fun drawSinglePlanePortraitLayout(
        canvas: Canvas,
        area: RectF,
        slice: CtSlice,
        bmp: Bitmap?,
        config: SheetConfig,
        palette: SheetPalette
    ) {
        val imgSize = min(area.width() * 0.66f, area.height() * 0.46f)
        val imgLeft = area.centerX() - imgSize / 2f
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("PLANO ${slice.plane.shortBadge} · ${slice.sliceLevelLabel}", area.left, area.top + 24f, badgePaint)

        val imgRect = RectF(imgLeft, area.top + 40f, imgLeft + imgSize, area.top + 40f + imgSize)
        drawCtPanel(canvas, imgRect, slice, bmp)

        val legendRect = RectF(area.left, imgRect.bottom + 24f, area.right, area.bottom)
        drawDetailedLegend(canvas, legendRect, slice, config, palette)
    }

    private fun drawDetailedLegend(
        canvas: Canvas,
        rect: RectF,
        slice: CtSlice,
        config: SheetConfig,
        palette: SheetPalette
    ) {
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.cardBg }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardBorder
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(rect, 18f, 18f, cardPaint)
        canvas.drawRoundRect(rect, 18f, 18f, borderPaint)

        val pad = 22f
        var y = rect.top + pad
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.titleText
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val uhPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = 17f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.bodyText
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val pearlPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.secondaryAccent
            textSize = 17f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }

        val textWidth = (rect.width() - pad * 2f - 44f).toInt().coerceAtLeast(100)

        slice.pins.forEach { pin ->
            if (y > rect.bottom - 56f) return@forEach

            val cx = rect.left + pad + 14f
            val cy = y + 14f
            val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pin.pinColorHex.toInt() }
            canvas.drawCircle(cx, cy, 14f, circlePaint)
            val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#070B12")
                textSize = 16f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(pin.number.toString(), cx, cy + 5f, numPaint)

            val textX = rect.left + pad + 40f
            if (!config.includeAnswers) {
                canvas.drawText("__________________________________________", textX, y + 20f, namePaint)
                y += 54f
            } else {
                canvas.drawText(pin.name, textX, y + 20f, namePaint)
                y += 28f
                if (config.includeHounsfield) {
                    canvas.drawText("Densidad: ${pin.hounsfieldRange}", textX, y + 14f, uhPaint)
                    y += 24f
                }
                val descLayout = StaticLayout.Builder.obtain(pin.description, 0, pin.description.length, bodyPaint, textWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1f)
                    .setMaxLines(2)
                    .build()
                canvas.save()
                canvas.translate(textX, y)
                descLayout.draw(canvas)
                canvas.restore()
                y += descLayout.height + 6f

                if (config.includePearls && pin.teachingPearl.isNotBlank() && y + 36f < rect.bottom) {
                    val pearlText = "Profe: ${pin.teachingPearl}"
                    val pearlLayout = StaticLayout.Builder.obtain(pearlText, 0, pearlText.length, pearlPaint, textWidth)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setMaxLines(2)
                        .build()
                    canvas.save()
                    canvas.translate(textX, y)
                    pearlLayout.draw(canvas)
                    canvas.restore()
                    y += pearlLayout.height + 10f
                } else {
                    y += 8f
                }
            }
        }
    }

    private fun drawCtPanel(
        canvas: Canvas,
        imgRect: RectF,
        slice: CtSlice,
        bmp: Bitmap?
    ) {
        val blackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        canvas.drawRoundRect(imgRect, 14f, 14f, blackPaint)

        if (bmp != null) {
            val src = Rect(0, 0, bmp.width, bmp.height)
            canvas.save()
            val clipPath = android.graphics.Path().apply {
                addRoundRect(imgRect, 14f, 14f, android.graphics.Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(bmp, src, imgRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        }

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(imgRect, 14f, 14f, borderPaint)

        val compassPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22D3EE")
            textSize = 15f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(slice.plane.topLabel, imgRect.centerX(), imgRect.top + 18f, compassPaint)
        canvas.drawText(slice.plane.bottomLabel, imgRect.centerX(), imgRect.bottom - 8f, compassPaint)
        canvas.drawText(slice.plane.leftLabel, imgRect.left + 14f, imgRect.centerY() + 5f, compassPaint)
        canvas.drawText(slice.plane.rightLabel, imgRect.right - 14f, imgRect.centerY() + 5f, compassPaint)

        slice.pins.forEach { pin ->
            val cx = imgRect.left + pin.xFraction * imgRect.width()
            val cy = imgRect.top + pin.yFraction * imgRect.height()
            val radius = (imgRect.width() * 0.036f).coerceIn(11f, 17f)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC070B12") }
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = pin.pinColorHex.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            canvas.drawCircle(cx, cy, radius, bgPaint)
            canvas.drawCircle(cx, cy, radius, ringPaint)

            val numPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = radius * 1.15f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(pin.number.toString(), cx, cy + radius * 0.4f, numPaint)
        }
    }

    private fun drawFooter(
        canvas: Canvas,
        width: Int,
        height: Int,
        margin: Float,
        footerHeight: Float,
        config: SheetConfig,
        palette: SheetPalette
    ) {
        val top = height - margin - footerHeight
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.cardBorder
            strokeWidth = 1.5f
        }
        canvas.drawLine(margin, top, width - margin, top, linePaint)

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.mutedText
            textSize = 16f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val legend = "UH: -1000 Aire  |  -80 Grasa  |  0 Agua/LCR  |  +40 Tejido  |  +1000 Hueso"
        canvas.drawText(legend, margin, top + 30f, footerPaint)

        val rightPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = 16f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val tag = if (config.includeAnswers) "MATERIAL DE ESTUDIO · TC MULTIPLANAR" else "GUÍA PRÁCTICA DE AUTOEVALUACIÓN"
        canvas.drawText(tag, width - margin, top + 30f, rightPaint)
    }

    private fun saveCopyToDownloads(
        context: Context,
        sourceFile: File,
        displayName: String,
        mimeType: String
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ElProfeTC")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
            resolver.openOutputStream(uri)?.use { os ->
                sourceFile.inputStream().use { input -> input.copyTo(os) }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (_: Exception) {
            // App-private file in filesDir/laminas/ remains available via FileProvider
        }
    }

    private fun sanitizeFilename(raw: String): String {
        val cleaned = raw.lowercase(Locale.getDefault())
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        return cleaned.ifBlank { "lamina_tc" }.take(32)
    }
}
