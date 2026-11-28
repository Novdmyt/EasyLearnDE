package com.example.easylearn.dictionaryword

data class VerbForms(
    val praesens: String,
    val praeteritum: String,
    val perfekt: String
)

data class ConjugationRow(
    val pronoun: String,
    val form: String
) {
    val fullText: String
        get() = "$pronoun $form"
}

data class FullVerbConjugation(
    val praesens: List<ConjugationRow>,
    val praeteritum: List<ConjugationRow>,
    val perfekt: List<ConjugationRow>,
    val futur: List<ConjugationRow>
)

object GermanVerbHelper {

    private data class VerbLexeme(
        val praesens3: String,
        val praeteritum3: String,
        val partizip2: String,
        val auxiliary: String = "hat",
        val praesensDu: String? = null
    )

    private val pronouns = listOf(
        "ich",
        "du",
        "er/sie/es",
        "wir",
        "ihr",
        "sie/Sie"
    )

    private val seinVerbs = setOf(
        "sein",
        "werden",
        "bleiben",
        "gehen",
        "kommen",
        "fahren",
        "fallen",
        "fliegen",
        "fließen",
        "laufen",
        "reisen",
        "reiten",
        "wandern",
        "rennen",
        "schwimmen",
        "sinken",
        "springen",
        "steigen",
        "sterben",
        "treten",
        "wachsen",
        "geschehen",
        "passieren",
        "aufstehen",
        "aufwachen",
        "einschlafen",
        "ausgehen",
        "ankommen",
        "abreisen",
        "zurückkommen",
        "zurückgehen",
        "mitkommen",
        "mitgehen",
        "weggehen",
        "weitergehen",
        "eintreten",
        "aufsteigen",
        "untergehen",
        "verschwinden",
        "entstehen",
        "entkommen",
        "entgehen",
        "vergehen",
        "geraten",
        "ertrinken",
        "zerfallen",
        "gelingen",
        "misslingen"
    )

    private fun auxiliaryFor(infinitive: String): String {
        return if (infinitive in seinVerbs) "ist" else "hat"
    }

    private val irregular = mapOf(
        "sein" to VerbLexeme("ist", "war", "gewesen", "ist", "bist"),
        "haben" to VerbLexeme("hat", "hatte", "gehabt", "hat", "hast"),
        "werden" to VerbLexeme("wird", "wurde", "geworden", "ist", "wirst"),
        "wissen" to VerbLexeme("weiß", "wusste", "gewusst", "hat", "weißt"),
        "tun" to VerbLexeme("tut", "tat", "getan", "hat", "tust"),

        // Модальные глаголы
        "können" to VerbLexeme("kann", "konnte", "gekonnt", "hat", "kannst"),
        "müssen" to VerbLexeme("muss", "musste", "gemusst", "hat", "musst"),
        "dürfen" to VerbLexeme("darf", "durfte", "gedurft", "hat", "darfst"),
        "sollen" to VerbLexeme("soll", "sollte", "gesollt", "hat", "sollst"),
        "wollen" to VerbLexeme("will", "wollte", "gewollt", "hat", "willst"),
        "mögen" to VerbLexeme("mag", "mochte", "gemocht", "hat", "magst"),

        // Сильные и смешанные глаголы
        "backen" to VerbLexeme("bäckt", "buk", "gebacken", "hat", "bäckst"),
        "beginnen" to VerbLexeme("beginnt", "begann", "begonnen"),
        "beißen" to VerbLexeme("beißt", "biss", "gebissen", "hat", "beißt"),
        "bekommen" to VerbLexeme("bekommt", "bekam", "bekommen"),
        "biegen" to VerbLexeme("biegt", "bog", "gebogen"),
        "bieten" to VerbLexeme("bietet", "bot", "geboten"),
        "binden" to VerbLexeme("bindet", "band", "gebunden"),
        "bitten" to VerbLexeme("bittet", "bat", "gebeten"),
        "bleiben" to VerbLexeme("bleibt", "blieb", "geblieben", "ist"),
        "brechen" to VerbLexeme("bricht", "brach", "gebrochen", "hat", "brichst"),
        "brennen" to VerbLexeme("brennt", "brannte", "gebrannt"),
        "bringen" to VerbLexeme("bringt", "brachte", "gebracht"),
        "denken" to VerbLexeme("denkt", "dachte", "gedacht"),
        "empfehlen" to VerbLexeme("empfiehlt", "empfahl", "empfohlen", "hat", "empfiehlst"),
        "entscheiden" to VerbLexeme("entscheidet", "entschied", "entschieden"),
        "erhalten" to VerbLexeme("erhält", "erhielt", "erhalten", "hat", "erhältst"),
        "essen" to VerbLexeme("isst", "aß", "gegessen", "hat", "isst"),
        "fahren" to VerbLexeme("fährt", "fuhr", "gefahren", "ist", "fährst"),
        "fallen" to VerbLexeme("fällt", "fiel", "gefallen", "ist", "fällst"),
        "fangen" to VerbLexeme("fängt", "fing", "gefangen", "hat", "fängst"),
        "finden" to VerbLexeme("findet", "fand", "gefunden"),
        "fliegen" to VerbLexeme("fliegt", "flog", "geflogen", "ist"),
        "fließen" to VerbLexeme("fließt", "floss", "geflossen", "ist", "fließt"),
        "fressen" to VerbLexeme("frisst", "fraß", "gefressen", "hat", "frisst"),
        "frieren" to VerbLexeme("friert", "fror", "gefroren"),
        "geben" to VerbLexeme("gibt", "gab", "gegeben", "hat", "gibst"),
        "gefallen" to VerbLexeme("gefällt", "gefiel", "gefallen", "hat", "gefällst"),
        "gehen" to VerbLexeme("geht", "ging", "gegangen", "ist"),
        "gelingen" to VerbLexeme("gelingt", "gelang", "gelungen", "ist"),
        "gelten" to VerbLexeme("gilt", "galt", "gegolten", "hat", "giltst"),
        "genießen" to VerbLexeme("genießt", "genoss", "genossen", "hat", "genießt"),
        "geschehen" to VerbLexeme("geschieht", "geschah", "geschehen", "ist"),
        "gewinnen" to VerbLexeme("gewinnt", "gewann", "gewonnen"),
        "gleichen" to VerbLexeme("gleicht", "glich", "geglichen"),
        "greifen" to VerbLexeme("greift", "griff", "gegriffen"),
        "halten" to VerbLexeme("hält", "hielt", "gehalten", "hat", "hältst"),
        "hängen" to VerbLexeme("hängt", "hing", "gehangen"),
        "heben" to VerbLexeme("hebt", "hob", "gehoben"),
        "heißen" to VerbLexeme("heißt", "hieß", "geheißen", "hat", "heißt"),
        "helfen" to VerbLexeme("hilft", "half", "geholfen", "hat", "hilfst"),
        "kennen" to VerbLexeme("kennt", "kannte", "gekannt"),
        "klingen" to VerbLexeme("klingt", "klang", "geklungen"),
        "kommen" to VerbLexeme("kommt", "kam", "gekommen", "ist"),
        "laden" to VerbLexeme("lädt", "lud", "geladen", "hat", "lädst"),
        "lassen" to VerbLexeme("lässt", "ließ", "gelassen", "hat", "lässt"),
        "laufen" to VerbLexeme("läuft", "lief", "gelaufen", "ist", "läufst"),
        "leiden" to VerbLexeme("leidet", "litt", "gelitten"),
        "leihen" to VerbLexeme("leiht", "lieh", "geliehen"),
        "lesen" to VerbLexeme("liest", "las", "gelesen", "hat", "liest"),
        "liegen" to VerbLexeme("liegt", "lag", "gelegen", "hat"),
        "lügen" to VerbLexeme("lügt", "log", "gelogen"),
        "meiden" to VerbLexeme("meidet", "mied", "gemieden"),
        "messen" to VerbLexeme("misst", "maß", "gemessen", "hat", "misst"),
        "misslingen" to VerbLexeme("misslingt", "misslang", "misslungen", "ist"),
        "nehmen" to VerbLexeme("nimmt", "nahm", "genommen", "hat", "nimmst"),
        "nennen" to VerbLexeme("nennt", "nannte", "genannt"),
        "raten" to VerbLexeme("rät", "riet", "geraten", "hat", "rätst"),
        "reiben" to VerbLexeme("reibt", "rieb", "gerieben"),
        "reiten" to VerbLexeme("reitet", "ritt", "geritten", "ist"),
        "rennen" to VerbLexeme("rennt", "rannte", "gerannt", "ist"),
        "riechen" to VerbLexeme("riecht", "roch", "gerochen"),
        "rufen" to VerbLexeme("ruft", "rief", "gerufen"),
        "scheiden" to VerbLexeme("scheidet", "schied", "geschieden"),
        "scheinen" to VerbLexeme("scheint", "schien", "geschienen"),
        "schieben" to VerbLexeme("schiebt", "schob", "geschoben"),
        "schießen" to VerbLexeme("schießt", "schoss", "geschossen", "hat", "schießt"),
        "schlafen" to VerbLexeme("schläft", "schlief", "geschlafen", "hat", "schläfst"),
        "schlagen" to VerbLexeme("schlägt", "schlug", "geschlagen", "hat", "schlägst"),
        "schließen" to VerbLexeme("schließt", "schloss", "geschlossen", "hat", "schließt"),
        "schneiden" to VerbLexeme("schneidet", "schnitt", "geschnitten"),
        "schreiben" to VerbLexeme("schreibt", "schrieb", "geschrieben"),
        "schreien" to VerbLexeme("schreit", "schrie", "geschrien"),
        "schweigen" to VerbLexeme("schweigt", "schwieg", "geschwiegen"),
        "schwimmen" to VerbLexeme("schwimmt", "schwamm", "geschwommen", "ist"),
        "schwinden" to VerbLexeme("schwindet", "schwand", "geschwunden", "ist"),
        "sehen" to VerbLexeme("sieht", "sah", "gesehen", "hat", "siehst"),
        "senden" to VerbLexeme("sendet", "sandte", "gesandt"),
        "singen" to VerbLexeme("singt", "sang", "gesungen"),
        "sinken" to VerbLexeme("sinkt", "sank", "gesunken", "ist"),
        "sitzen" to VerbLexeme("sitzt", "saß", "gesessen"),
        "sprechen" to VerbLexeme("spricht", "sprach", "gesprochen", "hat", "sprichst"),
        "springen" to VerbLexeme("springt", "sprang", "gesprungen", "ist"),
        "stechen" to VerbLexeme("sticht", "stach", "gestochen", "hat", "stichst"),
        "stehen" to VerbLexeme("steht", "stand", "gestanden"),
        "stehlen" to VerbLexeme("stiehlt", "stahl", "gestohlen", "hat", "stiehlst"),
        "steigen" to VerbLexeme("steigt", "stieg", "gestiegen", "ist"),
        "sterben" to VerbLexeme("stirbt", "starb", "gestorben", "ist", "stirbst"),
        "stoßen" to VerbLexeme("stößt", "stieß", "gestoßen", "hat", "stößt"),
        "streichen" to VerbLexeme("streicht", "strich", "gestrichen"),
        "streiten" to VerbLexeme("streitet", "stritt", "gestritten"),
        "tragen" to VerbLexeme("trägt", "trug", "getragen", "hat", "trägst"),
        "treffen" to VerbLexeme("trifft", "traf", "getroffen", "hat", "triffst"),
        "treiben" to VerbLexeme("treibt", "trieb", "getrieben"),
        "treten" to VerbLexeme("tritt", "trat", "getreten", "ist", "trittst"),
        "trinken" to VerbLexeme("trinkt", "trank", "getrunken"),
        "vergessen" to VerbLexeme("vergisst", "vergaß", "vergessen", "hat", "vergisst"),
        "verlieren" to VerbLexeme("verliert", "verlor", "verloren"),
        "verstehen" to VerbLexeme("versteht", "verstand", "verstanden"),
        "verzeihen" to VerbLexeme("verzeiht", "verzieh", "verziehen"),
        "wachsen" to VerbLexeme("wächst", "wuchs", "gewachsen", "ist", "wächst"),
        "waschen" to VerbLexeme("wäscht", "wusch", "gewaschen", "hat", "wäschst"),
        "weisen" to VerbLexeme("weist", "wies", "gewiesen", "hat", "weist"),
        "werben" to VerbLexeme("wirbt", "warb", "geworben", "hat", "wirbst"),
        "werfen" to VerbLexeme("wirft", "warf", "geworfen", "hat", "wirfst"),
        "wiegen" to VerbLexeme("wiegt", "wog", "gewogen"),
        "ziehen" to VerbLexeme("zieht", "zog", "gezogen"),
        "zwingen" to VerbLexeme("zwingt", "zwang", "gezwungen")
    )

    private val inseparablePrefixes = listOf(
        "wider",
        "miss",
        "emp",
        "ent",
        "ver",
        "zer",
        "be",
        "er",
        "ge"
    )

    // Глаголы с двойными приставками, которые в основном значении неотделяемые (без ge-)
    private val inseparableDualVerbs = setOf(
        "übersetzen",
        "überlegen",
        "übernehmen",
        "überraschen",
        "überprüfen",
        "überzeugen",
        "überweisen",
        "übertreiben",
        "übersehen",
        "überwinden",
        "untersuchen",
        "unterbrechen",
        "unterstützen",
        "unterschreiben",
        "unterrichten",
        "unterhalten",
        "unternehmen",
        "unterscheiden",
        "wiederholen",
        "umarmen",
        "umgeben",
        "durchsuchen",
        "durchqueren"
    )

    // Обычные корневые глаголы, которые начинаются на be-/er-/ge-, но это НЕ приставка
    private val nonInseparableRoots = setOf(
        "beten",
        "bessern",
        "erben",
        "ernten",
        "gerben"
    )

    // Слабые глаголы, чья основа совпадает с сильным глаголом (напр., bereiten != reiten)
    private val weakInseparableVerbs = setOf(
        "bereiten",
        "veranlassen",
        "beantragen",
        "verantworten",
        "beantworten"
    )

    // Неотделяемые глаголы, которые начинаются на буквы отделяемых приставок
    private val nonSeparableVerbs = setOf(
        "antworten",
        "angeln",
        "ankern",
        "abonnieren",
        "analysieren",
        "einigen",
        "herrschen",
        "hindern",
        "hinken",
        "zucken",
        "züchten"
    )

    private val separablePrefixes = listOf(
        "auseinander",
        "zusammen",
        "zurück",
        "weiter",
        "heraus",
        "hinein",
        "herunter",
        "hinunter",
        "vorbei",
        "teil",
        "fest",
        "nach",
        "auf",
        "aus",
        "bei",
        "ein",
        "her",
        "hin",
        "los",
        "mit",
        "vor",
        "weg",
        "ab",
        "an",
        "zu"
    )

    private data class SplitVerb(
        val prefix: String,
        val base: String
    )

    fun findSeparablePrefix(infinitive: String): String? {
        return splitSeparableVerb(infinitive.trim().lowercase())?.prefix
    }

    private fun splitSeparableVerb(infinitive: String): SplitVerb? {
        if (infinitive in nonSeparableVerbs ||
            infinitive in inseparableDualVerbs ||
            infinitive in irregular
        ) {
            return null
        }

        if (infinitive !in nonInseparableRoots &&
            inseparablePrefixes.any { infinitive.startsWith(it) }
        ) {
            return null
        }

        val prefix = separablePrefixes.firstOrNull {
            infinitive.startsWith(it) && infinitive.length > it.length + 2
        } ?: return null

        return SplitVerb(
            prefix = prefix,
            base = infinitive.removePrefix(prefix)
        )
    }

    private fun extractStem(infinitive: String): String {
        return when {
            infinitive.endsWith("en") && infinitive.length > 3 ->
                infinitive.dropLast(2)

            infinitive.endsWith("n") && infinitive.length > 2 ->
                infinitive.dropLast(1)

            else -> infinitive
        }
    }

    private fun stemNeedsE(stem: String): Boolean {
        return stem.endsWith("t") ||
                stem.endsWith("d") ||
                stem.endsWith("chn") ||
                stem.endsWith("ffn") ||
                stem.endsWith("gn") ||
                stem.endsWith("tm")
    }

    private fun skipGe(infinitive: String): Boolean {
        if (infinitive.endsWith("ieren") || infinitive in inseparableDualVerbs) {
            return true
        }
        if (infinitive in nonInseparableRoots) {
            return false
        }
        return inseparablePrefixes.any {
            infinitive.startsWith(it) && infinitive.length > it.length + 2
        }
    }

    private fun regularLexeme(infinitive: String): VerbLexeme {
        val stem = extractStem(infinitive)
        val needsE = stemNeedsE(stem)

        val present3 = if (needsE) "${stem}et" else "${stem}t"
        val preterite3 = if (needsE) "${stem}ete" else "${stem}te"

        val participle = if (skipGe(infinitive)) {
            if (needsE) "${stem}et" else "${stem}t"
        } else {
            if (needsE) "ge${stem}et" else "ge${stem}t"
        }

        return VerbLexeme(
            praesens3 = present3,
            praeteritum3 = preterite3,
            partizip2 = participle,
            auxiliary = auxiliaryFor(infinitive)
        )
    }

    private fun getLexeme(infinitive: String): VerbLexeme {
        // 1. Точное совпадение в таблице неправильных глаголов
        irregular[infinitive]?.let { return it }

        // 2. Отделяемые глаголы (рекурсивно обрабатываем основу, напр. vor + bereiten)
        val split = splitSeparableVerb(infinitive)
        if (split != null) {
            val baseLexeme = getLexeme(split.base)
            val aux = if (infinitive in seinVerbs || baseLexeme.auxiliary == "ist") {
                "ist"
            } else {
                "hat"
            }

            return baseLexeme.copy(
                praesens3 = "${baseLexeme.praesens3} ${split.prefix}",
                praeteritum3 = "${baseLexeme.praeteritum3} ${split.prefix}",
                partizip2 = "${split.prefix}${baseLexeme.partizip2}",
                auxiliary = aux
            )
        }

        // 3. Неотделяемые приставки + сильная основа (напр. be+schreiben, ent+stehen, unter+brechen)
        if (infinitive !in nonInseparableRoots && infinitive !in weakInseparableVerbs) {
            val candidatePrefixes = if (infinitive in inseparableDualVerbs) {
                inseparablePrefixes + listOf("wieder", "unter", "durch", "über", "um")
            } else {
                inseparablePrefixes
            }

            for (prefix in candidatePrefixes.sortedByDescending { it.length }) {
                if (infinitive.startsWith(prefix)) {
                    val base = infinitive.removePrefix(prefix)
                    val baseLexeme = irregular[base]
                    if (baseLexeme != null) {
                        val cleanParticiple = baseLexeme.partizip2.removePrefix("ge")
                        return VerbLexeme(
                            praesens3 = "$prefix${baseLexeme.praesens3}",
                            praeteritum3 = "$prefix${baseLexeme.praeteritum3}",
                            partizip2 = "$prefix$cleanParticiple",
                            auxiliary = auxiliaryFor(infinitive),
                            praesensDu = baseLexeme.praesensDu?.let { "$prefix$it" }
                        )
                    }
                }
            }
        }

        // 4. Слабый (регулярный) глагол
        return regularLexeme(infinitive)
    }

    fun autoFill(infinitiveRaw: String): VerbForms {
        val infinitive = infinitiveRaw
            .trim()
            .lowercase()
            .replace(Regex("\\s+"), "")

        if (infinitive.isBlank()) {
            return VerbForms("", "", "")
        }

        val lexeme = getLexeme(infinitive)

        return VerbForms(
            praesens = lexeme.praesens3,
            praeteritum = lexeme.praeteritum3,
            perfekt = "${lexeme.auxiliary} ${lexeme.partizip2}"
        )
    }

    fun buildFutur(infinitive: String): String {
        val clean = infinitive.trim()
        return if (clean.isNotBlank()) "wird $clean" else ""
    }

    fun conjugateAll(word: DictionaryWord): FullVerbConjugation {
        val infinitive = word.germanWord.trim().lowercase()

        if (infinitive.isBlank()) {
            return FullVerbConjugation(
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList()
            )
        }

        val fallback = autoFill(infinitive)

        val present3 = word.verbPraesens.trim()
            .ifBlank { fallback.praesens }

        val preterite3 = word.verbPraeteritum.trim()
            .ifBlank { fallback.praeteritum }

        val perfekt3 = word.verbPerfekt.trim()
            .ifBlank { fallback.perfekt }

        return FullVerbConjugation(
            praesens = buildPraesens(infinitive, present3),
            praeteritum = buildPraeteritum(infinitive, preterite3),
            perfekt = buildPerfekt(perfekt3),
            futur = buildFuturAll(infinitive)
        )
    }

    private fun buildPraesens(
        infinitive: String,
        erForm: String
    ): List<ConjugationRow> {
        val special = getSpecialPresent(infinitive)
        if (special != null) return special

        val split = splitSeparableVerb(infinitive)
        val base = split?.base ?: infinitive
        val prefixSuffix = split?.let { " ${it.prefix}" } ?: ""

        val lexeme = getLexeme(infinitive)

        val mainEr = if (split != null && erForm.endsWith(" ${split.prefix}")) {
            erForm.removeSuffix(" ${split.prefix}").trim()
        } else {
            erForm.substringBeforeLast(" ").trim()
        }

        val mainDu = lexeme.praesensDu
            ?: buildDuFromEr(
                mainEr,
                extractStem(base),
                stemNeedsE(extractStem(base))
            )

        val mainIch = buildIchForm(base)
        val mainIhr = if (base == "sein") "seid" else buildIhrForm(base)

        val rows = listOf(
            mainIch + prefixSuffix,
            mainDu + prefixSuffix,
            mainEr + prefixSuffix,
            base + prefixSuffix,
            mainIhr + prefixSuffix,
            base + prefixSuffix
        )

        return pronouns.zip(rows).map { (pronoun, form) ->
            ConjugationRow(pronoun, form)
        }
    }

    private fun getSpecialPresent(infinitive: String): List<ConjugationRow>? {
        val forms = when (infinitive) {
            "sein" -> listOf("bin", "bist", "ist", "sind", "seid", "sind")
            "haben" -> listOf("habe", "hast", "hat", "haben", "habt", "haben")
            "werden" -> listOf("werde", "wirst", "wird", "werden", "werdet", "werden")
            "wissen" -> listOf("weiß", "weißt", "weiß", "wissen", "wisst", "wissen")
            "tun" -> listOf("tue", "tust", "tut", "tun", "tut", "tun")
            "können" -> listOf("kann", "kannst", "kann", "können", "könnt", "können")
            "müssen" -> listOf("muss", "musst", "muss", "müssen", "müsst", "müssen")
            "dürfen" -> listOf("darf", "darfst", "darf", "dürfen", "dürft", "dürfen")
            "sollen" -> listOf("soll", "sollst", "soll", "sollen", "sollt", "sollen")
            "wollen" -> listOf("will", "willst", "will", "wollen", "wollt", "wollen")
            "mögen" -> listOf("mag", "magst", "mag", "mögen", "mögt", "mögen")
            else -> return null
        }

        return pronouns.zip(forms).map { (pronoun, form) ->
            ConjugationRow(pronoun, form)
        }
    }

    private fun buildIchForm(infinitive: String): String {
        if (infinitive.endsWith("eln") && infinitive.length > 3) {
            return infinitive.dropLast(3) + "le"
        }
        return "${extractStem(infinitive)}e"
    }

    private fun buildIhrForm(infinitive: String): String {
        val stem = extractStem(infinitive)
        return if (stemNeedsE(stem)) "${stem}et" else "${stem}t"
    }

    private fun buildDuFromEr(
        erForm: String,
        regularStem: String,
        needsE: Boolean
    ): String {
        if (erForm.isBlank()) return ""

        val stemFromEr = when {
            erForm.endsWith("et") && needsE -> erForm.dropLast(2)
            erForm.endsWith("t") -> erForm.dropLast(1)
            else -> erForm
        }

        return when {
            stemFromEr.endsWith("s") ||
                    stemFromEr.endsWith("ß") ||
                    stemFromEr.endsWith("z") ||
                    stemFromEr.endsWith("x") ->
                "${stemFromEr}t"

            needsE && stemFromEr == regularStem ->
                "${stemFromEr}est"

            else -> "${stemFromEr}st"
        }
    }

    private fun buildPraeteritum(
        infinitive: String,
        erForm: String
    ): List<ConjugationRow> {
        if (erForm.isBlank()) return emptyList()

        val split = splitSeparableVerb(infinitive)
        val suffix = split?.let { " ${it.prefix}" } ?: ""

        val main = if (split != null && erForm.endsWith(" ${split.prefix}")) {
            erForm.removeSuffix(" ${split.prefix}").trim()
        } else {
            erForm.substringBeforeLast(" ").trim()
        }

        val isWeak = main.endsWith("te")

        val forms = if (isWeak) {
            val stem = main.dropLast(2)

            listOf(
                "${stem}te",
                "${stem}test",
                "${stem}te",
                "${stem}ten",
                "${stem}tet",
                "${stem}ten"
            )
        } else {
            val du = when {
                main.endsWith("s") ||
                        main.endsWith("ß") ||
                        main.endsWith("z") -> "${main}est"

                main.endsWith("t") ||
                        main.endsWith("d") -> "${main}est"

                else -> "${main}st"
            }

            val wir = if (main.endsWith("e")) "${main}n" else "${main}en"

            val ihr = when {
                main.endsWith("e") -> "${main}t"
                main.endsWith("t") || main.endsWith("d") -> "${main}et"
                else -> "${main}t"
            }

            listOf(main, du, main, wir, ihr, wir)
        }

        return pronouns.zip(forms).map { (pronoun, form) ->
            ConjugationRow(pronoun, form + suffix)
        }
    }

    private fun buildPerfekt(perfekt3: String): List<ConjugationRow> {
        if (perfekt3.isBlank()) return emptyList()

        val parts = perfekt3.trim()
            .split(Regex("\\s+"), limit = 2)

        val auxiliary = parts.firstOrNull()?.lowercase()
            ?: return emptyList()

        val participle = parts.getOrNull(1)
            ?: return emptyList()

        val auxiliaryForms = when (auxiliary) {
            "ist", "sein", "bin" ->
                listOf("bin", "bist", "ist", "sind", "seid", "sind")

            else ->
                listOf("habe", "hast", "hat", "haben", "habt", "haben")
        }

        return pronouns.zip(auxiliaryForms).map { (pronoun, form) ->
            ConjugationRow(pronoun, "$form $participle")
        }
    }

    private fun buildFuturAll(infinitive: String): List<ConjugationRow> {
        if (infinitive.isBlank()) return emptyList()

        val auxiliaryForms = listOf(
            "werde",
            "wirst",
            "wird",
            "werden",
            "werdet",
            "werden"
        )

        return pronouns.zip(auxiliaryForms).map { (pronoun, auxiliary) ->
            ConjugationRow(pronoun, "$auxiliary $infinitive")
        }
    }
}