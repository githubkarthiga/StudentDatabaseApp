package com.example.studentdatabaseapp.model

data class Student(
    var id: Long = 0,
    var name: String,
    var photoPath: String,
    var lat: Double,
    var lng: Double,
    // add optional fields if needed
    var phone: String? = null
)
