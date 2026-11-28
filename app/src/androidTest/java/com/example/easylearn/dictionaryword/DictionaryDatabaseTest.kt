package com.example.easylearn.dictionaryword

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DictionaryDatabaseTest {

    private lateinit var database: DictionaryDatabase
    private lateinit var dictionaryDao: DictionaryDao
    private lateinit var grammarDao: GrammarExerciseDao

    @Before
    fun createDatabase() {
        val context: Context =
            InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            DictionaryDatabase::class.java
        ).allowMainThreadQueries().build()

        dictionaryDao = database.dictionaryDao()
        grammarDao = database.grammarExerciseDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    // 1. Проверяем добавление и чтение слова

    @Test
    fun insertAndReadWord() = runBlocking {

        val word = DictionaryWord(
            germanWord = "Haus",
            translation = "Дом",
            article = "das",
            wordType = "NOUN"
        )

        val id = dictionaryDao.insertWord(word)

        val savedWord = dictionaryDao.getWordById(id)

        assertNotNull(savedWord)
        assertEquals("Haus", savedWord?.germanWord)
        assertEquals("Дом", savedWord?.translation)
        assertEquals("das", savedWord?.article)
        assertEquals("NOUN", savedWord?.wordType)
    }

    // 2. Проверяем сохранение форм глагола

    @Test
    fun insertVerbWithAllForms() = runBlocking {

        val word = DictionaryWord(
            germanWord = "fahren",
            translation = "ехать",
            wordType = "VERB",
            verbPraesens = "fährt",
            verbPraeteritum = "fuhr",
            verbPerfekt = "ist gefahren"
        )

        val id = dictionaryDao.insertWord(word)

        val savedWord = dictionaryDao.getWordById(id)

        assertNotNull(savedWord)
        assertEquals("VERB", savedWord?.wordType)
        assertEquals("fährt", savedWord?.verbPraesens)
        assertEquals("fuhr", savedWord?.verbPraeteritum)
        assertEquals("ist gefahren", savedWord?.verbPerfekt)
    }

    // 3. Проверяем редактирование слова

    @Test
    fun updateWord() = runBlocking {

        val word = DictionaryWord(
            germanWord = "Buch",
            translation = "Книга",
            article = "das",
            wordType = "NOUN"
        )

        val id = dictionaryDao.insertWord(word)

        val savedWord = dictionaryDao.getWordById(id)!!

        val updatedWord = savedWord.copy(
            translation = "Книга (издание)",
            isLearned = true
        )

        dictionaryDao.updateWord(updatedWord)

        val result = dictionaryDao.getWordById(id)

        assertEquals("Книга (издание)", result?.translation)
        assertTrue(result?.isLearned == true)
    }

    // 4. Проверяем удаление слова

    @Test
    fun deleteWord() = runBlocking {

        val word = DictionaryWord(
            germanWord = "Baum",
            translation = "Дерево"
        )

        val id = dictionaryDao.insertWord(word)

        val savedWord = dictionaryDao.getWordById(id)!!

        dictionaryDao.deleteWord(savedWord)

        val result = dictionaryDao.getWordById(id)

        assertNull(result)
    }

    // 5. Проверяем поиск по немецкому слову и переводу

    @Test
    fun searchWords() = runBlocking {

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Apfel",
                translation = "Яблоко"
            )
        )

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Haus",
                translation = "Дом"
            )
        )

        val germanResult = dictionaryDao.searchWords("Apfel").first()

        val russianResult = dictionaryDao.searchWords("Дом").first()

        assertEquals(1, germanResult.size)
        assertEquals("Apfel", germanResult.first().germanWord)

        assertEquals(1, russianResult.size)
        assertEquals("Haus", russianResult.first().germanWord)
    }

    // 6. Проверяем получение всех слов

    @Test
    fun getAllWords() = runBlocking {

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Wasser",
                translation = "Вода"
            )
        )

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Brot",
                translation = "Хлеб"
            )
        )

        val words = dictionaryDao.getAllWords().first()

        assertEquals(2, words.size)
    }

    // 7. Проверяем очередь повторения

    @Test
    fun getWordsForReview() = runBlocking {

        val currentTime = System.currentTimeMillis()

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Haus",
                translation = "Дом",
                nextReviewAt = 0
            )
        )

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Baum",
                translation = "Дерево",
                nextReviewAt = currentTime - 1000
            )
        )

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Wasser",
                translation = "Вода",
                nextReviewAt = currentTime + 86400000
            )
        )

        val reviewWords =
            dictionaryDao.getWordsForReview(currentTime).first()

        assertEquals(2, reviewWords.size)

        assertTrue(
            reviewWords.any { it.germanWord == "Haus" }
        )

        assertTrue(
            reviewWords.any { it.germanWord == "Baum" }
        )

        assertFalse(
            reviewWords.any { it.germanWord == "Wasser" }
        )
    }

    // 8. Проверяем количество слов для повторения

    @Test
    fun getWordsForReviewCount() = runBlocking {

        val currentTime = System.currentTimeMillis()

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Hund",
                translation = "Собака",
                nextReviewAt = 0
            )
        )

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Katze",
                translation = "Кошка",
                nextReviewAt = currentTime - 1000
            )
        )

        dictionaryDao.insertWord(
            DictionaryWord(
                germanWord = "Vogel",
                translation = "Птица",
                nextReviewAt = currentTime + 86400000
            )
        )

        val count =
            dictionaryDao.getWordsForReviewCount(currentTime).first()

        assertEquals(2, count)
    }

    // 9. Проверяем добавление грамматического задания

    @Test
    fun insertAndReadGrammarExercise() = runBlocking {

        val exercise = GrammarExercise(
            germanWord = "Tisch",
            article = "der",
            translation = "Стол",
            exampleGerman = "Der Tisch ist groß.",
            exampleRussian = "Стол большой.",
            difficultyLevel = 2
        )

        val id = grammarDao.insertExercise(exercise)

        val savedExercise = grammarDao.getExerciseById(id)

        assertNotNull(savedExercise)
        assertEquals("Tisch", savedExercise?.germanWord)
        assertEquals("der", savedExercise?.article)
        assertEquals("Стол", savedExercise?.translation)
        assertEquals(2, savedExercise?.difficultyLevel)
    }

    // 10. Проверяем редактирование грамматического задания

    @Test
    fun updateGrammarExercise() = runBlocking {

        val exercise = GrammarExercise(
            germanWord = "Apfel",
            article = "der",
            translation = "Яблоко"
        )

        val id = grammarDao.insertExercise(exercise)

        val saved = grammarDao.getExerciseById(id)!!

        grammarDao.updateExercise(
            saved.copy(
                article = "das",
                timesCorrect = 5
            )
        )

        val updated = grammarDao.getExerciseById(id)

        assertEquals("das", updated?.article)
        assertEquals(5, updated?.timesCorrect)
    }

    // 11. Проверяем удаление грамматического задания

    @Test
    fun deleteGrammarExercise() = runBlocking {

        val exercise = GrammarExercise(
            germanWord = "Kind",
            article = "das",
            translation = "Ребёнок"
        )

        val id = grammarDao.insertExercise(exercise)

        val saved = grammarDao.getExerciseById(id)!!

        grammarDao.deleteExercise(saved)

        val result = grammarDao.getExerciseById(id)

        assertNull(result)
    }
}