
package com.example.focusflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.focusflow.model.FocusTask
import com.example.focusflow.viewmodel.TaskViewModel
import com.example.focusflow.ui.components.TaskItem
import com.example.focusflow.ui.components.TaskStatCard
import com.example.focusflow.ui.dialogs.TaskDetailsDialog
import com.example.focusflow.ui.dialogs.TaskFormDialog
import com.example.focusflow.ui.theme.FocusFlowTheme

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PrimaryPurple = Color(0xFF4F46E5)
private val BackgroundColor = Color(0xFFF8F9FF)
private val DarkText = Color(0xFF1F2937)

// HOME SCREEN - FIRESTORE CONNECTED
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    taskViewModel: TaskViewModel = viewModel()
) {

    LaunchedEffect(taskViewModel) {
        taskViewModel.startListening()
    }

    HomeDashboardContent(
        tasks = taskViewModel.tasks,
        isLoading = taskViewModel.isLoading,
        errorMessage = taskViewModel.errorMessage,

        onClearError = {
            taskViewModel.clearError()
        },

        onAddTask = { title, category ->
            taskViewModel.addTask(title, category)
        },

        onUpdateTask = { updatedTask ->
            taskViewModel.updateTask(updatedTask)
        },

        onDeleteTask = { taskId ->
            taskViewModel.deleteTask(taskId)
        },

        onLogout = {
            taskViewModel.stopListening()
            onLogout()
        }
    )
}

// HOME DASHBOARD UI
@Composable
private fun HomeDashboardContent(
    tasks: List<FocusTask>,
    isLoading: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onAddTask: (String, String) -> Unit,
    onUpdateTask: (FocusTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onLogout: () -> Unit
) {

    // Dialog states
    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var selectedTaskId by remember {
        mutableStateOf<String?>(null)
    }

    var editingTaskId by remember {
        mutableStateOf<String?>(null)
    }

    var deletingTaskId by remember {
        mutableStateOf<String?>(null)
    }

    // Task filter
    var selectedFilter by remember {
        mutableStateOf("All")
    }

    // Task statistics
    val totalTasks = tasks.size

    val completedTasks = tasks.count {
        it.isCompleted
    }

    val pendingTasks = totalTasks - completedTasks

    // Filter tasks
    val filteredTasks = tasks.filter { task ->
        when (selectedFilter) {
            "Pending" -> !task.isCompleted
            "Completed" -> task.isCompleted
            else -> true
        }
    }

    // Current date
    val today = remember {
        SimpleDateFormat(
            "EEEE, dd MMMM yyyy",
            Locale.getDefault()
        ).format(Date())
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundColor,

        floatingActionButton = {

            ExtendedFloatingActionButton(
                onClick = {
                    showAddDialog = true
                },

                containerColor = PrimaryPurple,
                contentColor = Color.White,

                text = {
                    Text("Add Task")
                },

                icon = {
                    Text(
                        text = "+",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }

    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 100.dp
            ),

            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // HEADER
            item {

                Column {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "Hello, Welcome!",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = onLogout
                        ) {
                            Text(
                                text = "Logout",
                                color = PrimaryPurple,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "FocusFlow",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = today,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }
            }

            // FIRESTORE ERROR MESSAGE
            if (errorMessage != null) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = errorMessage,
                                color = Color(0xFFB71C1C),
                                fontSize = 13.sp
                            )

                            TextButton(
                                onClick = onClearError
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            // PROGRESS CARD
            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryPurple
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {

                        Text(
                            text = "Task Progress",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "$completedTasks of $totalTasks tasks completed",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )

                        Spacer(Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = {
                                if (totalTasks == 0) {
                                    0f
                                } else {
                                    completedTasks.toFloat() /
                                            totalTasks
                                }
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),

                            color = Color.White,

                            trackColor = Color.White.copy(
                                alpha = 0.25f
                            )
                        )
                    }
                }
            }

            // TASK COUNTERS
            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    TaskStatCard(
                        title = "Total",
                        count = totalTasks,
                        color = PrimaryPurple,
                        modifier = Modifier.weight(1f)
                    )

                    TaskStatCard(
                        title = "Pending",
                        count = pendingTasks,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )

                    TaskStatCard(
                        title = "Done",
                        count = completedTasks,
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // MY TASKS
            item {

                Text(
                    text = "My Tasks",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }

            // TASK FILTERS
            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    listOf(
                        "All",
                        "Pending",
                        "Completed"
                    ).forEach { filter ->

                        FilterChip(
                            selected = selectedFilter == filter,

                            onClick = {
                                selectedFilter = filter
                            },

                            label = {
                                Text(filter)
                            },

                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor =
                                        PrimaryPurple,
                                    selectedLabelColor =
                                        Color.White
                                )
                        )
                    }
                }
            }

            // LOADING OR TASK LIST
            if (isLoading) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = PrimaryPurple
                        )
                    }
                }

            } else if (filteredTasks.isEmpty()) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Text(
                            text = if (selectedFilter == "All") {
                                "No tasks yet. Tap Add Task to begin."
                            } else {
                                "No $selectedFilter tasks found."
                            },

                            modifier = Modifier.padding(24.dp),
                            color = Color.Gray
                        )
                    }
                }

            } else {

                items(
                    items = filteredTasks,
                    key = { it.id }
                ) { task ->

                    TaskItem(
                        task = task,

                        onCheckedChange = { checked ->

                            onUpdateTask(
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

    // ADD TASK DIALOG
    if (showAddDialog) {

        TaskFormDialog(
            task = null,

            onDismiss = {
                showAddDialog = false
            },

            onSave = { title, category ->

                onAddTask(title, category)

                selectedFilter = "All"
                showAddDialog = false
            }
        )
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

                onUpdateTask(
                    selectedTask.copy(
                        isCompleted = !selectedTask.isCompleted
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

                onUpdateTask(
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
                Text("Delete Task?")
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

                        onDeleteTask(deletingTask.id)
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

// PREVIEW - DOES NOT CONNECT TO FIREBASE
@Preview(
    name = "FocusFlow Home Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenPreview() {

    val previewTasks = listOf(
        FocusTask(
            id = "preview-1",
            title = "Complete Kotlin assignment",
            category = "Study"
        ),
        FocusTask(
            id = "preview-2",
            title = "Prepare presentation",
            category = "Work"
        ),
        FocusTask(
            id = "preview-3",
            title = "Read for 30 minutes",
            category = "Personal",
            isCompleted = true
        )
    )

    FocusFlowTheme {

        HomeDashboardContent(
            tasks = previewTasks,
            isLoading = false,
            errorMessage = null,
            onClearError = {},
            onAddTask = { _, _ -> },
            onUpdateTask = {},
            onDeleteTask = {},
            onLogout = {}
        )
    }
}
