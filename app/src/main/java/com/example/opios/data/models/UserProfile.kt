package com.example.opios.data.models

data class UserProfile(
    val firstName: String = "",
    val lastName: String = "",
    val patronymic: String = "",
    val gender: String = "",
    val birthDate: String = "",
    val militaryStatus: String = "",
    val recordBookNumber: String = "",
    val group: String = "",
    val status: String = "",
    val enrollmentCategory: String = "",
    val institute: String = "",
    val educationalProgram: String = "",
    val studyForm: String = "",
    val admissionYear: String = "",
    val currentYearOfStudy: String = ""
)