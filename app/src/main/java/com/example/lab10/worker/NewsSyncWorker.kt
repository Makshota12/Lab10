package com.example.lab10.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.lab10.data.NewsRepository
import kotlinx.coroutines.delay
import java.util.Date

/**
 * Worker для фоновой синхронизации новостей.
 * Использует CoroutineWorker для поддержки приостанавливаемых функций (suspend).
 */
class NewsSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val repository = NewsRepository()
            val (syncTime, newsCount) = repository.syncNews()

            // Формируем выходные данные для передачи в UI
            val outputData = workDataOf(
                "sync_time" to syncTime,
                "news_count" to newsCount
            )

            // Возвращаем успех с данными
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

