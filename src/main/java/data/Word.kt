package com.example.hsk_app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chinese: String,
    val pinyin: String,
    val translation: String,
    val level: Int,
    var isLearned: Boolean = false,
    val userLogin: String = "default"
)