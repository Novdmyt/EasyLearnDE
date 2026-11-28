package com.example.easylearn.grammar.data

import com.example.easylearn.grammar.util.ErrorSeverity

data class GrammarCheckResult(
    val severity: ErrorSeverity,
    val title: String,
    val matchedTarget: String,
    val wordChecks: List<WordCheckItem>,
    val errorReasons: List<String>
)