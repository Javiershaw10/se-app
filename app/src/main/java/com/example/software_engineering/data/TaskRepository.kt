package com.example.software_engineering.data

import com.example.software_engineering.model.Priority
import com.example.software_engineering.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TaskRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getTasksByUser(userId: String): Flow<List<Task>> = callbackFlow {
        val listener = db.collection("users/$userId/tasks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val tasks = snap?.documents?.mapNotNull { doc ->
                    runCatching {
                        Task(
                            id = doc.id,
                            userId = userId,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            subject = doc.getString("subject") ?: "",
                            isCompleted = doc.getBoolean("isCompleted") ?: false,
                            priority = Priority.valueOf(doc.getString("priority") ?: Priority.MEDIUM.name),
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    }.getOrNull()
                } ?: emptyList()
                trySend(tasks)
            }
        awaitClose { listener.remove() }
    }

    suspend fun insertTask(task: Task) {
        db.collection("users/${task.userId}/tasks").document(task.id).set(task.toMap()).await()
    }

    suspend fun updateTask(task: Task) {
        db.collection("users/${task.userId}/tasks").document(task.id).set(task.toMap()).await()
    }

    suspend fun deleteTask(task: Task) {
        db.collection("users/${task.userId}/tasks").document(task.id).delete().await()
    }

    suspend fun getCompletedCount(userId: String): Int {
        return db.collection("users/$userId/tasks")
            .whereEqualTo("isCompleted", true)
            .get().await().size()
    }
}

private fun Task.toMap() = mapOf(
    "title" to title,
    "description" to description,
    "subject" to subject,
    "isCompleted" to isCompleted,
    "priority" to priority.name,
    "createdAt" to createdAt
)
