package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEnginePassivPerfektTest {

    private val topic = GermanGrammarBook.allTopics.first {
        it.id == "b2_passiv_perfekt"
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
    fun generatesExercisesForPassiveVerbs() {
        val words = listOf(
            createVerb(1, "machen", "делать"),
            createVerb(2, "öffnen", "открывать"),
            createVerb(3, "reparieren", "ремонтировать")
        )

        val exercises = generateExercises(words)

        assertEquals(3, exercises.size)
    }

    @Test
    fun machenPassivePerfektFormIsCorrect() {
        val exercises = generateExercises(
            listOf(createVerb(1, "machen", "делать"))
        )

        assertTrue(
            exercises.any {
                it.expectedGerman == "Es ist gestern gemacht worden."
            }
        )
    }

    @Test
    fun oeffnenPassivePerfektFormIsCorrect() {
        val exercises = generateExercises(
            listOf(createVerb(1, "öffnen", "открывать"))
        )

        assertTrue(
            exercises.any {
                it.expectedGerman == "Es ist gestern geöffnet worden."
            }
        )
    }

    @Test
    fun reparierenPassivePerfektFormIsCorrect() {
        val exercises = generateExercises(
            listOf(createVerb(1, "reparieren", "ремонтировать"))
        )

        assertTrue(
            exercises.any {
                it.expectedGerman == "Es ist gestern repariert worden."
            }
        )
    }

    @Test
    fun nonPassiveVerbIsExcluded() {
        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        assertTrue(exercises.isEmpty())
    }

    @Test
    fun allExercisesHaveCorrectTopicId() {
        val words = listOf(
            createVerb(1, "machen", "делать"),
            createVerb(2, "öffnen", "открывать"),
            createVerb(3, "reparieren", "ремонтировать")
        )

        val exercises = generateExercises(words)

        assertFalse(exercises.isEmpty())

        exercises.forEach {
            assertEquals("b2_passiv_perfekt", it.topicId)
        }
    }

    @Test
    fun allExercisesHaveRequiredFields() {
        val words = listOf(
            createVerb(1, "machen", "делать"),
            createVerb(2, "öffnen", "открывать"),
            createVerb(3, "reparieren", "ремонтировать")
        )

        val exercises = generateExercises(words)

        exercises.forEach {
            assertTrue(it.russianPrompt.isNotBlank())
            assertTrue(it.structureFormula.isNotBlank())
            assertTrue(it.expectedGerman.isNotBlank())
            assertTrue(it.ruleExplanation.isNotBlank())
        }
    }

    @Test
    fun allGeneratedExercisesHaveUniqueIds() {
        val words = listOf(
            createVerb(1, "machen", "делать"),
            createVerb(2, "öffnen", "открывать"),
            createVerb(3, "reparieren", "ремонтировать")
        )

        val exercises = generateExercises(words)
        val ids = exercises.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }
}