package com.example.easylearn.dictionaryword

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GermanVerbHelperTest {

    // ==========================================
    // 1. СЛАБЫЕ (РЕГУЛЯРНЫЕ) ГЛАГОЛЫ
    // ==========================================

    @Test
    fun machenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("machen")

        assertEquals("macht", result.praesens)
        assertEquals("machte", result.praeteritum)
        assertEquals("hat gemacht", result.perfekt)
    }

    @Test
    fun lernenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("lernen")

        assertEquals("lernt", result.praesens)
        assertEquals("lernte", result.praeteritum)
        assertEquals("hat gelernt", result.perfekt)
    }

    @Test
    fun spielenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("spielen")

        assertEquals("spielt", result.praesens)
        assertEquals("spielte", result.praeteritum)
        assertEquals("hat gespielt", result.perfekt)
    }

    @Test
    fun arbeitenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("arbeiten")

        assertEquals("arbeitet", result.praesens)
        assertEquals("arbeitete", result.praeteritum)
        assertEquals("hat gearbeitet", result.perfekt)
    }

    @Test
    fun sammelnFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("sammeln")

        assertEquals("sammelt", result.praesens)
        assertEquals("sammelte", result.praeteritum)
        assertEquals("hat gesammelt", result.perfekt)
    }

    @Test
    fun wandernFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("wandern")

        assertEquals("wandert", result.praesens)
        assertEquals("wanderte", result.praeteritum)
        assertEquals("ist gewandert", result.perfekt)
    }

    // ==========================================
    // 2. СИЛЬНЫЕ (НЕПРАВИЛЬНЫЕ) ГЛАГОЛЫ
    // ==========================================

    @Test
    fun gehenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("gehen")

        assertEquals("geht", result.praesens)
        assertEquals("ging", result.praeteritum)
        assertEquals("ist gegangen", result.perfekt)
    }

    @Test
    fun sehenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("sehen")

        assertEquals("sieht", result.praesens)
        assertEquals("sah", result.praeteritum)
        assertEquals("hat gesehen", result.perfekt)
    }

    @Test
    fun fahrenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("fahren")

        assertEquals("fährt", result.praesens)
        assertEquals("fuhr", result.praeteritum)
        assertEquals("ist gefahren", result.perfekt)
    }

    @Test
    fun schreibenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("schreiben")

        assertEquals("schreibt", result.praesens)
        assertEquals("schrieb", result.praeteritum)
        assertEquals("hat geschrieben", result.perfekt)
    }

    @Test
    fun sprechenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("sprechen")

        assertEquals("spricht", result.praesens)
        assertEquals("sprach", result.praeteritum)
        assertEquals("hat gesprochen", result.perfekt)
    }

    @Test
    fun nehmenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("nehmen")

        assertEquals("nimmt", result.praesens)
        assertEquals("nahm", result.praeteritum)
        assertEquals("hat genommen", result.perfekt)
    }

    // ==========================================
    // 3. СМЕШАННЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun bringenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("bringen")

        assertEquals("bringt", result.praesens)
        assertEquals("brachte", result.praeteritum)
        assertEquals("hat gebracht", result.perfekt)
    }

    @Test
    fun denkenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("denken")

        assertEquals("denkt", result.praesens)
        assertEquals("dachte", result.praeteritum)
        assertEquals("hat gedacht", result.perfekt)
    }

    @Test
    fun kennenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("kennen")

        assertEquals("kennt", result.praesens)
        assertEquals("kannte", result.praeteritum)
        assertEquals("hat gekannt", result.perfekt)
    }

    // ==========================================
    // 4. МОДАЛЬНЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun koennenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("können")

        assertEquals("kann", result.praesens)
        assertEquals("konnte", result.praeteritum)
        assertEquals("hat gekonnt", result.perfekt)
    }

    @Test
    fun muessenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("müssen")

        assertEquals("muss", result.praesens)
        assertEquals("musste", result.praeteritum)
        assertEquals("hat gemusst", result.perfekt)
    }

    @Test
    fun duerfenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("dürfen")

        assertEquals("darf", result.praesens)
        assertEquals("durfte", result.praeteritum)
        assertEquals("hat gedurft", result.perfekt)
    }

    @Test
    fun wollenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("wollen")

        assertEquals("will", result.praesens)
        assertEquals("wollte", result.praeteritum)
        assertEquals("hat gewollt", result.perfekt)
    }

    // ==========================================
    // 5. ОТДЕЛЯЕМЫЕ ПРИСТАВКИ
    // ==========================================

    @Test
    fun aufstehenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("aufstehen")

        assertEquals("steht auf", result.praesens)
        assertEquals("stand auf", result.praeteritum)
        assertEquals("ist aufgestanden", result.perfekt)
    }

    @Test
    fun anrufenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("anrufen")

        assertEquals("ruft an", result.praesens)
        assertEquals("rief an", result.praeteritum)
        assertEquals("hat angerufen", result.perfekt)
    }

    @Test
    fun einkaufenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("einkaufen")

        assertEquals("kauft ein", result.praesens)
        assertEquals("kaufte ein", result.praeteritum)
        assertEquals("hat eingekauft", result.perfekt)
    }

    // ==========================================
    // 6. НЕОТДЕЛЯЕМЫЕ ПРИСТАВКИ
    // ==========================================

    @Test
    fun besuchenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("besuchen")

        assertEquals("besucht", result.praesens)
        assertEquals("besuchte", result.praeteritum)
        assertEquals("hat besucht", result.perfekt)
    }

    @Test
    fun verstehenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("verstehen")

        assertEquals("versteht", result.praesens)
        assertEquals("verstand", result.praeteritum)
        assertEquals("hat verstanden", result.perfekt)
    }

    @Test
    fun bekommenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("bekommen")

        assertEquals("bekommt", result.praesens)
        assertEquals("bekam", result.praeteritum)
        assertEquals("hat bekommen", result.perfekt)
    }

    // ==========================================
    // 7. ОСОБЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun seinFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("sein")

        assertEquals("ist", result.praesens)
        assertEquals("war", result.praeteritum)
        assertEquals("ist gewesen", result.perfekt)
    }

    @Test
    fun habenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("haben")

        assertEquals("hat", result.praesens)
        assertEquals("hatte", result.praeteritum)
        assertEquals("hat gehabt", result.perfekt)
    }

    @Test
    fun werdenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("werden")

        assertEquals("wird", result.praesens)
        assertEquals("wurde", result.praeteritum)
        assertEquals("ist geworden", result.perfekt)
    }

    @Test
    fun wissenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("wissen")

        assertEquals("weiß", result.praesens)
        assertEquals("wusste", result.praeteritum)
        assertEquals("hat gewusst", result.perfekt)
    }

    // ==========================================
    // 8. ПОЛНОЕ СПРЯЖЕНИЕ
    // ==========================================

    @Test
    fun machenHasSixPraesensForms() {
        val conjugation = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "machen",
                translation = "делать",
                wordType = "VERB"
            )
        )

        val forms = conjugation.praesens.map { it.form }

        assertEquals(6, forms.size)

        assertEquals(
            listOf(
                "mache",
                "machst",
                "macht",
                "machen",
                "macht",
                "machen"
            ),
            forms
        )
    }

    @Test
    fun machenHasSixPraeteritumForms() {
        val conjugation = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "machen",
                translation = "делать",
                wordType = "VERB"
            )
        )

        val forms = conjugation.praeteritum.map { it.form }

        assertEquals(6, forms.size)

        assertEquals(
            listOf(
                "machte",
                "machtest",
                "machte",
                "machten",
                "machtet",
                "machten"
            ),
            forms
        )
    }

    @Test
    fun machenHasSixPerfektForms() {
        val conjugation = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "machen",
                translation = "делать",
                wordType = "VERB"
            )
        )

        val forms = conjugation.perfekt.map { it.form }

        assertEquals(6, forms.size)

        assertEquals(
            listOf(
                "habe gemacht",
                "hast gemacht",
                "hat gemacht",
                "haben gemacht",
                "habt gemacht",
                "haben gemacht"
            ),
            forms
        )
    }

    @Test
    fun machenHasSixFuturForms() {
        val conjugation = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "machen",
                translation = "делать",
                wordType = "VERB"
            )
        )

        val forms = conjugation.futur.map { it.form }

        assertEquals(6, forms.size)

        assertEquals(
            listOf(
                "werde machen",
                "wirst machen",
                "wird machen",
                "werden machen",
                "werdet machen",
                "werden machen"
            ),
            forms
        )
    }

    // ==========================================
    // 9. СПРЯЖЕНИЕ ОТДЕЛЯЕМОГО ГЛАГОЛА
    // ==========================================

    @Test
    fun aufstehenConjugationIsCorrect() {
        val conjugation = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "aufstehen",
                translation = "вставать",
                wordType = "VERB"
            )
        )

        assertEquals(
            "stehe auf",
            conjugation.praesens[0].form
        )

        assertEquals(
            "stehst auf",
            conjugation.praesens[1].form
        )

        assertEquals(
            "steht auf",
            conjugation.praesens[2].form
        )

        assertEquals(
            "stand auf",
            conjugation.praeteritum[0].form
        )

        assertEquals(
            "bin aufgestanden",
            conjugation.perfekt[0].form
        )
    }

    // ==========================================
    // 10. FUTUR I
    // ==========================================

    @Test
    fun buildFuturIsCorrect() {
        assertEquals(
            "wird machen",
            GermanVerbHelper.buildFutur("machen")
        )

        assertEquals(
            "wird gehen",
            GermanVerbHelper.buildFutur("gehen")
        )
    }

    @Test
    fun buildFuturHandlesEmptyInput() {
        assertEquals(
            "",
            GermanVerbHelper.buildFutur("")
        )
    }

    // ==========================================
    // 11. ОБРАБОТКА ВХОДНЫХ ДАННЫХ
    // ==========================================

    @Test
    fun autoFillHandlesEmptyInput() {
        val result = GermanVerbHelper.autoFill("")

        assertEquals("", result.praesens)
        assertEquals("", result.praeteritum)
        assertEquals("", result.perfekt)
    }

    @Test
    fun autoFillHandlesSpaces() {
        val result = GermanVerbHelper.autoFill("  machen  ")

        assertEquals("macht", result.praesens)
        assertEquals("machte", result.praeteritum)
        assertEquals("hat gemacht", result.perfekt)
    }

    @Test
    fun conjugationContainsSixPronouns() {
        val conjugation = GermanVerbHelper.conjugateAll(
            DictionaryWord(
                germanWord = "lernen",
                translation = "учить",
                wordType = "VERB"
            )
        )

        assertEquals(6, conjugation.praesens.size)
        assertEquals(6, conjugation.praeteritum.size)
        assertEquals(6, conjugation.perfekt.size)
        assertEquals(6, conjugation.futur.size)

        assertTrue(conjugation.praesens.all {
            it.pronoun.isNotBlank() && it.form.isNotBlank()
        })
    }
}