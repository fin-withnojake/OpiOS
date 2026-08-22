package com.example.opios.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.http.GET

interface LecturerApiService {
    @GET("lecturers")
    suspend fun getLecturers(): List<String>
}

object LecturerApiClient {
    private const val BASE_URL = "https://petrsu.egipti.com/api/v2/"

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    })
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .build()
    }

    val service: LecturerApiService by lazy {
        retrofit.create(LecturerApiService::class.java)
    }
}