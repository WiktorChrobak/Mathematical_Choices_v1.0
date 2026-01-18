package com.example.final1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_config")
data class GameConfigEntity(
    @PrimaryKey val id: Int = 1,

    val isMusicOn: Boolean = true,
    val isSoundOn: Boolean = true,
    val isVibrationOn: Boolean = true,
    val theme: String = "BLUE",
    val language: String = "en"
)