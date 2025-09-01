package com.example.sociallearningapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sociallearningapp.data.repository.QuizRepository
import com.example.sociallearningapp.data.repository.TaskRepository
import com.google.firebase.auth.FirebaseAuth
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

    // 🔹 Quiz + Task counts
    private val _quizHistoryCount = MutableStateFlow(0)
    val quizHistoryCount: StateFlow<Int> = _quizHistoryCount.asStateFlow()

    private val _taskCount = MutableStateFlow(0)
    val taskCount: StateFlow<Int> = _taskCount.asStateFlow()

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            // ✅ Observe user name from database
            viewModelScope.launch {
                database.getReference("users").child(uid).get().addOnSuccessListener { snapshot ->
                    val name = snapshot.child("name").getValue(String::class.java)
                    if (!name.isNullOrBlank()) {
                        _name.value = name
                    }
                }
                // ✅ Observe quiz results in real time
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

        // ✅ Observe tasks in real time
        viewModelScope.launch {
            taskRepository.tasks.collect { tasks ->
                _taskCount.value = tasks.size
            }
        }
    }

    // Optional: Refresh profile info manually
    fun refreshProfile() {
        _name.value = auth.currentUser?.displayName ?: "Not available"
        _email.value = auth.currentUser?.email ?: "Not available"
    }

    // ✅ Logout function
    fun logout() {
        auth.signOut()
        // Reset profile state
        _name.value = "User"
        _email.value = "Not available"
        _bestScore.value = "0/0"
        _quizHistoryCount.value = 0
        _taskCount.value = 0
    }
}
