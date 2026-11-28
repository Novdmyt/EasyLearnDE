/*package com.example.easylearn.dictionaryword

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DictionaryMigrationTest {

    private val databaseName = "migration_test_database"

    @Test
    fun migrateFromVersion1ToVersion6_preservesExistingWords() = runBlocking {

        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        // Удаляем старую тестовую базу, если она осталась
        context.deleteDatabase(databaseName)

        val databaseFile = context.getDatabasePath(databaseName)
        databaseFile.parentFile?.mkdirs()

        // 1. Создаём настоящую базу версии 1
        val oldDatabase = SQLiteDatabase.openOrCreateDatabase(
            databaseFile,
            null
        )

        oldDatabase.execSQL(
            """
            CREATE TABLE IF NOT EXISTS dictionary_words (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                germanWord TEXT NOT NULL,
                translation TEXT NOT NULL,
                exampleGerman TEXT NOT NULL,
                exampleRussian TEXT NOT NULL,
                isLearned INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )

        // 2. Добавляем два слова в старую базу

        val firstWord = ContentValues().apply {
            put("germanWord", "Haus")
            put("translation", "Дом")
            put("exampleGerman", "Das ist mein Haus.")
            put("exampleRussian", "Это мой дом.")
            put("isLearned", 0)
            put("createdAt", 1000L)
        }

        val secondWord = ContentValues().apply {
            put("germanWord", "gehen")
            put("translation", "Идти")
            put("exampleGerman", "Ich gehe nach Hause.")
            put("exampleRussian", "Я иду домой.")
            put("isLearned", 1)
            put("createdAt", 2000L)
        }

        oldDatabase.insert(
            "dictionary_words",
            null,
            firstWord
        )

        oldDatabase.insert(
            "dictionary_words",
            null,
            secondWord
        )

        // Устанавливаем версию 1
        oldDatabase.version = 1
        oldDatabase.close()

        // 3. Открываем старую базу через Room
        // Room должен самостоятельно выполнить миграции 1 -> 6

        val database = Room.databaseBuilder(
            context,
            DictionaryDatabase::class.java,
            databaseName
        )
            .addMigrations(
                DictionaryDatabase.MIGRATION_1_2,
                DictionaryDatabase.MIGRATION_2_3,
                DictionaryDatabase.MIGRATION_3_4,
                DictionaryDatabase.MIGRATION_4_5,
                DictionaryDatabase.MIGRATION_5_6
            )
            .build()

        try {

            // 4. Проверяем первое слово
            val house = database.dictionaryDao().getWordById(1L)

            assertNotNull("Слово Haus не найдено", house)

            assertEquals("Haus", house?.germanWord)
            assertEquals("Дом", house?.translation)
            assertEquals("Das ist mein Haus.", house?.exampleGerman)
            assertEquals("Это мой дом.", house?.exampleRussian)

            // Проверяем новые поля после миграций
            assertEquals(null, house?.article)
            assertEquals("OTHER", house?.wordType)

            assertEquals("", house?.verbPraesens)
            assertEquals("", house?.verbPraeteritum)
            assertEquals("", house?.verbPerfekt)

            assertEquals(0L, house?.nextReviewAt)
            assertEquals(null, house?.lastReviewedAt)
            assertEquals(0, house?.reviewCount)
            assertEquals(0, house?.repetitionInterval)

            // 5. Проверяем второе слово
            val gehen = database.dictionaryDao().getWordById(2L)

            assertNotNull("Слово gehen не найдено", gehen)

            assertEquals("gehen", gehen?.germanWord)
            assertEquals("Идти", gehen?.translation)
            assertEquals(true, gehen?.isLearned)
            assertEquals("OTHER", gehen?.wordType)

            /// 6. Проверяем количество сохранённых слов напрямую в SQLite
            val cursor = database.openHelper.readableDatabase.query(
                "SELECT COUNT(*) FROM dictionary_words"
            )

            try {
                assertEquals(true, cursor.moveToFirst())
                assertEquals(2, cursor.getInt(0))
            } finally {
                cursor.close()
            }

        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }



}*/