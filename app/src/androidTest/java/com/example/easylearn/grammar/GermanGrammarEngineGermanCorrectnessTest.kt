package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper
import com.example.easylearn.grammar.util.ArticleType
import com.example.easylearn.grammar.util.GrammarCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanGrammarEngineGermanCorrectnessTest {

    private fun verb(
        id: Long,
        infinitive: String
    ) = DictionaryWord(
        id = id,
        germanWord = infinitive,
        translation = "перевод",
        wordType = "VERB"
    )

    private fun noun(
        id: Long,
        word: String,
        article: String
    ) = DictionaryWord(
        id = id,
        germanWord = word,
        translation = "перевод",
        article = article,
        wordType = "NOUN"
    )

    private val testWords = listOf(
        verb(1, "arbeiten"),
        verb(2, "machen"),
        verb(3, "lernen"),
        verb(4, "gehen"),
        verb(5, "kommen"),
        verb(6, "aufstehen"),
        verb(7, "ankommen"),
        verb(8, "lesen"),
        verb(9, "schreiben"),
        verb(10, "besuchen"),
        verb(11, "öffnen"),
        verb(12, "reparieren"),
        verb(13, "prüfen"),
        verb(14, "spielen"),
        verb(15, "fahren"),
        verb(16, "bleiben"),
        verb(17, "sein"),
        verb(18, "haben"),
        verb(19, "werden"),
        verb(20, "müssen"),
        verb(21, "einladen"),
        verb(22, "schließen"),
        verb(23, "lösen"),
        verb(24, "erklären"),
        verb(25, "kontrollieren"),
        verb(26, "vorbereiten"),
        verb(27, "ändern"),
        verb(28, "übersetzen"),
        verb(29, "bauen"),
        verb(30, "erzählen"),

        noun(101, "Mann", "der"),
        noun(102, "Frau", "die"),
        noun(103, "Kind", "das"),
        noun(104, "Buch", "das"),
        noun(105, "Auto", "das"),
        noun(106, "Tisch", "der"),
        noun(107, "Schule", "die"),
        noun(108, "Student", "der"),
        noun(109, "Haus", "das")
    )

    private fun exercises(topicId: String): List<GrammarExercise> {
        val topic = GermanGrammarBook.allTopics
            .firstOrNull { it.id == topicId }

        assertNotNull("Не найдена тема $topicId", topic)

        return GermanGrammarEngine.generateForTopic(
            topic = topic!!,
            words = testWords
        )
    }

    private fun assertAnswer(
        topicId: String,
        expected: String
    ) {
        val generated = exercises(topicId)

        assertTrue(
            "Тема $topicId не создала упражнений",
            generated.isNotEmpty()
        )

        assertTrue(
            "В теме $topicId отсутствует правильный ответ: $expected\n" +
                    "Полученные ответы:\n" +
                    generated.joinToString("\n") { it.expectedGerman },
            generated.any { it.expectedGerman == expected }
        )
    }

    // =========================================================
    // 1. ВСЕ 36 ТЕМ
    // =========================================================

    @Test
    fun all36TopicsGenerateExercises() {

        val topics = GermanGrammarBook.allTopics

        assertEquals(
            "Количество грамматических тем должно быть 36",
            36,
            topics.size
        )

        topics.forEach { topic ->

            val generated = GermanGrammarEngine.generateForTopic(
                topic = topic,
                words = testWords
            )

            assertTrue(
                "Тема ${topic.id} не создала упражнений",
                generated.isNotEmpty()
            )

            generated.forEach { exercise ->

                assertEquals(topic.id, exercise.topicId)
                assertEquals(topic.level, exercise.level)

                assertFalse(
                    "Пустой ответ в теме ${topic.id}",
                    exercise.expectedGerman.isBlank()
                )

                assertFalse(
                    "Двойные пробелы в теме ${topic.id}: " +
                            exercise.expectedGerman,
                    exercise.expectedGerman.contains("  ")
                )

                assertFalse(
                    "Пустое объяснение в теме ${topic.id}",
                    exercise.ruleExplanation.isBlank()
                )

                assertFalse(
                    "Пустая формула в теме ${topic.id}",
                    exercise.structureFormula.isBlank()
                )
            }
        }
    }

    // =========================================================
    // 2. A1
    // =========================================================

    @Test
    fun a1GrammarIsCorrect() {

        assertAnswer(
            "a1_word_order",
            "Ich arbeite heute."
        )

        assertAnswer(
            "a1_questions",
            "Arbeitest du heute?"
        )

        assertAnswer(
            "a1_akkusativ",
            "Ich suche den Mann."
        )

        assertAnswer(
            "a1_negation_kein",
            "Das ist kein Mann."
        )

        assertAnswer(
            "a1_negation_nicht",
            "Ich arbeite heute nicht."
        )

        assertAnswer(
            "a1_modal_verbs",
            "Ich kann arbeiten."
        )

        assertAnswer(
            "a1_imperativ",
            "Arbeiten Sie bitte!"
        )

        assertAnswer(
            "a1_imperativ",
            "Stehen Sie bitte auf!"
        )
    }

    // =========================================================
    // 3. A2
    // =========================================================

    @Test
    fun a2GrammarIsCorrect() {

        assertAnswer(
            "a2_dativ_prepositions",
            "Ich spreche mit dem Mann."
        )

        assertAnswer(
            "a2_akk_prepositions",
            "Ich kaufe das für den Mann."
        )

        assertAnswer(
            "a2_wo_wohin",
            "Ich lege es neben den Mann."
        )

        assertAnswer(
            "a2_wo_wohin",
            "Es liegt neben dem Mann."
        )

        assertAnswer(
            "a2_perfekt_frame",
            "Ich habe gestern gearbeitet."
        )

        assertAnswer(
            "a2_praeteritum",
            "Ich machte gestern."
        )

        assertAnswer(
            "a2_nebensatz_weil",
            "Ich bleibe zu Hause, weil ich heute arbeite."
        )
    }

    // =========================================================
    // 4. B1
    // =========================================================

    @Test
    fun b1GrammarIsCorrect() {

        assertAnswer(
            "b1_futur",
            "Ich werde morgen arbeiten."
        )

        assertAnswer(
            "b1_genitiv",
            "wegen des Mannes."
        )

        assertAnswer(
            "b1_relativsatz",
            "Das ist der Mann, der hier arbeitet."
        )

        assertAnswer(
            "b1_relativsatz",
            "Das ist der Mann, den ich suche."
        )

        assertAnswer(
            "b1_relativsatz",
            "Das ist der Mann, dem ich helfe."
        )

        assertAnswer(
            "b1_relativsatz",
            "Das ist der Mann, dessen Auto hier steht."
        )

        assertAnswer(
            "b1_plusquamperfekt",
            "Ich hatte schon gearbeitet."
        )

        assertAnswer(
            "b1_konjunktiv2",
            "Ich würde gern arbeiten."
        )

        assertAnswer(
            "b1_konjunktiv2",
            "Ich hätte mehr Zeit."
        )

        assertAnswer(
            "b1_konjunktiv2",
            "Ich wäre glücklich."
        )

        assertAnswer(
            "b1_infinitiv_zu",
            "Ich versuche, zu arbeiten."
        )

        assertAnswer(
            "b1_infinitiv_zu",
            "Ich versuche, aufzustehen."
        )
    }

    // =========================================================
    // 5. B2
    // =========================================================

    @Test
    fun b2GrammarIsCorrect() {

        assertAnswer(
            "b2_passiv",
            "Es wird heute gemacht."
        )

        assertAnswer(
            "b2_passiv_praeteritum",
            "Es wurde gestern gemacht."
        )

        assertAnswer(
            "b2_passiv_perfekt",
            "Es ist gestern gemacht worden."
        )

        assertAnswer(
            "b2_passiv_modalverben",
            "Das muss gemacht werden."
        )

        assertAnswer(
            "b2_konjunktiv2_past",
            "Ich hätte gestern gearbeitet."
        )

        assertAnswer(
            "b2_double_conjunctions",
            "Ich mag sowohl den Mann als auch die Frau."
        )

        assertAnswer(
            "b2_indirekte_rede",
            "Er sagt, er arbeite."
        )
    }

    // =========================================================
    // 6. C1
    // =========================================================

    @Test
    fun c1GrammarIsCorrect() {

        assertAnswer(
            "c1_konjunktiv1",
            "Er sagt, er arbeite."
        )

        assertAnswer(
            "c1_tekamolo",
            "Ich arbeite heute gern hier."
        )

        assertAnswer(
            "c1_zustandspassiv",
            "Es ist schon geöffnet."
        )

        assertAnswer(
            "c1_passiversatz",
            "Es ist zu reparieren."
        )

        assertAnswer(
            "c1_subjective_modals",
            "Er dürfte heute arbeiten."
        )
    }

    // =========================================================
    // 7. C2
    // =========================================================

    @Test
    fun c2GrammarIsCorrect() {

        assertAnswer(
            "c2_futur2",
            "Er wird wohl gearbeitet haben."
        )

        assertAnswer(
            "c2_doppelter_infinitiv",
            "weil er hat arbeiten müssen."
        )

        assertAnswer(
            "c2_als_ob",
            "Er tut so, als ob er heute arbeiten würde."
        )

        assertAnswer(
            "c2_sich_lassen",
            "Das lässt sich leicht reparieren."
        )

        assertAnswer(
            "c2_partizip_attribut",
            "das heute gelesene Buch."
        )
    }

    // =========================================================
    // 8. ОТДЕЛЯЕМЫЕ ГЛАГОЛЫ
    // =========================================================

    @Test
    fun separableVerbsAreGeneratedCorrectly() {

        val aufstehen = GermanVerbHelper.autoFill("aufstehen")

        assertEquals("steht auf", aufstehen.praesens)
        assertEquals("stand auf", aufstehen.praeteritum)
        assertEquals("ist aufgestanden", aufstehen.perfekt)

        val ankommen = GermanVerbHelper.autoFill("ankommen")

        assertEquals("kommt an", ankommen.praesens)
        assertEquals("kam an", ankommen.praeteritum)
        assertEquals("ist angekommen", ankommen.perfekt)

        assertAnswer(
            "a1_word_order",
            "Ich stehe heute auf."
        )

        assertAnswer(
            "a1_questions",
            "Stehst du heute auf?"
        )

        assertAnswer(
            "a1_negation_nicht",
            "Ich stehe heute nicht auf."
        )

        assertAnswer(
            "a2_nebensatz_weil",
            "Ich bleibe zu Hause, weil ich heute aufstehe."
        )
    }

    // =========================================================
    // 9. ФОРМЫ ГЛАГОЛОВ
    // =========================================================

    @Test
    fun regularAndIrregularVerbFormsAreCorrect() {

        val arbeiten = GermanVerbHelper.autoFill("arbeiten")

        assertEquals("arbeitet", arbeiten.praesens)
        assertEquals("arbeitete", arbeiten.praeteritum)
        assertEquals("hat gearbeitet", arbeiten.perfekt)

        val machen = GermanVerbHelper.autoFill("machen")

        assertEquals("macht", machen.praesens)
        assertEquals("machte", machen.praeteritum)
        assertEquals("hat gemacht", machen.perfekt)

        val gehen = GermanVerbHelper.autoFill("gehen")

        assertEquals("geht", gehen.praesens)
        assertEquals("ging", gehen.praeteritum)
        assertEquals("ist gegangen", gehen.perfekt)

        val lesen = GermanVerbHelper.autoFill("lesen")

        assertEquals("liest", lesen.praesens)
        assertEquals("las", lesen.praeteritum)
        assertEquals("hat gelesen", lesen.perfekt)

        val schreiben = GermanVerbHelper.autoFill("schreiben")

        assertEquals("schreibt", schreiben.praesens)
        assertEquals("schrieb", schreiben.praeteritum)
        assertEquals("hat geschrieben", schreiben.perfekt)
    }

    // =========================================================
    // 10. СПРЯЖЕНИЕ В PRÄTERITUM
    // =========================================================

    @Test
    fun conjugationUsesCorrectPrateritumForms() {

        val arbeiten = GermanVerbHelper.conjugateAll(
            verb(501, "arbeiten")
        )

        assertEquals(
            "arbeitete",
            arbeiten.praeteritum.first {
                it.pronoun == "ich"
            }.form
        )

        val machen = GermanVerbHelper.conjugateAll(
            verb(502, "machen")
        )

        assertEquals(
            "machte",
            machen.praeteritum.first {
                it.pronoun == "ich"
            }.form
        )

        val gehen = GermanVerbHelper.conjugateAll(
            verb(503, "gehen")
        )

        assertEquals(
            "ging",
            gehen.praeteritum.first {
                it.pronoun == "ich"
            }.form
        )
    }

    // =========================================================
    // 11. АРТИКЛИ И ПАДЕЖИ
    // =========================================================

    @Test
    fun articleDeclensionIsCorrect() {

        assertEquals(
            "der",
            GermanGrammarEngine.declineArticle(
                "der",
                GrammarCase.NOMINATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "den",
            GermanGrammarEngine.declineArticle(
                "der",
                GrammarCase.AKKUSATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "dem",
            GermanGrammarEngine.declineArticle(
                "der",
                GrammarCase.DATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "des",
            GermanGrammarEngine.declineArticle(
                "der",
                GrammarCase.GENITIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "die",
            GermanGrammarEngine.declineArticle(
                "die",
                GrammarCase.AKKUSATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "der",
            GermanGrammarEngine.declineArticle(
                "die",
                GrammarCase.DATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "das",
            GermanGrammarEngine.declineArticle(
                "das",
                GrammarCase.NOMINATIV,
                ArticleType.DEFINITE
            )
        )

        assertEquals(
            "dem",
            GermanGrammarEngine.declineArticle(
                "das",
                GrammarCase.DATIV,
                ArticleType.DEFINITE
            )
        )
    }
}