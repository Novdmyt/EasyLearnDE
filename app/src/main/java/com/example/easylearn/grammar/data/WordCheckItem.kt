package com.example.easylearn.grammar.data

data class WordCheckItem(
    val userWord: String,
    val expectedWord: String?,
    val isCorrect: Boolean
)