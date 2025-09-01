package com.example.sociallearningapp.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sociallearningapp.ui.viewmodel.ChatViewModel

class ChatViewModelFactory(private val userId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
