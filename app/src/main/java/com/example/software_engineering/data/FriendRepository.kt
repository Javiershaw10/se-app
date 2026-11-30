package com.example.software_engineering.data

import com.example.software_engineering.model.Friend
import com.example.software_engineering.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FriendRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getFriends(userId: String): Flow<List<Friend>> = callbackFlow {
        val listener = db.collection("users/$userId/friends")
            .addSnapshotListener { snap, _ ->
                val friends = snap?.documents?.mapNotNull { doc ->
                    runCatching {
                        Friend(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            initials = doc.getString("initials") ?: "",
                            avatarColor = doc.getLong("avatarColor") ?: 0xFF3A3F88L,
                            status = doc.getString("status") ?: "Offline",
                            focusMinutesToday = (doc.getLong("focusMinutesToday") ?: 0L).toInt()
                        )
                    }.getOrNull()
                } ?: emptyList()
                trySend(friends)
            }
        awaitClose { listener.remove() }
    }

    suspend fun searchUserByEmail(email: String, currentUserId: String): User? {
        val snap = db.collection("users")
            .whereEqualTo("email", email.trim().lowercase())
            .limit(1)
            .get().await()
        return snap.documents.firstOrNull()?.let { doc ->
            if (doc.id == currentUserId) null
            else User(
                id = doc.id,
                name = doc.getString("name") ?: "",
                email = doc.getString("email") ?: "",
                avatarColor = doc.getLong("avatarColor") ?: 0xFF3A3F88L,
                bio = doc.getString("bio") ?: ""
            )
        }
    }

    suspend fun addFriend(currentUserId: String, friendUser: User) {
        val initials = friendUser.name.split(" ")
            .take(2)
            .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
            .ifEmpty { friendUser.name.take(2).uppercase() }
        db.collection("users/$currentUserId/friends").document(friendUser.id).set(
            mapOf(
                "name" to friendUser.name,
                "initials" to initials,
                "avatarColor" to friendUser.avatarColor,
                "status" to "Offline",
                "focusMinutesToday" to 0L,
                "addedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    suspend fun removeFriend(currentUserId: String, friendId: String) {
        db.collection("users/$currentUserId/friends").document(friendId).delete().await()
    }

    suspend fun getFriendUser(friendId: String): User? {
        val doc = db.collection("users").document(friendId).get().await()
        return if (doc.exists()) User(
            id = doc.id,
            name = doc.getString("name") ?: "",
            email = doc.getString("email") ?: "",
            avatarColor = doc.getLong("avatarColor") ?: 0xFF3A3F88L,
            bio = doc.getString("bio") ?: ""
        ) else null
    }

    suspend fun isAlreadyFriend(currentUserId: String, targetUserId: String): Boolean {
        return db.collection("users/$currentUserId/friends").document(targetUserId).get().await().exists()
    }

    suspend fun getFriendStats(friendId: String): Pair<Int, Int> {
        val totalFocusMinutes = run {
            val doc = db.collection("users").document(friendId).get().await()
            (doc.getLong("totalFocusMinutes") ?: 0L).toInt()
        }
        val completedTasks = db.collection("users/$friendId/tasks")
            .whereEqualTo("isCompleted", true)
            .get().await().size()
        return Pair(totalFocusMinutes, completedTasks)
    }
}
