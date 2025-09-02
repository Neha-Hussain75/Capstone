package com.example.sociallearningapp.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx. compose. foundation. BorderStroke
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sociallearningapp.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val quizCount by viewModel.quizHistoryCount.collectAsState()
    val taskCount by viewModel.taskCount.collectAsState()
    val bestScore by viewModel.bestScore.collectAsState()
    val username by viewModel.username.collectAsState()
    val email by viewModel.email.collectAsState()

    val colors = MaterialTheme.colorScheme
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(colors.surface.copy(alpha = 0.2f))
                .border(2.dp, colors.onBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "User",
                tint = colors.onSurface,
                modifier = Modifier.size(65.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(username, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.onBackground)
        Spacer(modifier = Modifier.height(4.dp))
        Text(email, fontSize = 16.sp, color = colors.onBackground.copy(alpha = 0.8f))

        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = { showEditDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
            modifier = Modifier.wrapContentWidth()
        ) {
            Text("Edit Profile", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Profile cards
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileItemCard("Quizzes Completed", quizCount.toString(), colors)
                Divider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 1.dp)
                ProfileItemCard("Best Quiz Result", bestScore, colors)
                Divider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 1.dp)
                ProfileItemCard("Task Count", taskCount.toString(), colors)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quiz history button
        Button(
            onClick = { navController.navigate("quiz_history") },
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
            modifier = Modifier.wrapContentWidth()
        ) {
            Text("Quiz History", color = colors.onPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))



        // Logout button
        Button(
            onClick = { showLogoutDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.wrapContentWidth()
        ) {
            Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
        }

        // Logout confirmation dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Confirm Logout") },
                text = { Text("Are you sure you want to logout?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.logout()
                        showLogoutDialog = false
                        onLogout()
                    }) {
                        Text("Logout", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Edit profile dialog
        if (showEditDialog) {
            var newName by remember { mutableStateOf(username) }
            var newEmail by remember { mutableStateOf(email) }

            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Edit Profile") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Username") },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newEmail,
                            onValueChange = { newEmail = it },
                            label = { Text("Email") },
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.updateUserProfile(newName, newEmail)
                        showEditDialog = false
                    }) {
                        Text("Save", color = colors.primary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileItemCard(title: String, value: String, colors: ColorScheme) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 16.sp, color = colors.onSurface.copy(alpha = 0.9f))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
    }
}
