package com.example.sociallearningapp.data.repository

import com.example.sociallearningapp.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    private val usersRef = database.getReference("users")

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun logout() {
        auth.signOut()
    }

    suspend fun loginUser(email: String, password: String): Result<FirebaseUser?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            Result.success(result.user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registers user with email & password, saves profile in database and updates displayName
     */
    suspend fun registerUser(name: String, email: String, password: String): Result<FirebaseUser?> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = authResult.user
            if (firebaseUser != null) {
                // Save in Realtime Database
                val user = User(
                    uid = firebaseUser.uid,
                    name = name.trim(),
                    email = email.trim(),
                    avatarUrl = ""
                )
                usersRef.child(firebaseUser.uid).setValue(user).await()

                // Update FirebaseAuth displayName
                val profileUpdates = com.google.firebase.auth.ktx.userProfileChangeRequest {
                    displayName = name.trim()
                }
                firebaseUser.updateProfile(profileUpdates).await()
            }
            Result.success(firebaseUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
