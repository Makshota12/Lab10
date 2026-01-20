package com.example.lab10.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.work.*
import com.example.lab10.worker.NewsSyncWorker
import java.util.concurrent.TimeUnit

/**
 * ViewModel для управления фоновой синхронизацией.
 * Наследуется от AndroidViewModel для доступа к контексту приложения.
 */
class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val workManager = WorkManager.getInstance(application)
    
    // Имя уникальной периодической работы
    private val SYNC_WORK_NAME = "news_sync_work"

    private val _syncStatus = MutableLiveData<String>("Ожидание...")
    val syncStatus: LiveData<String> = _syncStatus

    /**
     * Запускает периодическую синхронизацию с заданными ограничениями.
     */
    fun startPeriodicSync() {
        // 1. Определение ограничений (Constraints)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED) // Только Wi-Fi
            .setRequiresCharging(true) // Только при зарядке
            .build()

        // 2. Создание PeriodicWorkRequest
        val syncRequest = PeriodicWorkRequestBuilder<NewsSyncWorker>(
            6, TimeUnit.HOURS, // Повтор каждые 6 часов
            15, TimeUnit.MINUTES // Интервал гибкости (flex)
        )
            .setConstraints(constraints)
            .addTag("news_sync_tag")
            .build()

        // 3. Постановка задачи в очередь (Unique Work)
        workManager.enqueueUniquePeriodicWork(
            SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Оставить существующую, если есть
            syncRequest
        )

        _syncStatus.value = "Синхронизация запланирована (6ч, Wi-Fi, Зарядка)"
        
        // Наблюдаем за состоянием работы
        observeWorkStatus(syncRequest.id)
    }

    /**
     * Отменяет запланированную синхронизацию.
     */
    fun cancelSync() {
        workManager.cancelUniqueWork(SYNC_WORK_NAME)
        _syncStatus.value = "Синхронизация отменена"
    }

    /**
     * Запуск разовой задачи для проверки (OneTimeWorkRequest).
     */
    fun runSingleSync() {
        val singleRequest = OneTimeWorkRequestBuilder<NewsSyncWorker>()
            .build()
        
        workManager.enqueue(singleRequest)
        observeWorkStatus(singleRequest.id)
    }

    private fun observeWorkStatus(id: java.util.UUID) {
        // В реальном приложении лучше использовать LifecycleOwner в Fragment/Activity
        // Но для демонстрации здесь используем observeForever (в учебных целях)
        workManager.getWorkInfoByIdLiveData(id).observeForever { workInfo ->
            if (workInfo != null) {
                when (workInfo.state) {
                    WorkInfo.State.ENQUEUED -> _syncStatus.postValue("В очереди...")
                    WorkInfo.State.RUNNING -> _syncStatus.postValue("Выполняется синхронизация...")
                    WorkInfo.State.SUCCEEDED -> {
                        val time = workInfo.outputData.getString("sync_time")
                        val count = workInfo.outputData.getInt("news_count", 0)
                        _syncStatus.postValue("Успех: $count новостей ($time)")
                    }
                    WorkInfo.State.FAILED -> _syncStatus.postValue("Ошибка синхронизации")
                    WorkInfo.State.CANCELLED -> _syncStatus.postValue("Работа отменена")
                    else -> {}
                }
            }
        }
    }
}

