package com.example.easylearn.learningui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningScreenVerbTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: DictionaryDatabase
    private lateinit var viewModel: DictionaryViewModel

    private val viewModelStore = ViewModelStore()

    private var wordId: Long = 0L

    @Before
    fun setup() {
        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            DictionaryDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        val dao = database.dictionaryDao()

        wordId = runBlocking {
            dao.insertWord(
                DictionaryWord(
                    germanWord = "machen",
                    translation = "делать",
                    wordType = "VERB"
                )
            )
        }

        val repository = DictionaryRepository(dao)

        viewModel = DictionaryViewModel(repository)

        viewModelStore.put(
            "learningVerbViewModel",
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

    private fun openConjugationDialog() {
        launchLearning()

        composeRule
            .onNodeWithText("Показать ответ")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText(
                "Спряжение (все лица)",
                substring = true
            )
            .performClick()

        composeRule.waitForIdle()
    }

    // 1. Глагол отображается на карточке

    @Test
    fun learningScreenDisplaysVerb() {
        launchLearning()

        composeRule
            .onNodeWithText("machen")
            .assertIsDisplayed()
    }

    // 2. После показа ответа доступна кнопка спряжения

    @Test
    fun conjugationButtonIsDisplayed() {
        launchLearning()

        composeRule
            .onNodeWithText("Показать ответ")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText(
                "Спряжение (все лица)",
                substring = true
            )
            .assertIsDisplayed()
    }

    // 3. Диалог спряжения открывается

    @Test
    fun conjugationDialogOpens() {
        openConjugationDialog()

        composeRule
            .onAllNodesWithText("machen")
            .assertCountEquals(4)

        composeRule
            .onAllNodesWithText("делать")
            .assertCountEquals(2)
    }

    // 4. Отображаются все четыре времени

    @Test
    fun conjugationDialogDisplaysAllTenses() {
        openConjugationDialog()

        composeRule
            .onNodeWithText("Präsens (Настоящее)")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Präteritum (Прошедшее)")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Perfekt (Разг. прошедшее)")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Futur I (Будущее)")
            .performScrollTo()
            .assertIsDisplayed()
    }

    // 5. Отображаются все шесть местоимений

    @Test
    fun conjugationDialogDisplaysAllPronouns() {
        openConjugationDialog()

        composeRule
            .onAllNodesWithText("ich")
            .assertCountEquals(4)

        composeRule
            .onAllNodesWithText("du")
            .assertCountEquals(4)

        composeRule
            .onAllNodesWithText("er/sie/es")
            .assertCountEquals(4)

        composeRule
            .onAllNodesWithText("wir")
            .assertCountEquals(4)

        composeRule
            .onAllNodesWithText("ihr")
            .assertCountEquals(4)

        composeRule
            .onAllNodesWithText("sie/Sie")
            .assertCountEquals(4)
    }

    // 6. Проверка форм Präsens

    @Test
    fun conjugationDialogDisplaysPraesensForms() {
        openConjugationDialog()

        composeRule
            .onNodeWithText("mache")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("machst")
            .assertIsDisplayed()

        composeRule
            .onAllNodesWithText("macht")
            .assertCountEquals(2)

        composeRule
            .onAllNodesWithText("machen")
            .assertCountEquals(4)
    }

    // 7. Проверка формы Präteritum

    @Test
    fun conjugationDialogDisplaysPraeteritumForms() {
        openConjugationDialog()

        composeRule
            .onAllNodesWithText("machte")
            .assertCountEquals(2)
    }

    // 8. Проверка формы Perfekt

    @Test
    fun conjugationDialogDisplaysPerfektForms() {
        openConjugationDialog()

        composeRule
            .onNodeWithText("habe gemacht")
            .assertIsDisplayed()
    }

    // 9. Проверка формы Futur I

    @Test
    fun conjugationDialogDisplaysFuturForms() {
        openConjugationDialog()

        composeRule
            .onNodeWithText("werde machen")
            .performScrollTo()
            .assertIsDisplayed()
    }

    // 10. Диалог закрывается

    @Test
    fun conjugationDialogCanBeClosed() {
        openConjugationDialog()

        composeRule
            .onNodeWithText("Закрыть")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Закрыть")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onAllNodesWithText("Präsens (Настоящее)")
            .assertCountEquals(0)
    }

    // 11. Настройки позволяют выбрать фильтр глаголов

    @Test
    fun verbFilterCanBeSelected() {
        launchLearning()

        composeRule
            .onNodeWithText("⚙️")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText("Глаголы")
            .performClick()

        composeRule.waitForIdle()

        composeRule
            .onNodeWithText("machen")
            .assertIsDisplayed()
    }

    // 12. В базе сохранён тестовый глагол

    @Test
    fun testVerbIsSavedCorrectly() {
        val word = runBlocking {
            database.dictionaryDao().getWordById(wordId)
        }

        assertEquals("machen", word?.germanWord)
        assertEquals("делать", word?.translation)
        assertEquals("VERB", word?.wordType)
    }
}