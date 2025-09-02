package com.example.sociallearningapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sociallearningapp.data.repository.QuizRepository
import com.example.sociallearningapp.data.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val quizRepository: QuizRepository = QuizRepository(),
    private val taskRepository: TaskRepository = TaskRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) : ViewModel() {

    private val _name = MutableStateFlow("User")
    val username: StateFlow<String> = _name.asStateFlow()
    private val _bestScore = MutableStateFlow("0/0")
    val bestScore: StateFlow<String> = _bestScore.asStateFlow()

    private val _email = MutableStateFlow(auth.currentUser?.email ?: "Not available")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _quizHistoryCount = MutableStateFlow(0)
    val quizHistoryCount: StateFlow<Int> = _quizHistoryCount.asStateFlow()

    private val _taskCount = MutableStateFlow(0)
    val taskCount: StateFlow<Int> = _taskCount.asStateFlow()

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                database.getReference("users").child(uid).get().addOnSuccessListener { snapshot ->
                    val name = snapshot.child("name").getValue(String::class.java)
                    if (!name.isNullOrBlank()) {
                        _name.value = name
                    }
                }
                quizRepository.observeQuizResults(uid).collect { results ->
                    _quizHistoryCount.value = results.size
                    if (results.isNotEmpty()) {
                        val best = results.maxByOrNull { it.score }
                        _bestScore.value = "${best?.score ?: 0}/${best?.total ?: 0}"
                    } else {
                        _bestScore.value = "0/0"
                    }
                }
            }
        }

        viewModelScope.launch {
            taskRepository.tasks.collect { tasks ->
                _taskCount.value = tasks.size
            }
        }
    }

    // ✅ Update profile (Auth + Realtime DB)
    fun updateUserProfile(newName: String, newEmail: String) {
        val user = auth.currentUser
        val uid = user?.uid ?: return

        // Update email in FirebaseAuth
        user.updateEmail(newEmail).addOnCompleteListener {
            if (it.isSuccessful) {
                _email.value = newEmail
            }
        }

        // Update display name in FirebaseAuth
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(newName)
            .build()
        user.updateProfile(profileUpdates).addOnCompleteListener {
            if (it.isSuccessful) {
                _name.value = newName
            }
        }

        // Update in Realtime Database
        val updates = mapOf(
            "name" to newName,
            "email" to newEmail
        )
        database.getReference("users").child(uid).updateChildren(updates)
    }

    fun logout() {
        auth.signOut()
        _name.value = "User"
        _email.value = "Not available"
        _bestScore.value = "0/0"
        _quizHistoryCount.value = 0
        _taskCount.value = 0
    }
}
