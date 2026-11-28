package com.example.easylearn

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class DrawingStroke(
    val color: Color,
    val width: Float,
    val points: SnapshotStateList<Offset> = mutableStateListOf(),
    val timestamps: MutableList<Long> = mutableListOf()

)
