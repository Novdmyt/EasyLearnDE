package com.example.easylearn.backup

import android.content.Context
import android.net.Uri
import com.example.easylearn.dictionaryword.DictionaryWord
import org.json.JSONArray
import org.json.JSONObject

data class DictionaryBackupData(
    val words: List<DictionaryWord>,
    val progress: PracticeProgressSnapshot? = null
)

object DictionaryBackupManager {

    fun exportToJson(
        words: List<DictionaryWord>,
        progress: PracticeProgressSnapshot? = null
    ): String {
        val root = JSONObject()
        root.put("version", 5)
        root.put("exportedAt", System.currentTimeMillis())

        val wordsArray = JSONArray()
        words.forEach { word ->
            val obj = JSONObject().apply {
                put("germanWord", word.germanWord)
                put("translation", word.translation)
                put("article", word.article ?: JSONObject.NULL)
                put("isPlural", word.isPlural)
                put("wordType", word.wordType)
                put("verbPraesens", word.verbPraesens)
                put("verbPraeteritum", word.verbPraeteritum)
                put("verbPerfekt", word.verbPerfekt)
                put("exampleGerman", word.exampleGerman)
                put("exampleRussian", word.exampleRussian)
                put("isLearned", word.isLearned)
                put("createdAt", word.createdAt)
                put("nextReviewAt", word.nextReviewAt)
                put("lastReviewedAt", word.lastReviewedAt ?: JSONObject.NULL)
                put("reviewCount", word.reviewCount)
                put("repetitionInterval", word.repetitionInterval)
            }
            wordsArray.put(obj)
        }

        root.put("words", wordsArray)

        if (progress != null && !progress.isEmpty) {
            val progressObj = JSONObject().apply {
                put("writingMastered", toJsonArray(progress.writingMastered))
                put("writingMistakes", toJsonArray(progress.writingMistakes))
                put("dictationMastered", toJsonArray(progress.dictationMastered))
                put("dictationMistakes", toJsonArray(progress.dictationMistakes))
                put("grammarMastered", toJsonArray(progress.grammarMastered))
                put("grammarMistakes", toJsonArray(progress.grammarMistakes))
                put("articlesMastered", toJsonArray(progress.articlesMastered))
                put("articlesMistakes", toJsonArray(progress.articlesMistakes))
            }
            root.put("practiceProgress", progressObj)
        }

        return root.toString(2)
    }

    fun importFromJson(jsonString: String): List<DictionaryWord> {
        return importBackupFromJson(jsonString).words
    }

    fun importBackupFromJson(jsonString: String): DictionaryBackupData {
        val root = JSONObject(jsonString)
        val wordsArray = root.getJSONArray("words")
        val result = mutableListOf<DictionaryWord>()

        for (i in 0 until wordsArray.length()) {
            val obj = wordsArray.getJSONObject(i)

            val germanWord = obj.optString("germanWord", "").trim()
            val translation = obj.optString("translation", "").trim()
            if (germanWord.isBlank() || translation.isBlank()) continue

            val article = if (obj.isNull("article")) {
                null
            } else {
                obj.optString("article", "").trim().takeIf { it.isNotBlank() }
            }

            val lastReviewedAt = if (obj.isNull("lastReviewedAt")) {
                null
            } else {
                obj.optLong("lastReviewedAt")
            }

            result.add(
                DictionaryWord(
                    id = 0,
                    germanWord = germanWord,
                    translation = translation,
                    article = article,
                    wordType = obj.optString("wordType", if (article != null) "NOUN" else "OTHER"),
                    verbPraesens = obj.optString("verbPraesens", ""),
                    verbPraeteritum = obj.optString("verbPraeteritum", ""),
                    verbPerfekt = obj.optString("verbPerfekt", ""),
                    exampleGerman = obj.optString("exampleGerman", ""),
                    exampleRussian = obj.optString("exampleRussian", ""),
                    isLearned = obj.optBoolean("isLearned", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    nextReviewAt = obj.optLong("nextReviewAt", 0L),
                    lastReviewedAt = lastReviewedAt,
                    reviewCount = obj.optInt("reviewCount", 0),
                    repetitionInterval = obj.optInt("repetitionInterval", 0),
                    isPlural = obj.optBoolean("isPlural", false)
                )
            )
        }

        val progress = root.optJSONObject("practiceProgress")?.let { pObj ->
            PracticeProgressSnapshot(
                writingMastered = readStringSet(pObj.optJSONArray("writingMastered")),
                writingMistakes = readStringSet(pObj.optJSONArray("writingMistakes")),
                dictationMastered = readStringSet(pObj.optJSONArray("dictationMastered")),
                dictationMistakes = readStringSet(pObj.optJSONArray("dictationMistakes")),
                grammarMastered = readStringSet(pObj.optJSONArray("grammarMastered")),
                grammarMistakes = readStringSet(pObj.optJSONArray("grammarMistakes")),
                articlesMastered = readStringSet(pObj.optJSONArray("articlesMastered")),
                articlesMistakes = readStringSet(pObj.optJSONArray("articlesMistakes"))
            )
        }

        return DictionaryBackupData(
            words = result,
            progress = progress
        )
    }

    private fun toJsonArray(items: Set<String>): JSONArray {
        val array = JSONArray()
        items.sorted().forEach { array.put(it) }
        return array
    }

    private fun readStringSet(array: JSONArray?): Set<String> {
        if (array == null) return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val value = array.optString(i, "").trim()
            if (value.isNotBlank()) set.add(value)
        }
        return set
    }

    fun writeTextToUri(context: Context, uri: Uri, text: String) {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(text.toByteArray(Charsets.UTF_8))
        } ?: error("Не удалось открыть файл для записи")
    }

    fun readTextFromUri(context: Context, uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("Не удалось открыть файл для чтения")
    }
}