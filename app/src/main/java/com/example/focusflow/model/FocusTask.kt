
package com.example.focusflow.model

// Data model for a FocusFlow task
data class FocusTask(
    val id: Long,
    val title: String,
    val category: String,
    val isCompleted: Boolean = false
)
