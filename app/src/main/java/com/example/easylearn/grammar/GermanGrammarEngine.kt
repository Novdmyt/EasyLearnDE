package com.example.easylearn.grammar

import com.example.easylearn.dictionaryword.ConjugationRow
import com.example.easylearn.dictionaryword.DictionaryWord
import com.example.easylearn.dictionaryword.GermanVerbHelper
import com.example.easylearn.grammar.util.ArticleType
import com.example.easylearn.grammar.util.CefrLevel
import com.example.easylearn.grammar.util.GrammarCase
import com.example.easylearn.grammar.util.RequiredWordType
import java.util.concurrent.atomic.AtomicLong

data class TopicReadiness(
    val isReady: Boolean,
    val missingMessages: List<String>
)

data class GrammarExercise(
    val id: Long,
    val topicId: String,
    val level: CefrLevel,
    val badgeTitle: String,
    val russianPrompt: String,
    val structureFormula: String,
    val expectedGerman: String,
    val alternativeAnswers: List<String> = emptyList(),
    val ruleExplanation: String
)

object GermanGrammarEngine {

    private val modalVerbSet = setOf(
        "können", "müssen", "wollen",
        "dürfen", "sollen", "mögen"
    )

    private val passiveVerbs = setOf(
        "machen", "öffnen", "schließen", "bauen",
        "reparieren", "verkaufen", "kaufen", "schreiben",
        "lesen", "prüfen", "kontrollieren", "bearbeiten",
        "beantworten", "erklären", "besuchen", "bezahlen",
        "liefern", "entwickeln", "untersuchen", "verwenden",
        "benutzen", "produzieren", "reinigen", "zerstören",
        "einladen", "informieren", "organisieren", "planen",
        "erstellen", "übersetzen", "beschreiben", "lösen",
        "vorbereiten", "ändern", "verbessern"
    )

    private val statePassiveVerbs = setOf(
        "öffnen", "schließen", "machen", "reparieren",
        "bauen", "reinigen", "beschädigen", "zerstören",
        "erledigen", "vorbereiten", "reservieren", "organisieren"
    )

    private val seinZuVerbs = setOf(
        "prüfen", "bearbeiten", "lösen", "erledigen",
        "beachten", "vermeiden", "kontrollieren",
        "untersuchen", "verwenden", "berücksichtigen",
        "erklären", "beantworten", "reparieren"
    )

    private val sichLassenVerbs = setOf(
        "erklären", "lösen", "öffnen", "schließen",
        "reparieren", "vermeiden", "ändern",
        "verbessern", "beschreiben", "übersetzen",
        "kontrollieren"
    )

    private val weakGenitiveForms = mapOf(
        "student" to "Studenten",
        "kollege" to "Kollegen",
        "kunde" to "Kunden",
        "junge" to "Jungen",
        "herr" to "Herrn",
        "mensch" to "Menschen",
        "nachbar" to "Nachbarn",
        "zeuge" to "Zeugen",
        "präsident" to "Präsidenten",
        "journalist" to "Journalisten",
        "polizist" to "Polizisten",
        "soldat" to "Soldaten",
        "diplomat" to "Diplomaten",
        "fotograf" to "Fotografen",
        "bär" to "Bären",
        "affe" to "Affen",
        "löwe" to "Löwen",
        "hase" to "Hasen"
    )

    private val genitiveEnsForms = mapOf(
        "name" to "Namens",
        "gedanke" to "Gedankens",
        "buchstabe" to "Buchstabens",
        "friede" to "Friedens",
        "glaube" to "Glaubens",
        "wille" to "Willens",
        "herz" to "Herzens"
    )

    private val genitiveEsNouns = setOf(
        "haus", "kind", "buch", "jahr", "land",
        "wort", "bild", "glas", "gesicht", "licht",
        "schloss", "schiff", "dorf", "fest", "geld", "mann"
    )

    private val timeAndCalendarNouns = setOf(
        "montag", "dienstag", "mittwoch", "donnerstag",
        "freitag", "samstag", "sonntag",
        "januar", "februar", "märz", "april", "mai",
        "juni", "juli", "august", "september",
        "oktober", "november", "dezember",
        "frühling", "sommer", "herbst", "winter",
        "tag", "woche", "monat", "jahr", "zeit",
        "stunde", "minute", "sekunde",
        "morgen", "vormittag", "mittag", "nachmittag",
        "abend", "nacht", "wochenende",
        "urlaub", "ferien", "feiertag", "geburtstag", "termin"
    )

    private val animateNouns = setOf(
        "mann", "männer", "frau", "frauen", "kind", "kinder",
        "freund", "freunde", "freundin", "freundinnen",
        "lehrer", "lehrerin", "student", "studenten", "studentin",
        "schüler", "schülerin", "kollege", "kollegen", "kollegin",
        "mutter", "mütter", "vater", "väter", "eltern",
        "bruder", "brüder", "schwester", "schwestern",
        "sohn", "söhne", "tochter", "töchter", "oma", "opa",
        "nachbar", "nachbarn", "arzt", "ärztin", "chef", "chefin",
        "kunde", "kunden", "gast", "gäste", "mensch", "menschen",
        "person", "personen", "leute", "junge", "jungen", "mädchen",
        "herr", "herren", "dame", "damen", "partner", "partnerin",
        "ingenieur", "polizist", "journalist", "verkäufer"
    )

    private val exerciseCounter = AtomicLong(1L)

    private fun nextId(): Long = exerciseCounter.getAndIncrement()

    // =========================================================
    // ГОТОВНОСТЬ К ТЕМЕ
    // =========================================================

    fun checkReadiness(
        topic: GrammarTopicRule,
        words: List<DictionaryWord>
    ): TopicReadiness {
        val missing = mutableListOf<String>()

        val nouns = validNouns(words)
        val verbs = validVerbs(words)
        val other = validOther(words)

        topic.requiredWords.forEach { (type, requiredCount) ->
            val actualCount = when (type) {
                RequiredWordType.NOUN_WITH_ARTICLE -> nouns.size
                RequiredWordType.VERB -> verbs.size
                RequiredWordType.OTHER -> other.size
            }

            if (actualCount < requiredCount) {
                missing.add(
                    "Добавьте ещё ${requiredCount - actualCount}: ${type.label}"
                )
            }
        }

        // Проверяем специфические фильтры тем, чтобы кнопка «Тренировать» не пропадала молча
        if (missing.isEmpty()) {
            val verbNames = verbs.map { it.germanWord.trim().lowercase() }

            when (topic.id) {
                "a1_modal_verbs", "c2_doppelter_infinitiv" -> {
                    if (verbNames.none { it !in modalVerbSet }) {
                        missing.add("Добавьте обычный (не модальный) глагол, например: arbeiten, lernen, kommen")
                    }
                }

                "c1_subjective_modals" -> {
                    val excluded = modalVerbSet + setOf("sein", "haben", "werden")
                    if (verbNames.none { it !in excluded }) {
                        missing.add("Добавьте смысловой глагол, например: arbeiten, kommen, wohnen")
                    }
                }

                "b2_passiv", "b2_passiv_praeteritum", "b2_passiv_perfekt", "b2_passiv_modalverben" -> {
                    if (verbNames.none { it in passiveVerbs }) {
                        missing.add("Добавьте переходный глагол для Passiv (например: machen, öffnen, kaufen, schreiben, prüfen)")
                    }
                }

                "c1_zustandspassiv" -> {
                    if (verbNames.none { it in statePassiveVerbs }) {
                        missing.add("Добавьте глагол результата (например: öffnen, schließen, reparieren, vorbereiten)")
                    }
                }

                "c1_passiversatz" -> {
                    if (verbNames.none { it in seinZuVerbs }) {
                        missing.add("Добавьте глагол для sein + zu (например: prüfen, lösen, erklären, reparieren)")
                    }
                }

                "c2_sich_lassen" -> {
                    if (verbNames.none { it in sichLassenVerbs }) {
                        missing.add("Добавьте глагол для sich lassen (например: erklären, lösen, öffnen, reparieren)")
                    }
                }

                "c2_partizip_attribut" -> {
                    if (verbNames.none { it in passiveVerbs }) {
                        missing.add("Добавьте переходный глагол (например: lesen, schreiben, kaufen, öffnen, bauen)")
                    }
                }

                "a2_wo_wohin" -> {
                    if (nouns.none { !isTimeOrCalendarNoun(it.germanWord) }) {
                        missing.add("Добавьте предметное существительное (не месяц и не время), например: der Tisch, das Buch")
                    }
                }
            }
        }

        return TopicReadiness(
            isReady = missing.isEmpty(),
            missingMessages = missing
        )
    }

    // =========================================================
    // ПРОВЕРКА СЛОВ И ВСПОМОГАТЕЛЬНЫЕ ФИЛЬТРЫ
    // =========================================================

    private fun isValidNoun(word: DictionaryWord): Boolean {
        val art = word.article?.trim()?.lowercase()
        return word.wordType == "NOUN" &&
                (word.isPlural || art in setOf("der", "die", "das")) &&
                word.germanWord.isNotBlank() &&
                word.translation.isNotBlank()
    }

    private fun isValidVerb(word: DictionaryWord): Boolean {
        return word.wordType == "VERB" &&
                word.germanWord.isNotBlank() &&
                word.translation.isNotBlank() &&
                word.germanWord.trim().lowercase().let {
                    it.endsWith("en") || it.endsWith("n")
                }
    }

    private fun isValidOther(word: DictionaryWord): Boolean {
        return word.wordType == "OTHER" &&
                word.germanWord.isNotBlank() &&
                word.translation.isNotBlank()
    }

    private fun validNouns(words: List<DictionaryWord>) =
        words.filter { isValidNoun(it) }

    private fun validVerbs(words: List<DictionaryWord>) =
        words.filter { isValidVerb(it) }

    private fun validOther(words: List<DictionaryWord>) =
        words.filter { isValidOther(it) }

    private fun isTimeOrCalendarNoun(germanWord: String): Boolean {
        return germanWord.trim().lowercase() in timeAndCalendarNouns
    }

    private fun isAnimateNoun(germanWord: String): Boolean {
        return germanWord.trim().lowercase() in animateNouns
    }

    private fun baseArticle(word: DictionaryWord): String {
        return if (word.isPlural) {
            "die"
        } else {
            word.article?.trim()?.lowercase().orEmpty()
        }
    }

    private fun formatArticleAndNoun(article: String, noun: String): String {
        val cleanArt = article.trim()
        val cleanNoun = noun.trim()
        return if (cleanArt.isBlank()) cleanNoun else "$cleanArt $cleanNoun"
    }

    private fun declineNoun(word: DictionaryWord, grammarCase: GrammarCase): String {
        val cleanNoun = word.germanWord.trim()
        return when {
            word.isPlural && grammarCase == GrammarCase.DATIV ->
                buildDativPluralNoun(cleanNoun)

            !word.isPlural && grammarCase == GrammarCase.GENITIV ->
                buildGenitivNoun(cleanNoun, baseArticle(word))

            else -> cleanNoun
        }
    }

    // =========================================================
    // ЗНАЧЕНИЕ СЛОВА
    // =========================================================

    private fun pickMeaning(
        rawTranslation: String,
        variantIndex: Int = 0
    ): String {
        val variants = rawTranslation
            .split(",", ";", "/")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        if (variants.isEmpty()) return rawTranslation.trim()

        return variants[Math.floorMod(variantIndex, variants.size)]
    }

    // =========================================================
    // АРТИКЛИ И ПАДЕЖИ
    // =========================================================

    fun declineArticle(
        baseArticle: String,
        grammarCase: GrammarCase,
        type: ArticleType,
        isPlural: Boolean = false
    ): String {
        val article = baseArticle.trim().lowercase()

        if (article !in setOf("der", "die", "das")) return ""

        if (isPlural) {
            return when (type) {
                ArticleType.DEFINITE -> when (grammarCase) {
                    GrammarCase.NOMINATIV -> "die"
                    GrammarCase.AKKUSATIV -> "die"
                    GrammarCase.DATIV -> "den"
                    GrammarCase.GENITIV -> "der"
                }

                ArticleType.INDEFINITE -> ""

                ArticleType.NEGATION -> when (grammarCase) {
                    GrammarCase.NOMINATIV -> "keine"
                    GrammarCase.AKKUSATIV -> "keine"
                    GrammarCase.DATIV -> "keinen"
                    GrammarCase.GENITIV -> "keiner"
                }
            }
        }

        return when (type) {
            ArticleType.DEFINITE -> when (grammarCase) {
                GrammarCase.NOMINATIV -> article

                GrammarCase.AKKUSATIV -> when (article) {
                    "der" -> "den"
                    "die" -> "die"
                    else -> "das"
                }

                GrammarCase.DATIV -> when (article) {
                    "der" -> "dem"
                    "die" -> "der"
                    else -> "dem"
                }

                GrammarCase.GENITIV -> when (article) {
                    "der" -> "des"
                    "die" -> "der"
                    else -> "des"
                }
            }

            ArticleType.INDEFINITE -> when (grammarCase) {
                GrammarCase.NOMINATIV -> when (article) {
                    "der" -> "ein"
                    "die" -> "eine"
                    else -> "ein"
                }

                GrammarCase.AKKUSATIV -> when (article) {
                    "der" -> "einen"
                    "die" -> "eine"
                    else -> "ein"
                }

                GrammarCase.DATIV -> when (article) {
                    "der" -> "einem"
                    "die" -> "einer"
                    else -> "einem"
                }

                GrammarCase.GENITIV -> when (article) {
                    "der" -> "eines"
                    "die" -> "einer"
                    else -> "eines"
                }
            }

            ArticleType.NEGATION -> when (grammarCase) {
                GrammarCase.NOMINATIV -> when (article) {
                    "der" -> "kein"
                    "die" -> "keine"
                    else -> "kein"
                }

                GrammarCase.AKKUSATIV -> when (article) {
                    "der" -> "keinen"
                    "die" -> "keine"
                    else -> "kein"
                }

                GrammarCase.DATIV -> when (article) {
                    "der" -> "keinem"
                    "die" -> "keiner"
                    else -> "keinem"
                }

                GrammarCase.GENITIV -> when (article) {
                    "der" -> "keines"
                    "die" -> "keiner"
                    else -> "keines"
                }
            }
        }
    }

    // =========================================================
    // DATIV PLURAL
    // =========================================================

    fun buildDativPluralNoun(pluralNoun: String): String {
        val clean = pluralNoun.trim()

        if (clean.isBlank()) return clean

        val lower = clean.lowercase()

        if (lower.endsWith("n") || lower.endsWith("s")) {
            return clean
        }

        return "${clean}n"
    }

    // =========================================================
    // GENITIV
    // =========================================================

    internal fun buildGenitivNounForTest(noun: String, article: String): String =
        buildGenitivNoun(noun, article)

    private fun buildGenitivNoun(
        noun: String,
        article: String
    ): String {
        val clean = noun.trim()
        val lower = clean.lowercase()

        if (clean.isBlank()) return clean

        if (article.trim().lowercase() == "die") return clean

        genitiveEnsForms[lower]?.let { return it }

        weakGenitiveForms[lower]?.let { return it }

        return when {
            lower.endsWith("s") ||
                    lower.endsWith("ß") ||
                    lower.endsWith("x") ||
                    lower.endsWith("z") -> "${clean}es"

            lower in genitiveEsNouns ||
                    lower.endsWith("sch") ||
                    lower.endsWith("tz") ||
                    lower.endsWith("st") -> "${clean}es"

            else -> "${clean}s"
        }
    }

    // =========================================================
    // ПРИСТАВКИ, ИНФИНИТИВ С ZU, IMPERATIV И KONJUNKTIV I
    // =========================================================

    private fun findSeparablePrefix(infinitive: String): String? {
        return GermanVerbHelper.findSeparablePrefix(infinitive)
    }

    private fun buildZuInfinitiv(infinitive: String): String {
        val clean = infinitive.trim()
        val prefix = findSeparablePrefix(clean)

        return if (prefix != null) {
            prefix + "zu" + clean.removePrefix(prefix)
        } else {
            "zu $clean"
        }
    }

    private fun buildSubordinateVerb(
        conjugated: String,
        infinitive: String
    ): String {
        val prefix = findSeparablePrefix(infinitive)
            ?: return conjugated

        val parts = conjugated.trim().split(Regex("\\s+"))
        if (parts.size < 2) return conjugated

        val finiteForm = parts.first()
        val actualPrefix = parts.last()

        if (!actualPrefix.equals(prefix, ignoreCase = true)) {
            return conjugated
        }

        return "$prefix$finiteForm"
    }

    private fun splitMainVerb(
        conjugated: String,
        infinitive: String
    ): Pair<String, String?> {
        val prefix = findSeparablePrefix(infinitive)
            ?: return conjugated to null

        val parts = conjugated.trim().split(Regex("\\s+"))
        if (parts.size < 2) return conjugated to null

        return parts.first() to prefix
    }

    private fun buildImperativeSie(infinitive: String): String {
        val clean = infinitive.trim().lowercase()
        if (clean == "sein") return "Seien Sie bitte!"

        val prefix = findSeparablePrefix(clean)

        return if (prefix != null) {
            val base = clean.removePrefix(prefix)
            "${base.replaceFirstChar { it.uppercase() }} Sie bitte $prefix!"
        } else {
            "${clean.replaceFirstChar { it.uppercase() }} Sie bitte!"
        }
    }

    private fun buildKonjunktiv1Er(infinitiveRaw: String): String {
        val infinitive = infinitiveRaw.trim().lowercase()
        val prefix = findSeparablePrefix(infinitive)
        val base = if (prefix != null) infinitive.removePrefix(prefix) else infinitive

        val baseForm = when (base) {
            "sein" -> "sei"
            "haben" -> "habe"
            "werden" -> "werde"
            "wissen" -> "wisse"
            "können" -> "könne"
            "müssen" -> "müsse"
            "dürfen" -> "dürfe"
            "sollen" -> "solle"
            "wollen" -> "wolle"
            "mögen" -> "möge"
            else -> {
                val stem = when {
                    base.endsWith("en") -> base.removeSuffix("en")
                    base.endsWith("n") -> base.removeSuffix("n")
                    else -> base
                }
                if (stem.endsWith("e")) stem else "${stem}e"
            }
        }

        return if (prefix != null) "$baseForm $prefix" else baseForm
    }

    // =========================================================
    // ГЛАГОЛЬНЫЕ ФОРМЫ
    // =========================================================

    private data class VerbData(
        val infinitive: String,
        val praesens: List<ConjugationRow>,
        val praeteritum: List<ConjugationRow>,
        val perfekt: List<ConjugationRow>,
        val futur: List<ConjugationRow>
    )

    private fun getVerbForms(word: DictionaryWord): VerbData? {
        val infinitive = word.germanWord.trim().lowercase()
        if (infinitive.isBlank()) return null

        return try {
            val forms = GermanVerbHelper.conjugateAll(word)
            VerbData(
                infinitive = infinitive,
                praesens = forms.praesens,
                praeteritum = forms.praeteritum,
                perfekt = forms.perfekt,
                futur = forms.futur
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun getForm(
        forms: List<ConjugationRow>,
        pronoun: String
    ): String {
        return forms.firstOrNull { it.pronoun == pronoun }?.form.orEmpty()
    }

    private fun getIch(verb: VerbData) = getForm(verb.praesens, "ich")
    private fun getDu(verb: VerbData) = getForm(verb.praesens, "du")
    private fun getIchPraeteritum(verb: VerbData) = getForm(verb.praeteritum, "ich")
    private fun getIchPerfekt(verb: VerbData) = getForm(verb.perfekt, "ich")

    private fun extractPartizip2(perfekt: String): String {
        return perfekt.trim()
            .split(Regex("\\s+"))
            .lastOrNull()
            .orEmpty()
    }

    private fun extractAuxiliary(perfekt: String): String {
        val first = perfekt.trim()
            .split(Regex("\\s+"))
            .firstOrNull()
            ?.lowercase()

        return when (first) {
            "bin", "bist", "ist", "sind", "seid",
            "war", "waren", "sein" -> "sein"

            else -> "haben"
        }
    }

    private fun exercise(
        topic: GrammarTopicRule,
        prompt: String,
        formula: String,
        answer: String,
        explanation: String,
        alternatives: List<String> = emptyList()
    ): GrammarExercise {
        return GrammarExercise(
            id = nextId(),
            topicId = topic.id,
            level = topic.level,
            badgeTitle = topic.title,
            russianPrompt = prompt,
            structureFormula = formula,
            expectedGerman = answer,
            alternativeAnswers = alternatives,
            ruleExplanation = explanation
        )
    }

    // =========================================================
    // ГЕНЕРАЦИЯ УПРАЖНЕНИЙ
    // =========================================================

    fun generateForTopic(
        topic: GrammarTopicRule,
        words: List<DictionaryWord>
    ): List<GrammarExercise> {
        val nouns = validNouns(words)
        val verbs = validVerbs(words)

        if (nouns.isEmpty() && verbs.isEmpty()) {
            return emptyList()
        }

        val result = mutableListOf<GrammarExercise>()

        when (topic.id) {

            // =================================================
            // A1 — ПОРЯДОК СЛОВ
            // =================================================

            "a1_word_order" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val form = getIch(verb)
                    if (form.isBlank()) return@forEachIndexed

                    val (finite, prefix) = splitMainVerb(form, verb.infinitive)
                    val answer = if (prefix != null) {
                        "Ich $finite heute $prefix."
                    } else {
                        "Ich $form heute."
                    }
                    val inverted = if (prefix != null) {
                        "Heute $finite ich $prefix."
                    } else {
                        "Heute $form ich."
                    }

                    result.add(
                        exercise(
                            topic,
                            "Составьте предложение: Я ${pickMeaning(word.translation, index)} сегодня.",
                            "Ich + Verb + heute",
                            answer,
                            "В главном повествовательном предложении спрягаемый глагол занимает вторую позицию.",
                            alternatives = listOf(inverted)
                        )
                    )
                }
            }

            // =================================================
            // A1 — ВОПРОСЫ
            // =================================================

            "a1_questions" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val form = getDu(verb)
                    if (form.isBlank()) return@forEachIndexed

                    val (finite, prefix) = splitMainVerb(form, verb.infinitive)
                    val answer = if (prefix != null) {
                        "${finite.replaceFirstChar { it.uppercase() }} du heute $prefix?"
                    } else {
                        "${form.replaceFirstChar { it.uppercase() }} du heute?"
                    }

                    result.add(
                        exercise(
                            topic,
                            "Составьте вопрос: Ты сегодня ${pickMeaning(word.translation, index)}?",
                            "Verb + du + heute?",
                            answer,
                            "В вопросе Ja/Nein спрягаемый глагол стоит на первом месте. Для du используется форма второго лица."
                        )
                    )
                }
            }

            // =================================================
            // A1 — AKKUSATIV
            // =================================================

            "a1_akkusativ" -> {
                nouns.forEachIndexed { index, word ->
                    val art = baseArticle(word)
                    val noun = word.germanWord.trim()
                    val meaning = pickMeaning(word.translation, index)
                    val akkArticle = declineArticle(
                        art,
                        GrammarCase.AKKUSATIV,
                        ArticleType.DEFINITE,
                        word.isPlural
                    )
                    val phrase = formatArticleAndNoun(akkArticle, noun)

                    if (isTimeOrCalendarNoun(noun)) {
                        result.add(
                            exercise(
                                topic,
                                "Переведите: Мне нравится $meaning.",
                                "Ich mag + Akkusativ",
                                "Ich mag $phrase.",
                                "Глагол mögen требует Akkusativ. В мужском роде der меняется на den, во множественном числе остаётся die."
                            )
                        )
                    } else {
                        result.add(
                            exercise(
                                topic,
                                "Переведите: Я ищу $meaning.",
                                "Ich suche + Akkusativ",
                                "Ich suche $phrase.",
                                "Suchen требует Akkusativ. В мужском роде der меняется на den, во множественном числе остаётся die."
                            )
                        )
                    }
                }
            }

            // =================================================
            // A1 — KEIN
            // =================================================

            "a1_negation_kein" -> {
                nouns.forEachIndexed { index, word ->
                    val art = baseArticle(word)
                    val noun = word.germanWord.trim()
                    val meaning = pickMeaning(word.translation, index)
                    val negArticle = declineArticle(
                        art,
                        GrammarCase.NOMINATIV,
                        ArticleType.NEGATION,
                        word.isPlural
                    )
                    val phrase = formatArticleAndNoun(negArticle, noun)

                    if (word.isPlural) {
                        result.add(
                            exercise(
                                topic,
                                "Переведите: Это не $meaning (мн. ч.).",
                                "Das sind + keine + Plural",
                                "Das sind $phrase.",
                                "Во множественном числе глагол sein имеет форму sind, а отрицание — keine."
                            )
                        )
                    } else {
                        result.add(
                            exercise(
                                topic,
                                "Переведите: Это не $meaning.",
                                "Das ist + kein + Nominativ",
                                "Das ist $phrase.",
                                "Kein используется для отрицания существительных. Его форма зависит от рода и падежа."
                            )
                        )
                    }
                }
            }

            // =================================================
            // A1 — NICHT
            // =================================================

            "a1_negation_nicht" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val form = getIch(verb)
                    if (form.isBlank()) return@forEachIndexed

                    val (finite, prefix) = splitMainVerb(form, verb.infinitive)
                    val answer = if (prefix != null) {
                        "Ich $finite heute nicht $prefix."
                    } else {
                        "Ich $form heute nicht."
                    }

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я сегодня не ${pickMeaning(word.translation, index)}.",
                            "Ich + Verb + heute + nicht",
                            answer,
                            "Nicht отрицает действие. В отделяемых глаголах приставка остаётся в конце главного предложения."
                        )
                    )
                }
            }

            // =================================================
            // A1 — MODALVERBEN
            // =================================================

            "a1_modal_verbs" -> {
                val modalExamples = listOf(
                    Triple("können", "kann", "могу"),
                    Triple("müssen", "muss", "должен"),
                    Triple("wollen", "will", "хочу"),
                    Triple("dürfen", "darf", "имею право")
                )

                verbs.filter {
                    it.germanWord.trim().lowercase() !in modalVerbSet
                }.forEachIndexed { index, word ->
                    val modal = modalExamples[index % modalExamples.size]
                    val inf = word.germanWord.trim().lowercase()

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я ${modal.third} ${pickMeaning(word.translation, index)}.",
                            "Ich + Modalverb + Infinitiv",
                            "Ich ${modal.second} $inf.",
                            "После модального глагола основной глагол используется в Infinitiv и стоит в конце."
                        )
                    )
                }
            }

            // =================================================
            // A1 — IMPERATIV
            // =================================================

            "a1_imperativ" -> {
                verbs.forEachIndexed { index, word ->
                    result.add(
                        exercise(
                            topic,
                            "Сформулируйте вежливую просьбу: ${pickMeaning(word.translation, index)}, пожалуйста.",
                            "Infinitiv + Sie + bitte",
                            buildImperativeSie(word.germanWord),
                            "Вежливая форма Imperativ образуется с инфинитивом и местоимением Sie. У отделяемых глаголов приставка ставится в конец."
                        )
                    )
                }
            }

            // =================================================
            // A2 — DATIV PREPOSITIONS
            // =================================================

            "a2_dativ_prepositions" -> {
                nouns.forEachIndexed { index, word ->
                    val art = baseArticle(word)
                    val noun = word.germanWord.trim()
                    val meaning = pickMeaning(word.translation, index)
                    val datArticle = declineArticle(
                        art,
                        GrammarCase.DATIV,
                        ArticleType.DEFINITE,
                        word.isPlural
                    )
                    val datNoun = declineNoun(word, GrammarCase.DATIV)
                    val phrase = formatArticleAndNoun(datArticle, datNoun)

                    val pluralNote = if (word.isPlural) {
                        " Во множественном числе Dativ артикль меняется на den, а к существительному добавляется -n (если оно не заканчивается на -n или -s)."
                    } else {
                        ""
                    }

                    when {
                        isTimeOrCalendarNoun(noun) -> {
                            result.add(
                                exercise(
                                    topic,
                                    "Переведите: После → $meaning.",
                                    "nach + Dativ",
                                    "nach $phrase.",
                                    "Предлог nach (после) всегда требует Dativ.$pluralNote"
                                )
                            )
                        }

                        isAnimateNoun(noun) -> {
                            result.add(
                                exercise(
                                    topic,
                                    "Переведите: Я говорю с → $meaning.",
                                    "mit + Dativ",
                                    "Ich spreche mit $phrase.",
                                    "Предлог mit всегда требует Dativ.$pluralNote"
                                )
                            )
                        }

                        else -> {
                            result.add(
                                exercise(
                                    topic,
                                    "Переведите: Я доволен / довольна → $meaning.",
                                    "zufrieden mit + Dativ",
                                    "Ich bin zufrieden mit $phrase.",
                                    "Предлог mit всегда требует Dativ.$pluralNote"
                                )
                            )
                        }
                    }
                }
            }

            // =================================================
            // A2 — AKKUSATIV PREPOSITIONS
            // =================================================

            "a2_akk_prepositions" -> {
                nouns.forEachIndexed { index, word ->
                    val art = baseArticle(word)
                    val noun = word.germanWord.trim()
                    val meaning = pickMeaning(word.translation, index)
                    val akkArticle = declineArticle(
                        art,
                        GrammarCase.AKKUSATIV,
                        ArticleType.DEFINITE,
                        word.isPlural
                    )
                    val phrase = formatArticleAndNoun(akkArticle, noun)

                    if (isTimeOrCalendarNoun(noun)) {
                        result.add(
                            exercise(
                                topic,
                                "Переведите: Я планирую это на → $meaning.",
                                "für + Akkusativ",
                                "Ich plane das für $phrase.",
                                "Предлог für всегда требует Akkusativ."
                            )
                        )
                    } else {
                        result.add(
                            exercise(
                                topic,
                                "Переведите: Я покупаю это для → $meaning.",
                                "für + Akkusativ",
                                "Ich kaufe das für $phrase.",
                                "Предлог für всегда требует Akkusativ."
                            )
                        )
                    }
                }
            }

            // =================================================
            // A2 — WO / WOHIN
            // =================================================

            "a2_wo_wohin" -> {
                nouns.filterNot { isTimeOrCalendarNoun(it.germanWord) }
                    .forEachIndexed { index, word ->
                        val art = baseArticle(word)
                        val noun = word.germanWord.trim()
                        val meaning = pickMeaning(word.translation, index)

                        val akk = declineArticle(art, GrammarCase.AKKUSATIV, ArticleType.DEFINITE, word.isPlural)
                        val dat = declineArticle(art, GrammarCase.DATIV, ArticleType.DEFINITE, word.isPlural)
                        val datNoun = declineNoun(word, GrammarCase.DATIV)

                        val akkPhrase = formatArticleAndNoun(akk, noun)
                        val datPhrase = formatArticleAndNoun(dat, datNoun)

                        val datPluralNote = if (word.isPlural) {
                            " В Dativ Plural используется артикль den и окончание -n у существительного."
                        } else {
                            ""
                        }

                        result.add(
                            exercise(
                                topic,
                                "Переведите: Я кладу это рядом с (куда?) → $meaning.",
                                "Wohin? + Akkusativ",
                                "Ich lege es neben $akkPhrase.",
                                "При указании направления (куда?) используется Akkusativ."
                            )
                        )

                        result.add(
                            exercise(
                                topic,
                                "Переведите: Это лежит рядом с (где?) → $meaning.",
                                "Wo? + Dativ",
                                "Es liegt neben $datPhrase.",
                                "При указании местоположения (где?) используется Dativ.$datPluralNote"
                            )
                        )
                    }
            }

            // =================================================
            // A2 — PERFEKT
            // =================================================

            "a2_perfekt_frame" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val perfekt = getIchPerfekt(verb)
                    if (perfekt.isBlank()) return@forEachIndexed

                    val parts = perfekt.split(Regex("\\s+"), limit = 2)
                    if (parts.size < 2) return@forEachIndexed

                    val auxiliary = parts[0]
                    val participle = parts[1]

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я ${pickMeaning(word.translation, index)} вчера.",
                            "Ich + haben/sein + Partizip II",
                            "Ich $auxiliary gestern $participle.",
                            "Perfekt образуется с haben или sein и Partizip II. Вспомогательный глагол выбирается с учётом конкретного глагола.",
                            alternatives = listOf("Gestern $auxiliary ich $participle.")
                        )
                    )
                }
            }

            // =================================================
            // A2 — PRÄTERITUM
            // =================================================

            "a2_praeteritum" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val form = getIchPraeteritum(verb)
                    if (form.isBlank()) return@forEachIndexed

                    val (finite, prefix) = splitMainVerb(form, verb.infinitive)
                    val answer = if (prefix != null) {
                        "Ich $finite gestern $prefix."
                    } else {
                        "Ich $form gestern."
                    }

                    result.add(
                        exercise(
                            topic,
                            "Переведите (Präteritum): Я ${pickMeaning(word.translation, index)} вчера.",
                            "Ich + Präteritum",
                            answer,
                            "Präteritum особенно часто используется с sein, haben и модальными глаголами, а также в письменном повествовании. Отделяемая приставка уходит в конец."
                        )
                    )
                }
            }

            // =================================================
            // A2 — WEIL
            // =================================================

            "a2_nebensatz_weil" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val form = getIch(verb)
                    if (form.isBlank()) return@forEachIndexed

                    val subordinate = buildSubordinateVerb(form, verb.infinitive)

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я остаюсь дома, потому что я сегодня ${pickMeaning(word.translation, index)}.",
                            "weil + Subjekt + ... + Verb am Ende",
                            "Ich bleibe zu Hause, weil ich heute $subordinate.",
                            "После weil спрягаемый глагол ставится в конец придаточного предложения. Отделяемая приставка присоединяется обратно к глаголу."
                        )
                    )
                }
            }

            // =================================================
            // B1 — FUTUR I
            // =================================================

            "b1_futur" -> {
                verbs.forEachIndexed { index, word ->
                    val infinitive = word.germanWord.trim().lowercase()
                    if (infinitive.isBlank()) return@forEachIndexed

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я буду ${pickMeaning(word.translation, index)} завтра.",
                            "Ich + werde + Infinitiv",
                            "Ich werde morgen $infinitive.",
                            "Futur I образуется с помощью спрягаемой формы werden и Infinitiv основного глагола. В главном предложении Infinitiv стоит в конце.",
                            alternatives = listOf("Morgen werde ich $infinitive.")
                        )
                    )
                }
            }

            // =================================================
            // B1 — GENITIV
            // =================================================

            "b1_genitiv" -> {
                val generalPrepositions = listOf(
                    Triple(
                        "wegen",
                        "Из-за",
                        "Wegen используется с Genitiv и обозначает причину."
                    ),
                    Triple(
                        "trotz",
                        "Несмотря на",
                        "Trotz используется с Genitiv и обозначает обстоятельство, вопреки которому происходит действие."
                    )
                )
                val timePreposition = Triple(
                    "während",
                    "Во время",
                    "Während используется с Genitiv и обозначает период времени."
                )

                var generalCounter = 0

                nouns.forEachIndexed { index, word ->
                    val art = baseArticle(word)
                    val noun = word.germanWord.trim()
                    val meaning = pickMeaning(word.translation, index)

                    val preposition = if (isTimeOrCalendarNoun(noun)) {
                        timePreposition
                    } else {
                        generalPrepositions[generalCounter++ % generalPrepositions.size]
                    }

                    val genArticle = declineArticle(
                        art,
                        GrammarCase.GENITIV,
                        ArticleType.DEFINITE,
                        word.isPlural
                    )
                    val genNoun = declineNoun(word, GrammarCase.GENITIV)
                    val phrase = formatArticleAndNoun(genArticle, genNoun)

                    val note = if (word.isPlural) {
                        " Во множественном числе в Genitiv используется артикль der без добавления -s."
                    } else {
                        " У мужского и среднего рода используется des + -(e)s (или -en для слабого склонения), у женского — der."
                    }

                    result.add(
                        exercise(
                            topic,
                            "Переведите: ${preposition.second} → $meaning.",
                            "${preposition.first} + Genitiv",
                            "${preposition.first} $phrase.",
                            "${preposition.third}$note"
                        )
                    )
                }
            }

            // =================================================
            // B1 — RELATIVSATZ
            // =================================================

            "b1_relativsatz" -> {
                nouns.forEachIndexed { index, word ->
                    val art = baseArticle(word)
                    val noun = word.germanWord.trim()
                    val meaning = pickMeaning(word.translation, index)

                    if (word.isPlural) {
                        val pluralExamples = listOf(
                            Triple(
                                "Nominativ",
                                "Составьте Relativsatz (мн. ч.): $meaning, которые здесь находятся.",
                                "Das sind die $noun, die hier sind."
                            ),
                            Triple(
                                "Akkusativ",
                                "Составьте Relativsatz (мн. ч.): $meaning, которые я ищу.",
                                "Das sind die $noun, die ich suche."
                            ),
                            Triple(
                                "Dativ",
                                if (isAnimateNoun(noun)) {
                                    "Составьте Relativsatz (мн. ч.): $meaning, которым я помогаю."
                                } else {
                                    "Составьте Relativsatz (мн. ч.): $meaning, которыми я доволен."
                                },
                                if (isAnimateNoun(noun)) {
                                    "Das sind die $noun, denen ich helfe."
                                } else {
                                    "Das sind die $noun, mit denen ich zufrieden bin."
                                }
                            ),
                            Triple(
                                "Genitiv",
                                if (isAnimateNoun(noun)) {
                                    "Составьте Relativsatz (мн. ч.): $meaning, чей автомобиль стоит здесь."
                                } else {
                                    "Составьте Relativsatz (мн. ч.): $meaning, чья цена хорошая."
                                },
                                if (isAnimateNoun(noun)) {
                                    "Das sind die $noun, deren Auto hier steht."
                                } else {
                                    "Das sind die $noun, deren Preis gut ist."
                                }
                            )
                        )

                        pluralExamples.forEach { (caseName, prompt, answer) ->
                            result.add(
                                exercise(
                                    topic,
                                    prompt,
                                    "Relativpronomen Plural + $caseName",
                                    answer,
                                    "Во множественном числе относительные местоимения: Nom/Akk — die, Dat — denen, Gen — deren. Спрягаемый глагол уходит в конец."
                                )
                            )
                        }
                    } else if (isTimeOrCalendarNoun(noun)) {
                        val akkRel = declineArticle(art, GrammarCase.AKKUSATIV, ArticleType.DEFINITE)
                        result.add(
                            exercise(
                                topic,
                                "Составьте Relativsatz: $meaning, который мне нравится.",
                                "Relativpronomen + Akkusativ",
                                "Das ist $art $noun, $akkRel ich mag.",
                                "Относительное местоимение берёт род у существительного ($art) и падеж Akkusativ ($akkRel). Глагол уходит в конец."
                            )
                        )
                    } else {
                        val relativePronouns = when (art) {
                            "der" -> listOf(
                                "Nominativ" to "der",
                                "Akkusativ" to "den",
                                "Dativ" to "dem",
                                "Genitiv" to "dessen"
                            )

                            "die" -> listOf(
                                "Nominativ" to "die",
                                "Akkusativ" to "die",
                                "Dativ" to "der",
                                "Genitiv" to "deren"
                            )

                            else -> listOf(
                                "Nominativ" to "das",
                                "Akkusativ" to "das",
                                "Dativ" to "dem",
                                "Genitiv" to "dessen"
                            )
                        }

                        val examples = listOf(
                            Triple(
                                relativePronouns[0],
                                "Составьте Relativsatz: $meaning работает здесь.",
                                "hier arbeitet"
                            ),
                            Triple(
                                relativePronouns[1],
                                "Составьте Relativsatz: Я ищу $meaning.",
                                "ich suche"
                            ),
                            Triple(
                                relativePronouns[2],
                                "Составьте Relativsatz: Я помогаю $meaning.",
                                "ich helfe"
                            ),
                            Triple(
                                relativePronouns[3],
                                "Составьте Relativsatz: Автомобиль $meaning находится здесь.",
                                "Auto hier steht"
                            )
                        )

                        examples.forEach { (pronounData, prompt, sentenceEnd) ->
                            val (caseName, pronoun) = pronounData
                            result.add(
                                exercise(
                                    topic,
                                    prompt,
                                    "Relativpronomen + $caseName",
                                    "Das ist $art $noun, $pronoun $sentenceEnd.",
                                    "В относительном предложении род и число местоимения определяются существительным, а падеж — его грамматической функцией внутри придаточного предложения. После относительного местоимения спрягаемый глагол ставится в конец."
                                )
                            )
                        }
                    }
                }
            }

            // =================================================
            // B1 — PLUSQUAMPERFEKT
            // =================================================

            "b1_plusquamperfekt" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val perfekt = getIchPerfekt(verb)
                    if (perfekt.isBlank()) return@forEachIndexed

                    val auxiliary = extractAuxiliary(perfekt)
                    val pastAuxiliary = if (auxiliary == "sein") "war" else "hatte"

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я уже ${pickMeaning(word.translation, index)}.",
                            "hatte/war + Partizip II",
                            "Ich $pastAuxiliary schon ${extractPartizip2(perfekt)}.",
                            "Plusquamperfekt использует Präteritum вспомогательного глагола haben или sein."
                        )
                    )
                }
            }

            // =================================================
            // B1 — KONJUNKTIV II
            // =================================================

            "b1_konjunktiv2" -> {
                verbs.forEachIndexed { index, word ->
                    val infinitive = word.germanWord.trim().lowercase()
                    if (infinitive.isBlank()) return@forEachIndexed

                    val meaning = pickMeaning(word.translation, index)

                    val constructions = listOf(
                        Triple("würde", "Я хотел бы", "Ich würde gern $infinitive."),
                        Triple("könnte", "Я мог бы", "Ich könnte $infinitive."),
                        Triple("müsste", "Мне пришлось бы", "Ich müsste $infinitive."),
                        Triple("sollte", "Мне следовало бы", "Ich sollte $infinitive.")
                    )

                    constructions.forEach { (modal, prompt, answer) ->
                        val formula = "$modal + Infinitiv"
                        result.add(
                            exercise(
                                topic,
                                "Переведите: $prompt $meaning.",
                                formula,
                                answer,
                                "Konjunktiv II выражает желание, возможность, необходимость или рекомендацию. После würde, könnte, müsste и sollte используется Infinitiv основного глагола."
                            )
                        )
                    }
                }

                if (verbs.isNotEmpty()) {
                    result.add(
                        exercise(
                            topic,
                            "Переведите: У меня было бы больше времени.",
                            "Ich hätte + Nomen",
                            "Ich hätte mehr Zeit.",
                            "Hätte — форма Konjunktiv II глагола haben. Она используется для выражения нереального желания или предположительной ситуации."
                        )
                    )

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я был бы счастлив.",
                            "Ich wäre + Adjektiv",
                            "Ich wäre glücklich.",
                            "Wäre — форма Konjunktiv II глагола sein. Она используется для описания воображаемого состояния или ситуации."
                        )
                    )
                }
            }

            // =================================================
            // B1 — INFINITIV MIT ZU
            // =================================================

            "b1_infinitiv_zu" -> {
                verbs.forEachIndexed { index, word ->
                    val zuForm = buildZuInfinitiv(word.germanWord)

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я пытаюсь ${pickMeaning(word.translation, index)}.",
                            "Ich versuche + zu + Infinitiv",
                            "Ich versuche, $zuForm.",
                            "После versuche используется Infinitiv mit zu. У отделяемых глаголов zu ставится между приставкой и основой."
                        )
                    )
                }
            }

            // =================================================
            // B2 — PASSIV PRÄSENS
            // =================================================

            "b2_passiv" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in passiveVerbs
                }.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val partizip2 = extractPartizip2(getIchPerfekt(verb))
                    if (partizip2.isBlank()) return@forEachIndexed

                    result.add(
                        exercise(
                            topic,
                            "Переведите (Passiv): Это сегодня → ${pickMeaning(word.translation, index)}.",
                            "Es + wird + Partizip II",
                            "Es wird heute $partizip2.",
                            "Vorgangspassiv образуется с помощью werden и Partizip II."
                        )
                    )
                }
            }

            // =================================================
            // B2 — PASSIV PRÄTERITUM
            // =================================================

            "b2_passiv_praeteritum" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in passiveVerbs
                }.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val partizip2 = extractPartizip2(getIchPerfekt(verb))
                    if (partizip2.isBlank()) return@forEachIndexed

                    result.add(
                        exercise(
                            topic,
                            "Переведите (Passiv Präteritum): Это было вчера → ${pickMeaning(word.translation, index)}.",
                            "Es + wurde + Partizip II",
                            "Es wurde gestern $partizip2.",
                            "Passiv в Präteritum образуется с помощью wurde и Partizip II."
                        )
                    )
                }
            }

            // =================================================
            // B2 — PASSIV PERFEKT
            // =================================================

            "b2_passiv_perfekt" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in passiveVerbs
                }.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val partizip2 = extractPartizip2(getIchPerfekt(verb))
                    if (partizip2.isBlank()) return@forEachIndexed

                    result.add(
                        exercise(
                            topic,
                            "Переведите (Passiv Perfekt): Это было вчера → ${pickMeaning(word.translation, index)}.",
                            "Es + ist + Partizip II + worden",
                            "Es ist gestern $partizip2 worden.",
                            "Passiv Perfekt образуется с помощью ist, Partizip II и слова worden."
                        )
                    )
                }
            }

            // =================================================
            // B2 — PASSIV MIT MODALVERBEN
            // =================================================

            "b2_passiv_modalverben" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in passiveVerbs
                }.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val partizip2 = extractPartizip2(getIchPerfekt(verb))
                    if (partizip2.isBlank()) return@forEachIndexed

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Это нужно ${pickMeaning(word.translation, index)}.",
                            "Das + muss + Partizip II + werden",
                            "Das muss $partizip2 werden.",
                            "Passiv с модальным глаголом образуется с помощью модального глагола, Partizip II и werden в конце."
                        )
                    )
                }
            }

            // =================================================
            // B2 — KONJUNKTIV II VERGANGENHEIT
            // =================================================

            "b2_konjunktiv2_past" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val perfekt = getIchPerfekt(verb)
                    if (perfekt.isBlank()) return@forEachIndexed

                    val auxiliary = extractAuxiliary(perfekt)
                    val konjunktivAuxiliary = if (auxiliary == "sein") "wäre" else "hätte"

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я бы вчера ${pickMeaning(word.translation, index)}.",
                            "hätte/wäre + Partizip II",
                            "Ich $konjunktivAuxiliary gestern ${extractPartizip2(perfekt)}.",
                            "Konjunktiv II Vergangenheit выражает нереальное действие в прошлом."
                        )
                    )
                }
            }

            // =================================================
            // B2 — DOPPELTE KONJUNKTIONEN
            // =================================================

            "b2_double_conjunctions" -> {
                if (nouns.size >= 2) {
                    nouns.forEachIndexed { index, first ->
                        val nextIndex = (index + 1) % nouns.size
                        val second = nouns[nextIndex]

                        val firstArticle = declineArticle(
                            baseArticle(first),
                            GrammarCase.AKKUSATIV,
                            ArticleType.DEFINITE,
                            first.isPlural
                        )
                        val secondArticle = declineArticle(
                            baseArticle(second),
                            GrammarCase.AKKUSATIV,
                            ArticleType.DEFINITE,
                            second.isPlural
                        )

                        val p1 = formatArticleAndNoun(firstArticle, first.germanWord)
                        val p2 = formatArticleAndNoun(secondArticle, second.germanWord)

                        result.add(
                            exercise(
                                topic,
                                "Переведите: Мне нравится как ${pickMeaning(first.translation, index)}, так и ${pickMeaning(second.translation, index)}.",
                                "sowohl ... als auch",
                                "Ich mag sowohl $p1 als auch $p2.",
                                "Sowohl ... als auch соединяет однородные члены предложения, сохраняя Akkusativ после глагола mögen."
                            )
                        )
                    }
                }
            }

            // =================================================
            // B2 & C1 — INDIREKTE REDE / KONJUNKTIV I
            // =================================================

            "b2_indirekte_rede", "c1_konjunktiv1" -> {
                verbs.forEachIndexed { index, word ->
                    val form = buildKonjunktiv1Er(word.germanWord)

                    result.add(
                        exercise(
                            topic,
                            "Передайте сообщение косвенной речью: Он говорит, что он ${pickMeaning(word.translation, index)}.",
                            "Er sagt, er + Konjunktiv I",
                            "Er sagt, er $form.",
                            "Konjunktiv I используется для передачи чужих высказываний без прямого цитирования. Отделяемая приставка уходит в конец."
                        )
                    )
                }
            }

            // =================================================
            // C1 — TEKAMOLO
            // =================================================

            "c1_tekamolo" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val form = getIch(verb)
                    if (form.isBlank()) return@forEachIndexed

                    val (finite, prefix) = splitMainVerb(form, verb.infinitive)
                    val answer = if (prefix != null) {
                        "Ich $finite heute gern hier $prefix."
                    } else {
                        "Ich $form heute gern hier."
                    }

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Я сегодня с удовольствием ${pickMeaning(word.translation, index)} здесь.",
                            "Temporal + Modal + Lokal",
                            answer,
                            "TeKaMoLo описывает типичную последовательность обстоятельств: когда (heute) → как (gern) → где (hier)."
                        )
                    )
                }
            }

            // =================================================
            // C1 — ZUSTANDSPASSIV
            // =================================================

            "c1_zustandspassiv" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in statePassiveVerbs
                }.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val partizip2 = extractPartizip2(getIchPerfekt(verb))
                    if (partizip2.isBlank()) return@forEachIndexed

                    result.add(
                        exercise(
                            topic,
                            "Переведите (Zustandspassiv): Это уже → ${pickMeaning(word.translation, index)}.",
                            "Es + ist + Partizip II",
                            "Es ist schon $partizip2.",
                            "Zustandspassiv описывает состояние или результат после завершённого действия."
                        )
                    )
                }
            }

            // =================================================
            // C1 — PASSIVERSATZ
            // =================================================

            "c1_passiversatz" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in seinZuVerbs
                }.forEachIndexed { index, word ->
                    result.add(
                        exercise(
                            topic,
                            "Переведите: Это необходимо ${pickMeaning(word.translation, index)}.",
                            "Es ist + zu + Infinitiv",
                            "Es ist ${buildZuInfinitiv(word.germanWord)}.",
                            "Конструкция sein + zu + Infinitiv выражает необходимость или возможность."
                        )
                    )
                }
            }

            // =================================================
            // C1 — SUBJEKTIVE MODALVERBEN
            // =================================================

            "c1_subjective_modals" -> {
                val excluded = modalVerbSet + setOf("sein", "haben", "werden")
                verbs.filter {
                    it.germanWord.trim().lowercase() !in excluded
                }.forEachIndexed { index, word ->
                    val inf = word.germanWord.trim().lowercase()
                    result.add(
                        exercise(
                            topic,
                            "Переведите: Он, вероятно, сегодня ${pickMeaning(word.translation, index)}.",
                            "Er dürfte + Infinitiv",
                            "Er dürfte heute $inf.",
                            "Dürfte выражает предположение о высокой вероятности."
                        )
                    )
                }
            }

            // =================================================
            // C2 — FUTUR II
            // =================================================

            "c2_futur2" -> {
                verbs.forEachIndexed { index, word ->
                    val verb = getVerbForms(word) ?: return@forEachIndexed
                    val perfekt = getIchPerfekt(verb)
                    if (perfekt.isBlank()) return@forEachIndexed

                    val auxiliary = extractAuxiliary(perfekt)
                    val finalAuxiliary = if (auxiliary == "sein") "sein" else "haben"

                    result.add(
                        exercise(
                            topic,
                            "Переведите: Он, вероятно, уже ${pickMeaning(word.translation, index)}.",
                            "Er wird wohl + Partizip II + haben/sein",
                            "Er wird wohl ${extractPartizip2(perfekt)} $finalAuxiliary.",
                            "Futur II используется для предположения о завершённом действии."
                        )
                    )
                }
            }

            // =================================================
            // C2 — ERSATZINFINITIV
            // =================================================

            "c2_doppelter_infinitiv" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() !in modalVerbSet
                }.forEachIndexed { index, word ->
                    val inf = word.germanWord.trim().lowercase()
                    result.add(
                        exercise(
                            topic,
                            "Переведите: ...потому что он должен был ${pickMeaning(word.translation, index)}.",
                            "weil + er + hat + Infinitiv + müssen",
                            "weil er hat $inf müssen.",
                            "При Ersatzinfinitiv с модальным глаголом в придаточном предложении глагол hat ставится ПЕРЕД обоими инфинитивами."
                        )
                    )
                }
            }

            // =================================================
            // C2 — ALS OB
            // =================================================

            "c2_als_ob" -> {
                verbs.forEachIndexed { index, word ->
                    val inf = word.germanWord.trim().lowercase()
                    result.add(
                        exercise(
                            topic,
                            "Переведите: Он ведёт себя так, как будто он сегодня ${pickMeaning(word.translation, index)}.",
                            "als ob + Konjunktiv II",
                            "Er tut so, als ob er heute $inf würde.",
                            "После als ob используется придаточное с Konjunktiv II в конце (или вариант без ob: als würde er heute $inf).",
                            alternatives = listOf("Er tut so, als würde er heute $inf.")
                        )
                    )
                }
            }

            // =================================================
            // C2 — SICH LASSEN
            // =================================================

            "c2_sich_lassen" -> {
                verbs.filter {
                    it.germanWord.trim().lowercase() in sichLassenVerbs
                }.forEachIndexed { index, word ->
                    val inf = word.germanWord.trim().lowercase()
                    result.add(
                        exercise(
                            topic,
                            "Переведите: Это можно легко ${pickMeaning(word.translation, index)}.",
                            "Das + lässt sich + Infinitiv",
                            "Das lässt sich leicht $inf.",
                            "Конструкция sich lassen + Infinitiv выражает возможность выполнения действия."
                        )
                    )
                }
            }

            // =================================================
            // C2 — PARTIZIPIALATTRIBUT
            // =================================================

            "c2_partizip_attribut" -> {
                val transitiveVerbs = verbs.filter {
                    it.germanWord.trim().lowercase() in passiveVerbs
                }
                val targetNouns = nouns.filterNot { isTimeOrCalendarNoun(it.germanWord) }
                    .ifEmpty { nouns }

                val maxVerbsPerNoun = 5
                val maxTotalExercises = 60

                outer@ for ((nIndex, noun) in targetNouns.withIndex()) {
                    var addedForNoun = 0
                    for ((vIndex, verbWord) in transitiveVerbs.withIndex()) {
                        if (result.size >= maxTotalExercises) break@outer
                        if (addedForNoun >= maxVerbsPerNoun) break

                        val verb = getVerbForms(verbWord) ?: continue
                        val participle = extractPartizip2(getIchPerfekt(verb))
                        if (participle.isBlank()) continue

                        val art = baseArticle(noun)
                        val ending = if (noun.isPlural) "en" else "e"
                        val nounMeaning = pickMeaning(noun.translation, nIndex)
                        val verbMeaning = pickMeaning(verbWord.translation, vIndex)

                        result.add(
                            exercise(
                                topic,
                                "Переведите (причастный оборот): $nounMeaning — действие сегодня: $verbMeaning.",
                                if (noun.isPlural) {
                                    "die + heute + Partizip II + en + Plural"
                                } else {
                                    "Artikel + heute + Partizip II + e + Nomen"
                                },
                                "$art heute ${participle}$ending ${noun.germanWord.trim()}.",
                                "Partizip II используется как определение между артиклем и существительным. После определённого артикля в Nominativ окончание -e в ед. ч. и -en во мн. ч."
                            )
                        )
                        addedForNoun++
                    }
                }
            }
        }

        return result
    }
}