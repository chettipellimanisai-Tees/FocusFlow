
package com.example.focusflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.focusflow.ui.theme.FocusFlowTheme

private val PrimaryPurple = Color(0xFF4F46E5)
private val PendingOrange = Color(0xFFF59E0B)
private val SuccessGreen = Color(0xFF10B981)

// REUSABLE TASK STATISTICS CARD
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
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // TASK COUNT
            Text(
                text = count.toString(),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            // TASK LABEL
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
        }
    }
}

// PREVIEW - ALL TASK COUNTERS
@Preview(
    name = "FocusFlow Task Statistics",
    showBackground = true
)
@Composable
fun TaskStatCardPreview() {

    FocusFlowTheme {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            TaskStatCard(
                title = "Total",
                count = 4,
                color = PrimaryPurple,
                modifier = Modifier.weight(1f)
            )

            TaskStatCard(
                title = "Pending",
                count = 3,
                color = PendingOrange,
                modifier = Modifier.weight(1f)
            )

            TaskStatCard(
                title = "Done",
                count = 1,
                color = SuccessGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
