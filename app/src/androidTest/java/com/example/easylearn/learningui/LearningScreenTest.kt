package com.example.easylearn.learningui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.easylearn.dictionaryword.DictionaryDatabase
import com.example.easylearn.dictionaryword.DictionaryRepository
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.viewmodel.DictionaryViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: DictionaryDatabase
    private lateinit var viewModel: DictionaryViewModel

    private val viewModelStore = ViewModelStore()

    private var wordId: Long = 0L

    @Before
    fun setup() = runBlocking {

        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            DictionaryDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        val dao = database.dictionaryDao()

        wordId = dao.insertWord(
            DictionaryWord(
                germanWord = "Haus",
                translation = "Дом",
                exampleGerman = "Das ist mein Haus.",
                exampleRussian = "Это мой дом."
            )
        )

        val repository = DictionaryRepository(dao)

        viewModel = DictionaryViewModel(repository)

        viewModelStore.put(
            "learningViewModel",
            viewModel
        )
    }

    @After
    fun cleanup() {

        viewModelStore.clear()

        database.close()
    }

    private fun launchLearning() {

        composeRule.setContent {
            LearningScreen(
                viewModel = viewModel,
                onBack = {}
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.reviewWords.value.isNotEmpty()
        }

        composeRule.waitForIdle()
    }

    private fun showAnswerAndRate(buttonText: String) {

        composeRule
            .onNodeWithText("Показать ответ")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText(buttonText)
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            getSavedWord()?.lastReviewedAt != null
        }

        composeRule.waitForIdle()
    }

    private fun getSavedWord(): DictionaryWord? {
        return runBlocking {
            database.dictionaryDao().getWordById(wordId)
        }
    }

    // 1. Экран обучения открывается

    @Test
    fun learningScreenDisplaysTitle() {

        launchLearning()

        composeRule
            .onNodeWithText("Изучение слов")
            .assertIsDisplayed()
    }

    // 2. Отображение немецкого слова

    @Test
    fun learningScreenDisplaysGermanWord() {

        launchLearning()

        composeRule
            .onNodeWithText("Haus")
            .assertIsDisplayed()
    }

    // 3. Перевод скрыт изначально

    @Test
    fun translationIsHiddenInitially() {

        launchLearning()

        composeRule
            .onAllNodesWithText("Дом")
            .assertCountEquals(0)
    }

    // 4. Показ перевода

    @Test
    fun showAnswerDisplaysTranslation() {

        launchLearning()

        composeRule
            .onNodeWithText("Показать ответ")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText("Дом")
            .assertIsDisplayed()
    }

    // 5. Кнопки оценки отображаются

    @Test
    fun reviewButtonsAreDisplayedAfterShowingAnswer() {

        launchLearning()

        composeRule
            .onNodeWithText("Показать ответ")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText("Не помню")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Трудно")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Хорошо")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Легко")
            .assertIsDisplayed()
    }

    // 6. Кнопка обратного направления

    @Test
    fun reverseDirectionButtonIsDisplayed() {

        launchLearning()

        composeRule
            .onNodeWithText("RU → DE")
            .assertIsDisplayed()
    }

    // 7. Переключение направления

    @Test
    fun reverseDirectionCanBeSelected() {

        launchLearning()

        composeRule
            .onNodeWithText("RU → DE")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText("DE → RU")
            .assertIsDisplayed()
    }

    // 8. Кнопка возврата

    @Test
    fun backButtonIsDisplayed() {

        launchLearning()

        composeRule
            .onNodeWithText("Назад")
            .assertIsDisplayed()
    }

    // 9. Оценка "Не помню"

    @Test
    fun forgotAnswerSavesTenMinuteInterval() {

        launchLearning()

        showAnswerAndRate("Не помню")

        val word = getSavedWord()

        assertNotNull(word)

        assertEquals(0, word!!.repetitionInterval)

        assertEquals(1, word.reviewCount)

        assertNotNull(word.lastReviewedAt)

        assertTrue(
            "Следующее повторение должно быть назначено через 10 минут",
            word.nextReviewAt > word.lastReviewedAt!!
        )
    }

    // 10. Оценка "Трудно"

    @Test
    fun hardAnswerSavesOneDayInterval() {

        launchLearning()

        showAnswerAndRate("Трудно")

        val word = getSavedWord()

        assertNotNull(word)

        assertEquals(1, word!!.repetitionInterval)

        assertEquals(1, word.reviewCount)
    }

    // 11. Оценка "Хорошо"

    @Test
    fun goodAnswerSavesThreeDayInterval() {

        launchLearning()

        showAnswerAndRate("Хорошо")

        val word = getSavedWord()

        assertNotNull(word)

        assertEquals(3, word!!.repetitionInterval)

        assertEquals(1, word.reviewCount)
    }

    // 12. Оценка "Легко"

    @Test
    fun easyAnswerSavesSevenDayInterval() {

        launchLearning()

        showAnswerAndRate("Легко")

        val word = getSavedWord()

        assertNotNull(word)

        assertEquals(7, word!!.repetitionInterval)

        assertEquals(1, word.reviewCount)
    }
}