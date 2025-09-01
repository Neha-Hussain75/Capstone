package com.example.sociallearningapp.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.sociallearningapp.chat.ChatScreen
import com.example.sociallearningapp.profile.ProfileScreen
import com.example.sociallearningapp.quiz.QuizScreen
import com.example.sociallearningapp.tasks.TaskScreen
import com.google.firebase.auth.FirebaseAuth

data class BottomNavItem(val title: String, val route: String, val icon: ImageVector)

@Composable
fun HomeScreen(navController: NavHostController) {
    val bottomNavController = rememberNavController()
    val items = listOf(
        BottomNavItem("Quiz", "quiz", Icons.Default.Quiz),
        BottomNavItem("Tasks", "tasks", Icons.Default.Checklist),
        BottomNavItem("Chat", "chat", Icons.Default.ChatBubble),
        BottomNavItem("Profile", "profile", Icons.Default.Person)
    )

    // Current Firebase user
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "anonymous"

    Scaffold(
        bottomBar = {
            val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            NavigationBar(containerColor = Color(0xFF122118)) { // Deep green
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            bottomNavController.navigate(item.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.title, tint = Color.White.copy(alpha = 0.7f)) },
                        label = { Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.7f)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "quiz",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("quiz") { QuizScreen(navController, viewModel()) }
            composable("tasks") { TaskScreen(navController, viewModel()) }
            composable("chat") { ChatScreen(navController = bottomNavController, userId = userId) }
            composable("profile") {
                ProfileScreen(
                    navController = navController,
                    viewModel = viewModel(),
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
