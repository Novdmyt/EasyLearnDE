package com.example.easylearn.grammarui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.easylearn.dictionaryword.GrammarExercise
import com.example.easylearn.dictionaryword.GrammarExerciseDao
import kotlinx.coroutines.launch

@Composable
fun GrammarManagementScreen(
    dao: GrammarExerciseDao,
    onBack: () -> Unit
) {
    val exercises by dao.getAllExercises().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var showEditor by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<GrammarExercise?>(null) }
    var exerciseToDelete by remember { mutableStateOf<GrammarExercise?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Text(
                text = "📚 Мои грамматические слова",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Слова для тренировки",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Всего слов: ${exercises.size}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Text(
                        text = "${exercises.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    editingExercise = null
                    showEditor = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("＋ Добавить слово")
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = exercises,
                    key = { it.id }
                ) { exercise ->

                    GrammarExerciseCard(
                        exercise = exercise,
                        onEdit = {
                            editingExercise = exercise
                            showEditor = true
                        },
                        onDelete = {
                            exerciseToDelete = exercise
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("← Назад")
            }
        }
    }

    if (showEditor) {
        GrammarExerciseEditorDialog(
            exercise = editingExercise,
            onDismiss = {
                showEditor = false
                editingExercise = null
            },
            onSave = { exercise ->

                scope.launch {
                    if (exercise.id == 0L) {
                        dao.insertExercise(exercise)
                    } else {
                        dao.updateExercise(exercise)
                    }
                }

                showEditor = false
                editingExercise = null
            }
        )
    }

    exerciseToDelete?.let { exercise ->

        AlertDialog(
            onDismissRequest = {
                exerciseToDelete = null
            },
            title = {
                Text("Удалить слово?")
            },
            text = {
                Text("${exercise.article} ${exercise.germanWord}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            dao.deleteExercise(exercise)
                        }
                        exerciseToDelete = null
                    }
                ) {
                    Text(
                        text = "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        exerciseToDelete = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun GrammarExerciseCard(
    exercise: GrammarExercise,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Text(
                text = "${exercise.article} ${exercise.germanWord}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = exercise.translation,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (exercise.difficultyLevel) {
                    1 -> "Уровень: Лёгкий"
                    2 -> "Уровень: Средний"
                    else -> "Уровень: Сложный"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )

            if (exercise.exampleGerman.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Пример:",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = exercise.exampleGerman,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (exercise.exampleRussian.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = exercise.exampleRussian,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onEdit
                ) {
                    Text("Изменить")
                }

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        text = "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun GrammarExerciseEditorDialog(
    exercise: GrammarExercise?,
    onDismiss: () -> Unit,
    onSave: (GrammarExercise) -> Unit
) {
    var germanWord by remember(exercise) {
        mutableStateOf(exercise?.germanWord ?: "")
    }

    var article by remember(exercise) {
        mutableStateOf(exercise?.article ?: "der")
    }

    var translation by remember(exercise) {
        mutableStateOf(exercise?.translation ?: "")
    }

    var exampleGerman by remember(exercise) {
        mutableStateOf(exercise?.exampleGerman ?: "")
    }

    var exampleRussian by remember(exercise) {
        mutableStateOf(exercise?.exampleRussian ?: "")
    }

    var difficultyLevel by remember(exercise) {
        mutableStateOf(exercise?.difficultyLevel ?: 1)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = if (exercise == null) {
                    "Новое слово"
                } else {
                    "Редактирование слова"
                }
            )
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = germanWord,
                    onValueChange = {
                        germanWord = it
                    },
                    label = {
                        Text("Немецкое слово")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Выбери артикль:")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("der", "die", "das").forEach { value ->

                        FilterChip(
                            selected = article == value,
                            onClick = {
                                article = value
                            },
                            label = {
                                Text(value)
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = translation,
                    onValueChange = {
                        translation = it
                    },
                    label = {
                        Text("Перевод")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = exampleGerman,
                    onValueChange = {
                        exampleGerman = it
                    },
                    label = {
                        Text("Пример на немецком")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = exampleRussian,
                    onValueChange = {
                        exampleRussian = it
                    },
                    label = {
                        Text("Перевод примера")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text("Уровень сложности:")

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(1, 2, 3).forEach { level ->

                        FilterChip(
                            selected = difficultyLevel == level,
                            onClick = {
                                difficultyLevel = level
                            },
                            label = {
                                Text(
                                    when (level) {
                                        1 -> "1 — Лёгкий"
                                        2 -> "2 — Средний"
                                        else -> "3 — Сложный"
                                    }
                                )
                            }
                        )
                    }
                }
            }
        },

        confirmButton = {
            TextButton(
                enabled = germanWord.isNotBlank() &&
                        translation.isNotBlank(),

                onClick = {

                    val result = GrammarExercise(
                        id = exercise?.id ?: 0,
                        germanWord = germanWord.trim(),
                        article = article,
                        translation = translation.trim(),
                        exampleGerman = exampleGerman.trim(),
                        exampleRussian = exampleRussian.trim(),
                        difficultyLevel = difficultyLevel,
                        timesCorrect = exercise?.timesCorrect ?: 0,
                        timesWrong = exercise?.timesWrong ?: 0,
                        lastPracticedAt = exercise?.lastPracticedAt,
                        createdAt = exercise?.createdAt
                            ?: System.currentTimeMillis()
                    )

                    onSave(result)
                }
            ) {
                Text("Сохранить")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Отмена")
            }
        }
    )
}