
package com.example.focusflow.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.focusflow.model.FocusTask
import com.example.focusflow.ui.theme.FocusFlowTheme

private val PrimaryPurple = Color(0xFF4F46E5)
private val SuccessGreen = Color(0xFF10B981)
private val DarkText = Color(0xFF1F2937)

// REUSABLE TASK ITEM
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

            // TASK CHECKBOX
            Checkbox(
                checked = task.isCompleted,

                onCheckedChange = { checked ->
                    onCheckedChange(checked)
                },

                colors = CheckboxDefaults.colors(
                    checkedColor = PrimaryPurple
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // TASK INFORMATION
            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = task.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkText,

                    textDecoration = if (task.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },

                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = task.category,
                    fontSize = 13.sp,
                    color = PrimaryPurple
                )
            }

            // TASK STATUS
            if (task.isCompleted) {

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = SuccessGreen,
                    modifier = Modifier.size(24.dp)
                )

            } else {

                Text(
                    text = "View",
                    color = PrimaryPurple,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// PREVIEW - PENDING TASK
@Preview(
    name = "Pending Task",
    showBackground = true
)
@Composable
fun PendingTaskItemPreview() {

    FocusFlowTheme {
        TaskItem(
            task = FocusTask(
                id = 1,
                title = "Complete Kotlin assignment",
                category = "Study",
                isCompleted = false
            ),
            onCheckedChange = {},
            onTaskClick = {}
        )
    }
}

// PREVIEW - COMPLETED TASK
@Preview(
    name = "Completed Task",
    showBackground = true
)
@Composable
fun CompletedTaskItemPreview() {

    FocusFlowTheme {
        TaskItem(
            task = FocusTask(
                id = 2,
                title = "Prepare project presentation",
                category = "Work",
                isCompleted = true
            ),
            onCheckedChange = {},
            onTaskClick = {}
        )
    }
}
