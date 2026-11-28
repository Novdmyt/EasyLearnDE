package com.example.easylearn.dictionaryword

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanVerbHelperAdvancedTest {

    // ==========================================
    // 1. ИЗМЕНЕНИЕ КОРНЕВОЙ ГЛАСНОЙ
    // ==========================================

    @Test
    fun gebenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("geben")

        assertEquals("gibt", result.praesens)
        assertEquals("gab", result.praeteritum)
        assertEquals("hat gegeben", result.perfekt)
    }

    @Test
    fun lesenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("lesen")

        assertEquals("liest", result.praesens)
        assertEquals("las", result.praeteritum)
        assertEquals("hat gelesen", result.perfekt)
    }

    @Test
    fun schlafenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("schlafen")

        assertEquals("schläft", result.praesens)
        assertEquals("schlief", result.praeteritum)
        assertEquals("hat geschlafen", result.perfekt)
    }

    @Test
    fun laufenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("laufen")

        assertEquals("läuft", result.praesens)
        assertEquals("lief", result.praeteritum)
        assertEquals("ist gelaufen", result.perfekt)
    }

    @Test
    fun tragenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("tragen")

        assertEquals("trägt", result.praesens)
        assertEquals("trug", result.praeteritum)
        assertEquals("hat getragen", result.perfekt)
    }

    // ==========================================
    // 2. ГЛАГОЛЫ НА -ELN И -ERN
    // ==========================================

    @Test
    fun sammelnFullConjugationIsCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "sammeln",
                translation = "собирать",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "sammle",
                "sammelst",
                "sammelt",
                "sammeln",
                "sammelt",
                "sammeln"
            ),
            result.praesens.map { it.form }
        )
    }

    @Test
    fun handelnFullConjugationIsCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "handeln",
                translation = "действовать",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "handle",
                "handelst",
                "handelt",
                "handeln",
                "handelt",
                "handeln"
            ),
            result.praesens.map { it.form }
        )
    }

    @Test
    fun wandernFullConjugationIsCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "wandern",
                translation = "путешествовать",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "wandere",
                "wanderst",
                "wandert",
                "wandern",
                "wandert",
                "wandern"
            ),
            result.praesens.map { it.form }
        )

        assertEquals(
            "ist gewandert",
            GermanVerbHelper.autoFill("wandern").perfekt
        )
    }

    // ==========================================
    // 3. ОТДЕЛЯЕМЫЕ НЕПРАВИЛЬНЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun anfangenFullConjugationIsCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "anfangen",
                translation = "начинать",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "fange an",
                "fängst an",
                "fängt an",
                "fangen an",
                "fangt an",
                "fangen an"
            ),
            result.praesens.map { it.form }
        )

        assertEquals(
            "fing an",
            result.praeteritum[0].form
        )

        assertEquals(
            "habe angefangen",
            result.perfekt[0].form
        )
    }

    @Test
    fun einladenFullConjugationIsCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "einladen",
                translation = "приглашать",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "lade ein",
                "lädst ein",
                "lädt ein",
                "laden ein",
                "ladet ein",
                "laden ein"
            ),
            result.praesens.map { it.form }
        )

        assertEquals(
            "lud ein",
            result.praeteritum[0].form
        )

        assertEquals(
            "habe eingeladen",
            result.perfekt[0].form
        )
    }

    @Test
    fun mitkommenFullConjugationIsCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "mitkommen",
                translation = "идти вместе",
                wordType = "VERB"
            )
        )

        assertEquals("komme mit", result.praesens[0].form)
        assertEquals("kommst mit", result.praesens[1].form)
        assertEquals("kommt mit", result.praesens[2].form)

        assertEquals(
            "bin mitgekommen",
            result.perfekt[0].form
        )
    }

    // ==========================================
    // 4. НЕОТДЕЛЯЕМЫЕ НЕПРАВИЛЬНЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun empfehlenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("empfehlen")

        assertEquals("empfiehlt", result.praesens)
        assertEquals("empfahl", result.praeteritum)
        assertEquals("hat empfohlen", result.perfekt)
    }

    @Test
    fun vergessenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("vergessen")

        assertEquals("vergisst", result.praesens)
        assertEquals("vergaß", result.praeteritum)
        assertEquals("hat vergessen", result.perfekt)
    }

    @Test
    fun verstehenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("verstehen")

        assertEquals("versteht", result.praesens)
        assertEquals("verstand", result.praeteritum)
        assertEquals("hat verstanden", result.perfekt)
    }

    // ==========================================
    // 5. МОДАЛЬНЫЕ ГЛАГОЛЫ — ВСЕ ЛИЦА
    // ==========================================

    @Test
    fun koennenAllPresentFormsAreCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "können",
                translation = "мочь",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "kann",
                "kannst",
                "kann",
                "können",
                "könnt",
                "können"
            ),
            result.praesens.map { it.form }
        )
    }

    @Test
    fun muessenAllPresentFormsAreCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "müssen",
                translation = "должен",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "muss",
                "musst",
                "muss",
                "müssen",
                "müsst",
                "müssen"
            ),
            result.praesens.map { it.form }
        )
    }

    @Test
    fun duerfenAllPresentFormsAreCorrect() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "dürfen",
                translation = "иметь разрешение",
                wordType = "VERB"
            )
        )

        assertEquals(
            listOf(
                "darf",
                "darfst",
                "darf",
                "dürfen",
                "dürft",
                "dürfen"
            ),
            result.praesens.map { it.form }
        )
    }

    // ==========================================
    // 6. СОХРАНЁННЫЕ ФОРМЫ ИЗ СЛОВАРЯ
    // ==========================================

    @Test
    fun savedVerbFormsOverrideAutomaticForms() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "machen",
                translation = "делать",
                wordType = "VERB",
                verbPraesens = "macht",
                verbPraeteritum = "machte",
                verbPerfekt = "hat gemacht"
            )
        )

        assertEquals("macht", result.praesens[2].form)
        assertEquals("machte", result.praeteritum[2].form)
        assertEquals("hat gemacht", result.perfekt[2].form)
    }

    @Test
    fun emptySavedFormsUseAutomaticForms() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "gehen",
                translation = "идти",
                wordType = "VERB"
            )
        )

        assertEquals("geht", result.praesens[2].form)
        assertEquals("ging", result.praeteritum[2].form)
        assertEquals("ist gegangen", result.perfekt[2].form)
    }

    // ==========================================
    // 7. ПРОВЕРКА СТРУКТУРЫ СПРЯЖЕНИЯ
    // ==========================================

    @Test
    fun allTensesContainSixForms() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "geben",
                translation = "давать",
                wordType = "VERB"
            )
        )

        assertEquals(6, result.praesens.size)
        assertEquals(6, result.praeteritum.size)
        assertEquals(6, result.perfekt.size)
        assertEquals(6, result.futur.size)
    }

    @Test
    fun allConjugationRowsHavePronounsAndForms() {
        val result = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "schreiben",
                translation = "писать",
                wordType = "VERB"
            )
        )

        val allRows =
            result.praesens +
                    result.praeteritum +
                    result.perfekt +
                    result.futur

        assertTrue(
            allRows.all {
                it.pronoun.isNotBlank() &&
                        it.form.isNotBlank()
            }
        )
    }
}