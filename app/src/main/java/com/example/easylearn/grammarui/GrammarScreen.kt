package com.example.easylearn.grammarui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylearn.audio.rememberGermanSpeaker
import com.example.easylearn.backup.PracticeProgressStore
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GrammarExercise
import com.example.easylearn.dictionaryword.GrammarExerciseDao
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class ArticleQuestion(
    val id: String,
    val word: String,
    val correctArticle: String,
    val translation: String,
    val explanation: String,
    val exampleGerman: String = "",
    val exampleRussian: String = "",
    val grammarExercise: GrammarExercise? = null,
    val dictionaryWord: DictionaryWord? = null
)

private data class ModalVerbInfo(
    val infinitive: String,
    val translation: String,
    val praesens: String,
    val praeteritum: String
)

@Composable
fun GrammarScreen(
    words: List<DictionaryWord>,
    grammarDao: GrammarExerciseDao,
    onWordLearnedChange: (DictionaryWord, Boolean) -> Unit = { _, _ -> },
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val speaker = rememberGermanSpeaker()
    val grammarExercises by grammarDao.getAllExercises().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var masteredIds by remember { mutableStateOf(PracticeProgressStore.loadSnapshot(context).articlesMastered) }
    var mistakeIds by remember { mutableStateOf(PracticeProgressStore.loadSnapshot(context).articlesMistakes) }

    fun saveArticlesProgress(newMastered: Set<String>, newMistakes: Set<String>) {
        val cleanMistakes = newMistakes - newMastered
        masteredIds = newMastered
        mistakeIds = cleanMistakes
        PracticeProgressStore.saveArticles(context, newMastered, cleanMistakes)
    }

    // 0 — Артикли, 1 — Правила глаголов
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    // Внутри «Артикли»: 0 — Новые, 1 — Ошибки, 2 — Пройдено
    var articleTab by rememberSaveable { mutableIntStateOf(0) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val allArticleQuestions = remember(words, grammarExercises, shuffleSeed) {
        val result = mutableListOf<ArticleQuestion>()
        val seenWords = mutableSetOf<String>()
        val dictNounsByKey = words
            .filter { it.wordType == "NOUN" && !it.isPlural && it.article?.trim()?.lowercase() in listOf("der", "die", "das") }
            .associateBy { it.germanWord.trim().lowercase() }

        fun genderText(article: String) = when (article) {
            "der" -> "мужского"
            "die" -> "женского"
            else -> "среднего"
        }

        grammarExercises
            .filter { it.article.trim().lowercase() in listOf("der", "die", "das") }
            .forEach { ex ->
                val key = ex.germanWord.trim().lowercase()
                if (seenWords.add(key)) {
                    val article = ex.article.trim().lowercase()
                    result.add(
                        ArticleQuestion(
                            id = PracticeProgressStore.articleTaskKey(ex.germanWord, article),
                            word = ex.germanWord,
                            correctArticle = article,
                            translation = ex.translation,
                            explanation = "${ex.germanWord} — ${genderText(article)} рода.",
                            exampleGerman = ex.exampleGerman,
                            exampleRussian = ex.exampleRussian,
                            grammarExercise = ex,
                            dictionaryWord = dictNounsByKey[key]
                        )
                    )
                }
            }

        words
            .filter { it.wordType == "NOUN" && !it.isPlural && it.article?.trim()?.lowercase() in listOf("der", "die", "das") }
            .forEach { word ->
                val article = word.article?.trim()?.lowercase() ?: return@forEach
                val key = word.germanWord.trim().lowercase()
                if (seenWords.add(key)) {
                    result.add(
                        ArticleQuestion(
                            id = PracticeProgressStore.articleTaskKey(word.germanWord, article),
                            word = word.germanWord,
                            correctArticle = article,
                            translation = word.translation,
                            explanation = "${word.germanWord} — ${genderText(article)} рода.",
                            exampleGerman = word.exampleGerman,
                            exampleRussian = word.exampleRussian,
                            dictionaryWord = word
                        )
                    )
                }
            }

        if (shuffleSeed > 0) result.shuffled(Random(shuffleSeed)) else result
    }

    val queueQuestions = remember(allArticleQuestions, masteredIds, mistakeIds) {
        allArticleQuestions.filter { it.id !in masteredIds && it.id !in mistakeIds }
    }
    val mistakeQuestions = remember(allArticleQuestions, mistakeIds) {
        allArticleQuestions.filter { it.id in mistakeIds }
    }
    val masteredQuestions = remember(allArticleQuestions, masteredIds) {
        allArticleQuestions.filter { it.id in masteredIds }
    }

    val activeQuestions = when (articleTab) {
        1 -> mistakeQuestions
        2 -> masteredQuestions
        else -> queueQuestions
    }

    var selectedQuestionId by rememberSaveable { mutableStateOf<String?>(null) }
    var pinnedQuestionId by remember { mutableStateOf<String?>(null) }
    var selectedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var statusNote by remember { mutableStateOf("") }

    val currentQuestion = remember(activeQuestions, allArticleQuestions, selectedQuestionId, pinnedQuestionId) {
        val pinned = pinnedQuestionId?.let { id -> allArticleQuestions.firstOrNull { it.id == id } }
        pinned ?: activeQuestions.firstOrNull { it.id == selectedQuestionId } ?: activeQuestions.firstOrNull()
    }

    fun switchArticleTab(newTab: Int) {
        articleTab = newTab; selectedQuestionId = null; pinnedQuestionId = null; selectedAnswer = null; statusNote = ""
    }

    fun goToNextQuestion() {
        val prevId = currentQuestion?.id
        pinnedQuestionId = null; selectedAnswer = null; statusNote = ""
        if (activeQuestions.isEmpty()) { selectedQuestionId = null; return }
        val prevAllIdx = allArticleQuestions.indexOfFirst { it.id == prevId }
        val nextQuestion = if (prevAllIdx >= 0) {
            activeQuestions.firstOrNull { q -> allArticleQuestions.indexOfFirst { it.id == q.id } > prevAllIdx }
                ?: activeQuestions.first()
        } else activeQuestions.first()
        selectedQuestionId = nextQuestion.id
    }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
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

            Text("📚 Грамматика", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            if (selectedTab == 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (masteredQuestions.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).clickable { showResetConfirmDialog = true }
                        ) { Box(contentAlignment = Alignment.Center) { Text("🔄", fontSize = 14.sp) } }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).clickable(enabled = activeQuestions.size > 1) {
                            shuffleSeed++; selectedQuestionId = null; pinnedQuestionId = null; selectedAnswer = null; statusNote = ""
                        }
                    ) { Box(contentAlignment = Alignment.Center) { Text("🔀", fontSize = 14.sp) } }

                    val allDone = allArticleQuestions.isNotEmpty() && masteredQuestions.size == allArticleQuestions.size
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (allDone) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "✓ ${masteredQuestions.size} / ${allArticleQuestions.size}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (allDone) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.size(32.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Переключатель: Артикли / Глаголы
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selectedTab == 0) {
                Button(onClick = { selectedTab = 0 }, modifier = Modifier.weight(1f)) { Text("🎯 Артикли", fontSize = 13.sp) }
                OutlinedButton(onClick = { selectedTab = 1 }, modifier = Modifier.weight(1f)) { Text("📖 Глаголы", fontSize = 13.sp) }
            } else {
                OutlinedButton(onClick = { selectedTab = 0 }, modifier = Modifier.weight(1f)) { Text("🎯 Артикли", fontSize = 13.sp) }
                Button(onClick = { selectedTab = 1 }, modifier = Modifier.weight(1f)) { Text("📖 Глаголы", fontSize = 13.sp) }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 1) {
            VerbRulesSection(onSpeak = { speaker.speak(it) })
        } else {
            // Вкладки: Новые / Ошибки / Пройдено
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ArticleTabBtn("📝 Новые (${queueQuestions.size})", articleTab == 0, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f)) { switchArticleTab(0) }
                ArticleTabBtn("⚠️ Ошибки (${mistakeQuestions.size})", articleTab == 1, Color(0xFFFFEBEE), Color(0xFFC62828), Modifier.weight(1f)) { switchArticleTab(1) }
                ArticleTabBtn("✅ Пройдено (${masteredQuestions.size})", articleTab == 2, Color(0xFFE8F5E9), Color(0xFF2E7D32), Modifier.weight(1f)) { switchArticleTab(2) }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (allArticleQuestions.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Пока нет слов для тренировки", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Добавь слова в «Мои грамм. слова» или существительные с артиклем der, die, das в личный словарь.")
                    }
                }
            } else if (currentQuestion == null) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val emptyText = when {
                            articleTab == 0 && mistakeQuestions.isNotEmpty() ->
                                "🎉 Все новые слова пройдены! Остались слова в списке ошибок (${mistakeQuestions.size})."
                            articleTab == 0 ->
                                "🏆 Все артикли пройдены! Слова больше не будут повторяться без твоего желания."
                            articleTab == 1 ->
                                "🎉 Список ошибок пуст! Все проблемные артикли исправлены."
                            else ->
                                "Пока нет пройденных слов. Ответь правильно во вкладке «Новые»."
                        }
                        Text(emptyText, fontSize = 15.sp, fontWeight = FontWeight.Medium)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (articleTab == 0 && mistakeQuestions.isNotEmpty()) {
                                Button(onClick = { switchArticleTab(1) }) { Text("⚠️ Ошибки (${mistakeQuestions.size})", fontSize = 12.sp) }
                            }
                            if (articleTab == 0 && masteredQuestions.isNotEmpty()) {
                                OutlinedButton(onClick = { showResetConfirmDialog = true }) { Text("🔄 Повторить пройденные", fontSize = 12.sp) }
                            }
                            if (articleTab == 1 && queueQuestions.isNotEmpty()) {
                                Button(onClick = { switchArticleTab(0) }) { Text("📝 К новым (${queueQuestions.size})", fontSize = 12.sp) }
                            }
                        }
                    }
                }
            } else {
                val question = currentQuestion
                val fullCorrectWord = "${question.correctArticle} ${question.word}"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when (articleTab) {
                            1 -> Color(0xFFFFF3E0)
                            2 -> Color(0xFFE8F5E9)
                            else -> Color(0xFFE3F2FD)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (articleTab == 2 && question.id in masteredIds) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(
                                    onClick = {
                                        saveArticlesProgress(masteredIds - question.id, mistakeIds)
                                        question.dictionaryWord?.let { onWordLearnedChange(it, false) }
                                        selectedQuestionId = null; pinnedQuestionId = null; selectedAnswer = null; statusNote = ""
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(26.dp)
                                ) { Text("↩️ В новые", fontSize = 11.sp) }
                            }
                        }

                        Text(question.word, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(question.translation, style = MaterialTheme.typography.bodyLarge, color = Color.DarkGray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Выбери правильный артикль:", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("der", "die", "das").forEach { article ->
                        Button(
                            onClick = {
                                if (selectedAnswer == null) {
                                    selectedAnswer = article
                                    pinnedQuestionId = question.id
                                    val isCorrect = article == question.correctArticle

                                    if (isCorrect) {
                                        val wasMistake = question.id in mistakeIds
                                        saveArticlesProgress(masteredIds + question.id, mistakeIds - question.id)
                                        question.dictionaryWord?.let { onWordLearnedChange(it, true) }
                                        statusNote = when {
                                            wasMistake && question.dictionaryWord != null ->
                                                "Исправлено — в «✅ Пройдено» и отмечено «Выучено» в словаре."
                                            question.dictionaryWord != null ->
                                                "В «✅ Пройдено» и отмечено «Выучено» в словаре."
                                            wasMistake ->
                                                "Исправлено — перенесено в «✅ Пройдено»."
                                            else ->
                                                "Перенесено в «✅ Пройдено» — больше не появится без твоего желания."
                                        }
                                    } else {
                                        saveArticlesProgress(masteredIds - question.id, mistakeIds + question.id)
                                        question.dictionaryWord?.let { onWordLearnedChange(it, false) }
                                        statusNote = "Добавлено в «⚠️ Ошибки» для повторения."
                                    }

                                    question.grammarExercise?.let { ex ->
                                        scope.launch {
                                            grammarDao.updateExercise(
                                                ex.copy(
                                                    timesCorrect = if (isCorrect) ex.timesCorrect + 1 else ex.timesCorrect,
                                                    timesWrong = if (!isCorrect) ex.timesWrong + 1 else ex.timesWrong,
                                                    lastPracticedAt = System.currentTimeMillis()
                                                )
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = selectedAnswer == null
                        ) { Text(text = article, fontSize = 18.sp) }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (selectedAnswer != null) {
                    val isCorrect = selectedAnswer == question.correctArticle

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isCorrect) "Правильно! Отличная работа!" else "Неправильно. Правильный ответ:",
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            if (statusNote.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(statusNote, style = MaterialTheme.typography.labelSmall, color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828))
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(fullCorrectWord, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.weight(1f))
                                IconButton(onClick = { speaker.speak(fullCorrectWord) }, modifier = Modifier.size(36.dp)) { Text("🔊", fontSize = 18.sp) }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(question.explanation, color = Color.DarkGray)

                            if (question.exampleGerman.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(question.exampleGerman, fontWeight = FontWeight.Medium, color = Color.Black, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { speaker.speak(question.exampleGerman) }, modifier = Modifier.size(32.dp)) { Text("🔊", fontSize = 15.sp) }
                                }
                            }
                            if (question.exampleRussian.isNotBlank()) {
                                Text(question.exampleRussian, color = Color.DarkGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(onClick = { goToNextQuestion() }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (activeQuestions.isNotEmpty()) "Следующее слово →" else "Готово")
                    }
                }
            }
        }
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Вернуть пройденные артикли?") },
            text = { Text("Все пройденные слова (${masteredQuestions.size}) снова появятся во вкладке «Новые». Список «Ошибки» останется нетронутым.") },
            confirmButton = {
                TextButton(onClick = {
                    saveArticlesProgress(emptySet(), mistakeIds)
                    selectedQuestionId = null; pinnedQuestionId = null; selectedAnswer = null; statusNote = ""
                    showResetConfirmDialog = false
                }) { Text("Вернуть в новые") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirmDialog = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun ArticleTabBtn(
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
            Text(title, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) selectedText else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun VerbRulesSection(onSpeak: (String) -> Unit) {
    val praesensRows = listOf(
        Triple("ich", "-e", "ich mache"),
        Triple("du", "-st", "du machst"),
        Triple("er / sie / es", "-t", "er macht"),
        Triple("wir", "-en", "wir machen"),
        Triple("ihr", "-t", "ihr macht"),
        Triple("sie / Sie", "-en", "sie machen")
    )
    val modalVerbs = listOf(
        ModalVerbInfo("können", "мочь, уметь", "kann", "konnte"),
        ModalVerbInfo("müssen", "быть должным", "muss", "musste"),
        ModalVerbInfo("dürfen", "иметь разрешение", "darf", "durfte"),
        ModalVerbInfo("sollen", "следует (совет)", "soll", "sollte"),
        ModalVerbInfo("wollen", "хотеть", "will", "wollte"),
        ModalVerbInfo("mögen", "любить, нравиться", "mag", "mochte")
    )

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1. Спряжение в Präsens", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { onSpeak("ich mache, du machst, er macht, wir machen, ihr macht, sie machen") }, modifier = Modifier.size(32.dp)) { Text("🔊", fontSize = 16.sp) }
                }
                Text("Отбрасываем -en от инфинитива и добавляем окончание:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                praesensRows.forEach { (pronoun, ending, example) ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(pronoun, modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(ending, modifier = Modifier.weight(0.6f), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                        Text(example, modifier = Modifier.weight(1.3f), fontSize = 14.sp)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5).copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("2. Модальные глаголы", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF311B92))
                Text("У ich и er/sie/es одинаковая форма без окончания. Второй глагол всегда уходит в конец предложения.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4A148C))
                HorizontalDivider(color = Color(0xFFCE93D8))
                modalVerbs.forEach { modal ->
                    Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.75f)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${modal.infinitive} — ${modal.translation}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                                Text("Präsens: ich/er ${modal.praesens}  •  Präteritum: ${modal.praeteritum}", fontSize = 12.sp, color = Color(0xFF4A148C))
                            }
                            IconButton(onClick = { onSpeak("${modal.infinitive}, ich ${modal.praesens}, ich ${modal.praeteritum}") }, modifier = Modifier.size(30.dp)) { Text("🔊", fontSize = 15.sp) }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3. Времена глаголов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                TenseRuleItem("Präsens (Настоящее)", "Основа + окончание", "Ich arbeite heute.", onSpeak)
                TenseRuleItem("Präteritum (Прошедшее письменное / модальные)", "Основа + -te (для слабых)", "Ich machte das gestern.", onSpeak)
                TenseRuleItem("Perfekt (Прошедшее разговорное)", "haben / sein + Partizip II (в конце)", "Ich habe das gemacht.", onSpeak)
                TenseRuleItem("Futur I (Будущее)", "werden + Infinitiv (в конце)", "Ich werde morgen arbeiten.", onSpeak)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun TenseRuleItem(title: String, formula: String, example: String, onSpeak: (String) -> Unit) {
    Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.8f)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B5E20))
                Text(formula, fontSize = 12.sp, color = Color.DarkGray)
                Text(example, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            }
            IconButton(onClick = { onSpeak(example) }, modifier = Modifier.size(30.dp)) { Text("🔊", fontSize = 15.sp) }
        }
    }
}