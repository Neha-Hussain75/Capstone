package com.example.sociallearningapp.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx. compose. foundation. shape. RoundedCornerShape
import androidx. compose. ui. graphics. Color
import androidx. compose. foundation. BorderStroke
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx. compose. ui. text. font. FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sociallearningapp.R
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

        Button(
            onClick = { navController.navigate("quiz_history") },
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
            modifier = Modifier.wrapContentWidth()
        ) {
            Text("Quiz History", color = colors.onPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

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
                        viewModel.logout() // call logout logic in your ViewModel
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
    }
}

// Card style row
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

