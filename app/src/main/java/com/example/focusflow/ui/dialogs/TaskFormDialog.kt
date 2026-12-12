
package com.example.focusflow.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.focusflow.model.FocusTask
import com.example.focusflow.ui.theme.FocusFlowTheme

private val PrimaryPurple = Color(0xFF4F46E5)

// ADD AND EDIT TASK DIALOG
@Composable
fun TaskFormDialog(
    task: FocusTask?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {

    // Existing task values are loaded when editing
    var taskTitle by remember(task?.id) {
        mutableStateOf(task?.title ?: "")
    }

    var selectedCategory by remember(task?.id) {
        mutableStateOf(task?.category ?: "Personal")
    }

    val isEditing = task != null

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = if (isEditing) {
                    "Edit Task"
                } else {
                    "Add New Task"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = PrimaryPurple
            )
        },

        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                )
            ) {

                // TASK TITLE
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = {
                        taskTitle = it
                    },
                    label = {
                        Text("Task Title")
                    },
                    placeholder = {
                        Text("Enter your task")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                // CATEGORY LABEL
                Text(
                    text = "Select Category",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                // CATEGORY OPTIONS
                listOf(
                    "Work",
                    "Study",
                    "Personal"
                ).forEach { category ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        RadioButton(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PrimaryPurple
                            )
                        )

                        Text(
                            text = category,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        },

        // SAVE BUTTON
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanTitle = taskTitle.trim()

                    if (cleanTitle.isNotEmpty()) {
                        onSave(
                            cleanTitle,
                            selectedCategory
                        )
                    }
                },
                enabled = taskTitle.isNotBlank()
            ) {
                Text(
                    text = if (isEditing) {
                        "Save Changes"
                    } else {
                        "Add Task"
                    },
                    color = PrimaryPurple,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },

        // CANCEL BUTTON
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

// ADD TASK PREVIEW
@Preview(
    name = "Add Task Dialog",
    showBackground = true
)
@Composable
fun AddTaskDialogPreview() {

    FocusFlowTheme {
        TaskFormDialog(
            task = null,
            onDismiss = {},
            onSave = { _, _ -> }
        )
    }
}

// EDIT TASK PREVIEW
@Preview(
    name = "Edit Task Dialog",
    showBackground = true
)
@Composable
fun EditTaskDialogPreview() {

    FocusFlowTheme {
        TaskFormDialog(
            task = FocusTask(
                id = 1,
                title = "Complete Kotlin assignment",
                category = "Study",
                isCompleted = false
            ),
            onDismiss = {},
            onSave = { _, _ -> }
        )
    }
}
