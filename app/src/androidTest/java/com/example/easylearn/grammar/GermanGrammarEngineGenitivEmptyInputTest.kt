package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineGenitivEmptyInputTest {

    @Test
    fun generatesNoExercisesForEmptyDictionary() {

        val topic = GermanGrammarBook.getById("b1_genitiv")!!

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = emptyList()
        )

        assertTrue(
            "Для пустого словаря упражнения создаваться не должны",
            exercises.isEmpty()
        )
    }

    @Test
    fun generatesNoExercisesForInvalidNouns() {

        val topic = GermanGrammarBook.getById("b1_genitiv")!!

        val words = listOf(
            DictionaryWord(
                germanWord = "Haus",
                translation = "дом",
                article = null,
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "Buch",
                translation = "книга",
                article = "invalid",
                wordType = "NOUN"
            ),
            DictionaryWord(
                germanWord = "gehen",
                translation = "идти",
                article = null,
                wordType = "VERB"
            ),
            DictionaryWord(
                germanWord = "schön",
                translation = "красивый",
                article = null,
                wordType = "ADJECTIVE"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertTrue(
            "Из неподходящих слов упражнения Genitiv создаваться не должны",
            exercises.isEmpty()
        )
    }
}