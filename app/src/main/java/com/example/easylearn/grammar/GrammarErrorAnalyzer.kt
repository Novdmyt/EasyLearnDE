package com.example.easylearn.grammar

import com.example.easylearn.grammar.data.GrammarCheckResult
import com.example.easylearn.grammar.data.WordCheckItem
import com.example.easylearn.grammar.util.ErrorSeverity

object GrammarErrorAnalyzer {
    private val articles = setOf(
        "der", "die", "das", "den", "dem", "des",
        "ein", "eine", "einen", "einem", "einer", "eines",
        "kein", "keine", "keinen", "keinem", "keiner", "keines"
    )

    private val negations = setOf(
        "nicht", "kein", "keine", "keinen", "keinem", "keiner", "keines"
    )

    fun analyze(
        recognizedRaw: String,
        exercise: GrammarExercise
    ): GrammarCheckResult {
        return analyze(
            recognizedRaw = recognizedRaw,
            expectedRaw = exercise.expectedGerman,
            alternatives = exercise.alternativeAnswers,
            ruleExplanation = exercise.ruleExplanation
        )
    }

    fun analyze(
        recognizedRaw: String,
        expectedRaw: String,
        alternatives: List<String> = emptyList(),
        ruleExplanation: String = ""
    ): GrammarCheckResult {
        val allTargets = listOf(expectedRaw) + alternatives

        val bestTarget = allTargets.minByOrNull { target ->
            countDifferences(tokenize(recognizedRaw), tokenize(target))
        } ?: expectedRaw

        val userTokens = tokenize(recognizedRaw)
        val expectedTokens = tokenize(bestTarget)

        if (userTokens.isEmpty()) {
            return GrammarCheckResult(
                severity = ErrorSeverity.WRONG,
                title = "Текст не распознан",
                matchedTarget = bestTarget,
                wordChecks = emptyList(),
                errorReasons = listOf("Попробуй написать крупнее и чётче.")
            )
        }

        // 1. Полное совпадение
        if (userTokens == expectedTokens) {
            return GrammarCheckResult(
                severity = ErrorSeverity.PERFECT,
                title = "Идеально! Грамматика на 100%",
                matchedTarget = bestTarget,
                wordChecks = userTokens.map { WordCheckItem(it, it, true) },
                errorReasons = emptyList()
            )
        }

        val userLower = userTokens.map { it.lowercase() }
        val expectedLower = expectedTokens.map { it.lowercase() }

        // 2. Совпадение без учёта регистра (ошибка только в заглавных буквах)
        if (userLower == expectedLower) {
            val checks = userTokens.zip(expectedTokens).map { (u, e) ->
                WordCheckItem(userWord = u, expectedWord = e, isCorrect = (u == e))
            }
            return GrammarCheckResult(
                severity = ErrorSeverity.ALMOST,
                title = "Почти правильно! Проверь заглавные буквы",
                matchedTarget = bestTarget,
                wordChecks = checks,
                errorReasons = listOf(
                    "В немецком языке все существительные и первое слово предложения всегда пишутся с большой буквы."
                )
            )
        }

        // 3. Слова правильные, но нарушен порядок слов (Satzbau)
        if (userLower.sorted() == expectedLower.sorted()) {
            val checks = userTokens.mapIndexed { index, u ->
                val e = expectedTokens.getOrNull(index)
                WordCheckItem(
                    userWord = u,
                    expectedWord = e,
                    isCorrect = u.equals(e, ignoreCase = true)
                )
            }
            val reasons = mutableListOf(
                "Все слова верные, но нарушен порядок слов (Satzbau). Проверь 2-е место глагола и конец предложения."
            )
            if (ruleExplanation.isNotBlank()) {
                reasons.add("Правило: $ruleExplanation")
            }

            return GrammarCheckResult(
                severity = ErrorSeverity.WRONG,
                title = "Ошибка в порядке слов",
                matchedTarget = bestTarget,
                wordChecks = checks,
                errorReasons = reasons
            )
        }

        // 4. Пословный разбор ошибок
        val maxLen = maxOf(userTokens.size, expectedTokens.size)
        val checks = mutableListOf<WordCheckItem>()
        val reasons = linkedSetOf<String>()

        for (i in 0 until maxLen) {
            val u = userTokens.getOrNull(i)
            val e = expectedTokens.getOrNull(i)

            when {
                u != null && e != null && u == e -> {
                    checks.add(WordCheckItem(u, e, true))
                }
                u != null && e != null && u.equals(e, ignoreCase = true) -> {
                    checks.add(WordCheckItem(u, e, false))
                    reasons.add("Регистр: написано «$u», нужно «$e».")
                }
                u != null && e != null -> {
                    checks.add(WordCheckItem(u, e, false))
                    val uLow = u.lowercase()
                    val eLow = e.lowercase()

                    when {
                        uLow in negations && eLow in negations -> {
                            reasons.add("Отрицание: написано «$u», а здесь нужно «$e» (kein — перед существительным, nicht — для глагола).")
                        }
                        uLow in articles && eLow in articles -> {
                            reasons.add("Артикль / Падеж: написано «$u», а по правилу нужно «$e».")
                        }
                        else -> {
                            reasons.add("Слово #${i + 1}: написано «$u», ожидалось «$e».")
                        }
                    }
                }
                u == null && e != null -> {
                    checks.add(WordCheckItem("___", e, false))
                    reasons.add("Пропущено слово: «$e».")
                }
                u != null && e == null -> {
                    checks.add(WordCheckItem(u, null, false))
                    reasons.add("Лишнее слово: «$u».")
                }
            }
        }

        if (ruleExplanation.isNotBlank()) {
            reasons.add("Правило: $ruleExplanation")
        }

        return GrammarCheckResult(
            severity = ErrorSeverity.WRONG,
            title = "Есть ошибки — разберём их",
            matchedTarget = bestTarget,
            wordChecks = checks,
            errorReasons = reasons.toList()
        )
    }

    private fun tokenize(text: String): List<String> {
        return text
            .replace(Regex("[.,!?;:„“\"()]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
    }

    private fun countDifferences(a: List<String>, b: List<String>): Int {
        val maxLen = maxOf(a.size, b.size)
        var diff = 0
        for (i in 0 until maxLen) {
            if (a.getOrNull(i)?.lowercase() != b.getOrNull(i)?.lowercase()) diff++
        }
        return diff
    }
}