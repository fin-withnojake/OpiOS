package com.example.opios.data.worker
/**
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.opios.App
import com.example.opios.data.prefs.PreferencesManager
import com.example.opios.data.sync.ScheduleSyncHelper

class ScheduleRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val groupId = 22102 // потом можно вынести в настройки
            val prefs = PreferencesManager(applicationContext)
            val helper = ScheduleSyncHelper(applicationContext)
            helper.syncGroup(groupId, prefs)
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
        **/