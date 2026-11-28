package com.example.easylearn.viewmodel

import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.easylearn.dictionaryword.DictionaryDatabase
import com.example.easylearn.dictionaryword.DictionaryRepository
import com.example.easylearn.dictionaryword.DictionaryWord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DictionaryViewModelReviewTest {

    private lateinit var database: DictionaryDatabase
    private lateinit var viewModel: DictionaryViewModel
    private lateinit var viewModelStore: ViewModelStore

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

        val repository = DictionaryRepository(
            database.dictionaryDao()
        )

        viewModel = DictionaryViewModel(repository)

        viewModelStore = ViewModelStore()
        viewModelStore.put("reviewTestViewModel", viewModel)
    }

    @After
    fun cleanup() {
        viewModelStore.clear()
        database.close()
    }

    private suspend fun checkReview(
        result: ReviewResult,
        initialInterval: Int,
        expectedInterval: Int,
        expectedDelay: Long
    ) {

        val dao = database.dictionaryDao()

        val originalWord = DictionaryWord(
            germanWord = "lernen",
            translation = "учить",
            repetitionInterval = initialInterval,
            reviewCount = 2,
            nextReviewAt = 0
        )

        val id = dao.insertWord(originalWord)

        val savedWord = originalWord.copy(id = id)

        val startTime = System.currentTimeMillis()

        viewModel.reviewWord(savedWord, result)

        val updatedWord = withTimeout(5_000) {

            while (true) {

                val word = dao.getWordById(id)

                if (
                    word != null &&
                    word.reviewCount == 3 &&
                    word.lastReviewedAt != null
                ) {
                    return@withTimeout word
                }

                delay(20)
            }

            @Suppress("UNREACHABLE_CODE")
            savedWord
        }

        val finishTime = System.currentTimeMillis()

        assertEquals(
            "Неправильный интервал повторения",
            expectedInterval,
            updatedWord.repetitionInterval
        )

        assertEquals(
            "Неправильно увеличен счётчик повторений",
            3,
            updatedWord.reviewCount
        )

        assertNotNull(
            "Не сохранено время последнего повторения",
            updatedWord.lastReviewedAt
        )

        assertTrue(
            "Время последнего повторения некорректно: " +
                    "lastReviewedAt=${updatedWord.lastReviewedAt}, " +
                    "finishTime=$finishTime",
            updatedWord.lastReviewedAt!! > 0L &&
                    updatedWord.lastReviewedAt!! <= finishTime
        )

        assertEquals(
            "Неправильно рассчитано следующее повторение",
            updatedWord.lastReviewedAt!! + expectedDelay,
            updatedWord.nextReviewAt
        )

        val reviewQueue = dao
            .getWordsForReview(System.currentTimeMillis())
            .first()

        assertTrue(
            "Слово с будущей датой повторения попало в очередь",
            reviewQueue.none { it.id == id }
        )
    }

    // ==========================================
    // ПЕРВОЕ ПОВТОРЕНИЕ
    // ==========================================

    @Test
    fun forgotFirstReviewIsAfterTenMinutes() = runBlocking {

        checkReview(
            result = ReviewResult.FORGOT,
            initialInterval = 0,
            expectedInterval = 0,
            expectedDelay = 10 * 60 * 1000L
        )
    }

    @Test
    fun hardFirstReviewIsAfterOneDay() = runBlocking {

        checkReview(
            result = ReviewResult.HARD,
            initialInterval = 0,
            expectedInterval = 1,
            expectedDelay = 1 * 24 * 60 * 60 * 1000L
        )
    }

    @Test
    fun goodFirstReviewIsAfterThreeDays() = runBlocking {

        checkReview(
            result = ReviewResult.GOOD,
            initialInterval = 0,
            expectedInterval = 3,
            expectedDelay = 3 * 24 * 60 * 60 * 1000L
        )
    }

    @Test
    fun easyFirstReviewIsAfterSevenDays() = runBlocking {

        checkReview(
            result = ReviewResult.EASY,
            initialInterval = 0,
            expectedInterval = 7,
            expectedDelay = 7 * 24 * 60 * 60 * 1000L
        )
    }

    // ==========================================
    // ПОВТОРНОЕ ПОВТОРЕНИЕ
    // Начальный интервал — 4 дня
    // ==========================================

    @Test
    fun hardIncreasesIntervalByTwentyPercent() = runBlocking {

        checkReview(
            result = ReviewResult.HARD,
            initialInterval = 4,
            expectedInterval = 5,
            expectedDelay = 5 * 24 * 60 * 60 * 1000L
        )
    }

    @Test
    fun goodDoublesInterval() = runBlocking {

        checkReview(
            result = ReviewResult.GOOD,
            initialInterval = 4,
            expectedInterval = 8,
            expectedDelay = 8 * 24 * 60 * 60 * 1000L
        )
    }

    @Test
    fun easyMultipliesIntervalByTwoPointFive() = runBlocking {

        checkReview(
            result = ReviewResult.EASY,
            initialInterval = 4,
            expectedInterval = 10,
            expectedDelay = 10 * 24 * 60 * 60 * 1000L
        )
    }

    @Test
    fun forgotResetsIntervalToZero() = runBlocking {

        checkReview(
            result = ReviewResult.FORGOT,
            initialInterval = 4,
            expectedInterval = 0,
            expectedDelay = 10 * 60 * 1000L
        )
    }
}