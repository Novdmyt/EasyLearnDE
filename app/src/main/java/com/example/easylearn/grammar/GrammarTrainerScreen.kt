package com.example.easylearn.grammar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.DrawingHistory
import com.example.easylearn.DrawingStroke
import com.example.easylearn.ToolMode
import com.example.easylearn.audio.rememberGermanSpeaker
import com.example.easylearn.backup.PracticeProgressStore
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.grammar.data.*
import com.example.easylearn.grammar.util.*
import com.example.easylearn.viewmodel.DictionaryViewModel
import com.example.easylearn.writingui.DrawingPanel
import com.example.easylearn.writingui.buildInkFromStrokes
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import java.util.Locale

private data class KeyedGrammarExercise(
    val key: String,
    val exercise: GrammarExercise
)

@Composable
fun GrammarTrainerScreen(
    viewModel: DictionaryViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val allWords by viewModel.allWords.collectAsState()
    val speaker = rememberGermanSpeaker()

    var selectedLevel by rememberSaveable { mutableStateOf(CefrLevel.A1) }
    var activeTopicId by rememberSaveable { mutableStateOf<String?>(null) }

    var masteredKeys by remember { mutableStateOf(PracticeProgressStore.loadSnapshot(context).grammarMastered) }
    var mistakeKeys by remember { mutableStateOf(PracticeProgressStore.loadSnapshot(context).grammarMistakes) }

    fun saveGrammarProgress(newMastered: Set<String>, newMistakes: Set<String>) {
        val cleanMistakes = newMistakes - newMastered
        masteredKeys = newMastered
        mistakeKeys = cleanMistakes
        PracticeProgressStore.saveGrammar(context, newMastered, cleanMistakes)
    }

    val activeTopic = remember(activeTopicId) {
        activeTopicId?.let { GermanGrammarBook.getById(it) }
    }

    if (activeTopic != null) {
        BackHandler { activeTopicId = null }
        val exercises = remember(activeTopic.id, allWords) {
            GermanGrammarEngine.generateForTopic(activeTopic, allWords)
        }
        GrammarPracticeView(
            topic = activeTopic,
            exercises = exercises,
            masteredKeys = masteredKeys,
            mistakeKeys = mistakeKeys,
            onSaveProgress = ::saveGrammarProgress,
            onSpeak = { speaker.speak(it) },
            onBackToTopics = { activeTopicId = null }
        )
    } else {
        GrammarBookView(
            selectedLevel = selectedLevel,
            onSelectLevel = { selectedLevel = it },
            allWords = allWords,
            masteredKeys = masteredKeys,
            mistakeKeys = mistakeKeys,
            onStartPractice = { topic -> activeTopicId = topic.id },
            onBack = onBack
        )
    }
}

@Composable
private fun GrammarBookView(
    selectedLevel: CefrLevel,
    onSelectLevel: (CefrLevel) -> Unit,
    allWords: List<DictionaryWord>,
    masteredKeys: Set<String>,
    mistakeKeys: Set<String>,
    onStartPractice: (GrammarTopicRule) -> Unit,
    onBack: () -> Unit
) {
    val topics = remember(selectedLevel) { GermanGrammarBook.getByLevel(selectedLevel) }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Грамматика A1–C2", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = onBack) { Text("Назад") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            items(CefrLevel.entries) { level ->
                FilterChip(
                    selected = level == selectedLevel,
                    onClick = { onSelectLevel(level) },
                    label = { Text(level.code, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(selectedLevel.title, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(14.dp))

        topics.forEach { topic ->
            val readiness = remember(topic.id, allWords) { GermanGrammarEngine.checkReadiness(topic, allWords) }
            val topicKeys = remember(topic.id, allWords, readiness.isReady) {
                if (readiness.isReady) {
                    GermanGrammarEngine.generateForTopic(topic, allWords)
                        .map { PracticeProgressStore.grammarExerciseKey(topic.id, it.expectedGerman) }
                        .distinct()
                } else emptyList()
            }
            val masteredCount = topicKeys.count { it in masteredKeys }
            val mistakesCount = topicKeys.count { it in mistakeKeys }

            TopicRuleCard(
                topic = topic,
                readiness = readiness,
                totalCount = topicKeys.size,
                masteredCount = masteredCount,
                mistakesCount = mistakesCount,
                onStartPractice = { onStartPractice(topic) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TopicRuleCard(
    topic: GrammarTopicRule,
    readiness: TopicReadiness,
    totalCount: Int,
    masteredCount: Int,
    mistakesCount: Int,
    onStartPractice: () -> Unit
) {
    var expanded by rememberSaveable(topic.id) { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(topic.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))

                if (readiness.isReady && totalCount > 0 && (masteredCount > 0 || mistakesCount > 0)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (masteredCount > 0) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE8F5E9)) {
                                Text(
                                    "✅ $masteredCount/$totalCount",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                        if (mistakesCount > 0) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFFEBEE)) {
                                Text(
                                    "⚠️ $mistakesCount",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(topic.shortSummary, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    topic.formula,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(topic.explanation, fontSize = 14.sp)
                if (topic.keyPoints.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    topic.keyPoints.forEach { point ->
                        Text("• $point", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!readiness.isReady) {
                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFF3E0), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Не хватает слов в словаре:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        readiness.missingMessages.forEach { msg ->
                            Text("• $msg", fontSize = 13.sp, color = Color(0xFFBF360C))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Text(if (expanded) "Скрыть правило" else "📖 Правило", fontSize = 13.sp)
                }

                if (readiness.isReady && totalCount > 0) {
                    val remaining = (totalCount - masteredCount).coerceAtLeast(0)
                    Button(onClick = onStartPractice, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                        val btnText = when {
                            remaining == 0 -> "🎓 Повторить ($totalCount)"
                            masteredCount > 0 -> "✍️ Продолжить ($remaining)"
                            else -> "✍️ Тренировать ($totalCount)"
                        }
                        Text(btnText, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrammarPracticeView(
    topic: GrammarTopicRule,
    exercises: List<GrammarExercise>,
    masteredKeys: Set<String>,
    mistakeKeys: Set<String>,
    onSaveProgress: (Set<String>, Set<String>) -> Unit,
    onSpeak: (String) -> Unit,
    onBackToTopics: () -> Unit
) {
    val recognizer = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("de")?.let { modelId ->
            val model = DigitalInkRecognitionModel.builder(modelId).build()
            DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build())
        }
    }
    DisposableEffect(Unit) { onDispose { recognizer?.close() } }

    val allKeyed = remember(topic.id, exercises) {
        exercises.map { ex ->
            KeyedGrammarExercise(PracticeProgressStore.grammarExerciseKey(topic.id, ex.expectedGerman), ex)
        }.distinctBy { it.key }
    }

    val queueList = remember(allKeyed, masteredKeys, mistakeKeys) {
        allKeyed.filter { it.key !in masteredKeys && it.key !in mistakeKeys }
    }
    val mistakeList = remember(allKeyed, mistakeKeys) {
        allKeyed.filter { it.key in mistakeKeys }
    }
    val masteredList = remember(allKeyed, masteredKeys) {
        allKeyed.filter { it.key in masteredKeys }
    }

    // 0 — Новые, 1 — Ошибки, 2 — Пройдено
    var practiceTab by rememberSaveable(topic.id) { mutableIntStateOf(0) }
    val activeList = when (practiceTab) {
        1 -> mistakeList
        2 -> masteredList
        else -> queueList
    }

    var selectedKey by rememberSaveable(topic.id) { mutableStateOf<String?>(null) }
    var pinnedKey by remember(topic.id) { mutableStateOf<String?>(null) }
    var showResetTopicDialog by remember { mutableStateOf(false) }

    val currentItem = remember(activeList, allKeyed, selectedKey, pinnedKey) {
        val pinned = pinnedKey?.let { key -> allKeyed.firstOrNull { it.key == key } }
        pinned ?: activeList.firstOrNull { it.key == selectedKey } ?: activeList.firstOrNull()
    }
    val currentPos = activeList.indexOfFirst { it.key == currentItem?.key }

    var showHint by remember { mutableStateOf(false) }
    var isRecognizing by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf("") }
    var checkResult by remember { mutableStateOf<GrammarCheckResult?>(null) }
    var progressNote by remember { mutableStateOf("") }

    var drawWithFinger by rememberSaveable { mutableStateOf(false) }
    var currentTool by remember { mutableStateOf(ToolMode.PEN) }
    var currentPenWidth by rememberSaveable { mutableFloatStateOf(2.5f) }
    var currentEraserWidth by rememberSaveable { mutableFloatStateOf(30f) }

    val strokes = remember { mutableStateListOf<DrawingStroke>() }
    val history = remember { DrawingHistory() }

    fun clearCanvas() {
        if (strokes.isNotEmpty()) history.saveState(history.createSnapshot(strokes))
        strokes.clear(); recognizedText = ""; checkResult = null; progressNote = ""
    }

    fun switchTab(newTab: Int) {
        practiceTab = newTab; selectedKey = null; pinnedKey = null; showHint = false; clearCanvas()
    }

    fun goNext() {
        val prevKey = currentItem?.key
        pinnedKey = null; showHint = false; clearCanvas()
        if (activeList.isEmpty()) { selectedKey = null; return }
        val prevAllIdx = allKeyed.indexOfFirst { it.key == prevKey }
        val nextItem = if (prevAllIdx >= 0) {
            activeList.firstOrNull { item -> allKeyed.indexOfFirst { it.key == item.key } > prevAllIdx } ?: activeList.first()
        } else activeList.first()
        selectedKey = nextItem.key
    }

    fun applyCheckResult(item: KeyedGrammarExercise, analysis: GrammarCheckResult) {
        checkResult = analysis
        pinnedKey = item.key
        if (analysis.severity == ErrorSeverity.PERFECT) {
            progressNote = if (item.key in mistakeKeys) {
                "Исправлено и перенесено в «✅ Пройдено»."
            } else {
                "Перенесено в «✅ Пройдено» — больше не появится без твоего желания."
            }
            onSaveProgress(masteredKeys + item.key, mistakeKeys - item.key)
        } else {
            progressNote = "Добавлено в список «⚠️ Ошибки» для повторения."
            onSaveProgress(masteredKeys - item.key, mistakeKeys + item.key)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Шапка
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(topic.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val subtitle = when {
                    currentPos >= 0 && activeList.isNotEmpty() -> "Задание ${currentPos + 1} из ${activeList.size}"
                    pinnedKey != null -> "✓ Проверено • осталось ${activeList.size}"
                    else -> "Всего заданий в теме: ${allKeyed.size}"
                }
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (masteredList.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showResetTopicDialog = true },
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) { Text("🔄", fontSize = 13.sp) }
                Spacer(modifier = Modifier.width(6.dp))
            }

            OutlinedButton(
                onClick = onBackToTopics,
                modifier = Modifier.height(34.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
            ) { Text("К темам", fontSize = 12.sp) }
        }

        // Вкладки: Новые / Ошибки / Пройдено
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GrammarTabBtn(
                "📝 Новые (${queueList.size})", practiceTab == 0,
                MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer,
                Modifier.weight(1f)
            ) { switchTab(0) }
            GrammarTabBtn(
                "⚠️ Ошибки (${mistakeList.size})", practiceTab == 1,
                Color(0xFFFFEBEE), Color(0xFFC62828),
                Modifier.weight(1f)
            ) { switchTab(1) }
            GrammarTabBtn(
                "✅ Пройдено (${masteredList.size})", practiceTab == 2,
                Color(0xFFE8F5E9), Color(0xFF2E7D32),
                Modifier.weight(1f)
            ) { switchTab(2) }
        }

        if (currentItem == null) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val emptyMsg = when {
                        allKeyed.isEmpty() -> "Для этой темы пока нет упражнений — добавь подходящие слова в словарь."
                        practiceTab == 0 && mistakeList.isNotEmpty() ->
                            "🎉 Все новые задания темы пройдены! Остались задания в списке ошибок (${mistakeList.size})."
                        practiceTab == 0 ->
                            "🎉 Тема полностью пройдена! Задания не будут повторяться, пока ты не сбросишь прогресс темы."
                        practiceTab == 1 -> "🎉 В этой теме нет ошибок! Все проблемные предложения исправлены."
                        else -> "Пока нет пройденных заданий. Выполни задания во вкладке «Новые»."
                    }
                    Text(emptyMsg, fontSize = 15.sp, fontWeight = FontWeight.Medium)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (practiceTab == 0 && mistakeList.isNotEmpty()) {
                            Button(onClick = { switchTab(1) }) { Text("⚠️ Ошибки (${mistakeList.size})", fontSize = 12.sp) }
                        }
                        if (practiceTab == 0 && masteredList.isNotEmpty()) {
                            OutlinedButton(onClick = { showResetTopicDialog = true }) { Text("🔄 Повторить тему", fontSize = 12.sp) }
                        }
                        if (practiceTab == 1 && queueList.isNotEmpty()) {
                            Button(onClick = { switchTab(0) }) { Text("📝 К новым (${queueList.size})", fontSize = 12.sp) }
                        }
                    }
                }
            }
        } else {
            val currentExercise = currentItem.exercise

            // Карточка задания
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                currentExercise.badgeTitle,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        if (practiceTab == 2 && currentItem.key in masteredKeys) {
                            TextButton(
                                onClick = {
                                    onSaveProgress(masteredKeys - currentItem.key, mistakeKeys)
                                    pinnedKey = null; selectedKey = null; clearCanvas()
                                },
                                modifier = Modifier.height(26.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) { Text("↩️ В новые", fontSize = 11.sp) }
                        }
                    }

                    Text(currentExercise.russianPrompt, fontSize = 17.sp, fontWeight = FontWeight.Bold)

                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Схема: ${currentExercise.structureFormula}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (showHint) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Ответ: ${currentExercise.expectedGerman}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = { onSpeak(currentExercise.expectedGerman) },
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) { Text("🔊", fontSize = 13.sp) }
                        }
                    }
                }
            }

            // Панель инструментов
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.toggleable(drawWithFinger, role = Role.Switch) { drawWithFinger = it },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Switch(checked = drawWithFinger, onCheckedChange = null, modifier = Modifier.height(24.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Палец", style = MaterialTheme.typography.labelMedium)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            GrammarToolBtn("✏️", currentTool == ToolMode.PEN) { currentTool = ToolMode.PEN }
                            GrammarToolBtn("🧹", currentTool == ToolMode.ERASER) { currentTool = ToolMode.ERASER }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { history.undo(strokes)?.let { strokes.clear(); strokes.addAll(it) } },
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) { Text("↶", fontSize = 14.sp) }
                            OutlinedButton(
                                onClick = { history.redo(strokes)?.let { strokes.clear(); strokes.addAll(it) } },
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) { Text("↷", fontSize = 14.sp) }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Перо ${"%.1f".format(Locale.US, currentPenWidth)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Slider(value = currentPenWidth, onValueChange = { currentPenWidth = it }, valueRange = 1f..8f, modifier = Modifier.weight(1f).height(22.dp))
                        }

                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Ластик ${currentEraserWidth.toInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Slider(value = currentEraserWidth, onValueChange = { currentEraserWidth = it }, valueRange = 10f..80f, modifier = Modifier.weight(1f).height(22.dp))
                        }
                    }
                }
            }

            // Холст
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                color = MaterialTheme.colorScheme.surface
            ) {
                DrawingPanel(
                    title = "🇩🇪 Напиши ответ:",
                    bgColor = Color(0xFFE8F5E9),
                    strokes = strokes,
                    history = history,
                    recognizedText = recognizedText,
                    drawWithFinger = drawWithFinger,
                    currentTool = currentTool,
                    penColor = Color.Black,
                    penWidth = currentPenWidth,
                    eraserWidthDp = currentEraserWidth,
                    modifier = Modifier.fillMaxSize().padding(6.dp),
                    onRecognizedTextChange = { recognizedText = it }
                )
            }

            // Панель действий
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { clearCanvas() },
                    modifier = Modifier.height(40.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) { Text("🗑️", fontSize = 15.sp) }

                OutlinedButton(
                    onClick = { showHint = !showHint },
                    modifier = Modifier.height(40.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) { Text(if (showHint) "🙈" else "💡", fontSize = 15.sp) }

                Button(
                    enabled = (strokes.isNotEmpty() || recognizedText.isNotBlank()) && !isRecognizing,
                    onClick = {
                        if (strokes.isNotEmpty()) {
                            val activeRecognizer = recognizer ?: run {
                                checkResult = GrammarCheckResult(
                                    severity = ErrorSeverity.WRONG,
                                    title = "Немецкая модель не готова",
                                    matchedTarget = currentExercise.expectedGerman,
                                    wordChecks = emptyList(),
                                    errorReasons = listOf("Вернись на главный экран и дождись загрузки модели, либо введи ответ с клавиатуры.")
                                )
                                return@Button
                            }
                            isRecognizing = true
                            activeRecognizer.recognize(buildInkFromStrokes(strokes))
                                .addOnSuccessListener { result ->
                                    val text = result.candidates.firstOrNull()?.text.orEmpty()
                                    recognizedText = text
                                    applyCheckResult(currentItem, GrammarErrorAnalyzer.analyze(text, currentExercise))
                                    isRecognizing = false
                                }
                                .addOnFailureListener {
                                    isRecognizing = false
                                    checkResult = GrammarCheckResult(
                                        severity = ErrorSeverity.WRONG,
                                        title = "Ошибка распознавания",
                                        matchedTarget = currentExercise.expectedGerman,
                                        wordChecks = emptyList(),
                                        errorReasons = listOf("Проверь загрузку немецкой модели на главном экране или введи ответ вручную.")
                                    )
                                }
                        } else if (recognizedText.isNotBlank()) {
                            applyCheckResult(currentItem, GrammarErrorAnalyzer.analyze(recognizedText, currentExercise))
                        }
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) { Text(if (isRecognizing) "..." else "Проверить", fontSize = 13.sp) }

                if (checkResult != null) {
                    Button(
                        onClick = { goNext() },
                        modifier = Modifier.weight(1f).height(40.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) { Text("Дальше →", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                } else {
                    FilledTonalButton(
                        onClick = { goNext() },
                        modifier = Modifier.weight(0.85f).height(40.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) { Text("Дальше →", fontSize = 13.sp) }
                }
            }

            // Блок разбора ошибок
            val result = checkResult
            if (result != null) {
                val borderColor = when (result.severity) {
                    ErrorSeverity.PERFECT -> Color(0xFF2E7D32)
                    ErrorSeverity.ALMOST -> Color(0xFFEF6C00)
                    ErrorSeverity.WRONG -> Color(0xFFC62828)
                }
                val bgColor = when (result.severity) {
                    ErrorSeverity.PERFECT -> Color(0xFFE8F5E9)
                    ErrorSeverity.ALMOST -> Color(0xFFFFF3E0)
                    ErrorSeverity.WRONG -> Color(0xFFFFEBEE)
                }

                Card(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 195.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Column(modifier = Modifier.padding(10.dp).verticalScroll(rememberScrollState())) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(result.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = borderColor, modifier = Modifier.weight(1f))
                            FilledTonalButton(
                                onClick = { onSpeak(result.matchedTarget) },
                                modifier = Modifier.height(28.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) { Text("🔊", fontSize = 13.sp) }
                        }

                        if (progressNote.isNotEmpty()) {
                            Text(progressNote, fontSize = 11.sp, color = borderColor.copy(alpha = 0.9f))
                        }

                        if (result.wordChecks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                result.wordChecks.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (item.isCorrect) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                                    ) {
                                        Text(
                                            text = if (item.isCorrect || item.expectedWord == null) item.userWord else "${item.userWord} → ${item.expectedWord}",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (item.isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                                        )
                                    }
                                }
                            }
                        }

                        if (result.errorReasons.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = borderColor.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(5.dp))
                            result.errorReasons.forEach { reason ->
                                Text("• $reason", fontSize = 12.sp, color = Color.Black.copy(alpha = 0.85f), modifier = Modifier.padding(vertical = 1.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetTopicDialog) {
        val topicKeySet = remember(allKeyed) { allKeyed.map { it.key }.toSet() }
        AlertDialog(
            onDismissRequest = { showResetTopicDialog = false },
            title = { Text("Сбросить прогресс темы?") },
            text = {
                Text("Пройденные задания этой темы (${masteredList.size}) снова вернутся во вкладку «Новые». Прогресс других тем не изменится.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveProgress(masteredKeys - topicKeySet, mistakeKeys)
                    selectedKey = null; pinnedKey = null; showHint = false; clearCanvas()
                    showResetTopicDialog = false
                }) { Text("Вернуть в новые") }
            },
            dismissButton = {
                TextButton(onClick = { showResetTopicDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun GrammarToolBtn(icon: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        FilledTonalButton(
            onClick = onClick,
            modifier = Modifier.height(28.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
        ) { Text(icon, fontSize = 13.sp) }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.height(28.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
        ) { Text(icon, fontSize = 13.sp) }
    }
}

@Composable
private fun GrammarTabBtn(
    title: String, selected: Boolean, selectedBg: Color, selectedText: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) selectedBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = if (selected) BorderStroke(1.dp, selectedText.copy(alpha = 0.45f)) else null,
        modifier = modifier.height(32.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) selectedText else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}