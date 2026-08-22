package com.example.opios.data.remote

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class ScheduleApiClient {
    private val client = OkHttpClient()
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    companion object {
        private const val TAG = "ScheduleApi"
    }

    suspend fun fetchSchedule(groupId: String): ScheduleResponse {
        // 👇 Переключаем выполнение на IO-поток
        return withContext(Dispatchers.IO) {
            val url = "https://petrsu.egipti.com/api/v2/schedule/$groupId"
            Log.d(TAG, "Fetching URL: $url")

            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            val response = client.newCall(request).execute()
            Log.d(TAG, "Response code: ${response.code}")

            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "no body"
                Log.e(TAG, "Error response: $errorBody")
                throw IOException("Unexpected code ${response.code}, body: $errorBody")
            }

            val json = response.body?.string() ?: throw IOException("Empty response")
            Log.d(TAG, "Response JSON length: ${json.length}")
            if (json.length > 500) {
                Log.d(TAG, "JSON preview: ${json.substring(0, 500)}...")
            } else {
                Log.d(TAG, "JSON: $json")
            }

            val adapter = moshi.adapter(ScheduleResponse::class.java)
            try {
                adapter.fromJson(json) ?: throw IOException("Failed to parse JSON (null result)")
            } catch (e: Exception) {
                Log.e(TAG, "JSON parsing error", e)
                throw IOException("Failed to parse JSON: ${e.message}")
            }
        }
    }
}