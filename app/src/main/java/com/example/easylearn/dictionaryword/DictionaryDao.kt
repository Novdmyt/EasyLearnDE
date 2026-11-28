package com.example.easylearn.dictionaryword

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DictionaryDao {

    @Query("SELECT * FROM dictionary_words ORDER BY germanWord ASC")
    fun getAllWords(): Flow<List<DictionaryWord>>
    @Query("SELECT * FROM dictionary_words ORDER BY germanWord ASC")
    suspend fun getAllWordsOnce(): List<DictionaryWord>

    @Query("SELECT * FROM dictionary_words WHERE id = :wordId")
    suspend fun getWordById(wordId: Long): DictionaryWord?

    @Insert
    suspend fun insertWord(word: DictionaryWord): Long

    @Update
    suspend fun updateWord(word: DictionaryWord)

    @Delete
    suspend fun deleteWord(word: DictionaryWord)

    @Query("""
        SELECT * FROM dictionary_words
        WHERE germanWord LIKE '%' || :searchQuery || '%'
        OR translation LIKE '%' || :searchQuery || '%'
        ORDER BY germanWord ASC
    """)
    fun searchWords(searchQuery: String): Flow<List<DictionaryWord>>

    // Слова, которые пора повторить
    @Query("""
        SELECT * FROM dictionary_words
        WHERE nextReviewAt = 0
        OR nextReviewAt <= :currentTime
        ORDER BY nextReviewAt ASC, germanWord ASC
    """)
    fun getWordsForReview(currentTime: Long): Flow<List<DictionaryWord>>

    // Количество слов, которые пора повторить
    @Query("""
        SELECT COUNT(*) FROM dictionary_words
        WHERE nextReviewAt = 0
        OR nextReviewAt <= :currentTime
    """)
    fun getWordsForReviewCount(currentTime: Long): Flow<Int>
}