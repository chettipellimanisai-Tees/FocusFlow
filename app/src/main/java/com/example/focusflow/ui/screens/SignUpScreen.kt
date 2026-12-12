
package com.example.focusflow.ui.screens

import android.util.Patterns
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.ui.theme.FocusFlowTheme
import com.google.firebase.auth.FirebaseAuth

private val SignUpPurple = Color(0xFF4F46E5)

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onNavigateLogin: () -> Unit,
) {
    val context = LocalContext.current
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

    var confirmPassword by rememberSaveable {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(value = false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        containerColor = Color(0xFFF8F9FF),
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

            Text(
                text = "FocusFlow",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = SignUpPurple
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Create your productivity account",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(28.dp))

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
                        text = "Create Account",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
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

                    Text(
                        text = "Use at least 8 characters.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    // CONFIRM PASSWORD
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMessage = null
                        },
                        label = {
                            Text("Confirm Password")
                        },
                        singleLine = true,
                        visualTransformation =
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }

                    // CREATE ACCOUNT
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

                                password.length < 8 -> {
                                    errorMessage =
                                        "Password must have at least 8 characters."
                                }

                                password != confirmPassword -> {
                                    errorMessage =
                                        "Passwords do not match."
                                }

                                else -> {
                                    auth?.let { firebaseAuth ->
                                        isLoading = true
                                        errorMessage = null

                                        firebaseAuth
                                            .createUserWithEmailAndPassword(
                                                cleanEmail,
                                                password
                                            )
                                            .addOnCompleteListener { result ->

                                                if (!result.isSuccessful) {
                                                    isLoading = false
                                                    errorMessage =
                                                        "Account creation failed. Check the email and password, or try another email."
                                                } else {

                                                    val user =
                                                        firebaseAuth.currentUser

                                                    if (user == null) {
                                                        isLoading = false
                                                        errorMessage =
                                                            "Account created, but the user session could not be loaded."
                                                    } else {
                                                        user.sendEmailVerification()
                                                            .addOnCompleteListener { emailResult ->

                                                                isLoading = false

                                                                // Require verified login
                                                                firebaseAuth.signOut()

                                                                val message =
                                                                    if (emailResult.isSuccessful) {
                                                                        "Account created! Check your email to verify your account."
                                                                    } else {
                                                                        "Account created, but verification email could not be sent. Sign in to resend it."
                                                                    }

                                                                Toast.makeText(
                                                                    context,
                                                                    message,
                                                                    Toast.LENGTH_LONG
                                                                ).show()

                                                                onSignUpSuccess()
                                                            }
                                                    }
                                                }
                                            }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SignUpPurple
                        )
                    ) {

                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text("Sign Up")
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = "Already have an account?",
                        fontSize = 14.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )

                    TextButton(
                        onClick = onNavigateLogin,
                        enabled = !isLoading,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    ) {
                        Text("Login")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpScreenPreview() {
    FocusFlowTheme {
        SignUpScreen(
            onSignUpSuccess = {},
        ) {
            // onNavigateLogin
        }
    }
}
