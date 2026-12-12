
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

import com.example.focusflow.model.FocusTask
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

// HOME DASHBOARD
@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {

    // Temporary task data
    // Firestore integration will be added later
    val tasks = remember {
        mutableStateListOf(
            FocusTask(
                1L,
                "Complete Kotlin assignment",
                "Study"
            ),
            FocusTask(
                2L,
                "Prepare project presentation",
                "Work"
            ),
            FocusTask(
                3L,
                "Read for 30 minutes",
                "Personal"
            ),
            FocusTask(
                4L,
                "Review Android concepts",
                "Study"
            )
        )
    }

    // Dialog states
    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var selectedTaskId by remember {
        mutableStateOf<Long?>(null)
    }

    var editingTaskId by remember {
        mutableStateOf<Long?>(null)
    }

    var deletingTaskId by remember {
        mutableStateOf<Long?>(null)
    }

    // Filter state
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

    // Update an existing task
    fun updateTask(updatedTask: FocusTask) {

        val index = tasks.indexOfFirst {
            it.id == updatedTask.id
        }

        if (index != -1) {
            tasks[index] = updatedTask
        }
    }

    // MAIN UI
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundColor,

        // Add Task button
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

            // HEADER WITH LOGOUT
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

                        // Logout button
                        TextButton(
                            onClick = onLogout
                        ) {
                            Text(
                                text = "Logout",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryPurple
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "FocusFlow",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = today,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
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
                            text = "Today's Progress",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = "$completedTasks of $totalTasks tasks completed",
                            fontSize = 14.sp,
                            color = Color.White.copy(
                                alpha = 0.85f
                            )
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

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

            // TASK SECTION TITLE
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

            // TASK LIST
            if (filteredTasks.isEmpty()) {

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Text(
                            text = "No tasks to display.",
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

                            updateTask(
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

                val nextId =
                    (tasks.maxOfOrNull { it.id } ?: 0L) + 1L

                tasks.add(
                    FocusTask(
                        id = nextId,
                        title = title,
                        category = category
                    )
                )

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

                updateTask(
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

                updateTask(
                    editingTask.copy(
                        title = title,
                        category = category
                    )
                )

                editingTaskId = null
            }
        )
    }

    // DELETE TASK DIALOG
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

                        tasks.removeAll {
                            it.id == deletingTask.id
                        }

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

// HOME SCREEN PREVIEW
@Preview(
    name = "FocusFlow Home Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenPreview() {

    FocusFlowTheme {
        HomeScreen(
            onLogout = {}
        )
    }
}
