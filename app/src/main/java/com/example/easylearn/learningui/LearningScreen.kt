package com.example.easylearn.learningui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.audio.rememberGermanSpeaker
import com.example.easylearn.dictionaryui.VerbConjugationDialog
import com.example.easylearn.dictionaryword.ConjugationRow
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper
import com.example.easylearn.viewmodel.DictionaryViewModel
import com.example.easylearn.viewmodel.ReviewResult

private data class LearningTask(
    val id: String,
    val word: DictionaryWord,
    val badgeText: String?,
    val germanDisplay: String,
    val russianDisplay: String,
    val hintText: String,
    val speakText: String
)

@Composable
fun LearningScreen(
    viewModel: DictionaryViewModel,
    onBack: () -> Unit
) {
    val speaker = rememberGermanSpeaker()
    val reviewWords by viewModel.reviewWords.collectAsState()

    var showAnswer by rememberSaveable { mutableStateOf(false) }
    var showConjugation by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    // Направление изучения:
    // false — немецкий -> русский
    // true — русский -> немецкий
    var reverseDirection by rememberSaveable { mutableStateOf(false) }

    // Настройки фильтрации (как в «Письме»):
    // 0 — Все, 1 — Только существительные, 2 — Только глаголы, 3 — Только другие
    var wordFilterMode by rememberSaveable { mutableIntStateOf(0) }

    // Времена глаголов
    var includeInfinitiv by rememberSaveable { mutableStateOf(true) }
    var includePraesens by rememberSaveable { mutableStateOf(true) }
    var includePraeteritum by rememberSaveable { mutableStateOf(true) }
    var includePerfekt by rememberSaveable { mutableStateOf(true) }
    var includeFutur by rememberSaveable { mutableStateOf(true) }

    // Лица (местоимения)
    var includeIch by rememberSaveable { mutableStateOf(true) }
    var includeDu by rememberSaveable { mutableStateOf(true) }
    var includeEr by rememberSaveable { mutableStateOf(true) }
    var includeWir by rememberSaveable { mutableStateOf(true) }
    var includeIhr by rememberSaveable { mutableStateOf(true) }
    var includeSie by rememberSaveable { mutableStateOf(true) }

    // Пройденные карточки в рамках текущей сессии
    val completedTaskIds = remember { mutableStateListOf<String>() }
    var skippedOffset by rememberSaveable { mutableIntStateOf(0) }

    // Сбрасываем прогресс сессии при изменении фильтров
    LaunchedEffect(
        wordFilterMode,
        includeInfinitiv,
        includePraesens,
        includePraeteritum,
        includePerfekt,
        includeFutur,
        includeIch,
        includeDu,
        includeEr,
        includeWir,
        includeIhr,
        includeSie
    ) {
        completedTaskIds.clear()
        skippedOffset = 0
        showAnswer = false
    }

    // Формируем список карточек с учётом фильтров
    val allTasks = remember(
        reviewWords,
        wordFilterMode,
        includeInfinitiv,
        includePraesens,
        includePraeteritum,
        includePerfekt,
        includeFutur,
        includeIch,
        includeDu,
        includeEr,
        includeWir,
        includeIhr,
        includeSie
    ) {
        fun isPronounEnabled(pronoun: String): Boolean = when (pronoun) {
            "ich" -> includeIch
            "du" -> includeDu
            "er/sie/es" -> includeEr
            "wir" -> includeWir
            "ihr" -> includeIhr
            "sie/Sie" -> includeSie
            else -> true
        }

        fun speakableForm(row: ConjugationRow): String {
            val cleanPronoun = when (row.pronoun) {
                "er/sie/es" -> "er"
                "sie/Sie" -> "sie"
                else -> row.pronoun
            }
            return "$cleanPronoun ${row.form}"
        }

        val result = mutableListOf<LearningTask>()

        reviewWords.forEach { word ->
            val isNoun = word.wordType == "NOUN"
            val isVerb = word.wordType == "VERB"
            val isOther = !isNoun && !isVerb

            val matchesFilter = when (wordFilterMode) {
                1 -> isNoun
                2 -> isVerb
                3 -> isOther
                else -> true
            }
            if (!matchesFilter) return@forEach

            if (isVerb) {
                if (includeInfinitiv) {
                    val inf = word.germanWord.trim()
                    result.add(
                        LearningTask(
                            id = "${word.id}_INF",
                            word = word,
                            badgeText = "ГЛАГОЛ • INFINITIV",
                            germanDisplay = inf,
                            russianDisplay = word.translation,
                            hintText = "",
                            speakText = inf
                        )
                    )
                }

                val conjugation = GermanVerbHelper.conjugateAll(word)

                fun addTenseRows(
                    tenseCode: String,
                    tenseLabel: String,
                    rows: List<ConjugationRow>
                ) {
                    rows.filter { isPronounEnabled(it.pronoun) && it.form.isNotBlank() }
                        .forEach { row ->
                            result.add(
                                LearningTask(
                                    id = "${word.id}_${tenseCode}_${row.pronoun}",
                                    word = word,
                                    badgeText = "ГЛАГОЛ • $tenseLabel • ${row.pronoun}",
                                    germanDisplay = "${row.pronoun} ${row.form}",
                                    russianDisplay = "${row.pronoun} — ${word.translation}",
                                    hintText = "Инфинитив: ${word.germanWord}",
                                    speakText = speakableForm(row)
                                )
                            )
                        }
                }

                if (includePraesens) {
                    addTenseRows("PRAES", "PRÄSENS", conjugation.praesens)
                }
                if (includePraeteritum) {
                    addTenseRows("PRAET", "PRÄTERITUM", conjugation.praeteritum)
                }
                if (includePerfekt) {
                    addTenseRows("PERF", "PERFEKT", conjugation.perfekt)
                }
                if (includeFutur) {
                    addTenseRows("FUT", "FUTUR I", conjugation.futur)
                }
            } else {
                val germanWithArticle = listOfNotNull(
                    word.article?.takeIf { it.isNotBlank() },
                    word.germanWord
                ).joinToString(" ").trim()

                result.add(
                    LearningTask(
                        id = "${word.id}_WORD",
                        word = word,
                        badgeText = if (isNoun) "СУЩЕСТВИТЕЛЬНОЕ" else null,
                        germanDisplay = germanWithArticle,
                        russianDisplay = word.translation,
                        hintText = "",
                        speakText = germanWithArticle
                    )
                )
            }
        }

        result
    }

    val remainingTasks = allTasks.filter { it.id !in completedTaskIds }

    // Запоминаем максимальное количество карточек в текущей сессии для прогресс-бара
    var sessionTotal by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(remainingTasks.size) {
        if (remainingTasks.size > sessionTotal) {
            sessionTotal = remainingTasks.size
        }
        if (remainingTasks.isEmpty()) {
            sessionTotal = 0
        }
    }

    val currentTask = if (remainingTasks.isNotEmpty()) {
        remainingTasks[skippedOffset % remainingTasks.size]
    } else {
        null
    }
    val word = currentTask?.word

    val hasVerbForms = word != null && word.wordType == "VERB" && (
            word.verbPraesens.isNotBlank() ||
                    word.verbPraeteritum.isNotBlank() ||
                    word.verbPerfekt.isNotBlank()
            )

    val completedCount = (sessionTotal - remainingTasks.size).coerceAtLeast(0)
    val progress = if (sessionTotal > 0) {
        completedCount.toFloat() / sessionTotal.toFloat()
    } else {
        0f
    }

    fun handleReview(task: LearningTask, result: ReviewResult) {
        if (result == ReviewResult.FORGOT) {
            viewModel.reviewWord(task.word, result)
            if (remainingTasks.size > 1) {
                skippedOffset++
            }
        } else {
            val remainingForSameWord = remainingTasks.count { it.word.id == task.word.id }
            completedTaskIds.add(task.id)
            if (remainingForSameWord <= 1) {
                viewModel.reviewWord(task.word, result)
            }
        }
        showAnswer = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Заголовок, настройки ⚙️ и кнопка назад
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Изучение слов",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (wordFilterMode != 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showSettingsDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("⚙️", fontSize = 16.sp)
                    }
                }

                OutlinedButton(onClick = onBack) {
                    Text("Назад")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Переключение направления
        Text(
            text = "Направление изучения:",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!reverseDirection) {
                Button(
                    onClick = {
                        reverseDirection = false
                        showAnswer = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("DE → RU")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        reverseDirection = false
                        showAnswer = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("DE → RU")
                }
            }

            if (reverseDirection) {
                Button(
                    onClick = {
                        reverseDirection = true
                        showAnswer = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("RU → DE")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        reverseDirection = true
                        showAnswer = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("RU → DE")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (currentTask == null || word == null) {

            Text(
                text = if (reviewWords.isEmpty()) {
                    "На сегодня повторений нет!"
                } else {
                    "По выбранным фильтрам карточек нет"
                },
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (reviewWords.isEmpty()) {
                    "Все слова повторены. Отличная работа!"
                } else {
                    "Измени настройки фильтра через кнопку ⚙️ сверху."
                },
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

        } else {

            Text(
                text = "Пройдено: $completedCount из $sessionTotal (осталось: ${remainingTasks.size})",
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Карточка слова
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (currentTask.badgeText != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (word.wordType == "VERB") {
                                Color(0xFFEDE7F6)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ) {
                            Text(
                                text = currentTask.badgeText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (word.wordType == "VERB") {
                                    Color(0xFF512DA8)
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Вопрос
                    Text(
                        text = if (reverseDirection) {
                            currentTask.russianDisplay
                        } else {
                            currentTask.germanDisplay
                        },
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    if (currentTask.hintText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTask.hintText,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Если вопрос на немецком — даём озвучить сразу
                    if (!reverseDirection && currentTask.speakText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))

                        FilledTonalButton(
                            onClick = { speaker.speak(currentTask.speakText) },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text("🔊 Произнести", fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (showAnswer) {

                        // Ответ
                        Text(
                            text = if (reverseDirection) {
                                currentTask.germanDisplay
                            } else {
                                currentTask.russianDisplay
                            },
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        // Если ответ на немецком — даём озвучить после открытия ответа
                        if (reverseDirection && currentTask.speakText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))

                            FilledTonalButton(
                                onClick = { speaker.speak(currentTask.speakText) },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text("🔊 Произнести", fontSize = 14.sp)
                            }
                        }

                        // Блок форм глагола
                        if (hasVerbForms) {
                            Spacer(modifier = Modifier.height(14.dp))

                            val futurForm = GermanVerbHelper.buildFutur(word.germanWord)
                            val formsToSpeak = listOf(
                                word.germanWord,
                                word.verbPraesens,
                                word.verbPraeteritum,
                                word.verbPerfekt
                            ).filter { it.isNotBlank() }.joinToString(", ")

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF3E5F5).copy(alpha = 0.75f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (word.verbPraesens.isNotBlank()) {
                                            Text(
                                                text = "Präsens (er/sie): ${word.verbPraesens}",
                                                fontSize = 14.sp,
                                                color = Color(0xFF311B92)
                                            )
                                        }
                                        if (word.verbPraeteritum.isNotBlank()) {
                                            Text(
                                                text = "Präteritum: ${word.verbPraeteritum}",
                                                fontSize = 14.sp,
                                                color = Color(0xFF311B92)
                                            )
                                        }
                                        if (word.verbPerfekt.isNotBlank()) {
                                            Text(
                                                text = "Perfekt: ${word.verbPerfekt}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF311B92)
                                            )
                                        }
                                        if (futurForm.isNotBlank()) {
                                            Text(
                                                text = "Futur I: $futurForm",
                                                fontSize = 13.sp,
                                                color = Color(0xFF5E35B1)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { speaker.speak(formsToSpeak) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Text(text = "🔊", fontSize = 16.sp)
                                    }
                                }
                            }
                        }

                        if (word.wordType == "VERB") {
                            Spacer(modifier = Modifier.height(10.dp))

                            FilledTonalButton(
                                onClick = { showConjugation = true },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("📋 Спряжение (все лица)", fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (word.exampleGerman.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = word.exampleGerman,
                                    fontSize = 17.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                                IconButton(
                                    onClick = { speaker.speak(word.exampleGerman) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Text("🔊", fontSize = 16.sp)
                                }
                            }
                        }

                        if (word.exampleRussian.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = word.exampleRussian,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                    } else {

                        Text(
                            text = if (reverseDirection) {
                                "Вспомни немецкое слово"
                            } else {
                                "Вспомни перевод слова"
                            },
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                showAnswer = true
                            }
                        ) {
                            Text("Показать ответ")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Оценка ответа
            if (showAnswer) {

                Text(
                    text = "Насколько хорошо ты вспомнил слово?",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReviewButton(
                        text = "Не помню",
                        modifier = Modifier.weight(1f)
                    ) {
                        handleReview(currentTask, ReviewResult.FORGOT)
                    }

                    ReviewButton(
                        text = "Трудно",
                        modifier = Modifier.weight(1f)
                    ) {
                        handleReview(currentTask, ReviewResult.HARD)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReviewButton(
                        text = "Хорошо",
                        modifier = Modifier.weight(1f)
                    ) {
                        handleReview(currentTask, ReviewResult.GOOD)
                    }

                    ReviewButton(
                        text = "Легко",
                        modifier = Modifier.weight(1f)
                    ) {
                        handleReview(currentTask, ReviewResult.EASY)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showConjugation && word != null) {
        VerbConjugationDialog(
            word = word,
            onSpeak = { speaker.speak(it) },
            onDismiss = { showConjugation = false }
        )
    }

    // =============================================
    // ДИАЛОГ НАСТРОЕК ИЗУЧЕНИЯ (⚙️)
    // =============================================

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Настройки изучения") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Какие слова повторять:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = wordFilterMode == 0,
                            onClick = { wordFilterMode = 0 },
                            label = { Text("Все", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = wordFilterMode == 1,
                            onClick = { wordFilterMode = 1 },
                            label = { Text("Существительные", fontSize = 12.sp, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = wordFilterMode == 2,
                            onClick = { wordFilterMode = 2 },
                            label = { Text("Глаголы", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = wordFilterMode == 3,
                            onClick = { wordFilterMode = 3 },
                            label = { Text("Другие", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (wordFilterMode == 0 || wordFilterMode == 2) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "Времена глаголов:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )

                        LearningVerbCheckbox(
                            label = "Infinitiv (инфинитив)",
                            checked = includeInfinitiv,
                            onCheckedChange = { includeInfinitiv = it }
                        )
                        LearningVerbCheckbox(
                            label = "Präsens (настоящее)",
                            checked = includePraesens,
                            onCheckedChange = { includePraesens = it }
                        )
                        LearningVerbCheckbox(
                            label = "Präteritum (прошедшее)",
                            checked = includePraeteritum,
                            onCheckedChange = { includePraeteritum = it }
                        )
                        LearningVerbCheckbox(
                            label = "Perfekt (разг. прошедшее)",
                            checked = includePerfekt,
                            onCheckedChange = { includePerfekt = it }
                        )
                        LearningVerbCheckbox(
                            label = "Futur I (будущее)",
                            checked = includeFutur,
                            onCheckedChange = { includeFutur = it }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "Лица (местоимения):",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = includeIch,
                                onClick = { includeIch = !includeIch },
                                label = { Text("ich", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = includeDu,
                                onClick = { includeDu = !includeDu },
                                label = { Text("du", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = includeEr,
                                onClick = { includeEr = !includeEr },
                                label = { Text("er/sie", fontSize = 12.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = includeWir,
                                onClick = { includeWir = !includeWir },
                                label = { Text("wir", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = includeIhr,
                                onClick = { includeIhr = !includeIhr },
                                label = { Text("ihr", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = includeSie,
                                onClick = { includeSie = !includeSie },
                                label = { Text("sie/Sie", fontSize = 12.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Готово")
                }
            }
        )
    }
}

@Composable
private fun ReviewButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(text)
    }
}

@Composable
private fun LearningVerbCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 14.sp)
    }
}