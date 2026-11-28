package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineKonjunktiv2Test {

    private val topic = GermanGrammarBook.allTopics.first {
        it.id == "b1_konjunktiv2"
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

    // =====================================================
    // TEST 1 — КОЛИЧЕСТВО УПРАЖНЕНИЙ
    // =====================================================

    @Test
    fun generatesFourteenExercisesForThreeVerbs() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "lernen", "учиться"),
            createVerb(3, "reisen", "путешествовать")
        )

        val exercises = generateExercises(words)

        assertEquals(14, exercises.size)
    }

    // =====================================================
    // TEST 2 — WÜRDE
    // =====================================================

    @Test
    fun generatesWuerdeConstructionCorrectly() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        val exercise = exercises.firstOrNull {
            it.expectedGerman == "Ich würde gern arbeiten."
        }

        assertTrue(
            "Упражнение с würde не найдено",
            exercise != null
        )

        assertEquals(
            "würde + Infinitiv",
            exercise!!.structureFormula
        )
    }

    // =====================================================
    // TEST 3 — KÖNNTE
    // =====================================================

    @Test
    fun generatesKoennteConstructionCorrectly() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        val exercise = exercises.firstOrNull {
            it.expectedGerman == "Ich könnte arbeiten."
        }

        assertTrue(
            "Упражнение с könnte не найдено",
            exercise != null
        )

        assertEquals(
            "könnte + Infinitiv",
            exercise!!.structureFormula
        )
    }

    // =====================================================
    // TEST 4 — MÜSSTE
    // =====================================================

    @Test
    fun generatesMuessteConstructionCorrectly() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        val exercise = exercises.firstOrNull {
            it.expectedGerman == "Ich müsste arbeiten."
        }

        assertTrue(
            "Упражнение с müsste не найдено",
            exercise != null
        )

        assertEquals(
            "müsste + Infinitiv",
            exercise!!.structureFormula
        )
    }

    // =====================================================
    // TEST 5 — SOLLTE
    // =====================================================

    @Test
    fun generatesSollteConstructionCorrectly() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        val exercise = exercises.firstOrNull {
            it.expectedGerman == "Ich sollte arbeiten."
        }

        assertTrue(
            "Упражнение с sollte не найдено",
            exercise != null
        )

        assertEquals(
            "sollte + Infinitiv",
            exercise!!.structureFormula
        )
    }

    // =====================================================
    // TEST 6 — HÄTTE
    // =====================================================

    @Test
    fun generatesHaetteConstructionCorrectly() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        val exercise = exercises.firstOrNull {
            it.expectedGerman == "Ich hätte mehr Zeit."
        }

        assertTrue(
            "Упражнение с hätte не найдено",
            exercise != null
        )

        assertEquals(
            "Ich hätte + Nomen",
            exercise!!.structureFormula
        )
    }

    // =====================================================
    // TEST 7 — WÄRE
    // =====================================================

    @Test
    fun generatesWaereConstructionCorrectly() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать")
        )

        val exercises = generateExercises(words)

        val exercise = exercises.firstOrNull {
            it.expectedGerman == "Ich wäre glücklich."
        }

        assertTrue(
            "Упражнение с wäre не найдено",
            exercise != null
        )

        assertEquals(
            "Ich wäre + Adjektiv",
            exercise!!.structureFormula
        )
    }

    // =====================================================
    // TEST 8 — ОТДЕЛЯЕМЫЙ ГЛАГОЛ AUFSTEHEN
    // =====================================================

    @Test
    fun separableVerbAufstehenIsGeneratedCorrectly() {

        val words = listOf(
            createVerb(1, "aufstehen", "вставать")
        )

        val exercises = generateExercises(words)

        val expectedAnswers = listOf(
            "Ich würde gern aufstehen.",
            "Ich könnte aufstehen.",
            "Ich müsste aufstehen.",
            "Ich sollte aufstehen."
        )

        expectedAnswers.forEach { expected ->

            assertTrue(
                "Не найдено правильное предложение: $expected",
                exercises.any {
                    it.expectedGerman == expected
                }
            )
        }

        assertEquals(6, exercises.size)
    }

    // =====================================================
    // TEST 9 — ВСЕ КОНСТРУКЦИИ ДЛЯ КАЖДОГО ГЛАГОЛА
    // =====================================================

    @Test
    fun everyVerbGetsFourKonjunktivConstructions() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "lernen", "учиться"),
            createVerb(3, "reisen", "путешествовать")
        )

        val exercises = generateExercises(words)

        val constructions = listOf(
            "würde + Infinitiv",
            "könnte + Infinitiv",
            "müsste + Infinitiv",
            "sollte + Infinitiv"
        )

        words.forEach { word ->

            constructions.forEach { formula ->

                assertTrue(
                    "Не найдена конструкция $formula для ${word.germanWord}",
                    exercises.any {
                        it.structureFormula == formula &&
                                it.expectedGerman.endsWith(
                                    "${word.germanWord}."
                                )
                    }
                )
            }
        }
    }

    // =====================================================
    // TEST 10 — TOPIC ID
    // =====================================================

    @Test
    fun allExercisesHaveCorrectTopicId() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "lernen", "учиться"),
            createVerb(3, "reisen", "путешествовать")
        )

        val exercises = generateExercises(words)

        assertFalse(exercises.isEmpty())

        exercises.forEach { exercise ->

            assertEquals(
                "b1_konjunktiv2",
                exercise.topicId
            )
        }
    }

    // =====================================================
    // TEST 11 — УНИКАЛЬНЫЕ ID
    // =====================================================

    @Test
    fun allGeneratedExercisesHaveUniqueIds() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "lernen", "учиться"),
            createVerb(3, "reisen", "путешествовать")
        )

        val exercises = generateExercises(words)

        val ids = exercises.map { it.id }

        assertEquals(
            "ID упражнений должны быть уникальными",
            ids.size,
            ids.toSet().size
        )
    }

    // =====================================================
    // TEST 12 — ЗАПОЛНЕННОСТЬ УПРАЖНЕНИЙ
    // =====================================================

    @Test
    fun allGeneratedExercisesHaveRequiredFields() {

        val words = listOf(
            createVerb(1, "arbeiten", "работать"),
            createVerb(2, "lernen", "учиться"),
            createVerb(3, "reisen", "путешествовать")
        )

        val exercises = generateExercises(words)

        assertEquals(14, exercises.size)

        exercises.forEach { exercise ->

            assertTrue(exercise.russianPrompt.isNotBlank())

            assertTrue(exercise.structureFormula.isNotBlank())

            assertTrue(exercise.expectedGerman.isNotBlank())

            assertTrue(exercise.ruleExplanation.isNotBlank())
        }
    }
}