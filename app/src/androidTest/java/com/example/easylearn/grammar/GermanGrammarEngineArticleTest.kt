package com.example.easylearn.grammar

import com.example.easylearn.grammar.util.ArticleType
import com.example.easylearn.grammar.util.GrammarCase
import org.junit.Assert.assertEquals
import org.junit.Test

class GermanGrammarEngineArticleTest {

    private val expectedArticles = mapOf(
        "der" to mapOf(
            GrammarCase.NOMINATIV to listOf("der", "ein", "kein"),
            GrammarCase.AKKUSATIV to listOf("den", "einen", "keinen"),
            GrammarCase.DATIV to listOf("dem", "einem", "keinem"),
            GrammarCase.GENITIV to listOf("des", "eines", "keines")
        ),
        "die" to mapOf(
            GrammarCase.NOMINATIV to listOf("die", "eine", "keine"),
            GrammarCase.AKKUSATIV to listOf("die", "eine", "keine"),
            GrammarCase.DATIV to listOf("der", "einer", "keiner"),
            GrammarCase.GENITIV to listOf("der", "einer", "keiner")
        ),
        "das" to mapOf(
            GrammarCase.NOMINATIV to listOf("das", "ein", "kein"),
            GrammarCase.AKKUSATIV to listOf("das", "ein", "kein"),
            GrammarCase.DATIV to listOf("dem", "einem", "keinem"),
            GrammarCase.GENITIV to listOf("des", "eines", "keines")
        )
    )

    private val articleTypes = listOf(
        ArticleType.DEFINITE,
        ArticleType.INDEFINITE,
        ArticleType.NEGATION
    )

    private fun checkArticles() {
        expectedArticles.forEach { (baseArticle, cases) ->

            cases.forEach { (grammarCase, expectedForms) ->

                articleTypes.forEachIndexed { index, articleType ->

                    val expected = expectedForms[index]

                    val actual = GermanGrammarEngine.declineArticle(
                        baseArticle = baseArticle,
                        grammarCase = grammarCase,
                        type = articleType
                    )

                    assertEquals(
                        "Ошибка: артикль $baseArticle, " +
                                "падеж $grammarCase, тип $articleType",
                        expected,
                        actual
                    )
                }
            }
        }
    }

    @Test
    fun definiteArticlesAreCorrectInAllCases() {
        articleTypes
            .filter { it == ArticleType.DEFINITE }
            .forEach {
                checkArticles()
            }
    }

    @Test
    fun indefiniteArticlesAreCorrectInAllCases() {
        articleTypes
            .filter { it == ArticleType.INDEFINITE }
            .forEach {
                checkArticles()
            }
    }

    @Test
    fun negativeArticlesAreCorrectInAllCases() {
        articleTypes
            .filter { it == ArticleType.NEGATION }
            .forEach {
                checkArticles()
            }
    }
}