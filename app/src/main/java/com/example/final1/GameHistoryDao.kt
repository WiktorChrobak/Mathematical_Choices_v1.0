package com.example.final1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: GameHistoryEntity)

    @Query("SELECT * FROM game_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<GameHistoryEntity>>


    @Query("SELECT * FROM game_history WHERE mode = :mode ORDER BY score DESC LIMIT 5")
    fun getTopScores(mode: String): Flow<List<GameHistoryEntity>>
/*
    @Query("DELETE FROM game_history")
    suspend fun clearHistory()
*/
    @Query("DELETE FROM game_history where id=:id")
    suspend fun clearHistory(id: Int)

}