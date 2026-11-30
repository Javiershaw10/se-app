package com.example.software_engineering.data

import com.example.software_engineering.model.TimerMode
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TimerRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun saveSession(userId: String, mode: TimerMode, durationSeconds: Int) {
        val sessionId = UUID.randomUUID().toString()
        db.collection("users/$userId/timer_sessions").document(sessionId).set(
            mapOf(
                "mode" to mode.name,
                "durationSeconds" to durationSeconds,
                "completedAt" to System.currentTimeMillis()
            )
        ).await()
        if (mode == TimerMode.FOCUS) {
            db.collection("users").document(userId)
                .update("totalFocusMinutes", FieldValue.increment((durationSeconds / 60).toLong()))
                .await()
        }
    }

    suspend fun getTotalFocusMinutes(userId: String): Int {
        val doc = db.collection("users").document(userId).get().await()
        return (doc.getLong("totalFocusMinutes") ?: 0L).toInt()
    }

    suspend fun getWeeklyFocusMinutes(userId: String): Int {
        val weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        val snap = db.collection("users/$userId/timer_sessions")
            .whereEqualTo("mode", TimerMode.FOCUS.name)
            .get().await()
        return snap.documents
            .filter { (it.getLong("completedAt") ?: 0L) > weekAgo }
            .sumOf { (it.getLong("durationSeconds") ?: 0L) / 60 }
            .toInt()
    }
}
