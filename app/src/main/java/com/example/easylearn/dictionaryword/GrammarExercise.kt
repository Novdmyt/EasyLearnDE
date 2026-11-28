package com.example.easylearn.dictionaryword

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grammar_exercises")
data class GrammarExercise(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Немецкое слово
    val germanWord: String,

    // Артикль: der, die или das
    val article: String,

    // Перевод на русский
    val translation: String,

    // Пример на немецком
    val exampleGerman: String = "",

    // Перевод примера
    val exampleRussian: String = "",

    // Уровень сложности: 1, 2 или 3
    val difficultyLevel: Int = 1,

    // Количество правильных ответов
    val timesCorrect: Int = 0,

    // Количество ошибок
    val timesWrong: Int = 0,

    // Дата последней тренировки
    val lastPracticedAt: Long? = null,

    // Дата добавления задания
    val createdAt: Long = System.currentTimeMillis()
)