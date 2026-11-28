package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineInfinitivZuTest {

    private val topic = GermanGrammarBook.allTopics.first {
        it.id == "b1_infinitiv_zu"
    }

    private fun createVerb(
        id: Long,
        infinitive: String,
        translation: String
    ): DictionaryWord {
        return DictionaryWord(
            id = id,
            germanWord = infinitive,
            translation = translation,
            wordType = "VERB"
        )
    }

    private fun generateExercises(
        words: List<DictionaryWord>
    ): List<GrammarExercise> {
        return GermanGrammarEngine.generateForTopic(
            topic,
            words
        )
    }

    @Test
    fun generatesOneExerciseForEachVerb() {
        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "lernen", "учиться"),
            createVerb(3, "reisen", "путешествовать")
        )

        val exercises = generateExercises(words)

        assertEquals(3, exercises.size)
    }

    @Test
    fun regularVerbZuConstructionIsCorrect() {
        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        assertTrue(
            exercises.any {
                it.expectedGerman == "Ich versuche, zu arbeiten."
            }
        )
    }

    @Test
    fun separableVerbAufstehenIsCorrect() {
        val words = listOf(
            createVerb(1, "aufstehen", "вставать")
        )

        val exercises = generateExercises(words)

        assertTrue(
            exercises.any {
                it.expectedGerman == "Ich versuche, aufzustehen."
            }
        )
    }

    @Test
    fun separableVerbAnrufenIsCorrect() {
        val words = listOf(
            createVerb(1, "anrufen", "звонить")
        )

        val exercises = generateExercises(words)

        assertTrue(
            exercises.any {
                it.expectedGerman == "Ich versuche, anzurufen."
            }
        )
    }

    @Test
    fun inseparableVerbBesuchenIsCorrect() {
        val words = listOf(
            createVerb(1, "besuchen", "посещать")
        )

        val exercises = generateExercises(words)

        assertTrue(
            exercises.any {
                it.expectedGerman == "Ich versuche, zu besuchen."
            }
        )
    }

    @Test
    fun inseparableVerbErzaehlenIsCorrect() {
        val words = listOf(
            createVerb(1, "erzählen", "рассказывать")
        )

        val exercises = generateExercises(words)

        assertTrue(
            exercises.any {
                it.expectedGerman == "Ich versuche, zu erzählen."
            }
        )
    }

    @Test
    fun allExercisesHaveCorrectTopicId() {
        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "aufstehen", "вставать"),
            createVerb(3, "besuchen", "посещать")
        )

        val exercises = generateExercises(words)

        assertFalse(exercises.isEmpty())

        exercises.forEach { exercise ->
            assertEquals("b1_infinitiv_zu", exercise.topicId)
        }
    }

    @Test
    fun allExercisesHaveRequiredFields() {
        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "aufstehen", "вставать"),
            createVerb(3, "besuchen", "посещать")
        )

        val exercises = generateExercises(words)

        exercises.forEach { exercise ->
            assertTrue(exercise.russianPrompt.isNotBlank())
            assertTrue(exercise.structureFormula.isNotBlank())
            assertTrue(exercise.expectedGerman.isNotBlank())
            assertTrue(exercise.ruleExplanation.isNotBlank())
        }
    }

    @Test
    fun allGeneratedExercisesHaveUniqueIds() {
        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "aufstehen", "вставать"),
            createVerb(3, "besuchen", "посещать")
        )

        val exercises = generateExercises(words)
        val ids = exercises.map { it.id }

        assertEquals(
            ids.size,
            ids.toSet().size
        )
    }
}