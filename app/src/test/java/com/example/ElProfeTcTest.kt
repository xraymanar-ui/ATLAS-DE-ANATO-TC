package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CtAtlasRepository
import com.example.export.SheetExporter
import com.example.model.CtPlane
import com.example.model.SheetConfig
import com.example.model.SheetLayoutMode
import com.example.model.SheetThemeStyle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ElProfeTcTest {

    @Test
    fun `all studies contain complete axial coronal and sagittal slices with valid pins`() {
        assertEquals(3, CtAtlasRepository.studies.size)
        CtAtlasRepository.studies.forEach { study ->
            CtPlane.entries.forEach { plane ->
                val slice = study.slices[plane]
                assertTrue("Missing $plane in ${study.id}", slice != null)
                assertTrue("Missing pins in ${study.id} $plane", slice!!.pins.isNotEmpty())
                slice.pins.forEach { pin ->
                    assertTrue(pin.xFraction in 0.0f..1.0f)
                    assertTrue(pin.yFraction in 0.0f..1.0f)
                    assertTrue(pin.name.isNotBlank())
                }
            }
        }
    }

    @Test
    fun `quiz generator produces four distinct options including correct answer`() {
        val questions = CtAtlasRepository.generateQuizQuestions(count = 8)
        assertEquals(8, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctOption in q.options)
        }
    }

    @Test
    fun `sheet exporter renders dark triple mpr preview and exports print white png slide`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val study = CtAtlasRepository.studies.first()
        val tripleConfig = SheetConfig(
            title = "Cráneo Multiplanar Test",
            subtitle = "Prueba de clase",
            authorLine = "El Profe TC",
            layoutMode = SheetLayoutMode.TRIPLE_MPR,
            themeStyle = SheetThemeStyle.DARK_SLIDE,
            includeAnswers = true
        )

        val preview = SheetExporter.renderPreviewBitmap(context, study.slices, tripleConfig)
        assertEquals(1600, preview.width)
        assertEquals(960, preview.height)

        val printConfig = tripleConfig.copy(
            layoutMode = SheetLayoutMode.SINGLE_PLANE,
            themeStyle = SheetThemeStyle.PRINT_WHITE,
            includeAnswers = false
        )
        val pngRecord = SheetExporter.exportSlidePng(context, study.slices, printConfig, alsoSaveToDownloads = false)
        val pngFile = File(pngRecord.filePath)
        assertTrue(pngFile.exists() && pngFile.length() > 1024L)
    }
}
