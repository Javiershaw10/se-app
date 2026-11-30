package com.example.software_engineering.model

import java.util.UUID

enum class Priority { LOW, MEDIUM, HIGH }

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val subject: String = "",
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val createdAt: Long = System.currentTimeMillis()
)
