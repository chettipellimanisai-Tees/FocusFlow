
package com.example.focusflow.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.focusflow.data.TaskRepository
import com.example.focusflow.model.FocusTask
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

class TaskViewModel : ViewModel() {

    private val repository = TaskRepository()

    val tasks = mutableStateListOf<FocusTask>()

    var isLoading by mutableStateOf(true)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var taskListener: ListenerRegistration? = null
    private var listeningUserId: String? = null

    init {
        startListening()
    }

    // LOAD TASKS FOR CURRENT USER
    fun startListening() {

        val currentUid = FirebaseAuth.getInstance()
            .currentUser?.uid

        if (
            currentUid == listeningUserId &&
            taskListener != null
        ) {
            return
        }

        taskListener?.remove()
        taskListener = null

        listeningUserId = currentUid
        tasks.clear()
        errorMessage = null

        if (currentUid == null) {
            isLoading = false
            return
        }

        isLoading = true

        taskListener = repository.observeTasks(
            onUpdate = { updatedTasks ->

                tasks.clear()
                tasks.addAll(updatedTasks)

                isLoading = false
            },

            onError = { message ->
                errorMessage = message
                isLoading = false
            }
        )
    }

    // CREATE TASK
    fun addTask(
        title: String,
        category: String
    ) {
        errorMessage = null

        repository.addTask(
            title = title,
            category = category,
            onError = { message ->
                errorMessage = message
            }
        )
    }

    // EDIT OR COMPLETE TASK
    fun updateTask(task: FocusTask) {
        errorMessage = null

        repository.updateTask(
            task = task,
            onError = { message ->
                errorMessage = message
            }
        )
    }

    // DELETE TASK
    fun deleteTask(taskId: String) {
        errorMessage = null

        repository.deleteTask(
            taskId = taskId,
            onError = { message ->
                errorMessage = message
            }
        )
    }

    fun clearError() {
        errorMessage = null
    }

    // CLEAN UP ON LOGOUT
    fun stopListening() {
        taskListener?.remove()
        taskListener = null
        listeningUserId = null

        tasks.clear()
        errorMessage = null
        isLoading = false
    }

    override fun onCleared() {
        taskListener?.remove()
        super.onCleared()
    }
}
