package com.billsplitter.app.data.local

import androidx.room.*
import com.billsplitter.app.data.model.SplitHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface SplitHistoryDao {
    @Query("SELECT * FROM split_history ORDER BY timestamp DESC LIMIT 10")
    fun getRecentHistory(): Flow<List<SplitHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: SplitHistory)

    @Delete
    suspend fun delete(history: SplitHistory)

    @Query("DELETE FROM split_history")
    suspend fun clearAll()
}