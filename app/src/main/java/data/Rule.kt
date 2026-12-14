package com.example.hsk_app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rules")
data class Rule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,       // Название правила
    val explanation: String, // Объяснение
    val example: String,     // Пример использования
    val level: Int           // Уровень HSK
)