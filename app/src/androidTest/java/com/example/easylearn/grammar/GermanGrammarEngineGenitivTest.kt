/*package com.example.easylearn.grammar

import org.junit.Assert.assertEquals
import org.junit.Test

class GermanGrammarEngineGenitivTest {

    @Test
    fun handlesRegularGenitiveForms() {
        assertEquals("Lehrers", GermanGrammarEngine.buildGenitivNounForTest("Lehrer", "der"))
        assertEquals("Tisches", GermanGrammarEngine.buildGenitivNounForTest("Tisch", "der"))
        assertEquals("Autos", GermanGrammarEngine.buildGenitivNounForTest("Auto", "das"))
    }

    @Test
    fun handlesSpecialEsForms() {
        assertEquals("Mannes", GermanGrammarEngine.buildGenitivNounForTest("Mann", "der"))
        assertEquals("Kindes", GermanGrammarEngine.buildGenitivNounForTest("Kind", "das"))
        assertEquals("Hauses", GermanGrammarEngine.buildGenitivNounForTest("Haus", "das"))
    }

    @Test
    fun handlesSpecialEnsForms() {
        assertEquals("Namens", GermanGrammarEngine.buildGenitivNounForTest("Name", "der"))
        assertEquals("Herzens", GermanGrammarEngine.buildGenitivNounForTest("Herz", "das"))
    }

    @Test
    fun handlesWeakGenitiveForms() {
        assertEquals("Studenten", GermanGrammarEngine.buildGenitivNounForTest("Student", "der"))
        assertEquals("Kollegen", GermanGrammarEngine.buildGenitivNounForTest("Kollege", "der"))
        assertEquals("Menschen", GermanGrammarEngine.buildGenitivNounForTest("Mensch", "der"))
    }

    @Test
    fun feminineNounsDoNotChange() {
        assertEquals("Frau", GermanGrammarEngine.buildGenitivNounForTest("Frau", "die"))
        assertEquals("Mutter", GermanGrammarEngine.buildGenitivNounForTest("Mutter", "die"))
    }
}*/