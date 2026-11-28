package com.example.easylearn.dictionaryword

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DictionaryWord::class,
        GrammarExercise::class
    ],
    version = 7,
    exportSchema = false
)
abstract class DictionaryDatabase : RoomDatabase() {

    abstract fun dictionaryDao(): DictionaryDao

    abstract fun grammarExerciseDao(): GrammarExerciseDao

    companion object {

        @Volatile
        private var INSTANCE: DictionaryDatabase? = null

        // Миграция с версии 1 на версию 2
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN nextReviewAt INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN lastReviewedAt INTEGER
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN reviewCount INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN repetitionInterval INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
            }
        }

        // Миграция с версии 2 на версию 3
        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS grammar_exercises (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        germanWord TEXT NOT NULL,
                        article TEXT NOT NULL,
                        translation TEXT NOT NULL,
                        exampleGerman TEXT NOT NULL,
                        exampleRussian TEXT NOT NULL,
                        difficultyLevel INTEGER NOT NULL,
                        timesCorrect INTEGER NOT NULL,
                        timesWrong INTEGER NOT NULL,
                        lastPracticedAt INTEGER,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // Миграция с версии 3 на версию 4 — артикль в личном словаре
        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN article TEXT
                    """.trimIndent()
                )
            }
        }

        // Миграция с версии 4 на версию 5 — тип слова
        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN wordType TEXT NOT NULL DEFAULT 'OTHER'
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    UPDATE dictionary_words
                    SET wordType = 'NOUN'
                    WHERE article IS NOT NULL
                    AND article != ''
                    """.trimIndent()
                )
            }
        }

        // Миграция с версии 5 на версию 6 — основные формы глаголов
        internal val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN verbPraesens TEXT NOT NULL DEFAULT ''
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN verbPraeteritum TEXT NOT NULL DEFAULT ''
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN verbPerfekt TEXT NOT NULL DEFAULT ''
                    """.trimIndent()
                )
            }
        }

        // Миграция с версии 6 на версию 7 — признак множественного числа
        internal val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE dictionary_words
                    ADD COLUMN isPlural INTEGER NOT NULL DEFAULT 0
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): DictionaryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DictionaryDatabase::class.java,
                    "easylearn_dictionary_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}