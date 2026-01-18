package com.example.final1

import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameHistoryDao,private val configDao: ConfigDao) {

    fun getAllHistory(): Flow<List<GameHistoryEntity>> {
        return dao.getAllHistory()
    }

    fun getConfig(): Flow<GameConfigEntity?> = configDao.getConfig()

    suspend fun saveConfig(config: GameConfigEntity) {
        configDao.insertOrUpdate(config)
    }
    suspend fun saveGameResult(result: GameHistoryEntity) {
        dao.insertResult(result)
    }

    suspend fun clearHistory(id: Int) {
        dao.clearHistory(id)
    }
}