package com.example.easylearn.dictionaryui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DictionaryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: DictionaryDatabase
    private lateinit var viewModel: DictionaryViewModel

    // Управление жизненным циклом ViewModel.
    private val viewModelStore = ViewModelStore()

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

        dao.insertWord(
            DictionaryWord(
                germanWord = "Haus",
                translation = "Дом",
                isLearned = false
            )
        )

        dao.insertWord(
            DictionaryWord(
                germanWord = "gehen",
                translation = "Идти",
                isLearned = true,
                wordType = "VERB",
                verbPraesens = "geht",
                verbPraeteritum = "ging",
                verbPerfekt = "ist gegangen"
            )
        )

        dao.insertWord(
            DictionaryWord(
                germanWord = "Wasser",
                translation = "Вода",
                isLearned = false
            )
        )

        val repository = DictionaryRepository(dao)

        viewModel = DictionaryViewModel(repository)

        // Регистрируем ViewModel для корректного уничтожения.
        viewModelStore.put(
            "dictionaryViewModel",
            viewModel
        )
    }

    @After
    fun cleanup() {

        // Сначала отменяем корутины ViewModel.
        viewModelStore.clear()

        // Только после этого закрываем Room.
        database.close()
    }

    private fun launchDictionary() {

        composeRule.setContent {
            DictionaryScreen(viewModel = viewModel)
        }

        // Ждём загрузки слов из Room.
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.allWords.value.size == 3
        }

        composeRule.waitForIdle()
    }

    private fun enterSearch(query: String) {

        composeRule.onNodeWithTag("dictionary_search_field")
            .performTextInput(query)

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.searchQuery.value == query
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {

            val expectedWords = viewModel.allWords.value.filter {
                it.germanWord.contains(query, ignoreCase = true) ||
                        it.translation.contains(query, ignoreCase = true)
            }

            viewModel.displayedWords.value == expectedWords
        }

        composeRule.waitForIdle()
    }

    // 1. Отображение сохранённых слов

    @Test
    fun dictionaryDisplaysSavedWords() {

        launchDictionary()

        composeRule.onNodeWithText("📚 Мой словарь")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Haus")
            .assertIsDisplayed()

        composeRule.onNodeWithText("gehen")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Wasser")
            .assertIsDisplayed()
    }

    // 2. Проверка прогресса

    @Test
    fun dictionaryDisplaysCorrectProgress() {

        launchDictionary()

        composeRule.onNodeWithText("1 / 3 (33%)")
            .assertIsDisplayed()
    }

    // 3. Поиск немецкого слова

    @Test
    fun searchFindsGermanWord() {

        launchDictionary()

        enterSearch("Haus")

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.displayedWords.value.any {
                it.germanWord == "Haus"
            } && viewModel.displayedWords.value.size == 1
        }

        composeRule.onAllNodesWithText("Haus")
            .assertCountEquals(2)

        composeRule.onAllNodesWithText("gehen")
            .assertCountEquals(0)

        composeRule.onAllNodesWithText("Wasser")
            .assertCountEquals(0)
    }

    // 4. Поиск русского перевода

    @Test
    fun searchFindsRussianTranslation() {
        launchDictionary()

        enterSearch("Вода")

        composeRule.onAllNodesWithText("Wasser")
            .assertCountEquals(1)

        composeRule.onAllNodesWithText("Haus")
            .assertCountEquals(0)

        composeRule.onAllNodesWithText("gehen")
            .assertCountEquals(0)
    }

    // 5. Очистка поиска

    @Test
    fun clearSearchRestoresAllWords() {

        launchDictionary()

        enterSearch("Haus")

        composeRule.onNodeWithText("✕")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.searchQuery.value.isEmpty() &&
                    viewModel.displayedWords.value.size == 3
        }

        composeRule.onNodeWithText("Haus")
            .assertIsDisplayed()

        composeRule.onNodeWithText("gehen")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Wasser")
            .assertIsDisplayed()
    }

    // 6. Фильтр выученных слов

    @Test
    fun learnedFilterDisplaysOnlyLearnedWords() {

        launchDictionary()

        composeRule.onNodeWithText("✓ Выученные")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.displayedWords.value.size == 1 &&
                    viewModel.displayedWords.value.firstOrNull()?.isLearned == true
        }

        composeRule.onNodeWithText("gehen")
            .assertIsDisplayed()

        composeRule.onAllNodesWithText("Haus")
            .assertCountEquals(0)

        composeRule.onAllNodesWithText("Wasser")
            .assertCountEquals(0)
    }

    // 7. Фильтр слов в процессе изучения

    @Test
    fun unlearnedFilterDisplaysOnlyUnlearnedWords() {

        launchDictionary()

        composeRule.onNodeWithText("В процессе")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.displayedWords.value.size == 2 &&
                    viewModel.displayedWords.value.all {
                        !it.isLearned
                    }
        }

        composeRule.onNodeWithText("Haus")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Wasser")
            .assertIsDisplayed()

        composeRule.onAllNodesWithText("gehen")
            .assertCountEquals(0)
    }

    // 8. Возврат ко всем словам

    @Test
    fun allFilterRestoresAllWords() {

        launchDictionary()

        composeRule.onNodeWithText("✓ Выученные")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.displayedWords.value.size == 1
        }

        composeRule.onNodeWithText("Все")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.displayedWords.value.size == 3
        }

        composeRule.onNodeWithText("Haus")
            .assertIsDisplayed()

        composeRule.onNodeWithText("gehen")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Wasser")
            .assertIsDisplayed()
    }
}