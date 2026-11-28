package com.example.easylearn.grammar

import com.example.easylearn.grammar.util.ArticleType
import com.example.easylearn.grammar.util.GrammarCase
import org.junit.Assert.assertEquals
import org.junit.Test

class GermanGrammarEnginePluralTest {

    private val baseArticles = listOf("der", "die", "das")

    @Test
    fun definitePluralArticlesAreCorrect() {
        val expected = mapOf(
            GrammarCase.NOMINATIV to "die",
            GrammarCase.AKKUSATIV to "die",
            GrammarCase.DATIV to "den",
            GrammarCase.GENITIV to "der"
        )

        baseArticles.forEach { article ->
            expected.forEach { (grammarCase, expectedArticle) ->

                val actual = GermanGrammarEngine.declineArticle(
                    baseArticle = article,
                    grammarCase = grammarCase,
                    type = ArticleType.DEFINITE,
                    isPlural = true
                )

                assertEquals(
                    "Ошибка DEFINITE: $article, $grammarCase",
                    expectedArticle,
                    actual
                )
            }
        }
    }

    @Test
    fun indefinitePluralArticlesAreEmpty() {
        baseArticles.forEach { article ->
            GrammarCase.values().forEach { grammarCase ->

                val actual = GermanGrammarEngine.declineArticle(
                    baseArticle = article,
                    grammarCase = grammarCase,
                    type = ArticleType.INDEFINITE,
                    isPlural = true
                )

                assertEquals(
                    "Ошибка INDEFINITE: $article, $grammarCase",
                    "",
                    actual
                )
            }
        }
    }

    @Test
    fun negativePluralArticlesAreCorrect() {
        val expected = mapOf(
            GrammarCase.NOMINATIV to "keine",
            GrammarCase.AKKUSATIV to "keine",
            GrammarCase.DATIV to "keinen",
            GrammarCase.GENITIV to "keiner"
        )

        baseArticles.forEach { article ->
            expected.forEach { (grammarCase, expectedArticle) ->

                val actual = GermanGrammarEngine.declineArticle(
                    baseArticle = article,
                    grammarCase = grammarCase,
                    type = ArticleType.NEGATION,
                    isPlural = true
                )

                assertEquals(
                    "Ошибка NEGATION: $article, $grammarCase",
                    expectedArticle,
                    actual
                )
            }
        }
    }
}