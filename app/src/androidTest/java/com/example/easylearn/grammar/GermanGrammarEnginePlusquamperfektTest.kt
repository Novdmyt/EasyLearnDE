package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEnginePlusquamperfektTest {

    private val topic = GermanGrammarBook.allTopics
        .first { it.id == "b1_plusquamperfekt" }

    private fun generateExercise(
        infinitive: String,
        translation: String
    ): GrammarExercise {

        val word = DictionaryWord(
            id = 1,
            germanWord = infinitive,
            translation = translation,
            wordType = "VERB"
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic,
            listOf(word)
        )

        assertFalse(
            "Для глагола $infinitive должно быть создано упражнение",
            exercises.isEmpty()
        )

        return exercises.first()
    }

    @Test
    fun regularVerbUsesHatte() {

        val exercise = generateExercise(
            "arbeiten",
            "работать"
        )

        assertEquals(
            "Ich hatte schon gearbeitet.",
            exercise.expectedGerman
        )
    }

    @Test
    fun movementVerbUsesWar() {

        val exercise = generateExercise(
            "gehen",
            "идти"
        )

        assertEquals(
            "Ich war schon gegangen.",
            exercise.expectedGerman
        )
    }

    @Test
    fun separableVerbUsesCorrectPartizip2() {

        val exercise = generateExercise(
            "aufstehen",
            "вставать"
        )

        assertEquals(
            "Ich war schon aufgestanden.",
            exercise.expectedGerman
        )
    }

    @Test
    fun inseparableVerbUsesCorrectPartizip2() {

        val exercise = generateExercise(
            "besuchen",
            "посещать"
        )

        assertEquals(
            "Ich hatte schon besucht.",
            exercise.expectedGerman
        )
    }

    @Test
    fun verbEndingInIerenUsesCorrectPartizip2() {

        val exercise = generateExercise(
            "studieren",
            "учиться"
        )

        assertEquals(
            "Ich hatte schon studiert.",
            exercise.expectedGerman
        )
    }

    @Test
    fun allExercisesHaveCorrectStructure() {

        val verbs = listOf(
            DictionaryWord(
                id = 1,
                germanWord = "arbeiten",
                translation = "работать",
                wordType = "VERB"
            ),
            DictionaryWord(
                id = 2,
                germanWord = "gehen",
                translation = "идти",
                wordType = "VERB"
            ),
            DictionaryWord(
                id = 3,
                germanWord = "aufstehen",
                translation = "вставать",
                wordType = "VERB"
            )
        )

        val exercises = GermanGrammarEngine.generateForTopic(
            topic,
            verbs
        )

        assertEquals(3, exercises.size)

        exercises.forEach { exercise ->

            assertEquals(
                "b1_plusquamperfekt",
                exercise.topicId
            )

            assertEquals(
                "hatte/war + Partizip II",
                exercise.structureFormula
            )

            assertTrue(
                exercise.expectedGerman.startsWith("Ich ")
            )

            assertTrue(
                exercise.expectedGerman.endsWith(".")
            )

            assertTrue(
                exercise.expectedGerman.contains("schon")
            )
        }
    }
}