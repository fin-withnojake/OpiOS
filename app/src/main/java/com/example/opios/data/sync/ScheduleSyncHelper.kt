package com.example.opios.data.sync
/**
import android.content.Context
import android.util.Log
import com.example.opios.data.local.AppDatabase
import com.example.opios.data.prefs.PreferencesManager
import com.example.opios.data.repository.ScheduleRepository
import java.text.SimpleDateFormat
import java.util.*

class ScheduleSyncHelper(private val context: Context) {
    private val TAG = "ScheduleSyncHelper"
    private val DAYS_FORWARD = 30

    suspend fun syncGroup(groupId: Int, prefs: PreferencesManager) {
        // Получаем БД с контекстом
        val db = AppDatabase.getInstance(context)
        val repository = ScheduleRepository(db.scheduleEntryDao())

        try {
            val today = Calendar.getInstance()
            clearTime(today)
            val endDate = today.clone() as Calendar
            endDate.add(Calendar.DAY_OF_YEAR, DAYS_FORWARD)

            var currentWeekStart = today.clone() as Calendar
            currentWeekStart.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

            while (currentWeekStart.before(endDate)) {
                val dateStr = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(currentWeekStart.time)
                repository.fetchAndSaveWeek(groupId, dateStr)
                currentWeekStart.add(Calendar.DAY_OF_YEAR, 7)
            }

            // Сохраняем время успешной синхронизации
            prefs.saveLastSyncTime(System.currentTimeMillis())
            Log.d(TAG, "Sync completed for group $groupId")

        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
            throw e
        }
    }

    private fun clearTime(calendar: Calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
    }
}
**/