package com.example.opios
/**
import android.app.Application
import androidx.work.*
import com.example.opios.data.worker.ScheduleRefreshWorker
import java.util.concurrent.TimeUnit

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        // Планируем ежедневное обновление расписания (раз в сутки)
        val workRequest = PeriodicWorkRequestBuilder<ScheduleRefreshWorker>(
            1, TimeUnit.DAYS,
            15, TimeUnit.MINUTES // flex-период для точности
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "schedule_refresh",
            ExistingPeriodicWorkPolicy.KEEP, // не создаём новый, если уже есть
            workRequest
        )
    }
}
        **/