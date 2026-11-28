package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class GermanGrammarEngineGenitivPrepositionsTest {

    @Test
    fun generatesAllThreeGenitivePrepositionsCorrectly() {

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
                germanWord = "Frau",
                translation = "женщина",
                article = "die",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Student",
                translation = "студент",
                article = "der",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Haus",
                translation = "дом",
                article = "das",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Mutter",
                translation = "мать",
                article = "die",
                wordType = "NOUN"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic!!,
            words = words
        )

        assertEquals(6, exercises.size)

        assertEquals(
            listOf(
                "wegen des Mannes.",
                "während des Kindes.",
                "trotz der Frau.",
                "wegen des Studenten.",
                "während des Hauses.",
                "trotz der Mutter."
            ),
            exercises.map { it.expectedGerman }
        )
    }

    @Test
    fun generatesCorrectPrepositionSequence() {

        val topic = GermanGrammarBook.getById("b1_genitiv")!!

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
                germanWord = "Frau",
                translation = "женщина",
                article = "die",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Lehrer",
                translation = "учитель",
                article = "der",
                wordType = "NOUN"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(
            listOf(
                "wegen",
                "während",
                "trotz",
                "wegen"
            ),
            exercises.map {
                it.expectedGerman.substringBefore(" ")
            }
        )
    }
}