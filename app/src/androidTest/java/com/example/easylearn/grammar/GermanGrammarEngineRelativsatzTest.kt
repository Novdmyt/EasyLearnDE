package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class GermanGrammarEngineRelativsatzTest {

    @Test
    fun generatesAllFourCasesForMasculineNoun() {

        val topic = GermanGrammarBook.getById("b1_relativsatz")
        assertNotNull(topic)

        val words = listOf(
            DictionaryWord(
                germanWord = "Mann",
                translation = "мужчина",
                article = "der",
                wordType = "NOUN"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic!!,
            words = words
        )

        assertEquals(4, exercises.size)

        assertEquals(
            listOf(
                "Das ist der Mann, der hier arbeitet.",
                "Das ist der Mann, den ich suche.",
                "Das ist der Mann, dem ich helfe.",
                "Das ist der Mann, dessen Auto hier steht."
            ),
            exercises.map { it.expectedGerman }
        )
    }

    @Test
    fun generatesAllFourCasesForFeminineNoun() {

        val topic = GermanGrammarBook.getById("b1_relativsatz")!!

        val words = listOf(
            DictionaryWord(
                germanWord = "Frau",
                translation = "женщина",
                article = "die",
                wordType = "NOUN"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(
            listOf(
                "Das ist die Frau, die hier arbeitet.",
                "Das ist die Frau, die ich suche.",
                "Das ist die Frau, der ich helfe.",
                "Das ist die Frau, deren Auto hier steht."
            ),
            exercises.map { it.expectedGerman }
        )
    }

    @Test
    fun generatesAllFourCasesForNeuterNoun() {

        val topic = GermanGrammarBook.getById("b1_relativsatz")!!

        val words = listOf(
            DictionaryWord(
                germanWord = "Kind",
                translation = "ребёнок",
                article = "das",
                wordType = "NOUN"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(
            listOf(
                "Das ist das Kind, das hier arbeitet.",
                "Das ist das Kind, das ich suche.",
                "Das ist das Kind, dem ich helfe.",
                "Das ist das Kind, dessen Auto hier steht."
            ),
            exercises.map { it.expectedGerman }
        )
    }

    @Test
    fun generatesCorrectNumberOfExercisesForAllGenders() {

        val topic = GermanGrammarBook.getById("b1_relativsatz")!!

        val words = listOf(
            DictionaryWord(
                germanWord = "Mann",
                translation = "мужчина",
                article = "der",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Frau",
                translation = "женщина",
                article = "die",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Kind",
                translation = "ребёнок",
                article = "das",
                wordType = "NOUN"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(12, exercises.size)
    }
}