package com.example.easylearn

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset

class DrawingHistory {

    private val undoStack = mutableListOf<List<DrawingStroke>>()
    private val redoStack = mutableListOf<List<DrawingStroke>>()

    private val maxHistorySize = 100

    // Создание независимой копии рисунка
    fun createSnapshot(
        strokes: List<DrawingStroke>
    ): List<DrawingStroke> {
        return strokes.map { stroke ->
            DrawingStroke(
                color = stroke.color,
                width = stroke.width,
                points = mutableStateListOf<Offset>().apply {
                    addAll(stroke.points)
                },
                timestamps = stroke.timestamps.toMutableList()
            )
        }
    }

    // Сохранение состояния перед изменением
    fun saveState(snapshot: List<DrawingStroke>) {
        undoStack.add(createSnapshot(snapshot))

        if (undoStack.size > maxHistorySize) {
            undoStack.removeAt(0)
        }

        // Новое действие отменяет возможность старого Redo
        redoStack.clear()
    }

    // Отмена действия
    fun undo(
        currentStrokes: List<DrawingStroke>
    ): List<DrawingStroke>? {

        if (undoStack.isEmpty()) return null

        redoStack.add(createSnapshot(currentStrokes))

        if (redoStack.size > maxHistorySize) {
            redoStack.removeAt(0)
        }

        return undoStack.removeAt(undoStack.lastIndex)
    }

    // Повтор отменённого действия
    fun redo(
        currentStrokes: List<DrawingStroke>
    ): List<DrawingStroke>? {

        if (redoStack.isEmpty()) return null

        undoStack.add(createSnapshot(currentStrokes))

        if (undoStack.size > maxHistorySize) {
            undoStack.removeAt(0)
        }

        return redoStack.removeAt(redoStack.lastIndex)
    }

    // Проверка изменений
    fun hasChanges(
        before: List<DrawingStroke>,
        after: List<DrawingStroke>
    ): Boolean {

        if (before.size != after.size) return true

        return before.indices.any { index ->
            val first = before[index]
            val second = after[index]

            first.color != second.color ||
                    first.width != second.width ||
                    first.points.toList() != second.points.toList() ||
                    first.timestamps != second.timestamps
        }
    }
}