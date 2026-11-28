package com.example.easylearn.writingui

import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.DrawingHistory
import com.example.easylearn.DrawingStroke
import com.example.easylearn.ToolMode
import com.google.mlkit.vision.digitalink.Ink

@Composable
fun ColorButton(
    color: Color,
    selectedColor: Color,
    onClick: (Color) -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .background(color, CircleShape)
            .border(
                width = if (color == selectedColor) 3.dp else 1.dp,
                color = Color.Gray,
                shape = CircleShape
            )
            .clickable {
                onClick(color)
            }
    )
}

fun buildInkFromStrokes(
    strokes: List<DrawingStroke>
): Ink {
    val inkBuilder = Ink.builder()

    for (stroke in strokes) {
        if (stroke.points.isNotEmpty()) {
            val strokeBuilder = Ink.Stroke.builder()

            for (i in stroke.points.indices) {
                val timestamp =
                    stroke.timestamps.getOrNull(i)
                        ?: System.currentTimeMillis()

                strokeBuilder.addPoint(
                    Ink.Point.create(
                        stroke.points[i].x,
                        stroke.points[i].y,
                        timestamp
                    )
                )
            }

            inkBuilder.addStroke(strokeBuilder.build())
        }
    }

    return inkBuilder.build()
}

fun eraseAt(
    strokes: SnapshotStateList<DrawingStroke>,
    center: Offset,
    eraserRadius: Float
) {
    val originalStrokes = strokes.toList()

    for (stroke in originalStrokes) {
        val index = strokes.indexOf(stroke)
        if (index == -1) continue

        val chunks = mutableListOf<DrawingStroke>()
        var currentChunk: DrawingStroke? = null
        var hasIntersection = false
        val effectiveRadius = eraserRadius + stroke.width / 2f

        for (i in stroke.points.indices) {
            val point = stroke.points[i]
            val distance = (point - center).getDistance()
            val shouldErase = distance <= effectiveRadius

            if (shouldErase) {
                hasIntersection = true
                currentChunk = null
            } else {
                if (currentChunk == null) {
                    currentChunk = DrawingStroke(
                        color = stroke.color,
                        width = stroke.width
                    )
                    chunks.add(currentChunk)
                }

                currentChunk.points.add(point)

                val timestamp =
                    stroke.timestamps.getOrNull(i)
                        ?: System.currentTimeMillis()

                currentChunk.timestamps.add(timestamp)
            }
        }

        if (hasIntersection) {
            strokes.removeAt(index)
            strokes.addAll(index, chunks)
        }
    }
}

fun eraseAlongSegment(
    strokes: SnapshotStateList<DrawingStroke>,
    start: Offset,
    end: Offset,
    radius: Float
) {
    val distance = (end - start).getDistance()
    val step = (radius * 0.25f).coerceAtLeast(2f)
    val steps = (distance / step).toInt().coerceAtLeast(1)

    for (i in 0..steps) {
        val fraction = i.toFloat() / steps
        val position = Offset(
            x = start.x + (end.x - start.x) * fraction,
            y = start.y + (end.y - start.y) * fraction
        )

        eraseAt(
            strokes = strokes,
            center = position,
            eraserRadius = radius
        )
    }
}

@Composable
fun DrawingPanel(
    title: String,
    bgColor: Color,
    strokes: SnapshotStateList<DrawingStroke>,
    history: DrawingHistory,
    recognizedText: String,
    drawWithFinger: Boolean,
    currentTool: ToolMode,
    penColor: Color,
    penWidth: Float,
    eraserWidthDp: Float,
    modifier: Modifier = Modifier,
    showRecognitionField: Boolean = true,
    onRecognizedTextChange: (String) -> Unit = {}
) {
    val density = LocalDensity.current

    val penWidthPx = with(density) { penWidth.dp.toPx() }
    val eraserRadiusPx = with(density) { eraserWidthDp.dp.toPx() / 2f }

    var pointerPos by remember { mutableStateOf<Offset?>(null) }
    var activeStroke by remember { mutableStateOf<DrawingStroke?>(null) }
    var previousPosition by remember { mutableStateOf<Offset?>(null) }
    var lastTimestamp by remember { mutableLongStateOf(0L) }
    var isErasingNow by remember { mutableStateOf(false) }
    var beforeGesture by remember { mutableStateOf<List<DrawingStroke>?>(null) }

    Column(modifier = modifier) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(bgColor)
                .pointerInteropFilter { event ->
                    if (event.pointerCount == 0) {
                        return@pointerInteropFilter false
                    }

                    val toolType = event.getToolType(0)
                    val isStylus =
                        toolType == MotionEvent.TOOL_TYPE_STYLUS ||
                                toolType == MotionEvent.TOOL_TYPE_ERASER
                    val isFinger = toolType == MotionEvent.TOOL_TYPE_FINGER
                    val isAllowed = isStylus || (drawWithFinger && isFinger)

                    if (!isAllowed) {
                        return@pointerInteropFilter false
                    }

                    val position = Offset(event.getX(0), event.getY(0))

                    val primaryButtonPressed =
                        (event.buttonState and MotionEvent.BUTTON_STYLUS_PRIMARY) != 0
                    val secondaryButtonPressed =
                        (event.buttonState and MotionEvent.BUTTON_STYLUS_SECONDARY) != 0
                    val stylusButtonPressed = primaryButtonPressed || secondaryButtonPressed
                    val hardwareEraser = toolType == MotionEvent.TOOL_TYPE_ERASER

                    val shouldErase =
                        currentTool == ToolMode.ERASER ||
                                (isStylus && stylusButtonPressed) ||
                                hardwareEraser

                    pointerPos = position
                    isErasingNow = shouldErase

                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            beforeGesture = history.createSnapshot(strokes)
                            previousPosition = position
                            activeStroke = null

                            if (shouldErase) {
                                eraseAt(
                                    strokes = strokes,
                                    center = position,
                                    eraserRadius = eraserRadiusPx
                                )
                            } else {
                                val newStroke = DrawingStroke(
                                    color = penColor,
                                    width = penWidthPx
                                )
                                newStroke.points.add(position)
                                lastTimestamp = System.currentTimeMillis()
                                newStroke.timestamps.add(lastTimestamp)
                                strokes.add(newStroke)
                                activeStroke = newStroke
                            }
                        }

                        MotionEvent.ACTION_MOVE,
                        MotionEvent.ACTION_BUTTON_PRESS,
                        MotionEvent.ACTION_BUTTON_RELEASE -> {
                            val previous = previousPosition

                            if (previous != null) {
                                if (shouldErase) {
                                    activeStroke = null
                                    eraseAlongSegment(
                                        strokes = strokes,
                                        start = previous,
                                        end = position,
                                        radius = eraserRadiusPx
                                    )
                                } else {
                                    var stroke = activeStroke

                                    if (stroke == null) {
                                        stroke = DrawingStroke(
                                            color = penColor,
                                            width = penWidthPx
                                        )
                                        stroke.points.add(position)
                                        lastTimestamp = System.currentTimeMillis()
                                        stroke.timestamps.add(lastTimestamp)
                                        strokes.add(stroke)
                                        activeStroke = stroke
                                    } else {
                                        val distance = (position - previous).getDistance()
                                        val steps = (distance / 3f).toInt().coerceAtLeast(1)

                                        for (i in 1..steps) {
                                            val fraction = i.toFloat() / steps
                                            val point = Offset(
                                                x = previous.x + (position.x - previous.x) * fraction,
                                                y = previous.y + (position.y - previous.y) * fraction
                                            )

                                            lastTimestamp = maxOf(
                                                lastTimestamp + 1L,
                                                System.currentTimeMillis()
                                            )

                                            stroke.points.add(point)
                                            stroke.timestamps.add(lastTimestamp)
                                        }
                                    }
                                }
                            }

                            previousPosition = position
                        }

                        MotionEvent.ACTION_UP,
                        MotionEvent.ACTION_CANCEL -> {
                            val previousState = beforeGesture
                            if (previousState != null && history.hasChanges(previousState, strokes)) {
                                history.saveState(previousState)
                            }

                            beforeGesture = null
                            activeStroke = null
                            previousPosition = null
                            pointerPos = null
                            isErasingNow = false
                        }
                    }

                    true
                }
        ) {
            strokes.forEach { stroke ->
                if (stroke.points.size > 1) {
                    val path = Path()
                    path.moveTo(stroke.points[0].x, stroke.points[0].y)

                    for (i in 1 until stroke.points.size) {
                        path.lineTo(stroke.points[i].x, stroke.points[i].y)
                    }

                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(
                            width = stroke.width,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                } else if (stroke.points.size == 1) {
                    drawCircle(
                        color = stroke.color,
                        radius = stroke.width / 2f,
                        center = stroke.points[0]
                    )
                }
            }

            if (isErasingNow && pointerPos != null) {
                drawCircle(
                    color = Color.Gray.copy(alpha = 0.20f),
                    radius = eraserRadiusPx,
                    center = pointerPos!!
                )

                drawCircle(
                    color = Color.DarkGray.copy(alpha = 0.7f),
                    radius = eraserRadiusPx,
                    center = pointerPos!!,
                    style = Stroke(
                        width = with(density) { 1.5.dp.toPx() }
                    )
                )
            }
        }

        if (showRecognitionField) {
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = recognizedText,
                onValueChange = onRecognizedTextChange,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                textStyle = MaterialTheme.typography.bodySmall,
                placeholder = {
                    Text(
                        "Распознанный текст",
                        fontSize = 12.sp
                    )
                }
            )
        }
    }
}