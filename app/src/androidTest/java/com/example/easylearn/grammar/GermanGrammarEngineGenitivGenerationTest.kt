package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class GermanGrammarEngineGenitivGenerationTest {

    @Test
    fun generatesCorrectGenitiveSentences() {

        val topic = GermanGrammarBook.getById("b1_genitiv")

        assertNotNull(topic)

        val words = listOf(
            DictionaryWord(
                germanWord = "Mann",
                translation = "мужчина",
                article = "der",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Kind",
                translation = "ребёнок",
                article = "das",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Student",
                translation = "студент",
                article = "der",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Frau",
                translation = "женщина",
                article = "die",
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
                "wegen des Mannes.",
                "wegen des Kindes.",
                "wegen des Studenten.",
                "wegen der Frau."
            ),
            exercises.map { it.expectedGerman }
        )
    }
}