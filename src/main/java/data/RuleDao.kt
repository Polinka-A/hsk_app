package com.example.hsk_app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RuleDao {
    @Query("SELECT * FROM rules WHERE level = :level")
    suspend fun getRulesByLevel(level: Int): List<Rule>

    @Insert
    suspend fun insertRules(rules: List<Rule>)
}