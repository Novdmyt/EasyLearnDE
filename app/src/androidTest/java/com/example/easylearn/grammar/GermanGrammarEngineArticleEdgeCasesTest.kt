package com.example.easylearn.grammar

import com.example.easylearn.grammar.util.ArticleType
import com.example.easylearn.grammar.util.GrammarCase
import org.junit.Assert.assertEquals
import org.junit.Test

class GermanGrammarEngineArticleEdgeCasesTest {

    @Test
    fun uppercaseArticlesAreHandledCorrectly() {
        assertEquals(
            "den",
            GermanGrammarEngine.declineArticle(
                "DER",
                GrammarCase.AKKUSATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "einer",
            GermanGrammarEngine.declineArticle(
                "DIE",
                GrammarCase.DATIV,
                ArticleType.INDEFINITE
            )
        )

        assertEquals(
            "keines",
            GermanGrammarEngine.declineArticle(
                "DAS",
                GrammarCase.GENITIV,
                ArticleType.NEGATION
            )
        )
    }

    @Test
    fun articlesWithSpacesAreHandledCorrectly() {
        assertEquals(
            "den",
            GermanGrammarEngine.declineArticle(
                " der ",
                GrammarCase.AKKUSATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "einer",
            GermanGrammarEngine.declineArticle(
                " die ",
                GrammarCase.DATIV,
                ArticleType.INDEFINITE
            )
        )

        assertEquals(
            "keines",
            GermanGrammarEngine.declineArticle(
                " das ",
                GrammarCase.GENITIV,
                ArticleType.NEGATION
            )
        )
    }

    @Test
    fun invalidArticlesReturnEmptyString() {
        val invalidArticles = listOf(
            "",
            " ",
            "xyz",
            "ein",
            "kein",
            "derer"
        )

        invalidArticles.forEach { article ->
            val result = GermanGrammarEngine.declineArticle(
                article,
                GrammarCase.NOMINATIV,
                ArticleType.DEFINITE
            )

            assertEquals(
                "Некорректный результат для артикля: '$article'",
                "",
                result
            )
        }
    }
}