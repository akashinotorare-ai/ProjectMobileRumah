package com.example.hanif_3tia.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hanif_3tia.data.entity.VocabularyEntity

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM vocabulary_items ORDER BY word ASC")
    fun getAll(): List<VocabularyEntity>

    @Query("SELECT * FROM vocabulary_items WHERE word LIKE :keyword OR meaning LIKE :keyword ORDER BY word ASC")
    fun searchWords(keyword: String): List<VocabularyEntity>

    @Query("SELECT * FROM vocabulary_items WHERE category = :category ORDER BY word ASC")
    fun getByCategory(category: String): List<VocabularyEntity>

    @Query("SELECT * FROM vocabulary_items WHERE id = :id LIMIT 1")
    fun getById(id: Int): VocabularyEntity?

    @Query("SELECT COUNT(*) FROM vocabulary_items")
    fun countAll(): Int

    @Query("SELECT COUNT(*) FROM vocabulary_items WHERE category = :category")
    fun countByCategory(category: String): Int

    @Query("SELECT COUNT(*) FROM vocabulary_items WHERE category = :category AND isMemorized = 1")
    fun countMemorizedByCategory(category: String): Int

    @Query("SELECT COUNT(*) FROM vocabulary_items WHERE isMemorized = 1")
    fun countMemorized(): Int

    @Query("UPDATE vocabulary_items SET isMemorized = 1 WHERE id = :id")
    fun markAsMemorized(id: Int)

    @Query("UPDATE vocabulary_items SET isMemorized = 0")
    fun resetAllMemorized()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<VocabularyEntity>)
}
