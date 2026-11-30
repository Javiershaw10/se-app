package com.example.software_engineering.data

import com.example.software_engineering.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Login failed"))
            var doc = db.collection("users").document(uid).get().await()
            if (!doc.exists()) {
                // Profile wasn't saved during registration (e.g. Firestore rules weren't set up yet).
                // Create it now so the user can be found by friends search.
                val fallbackName = email.trim().substringBefore("@")
                db.collection("users").document(uid).set(
                    mapOf(
                        "name" to fallbackName,
                        "email" to email.trim().lowercase(),
                        "avatarColor" to 0xFF3A3F88L,
                        "bio" to "",
                        "totalFocusMinutes" to 0L,
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()
                doc = db.collection("users").document(uid).get().await()
            }
            Result.success(
                User(
                    id = uid,
                    name = doc.getString("name") ?: "",
                    email = doc.getString("email") ?: email.trim(),
                    avatarColor = doc.getLong("avatarColor") ?: 0xFF3A3F88L,
                    bio = doc.getString("bio") ?: ""
                )
            )
        } catch (e: Exception) {
            Result.failure(mapError(e))
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("Registration failed"))
            val avatarColor = 0xFF3A3F88L
            db.collection("users").document(uid).set(
                mapOf(
                    "name" to name.trim(),
                    "email" to email.trim().lowercase(),
                    "avatarColor" to avatarColor,
                    "bio" to "",
                    "totalFocusMinutes" to 0L,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(User(id = uid, name = name.trim(), email = email.trim(), avatarColor = avatarColor, bio = ""))
        } catch (e: Exception) {
            Result.failure(mapError(e))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(mapError(e))
        }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun signOut() = auth.signOut()

    private fun mapError(e: Exception): Exception = when (e) {
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> Exception("Invalid email or password")
        is FirebaseAuthUserCollisionException -> Exception("An account with this email already exists")
        is FirebaseAuthWeakPasswordException -> Exception("Password must be at least 6 characters")
        else -> {
            val msg = e.message ?: ""
            when {
                msg.contains("INVALID_LOGIN_CREDENTIALS") -> Exception("Invalid email or password")
                msg.contains("OPERATION_NOT_ALLOWED") -> Exception("Email/Password sign-in is not enabled. Enable it in the Firebase Console under Authentication → Sign-in method.")
                msg.contains("PERMISSION_DENIED") -> Exception("Database access denied. Check your Firestore security rules in the Firebase Console.")
                msg.contains("network", ignoreCase = true) || msg.contains("NETWORK") -> Exception("Network error. Please check your connection.")
                msg.contains("TOO_MANY_REQUESTS") -> Exception("Too many attempts. Please wait a moment and try again.")
                else -> Exception("Something went wrong: $msg")
            }
        }
    }
}
