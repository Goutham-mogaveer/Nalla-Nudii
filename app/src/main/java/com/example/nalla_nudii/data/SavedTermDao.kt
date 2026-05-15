package com.example.nalla_nudii.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTermDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTerm(savedTerm: SavedTermEntity)

    @Query("DELETE FROM saved_terms WHERE term_id = :termId")
    suspend fun unsaveTerm(termId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_terms WHERE term_id = :termId)")
    fun isSaved(termId: Int): Flow<Boolean>

    @Transaction
    @Query("SELECT * FROM saved_terms ORDER BY saved_at DESC")
    fun getSavedTerms(): Flow<List<SavedTermWithTerm>>

    @Query("UPDATE saved_terms SET status = :status WHERE term_id = :termId")
    suspend fun updateStatus(termId: Int, status: String)
}
