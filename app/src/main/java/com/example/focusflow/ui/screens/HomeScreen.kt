package com.example.focusflow.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen() {

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF8F9FF)
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Task Icon",
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.size(75.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Welcome to FocusFlow!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4F46E5)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Organize your tasks and stay productive",
                    fontSize = 15.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
