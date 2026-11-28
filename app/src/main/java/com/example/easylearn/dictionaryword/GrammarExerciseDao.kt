package com.example.easylearn.dictionaryword

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GrammarExerciseDao {

    // Все грамматические задания
    @Query("""
        SELECT * FROM grammar_exercises
        ORDER BY germanWord ASC
    """)
    fun getAllExercises(): Flow<List<GrammarExercise>>

    // Получить задание по ID
    @Query("""
        SELECT * FROM grammar_exercises
        WHERE id = :exerciseId
    """)
    suspend fun getExerciseById(
        exerciseId: Long
    ): GrammarExercise?

    // Добавить задание
    @Insert
    suspend fun insertExercise(
        exercise: GrammarExercise
    ): Long

    // Изменить задание
    @Update
    suspend fun updateExercise(
        exercise: GrammarExercise
    )

    // Удалить задание
    @Delete
    suspend fun deleteExercise(
        exercise: GrammarExercise
    )

    // Получить задания определённого уровня
    @Query("""
        SELECT * FROM grammar_exercises
        WHERE difficultyLevel = :level
        ORDER BY germanWord ASC
    """)
    fun getExercisesByDifficulty(
        level: Int
    ): Flow<List<GrammarExercise>>

    // Поиск заданий
    @Query("""
        SELECT * FROM grammar_exercises
        WHERE germanWord LIKE '%' || :query || '%'
        OR translation LIKE '%' || :query || '%'
        ORDER BY germanWord ASC
    """)
    fun searchExercises(
        query: String
    ): Flow<List<GrammarExercise>>
}