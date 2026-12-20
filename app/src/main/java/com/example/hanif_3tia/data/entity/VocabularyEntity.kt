package com.example.hanif_3tia.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary_items")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val word: String,
    val phonetic: String,
    val meaning: String,
    val example: String,
    val partOfSpeech: String,
    val category: String,
    val isMemorized: Boolean = false
)
