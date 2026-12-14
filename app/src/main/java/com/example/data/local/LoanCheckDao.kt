package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanCheckDao {
    @Query("SELECT * FROM loan_checks WHERE userId = :userId ORDER BY createdAt DESC, id DESC")
    fun observeAllChecks(userId: String): Flow<List<LoanCheckEntity>>

    @Query("SELECT * FROM loan_checks WHERE userId = :userId ORDER BY createdAt DESC, id DESC LIMIT 1")
    fun observeLatestCheck(userId: String): Flow<LoanCheckEntity?>

    @Query("SELECT * FROM loan_checks WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getCheckById(id: Long, userId: String): LoanCheckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheck(entity: LoanCheckEntity): Long

    @Query("DELETE FROM loan_checks WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: Long, userId: String)

    @Query("DELETE FROM loan_checks WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}
