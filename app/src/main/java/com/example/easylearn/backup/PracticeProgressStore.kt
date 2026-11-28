package com.example.easylearn.backup

import android.content.Context
import com.example.easylearn.dictionaryword.DictionaryWord

data class PracticeProgressSnapshot(
    val writingMastered: Set<String> = emptySet(),
    val writingMistakes: Set<String> = emptySet(),
    val dictationMastered: Set<String> = emptySet(),
    val dictationMistakes: Set<String> = emptySet(),
    val grammarMastered: Set<String> = emptySet(),
    val grammarMistakes: Set<String> = emptySet(),
    val articlesMastered: Set<String> = emptySet(),
    val articlesMistakes: Set<String> = emptySet()
) {
    val isEmpty: Boolean
        get() = writingMastered.isEmpty() &&
                writingMistakes.isEmpty() &&
                dictationMastered.isEmpty() &&
                dictationMistakes.isEmpty() &&
                grammarMastered.isEmpty() &&
                grammarMistakes.isEmpty() &&
                articlesMastered.isEmpty() &&
                articlesMistakes.isEmpty()
}

object PracticeProgressStore {

    private const val PREFS_NAME = "easylearn_practice_progress_v2"
    private const val LEGACY_WRITING_PREFS = "easylearn_writing_progress"

    private const val KEY_WRITING_MASTERED = "writing_mastered"
    private const val KEY_WRITING_MISTAKES = "writing_mistakes"
    private const val KEY_DICTATION_MASTERED = "dictation_mastered"
    private const val KEY_DICTATION_MISTAKES = "dictation_mistakes"
    private const val KEY_GRAMMAR_MASTERED = "grammar_mastered"
    private const val KEY_GRAMMAR_MISTAKES = "grammar_mistakes"
    private const val KEY_ARTICLES_MASTERED = "articles_mastered"
    private const val KEY_ARTICLES_MISTAKES = "articles_mistakes"
    private const val KEY_LEGACY_MIGRATED = "legacy_writing_migrated"

    private const val LEGACY_KEY_MASTERED = "mastered_task_ids"
    private const val LEGACY_KEY_MISTAKES = "mistake_task_ids"

    fun writingTaskKey(word: DictionaryWord, suffix: String): String {
        val type = word.wordType.trim().uppercase()
        val plural = if (word.isPlural) "PL" else "SG"
        val article = if (word.isPlural) "die" else word.article?.trim()?.lowercase().orEmpty()
        val german = word.germanWord.trim().lowercase()
        val cleanSuffix = suffix.trim()
        return listOf("W", type, plural, article, german, cleanSuffix).joinToString("|")
    }

    fun grammarExerciseKey(topicId: String, expectedGerman: String): String {
        val cleanTopic = topicId.trim().lowercase()
        val cleanExpected = expectedGerman.trim().lowercase().replace(Regex("\\s+"), " ")
        return listOf("G", cleanTopic, cleanExpected).joinToString("|")
    }

    fun articleTaskKey(germanWord: String, article: String): String {
        val cleanArt = article.trim().lowercase()
        val cleanWord = germanWord.trim().lowercase().replace(Regex("\\s+"), " ")
        return listOf("A", cleanArt, cleanWord).joinToString("|")
    }

    fun loadSnapshot(context: Context): PracticeProgressSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return PracticeProgressSnapshot(
            writingMastered = prefs.getStringSet(KEY_WRITING_MASTERED, emptySet())?.toSet() ?: emptySet(),
            writingMistakes = prefs.getStringSet(KEY_WRITING_MISTAKES, emptySet())?.toSet() ?: emptySet(),
            dictationMastered = prefs.getStringSet(KEY_DICTATION_MASTERED, emptySet())?.toSet() ?: emptySet(),
            dictationMistakes = prefs.getStringSet(KEY_DICTATION_MISTAKES, emptySet())?.toSet() ?: emptySet(),
            grammarMastered = prefs.getStringSet(KEY_GRAMMAR_MASTERED, emptySet())?.toSet() ?: emptySet(),
            grammarMistakes = prefs.getStringSet(KEY_GRAMMAR_MISTAKES, emptySet())?.toSet() ?: emptySet(),
            articlesMastered = prefs.getStringSet(KEY_ARTICLES_MASTERED, emptySet())?.toSet() ?: emptySet(),
            articlesMistakes = prefs.getStringSet(KEY_ARTICLES_MISTAKES, emptySet())?.toSet() ?: emptySet()
        )
    }

    fun saveWriting(context: Context, mastered: Set<String>, mistakes: Set<String>) {
        val cleanMistakes = mistakes - mastered
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_WRITING_MASTERED, HashSet(mastered))
            .putStringSet(KEY_WRITING_MISTAKES, HashSet(cleanMistakes))
            .apply()
    }

    fun saveDictation(context: Context, mastered: Set<String>, mistakes: Set<String>) {
        val cleanMistakes = mistakes - mastered
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_DICTATION_MASTERED, HashSet(mastered))
            .putStringSet(KEY_DICTATION_MISTAKES, HashSet(cleanMistakes))
            .apply()
    }

    fun saveGrammar(context: Context, mastered: Set<String>, mistakes: Set<String>) {
        val cleanMistakes = mistakes - mastered
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_GRAMMAR_MASTERED, HashSet(mastered))
            .putStringSet(KEY_GRAMMAR_MISTAKES, HashSet(cleanMistakes))
            .apply()
    }

    fun saveArticles(context: Context, mastered: Set<String>, mistakes: Set<String>) {
        val cleanMistakes = mistakes - mastered
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_ARTICLES_MASTERED, HashSet(mastered))
            .putStringSet(KEY_ARTICLES_MISTAKES, HashSet(cleanMistakes))
            .apply()
    }

    fun mergeSnapshot(context: Context, imported: PracticeProgressSnapshot) {
        if (imported.isEmpty) return
        val current = loadSnapshot(context)

        val mergedWritingMastered = current.writingMastered + imported.writingMastered
        val mergedWritingMistakes = (current.writingMistakes + imported.writingMistakes) - mergedWritingMastered

        val mergedDictationMastered = current.dictationMastered + imported.dictationMastered
        val mergedDictationMistakes = (current.dictationMistakes + imported.dictationMistakes) - mergedDictationMastered

        val mergedGrammarMastered = current.grammarMastered + imported.grammarMastered
        val mergedGrammarMistakes = (current.grammarMistakes + imported.grammarMistakes) - mergedGrammarMastered

        val mergedArticlesMastered = current.articlesMastered + imported.articlesMastered
        val mergedArticlesMistakes = (current.articlesMistakes + imported.articlesMistakes) - mergedArticlesMastered

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_WRITING_MASTERED, HashSet(mergedWritingMastered))
            .putStringSet(KEY_WRITING_MISTAKES, HashSet(mergedWritingMistakes))
            .putStringSet(KEY_DICTATION_MASTERED, HashSet(mergedDictationMastered))
            .putStringSet(KEY_DICTATION_MISTAKES, HashSet(mergedDictationMistakes))
            .putStringSet(KEY_GRAMMAR_MASTERED, HashSet(mergedGrammarMastered))
            .putStringSet(KEY_GRAMMAR_MISTAKES, HashSet(mergedGrammarMistakes))
            .putStringSet(KEY_ARTICLES_MASTERED, HashSet(mergedArticlesMastered))
            .putStringSet(KEY_ARTICLES_MISTAKES, HashSet(mergedArticlesMistakes))
            .apply()
    }

    fun migrateLegacyWritingIfNeeded(
        context: Context,
        allWords: List<DictionaryWord>
    ): PracticeProgressSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_LEGACY_MIGRATED, false) || allWords.isEmpty()) {
            return loadSnapshot(context)
        }

        val legacyPrefs = context.getSharedPreferences(LEGACY_WRITING_PREFS, Context.MODE_PRIVATE)
        val oldMastered = legacyPrefs.getStringSet(LEGACY_KEY_MASTERED, emptySet())?.toSet() ?: emptySet()
        val oldMistakes = legacyPrefs.getStringSet(LEGACY_KEY_MISTAKES, emptySet())?.toSet() ?: emptySet()

        if (oldMastered.isNotEmpty() || oldMistakes.isNotEmpty()) {
            val wordsById = allWords.associateBy { it.id }

            fun convert(oldKeys: Set<String>): Set<String> = oldKeys.mapNotNull { oldKey ->
                val sep = oldKey.indexOf('_')
                if (sep <= 0) return@mapNotNull null
                val wordId = oldKey.substring(0, sep).toLongOrNull() ?: return@mapNotNull null
                val suffix = oldKey.substring(sep + 1)
                val word = wordsById[wordId] ?: return@mapNotNull null
                writingTaskKey(word, suffix)
            }.toSet()

            val current = loadSnapshot(context)
            val newMastered = current.writingMastered + convert(oldMastered)
            val newMistakes = (current.writingMistakes + convert(oldMistakes)) - newMastered
            saveWriting(context, newMastered, newMistakes)

            legacyPrefs.edit().clear().apply()
        }

        prefs.edit().putBoolean(KEY_LEGACY_MIGRATED, true).apply()
        return loadSnapshot(context)
    }
}