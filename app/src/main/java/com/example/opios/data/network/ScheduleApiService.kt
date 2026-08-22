package com.example.opios.data.network

import com.example.opios.data.network.dto.ScheduleResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ScheduleApiService {
    @GET("api/v2/schedule/{groupId}")
    suspend fun getSchedule(
        @Path("groupId") groupId: Int,
        @Query("date") date: String? = null   // дата начала недели в формате dd.MM.yyyy
    ): ScheduleResponse
}