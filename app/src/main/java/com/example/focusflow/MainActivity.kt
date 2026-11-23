
package com.example.focusflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.ui.theme.FocusFlowTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PrimaryPurple = Color(0xFF4F46E5)
private val BackgroundColor = Color(0xFFF8F9FF)
private val DarkText = Color(0xFF1F2937)

data class FocusTask(
    val id: Long,
    val title: String,
    val category: String,
    val isCompleted: Boolean = false
)

// MAIN ACTIVITY
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            FocusFlowTheme {
                var showSplash by remember {
                    mutableStateOf(true)
                }

                if (showSplash) {
                    SplashScreen {
                        showSplash = false
                    }
                } else {
                    HomeScreen()
                }
            }
        }
    }
}

// SPLASH SCREEN
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000L)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        PrimaryPurple,
                        Color(0xFF7C3AED)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(
                        Color.White,
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "FocusFlow Logo",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(65.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "FocusFlow",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Plan Smart. Stay Focused.",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        Text(
            "Your productivity companion",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
        )
    }
}

// HOME DASHBOARD
@Composable
fun HomeScreen() {

    val tasks = remember {
        mutableStateListOf(
            FocusTask(1, "Complete Kotlin assignment", "Study"),
            FocusTask(2, "Prepare project presentation", "Work"),
            FocusTask(3, "Read for 30 minutes", "Personal"),
            FocusTask(4, "Review Android concepts", "Study")
        )
    }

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

    var selectedFilter by remember {
        mutableStateOf("All")
    }

    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.isCompleted }
    val pendingTasks = totalTasks - completedTasks

    val filteredTasks = tasks.filter {
        when (selectedFilter) {
            "Pending" -> !it.isCompleted
            "Completed" -> it.isCompleted
            else -> true
        }
    }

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
                        "+",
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
                    Text(
                        "Hello, Welcome!",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "FocusFlow",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        today,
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
                            "Today's Progress",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "$completedTasks of $totalTasks tasks completed",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )

                        Spacer(Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = {
                                if (totalTasks == 0) 0f
                                else completedTasks.toFloat() / totalTasks
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                    }
                }
            }

            // TASK COUNTERS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TaskStatCard(
                        "Total",
                        totalTasks,
                        PrimaryPurple,
                        Modifier.weight(1f)
                    )

                    TaskStatCard(
                        "Pending",
                        pendingTasks,
                        Color(0xFFF59E0B),
                        Modifier.weight(1f)
                    )

                    TaskStatCard(
                        "Done",
                        completedTasks,
                        Color(0xFF10B981),
                        Modifier.weight(1f)
                    )
                }
            }

            // TASK HEADING
            item {
                Text(
                    "My Tasks",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }

            // FILTERS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = Color.White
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
                            "No tasks to display.",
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
                                task.copy(isCompleted = checked)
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

    // ADD TASK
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

    // TASK DETAILS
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
                        isCompleted = !selectedTask.isCompleted
                    )
                )
                selectedTaskId = null
            }
        )
    }

    // EDIT TASK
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

    // DELETE CONFIRMATION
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
                        "Delete",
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

// TASK COUNTER CARD
@Composable
fun TaskStatCard(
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
                count.toString(),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(Modifier.height(4.dp))

            Text(
                title,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

// TASK LIST ITEM
@Composable
fun TaskItem(
    task: FocusTask,
    onCheckedChange: (Boolean) -> Unit,
    onTaskClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onTaskClick()
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = PrimaryPurple
                )
            )

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    task.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkText,
                    textDecoration =
                        if (task.isCompleted)
                            TextDecoration.LineThrough
                        else
                            TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    task.category,
                    fontSize = 13.sp,
                    color = PrimaryPurple
                )
            }

            if (task.isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = Color(0xFF10B981)
                )
            } else {
                Text(
                    "View",
                    color = PrimaryPurple,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ADD AND EDIT TASK FORM
@Composable
fun TaskFormDialog(
    task: FocusTask?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var taskTitle by remember(task?.id) {
        mutableStateOf(task?.title ?: "")
    }

    var selectedCategory by remember(task?.id) {
        mutableStateOf(task?.category ?: "Personal")
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (task == null) "Add New Task"
                else "Edit Task",
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column {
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

                Spacer(Modifier.height(16.dp))

                Text(
                    "Select Category",
                    fontWeight = FontWeight.Medium
                )

                listOf(
                    "Work",
                    "Study",
                    "Personal"
                ).forEach { category ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically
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

                        Text(category)
                    }
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    if (taskTitle.isNotBlank()) {
                        onSave(
                            taskTitle.trim(),
                            selectedCategory
                        )
                    }
                },
                enabled = taskTitle.isNotBlank()
            ) {
                Text(
                    if (task == null) "Add Task"
                    else "Save Changes",
                    color = PrimaryPurple
                )
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// TASK DETAILS DIALOG
@Composable
fun TaskDetailsDialog(
    task: FocusTask,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleComplete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                "Task Details",
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple
            )
        },

        text = {
            Column {
                Text(
                    task.title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "Category",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Text(
                    task.category,
                    fontSize = 16.sp,
                    color = PrimaryPurple
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "Status",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Text(
                    if (task.isCompleted)
                        "Completed"
                    else
                        "Pending",
                    fontSize = 16.sp,
                    color =
                        if (task.isCompleted)
                            Color(0xFF10B981)
                        else
                            Color(0xFFF59E0B)
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onToggleComplete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple
                    )
                ) {
                    Text(
                        if (task.isCompleted)
                            "Mark as Pending"
                        else
                            "Mark as Completed"
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Task")
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.Red
                    )
                ) {
                    Text("Delete Task")
                }
            }
        },

        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
