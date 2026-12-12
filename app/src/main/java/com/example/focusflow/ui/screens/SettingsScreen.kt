
package com.example.focusflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusflow.ui.theme.FocusFlowTheme

private val SettingsPurple = Color(0xFF4F46E5)

@Composable
fun SettingsScreen() {

    var darkPreview by rememberSaveable {
        mutableStateOf(false)
    }

    var showTips by rememberSaveable {
        mutableStateOf(true)
    }

    var showAboutDialog by remember {
        mutableStateOf(false)
    }

    var showHelpDialog by remember {
        mutableStateOf(false)
    }

    // Local appearance preview for this screen
    val screenBackground = if (darkPreview) {
        Color(0xFF171724)
    } else {
        Color(0xFFF8F9FF)
    }

    val cardBackground = if (darkPreview) {
        Color(0xFF28283A)
    } else {
        Color.White
    }

    val textColor = if (darkPreview) {
        Color.White
    } else {
        Color(0xFF1F2937)
    }

    val subtitleColor = if (darkPreview) {
        Color(0xFFB9B9C8)
    } else {
        Color.Gray
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = screenBackground
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // HEADER
            Text(
                text = "Settings",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Text(
                text = "Customise your FocusFlow experience",
                fontSize = 14.sp,
                color = subtitleColor
            )

            // APPEARANCE SECTION
            Text(
                text = "Appearance",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SettingsPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Dark Appearance",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = textColor
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Preview on Settings screen",
                            fontSize = 12.sp,
                            color = subtitleColor
                        )
                    }

                    Switch(
                        checked = darkPreview,
                        onCheckedChange = {
                            darkPreview = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = SettingsPurple
                        )
                    )
                }
            }

            // PRODUCTIVITY SECTION
            Text(
                text = "Productivity",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SettingsPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Productivity Tips",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )

                            Text(
                                text = "Show useful task management tips",
                                fontSize = 12.sp,
                                color = subtitleColor
                            )
                        }

                        Switch(
                            checked = showTips,
                            onCheckedChange = {
                                showTips = it
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = SettingsPurple
                            )
                        )
                    }

                    if (showTips) {
                        Spacer(Modifier.height(12.dp))

                        HorizontalDivider()

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Tip: Complete your most important task first!",
                            fontSize = 14.sp,
                            color = textColor
                        )
                    }
                }
            }

            // REMINDERS SECTION
            Text(
                text = "Reminders",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SettingsPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Task Notifications",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = "Coming soon — task reminders and notifications.",
                        fontSize = 13.sp,
                        color = subtitleColor
                    )
                }
            }

            // ABOUT SECTION
            Text(
                text = "About",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SettingsPurple
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = cardBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showAboutDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("About FocusFlow")
                    }

                    OutlinedButton(
                        onClick = {
                            showHelpDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Help & How to Use")
                    }
                }
            }

            // APP INFORMATION
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SettingsPurple
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "FocusFlow",
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }

            Text(
                text = "Plan Smart. Stay Focused.",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp,
                color = subtitleColor,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    // ABOUT DIALOG
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = {
                showAboutDialog = false
            },
            title = {
                Text("About FocusFlow")
            },
            text = {
                Text(
                    "FocusFlow is a task management app " +
                            "built using Kotlin and Jetpack Compose.\n\n" +
                            "It helps users create, organise, edit, " +
                            "delete and complete daily tasks.\n\n" +
                            "Task data is currently stored temporarily."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAboutDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    // HELP DIALOG
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = {
                showHelpDialog = false
            },
            title = {
                Text("How to Use FocusFlow")
            },
            text = {
                Text(
                    "1. Open the Home Dashboard.\n\n" +
                            "2. Tap Add Task to create a task.\n\n" +
                            "3. Choose Work, Study or Personal.\n\n" +
                            "4. Tap a task to view or edit it.\n\n" +
                            "5. Tick a checkbox to complete a task.\n\n" +
                            "6. Use filters to view your tasks."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showHelpDialog = false
                    }
                ) {
                    Text("Got It")
                }
            }
        )
    }
}

// SETTINGS PREVIEW
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SettingsScreenPreview() {
    FocusFlowTheme {
        SettingsScreen()
    }
}
