
package com.example.focusflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.ui.theme.FocusFlowTheme
import kotlinx.coroutines.delay

private val SplashPurple = Color(0xFF4F46E5)
private val SplashViolet = Color(0xFF7C3AED)

// SPLASH SCREEN
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {

    // Automatically navigate after 2 seconds
    LaunchedEffect(Unit) {
        delay(2000L)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SplashPurple,
                        SplashViolet
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // APP LOGO
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "FocusFlow Logo",
                    tint = SplashPurple,
                    modifier = Modifier.size(65.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // APP NAME
            Text(
                text = "FocusFlow",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            // APP TAGLINE
            Text(
                text = "Plan Smart. Stay Focused.",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        // BOTTOM TEXT
        Text(
            text = "Your productivity companion",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
        )
    }
}

// ANDROID STUDIO PREVIEW
@Preview(
    name = "FocusFlow Splash Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SplashScreenPreview() {

    FocusFlowTheme {
        SplashScreen(
            onSplashFinished = {}
        )
    }
}
