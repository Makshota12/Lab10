package com.example.lab10.data

import kotlinx.coroutines.delay
import java.util.Date

/**
 * Репозиторий для работы с новостями.
 * В реальном приложении здесь была бы логика работы с API и базой данных.
 */
class NewsRepository {
    
    /**
     * Симулирует получение свежих новостей.
     */
    suspend fun syncNews(): Pair<String, Int> {
        // Имитируем сетевую задержку
        delay(2000)
        
        val syncTime = Date().toString()
        val newsCount = (1..15).random()
        
        return syncTime to newsCount
    }
}

