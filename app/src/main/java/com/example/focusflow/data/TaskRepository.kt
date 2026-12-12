
package com.example.focusflow.data

import com.example.focusflow.model.FocusTask
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class TaskRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Each user has their own tasks collection
    private fun tasksCollection(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null

        return firestore
            .collection("users")
            .document(uid)
            .collection("tasks")
    }

    // GET TASKS - REAL-TIME FIRESTORE UPDATES
    fun observeTasks(
        onUpdate: (List<FocusTask>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {

        val collection = tasksCollection()

        if (collection == null) {
            onError("Please log in to access your tasks.")
            return null
        }

        return collection.addSnapshotListener { snapshot, error ->

            if (error != null) {
                onError(
                    error.localizedMessage
                        ?: "Unable to load tasks."
                )
                return@addSnapshotListener
            }

            val taskList = snapshot?.documents?.mapNotNull { document ->

                val title = document.getString("title")
                    ?: return@mapNotNull null

                FocusTask(
                    id = document.id,
                    title = title,
                    category = document.getString("category")
                        ?: "Personal",
                    isCompleted = document.getBoolean("isCompleted")
                        ?: false
                )
            } ?: emptyList()

            onUpdate(taskList)
        }
    }

    // ADD TASK
    fun addTask(
        title: String,
        category: String,
        onError: (String) -> Unit
    ) {
        val collection = tasksCollection()

        if (collection == null) {
            onError("Please log in first.")
            return
        }

        val newDocument = collection.document()

        val taskData = hashMapOf(
            "title" to title.trim(),
            "category" to category,
            "isCompleted" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )

        newDocument.set(taskData)
            .addOnFailureListener { error ->
                onError(
                    error.localizedMessage
                        ?: "Unable to add task."
                )
            }
    }

    // UPDATE TASK
    fun updateTask(
        task: FocusTask,
        onError: (String) -> Unit
    ) {
        val collection = tasksCollection()

        if (collection == null || task.id.isBlank()) {
            onError("Unable to identify this task.")
            return
        }

        collection.document(task.id)
            .update(
                "title", task.title,
                "category", task.category,
                "isCompleted", task.isCompleted
            )
            .addOnFailureListener { error ->
                onError(
                    error.localizedMessage
                        ?: "Unable to update task."
                )
            }
    }

    // DELETE TASK
    fun deleteTask(
        taskId: String,
        onError: (String) -> Unit
    ) {
        val collection = tasksCollection()

        if (collection == null || taskId.isBlank()) {
            onError("Unable to identify this task.")
            return
        }

        collection.document(taskId)
            .delete()
            .addOnFailureListener { error ->
                onError(
                    error.localizedMessage
                        ?: "Unable to delete task."
                )
            }
    }
}
