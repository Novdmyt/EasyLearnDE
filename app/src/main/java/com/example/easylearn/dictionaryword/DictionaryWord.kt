package com.example.easylearn.dictionaryword

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dictionary_words")
data class DictionaryWord(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Немецкое слово
    val germanWord: String,

    // Перевод
    val translation: String,

    // Артикль немецкого слова
    val article: String? = null,

    // Тип слова: NOUN, VERB или OTHER
    @ColumnInfo(defaultValue = "'OTHER'")
    val wordType: String = "OTHER",

    // Формы глагола (для wordType == "VERB")
    // Präsens (er/sie/es), например: "fährt" или "macht"
    @ColumnInfo(defaultValue = "''")
    val verbPraesens: String = "",

    // Präteritum (прошедшее), например: "fuhr" или "machte"
    @ColumnInfo(defaultValue = "''")
    val verbPraeteritum: String = "",

    // Perfekt (с haben/sein), например: "ist gefahren" или "hat gemacht"
    @ColumnInfo(defaultValue = "''")
    val verbPerfekt: String = "",

    // Пример на немецком
    val exampleGerman: String = "",

    // Перевод примера
    val exampleRussian: String = "",

    // Изучено ли слово
    val isLearned: Boolean = false,

    // Дата добавления
    val createdAt: Long = System.currentTimeMillis(),

    // Дата следующего повторения
    @ColumnInfo(defaultValue = "0")
    val nextReviewAt: Long = 0,

    // Дата последнего повторения
    val lastReviewedAt: Long? = null,

    // Количество повторений
    @ColumnInfo(defaultValue = "0")
    val reviewCount: Int = 0,

    // Интервал между повторениями в днях
    @ColumnInfo(defaultValue = "0")
    val repetitionInterval: Int = 0,

    // Множественное число (для существительных вида die Äpfel, die Bücher)
    @ColumnInfo(defaultValue = "0")
    val isPlural: Boolean = false
)