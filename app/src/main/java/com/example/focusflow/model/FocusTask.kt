package com.example.focusflow.model

// Data model for Firebase Firestore tasks
data class FocusTask(

    // Unique Firestore document ID
    var id: String = "",

    // Task name
    var title: String = "",

    // Work, Study or Personal
    var category: String = "Personal",

    // Task completion status
    var isCompleted: Boolean = false
) {
    constructor(id: Long, title: String, category: String, isCompleted: Boolean = false) :
        this(id = id.toString(), title = title, category = category, isCompleted = isCompleted)

    constructor(id: Int, title: String, category: String, isCompleted: Boolean = false) :
        this(id = id.toString(), title = title, category = category, isCompleted = isCompleted)
}
