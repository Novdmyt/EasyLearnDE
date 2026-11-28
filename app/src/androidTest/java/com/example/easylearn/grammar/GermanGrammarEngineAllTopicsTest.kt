package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineAllTopicsTest {

    private val testWords = listOf(

        // =========================================
        // ГЛАГОЛЫ
        // =========================================

        createVerb(1, "sein", "быть"),
        createVerb(2, "haben", "иметь"),
        createVerb(3, "werden", "становиться"),
        createVerb(4, "kommen", "приходить"),
        createVerb(5, "machen", "делать"),
        createVerb(6, "arbeiten", "работать"),
        createVerb(7, "gehen", "идти"),
        createVerb(8, "fahren", "ехать"),
        createVerb(9, "sprechen", "говорить"),
        createVerb(10, "lernen", "учить"),
        createVerb(11, "lesen", "читать"),
        createVerb(12, "schreiben", "писать"),
        createVerb(13, "öffnen", "открывать"),
        createVerb(14, "schließen", "закрывать"),
        createVerb(15, "bauen", "строить"),
        createVerb(16, "reparieren", "ремонтировать"),
        createVerb(17, "kaufen", "покупать"),
        createVerb(18, "verkaufen", "продавать"),
        createVerb(19, "prüfen", "проверять"),
        createVerb(20, "bearbeiten", "обрабатывать"),
        createVerb(21, "lösen", "решать"),
        createVerb(22, "erledigen", "выполнять"),
        createVerb(23, "beachten", "учитывать"),
        createVerb(24, "vermeiden", "избегать"),
        createVerb(25, "kontrollieren", "контролировать"),
        createVerb(26, "untersuchen", "исследовать"),
        createVerb(27, "verwenden", "использовать"),
        createVerb(28, "berücksichtigen", "учитывать"),
        createVerb(29, "erklären", "объяснять"),
        createVerb(30, "beantworten", "отвечать"),
        createVerb(31, "übersetzen", "переводить"),
        createVerb(32, "organisieren", "организовывать"),
        createVerb(33, "reinigen", "чистить"),
        createVerb(34, "beschädigen", "повреждать"),
        createVerb(35, "vorbereiten", "подготавливать"),
        createVerb(36, "reservieren", "бронировать"),
        createVerb(37, "ändern", "изменять"),
        createVerb(38, "verbessern", "улучшать"),
        createVerb(39, "beschreiben", "описывать"),
        createVerb(40, "einladen", "приглашать"),
        createVerb(41, "informieren", "информировать"),
        createVerb(42, "planen", "планировать"),
        createVerb(43, "erstellen", "создавать"),
        createVerb(44, "produzieren", "производить"),
        createVerb(45, "zerstören", "разрушать"),
        createVerb(46, "benutzen", "использовать"),
        createVerb(47, "bezahlen", "оплачивать"),
        createVerb(48, "liefern", "доставлять"),
        createVerb(49, "entwickeln", "разрабатывать"),
        createVerb(50, "einladen", "приглашать"),
        createVerb(51, "aufstehen", "вставать"),
        createVerb(52, "anrufen", "звонить"),
        createVerb(53, "besuchen", "посещать"),
        createVerb(54, "erzählen", "рассказывать"),

        // =========================================
        // СУЩЕСТВИТЕЛЬНЫЕ С АРТИКЛЯМИ
        // =========================================

        createNoun(101, "Mann", "мужчина", "der"),
        createNoun(102, "Frau", "женщина", "die"),
        createNoun(103, "Kind", "ребёнок", "das"),
        createNoun(104, "Buch", "книга", "das"),
        createNoun(105, "Lehrer", "учитель", "der"),
        createNoun(106, "Schule", "школа", "die"),
        createNoun(107, "Auto", "автомобиль", "das")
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

    private fun createNoun(
        id: Long,
        germanWord: String,
        translation: String,
        article: String
    ) = DictionaryWord(
        id = id,
        germanWord = germanWord,
        translation = translation,
        article = article,
        wordType = "NOUN"
    )

    @Test
    fun allGrammarTopicsGenerateValidExercises() {

        val topics = GermanGrammarBook.allTopics

        // Проверяем количество тем
        assertEquals(
            "Ожидалось 36 грамматических тем",
            36,
            topics.size
        )

        val allExerciseIds = mutableListOf<Long>()

        topics.forEach { topic ->

            // Генерируем упражнения
            val exercises = GermanGrammarEngine.generateForTopic(
                topic,
                testWords
            )

            // Каждая тема должна создавать упражнения
            assertTrue(
                "Тема ${topic.id} не создала ни одного упражнения",
                exercises.isNotEmpty()
            )

            exercises.forEach { exercise ->

                // Проверяем ID темы
                assertEquals(
                    "Неверный topicId в теме ${topic.id}",
                    topic.id,
                    exercise.topicId
                )

                // Проверяем уровень CEFR
                assertEquals(
                    "Неверный уровень CEFR в теме ${topic.id}",
                    topic.level,
                    exercise.level
                )

                // Проверяем название темы
                assertEquals(
                    "Неверный badgeTitle в теме ${topic.id}",
                    topic.title,
                    exercise.badgeTitle
                )

                // Проверяем обязательные поля
                assertFalse(
                    "Пустой russianPrompt: ${topic.id}",
                    exercise.russianPrompt.isBlank()
                )

                assertFalse(
                    "Пустой structureFormula: ${topic.id}",
                    exercise.structureFormula.isBlank()
                )

                assertFalse(
                    "Пустой expectedGerman: ${topic.id}",
                    exercise.expectedGerman.isBlank()
                )

                assertFalse(
                    "Пустой ruleExplanation: ${topic.id}",
                    exercise.ruleExplanation.isBlank()
                )

                // Проверяем ID
                allExerciseIds.add(exercise.id)
            }
        }

        // Проверяем уникальность ID всех упражнений
        assertEquals(
            "Обнаружены повторяющиеся ID упражнений",
            allExerciseIds.size,
            allExerciseIds.toSet().size
        )

        // Проверяем общее количество упражнений
        assertTrue(
            "Общее количество упражнений слишком маленькое",
            allExerciseIds.size >= topics.size
        )
    }
}