
package com.example.focusflow.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.focusflow.model.FocusTask
import com.example.focusflow.ui.theme.FocusFlowTheme

private val PrimaryPurple = Color(0xFF4F46E5)
private val SuccessGreen = Color(0xFF10B981)
private val WarningOrange = Color(0xFFF59E0B)
private val DarkText = Color(0xFF1F2937)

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

        shape = RoundedCornerShape(22.dp),

        title = {
            Text(
                text = "Task Details",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryPurple
            )
        },

        text = {

            Column {

                // TASK TITLE
                Text(
                    text = task.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(modifier = Modifier.height(18.dp))

                // CATEGORY
                Text(
                    text = "Category",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = task.category,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryPurple
                )

                Spacer(modifier = Modifier.height(18.dp))

                // TASK STATUS
                Text(
                    text = "Status",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment =
                        androidx.compose.ui.Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (task.isCompleted) {
                            SuccessGreen
                        } else {
                            WarningOrange
                        },
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = if (task.isCompleted) {
                            "Completed"
                        } else {
                            "Pending"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (task.isCompleted) {
                            SuccessGreen
                        } else {
                            WarningOrange
                        }
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // CHANGE STATUS
                Button(
                    onClick = onToggleComplete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple
                    )
                ) {
                    Text(
                        text = if (task.isCompleted) {
                            "Mark as Pending"
                        } else {
                            "Mark as Completed"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(9.dp))

                // EDIT TASK
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Task")
                }

                Spacer(modifier = Modifier.height(9.dp))

                // DELETE TASK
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
            TextButton(
                onClick = onDismiss
            ) {
                Text("Close")
            }
        }
    )
}

// ANDROID STUDIO PREVIEW
@Preview(
    name = "Task Details Dialog",
    showBackground = true
)
@Composable
fun TaskDetailsDialogPreview() {

    FocusFlowTheme {

        TaskDetailsDialog(
            task = FocusTask(
                id = 1,
                title = "Complete Kotlin assignment",
                category = "Study",
                isCompleted = false
            ),

            onDismiss = {},
            onEdit = {},
            onDelete = {},
            onToggleComplete = {}
        )
    }
}
