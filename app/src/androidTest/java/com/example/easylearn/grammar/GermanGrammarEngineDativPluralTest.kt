package com.example.easylearn.grammar

import org.junit.Assert.assertEquals
import org.junit.Test

class GermanGrammarEngineDativPluralTest {

    @Test
    fun addsNToPluralFormsThatNeedIt() {
        assertEquals("Kindern", GermanGrammarEngine.buildDativPluralNoun("Kinder"))
        assertEquals("Freunden", GermanGrammarEngine.buildDativPluralNoun("Freunde"))
        assertEquals("Büchern", GermanGrammarEngine.buildDativPluralNoun("Bücher"))
    }

    @Test
    fun doesNotAddNWhenPluralAlreadyEndsWithNOrS() {
        assertEquals("Studenten", GermanGrammarEngine.buildDativPluralNoun("Studenten"))
        assertEquals("Frauen", GermanGrammarEngine.buildDativPluralNoun("Frauen"))
        assertEquals("Autos", GermanGrammarEngine.buildDativPluralNoun("Autos"))
    }

    @Test
    fun handlesWhitespaceAndBlankInput() {
        assertEquals("Kindern", GermanGrammarEngine.buildDativPluralNoun("  Kinder  "))
        assertEquals("", GermanGrammarEngine.buildDativPluralNoun(""))
        assertEquals("", GermanGrammarEngine.buildDativPluralNoun("   "))
    }
}