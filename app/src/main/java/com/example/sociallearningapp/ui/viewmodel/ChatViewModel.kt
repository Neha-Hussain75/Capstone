package com.example.sociallearningapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.sociallearningapp.data.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChatViewModel(
    private val userId: String
) : ViewModel() {

    private val database = FirebaseDatabase.getInstance().reference
    private val messagesRef = database.child("messages")
    private val onlineRef = database.child("onlineUsers")
    private val auth = FirebaseAuth.getInstance()

    // Messages state
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    // Online users state
    private val _onlineUsers = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val onlineUsers: StateFlow<Map<String, Boolean>> = _onlineUsers

    init {
        listenMessages()
        listenOnlineUsers()
    }

    private fun listenMessages() {
        messagesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val msgs = snapshot.children.mapNotNull { it.getValue(Message::class.java) }
                    .sortedBy { it.timestamp }
                _messages.value = msgs
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun listenOnlineUsers() {
        onlineRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val map = snapshot.children.associate { child ->
                    child.key!! to (child.getValue(Boolean::class.java) ?: false)
                }
                _onlineUsers.value = map
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val key = messagesRef.push().key ?: return

        val senderName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"

        val message = Message(
            id = key,
            text = text,
            senderId = userId,
            senderName = senderName,
            timestamp = System.currentTimeMillis()
        )
        messagesRef.child(key).setValue(message)
    }

    fun setOnline(isOnline: Boolean) {
        onlineRef.child(userId).setValue(isOnline)
        if (isOnline) onlineRef.child(userId).onDisconnect().setValue(false)
    }

    // 🔹 Clear all chat messages
    fun clearChat() {
        messagesRef.removeValue()
    }
}
