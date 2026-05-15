package com.example.nalla_nudii.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TermDao {
    @Query(
        """
        SELECT * FROM terms
        WHERE english LIKE '%' || :query || '%'
           OR kannada LIKE '%' || :query || '%'
        ORDER BY english ASC
        """
    )
    fun searchTerms(query: String): Flow<List<TermEntity>>

    @Query(
        """
        SELECT * FROM terms
        WHERE (english LIKE '%' || :query || '%' OR kannada LIKE '%' || :query || '%')
          AND subject = :subject
        ORDER BY english ASC
        """
    )
    fun searchTermsBySubject(query: String, subject: String): Flow<List<TermEntity>>

    @Query("SELECT * FROM terms WHERE id = :termId LIMIT 1")
    suspend fun getTermById(termId: Int): TermEntity?

    @Query("SELECT * FROM terms ORDER BY id ASC LIMIT 1 OFFSET :offset")
    suspend fun getWordOfTheDay(offset: Int): TermEntity?

    @Query("SELECT COUNT(*) FROM terms")
    suspend fun countTerms(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerms(terms: List<TermEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerm(term: TermEntity): Long

    @Query("SELECT * FROM terms ORDER BY english ASC")
    fun getAllTerms(): Flow<List<TermEntity>>

    @Query("SELECT * FROM terms WHERE subject = :subject ORDER BY english ASC")
    fun getAllTermsBySubject(subject: String): Flow<List<TermEntity>>
}
