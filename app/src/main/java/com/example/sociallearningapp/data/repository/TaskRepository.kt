package com.example.sociallearningapp.data.repository

import com.example.sociallearningapp.data.model.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TaskRepository {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val userTasksRef: DatabaseReference?
        get() = auth.currentUser?.uid?.let { database.reference.child("tasks").child(it) }

    init {
        listenToTasks()
    }

    private fun listenToTasks() {
        userTasksRef?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val taskList = mutableListOf<Task>()
                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    task?.let { taskList.add(it) }
                }
                _tasks.value = taskList
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle errors if needed
            }
        })
    }

    fun addTask(task: Task) {
        val id = userTasksRef?.push()?.key ?: return
        task.id = id
        // Set userId from current user
        val taskWithUser = task.copy(userId = auth.currentUser?.uid ?: "")
        userTasksRef?.child(id)?.setValue(taskWithUser)
    }


    fun updateTask(task: Task) {
        task.id?.let { id ->
            userTasksRef?.child(id)?.setValue(task)
        }
    }

    fun deleteTask(task: Task) {
        task.id?.let { id ->
            userTasksRef?.child(id)?.removeValue()
        }
    }
}
