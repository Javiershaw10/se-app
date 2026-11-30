package com.example.software_engineering.model

data class Session(
    val id: String,
    val title: String,
    val subject: String,
    val participants: List<Friend>,
    val durationMinutes: Int,
    val isActive: Boolean = false
)
