package com.example.opios.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ScheduleResponse(
    val numerator: List<List<LessonDto>>? = null,   // может отсутствовать
    val denominator: List<List<LessonDto>>
)

@JsonClass(generateAdapter = true)
data class LessonDto(
    @Json(name = "date") val date: String,
    @Json(name = "number") val number: String,
    @Json(name = "title") val name: String,
    @Json(name = "classroom") val classroom: String?,
    @Json(name = "group") val group: String,
    @Json(name = "start_time") val startTime: String,
    @Json(name = "end_time") val endTime: String,
    @Json(name = "lecturer") val lecturer: String?,
    @Json(name = "type") val type: String
)