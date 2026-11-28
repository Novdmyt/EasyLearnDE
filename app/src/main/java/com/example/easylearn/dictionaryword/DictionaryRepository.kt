package com.example.easylearn.dictionaryword

import kotlinx.coroutines.flow.Flow

class DictionaryRepository(
    private val dictionaryDao: DictionaryDao
) {

    val allWords: Flow<List<DictionaryWord>> =
        dictionaryDao.getAllWords()
    suspend fun getAllWordsOnce(): List<DictionaryWord> {
        return dictionaryDao.getAllWordsOnce()
    }

    suspend fun insertWord(word: DictionaryWord): Long {
        return dictionaryDao.insertWord(word)
    }

    suspend fun updateWord(word: DictionaryWord) {
        dictionaryDao.updateWord(word)
    }

    suspend fun deleteWord(word: DictionaryWord) {
        dictionaryDao.deleteWord(word)
    }

    suspend fun getWordById(id: Long): DictionaryWord? {
        return dictionaryDao.getWordById(id)
    }

    fun searchWords(query: String): Flow<List<DictionaryWord>> {
        return dictionaryDao.searchWords(query)
    }

    // Получить слова, которые пора повторить
    fun getWordsForReview(currentTime: Long): Flow<List<DictionaryWord>> {
        return dictionaryDao.getWordsForReview(currentTime)
    }

    // Получить количество слов для повторения
    fun getWordsForReviewCount(currentTime: Long): Flow<Int> {
        return dictionaryDao.getWordsForReviewCount(currentTime)
    }
}