package com.example.sociallearningapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.example.sociallearningapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _user = MutableStateFlow<FirebaseUser?>(repository.getCurrentUser())
    val user: StateFlow<FirebaseUser?> = _user

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun logout() {
        repository.logout()
        _user.value = null
    }

    fun login(email: String, password: String) {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.loginUser(email, password)
            _loading.value = false
            result.onSuccess { firebaseUser -> _user.value = firebaseUser }
                .onFailure { exception -> _error.value = exception.localizedMessage ?: "Login failed" }
        }
    }

    /**
     * Updated register with callback for UI
     */
    fun register(name: String, email: String, password: String, callback: (Boolean) -> Unit) {
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.registerUser(name, email, password)
            _loading.value = false
            result.onSuccess { firebaseUser ->
                _user.value = firebaseUser
                callback(true)
            }.onFailure { exception ->
                _error.value = exception.localizedMessage ?: "Registration failed"
                callback(false)
            }
        }
    }
}
