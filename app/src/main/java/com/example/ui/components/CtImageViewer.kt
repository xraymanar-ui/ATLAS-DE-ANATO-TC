package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnatomicalPin
import com.example.model.CtSlice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

fun buildWindowColorMatrix(
    contrast: Float,
    brightnessOffset: Float,
    inverted: Boolean
): ColorMatrix {
    val c = if (inverted) -contrast else contrast
    val t = if (inverted) {
        255f - (128f * (1f - contrast) + brightnessOffset)
    } else {
        128f * (1f - contrast) + brightnessOffset
    }
    return ColorMatrix(
        floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

suspend fun loadCtBitmap(
    context: Context,
    drawableResId: Int?,
    customUriString: String?,
    maxDimension: Int = 1024
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        if (!customUriString.isNullOrBlank()) {
            val uri = Uri.parse(customUriString)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val maxSide = maxOf(info.size.width, info.size.height)
                    if (maxSide > maxDimension) {
                        val ratio = maxDimension.toFloat() / maxSide.toFloat()
                        decoder.setTargetSize(
                            (info.size.width * ratio).roundToInt().coerceAtLeast(1),
                            (info.size.height * ratio).roundToInt().coerceAtLeast(1)
                        )
                    }
                }
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } else if (drawableResId != null) {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, drawableResId, options)
            var sampleSize = 1
            while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeResource(context.resources, drawableResId, decodeOptions)
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun CtViewport(
    slice: CtSlice,
    modifier: Modifier = Modifier,
    contrast: Float = slice.recommendedWindow.contrast,
    brightnessOffset: Float = slice.recommendedWindow.brightnessOffset,
    inverted: Boolean = slice.recommendedWindow.inverted,
    selectedPinId: String? = null,
    showPins: Boolean = true,
    showOrientationCompass: Boolean = true,
    enableZoomPan: Boolean = true,
    showPlaneBadge: Boolean = true,
    hidePinNumbers: Boolean = false,
    onPinClick: ((AnatomicalPin) -> Unit)? = null,
    onTapCoordinate: ((xFraction: Float, yFraction: Float) -> Unit)? = null
) {
    val context = LocalContext.current
    var scale by remember(slice.id) { mutableFloatStateOf(1f) }
    var offset by remember(slice.id) { mutableStateOf(Offset.Zero) }

    val customBitmap by produceState<Bitmap?>(initialValue = null, slice.customUriString) {
        value = if (!slice.customUriString.isNullOrBlank()) {
            loadCtBitmap(context, null, slice.customUriString, 1024)
        } else {
            null
        }
    }

    val colorFilter = remember(contrast, brightnessOffset, inverted) {
        ColorFilter.colorMatrix(buildWindowColorMatrix(contrast, brightnessOffset, inverted))
    }

    val pulseTransition = rememberInfiniteTransition(label = "pin_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
    ) {
        val density = LocalDensity.current
        val boxWidthPx = with(density) { maxWidth.toPx() }
        val boxHeightPx = with(density) { maxHeight.toPx() }

        val gestureModifier = Modifier
            .fillMaxSize()
            .then(
                if (enableZoomPan) {
                    Modifier.pointerInput(slice.id) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 3.8f)
                            val maxPanX = ((newScale - 1f) * boxWidthPx) / 2f
                            val maxPanY = ((newScale - 1f) * boxHeightPx) / 2f
                            scale = newScale
                            offset = if (newScale <= 1.02f) {
                                Offset.Zero
                            } else {
                                Offset(
                                    x = (offset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                    y = (offset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                )
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
            .pointerInput(slice.id, onTapCoordinate, enableZoomPan) {
                detectTapGestures(
                    onDoubleTap = {
                        if (enableZoomPan) {
                            scale = 1f
                            offset = Offset.Zero
                        }
                    },
                    onTap = { tapPos ->
                        onTapCoordinate?.let { callback ->
                            val centerX = boxWidthPx / 2f
                            val centerY = boxHeightPx / 2f
                            val origX = ((tapPos.x - offset.x - centerX) / scale) + centerX
                            val origY = ((tapPos.y - offset.y - centerY) / scale) + centerY
                            val fx = (origX / boxWidthPx).coerceIn(0.04f, 0.96f)
                            val fy = (origY / boxHeightPx).coerceIn(0.04f, 0.96f)
                            callback(fx, fy)
                        }
                    }
                )
            }

        Box(modifier = gestureModifier) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            ) {
                if (slice.drawableResId != null) {
                    Image(
                        painter = painterResource(id = slice.drawableResId),
                        contentDescription = slice.sliceLevelLabel,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = colorFilter
                    )
                } else if (customBitmap != null) {
                    Image(
                        bitmap = customBitmap!!.asImageBitmap(),
                        contentDescription = slice.sliceLevelLabel,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = colorFilter
                    )
                }

                if (showPins) {
                    val hitTargetPx = with(density) { 48.dp.toPx() }
                    slice.pins.forEach { pin ->
                        val isSelected = pin.id == selectedPinId
                        val pinColor = Color(pin.pinColorHex)
                        val xPx = (pin.xFraction * boxWidthPx) - (hitTargetPx / 2f)
                        val yPx = (pin.yFraction * boxHeightPx) - (hitTargetPx / 2f)

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
                                .size(48.dp)
                                .clickable(enabled = onPinClick != null) {
                                    onPinClick?.invoke(pin)
                                }
                                .testTag("ct_pin_${pin.number}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .scale(if (isSelected) pulseScale else 1f)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) pinColor else Color(0xCC070B12)
                                    )
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.8.dp,
                                        color = if (isSelected) Color.White else pinColor,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (hidePinNumbers) "?" else pin.number.toString(),
                                    color = if (isSelected) Color(0xFF070B12) else Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (showPlaneBadge) {
                Surface(
                    color = Color(0xB8070B12),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = slice.plane.shortBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (scale > 1.05f) {
                Surface(
                    color = Color(0xCC070B12),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clickable {
                            scale = 1f
                            offset = Offset.Zero
                        }
                ) {
                    Text(
                        text = String.format("%.1fx · Doble toque", scale),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (showOrientationCompass) {
                CompassTag(slice.plane.topLabel, Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
                CompassTag(slice.plane.bottomLabel, Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))
                CompassTag(slice.plane.leftLabel, Modifier.align(Alignment.CenterStart).padding(start = 6.dp))
                CompassTag(slice.plane.rightLabel, Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))
            }
        }
    }
}

@Composable
private fun CompassTag(label: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0x99070B12),
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xCC22D3EE),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}
