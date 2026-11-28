package com.example.easylearn.dictionaryui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.audio.rememberGermanSpeaker
import com.example.easylearn.backup.DictionaryBackupManager
import com.example.easylearn.backup.PracticeProgressStore
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper
import com.example.easylearn.viewmodel.DictionaryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DictionaryScreen(
    viewModel: DictionaryViewModel
) {
    val context = LocalContext.current
    val speaker = rememberGermanSpeaker()
    val scope = rememberCoroutineScope()

    val words by viewModel.displayedWords.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val learnedFilter by viewModel.learnedFilter.collectAsState()
    val allWords by viewModel.allWords.collectAsState()

    val learnedCount = allWords.count { it.isLearned }

    val progress = if (allWords.isNotEmpty()) {
        learnedCount.toFloat() / allWords.size.toFloat()
    } else {
        0f
    }

    var editingWord by remember { mutableStateOf<DictionaryWord?>(null) }
    var wordToDelete by remember { mutableStateOf<DictionaryWord?>(null) }
    var conjugationWord by remember { mutableStateOf<DictionaryWord?>(null) }

    // Экспорт словаря и прогресса тренировок в JSON-файл в фоновом потоке
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val wordsSnapshot = allWords
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val practiceProgress = PracticeProgressStore.migrateLegacyWritingIfNeeded(
                            context,
                            wordsSnapshot
                        )
                        val json = DictionaryBackupManager.exportToJson(
                            words = wordsSnapshot,
                            progress = practiceProgress
                        )
                        DictionaryBackupManager.writeTextToUri(context, uri, json)
                    }
                    Toast.makeText(
                        context,
                        "Экспортировано слов: ${wordsSnapshot.size} (с прогрессом)",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Ошибка экспорта: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Импорт словаря и прогресса тренировок из JSON-файла в фоновом потоке
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val backupData = withContext(Dispatchers.IO) {
                        val json = DictionaryBackupManager.readTextFromUri(context, uri)
                        val parsed = DictionaryBackupManager.importBackupFromJson(json)
                        parsed.progress?.let { PracticeProgressStore.mergeSnapshot(context, it) }
                        parsed
                    }
                    val progressRestored = backupData.progress != null && !backupData.progress.isEmpty
                    viewModel.importWords(backupData.words) { added, skipped ->
                        val suffix = if (progressRestored) " • прогресс восстановлен" else ""
                        Toast.makeText(
                            context,
                            "Добавлено: $added, пропущено дубликатов: $skipped$suffix",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Ошибка импорта: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // =============================================
        // КОМПАКТНАЯ ШАПКА + ПРОГРЕСС + БЭКАП
        // =============================================

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "📚 Мой словарь",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "$learnedCount / ${allWords.size} (${(progress * 100).toInt()}%)",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (allWords.isEmpty()) {
                                    Toast.makeText(
                                        context,
                                        "Словарь пуст, нечего экспортировать",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    exportLauncher.launch("easylearn_backup.json")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("💾 Экспорт", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                importLauncher.launch(
                                    arrayOf("application/json", "text/plain", "*/*")
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("📂 Импорт", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // =============================================
        // ПОИСК
        // =============================================

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Поиск: Haus или Дом") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dictionary_search_field"),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Text("✕")
                        }
                    }
                }
            )
        }

        // =============================================
        // ФИЛЬТРЫ + СЧЁТЧИК НАЙДЕННЫХ
        // =============================================

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = learnedFilter == null,
                        onClick = { viewModel.setLearnedFilter(null) },
                        label = { Text("Все", fontSize = 13.sp) }
                    )

                    FilterChip(
                        selected = learnedFilter == true,
                        onClick = { viewModel.setLearnedFilter(true) },
                        label = { Text("✓ Выученные", fontSize = 13.sp) }
                    )

                    FilterChip(
                        selected = learnedFilter == false,
                        onClick = { viewModel.setLearnedFilter(false) },
                        label = { Text("В процессе", fontSize = 13.sp) }
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${words.size}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // =============================================
        // СПИСОК СЛОВ
        // =============================================

        if (words.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "📖", fontSize = 32.sp)

                        Text(
                            text = when {
                                allWords.isEmpty() ->
                                    "Пока нет сохранённых слов."
                                searchQuery.isNotBlank() ->
                                    "Ничего не найдено."
                                learnedFilter == true ->
                                    "Пока нет выученных слов."
                                learnedFilter == false ->
                                    "Все слова уже выучены!"
                                else ->
                                    "Слова не найдены."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            items(
                items = words,
                key = { it.id }
            ) { word ->
                DictionaryWordCard(
                    word = word,
                    onSpeak = { textToSpeak -> speaker.speak(textToSpeak) },
                    onToggleLearned = { viewModel.toggleLearned(word) },
                    onDelete = { wordToDelete = word },
                    onEdit = { editingWord = word },
                    onShowConjugation = { conjugationWord = word }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // =============================================
    // ОКНО РЕДАКТИРОВАНИЯ
    // =============================================

    editingWord?.let { word ->
        EditDictionaryWordDialog(
            word = word,
            onDismiss = { editingWord = null },
            onSave = { updatedWord ->
                viewModel.updateWord(updatedWord)
                editingWord = null
            }
        )
    }

    // =============================================
    // ПОДТВЕРЖДЕНИЕ УДАЛЕНИЯ
    // =============================================

    wordToDelete?.let { word ->
        val displayArticle = if (word.isPlural) {
            "die (Pl.)"
        } else {
            word.article?.takeIf { it.isNotBlank() }
        }
        val displayWord = listOfNotNull(
            displayArticle,
            word.germanWord
        ).joinToString(" ")

        AlertDialog(
            onDismissRequest = { wordToDelete = null },
            title = { Text("Удалить слово?") },
            text = { Text("$displayWord — ${word.translation}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteWord(word)
                        wordToDelete = null
                    }
                ) {
                    Text(
                        text = "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { wordToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    // =============================================
    // ТАБЛИЦА СПРЯЖЕНИЯ ГЛАГОЛА (ВСЕ ЛИЦА)
    // =============================================

    conjugationWord?.let { word ->
        VerbConjugationDialog(
            word = word,
            onSpeak = { speaker.speak(it) },
            onDismiss = { conjugationWord = null }
        )
    }
}

// =============================================
// КАРТОЧКА СЛОВА
// =============================================

@Composable
private fun DictionaryWordCard(
    word: DictionaryWord,
    onSpeak: (String) -> Unit,
    onToggleLearned: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onShowConjugation: () -> Unit
) {
    val article = if (word.isPlural) {
        "die"
    } else {
        word.article?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
    }
    val articleLabel = if (word.isPlural) "die (Pl.)" else article
    val fullGermanWord = if (article != null) "$article ${word.germanWord}" else word.germanWord

    val (articleBg, articleTextColor) = when {
        word.isPlural -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        article == "der" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        article == "die" -> Color(0xFFFCE4EC) to Color(0xFFC2185B)
        article == "das" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    val hasVerbForms = word.wordType == "VERB" && (
            word.verbPraesens.isNotBlank() ||
                    word.verbPraeteritum.isNotBlank() ||
                    word.verbPerfekt.isNotBlank()
            )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (word.isLearned) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (articleLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = articleBg
                    ) {
                        Text(
                            text = articleLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = articleTextColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (word.wordType == "VERB") {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEDE7F6)
                    ) {
                        Text(
                            text = "verb",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF512DA8)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Text(
                    text = word.germanWord,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { onSpeak(fullGermanWord) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Text(text = "🔊", fontSize = 18.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = word.translation,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = when {
                        word.wordType == "NOUN" && word.isPlural -> "сущ. (мн.)"
                        word.wordType == "NOUN" -> "сущ."
                        word.wordType == "VERB" -> "глаг."
                        else -> "другое"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (hasVerbForms) {
                val futurForm = GermanVerbHelper.buildFutur(word.germanWord)
                val formsToSpeak = listOf(
                    word.germanWord,
                    word.verbPraesens,
                    word.verbPraeteritum,
                    word.verbPerfekt
                ).filter { it.isNotBlank() }.joinToString(", ")

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF3E5F5).copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (word.verbPraesens.isNotBlank()) {
                                Text(
                                    text = "Präsens (er/sie): ${word.verbPraesens}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF311B92)
                                )
                            }
                            if (word.verbPraeteritum.isNotBlank()) {
                                Text(
                                    text = "Präteritum: ${word.verbPraeteritum}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF311B92)
                                )
                            }
                            if (word.verbPerfekt.isNotBlank()) {
                                Text(
                                    text = "Perfekt: ${word.verbPerfekt}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF311B92)
                                )
                            }
                            if (futurForm.isNotBlank()) {
                                Text(
                                    text = "Futur I: $futurForm",
                                    fontSize = 12.sp,
                                    color = Color(0xFF5E35B1)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onSpeak(formsToSpeak) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text(text = "🔊", fontSize = 15.sp)
                        }
                    }
                }
            }

            if (word.exampleGerman.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = word.exampleGerman,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (word.exampleRussian.isNotBlank()) {
                                Text(
                                    text = word.exampleRussian,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onSpeak(word.exampleGerman) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text(text = "🔊", fontSize = 15.sp)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleLearned() }
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = word.isLearned,
                        onCheckedChange = { onToggleLearned() },
                        modifier = Modifier.size(34.dp)
                    )

                    Text(
                        text = if (word.isLearned) "Выучено" else "В изучении",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (word.isLearned) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (word.wordType == "VERB") {
                        IconButton(
                            onClick = onShowConjugation,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Text(text = "📋", fontSize = 16.sp)
                        }
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text(text = "✏️", fontSize = 16.sp)
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text(text = "🗑️", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

// =============================================
// ОКНО РЕДАКТИРОВАНИЯ
// =============================================

@Composable
private fun EditDictionaryWordDialog(
    word: DictionaryWord,
    onDismiss: () -> Unit,
    onSave: (DictionaryWord) -> Unit
) {
    var germanWord by remember(word.id) { mutableStateOf(word.germanWord) }
    var translation by remember(word.id) { mutableStateOf(word.translation) }
    var selectedArticle by remember(word.id) { mutableStateOf(word.article) }
    var isPlural by remember(word.id) { mutableStateOf(word.isPlural) }
    var selectedWordType by remember(word.id) { mutableStateOf(word.wordType) }
    var verbPraesens by remember(word.id) { mutableStateOf(word.verbPraesens) }
    var verbPraeteritum by remember(word.id) { mutableStateOf(word.verbPraeteritum) }
    var verbPerfekt by remember(word.id) { mutableStateOf(word.verbPerfekt) }
    var exampleGerman by remember(word.id) { mutableStateOf(word.exampleGerman) }
    var exampleRussian by remember(word.id) { mutableStateOf(word.exampleRussian) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Редактирование слова") },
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
                        errorMessage = ""
                    },
                    label = { Text("Немецкое слово") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Тип слова")

                WordTypeSelector(
                    selectedType = selectedWordType,
                    onTypeSelected = {
                        selectedWordType = it
                        if (it != "NOUN") {
                            selectedArticle = null
                            isPlural = false
                        }
                    }
                )

                if (selectedWordType == "NOUN") {
                    Text("Артикль слова")

                    ArticleSelector(
                        selectedArticle = selectedArticle,
                        isPlural = isPlural,
                        onArticleSelected = { art, plural ->
                            selectedArticle = art
                            isPlural = plural
                        }
                    )
                }

                if (selectedWordType == "VERB") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Формы глагола",
                            fontWeight = FontWeight.Medium
                        )

                        FilledTonalButton(
                            onClick = {
                                val forms = GermanVerbHelper.autoFill(germanWord)
                                verbPraesens = forms.praesens
                                verbPraeteritum = forms.praeteritum
                                verbPerfekt = forms.perfekt
                            },
                            enabled = germanWord.isNotBlank(),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("⚡ Автозаполнить", fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = verbPraesens,
                        onValueChange = { verbPraesens = it },
                        label = { Text("Präsens (er/sie/es), напр. fährt") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = verbPraeteritum,
                        onValueChange = { verbPraeteritum = it },
                        label = { Text("Präteritum, напр. fuhr") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = verbPerfekt,
                        onValueChange = { verbPerfekt = it },
                        label = { Text("Perfekt, напр. ist gefahren") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = translation,
                    onValueChange = {
                        translation = it
                        errorMessage = ""
                    },
                    label = { Text("Перевод") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = exampleGerman,
                    onValueChange = { exampleGerman = it },
                    label = { Text("Пример на немецком") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = exampleRussian,
                    onValueChange = { exampleRussian = it },
                    label = { Text("Перевод примера") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (germanWord.isBlank() || translation.isBlank()) {
                        errorMessage = "Заполни немецкое слово и перевод."
                    } else if (selectedWordType == "NOUN" && !isPlural && selectedArticle == null) {
                        errorMessage = "Выбери артикль существительного."
                    } else {
                        onSave(
                            word.copy(
                                germanWord = germanWord.trim(),
                                translation = translation.trim(),
                                article = if (selectedWordType == "NOUN") {
                                    if (isPlural) "die" else selectedArticle
                                } else {
                                    null
                                },
                                isPlural = if (selectedWordType == "NOUN") isPlural else false,
                                wordType = selectedWordType,
                                verbPraesens = if (selectedWordType == "VERB") verbPraesens.trim() else "",
                                verbPraeteritum = if (selectedWordType == "VERB") verbPraeteritum.trim() else "",
                                verbPerfekt = if (selectedWordType == "VERB") verbPerfekt.trim() else "",
                                exampleGerman = exampleGerman.trim(),
                                exampleRussian = exampleRussian.trim()
                            )
                        )
                    }
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun WordTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedType == "NOUN",
            onClick = { onTypeSelected("NOUN") },
            label = { Text("Существительное") }
        )

        FilterChip(
            selected = selectedType == "VERB",
            onClick = { onTypeSelected("VERB") },
            label = { Text("Глагол") }
        )

        FilterChip(
            selected = selectedType == "OTHER",
            onClick = { onTypeSelected("OTHER") },
            label = { Text("Другое") }
        )
    }
}

@Composable
private fun ArticleSelector(
    selectedArticle: String?,
    isPlural: Boolean,
    onArticleSelected: (String?, Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("der", "die", "das").forEach { article ->
            FilterChip(
                selected = !isPlural && selectedArticle == article,
                onClick = { onArticleSelected(article, false) },
                label = { Text(article) }
            )
        }

        FilterChip(
            selected = isPlural,
            onClick = { onArticleSelected("die", true) },
            label = { Text("die (Pl.)") }
        )
    }
}