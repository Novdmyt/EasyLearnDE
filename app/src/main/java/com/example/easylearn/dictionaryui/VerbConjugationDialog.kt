package com.example.easylearn.dictionaryui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.dictionaryword.ConjugationRow
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper

@Composable
fun VerbConjugationDialog(
    word: DictionaryWord,
    onSpeak: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val conjugation = remember(word) {
        GermanVerbHelper.conjugateAll(word)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = word.germanWord,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    text = word.translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TenseTableBlock(
                    title = "Präsens (Настоящее)",
                    rows = conjugation.praesens,
                    bgColor = Color(0xFFE3F2FD),
                    titleColor = Color(0xFF1565C0),
                    onSpeak = onSpeak
                )

                TenseTableBlock(
                    title = "Präteritum (Прошедшее)",
                    rows = conjugation.praeteritum,
                    bgColor = Color(0xFFF3E5F5),
                    titleColor = Color(0xFF4A148C),
                    onSpeak = onSpeak
                )

                TenseTableBlock(
                    title = "Perfekt (Разг. прошедшее)",
                    rows = conjugation.perfekt,
                    bgColor = Color(0xFFE8F5E9),
                    titleColor = Color(0xFF1B5E20),
                    onSpeak = onSpeak
                )

                TenseTableBlock(
                    title = "Futur I (Будущее)",
                    rows = conjugation.futur,
                    bgColor = Color(0xFFFFF3E0),
                    titleColor = Color(0xFFE65100),
                    onSpeak = onSpeak
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}

@Composable
private fun TenseTableBlock(
    title: String,
    rows: List<ConjugationRow>,
    bgColor: Color,
    titleColor: Color,
    onSpeak: (String) -> Unit
) {
    if (rows.isEmpty()) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bgColor.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = titleColor
                )

                IconButton(
                    onClick = {
                        val allText = rows.joinToString(", ") { speakableRow(it) }
                        onSpeak(allText)
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Text("🔊", fontSize = 15.sp)
                }
            }

            HorizontalDivider(color = titleColor.copy(alpha = 0.25f))

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.pronoun,
                        modifier = Modifier.weight(0.9f),
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                    Text(
                        text = row.form,
                        modifier = Modifier.weight(1.4f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    IconButton(
                        onClick = { onSpeak(speakableRow(row)) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text("🔊", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private fun speakableRow(row: ConjugationRow): String {
    val cleanPronoun = when (row.pronoun) {
        "er/sie/es" -> "er"
        "sie/Sie" -> "sie"
        else -> row.pronoun
    }
    return "$cleanPronoun ${row.form}"
}