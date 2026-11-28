package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class GermanGrammarEngineFuturTest {

    @Test
    fun generatesCorrectFuturForms() {

        val topic = GermanGrammarBook.getById("b1_futur")

        assertNotNull(topic)

        val words = listOf(
            DictionaryWord(
                germanWord = "arbeiten",
                translation = "работать",
                wordType = "VERB"
            ),
            DictionaryWord(
                germanWord = "lernen",
                translation = "учиться",
                wordType = "VERB"
            ),
            DictionaryWord(
                germanWord = "spielen",
                translation = "играть",
                wordType = "VERB"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic!!,
            words = words
        )

        assertEquals(3, exercises.size)

        assertEquals(
            listOf(
                "Ich werde morgen arbeiten.",
                "Ich werde morgen lernen.",
                "Ich werde morgen spielen."
            ),
            exercises.map { it.expectedGerman }
        )
    }

    @Test
    fun generatesSeparableVerbsCorrectly() {

        val topic = GermanGrammarBook.getById("b1_futur")!!

        val words = listOf(
            DictionaryWord(
                germanWord = "aufstehen",
                translation = "вставать",
                wordType = "VERB"
            ),
            DictionaryWord(
                germanWord = "einkaufen",
                translation = "покупать",
                wordType = "VERB"
            ),
            DictionaryWord(
                germanWord = "anrufen",
                translation = "звонить",
                wordType = "VERB"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(
            listOf(
                "Ich werde morgen aufstehen.",
                "Ich werde morgen einkaufen.",
                "Ich werde morgen anrufen."
            ),
            exercises.map { it.expectedGerman }
        )
    }

    @Test
    fun trimsAndNormalizesInfinitive() {

        val topic = GermanGrammarBook.getById("b1_futur")!!

        val words = listOf(
            DictionaryWord(
                germanWord = " ARBEITEN ",
                translation = "работать",
                wordType = "VERB"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(
            "Ich werde morgen arbeiten.",
            exercises.single().expectedGerman
        )
    }

    @Test
    fun usesFirstTranslationVariant() {

        val topic = GermanGrammarBook.getById("b1_futur")!!

        val words = listOf(
            DictionaryWord(
                germanWord = "lernen",
                translation = "учиться, изучать",
                wordType = "VERB"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic = topic,
            words = words
        )

        assertEquals(
            "Переведите: Я буду учиться завтра.",
            exercises.single().russianPrompt
        )
    }
}