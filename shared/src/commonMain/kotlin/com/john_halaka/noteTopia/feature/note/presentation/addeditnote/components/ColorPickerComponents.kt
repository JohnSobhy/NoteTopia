package com.john_halaka.noteTopia.feature.note.presentation.addeditnote.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.composables.icons.materialicons.MaterialIcons
import com.john_halaka.noteTopia.feature.notecolor.domain.model.NoteColor
import notetopia.shared.generated.resources.Res
import notetopia.shared.generated.resources.cancel
import notetopia.shared.generated.resources.confirm
import notetopia.shared.generated.resources.delete_all_colors_permanently
import notetopia.shared.generated.resources.delete_color
import notetopia.shared.generated.resources.delete_saved_colors
import notetopia.shared.generated.resources.delete_this_color
import notetopia.shared.generated.resources.done
import notetopia.shared.generated.resources.save_color
import notetopia.shared.generated.resources.warning
import org.jetbrains.compose.resources.stringResource
import com.composables.icons.materialicons.filled.Cancel
import com.composables.icons.materialicons.filled.Delete_forever
import com.composables.icons.materialicons.filled.Save_alt
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private data class Hsva(
    val hue: Float,        // 0..360
    val saturation: Float, // 0..1
    val value: Float,      // 0..1
    val alpha: Float,      // 0..1
)

private fun Color.toHsva(): Hsva {
    val r = red; val g = green; val b = blue
    val max = max(max(r, g), b)
    val min = min(min(r, g), b)
    val delta = max - min
    val v = max
    val s = if (max <= 0f) 0f else delta / max
    val hRaw = when {
        delta == 0f -> 0f
        max == r -> ((g - b) / delta).mod(6f)
        max == g -> (b - r) / delta + 2f
        else -> (r - g) / delta + 4f
    }
    val hue = (hRaw * 60f).mod(360f)
    return Hsva(hue = hue, saturation = s, value = v, alpha = alpha)
}

private fun hsvaToColor(h: Float, s: Float, v: Float, a: Float): Color {
    val c = v * s
    val x = c * (1 - abs((h / 60f).mod(2f) - 1))
    val m = v - c
    val (r1, g1, b1) = when (h) {
        in 0f..<60f -> Triple(c, x, 0f)
        in 60f..<120f -> Triple(x, c, 0f)
        in 120f..<180f -> Triple(0f, c, x)
        in 180f..<240f -> Triple(0f, x, c)
        in 240f..<300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(red = r1 + m, green = g1 + m, blue = b1 + m, alpha = a)
}

@Composable
fun ColorPicker(
    currentColor: Color,
    onColorChange: (Color) -> Unit,
    defaultColors: List<Color>,
    savedColors: List<NoteColor>,
    onPickDefaultColor: (Color) -> Unit,
    onPickSavedColor: (Color) -> Unit,
    onSaveColor: (Color) -> Unit,
    onDeleteSavedColor: (NoteColor) -> Unit,
    onDeleteAllSavedColors: () -> Unit,
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    var hsva by remember { mutableStateOf(currentColor.toHsva()) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showDeleteColorDialog by remember { mutableStateOf(false) }
    var colorToDelete by remember { mutableStateOf<NoteColor?>(null) }

    fun emitColor(h: Float = hsva.hue, s: Float = hsva.saturation, v: Float = hsva.value, a: Float = hsva.alpha) {
        val newHsva = Hsva(h, s, v, a)
        hsva = newHsva
        onColorChange(hsvaToColor(h, s, v, a))
    }

    Box(
        modifier = Modifier
            .width(300.dp)
            .height(440.dp)
            .background(MaterialTheme.colorScheme.onSecondary, RoundedCornerShape(20.dp)),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .weight(5f)
                    .fillMaxWidth()
                    .padding(8.dp),
            ) {
                Column(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .fillMaxHeight()
                        .weight(1f),
                ) {
                    LazyColumn(verticalArrangement = Arrangement.Top) {
                        items(defaultColors) { color ->
                            Box(
                                modifier = Modifier
                                    .height(50.dp)
                                    .width(40.dp)
                                    .padding(end = 4.dp, top = 4.dp, bottom = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(color)
                                    .border(
                                        width = 2.dp,
                                        color = if (currentColor == color) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable {
                                        val c = color.toHsva()
                                        emitColor(c.hue, c.saturation, c.value, c.alpha)
                                        onPickDefaultColor(color)
                                    },
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(4f)) {
                    HueSaturationSquare(
                        hue = hsva.hue,
                        saturation = hsva.saturation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(8.dp),
                        onChange = { h, s -> emitColor(h = h, s = s) },
                    )
                    BrightnessSlider(
                        hue = hsva.hue,
                        saturation = hsva.saturation,
                        value = hsva.value,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 4.dp, start = 4.dp, end = 8.dp)
                            .height(15.dp),
                        onChange = { v -> emitColor(v = v) },
                    )
                    AlphaSlider(
                        hue = hsva.hue,
                        saturation = hsva.saturation,
                        value = hsva.value,
                        alpha = hsva.alpha,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 4.dp, start = 4.dp, end = 8.dp)
                            .height(15.dp),
                        onChange = { a -> emitColor(a = a) },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .width(50.dp)
                                .background(currentColor),
                        )
                        IconButton(
                            modifier = Modifier
                                .width(50.dp)
                                .height(40.dp),
                            onClick = { onSaveColor(currentColor) },
                        ) {
                            Icon(
                                imageVector = MaterialIcons.Filled.Save_alt,
                                contentDescription = stringResource(Res.string.save_color),
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
            ) {
                LazyRow(
                    modifier = Modifier
                        .weight(7f)
                        .padding(start = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                ) {
                    items(savedColors.reversed()) { saved ->
                        Box(
                            modifier = Modifier
                                .height(50.dp)
                                .width(50.dp)
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(saved.argb))
                                .border(
                                    width = 2.dp,
                                    color = if (currentColor.toArgb() == saved.argb) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable {
                                    val c = Color(saved.argb).toHsva()
                                    emitColor(c.hue, c.saturation, c.value, c.alpha)
                                    onPickSavedColor(Color(saved.argb))
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(15.dp)
                                    .clickable {
                                        colorToDelete = saved
                                        showDeleteColorDialog = true
                                    },
                            ) {
                                Icon(
                                    imageVector = MaterialIcons.Filled.Cancel,
                                    contentDescription = stringResource(Res.string.delete_color),
                                )
                            }
                        }
                    }
                }
                IconButton(
                    modifier = Modifier.weight(1f),
                    onClick = { showDeleteAllDialog = true },
                ) {
                    Icon(
                        imageVector = MaterialIcons.Filled.Delete_forever,
                        contentDescription = stringResource(Res.string.delete_saved_colors),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp, start = 8.dp, end = 8.dp)
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Button(onClick = onDone) { Text(stringResource(Res.string.done)) }
                Button(onClick = onCancel) { Text(stringResource(Res.string.cancel)) }
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text(stringResource(Res.string.warning)) },
            text = { Text(stringResource(Res.string.delete_all_colors_permanently)) },
            confirmButton = {
                Button(onClick = {
                    onDeleteAllSavedColors()
                    showDeleteAllDialog = false
                }) { Text(stringResource(Res.string.confirm)) }
            },
            dismissButton = {
                Button(onClick = { showDeleteAllDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
    if (showDeleteColorDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteColorDialog = false },
            title = { Text(stringResource(Res.string.warning)) },
            text = { Text(stringResource(Res.string.delete_this_color)) },
            confirmButton = {
                Button(onClick = {
                    colorToDelete?.let { onDeleteSavedColor(it) }
                    colorToDelete = null
                    showDeleteColorDialog = false
                }) { Text(stringResource(Res.string.confirm)) }
            },
            dismissButton = {
                Button(onClick = {
                    colorToDelete = null
                    showDeleteColorDialog = false
                }) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
}

@Composable
private fun HueSaturationSquare(
    hue: Float,
    saturation: Float,
    modifier: Modifier = Modifier,
    onChange: (hue: Float, saturation: Float) -> Unit,
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val (w, h) = size.width to size.height
                    if (w > 0 && h > 0) {
                        onChange(
                            (offset.x / w).coerceIn(0f, 1f) * 360f,
                            1f - (offset.y / h).coerceIn(0f, 1f),
                        )
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val (w, h) = size.width to size.height
                    if (w > 0 && h > 0) {
                        onChange(
                            (change.position.x / w).coerceIn(0f, 1f) * 360f,
                            1f - (change.position.y / h).coerceIn(0f, 1f),
                        )
                    }
                }
            },
    ) {
        val w = size.width
        val h = size.height
        // Hue rainbow — horizontal.
        val rainbow = listOf(
            Color.Red, Color.Yellow, Color.Green,
            Color.Cyan, Color.Blue, Color.Magenta, Color.Red,
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = rainbow,
                startX = 0f,
                endX = w,
            ),
        )
        // White → transparent overlay (vertical) — saturation at top = 0 (white).
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 1f), Color.White.copy(alpha = 0f)),
                startY = 0f,
                endY = h,
            ),
        )
        // Indicator — horizontal = hue, vertical = saturation (inverted Y).
        val px = (hue / 360f) * w
        val py = (1f - saturation) * h
        drawCircle(
            color = Color.White,
            radius = 10f,
            center = Offset(px, py),
            style = Stroke(width = 3f),
        )
        drawCircle(
            color = Color.Black,
            radius = 10f,
            center = Offset(px, py),
        )
    }
}

@Composable
private fun BrightnessSlider(
    hue: Float,
    saturation: Float,
    value: Float,
    modifier: Modifier = Modifier,
    onChange: (value: Float) -> Unit,
) {
    val baseColor = hsvaToColor(hue, saturation, 1f, 1f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onChange((offset.x / size.width).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    if (size.width > 0) {
                        onChange((change.position.x / size.width).coerceIn(0f, 1f))
                    }
                }
            },
    ) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Black, baseColor),
                startX = 0f,
                endX = w,
            ),
        )
        val px = value * w
        drawCircle(
            color = Color.White,
            radius = (h / 2f),
            center = Offset(px, h / 2f),
            style = Stroke(width = 3f),
        )
    }
}

@Composable
private fun AlphaSlider(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float,
    modifier: Modifier = Modifier,
    onChange: (alpha: Float) -> Unit,
) {
    val opaqueColor = hsvaToColor(hue, saturation, value, 1f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onChange((offset.x / size.width).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    if (size.width > 0) {
                        onChange((change.position.x / size.width).coerceIn(0f, 1f))
                    }
                }
            },
    ) {
        val w = size.width
        val h = size.height
        // Checkerboard background.
        val square = (h / 2f).coerceAtLeast(4f)
        var x = 0f
        var y = 0f
        val light = Color(0xFFCCCCCC)
        val dark = Color(0xFF888888)
        var row = 0
        while (y < h) {
            var col = 0
            x = if (row % 2 == 0) 0f else square
            while (x < w) {
                drawRect(
                    color = if ((row + col) % 2 == 0) light else dark,
                    topLeft = Offset(x, y),
                    size = Size(square, square),
                )
                x += square
                col++
            }
            y += square
            row++
        }
        // Alpha gradient overlay.
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(opaqueColor.copy(alpha = 0f), opaqueColor),
                startX = 0f,
                endX = w,
            ),
        )
        val px = alpha * w
        drawCircle(
            color = Color.White,
            radius = (h / 2f),
            center = Offset(px, h / 2f),
            style = Stroke(width = 3f),
        )
    }
}
