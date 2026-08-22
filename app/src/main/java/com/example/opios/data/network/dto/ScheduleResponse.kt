package com.example.opios.data.network.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ScheduleResponse(
    @Json(name = "numerator") val numerator: List<List<LessonDto>>,
    @Json(name = "denominator") val denominator: List<List<LessonDto>>
)

@JsonClass(generateAdapter = true)
data class LessonDto(
    @Json(name = "date") val date: String,          // "dd.MM.yyyy"
    @Json(name = "number") val number: String,
    @Json(name = "start_time") val startTime: String,
    @Json(name = "end_time") val endTime: String,
    @Json(name = "title") val name: String,
    @Json(name = "lecturer") val lecturer: String?,
    @Json(name = "type") val type: String,
    @Json(name = "classroom") val classroom: String?,
    @Json(name = "group") val group: String,
    @Json(name = "online") val online: Boolean? = false,
    @Json(name = "link") val link: String? = null
)