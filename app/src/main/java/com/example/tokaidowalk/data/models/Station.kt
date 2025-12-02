package com.example.tokaidowalk.data.models

data class Station(
    val number: Int,
    val name: String,
    val modernName: String,
    val latitude: Double,
    val longitude: Double,
    val distanceFromStart: Double,
    val distanceToNext: Double,
    val prefecture: String,
    val description: String
)