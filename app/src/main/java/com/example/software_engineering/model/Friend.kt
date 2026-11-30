package com.example.software_engineering.model

data class Friend(
    val id: String,
    val name: String,
    val initials: String,
    val avatarColor: Long = 0xFF3A3F88,
    val status: String = "Online",
    val focusMinutesToday: Int = 0
)
