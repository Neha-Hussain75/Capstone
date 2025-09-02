package com.example.sociallearningapp.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.sociallearningapp.auth.LoginScreen
import com.example.sociallearningapp.auth.RegisterScreen
import com.example.sociallearningapp.chat.ChatScreen
import kotlinx. coroutines. launch
import com.example.sociallearningapp.profile.ProfileScreen
import com.example.sociallearningapp.home.HomeScreen
import com.example.sociallearningapp.onboarding.OnboardingScreens
import com.example.sociallearningapp.quiz.QuizHistoryScreen
import com.example.sociallearningapp.quiz.QuizScreen
import com.example.sociallearningapp.tasks.TaskEditorScreen
import com.example.sociallearningapp.tasks.TaskScreen
import com.example.sociallearningapp.ui.viewmodel.TaskViewModel
import com.google.firebase.auth.FirebaseAuth
import com.example.sociallearningapp.onboarding.PreferencesManager
import kotlinx.coroutines.delay
import com.example.sociallearningapp.splash.SplashScreen

@Composable
fun NavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val prefs = PreferencesManager(context)
    val scope = rememberCoroutineScope()

    val isFirstLaunch by prefs.isFirstLaunch.collectAsState(initial = null)
    val currentUser = FirebaseAuth.getInstance().currentUser

    NavHost(navController = navController, startDestination = "splash") {

        // 🔹 Splash Screen
        composable("splash") {
            SplashScreen()
            LaunchedEffect(isFirstLaunch) {
                if (isFirstLaunch != null) {
                    delay(2000) // splash delay
                    val nextRoute = when {
                        isFirstLaunch == true -> "onboarding"
                        currentUser != null -> "home"
                        else -> "login"
                    }
                    navController.navigate(nextRoute) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        }

        // 🔹 Onboarding
        composable("onboarding") {
            OnboardingScreens(
                navController = navController,
                onFinish = {
                    scope.launch {
                        prefs.setFirstLaunchCompleted()
                    }
                    navController.navigate("login") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        // 🔹 Auth Screens
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }

        // 🔹 Home
        composable("home") { HomeScreen(navController) }

        // 🔹 Quiz
        composable("quiz") { QuizScreen(navController, viewModel()) }
        composable("quiz_history") {
            QuizHistoryScreen(viewModel(), onBack = { navController.popBackStack() })
        }

        // 🔹 Tasks
        composable("tasks") { TaskScreen(navController, viewModel()) }
        composable(
            "task_editor/{taskId}",
            arguments = listOf(navArgument("taskId") { defaultValue = "new" })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            val taskViewModel: TaskViewModel = viewModel()
            val existingTask = if (taskId != null && taskId != "new") {
                taskViewModel.getTaskById(taskId)
            } else null

            TaskEditorScreen(
                taskViewModel = taskViewModel,
                existingTask = existingTask,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        // 🔹 Chat
        composable("chat") {
            val currentUserChat = FirebaseAuth.getInstance().currentUser
            val userId = currentUserChat?.uid ?: "anonymous"
            ChatScreen(navController = navController, userId = userId)
        }

        // 🔹 Profile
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
