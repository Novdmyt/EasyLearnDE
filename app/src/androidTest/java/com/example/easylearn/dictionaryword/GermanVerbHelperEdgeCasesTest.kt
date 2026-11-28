package com.example.easylearn.dictionaryword

import org.junit.Assert.assertEquals
import org.junit.Test

class GermanVerbHelperEdgeCasesTest {

    // ==========================================
    // 1. НЕОТДЕЛЯЕМЫЕ НЕПРАВИЛЬНЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun entscheidenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("entscheiden")

        assertEquals("entscheidet", result.praesens)
        assertEquals("entschied", result.praeteritum)
        assertEquals("hat entschieden", result.perfekt)
    }

    @Test
    fun erhaltenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("erhalten")

        assertEquals("erhält", result.praesens)
        assertEquals("erhielt", result.praeteritum)
        assertEquals("hat erhalten", result.perfekt)
    }

    // ==========================================
    // 2. ОТДЕЛЯЕМЫЕ НЕПРАВИЛЬНЫЕ ГЛАГОЛЫ
    // ==========================================

    @Test
    fun vorschlagenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("vorschlagen")

        assertEquals("schlägt vor", result.praesens)
        assertEquals("schlug vor", result.praeteritum)
        assertEquals("hat vorgeschlagen", result.perfekt)
    }

    @Test
    fun teilnehmenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("teilnehmen")

        assertEquals("nimmt teil", result.praesens)
        assertEquals("nahm teil", result.praeteritum)
        assertEquals("hat teilgenommen", result.perfekt)
    }

    @Test
    fun aussehenFormsAreCorrect() {
        val result = GermanVerbHelper.autoFill("aussehen")

        assertEquals("sieht aus", result.praesens)
        assertEquals("sah aus", result.praeteritum)
        assertEquals("hat ausgesehen", result.perfekt)
    }
}