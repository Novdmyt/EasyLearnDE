package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineIndirekteRedeTest {

    private val topic = GermanGrammarBook.allTopics.first {
        it.id == "b2_indirekte_rede"
    }

    private val verbs = listOf(
        createVerb(1, "sein", "быть"),
        createVerb(2, "haben", "иметь"),
        createVerb(3, "kommen", "приходить"),
        createVerb(4, "arbeiten", "работать"),
        createVerb(5, "machen", "делать")
    )

    private fun createVerb(
        id: Long,
        germanWord: String,
        translation: String
    ) = DictionaryWord(
        id = id,
        germanWord = germanWord,
        translation = translation,
        wordType = "VERB"
    )

    private fun generateExercises() =
        GermanGrammarEngine.generateForTopic(topic, verbs)

    @Test
    fun generatesFiveExercises() {
        val exercises = generateExercises()

        assertEquals(5, exercises.size)
    }

    @Test
    fun seinKonjunktivIIsCorrect() {
        val exercises = generateExercises()

        assertTrue(
            exercises.any {
                it.expectedGerman == "Er sagt, er sei."
            }
        )
    }

    @Test
    fun habenKonjunktivIIsCorrect() {
        val exercises = generateExercises()

        assertTrue(
            exercises.any {
                it.expectedGerman == "Er sagt, er habe."
            }
        )
    }

    @Test
    fun kommenKonjunktivIIsCorrect() {
        val exercises = generateExercises()

        assertTrue(
            exercises.any {
                it.expectedGerman == "Er sagt, er komme."
            }
        )
    }

    @Test
    fun allExercisesHaveCorrectTopicId() {
        val exercises = generateExercises()

        assertTrue(exercises.isNotEmpty())

        exercises.forEach {
            assertEquals("b2_indirekte_rede", it.topicId)
        }
    }

    @Test
    fun allRequiredFieldsAreNotBlank() {
        val exercises = generateExercises()

        exercises.forEach {
            assertFalse(it.russianPrompt.isBlank())
            assertFalse(it.structureFormula.isBlank())
            assertFalse(it.expectedGerman.isBlank())
            assertFalse(it.ruleExplanation.isBlank())
        }
    }

    @Test
    fun allExerciseIdsAreUnique() {
        val exercises = generateExercises()

        val ids = exercises.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun regularVerbsHaveCorrectKonjunktivIForms() {
        val exercises = generateExercises()

        assertTrue(
            exercises.any {
                it.expectedGerman == "Er sagt, er arbeite."
            }
        )

        assertTrue(
            exercises.any {
                it.expectedGerman == "Er sagt, er mache."
            }
        )
    }
}