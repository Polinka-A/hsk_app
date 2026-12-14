package com.example.hsk_app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface WordDao {
    // Получить 20 слов для тренировки (только невыученные ДЛЯ ЭТОГО ПОЛЬЗОВАТЕЛЯ)
    @Query("SELECT * FROM words WHERE level = :level AND isLearned = 0 AND userLogin = :userLogin LIMIT 20")
    suspend fun getWordsForTraining(level: Int, userLogin: String): List<Word>

    // Пометить слово как выученное
    @Query("UPDATE words SET isLearned = 1 WHERE id = :wordId")
    suspend fun markAsLearned(wordId: Int)

    // Общий прогресс по уровню (для конкретного пользователя)
    @Query("SELECT COUNT(*) FROM words WHERE level = :level AND isLearned = 1 AND userLogin = :userLogin")
    suspend fun getLearnedCount(level: Int, userLogin: String): Int

    // Всего слов в уровне (для конкретного пользователя)
    @Query("SELECT COUNT(*) FROM words WHERE level = :level AND userLogin = :userLogin")
    suspend fun getTotalCount(level: Int, userLogin: String): Int

    // Сброс прогресса (для конкретного пользователя)
    @Query("UPDATE words SET isLearned = 0 WHERE level = :level AND userLogin = :userLogin")
    suspend fun resetLevelProgress(level: Int, userLogin: String)

    // Добавить список слов (при заполнении базы)
    @Insert
    suspend fun insertWords(words: List<Word>)

    // Добавить одно слово (вручную)
    @Insert
    suspend fun insertWord(word: Word)

    // Получить все слова уровня (для управления)
    @Query("SELECT * FROM words WHERE level = :level AND userLogin = :userLogin")
    suspend fun getAllWordsByLevel(level: Int, userLogin: String): List<Word>

    // Удалить слово
    @Query("DELETE FROM words WHERE id = :wordId")
    suspend fun deleteWord(wordId: Int)

    // Обновить слово
    @Update
    suspend fun updateWord(word: Word)
}