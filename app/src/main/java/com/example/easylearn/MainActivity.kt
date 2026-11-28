package com.example.easylearn

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.easylearn.dictionaryui.DictionaryScreen
import com.example.easylearn.dictionaryword.DictionaryDatabase
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper
import com.example.easylearn.grammar.GrammarTrainerScreen
import com.example.easylearn.grammarui.GrammarManagementScreen
import com.example.easylearn.grammarui.GrammarScreen
import com.example.easylearn.learningui.LearningScreen
import com.example.easylearn.ui.theme.EasyLearnTheme
import com.example.easylearn.viewmodel.DictionaryViewModel
import com.example.easylearn.viewmodel.DictionaryViewModelFactory
import com.example.easylearn.writingui.ColorButton
import com.example.easylearn.writingui.DrawingPanel
import com.example.easylearn.writingui.WritingPracticeScreen
import com.example.easylearn.writingui.buildInkFromStrokes
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.*
import java.util.Locale
import com.example.easylearn.writingui.DictationScreen

private enum class AppScreen {
    MAIN,
    DICTIONARY,
    LEARNING,
    WRITING,
    GRAMMAR,
    GRAMMAR_MANAGEMENT,
    GRAMMAR_TRAINER,
    DICTATION
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dictionaryViewModel = ViewModelProvider(
            this,
            DictionaryViewModelFactory(applicationContext)
        )[DictionaryViewModel::class.java]

        setContent {
            EasyLearnTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(dictionaryViewModel)
                }
            }
        }
    }
}

@Composable
fun MainScreen(dictionaryViewModel: DictionaryViewModel) {

    var currentScreen by rememberSaveable {
        mutableStateOf(AppScreen.MAIN)
    }

    // Системная кнопка/жест «Назад» возвращает на главный экран
    BackHandler(enabled = currentScreen != AppScreen.MAIN) {
        currentScreen = AppScreen.MAIN
    }

    val context = LocalContext.current
    val dictionaryWords by dictionaryViewModel.allWords.collectAsState()
    val reviewCount by dictionaryViewModel.reviewCount.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0

    // Настройки рисования
    var drawWithFinger by rememberSaveable { mutableStateOf(false) }
    var currentTool by remember { mutableStateOf(ToolMode.PEN) }
    var currentPenColor by remember { mutableStateOf(Color.Black) }
    var currentPenWidth by rememberSaveable { mutableFloatStateOf(2.5f) }
    var currentEraserWidth by rememberSaveable { mutableFloatStateOf(30f) }

    // Режим сохранения:
    // 0 — Сущ. / Другое, 1 — Мн. ч. die (Pl.), 2 — Глагол (автоформы)
    var saveMode by rememberSaveable { mutableIntStateOf(0) }

    // Немецкое поле
    val germanStrokes = remember { mutableStateListOf<DrawingStroke>() }
    var germanText by rememberSaveable { mutableStateOf("") }
    val germanHistory = remember { DrawingHistory() }

    // Поле перевода
    val translationStrokes = remember { mutableStateListOf<DrawingStroke>() }
    var translationText by rememberSaveable { mutableStateOf("") }
    val translationHistory = remember { DrawingHistory() }

    // ML Kit
    var modelsDownloaded by rememberSaveable { mutableStateOf(false) }
    var isDownloading by rememberSaveable { mutableStateOf(!modelsDownloaded) }

    val deRecognizer = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("de")?.let { id ->
            val model = DigitalInkRecognitionModel.builder(id).build()
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
        }
    }

    val ruRecognizer = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("ru")?.let { id ->
            val model = DigitalInkRecognitionModel.builder(id).build()
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            deRecognizer?.close()
            ruRecognizer?.close()
        }
    }

    LaunchedEffect(Unit) {
        if (modelsDownloaded) return@LaunchedEffect

        val manager = RemoteModelManager.getInstance()
        val conditions = DownloadConditions.Builder().build()
        val deId = DigitalInkRecognitionModelIdentifier.fromLanguageTag("de")
        val ruId = DigitalInkRecognitionModelIdentifier.fromLanguageTag("ru")

        if (deId == null || ruId == null) {
            isDownloading = false
            Toast.makeText(
                context,
                "Не удалось определить языковые модели",
                Toast.LENGTH_LONG
            ).show()
        } else {
            val deModel = DigitalInkRecognitionModel.builder(deId).build()

            manager.download(deModel, conditions)
                .addOnSuccessListener {
                    val ruModel = DigitalInkRecognitionModel.builder(ruId).build()

                    manager.download(ruModel, conditions)
                        .addOnSuccessListener {
                            modelsDownloaded = true
                            isDownloading = false
                        }
                        .addOnFailureListener {
                            isDownloading = false
                            Toast.makeText(
                                context,
                                "Ошибка загрузки модели",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
                .addOnFailureListener {
                    isDownloading = false
                    Toast.makeText(
                        context,
                        "Ошибка загрузки немецкой модели",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    when (currentScreen) {
        AppScreen.DICTIONARY -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(8.dp)
            ) {
                OutlinedButton(
                    onClick = { currentScreen = AppScreen.MAIN },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("← Вернуться к рисованию")
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.weight(1f)) {
                    DictionaryScreen(viewModel = dictionaryViewModel)
                }
            }
        }

        AppScreen.LEARNING -> {
            LearningScreen(
                viewModel = dictionaryViewModel,
                onBack = { currentScreen = AppScreen.MAIN }
            )
        }

        AppScreen.WRITING -> {
            WritingPracticeScreen(
                viewModel = dictionaryViewModel,
                modelsDownloaded = modelsDownloaded,
                onBack = { currentScreen = AppScreen.MAIN }
            )
        }

        AppScreen.GRAMMAR_MANAGEMENT -> {
            GrammarManagementScreen(
                dao = DictionaryDatabase.getDatabase(context).grammarExerciseDao(),
                onBack = { currentScreen = AppScreen.MAIN }
            )
        }

        AppScreen.GRAMMAR -> {
            GrammarScreen(
                words = dictionaryWords, // оставь своё имя переменной, если оно отличается
                grammarDao = DictionaryDatabase.getDatabase(context).grammarExerciseDao(),
                onWordLearnedChange = { word, learned ->
                    if (word.isLearned != learned) {
                        dictionaryViewModel.updateWord(word.copy(isLearned = learned)) // или viewModel.updateWord(...)
                    }
                },
                onBack = { currentScreen = AppScreen.MAIN }
            )
        }


        AppScreen.GRAMMAR_TRAINER -> {
            GrammarTrainerScreen(
                viewModel = dictionaryViewModel,
                onBack = { currentScreen = AppScreen.MAIN }
            )
        }
        AppScreen.DICTATION -> {
            DictationScreen(
                viewModel = dictionaryViewModel,
                modelsDownloaded = modelsDownloaded,
                onBack = { currentScreen = AppScreen.MAIN }
            )
        }

        AppScreen.MAIN -> {
            val totalWords = dictionaryWords.size
            val learnedWordsCount = dictionaryWords.count { it.isLearned }
            val remainingWords = totalWords - learnedWordsCount

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // =============================================
                // КОМПАКТНАЯ ШАПКА + СТАТИСТИКА
                // =============================================

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "DE",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "EasyLearn",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (isDownloading) "Загрузка моделей..." else "Немецкий словарь",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                            }
                        }

                        // Компактная статистика справа
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatMiniItem(
                                value = totalWords.toString(),
                                label = "Всего",
                                valueColor = MaterialTheme.colorScheme.primary
                            )
                            StatMiniItem(
                                value = learnedWordsCount.toString(),
                                label = "Выучено",
                                valueColor = Color(0xFF2E7D32)
                            )
                            StatMiniItem(
                                value = remainingWords.toString(),
                                label = "В работе",
                                valueColor = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                if (!isKeyboardOpen) {
                    // =============================================
                    // НАВИГАЦИЯ (АККУРАТНЫЕ ПЛИТКИ)
                    // =============================================

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NavTile(
                                icon = "📖",
                                title = "Словарь",
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { currentScreen = AppScreen.DICTIONARY }
                            )

                            NavTile(
                                icon = "🧠",
                                title = "Изучение",
                                badge = if (reviewCount > 0) reviewCount.toString() else null,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    currentScreen = AppScreen.LEARNING
                                    dictionaryViewModel.refreshReviewQueue()
                                }
                            )

                            NavTile(
                                icon = "✍️",
                                title = "Письмо",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f),
                                onClick = { currentScreen = AppScreen.WRITING }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NavTile(
                                icon = "🎯",
                                title = "Артикли",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                onClick = { currentScreen = AppScreen.GRAMMAR }
                            )
                            NavTile(
                                icon = "🎧",
                                title = "Диктант",
                                containerColor = Color(0xFFEDE7F6),
                                contentColor = Color(0xFF4527A0),
                                modifier = Modifier.weight(1f),
                                onClick = { currentScreen = AppScreen.DICTATION }
                            )

                            /*Временно скрыто до доработки
                            NavTile(
                                icon = "📝",
                                title = "Грамм. слова",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                onClick = { currentScreen = AppScreen.GRAMMAR_MANAGEMENT }
                            )*/

                            /* Временно скрыто до доработки грамматического генератора
                            NavTile(
                                icon = "🎓",
                                title = "A1–C2",
                                containerColor = Color(0xFFEDE7F6),
                                contentColor = Color(0xFF4527A0),
                                modifier = Modifier.weight(1f),
                                onClick = { currentScreen = AppScreen.GRAMMAR_TRAINER }
                            )*/
                        }
                    }

                    // =============================================
                    // ПАНЕЛЬ ИНСТРУМЕНТОВ РИСОВАНИЯ
                    // =============================================

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .toggleable(
                                            value = drawWithFinger,
                                            onValueChange = { drawWithFinger = it },
                                            role = Role.Switch
                                        )
                                        .padding(end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Switch(
                                        checked = drawWithFinger,
                                        onCheckedChange = null,
                                        modifier = Modifier.height(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Палец", style = MaterialTheme.typography.labelMedium)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (currentTool == ToolMode.PEN) {
                                        FilledTonalButton(
                                            onClick = { currentTool = ToolMode.PEN },
                                            modifier = Modifier.height(26.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                        ) {
                                            Text("✏️", fontSize = 12.sp)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { currentTool = ToolMode.PEN },
                                            modifier = Modifier.height(26.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                        ) {
                                            Text("✏️", fontSize = 12.sp)
                                        }
                                    }

                                    if (currentTool == ToolMode.ERASER) {
                                        FilledTonalButton(
                                            onClick = { currentTool = ToolMode.ERASER },
                                            modifier = Modifier.height(26.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                        ) {
                                            Text("🧹", fontSize = 12.sp)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { currentTool = ToolMode.ERASER },
                                            modifier = Modifier.height(26.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                        ) {
                                            Text("🧹", fontSize = 12.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ColorButton(Color.Black, currentPenColor) { currentPenColor = it }
                                    ColorButton(Color.Blue, currentPenColor) { currentPenColor = it }
                                    ColorButton(Color.Red, currentPenColor) { currentPenColor = it }
                                    ColorButton(Color(0xFF00796B), currentPenColor) { currentPenColor = it }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Перо ${"%.1f".format(Locale.US, currentPenWidth)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Slider(
                                        value = currentPenWidth,
                                        onValueChange = { currentPenWidth = it },
                                        valueRange = 1f..8f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Ластик ${currentEraserWidth.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Slider(
                                        value = currentEraserWidth,
                                        onValueChange = { currentEraserWidth = it },
                                        valueRange = 10f..80f,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // =============================================
                // ПОЛЯ РИСОВАНИЯ В РАМКАХ
                // =============================================

                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            DrawingPanel(
                                title = "🇩🇪 Немецкий:",
                                bgColor = Color(0xFFE8F5E9),
                                strokes = germanStrokes,
                                history = germanHistory,
                                recognizedText = germanText,
                                drawWithFinger = drawWithFinger,
                                currentTool = currentTool,
                                penColor = currentPenColor,
                                penWidth = currentPenWidth,
                                eraserWidthDp = currentEraserWidth,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                onRecognizedTextChange = { germanText = it }
                            )
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            DrawingPanel(
                                title = "Перевод:",
                                bgColor = Color(0xFFFFF3E0),
                                strokes = translationStrokes,
                                history = translationHistory,
                                recognizedText = translationText,
                                drawWithFinger = drawWithFinger,
                                currentTool = currentTool,
                                penColor = currentPenColor,
                                penWidth = currentPenWidth,
                                eraserWidthDp = currentEraserWidth,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                onRecognizedTextChange = { translationText = it }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            DrawingPanel(
                                title = "🇩🇪 Немецкий:",
                                bgColor = Color(0xFFE8F5E9),
                                strokes = germanStrokes,
                                history = germanHistory,
                                recognizedText = germanText,
                                drawWithFinger = drawWithFinger,
                                currentTool = currentTool,
                                penColor = currentPenColor,
                                penWidth = currentPenWidth,
                                eraserWidthDp = currentEraserWidth,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                onRecognizedTextChange = { germanText = it }
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            DrawingPanel(
                                title = "Перевод:",
                                bgColor = Color(0xFFFFF3E0),
                                strokes = translationStrokes,
                                history = translationHistory,
                                recognizedText = translationText,
                                drawWithFinger = drawWithFinger,
                                currentTool = currentTool,
                                penColor = currentPenColor,
                                penWidth = currentPenWidth,
                                eraserWidthDp = currentEraserWidth,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                onRecognizedTextChange = { translationText = it }
                            )
                        }
                    }
                }

                // =============================================
                // КОМПАКТНЫЕ UNDO / REDO
                // =============================================

                if (!isKeyboardOpen) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                germanHistory.undo(germanStrokes)?.let {
                                    germanStrokes.clear()
                                    germanStrokes.addAll(it)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("↶ DE", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                germanHistory.redo(germanStrokes)?.let {
                                    germanStrokes.clear()
                                    germanStrokes.addAll(it)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("↷ DE", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                translationHistory.undo(translationStrokes)?.let {
                                    translationStrokes.clear()
                                    translationStrokes.addAll(it)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("↶ ", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                translationHistory.redo(translationStrokes)?.let {
                                    translationStrokes.clear()
                                    translationStrokes.addAll(it)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("↷ ", fontSize = 11.sp)
                        }
                    }
                }

                // =============================================
                // ПЕРЕКЛЮЧАТЕЛЬ ТИПА СОХРАНЕНИЯ: СЛОВО / МН. Ч. / ГЛАГОЛ
                // =============================================

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (saveMode == 0) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { saveMode = 0 }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Сущ. / Другое",
                                fontSize = 11.sp,
                                fontWeight = if (saveMode == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (saveMode == 0) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (saveMode == 1) {
                            Color(0xFFFFF3E0)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        border = if (saveMode == 1) BorderStroke(1.dp, Color(0xFFFB8C00)) else null,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { saveMode = 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "die (Pl.)",
                                fontSize = 11.sp,
                                fontWeight = if (saveMode == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (saveMode == 1) {
                                    Color(0xFFE65100)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (saveMode == 2) {
                            Color(0xFFEDE7F6)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        border = if (saveMode == 2) BorderStroke(1.dp, Color(0xFF7E57C2)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { saveMode = 2 }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "⚡ Глагол",
                                fontSize = 11.sp,
                                fontWeight = if (saveMode == 2) FontWeight.Bold else FontWeight.Normal,
                                color = if (saveMode == 2) {
                                    Color(0xFF4527A0)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                // =============================================
                // НИЖНЯЯ ПАНЕЛЬ: ОЧИСТИТЬ / РАСПОЗНАТЬ / В СЛОВАРЬ
                // =============================================

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (germanStrokes.isNotEmpty()) {
                                germanHistory.saveState(germanHistory.createSnapshot(germanStrokes))
                            }
                            if (translationStrokes.isNotEmpty()) {
                                translationHistory.saveState(
                                    translationHistory.createSnapshot(translationStrokes)
                                )
                            }
                            germanStrokes.clear()
                            translationStrokes.clear()
                            germanText = ""
                            translationText = ""
                        },
                        modifier = Modifier.height(42.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("🗑️", fontSize = 16.sp)
                    }

                    FilledTonalButton(
                        onClick = {
                            if (!modelsDownloaded) {
                                Toast.makeText(
                                    context,
                                    "Модели ещё загружаются",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@FilledTonalButton
                            }

                            if (germanStrokes.isEmpty() && translationStrokes.isEmpty()) {
                                Toast.makeText(
                                    context,
                                    "Сначала напишите текст",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@FilledTonalButton
                            }

                            if (germanStrokes.isNotEmpty()) {
                                val recognizer = deRecognizer
                                if (recognizer == null) {
                                    Toast.makeText(
                                        context,
                                        "Немецкая модель недоступна",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    val ink = buildInkFromStrokes(germanStrokes)
                                    recognizer.recognize(ink)
                                        .addOnSuccessListener { result ->
                                            germanText = result.candidates.firstOrNull()?.text ?: ""
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(
                                                context,
                                                "Ошибка распознавания немецкого текста",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                            }

                            if (translationStrokes.isNotEmpty()) {
                                val recognizer = ruRecognizer
                                if (recognizer == null) {
                                    Toast.makeText(
                                        context,
                                        "Русская модель недоступна",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    val ink = buildInkFromStrokes(translationStrokes)
                                    recognizer.recognize(ink)
                                        .addOnSuccessListener { result ->
                                            translationText = result.candidates.firstOrNull()?.text ?: ""
                                        }
                                        .addOnFailureListener {
                                            Toast.makeText(
                                                context,
                                                "Ошибка распознавания русского текста",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("🔍 Распознать", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val rawGerman = germanText.trim()
                            val russian = translationText.trim()

                            if (rawGerman.isBlank() || russian.isBlank()) {
                                Toast.makeText(
                                    context,
                                    "Сначала распознай немецкое слово и перевод",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                val isVerbModeValid =
                                    saveMode == 2 && isLikelyGermanInfinitive(rawGerman)

                                val wordToAdd = when {
                                    isVerbModeValid -> {
                                        val forms = GermanVerbHelper.autoFill(rawGerman)
                                        DictionaryWord(
                                            germanWord = rawGerman,
                                            translation = russian,
                                            article = null,
                                            wordType = "VERB",
                                            verbPraesens = forms.praesens,
                                            verbPraeteritum = forms.praeteritum,
                                            verbPerfekt = forms.perfekt
                                        )
                                    }

                                    saveMode == 1 -> {
                                        val cleanNoun = rawGerman
                                            .replace(Regex("^(die|der|das)\\s+", RegexOption.IGNORE_CASE), "")
                                            .trim()
                                        DictionaryWord(
                                            germanWord = cleanNoun,
                                            translation = russian,
                                            article = "die",
                                            wordType = "NOUN",
                                            isPlural = true
                                        )
                                    }

                                    else -> {
                                        val articlePattern = Regex(
                                            "^(der|die|das)\\s+(.+)$",
                                            RegexOption.IGNORE_CASE
                                        )
                                        val match = articlePattern.find(rawGerman)
                                        val article = match?.groupValues?.get(1)?.lowercase()
                                        val german = if (match != null) {
                                            match.groupValues[2].trim()
                                        } else {
                                            rawGerman
                                        }
                                        val wordType = if (article != null) "NOUN" else "OTHER"

                                        DictionaryWord(
                                            germanWord = german,
                                            translation = russian,
                                            article = article,
                                            wordType = wordType
                                        )
                                    }
                                }

                                dictionaryViewModel.addWord(wordToAdd) { added ->
                                    if (added) {
                                        val msg = when {
                                            wordToAdd.wordType == "VERB" ->
                                                "Добавлен глагол: ${wordToAdd.germanWord}"
                                            saveMode == 2 && !isVerbModeValid ->
                                                "Сохранено как форма/фраза: ${wordToAdd.germanWord}"
                                            wordToAdd.isPlural ->
                                                "Добавлено (мн. ч.): die ${wordToAdd.germanWord}"
                                            wordToAdd.article != null ->
                                                "Добавлено: ${wordToAdd.article} ${wordToAdd.germanWord}"
                                            else ->
                                                "Добавлено: ${wordToAdd.germanWord}"
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

                                        // Автоочистка полей (с сохранением в Undo)
                                        if (germanStrokes.isNotEmpty()) {
                                            germanHistory.saveState(
                                                germanHistory.createSnapshot(germanStrokes)
                                            )
                                        }
                                        if (translationStrokes.isNotEmpty()) {
                                            translationHistory.saveState(
                                                translationHistory.createSnapshot(translationStrokes)
                                            )
                                        }
                                        germanStrokes.clear()
                                        translationStrokes.clear()
                                        germanText = ""
                                        translationText = ""
                                        saveMode = 0
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Такое слово уже есть в словаре",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("➕ В словарь", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun isLikelyGermanInfinitive(raw: String): Boolean {
    val text = raw.trim().lowercase()
    if (text.isBlank() || text.contains(" ")) return false
    return text.endsWith("en") ||
            text.endsWith("ern") ||
            text.endsWith("eln") ||
            text == "sein" ||
            text == "tun"
}

@Composable
private fun StatMiniItem(
    value: String,
    label: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun NavTile(
    icon: String,
    title: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    badge: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badge != null) {
                Spacer(modifier = Modifier.width(5.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = badge,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}