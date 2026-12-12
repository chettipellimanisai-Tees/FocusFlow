
package com.example.focusflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.saveable.rememberSaveable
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

private val Purple = Color(0xFF4F46E5)
private val ScreenBackground = Color(0xFFF8F9FF)
private val DarkText = Color(0xFF1F2937)

private val taskCategories = listOf(
    "Work",
    "Study",
    "Personal"
)

// CATEGORIES SCREEN
@Composable
fun CategoriesScreen(
    tasks: List<FocusTask>,
    onTaskUpdate: (FocusTask) -> Unit,
    onTaskDelete: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {

    var selectedCategory by rememberSaveable {
        mutableStateOf("All")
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

    val filteredTasks = tasks.filter { task ->
        selectedCategory == "All" ||
                task.category == selectedCategory
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ScreenBackground
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 30.dp
            ),

            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        text = "Categories",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Purple
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Organise your tasks by category",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }

            // CATEGORY CARDS
            item {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    taskCategories.forEach { category ->

                        val categoryTasks = tasks.filter {
                            it.category == category
                        }

                        val completedCount =
                            categoryTasks.count {
                                it.isCompleted
                            }

                        CategoryCard(
                            category = category,
                            total = categoryTasks.size,
                            completed = completedCount,
                            selected =
                                selectedCategory == category,

                            onClick = {
                                selectedCategory = category
                            }
                        )
                    }
                }
            }

            // TASK SECTION HEADER
            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Category Tasks",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    TextButton(
                        onClick = {
                            selectedCategory = "All"
                        }
                    ) {
                        Text(
                            text = "View All",
                            color = Purple
                        )
                    }
                }
            }

            // SELECTED CATEGORY
            item {

                Text(
                    text = if (selectedCategory == "All") {
                        "All Tasks (${filteredTasks.size})"
                    } else {
                        "$selectedCategory Tasks (${filteredTasks.size})"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Purple
                )
            }

            // CATEGORY TASK LIST
            if (filteredTasks.isEmpty()) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "No tasks found",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Tasks in this category will appear here.",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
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

                onTaskUpdate(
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
                            "\"${deletingTask.title}\"?"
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

// REUSABLE CATEGORY CARD
@Composable
fun CategoryCard(
    category: String,
    total: Int,
    completed: Int,
    selected: Boolean,
    onClick: () -> Unit
) {

    val categoryColor = when (category) {
        "Work" -> Color(0xFF2563EB)
        "Study" -> Color(0xFF7C3AED)
        "Personal" -> Color(0xFF10B981)
        else -> Purple
    }

    val categoryIcon = when (category) {
        "Work" -> "💼"
        "Study" -> "📚"
        "Personal" -> "🏡"
        else -> "📋"
    }

    val progress = if (total == 0) {
        0f
    } else {
        completed.toFloat() / total
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                categoryColor.copy(alpha = 0.10f)
            } else {
                Color.White
            }
        ),

        border = if (selected) {
            androidx.compose.foundation.BorderStroke(
                1.5.dp,
                categoryColor
            )
        } else {
            null
        }
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            categoryColor.copy(alpha = 0.12f),
                            RoundedCornerShape(12.dp)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = categoryIcon,
                        fontSize = 24.sp
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = category,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "$total tasks",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "$completed/$total",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = categoryColor
                )
            }

            Spacer(Modifier.height(15.dp))

            LinearProgressIndicator(
                progress = { progress },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),

                color = categoryColor,

                trackColor = categoryColor.copy(
                    alpha = 0.12f
                )
            )

            Spacer(Modifier.height(7.dp))

            Text(
                text = "$completed completed",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

// PREVIEW WITH TEMPORARY SAMPLE DATA
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun CategoriesScreenPreview() {

    val previewTasks: SnapshotStateList<FocusTask> =
        remember {
            mutableStateListOf(
                FocusTask(
                    1,
                    "Complete Kotlin assignment",
                    "Study"
                ),
                FocusTask(
                    2,
                    "Prepare presentation",
                    "Work"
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
                    "Study"
                )
            )
        }

    FocusFlowTheme {

        CategoriesScreen(
            tasks = previewTasks,

            onTaskUpdate = { updated ->

                val index = previewTasks.indexOfFirst {
                    it.id == updated.id
                }

                if (index != -1) {
                    previewTasks[index] = updated
                }
            },

            onTaskDelete = { id ->
                previewTasks.removeAll {
                    it.id == id
                }
            }
        )
    }
}
