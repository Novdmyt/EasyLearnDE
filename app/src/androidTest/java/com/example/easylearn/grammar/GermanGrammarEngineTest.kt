package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineTest {

    private val testWords = listOf(
        DictionaryWord(
            id = 1,
            germanWord = "Mann",
            translation = "мужчина",
            article = "der",
            wordType = "NOUN"
        ),
        DictionaryWord(
            id = 2,
            germanWord = "Frau",
            translation = "женщина",
            article = "die",
            wordType = "NOUN"
        ),
        DictionaryWord(
            id = 3,
            germanWord = "Kind",
            translation = "ребёнок",
            article = "das",
            wordType = "NOUN"
        ),
        DictionaryWord(
            id = 4,
            germanWord = "arbeiten",
            translation = "работать",
            wordType = "VERB",
            verbPraesens = "arbeitet",
            verbPraeteritum = "arbeitete",
            verbPerfekt = "hat gearbeitet"
        ),
        DictionaryWord(
            id = 5,
            germanWord = "gehen",
            translation = "идти",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 6,
            germanWord = "machen",
            translation = "делать",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 7,
            germanWord = "lernen",
            translation = "учить",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 8,
            germanWord = "schreiben",
            translation = "писать",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 11,
            germanWord = "prüfen",
            translation = "проверять",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 12,
            germanWord = "lösen",
            translation = "решать",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 13,
            germanWord = "öffnen",
            translation = "открывать",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 14,
            germanWord = "erklären",
            translation = "объяснять",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 15,
            germanWord = "reparieren",
            translation = "ремонтировать",
            wordType = "VERB"
        ),
        DictionaryWord(
            id = 9,
            germanWord = "heute",
            translation = "сегодня",
            wordType = "OTHER"
        ),
        DictionaryWord(
            id = 10,
            germanWord = "morgen",
            translation = "завтра",
            wordType = "OTHER"
        )
    )

    private val topicIds = listOf(
        "a1_word_order",
        "a1_questions",
        "a1_akkusativ",
        "a1_negation_kein",
        "a1_negation_nicht",
        "a1_modal_verbs",
        "a1_imperativ",

        "a2_dativ_prepositions",
        "a2_akk_prepositions",
        "a2_wo_wohin",
        "a2_perfekt_frame",
        "a2_praeteritum",
        "a2_nebensatz_weil",

        "b1_futur",
        "b1_genitiv",
        "b1_relativsatz",
        "b1_plusquamperfekt",
        "b1_konjunktiv2",
        "b1_infinitiv_zu",

        "b2_passiv",
        "b2_passiv_praeteritum",
        "b2_konjunktiv2_past",
        "b2_double_conjunctions",

        "c1_konjunktiv1",
        "c1_tekamolo",
        "c1_zustandspassiv",
        "c1_passiversatz",
        "c1_subjective_modals",

        "c2_futur2",
        "c2_doppelter_infinitiv",
        "c2_als_ob",
        "c2_sich_lassen",
        "c2_partizip_attribut"
    )

    // Получаем реальные объекты GrammarTopicRule из каталога.
    private val topics = GermanGrammarBook.allTopics.filter {
        it.id in topicIds
    }

    @Test
    fun emptyWordListReturnsNoExercises() {

        topics.forEach { topic ->

            val result = GermanGrammarEngine.generateForTopic(
                topic,
                emptyList()
            )

            assertTrue(
                "Тема ${topic.id} должна возвращать пустой список без слов",
                result.isEmpty()
            )
        }
    }

    @Test
    fun allExpectedTopicsExist() {

        val actualIds = topics.map { it.id }.toSet()

        topicIds.forEach { expectedId ->

            assertTrue(
                "Тема $expectedId отсутствует в GermanGrammarBook",
                expectedId in actualIds
            )
        }
    }

    @Test
    fun everyGrammarTopicCanBeGenerated() {

        topics.forEach { topic ->

            val result = GermanGrammarEngine.generateForTopic(
                topic,
                testWords
            )

            assertFalse(
                "Тема ${topic.id} не создала ни одного упражнения",
                result.isEmpty()
            )
        }
    }

    @Test
    fun generatedExercisesHaveCorrectTopicId() {

        topics.forEach { topic ->

            val result = GermanGrammarEngine.generateForTopic(
                topic,
                testWords
            )

            result.forEach { exercise ->

                assertEquals(
                    "Неверный topicId",
                    topic.id,
                    exercise.topicId
                )
            }
        }
    }

    @Test
    fun generatedExercisesHaveRequiredText() {

        topics.forEach { topic ->

            val result = GermanGrammarEngine.generateForTopic(
                topic,
                testWords
            )

            result.forEach { exercise ->

                assertTrue(
                    "Пустое русское задание: ${topic.id}",
                    exercise.russianPrompt.isNotBlank()
                )

                assertTrue(
                    "Пустая формула: ${topic.id}",
                    exercise.structureFormula.isNotBlank()
                )

                assertTrue(
                    "Пустой немецкий ответ: ${topic.id}",
                    exercise.expectedGerman.isNotBlank()
                )

                assertTrue(
                    "Нет объяснения правила: ${topic.id}",
                    exercise.ruleExplanation.isNotBlank()
                )
            }
        }
    }

    @Test
    fun generatedExercisesHaveUniqueIdsWithinTopic() {

        topics.forEach { topic ->

            val result = GermanGrammarEngine.generateForTopic(
                topic,
                testWords
            )

            val ids = result.map { it.id }

            assertEquals(
                "Повторяющиеся ID упражнений: ${topic.id}",
                ids.size,
                ids.toSet().size
            )
        }
    }

    @Test
    fun allExercisesHaveValidCefrLevel() {

        topics.forEach { topic ->

            val result = GermanGrammarEngine.generateForTopic(
                topic,
                testWords
            )

            result.forEach { exercise ->

                assertTrue(
                    "Некорректный уровень CEFR: ${topic.id}",
                    exercise.level.name in setOf(
                        "A1", "A2", "B1", "B2", "C1", "C2"
                    )
                )
            }
        }
    }
}