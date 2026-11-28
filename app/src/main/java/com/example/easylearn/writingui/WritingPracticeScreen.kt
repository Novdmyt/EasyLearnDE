package com.example.easylearn.writingui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.DrawingHistory
import com.example.easylearn.DrawingStroke
import com.example.easylearn.ToolMode
import com.example.easylearn.audio.rememberGermanSpeaker
import com.example.easylearn.backup.PracticeProgressStore
import com.example.easylearn.dictionaryword.ConjugationRow
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper
import com.example.easylearn.viewmodel.DictionaryViewModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

private data class WritingTaskItem(
    val id: String,
    val wordId: Long,
    val promptLabel: String,
    val promptMain: String,
    val promptHint: String,
    val expectedGerman: String,
    val speakText: String,
    val listDisplay: String,
    val pronoun: String? = null
)

private enum class WritingMatchKind { EXACT, CASE_ONLY, WRONG }

private data class WritingMatchEvaluation(
    val kind: WritingMatchKind,
    val displayRecognized: String
)

private data class LetterDiffDisplay(
    val userAnnotated: AnnotatedString,
    val expectedAnnotated: AnnotatedString
)

@Composable
fun DictationScreen(
    viewModel: DictionaryViewModel,
    modelsDownloaded: Boolean,
    onBack: () -> Unit
) {
    WritingPracticeScreen(
        viewModel = viewModel,
        modelsDownloaded = modelsDownloaded,
        isDictation = true,
        onBack = onBack
    )
}

@Composable
fun WritingPracticeScreen(
    viewModel: DictionaryViewModel,
    modelsDownloaded: Boolean,
    isDictation: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val speaker = rememberGermanSpeaker()
    val allWords by viewModel.allWords.collectAsState()

    val recognizer = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("de")?.let { id ->
            val model = DigitalInkRecognitionModel.builder(id).build()
            DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build())
        }
    }
    DisposableEffect(Unit) { onDispose { recognizer?.close() } }

    var masteredIds by remember(isDictation) {
        val snap = PracticeProgressStore.loadSnapshot(context)
        mutableStateOf(if (isDictation) snap.dictationMastered else snap.writingMastered)
    }
    var mistakeIds by remember(isDictation) {
        val snap = PracticeProgressStore.loadSnapshot(context)
        mutableStateOf(if (isDictation) snap.dictationMistakes else snap.writingMistakes)
    }

    LaunchedEffect(allWords, isDictation) {
        if (allWords.isNotEmpty() && !isDictation) {
            val snapshot = PracticeProgressStore.migrateLegacyWritingIfNeeded(context, allWords)
            masteredIds = snapshot.writingMastered
            mistakeIds = snapshot.writingMistakes
        }
    }

    fun saveProgress(newMastered: Set<String>, newMistakes: Set<String>) {
        val cleanMistakes = newMistakes - newMastered
        masteredIds = newMastered
        mistakeIds = cleanMistakes
        if (isDictation) {
            PracticeProgressStore.saveDictation(context, newMastered, cleanMistakes)
        } else {
            PracticeProgressStore.saveWriting(context, newMastered, cleanMistakes)
        }
    }

    fun syncWordLearned(wordId: Long, learned: Boolean) {
        val word = allWords.firstOrNull { it.id == wordId } ?: return
        if (word.isLearned != learned) {
            viewModel.updateWord(word.copy(isLearned = learned))
        }
    }

    // 0 — Новые, 1 — Ошибки, 2 — Пройдено
    var practiceTab by rememberSaveable { mutableIntStateOf(0) }
    // 0 — Все, 1 — Сущ., 2 — Глаголы, 3 — Другие
    var wordFilterMode by rememberSaveable { mutableIntStateOf(0) }
    var includePluralNouns by rememberSaveable { mutableStateOf(true) }

    var includeInfinitiv by rememberSaveable { mutableStateOf(true) }
    var includePraesens by rememberSaveable { mutableStateOf(true) }
    var includePraeteritum by rememberSaveable { mutableStateOf(true) }
    var includePerfekt by rememberSaveable { mutableStateOf(true) }
    var includeFutur by rememberSaveable { mutableStateOf(true) }

    var includeIch by rememberSaveable { mutableStateOf(true) }
    var includeDu by rememberSaveable { mutableStateOf(true) }
    var includeEr by rememberSaveable { mutableStateOf(true) }
    var includeWir by rememberSaveable { mutableStateOf(true) }
    var includeIhr by rememberSaveable { mutableStateOf(true) }
    var includeSie by rememberSaveable { mutableStateOf(true) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }

    val allFilteredTasks = remember(
        allWords, wordFilterMode, includePluralNouns,
        includeInfinitiv, includePraesens, includePraeteritum, includePerfekt, includeFutur,
        includeIch, includeDu, includeEr, includeWir, includeIhr, includeSie, shuffleSeed
    ) {
        buildWritingTaskItems(
            allWords, wordFilterMode, includePluralNouns,
            includeInfinitiv, includePraesens, includePraeteritum, includePerfekt, includeFutur,
            includeIch, includeDu, includeEr, includeWir, includeIhr, includeSie, shuffleSeed
        )
    }

    val queueTasks = remember(allFilteredTasks, masteredIds, mistakeIds) {
        allFilteredTasks.filter { it.id !in masteredIds && it.id !in mistakeIds }
    }
    val mistakeTasks = remember(allFilteredTasks, mistakeIds) {
        allFilteredTasks.filter { it.id in mistakeIds }
    }
    val masteredTasks = remember(allFilteredTasks, masteredIds) {
        allFilteredTasks.filter { it.id in masteredIds }
    }

    val tasks = when (practiceTab) { 1 -> mistakeTasks; 2 -> masteredTasks; else -> queueTasks }

    var selectedTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var pinnedTaskId by remember { mutableStateOf<String?>(null) }
    var failedOnCurrentCard by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val selectedTask = remember(tasks, allFilteredTasks, selectedTaskId, pinnedTaskId) {
        val pinned = pinnedTaskId?.let { id -> allFilteredTasks.firstOrNull { it.id == id } }
        pinned ?: tasks.firstOrNull { it.id == selectedTaskId } ?: tasks.firstOrNull()
    }

    val strokes = remember { mutableStateListOf<DrawingStroke>() }
    val history = remember { DrawingHistory() }

    var currentTool by remember { mutableStateOf(ToolMode.PEN) }
    var drawWithFinger by rememberSaveable { mutableStateOf(false) }
    var penWidth by rememberSaveable { mutableFloatStateOf(2.5f) }

    var recognizedText by remember { mutableStateOf("") }
    var resultMessage by remember { mutableStateOf("") }
    var statusHint by remember { mutableStateOf("") }
    var letterDiff by remember { mutableStateOf<LetterDiffDisplay?>(null) }
    var showCorrectWord by remember { mutableStateOf(false) }
    // Уровни подсказки в «Диктанте»: 0 — скрыто, 1 — перевод, 2 — перевод + маска букв
    var dictationHintLevel by remember { mutableIntStateOf(0) }
    var speakTrigger by remember { mutableIntStateOf(0) }
    var isRecognizing by remember { mutableStateOf(false) }

    // Автоозвучка слова при появлении новой карточки в «Диктанте»
    LaunchedEffect(selectedTask?.id, isDictation, speakTrigger) {
        val task = selectedTask
        if (isDictation && task != null && resultMessage.isEmpty()) {
            delay(250)
            speaker.speak(task.speakText)
        }
    }

    fun resetResult() {
        recognizedText = ""; resultMessage = ""; statusHint = ""; letterDiff = null
        showCorrectWord = false; dictationHintLevel = 0
    }
    fun clearSelectionAndResult() {
        selectedTaskId = null; pinnedTaskId = null; failedOnCurrentCard = false; resetResult()
    }
    fun switchTab(newTab: Int) {
        practiceTab = newTab; strokes.clear(); clearSelectionAndResult(); speakTrigger++
    }
    fun goToNextTask() {
        val prevId = selectedTask?.id
        pinnedTaskId = null; failedOnCurrentCard = false; strokes.clear(); resetResult(); speakTrigger++
        if (tasks.isEmpty()) { selectedTaskId = null; return }
        val prevAllIdx = allFilteredTasks.indexOfFirst { it.id == prevId }
        val nextTask = if (prevAllIdx >= 0) {
            tasks.firstOrNull { t -> allFilteredTasks.indexOfFirst { it.id == t.id } > prevAllIdx } ?: tasks.first()
        } else tasks.first()
        selectedTaskId = nextTask.id
    }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Верхняя панель
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBack,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp)
            ) { Text("← Назад", fontSize = 13.sp) }

            Text(
                text = if (isDictation) "🎧 Диктант" else "✍️ Письмо",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (wordFilterMode != 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).clickable { showSettingsDialog = true }
                ) { Box(contentAlignment = Alignment.Center) { Text("⚙️", fontSize = 14.sp) } }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).clickable(enabled = tasks.size > 1) {
                        shuffleSeed++; strokes.clear(); clearSelectionAndResult()
                    }
                ) { Box(contentAlignment = Alignment.Center) { Text("🔀", fontSize = 14.sp) } }

                val allDone = allFilteredTasks.isNotEmpty() && masteredTasks.size == allFilteredTasks.size
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (allDone) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "✓ ${masteredTasks.size} / ${allFilteredTasks.size}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (allDone) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Вкладки: Новые / Ошибки / Пройдено
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            WritingTabBtn("📝 Новые (${queueTasks.size})", practiceTab == 0, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f)) { switchTab(0) }
            WritingTabBtn("⚠️ Ошибки (${mistakeTasks.size})", practiceTab == 1, Color(0xFFFFEBEE), Color(0xFFC62828), Modifier.weight(1f)) { switchTab(1) }
            WritingTabBtn("✅ Пройдено (${masteredTasks.size})", practiceTab == 2, Color(0xFFE8F5E9), Color(0xFF2E7D32), Modifier.weight(1f)) { switchTab(2) }
        }

        // Карточка задания
        if (selectedTask != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        practiceTab == 1 -> Color(0xFFFFF3E0)
                        practiceTab == 2 -> Color(0xFFE8F5E9)
                        isDictation -> Color(0xFFEDE7F6)
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDictation) "🎧 ДИКТАНТ • ${selectedTask.promptLabel}" else selectedTask.promptLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                practiceTab == 1 -> Color(0xFFE65100)
                                practiceTab == 2 -> Color(0xFF2E7D32)
                                isDictation -> Color(0xFF4527A0)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        if (isDictation) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { speaker.speak(selectedTask.speakText) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("🔊 Послушать", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }

                                FilledTonalButton(
                                    onClick = { speaker.speakSlow(selectedTask.speakText) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("🐢 Медленно", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }

                            if (!showCorrectWord) {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = { dictationHintLevel = (dictationHintLevel + 1) % 3 },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    val hintBtnText = when (dictationHintLevel) {
                                        0 -> "💡 Подсказка (перевод)"
                                        1 -> "🔤 Показать первые буквы"
                                        else -> "🙈 Скрыть подсказку"
                                    }
                                    Text(hintBtnText, fontSize = 12.sp, maxLines = 1)
                                }
                            }

                            if (dictationHintLevel >= 1 || showCorrectWord) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Перевод: ${selectedTask.promptMain}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (selectedTask.promptHint.isNotBlank()) {
                                    Text(
                                        text = selectedTask.promptHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (dictationHintLevel >= 2 && !showCorrectWord) {
                                val maskSource = if (selectedTask.pronoun != null) {
                                    "${selectedTask.pronoun.substringBefore("/")} ${selectedTask.expectedGerman}"
                                } else {
                                    selectedTask.expectedGerman
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Подсказка: ${buildWordMaskHint(maskSource)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4527A0)
                                )
                            } else if (dictationHintLevel == 0 && !showCorrectWord) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Послушай и напиши слово по-немецки на слух",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = selectedTask.promptMain,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selectedTask.promptHint.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = selectedTask.promptHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Box {
                            TextButton(
                                onClick = { menuExpanded = true },
                                enabled = tasks.isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) { Text("Список ▾", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }

                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                tasks.forEachIndexed { idx, task ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (isDictation) "🎧 Слово #${idx + 1} (${task.promptLabel})"
                                                else task.listDisplay
                                            )
                                        },
                                        onClick = {
                                            selectedTaskId = task.id; pinnedTaskId = null; failedOnCurrentCard = false
                                            menuExpanded = false; strokes.clear(); resetResult()
                                        }
                                    )
                                }
                            }
                        }

                        if (practiceTab == 2 && selectedTask.id in masteredIds) {
                            TextButton(
                                onClick = {
                                    saveProgress(masteredIds - selectedTask.id, mistakeIds)
                                    if (!isDictation) syncWordLearned(selectedTask.wordId, false)
                                    strokes.clear(); clearSelectionAndResult()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(28.dp)
                            ) { Text("↩️ В новые", fontSize = 11.sp) }
                        }
                    }
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val emptyText = when {
                        allWords.isEmpty() -> "Словарь пока пуст. Добавь немецкие слова на главном экране."
                        allFilteredTasks.isEmpty() -> "По текущим настройкам заданий нет. Проверь фильтр в ⚙️."
                        practiceTab == 0 && mistakeTasks.isNotEmpty() -> "🎉 Все новые слова пройдены! Остались слова в списке ошибок (${mistakeTasks.size})."
                        practiceTab == 0 -> "🎉 Все слова написаны правильно! Они не будут повторяться без твоего желания."
                        practiceTab == 1 -> "🎉 Список ошибок пуст! Все проблемные слова исправлены."
                        else -> "Пока нет пройденных слов. Напиши слова правильно во вкладке «Новые»."
                    }
                    Text(emptyText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (practiceTab == 0 && mistakeTasks.isNotEmpty()) {
                            Button(onClick = { switchTab(1) }) { Text("⚠️ Ошибки (${mistakeTasks.size})", fontSize = 12.sp) }
                        }
                        if (practiceTab == 0 && masteredTasks.isNotEmpty()) {
                            OutlinedButton(onClick = { showResetConfirmDialog = true }) { Text("🔄 Повторить пройденные", fontSize = 12.sp) }
                        }
                        if (practiceTab == 1 && queueTasks.isNotEmpty()) {
                            Button(onClick = { switchTab(0) }) { Text("📝 К новым (${queueTasks.size})", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }

        // Панель инструментов
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(modifier = Modifier.padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            WritingToolPill("✏️ Перо", currentTool == ToolMode.PEN) { currentTool = ToolMode.PEN }
                            WritingToolPill("🧹 Ластик", currentTool == ToolMode.ERASER) { currentTool = ToolMode.ERASER }
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WritingSquareBtn("↶") { history.undo(strokes)?.let { strokes.clear(); strokes.addAll(it) }; resetResult() }
                        WritingSquareBtn("↷") { history.redo(strokes)?.let { strokes.clear(); strokes.addAll(it) }; resetResult() }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier.toggleable(drawWithFinger, role = Role.Switch) { drawWithFinger = it }.padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(checked = drawWithFinger, onCheckedChange = null, modifier = Modifier.height(26.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Палец", style = MaterialTheme.typography.labelMedium)
                    }
                    Text(
                        text = "Перо ${String.format(Locale.US, "%.1f", penWidth)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(value = penWidth, onValueChange = { penWidth = it }, valueRange = 1f..8f, modifier = Modifier.weight(1f).height(26.dp))
                }
            }
        }

        // Холст
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = Color(0xFFFFFDF5)
        ) {
            DrawingPanel(
                title = "", bgColor = Color(0xFFFFFDF5),
                strokes = strokes, history = history, recognizedText = "",
                drawWithFinger = drawWithFinger, currentTool = currentTool,
                penColor = Color.Black, penWidth = penWidth, eraserWidthDp = 30f,
                showRecognitionField = false,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
            )
        }

        // Карточка результата с подсветкой неправильных букв
        if (resultMessage.isNotEmpty()) {
            val isSuccess = resultMessage.startsWith("Правильно")
            val isAlmost = resultMessage.startsWith("Почти правильно")
            val containerColor = when { isSuccess -> Color(0xFFE8F5E9); isAlmost -> Color(0xFFFFF8E1); else -> Color(0xFFFFEBEE) }
            val titleColor = when { isSuccess -> Color(0xFF2E7D32); isAlmost -> Color(0xFFE65100); else -> Color(0xFFC62828) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = containerColor)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(resultMessage, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = titleColor)
                    if (statusHint.isNotEmpty()) {
                        Text(statusHint, style = MaterialTheme.typography.labelSmall, color = titleColor.copy(alpha = 0.85f))
                    }

                    val diff = letterDiff
                    if (diff != null && !isSuccess) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Распознано: ", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            Text(diff.userAnnotated, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    } else if (recognizedText.isNotEmpty()) {
                        Text("Распознано: $recognizedText", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                    }

                    if (showCorrectWord && selectedTask != null) {
                        val displayAnswer = if (selectedTask.pronoun != null) "${selectedTask.pronoun} ${selectedTask.expectedGerman}" else selectedTask.expectedGerman
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            if (diff != null && !isSuccess) {
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Правильно: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.Black)
                                    Text(diff.expectedAnnotated, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Text("Правильно: $displayAnswer", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.Black, modifier = Modifier.weight(1f))
                            }
                            IconButton(onClick = { speaker.speak(selectedTask.speakText) }, modifier = Modifier.size(30.dp)) {
                                Text("🔊", fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }

        // Нижняя панель действий
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = {
                    if (strokes.isNotEmpty()) { history.saveState(history.createSnapshot(strokes)); strokes.clear() }
                    resetResult()
                },
                modifier = Modifier.height(44.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) { Text("🗑️") }

            Button(
                onClick = {
                    val task = selectedTask ?: run { resultMessage = "Сначала выбери задание."; return@Button }
                    if (strokes.isEmpty()) { resultMessage = "Сначала напиши слово."; return@Button }
                    if (!modelsDownloaded) { resultMessage = "Модели распознавания ещё загружаются."; return@Button }
                    if (isRecognizing) return@Button
                    val activeRecognizer = recognizer ?: run { resultMessage = "Немецкая модель не найдена."; return@Button }

                    isRecognizing = true
                    recognizedText = ""; resultMessage = "Распознавание..."; statusHint = ""; letterDiff = null; showCorrectWord = false

                    activeRecognizer.recognize(buildInkFromStrokes(strokes))
                        .addOnSuccessListener { result ->
                            val rawCandidates = result.candidates.map { it.text.trim() }.filter { it.isNotEmpty() }
                            val eval = evaluateWritingCandidates(rawCandidates, task.expectedGerman, task.pronoun)
                            recognizedText = eval.displayRecognized
                            pinnedTaskId = task.id

                            when (eval.kind) {
                                WritingMatchKind.EXACT -> {
                                    letterDiff = null
                                    if (failedOnCurrentCard) {
                                        resultMessage = "Правильно! Ошибка исправлена."
                                        statusHint = "Останется в «⚠️ Ошибки» — уйдёт в «✅ Пройдено» после повторения."
                                        saveProgress(masteredIds - task.id, mistakeIds + task.id)
                                    } else {
                                        val newMastered = masteredIds + task.id
                                        saveProgress(newMastered, mistakeIds - task.id)
                                        val wordTasks = allFilteredTasks.filter { it.wordId == task.wordId }
                                        val allDoneForWord = wordTasks.isNotEmpty() && wordTasks.all { it.id in newMastered }
                                        if (!isDictation && allDoneForWord) syncWordLearned(task.wordId, true)

                                        resultMessage = "Правильно! Отличная работа!"
                                        statusHint = when {
                                            !isDictation && task.id in mistakeIds && allDoneForWord -> "Повторение пройдено — отмечено «Выучено» в словаре."
                                            !isDictation && allDoneForWord -> "Перенесено в «✅ Пройдено» и отмечено «Выучено» в словаре."
                                            task.id in mistakeIds -> "Повторение пройдено — перенесено в «✅ Пройдено»."
                                            else -> "Перенесено в «✅ Пройдено» — больше не появится без твоего желания."
                                        }
                                    }
                                }
                                WritingMatchKind.CASE_ONLY -> {
                                    failedOnCurrentCard = true
                                    letterDiff = buildLetterDiffDisplay(eval.displayRecognized, task.expectedGerman, task.pronoun)
                                    resultMessage = "Почти правильно! Проверь заглавные буквы."
                                    statusHint = "Добавлено в список «⚠️ Ошибки» для повторения."
                                    saveProgress(masteredIds - task.id, mistakeIds + task.id)
                                    if (!isDictation) syncWordLearned(task.wordId, false)
                                }
                                WritingMatchKind.WRONG -> {
                                    failedOnCurrentCard = true
                                    letterDiff = buildLetterDiffDisplay(eval.displayRecognized, task.expectedGerman, task.pronoun)
                                    resultMessage = "Есть ошибка — проблемные буквы подсвечены."
                                    statusHint = "Добавлено в список «⚠️ Ошибки» для повторения."
                                    saveProgress(masteredIds - task.id, mistakeIds + task.id)
                                    if (!isDictation) syncWordLearned(task.wordId, false)
                                }
                            }
                            showCorrectWord = true
                            isRecognizing = false
                        }
                        .addOnFailureListener { e ->
                            resultMessage = "Ошибка распознавания: ${e.localizedMessage}"
                            statusHint = ""; letterDiff = null; isRecognizing = false
                        }
                },
                modifier = Modifier.weight(1f).height(44.dp),
                enabled = !isRecognizing && selectedTask != null
            ) { Text(if (isRecognizing) "Проверка..." else "🔍 Проверить", fontWeight = FontWeight.SemiBold) }

            FilledTonalButton(
                onClick = { goToNextTask() },
                modifier = Modifier.height(44.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                enabled = tasks.isNotEmpty() || pinnedTaskId != null
            ) { Text("Дальше →", fontWeight = FontWeight.Medium) }
        }
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text(if (isDictation) "Вернуть пройденные в диктанте?" else "Вернуть пройденные слова?") },
            text = { Text("Все пройденные слова (${masteredIds.size}) снова появятся во вкладке «Новые». Список «Ошибки» останется нетронутым.") },
            confirmButton = {
                TextButton(onClick = {
                    saveProgress(emptySet(), mistakeIds)
                    strokes.clear(); clearSelectionAndResult(); showResetConfirmDialog = false
                }) { Text("Вернуть в новые") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirmDialog = false }) { Text("Отмена") } }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text(if (isDictation) "Настройки диктанта" else "Настройки тренировки") },
            text = {
                Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isDictation) "Прогресс диктанта:" else "Прогресс письма:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Пройдено: ${masteredIds.size} • В ошибках: ${mistakeIds.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showSettingsDialog = false; showResetConfirmDialog = true },
                            enabled = masteredIds.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) { Text("🔄 Сброс пройденных", fontSize = 11.sp, maxLines = 1) }

                        OutlinedButton(
                            onClick = {
                                saveProgress(masteredIds, emptySet())
                                if (practiceTab == 1) { strokes.clear(); clearSelectionAndResult() }
                            },
                            enabled = mistakeIds.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) { Text("🧹 Очистить ошибки", fontSize = 11.sp, maxLines = 1) }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Какие слова тренировать:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    listOf(listOf(0 to "Все", 1 to "Существительные"), listOf(2 to "Глаголы", 3 to "Другие")).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (mode, label) ->
                                FilterChip(
                                    selected = wordFilterMode == mode,
                                    onClick = { wordFilterMode = mode; clearSelectionAndResult() },
                                    label = { Text(label, fontSize = 12.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (wordFilterMode == 0 || wordFilterMode == 1) {
                        WritingVerbCheckbox("Множественное число (Pl.)", includePluralNouns) {
                            includePluralNouns = it; clearSelectionAndResult()
                        }
                    }

                    if (wordFilterMode == 0 || wordFilterMode == 2) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Времена глаголов:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        WritingVerbCheckbox("Infinitiv (инфинитив)", includeInfinitiv) { includeInfinitiv = it; clearSelectionAndResult() }
                        WritingVerbCheckbox("Präsens (настоящее)", includePraesens) { includePraesens = it; clearSelectionAndResult() }
                        WritingVerbCheckbox("Präteritum (прошедшее)", includePraeteritum) { includePraeteritum = it; clearSelectionAndResult() }
                        WritingVerbCheckbox("Perfekt (разг. прошедшее)", includePerfekt) { includePerfekt = it; clearSelectionAndResult() }
                        WritingVerbCheckbox("Futur I (будущее)", includeFutur) { includeFutur = it; clearSelectionAndResult() }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Лица (местоимения):", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WritingPronounChip("ich", includeIch, Modifier.weight(1f)) { includeIch = !includeIch; clearSelectionAndResult() }
                            WritingPronounChip("du", includeDu, Modifier.weight(1f)) { includeDu = !includeDu; clearSelectionAndResult() }
                            WritingPronounChip("er/sie", includeEr, Modifier.weight(1f)) { includeEr = !includeEr; clearSelectionAndResult() }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WritingPronounChip("wir", includeWir, Modifier.weight(1f)) { includeWir = !includeWir; clearSelectionAndResult() }
                            WritingPronounChip("ihr", includeIhr, Modifier.weight(1f)) { includeIhr = !includeIhr; clearSelectionAndResult() }
                            WritingPronounChip("sie/Sie", includeSie, Modifier.weight(1f)) { includeSie = !includeSie; clearSelectionAndResult() }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSettingsDialog = false }) { Text("Готово") } }
        )
    }
}

private fun buildWordMaskHint(text: String): String {
    return text.trim().split(Regex("\\s+")).joinToString("   ") { token ->
        if (token.length <= 1) token
        else token.first() + "_".repeat(token.length - 1)
    }
}

private fun cleanWritingPunctuation(text: String): String =
    text.trim().replace(Regex("[.,!?;:'\"«»„“”()\\[\\]]"), "").trim('-', '–', '—', '_', ' ').replace(Regex("\\s+"), " ")

private fun normalizeForWritingCheck(text: String): String =
    cleanWritingPunctuation(text).replace(" ", "")

private fun evaluateWritingCandidates(
    candidates: List<String>,
    expectedGerman: String,
    pronoun: String?
): WritingMatchEvaluation {
    val top = candidates.take(5)
    if (top.isEmpty()) return WritingMatchEvaluation(WritingMatchKind.WRONG, "")

    val cleanExp = cleanWritingPunctuation(expectedGerman)
    val standardVariants = linkedSetOf<String>()
    val ocrVariants = linkedSetOf<String>()

    fun addStd(v: String) { normalizeForWritingCheck(v).takeIf { it.isNotEmpty() }?.let { standardVariants.add(it) } }
    fun addOcr(v: String) { normalizeForWritingCheck(v).takeIf { it.isNotEmpty() }?.let { ocrVariants.add(it) } }

    addStd(cleanExp)
    Regex("^(der|die|das)\\s+(.+)$", RegexOption.IGNORE_CASE).find(cleanExp)?.let { m ->
        val art = m.groupValues[1].lowercase()
        val rest = m.groupValues[2]
        val capArt = art.replaceFirstChar { it.uppercaseChar() }
        addStd("$art $rest"); addStd("$capArt $rest")
        if (art == "der") { addOcr("dere $rest"); addOcr("Dere $rest") }
    }
    pronoun?.split("/")?.forEach { p ->
        val cp = p.trim()
        if (cp.isNotEmpty()) {
            addStd("$cp $cleanExp")
            addStd("${cp.replaceFirstChar { it.uppercaseChar() }} $cleanExp")
        }
    }

    top.firstOrNull { normalizeForWritingCheck(it) in standardVariants }?.let { return WritingMatchEvaluation(WritingMatchKind.EXACT, it) }
    top.firstOrNull { normalizeForWritingCheck(it) in ocrVariants }?.let { return WritingMatchEvaluation(WritingMatchKind.EXACT, it) }

    val allVariants = standardVariants + ocrVariants
    top.firstOrNull { cand ->
        val norm = normalizeForWritingCheck(cand)
        norm.isNotEmpty() && allVariants.any { it.equals(norm, ignoreCase = true) }
    }?.let { return WritingMatchEvaluation(WritingMatchKind.CASE_ONLY, it) }

    return WritingMatchEvaluation(WritingMatchKind.WRONG, top.first())
}

private fun buildLetterDiffDisplay(recognized: String, expectedGerman: String, pronoun: String?): LetterDiffDisplay {
    val user = cleanWritingPunctuation(recognized)
    val cleanExp = cleanWritingPunctuation(expectedGerman)

    val targets = buildList {
        add(cleanExp)
        Regex("^(der|die|das)\\s+(.+)$", RegexOption.IGNORE_CASE).find(cleanExp)?.let { m ->
            add("${m.groupValues[1].lowercase().replaceFirstChar { it.uppercaseChar() }} ${m.groupValues[2]}")
        }
        pronoun?.split("/")?.forEach { p ->
            val cp = p.trim()
            if (cp.isNotEmpty()) {
                add("$cp $cleanExp")
                add("${cp.replaceFirstChar { it.uppercaseChar() }} $cleanExp")
            }
        }
    }

    val bestTarget = targets.minByOrNull { weightedEditDistance(user, it) } ?: cleanExp
    val m = user.length; val n = bestTarget.length
    val dp = Array(m + 1) { IntArray(n + 1) }
    val op = Array(m + 1) { IntArray(n + 1) } // 1=diag, 2=del(user), 3=ins(expected)
    for (i in 1..m) { dp[i][0] = i * 2; op[i][0] = 2 }
    for (j in 1..n) { dp[0][j] = j * 2; op[0][j] = 3 }

    for (i in 1..m) {
        for (j in 1..n) {
            val uc = user[i - 1]; val ec = bestTarget[j - 1]
            val sub = when { uc == ec -> 0; uc.equals(ec, ignoreCase = true) -> 1; else -> 2 }
            val diag = dp[i - 1][j - 1] + sub; val up = dp[i - 1][j] + 2; val left = dp[i][j - 1] + 2
            var best = diag; var chosen = 1
            if (up < best) { best = up; chosen = 2 }
            if (left < best) { best = left; chosen = 3 }
            dp[i][j] = best; op[i][j] = chosen
        }
    }

    // 0=OK, 1=CASE, 2=ERR
    val userMarks = mutableListOf<Pair<Char, Int>>()
    val expMarks = mutableListOf<Pair<Char, Int>>()
    var i = m; var j = n
    while (i > 0 || j > 0) {
        when (op[i][j]) {
            1 -> {
                val uc = user[i - 1]; val ec = bestTarget[j - 1]
                val mark = when { uc == ec -> 0; uc.equals(ec, ignoreCase = true) -> 1; else -> 2 }
                userMarks.add(uc to mark); expMarks.add(ec to mark); i--; j--
            }
            2 -> { userMarks.add(user[i - 1] to 2); i-- }
            else -> { expMarks.add(bestTarget[j - 1] to 2); j-- }
        }
    }
    userMarks.reverse(); expMarks.reverse()

    val userAnnotated = buildAnnotatedString {
        userMarks.forEach { (ch, mark) ->
            when (mark) {
                0 -> withStyle(SpanStyle(color = Color(0xFF2E7D32))) { append(ch) }
                1 -> withStyle(SpanStyle(color = Color(0xFFE65100), background = Color(0xFFFFE0B2), fontWeight = FontWeight.ExtraBold)) { append(ch) }
                else -> withStyle(SpanStyle(color = Color(0xFFB71C1C), background = Color(0xFFFFCDD2), fontWeight = FontWeight.ExtraBold, textDecoration = TextDecoration.Underline)) { append(ch) }
            }
        }
    }
    val expectedAnnotated = buildAnnotatedString {
        expMarks.forEach { (ch, mark) ->
            when (mark) {
                0 -> withStyle(SpanStyle(color = Color.Black)) { append(ch) }
                1 -> withStyle(SpanStyle(color = Color(0xFFE65100), background = Color(0xFFFFE0B2), fontWeight = FontWeight.ExtraBold)) { append(ch) }
                else -> withStyle(SpanStyle(color = Color(0xFF1B5E20), background = Color(0xFFC8E6C9), fontWeight = FontWeight.ExtraBold)) { append(ch) }
            }
        }
    }
    return LetterDiffDisplay(userAnnotated, expectedAnnotated)
}

private fun weightedEditDistance(a: String, b: String): Int {
    val m = a.length; val n = b.length
    val dp = Array(m + 1) { IntArray(n + 1) }
    for (i in 0..m) dp[i][0] = i * 2
    for (j in 0..n) dp[0][j] = j * 2
    for (i in 1..m) {
        for (j in 1..n) {
            val sub = when { a[i - 1] == b[j - 1] -> 0; a[i - 1].equals(b[j - 1], ignoreCase = true) -> 1; else -> 2 }
            dp[i][j] = minOf(dp[i - 1][j - 1] + sub, dp[i - 1][j] + 2, dp[i][j - 1] + 2)
        }
    }
    return dp[m][n]
}

private fun isPluralWord(word: DictionaryWord): Boolean {
    if (word.isPlural) return true
    val type = word.wordType.trim().uppercase()
    if (type == "PLURAL" || type == "NOUN_PLURAL") return true
    val art = word.article?.trim()?.lowercase().orEmpty()
    return art.contains("pl") || art.contains("мн")
}

private fun buildWritingTaskItems(
    allWords: List<DictionaryWord>, wordFilterMode: Int, includePluralNouns: Boolean,
    includeInfinitiv: Boolean, includePraesens: Boolean, includePraeteritum: Boolean, includePerfekt: Boolean, includeFutur: Boolean,
    includeIch: Boolean, includeDu: Boolean, includeEr: Boolean, includeWir: Boolean, includeIhr: Boolean, includeSie: Boolean,
    shuffleSeed: Int
): List<WritingTaskItem> {
    fun isPronounEnabled(p: String) = when (p) {
        "ich" -> includeIch; "du" -> includeDu; "er/sie/es" -> includeEr
        "wir" -> includeWir; "ihr" -> includeIhr; "sie/Sie" -> includeSie; else -> true
    }
    fun speakableForm(row: ConjugationRow): String {
        val clean = when (row.pronoun) { "er/sie/es" -> "er"; "sie/Sie" -> "sie"; else -> row.pronoun }
        return "$clean ${row.form}"
    }

    val result = mutableListOf<WritingTaskItem>()
    allWords.forEach { word ->
        val isPluralNoun = isPluralWord(word)
        val isNoun = word.wordType.equals("NOUN", ignoreCase = true) || isPluralNoun
        val isVerb = word.wordType.equals("VERB", ignoreCase = true)
        val isOther = !isNoun && !isVerb
        val matches = when (wordFilterMode) {
            1 -> isNoun && (!isPluralNoun || includePluralNouns)
            2 -> isVerb
            3 -> isOther
            else -> !isPluralNoun || includePluralNouns
        }
        if (!matches) return@forEach

        if (isVerb) {
            if (includeInfinitiv) {
                val inf = word.germanWord.trim()
                result.add(WritingTaskItem(PracticeProgressStore.writingTaskKey(word, "INF"), word.id, "ГЛАГОЛ • INFINITIV", word.translation, "", inf, inf, "${word.translation} (Inf.) — $inf"))
            }
            val conj = GermanVerbHelper.conjugateAll(word)
            fun addRows(code: String, label: String, shortLabel: String, rows: List<ConjugationRow>) {
                rows.filter { isPronounEnabled(it.pronoun) && it.form.isNotBlank() }.forEach { row ->
                    result.add(WritingTaskItem(PracticeProgressStore.writingTaskKey(word, "${code}_${row.pronoun}"), word.id, "ГЛАГОЛ • $label • ${row.pronoun}", "${row.pronoun} — ${word.translation}", "Инфинитив: ${word.germanWord}", row.form.trim(), speakableForm(row), "${word.translation} ($shortLabel, ${row.pronoun}) — ${row.form}", row.pronoun))
                }
            }
            if (includePraesens) addRows("PRAES", "PRÄSENS", "Präs.", conj.praesens)
            if (includePraeteritum) addRows("PRAET", "PRÄTERITUM", "Prät.", conj.praeteritum)
            if (includePerfekt) addRows("PERF", "PERFEKT", "Perf.", conj.perfekt)
            if (includeFutur) addRows("FUT", "FUTUR I", "Futur", conj.futur)
        } else {
            val cleanWord = word.germanWord.trim()
            val hasLeadingArticle = Regex("^(der|die|das)\\s+", RegexOption.IGNORE_CASE).containsMatchIn(cleanWord)
            val rawArticle = if (isPluralNoun) {
                "die"
            } else {
                word.article?.trim()?.takeIf { it.isNotBlank() }?.let { art ->
                    Regex("^(der|die|das)", RegexOption.IGNORE_CASE).find(art)?.value?.lowercase() ?: art
                }
            }
            val expected = if (hasLeadingArticle) {
                cleanWord
            } else {
                listOfNotNull(rawArticle, cleanWord).joinToString(" ").trim()
            }
            val label = when {
                isPluralNoun -> "СУЩЕСТВИТЕЛЬНОЕ • МН. Ч."
                isNoun -> "СУЩЕСТВИТЕЛЬНОЕ"
                else -> "НАПИШИ ПО-НЕМЕЦКИ"
            }
            val hint = if (isPluralNoun) "Множественное число (Pl.)" else ""
            val listDisplay = if (isPluralNoun) "${word.translation} (Pl.) — $expected" else "${word.translation} — $expected"
            val taskKey = if (isPluralNoun && !word.isPlural) {
                PracticeProgressStore.writingTaskKey(word.copy(wordType = "NOUN", isPlural = true, article = "die"), "WORD")
            } else {
                PracticeProgressStore.writingTaskKey(word, "WORD")
            }
            result.add(WritingTaskItem(taskKey, word.id, label, word.translation, hint, expected, expected, listDisplay))
        }
    }
    return if (shuffleSeed > 0) result.shuffled(Random(shuffleSeed)) else result
}

@Composable
private fun WritingTabBtn(title: String, selected: Boolean, selectedBg: Color, selectedText: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) selectedBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = if (selected) BorderStroke(1.dp, selectedText.copy(alpha = 0.45f)) else null,
        modifier = modifier.height(32.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) selectedText else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WritingToolPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
    }
}

@Composable
private fun WritingSquareBtn(icon: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)
    ) { Box(contentAlignment = Alignment.Center) { Text(icon, fontSize = 16.sp) } }
}

@Composable
private fun WritingPronounChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label, fontSize = 12.sp, maxLines = 1) }, modifier = modifier)
}

@Composable
private fun WritingVerbCheckbox(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { onCheckedChange(!checked) }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.size(34.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 14.sp)
    }
}