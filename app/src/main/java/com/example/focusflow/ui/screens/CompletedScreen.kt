
package com.example.focusflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.focusflow.ui.components.TaskItem
import com.example.focusflow.ui.dialogs.TaskDetailsDialog
import com.example.focusflow.ui.dialogs.TaskFormDialog
import com.example.focusflow.ui.theme.FocusFlowTheme

private val PrimaryPurple = Color(0xFF4F46E5)
private val BackgroundColor = Color(0xFFF8F9FF)
private val SuccessGreen = Color(0xFF10B981)
private val DarkText = Color(0xFF1F2937)

// COMPLETED TASKS SCREEN
@Composable
fun CompletedScreen(
    tasks: List<FocusTask>,
    onTaskUpdate: (FocusTask) -> Unit,
    onTaskDelete: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {

    // Dialog states
    var selectedTaskId by remember {
        mutableStateOf<String?>(null)
    }

    var editingTaskId by remember {
        mutableStateOf<String?>(null)
    }

    var deletingTaskId by remember {
        mutableStateOf<String?>(null)
    }

    // Only completed tasks
    val completedTasks = tasks.filter {
        it.isCompleted
    }

    // Task statistics
    val totalTasks = tasks.size
    val completedCount = completedTasks.size
    val pendingCount = totalTasks - completedCount

    val progress = if (totalTasks == 0) {
        0f
    } else {
        completedCount.toFloat() / totalTasks
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundColor
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 40.dp
            ),

            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // HEADER
            item {
                Column {

                    if (onBack != null) {
                        TextButton(
                            onClick = onBack
                        ) {
                            Text("← Back to Home")
                        }
                    }

                    Text(
                        text = "Completed Tasks",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Track your achievements and progress",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // COMPLETION SUMMARY
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SuccessGreen
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CheckCircle,
                                contentDescription =
                                    "Completed Tasks",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )

                            Spacer(Modifier.width(14.dp))

                            Column {

                                Text(
                                    text = "Great Progress!",
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Text(
                                    text = "$completedCount tasks completed",
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Text(
                            text = "Overall Completion",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )

                        Spacer(Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(
                                alpha = 0.3f
                            )
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "${(progress * 100).toInt()}% completed",
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // STATISTICS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    CompletedStatCard(
                        title = "Total",
                        count = totalTasks,
                        color = PrimaryPurple,
                        modifier = Modifier.weight(1f)
                    )

                    CompletedStatCard(
                        title = "Completed",
                        count = completedCount,
                        color = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )

                    CompletedStatCard(
                        title = "Pending",
                        count = pendingCount,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // TASK LIST HEADING
            item {
                Text(
                    text = "Your Completed Tasks",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }

            // COMPLETED TASK LIST
            if (completedTasks.isEmpty()) {

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(55.dp)
                            )

                            Spacer(Modifier.height(14.dp))

                            Text(
                                text = "No Completed Tasks Yet",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Complete a task to see it here.",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

            } else {

                items(
                    items = completedTasks,
                    key = { it.id }
                ) { task ->

                    TaskItem(
                        task = task,

                        onCheckedChange = { checked ->
                            onTaskUpdate(
                                task.copy(
                                    isCompleted = checked
                                )
                            )
                        },

                        onTaskClick = {
                            selectedTaskId = task.id
                        }
                    )
                }
            }
        }
    }

    // TASK DETAILS DIALOG
    val selectedTask = tasks.firstOrNull {
        it.id == selectedTaskId
    }

    if (selectedTask != null) {

        TaskDetailsDialog(
            task = selectedTask,

            onDismiss = {
                selectedTaskId = null
            },

            onEdit = {
                editingTaskId = selectedTask.id
                selectedTaskId = null
            },

            onDelete = {
                deletingTaskId = selectedTask.id
                selectedTaskId = null
            },

            onToggleComplete = {
                onTaskUpdate(
                    selectedTask.copy(
                        isCompleted =
                            !selectedTask.isCompleted
                    )
                )

                selectedTaskId = null
            }
        )
    }

    // EDIT TASK DIALOG
    val editingTask = tasks.firstOrNull {
        it.id == editingTaskId
    }

    if (editingTask != null) {

        TaskFormDialog(
            task = editingTask,

            onDismiss = {
                editingTaskId = null
            },

            onSave = { title, category ->

                onTaskUpdate(
                    editingTask.copy(
                        title = title,
                        category = category
                    )
                )

                editingTaskId = null
            }
        )
    }

    // DELETE CONFIRMATION DIALOG
    val deletingTask = tasks.firstOrNull {
        it.id == deletingTaskId
    }

    if (deletingTask != null) {

        AlertDialog(
            onDismissRequest = {
                deletingTaskId = null
            },

            title = {
                Text("Delete Completed Task?")
            },

            text = {
                Text(
                    "Are you sure you want to delete " +
                            "\"${deletingTask.title}\"? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onTaskDelete(deletingTask.id)
                        deletingTaskId = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = Color.Red
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        deletingTaskId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// STATISTICS CARD
@Composable
private fun CompletedStatCard(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = count.toString(),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

// ANDROID STUDIO PREVIEW
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun CompletedScreenPreview() {

    // Temporary data for Preview only
    val previewTasks = remember {
        mutableStateListOf(
            FocusTask(
                1,
                "Complete Kotlin assignment",
                "Study",
                true
            ),

            FocusTask(
                2,
                "Prepare project presentation",
                "Work",
                false
            ),

            FocusTask(
                3,
                "Read for 30 minutes",
                "Personal",
                true
            ),

            FocusTask(
                4,
                "Review Android concepts",
                "Study",
                true
            )
        )
    }

    FocusFlowTheme {

        CompletedScreen(
            tasks = previewTasks,

            onTaskUpdate = { updatedTask ->

                val index = previewTasks.indexOfFirst {
                    it.id == updatedTask.id
                }

                if (index != -1) {
                    previewTasks[index] = updatedTask
                }
            },

            onTaskDelete = { taskId ->
                previewTasks.removeAll {
                    it.id == taskId
                }
            }
        )
    }
}
