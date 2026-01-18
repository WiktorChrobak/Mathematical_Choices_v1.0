package com.example.final1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val score: Int,
    val date: Long,
    val mode: String,
    val totalLimit: Int,
    val operations: String,
    val difficulty: String
)


