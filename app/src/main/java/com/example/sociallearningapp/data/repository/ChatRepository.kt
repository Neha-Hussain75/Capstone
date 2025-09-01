package com.example.sociallearningapp.data.repository

import com.example.sociallearningapp.data.model.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class ChatRepository(private val userId: String) {

    private val database = FirebaseDatabase.getInstance()
    private val messagesRef = database.getReference("messages")
    private val onlineRef = database.getReference("onlineUsers")
    private val auth = FirebaseAuth.getInstance()

    // Observe messages as a Flow
    fun observeMessages(): Flow<List<Message>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Message::class.java) }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        messagesRef.addValueEventListener(listener)
        awaitClose { messagesRef.removeEventListener(listener) }
    }

    // Send a message
    fun sendMessage(text: String) {
        val msgKey = messagesRef.push().key ?: return

        // Fetch current user's displayName; default to "User" if null/blank
        val currentName = auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "User"

        val message = Message(
            id = msgKey,
            text = text,
            timestamp = System.currentTimeMillis(),
            senderId = userId,
            senderName = currentName
        )
        messagesRef.child(msgKey).setValue(message)
    }

    // Online/offline status
    fun setOnlineStatus(isOnline: Boolean) {
        onlineRef.child(userId).setValue(isOnline)
    }

    // Observe online users
    fun observeOnlineUsers(): Flow<Map<String, Boolean>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val map = snapshot.children.associate { it.key!! to (it.getValue(Boolean::class.java) ?: false) }
                trySend(map)
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        onlineRef.addValueEventListener(listener)
        awaitClose { onlineRef.removeEventListener(listener) }
    }
}
