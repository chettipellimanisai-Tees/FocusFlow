
package com.example.focusflow.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.focusflow.ui.theme.FocusFlowTheme
import com.google.firebase.auth.FirebaseAuth

private val LoginPurple = Color(0xFF4F46E5)
private val LoginBackground = Color(0xFFF8F9FF)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateSignUp: () -> Unit
) {

    // Prevent Firebase initialization in Preview
    val isPreview = LocalInspectionMode.current

    val auth = remember(isPreview) {
        if (isPreview) null
        else FirebaseAuth.getInstance()
    }

    // User input
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        containerColor = LoginBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Spacer(Modifier.height(25.dp))

            // APP NAME
            Text(
                text = "FocusFlow",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = LoginPurple
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Plan Smart. Stay Focused.",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(35.dp))

            // LOGIN CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "Welcome Back",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )

                    Text(
                        text = "Sign in to continue",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    // EMAIL FIELD
                    OutlinedTextField(
                        value = email,

                        onValueChange = {
                            email = it
                            errorMessage = null
                        },

                        label = {
                            Text("Email Address")
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    // PASSWORD FIELD
                    OutlinedTextField(
                        value = password,

                        onValueChange = {
                            password = it
                            errorMessage = null
                        },

                        label = {
                            Text("Password")
                        },

                        singleLine = true,

                        visualTransformation =
                            PasswordVisualTransformation(),

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    // ERROR MESSAGE
                    errorMessage?.let { message ->

                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }

                    // LOGIN BUTTON
                    Button(
                        onClick = {

                            val cleanEmail = email.trim()

                            when {

                                !Patterns.EMAIL_ADDRESS
                                    .matcher(cleanEmail)
                                    .matches() -> {

                                    errorMessage =
                                        "Enter a valid email address."
                                }

                                password.isBlank() -> {

                                    errorMessage =
                                        "Please enter your password."
                                }

                                else -> {

                                    val firebaseAuth = auth

                                    if (firebaseAuth != null) {

                                        isLoading = true
                                        errorMessage = null

                                        firebaseAuth
                                            .signInWithEmailAndPassword(
                                                cleanEmail,
                                                password
                                            )
                                            .addOnCompleteListener { result ->

                                                isLoading = false

                                                if (
                                                    result.isSuccessful &&
                                                    firebaseAuth.currentUser != null
                                                ) {

                                                    // Login successful
                                                    // No email verification
                                                    onLoginSuccess()

                                                } else {

                                                    errorMessage =
                                                        "Login failed. Check your email and password."
                                                }
                                            }
                                    }
                                }
                            }
                        },

                        enabled = !isLoading,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = LoginPurple
                        )
                    ) {

                        if (isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                        } else {

                            Text(
                                text = "Login",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    HorizontalDivider()

                    // SIGNUP OPTION
                    Text(
                        text = "Don't have an account?",
                        fontSize = 14.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    OutlinedButton(
                        onClick = onNavigateSignUp,

                        modifier = Modifier.fillMaxWidth(),

                        enabled = !isLoading
                    ) {

                        Text(
                            text = "Create New Account",
                            color = LoginPurple
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// LOGIN SCREEN PREVIEW
@Preview(
    name = "FocusFlow Login",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun LoginScreenPreview() {

    FocusFlowTheme {

        LoginScreen(
            onLoginSuccess = {},
            onNavigateSignUp = {}
        )
    }
}
