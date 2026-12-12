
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
    val isPreview = LocalInspectionMode.current

    val auth = remember(isPreview) {
        if (isPreview) null else FirebaseAuth.getInstance()
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var needsVerification by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var infoMessage by remember {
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

                    // EMAIL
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

                    // PASSWORD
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

                    // INFORMATION MESSAGE
                    infoMessage?.let { message ->
                        Text(
                            text = message,
                            color = LoginPurple,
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
                                        infoMessage = null

                                        firebaseAuth
                                            .signInWithEmailAndPassword(
                                                cleanEmail,
                                                password
                                            )
                                            .addOnCompleteListener { result ->

                                                if (!result.isSuccessful) {
                                                    isLoading = false
                                                    errorMessage =
                                                        "Login failed. Check your email and password."
                                                } else {
                                                    val user =
                                                        firebaseAuth.currentUser

                                                    if (user == null) {
                                                        isLoading = false
                                                        errorMessage =
                                                            "Unable to load your account."
                                                    } else {
                                                        user.reload()
                                                            .addOnCompleteListener { refresh ->

                                                                isLoading = false

                                                                if (
                                                                    refresh.isSuccessful &&
                                                                    firebaseAuth.currentUser
                                                                        ?.isEmailVerified == true
                                                                ) {
                                                                    onLoginSuccess()
                                                                } else {
                                                                    needsVerification = true

                                                                    infoMessage =
                                                                        "Please verify your email before continuing."

                                                                    if (!refresh.isSuccessful) {
                                                                        errorMessage =
                                                                            "Could not check verification status. Try again."
                                                                    }
                                                                }
                                                            }
                                                    }
                                                }
                                            }
                                    }
                                }
                            }
                        },
                        enabled = !isLoading && !needsVerification,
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
                            Text("Login")
                        }
                    }

                    // EMAIL VERIFICATION ACTIONS
                    if (needsVerification) {

                        Text(
                            text = "Check your inbox for the verification link.",
                            fontSize = 13.sp
                        )

                        Button(
                            onClick = {
                                val firebaseAuth = auth
                                val user = firebaseAuth?.currentUser

                                if (user != null) {
                                    isLoading = true

                                    user.reload()
                                        .addOnCompleteListener { result ->
                                            isLoading = false

                                            if (
                                                result.isSuccessful &&
                                                firebaseAuth.currentUser
                                                    ?.isEmailVerified == true
                                            ) {
                                                onLoginSuccess()
                                            } else {
                                                errorMessage =
                                                    "Email not verified yet. Check your inbox."
                                            }
                                        }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("I've Verified My Email")
                        }

                        TextButton(
                            onClick = {
                                val user = auth?.currentUser

                                if (user != null) {
                                    isLoading = true

                                    user.sendEmailVerification()
                                        .addOnCompleteListener { result ->
                                            isLoading = false

                                            infoMessage =
                                                if (result.isSuccessful) {
                                                    "Verification email sent. Check your inbox."
                                                } else {
                                                    "Unable to resend email. Try again later."
                                                }
                                        }
                                }
                            },
                            enabled = !isLoading
                        ) {
                            Text("Resend Verification Email")
                        }

                        TextButton(
                            onClick = {
                                auth?.signOut()
                                needsVerification = false
                                password = ""
                                errorMessage = null
                                infoMessage = null
                            }
                        ) {
                            Text("Use Another Account")
                        }
                    }

                    // FORGOT PASSWORD
                    TextButton(
                        onClick = {
                            val cleanEmail = email.trim()

                            if (
                                !Patterns.EMAIL_ADDRESS
                                    .matcher(cleanEmail)
                                    .matches()
                            ) {
                                errorMessage =
                                    "Enter your email address first."
                            } else {
                                val firebaseAuth = auth

                                if (firebaseAuth != null) {
                                    isLoading = true
                                    errorMessage = null

                                    firebaseAuth
                                        .sendPasswordResetEmail(cleanEmail)
                                        .addOnCompleteListener { result ->
                                            isLoading = false

                                            infoMessage =
                                                if (result.isSuccessful) {
                                                    "If this email is registered, a password reset email will arrive."
                                                } else {
                                                    "Unable to request a password reset. Please try again."
                                                }
                                        }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.align(
                            Alignment.End
                        )
                    ) {
                        Text("Forgot Password?")
                    }

                    HorizontalDivider()

                    Text(
                        text = "Don't have an account?",
                        fontSize = 14.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    OutlinedButton(
                        onClick = {
                            auth?.signOut()
                            onNavigateSignUp()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Text("Create New Account")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    FocusFlowTheme {
        LoginScreen(
            onLoginSuccess = {},
            onNavigateSignUp = {}
        )
    }
}
