package com.example.sociallearningapp.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sociallearningapp.R
import com.example.sociallearningapp.ui.components.TaskCard
import com.example.sociallearningapp.ui.viewmodel.TaskViewModel
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    navController: NavController,
    taskViewModel: TaskViewModel = viewModel()
) {
    val tasks by taskViewModel.tasks.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("All Tasks", "Pending", "Done")
    val colors = MaterialTheme.colorScheme

    val LattoItalic = FontFamily(
        Font(R.font.lato_blackitalic),
    )
    val Italic = FontFamily(
        Font(R.font.lato_italic)
    )
    val sans= FontFamily(
        Font(R.font.sourcesans3_regular)   // Bold
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("task_editor/new") },
                containerColor = colors.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task", tint = colors.onPrimary)
            }
        },
        containerColor = colors.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 30.dp)
        ) {
            // Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-40).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Let’s move!",
                    fontSize = 32.sp,
                    fontFamily = LattoItalic,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-30).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "\uD83D\uDD25 Smash tasks!",
                    fontSize = 12.sp,
                    fontFamily = sans,
                    color = Color.LightGray
                )
            }

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.background,
                modifier = Modifier.offset(y = (-30).dp),
                indicator = { tabPositions ->
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .height(3.dp)
                            .background(colors.primary)
                    )
                }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                color = if (selectedTab == index) colors.primary
                                else colors.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    )
                }
            }

            // Filter tasks by tab
            val filteredTasks = when (selectedTab) {
                1 -> tasks.filter { it.status.name == "PENDING" }
                2 -> tasks.filter { it.status.name == "DONE" }
                else -> tasks
            }

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = (-30).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No tasks found.",
                        color = colors.onBackground.copy(alpha = 0.6f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .offset(y = (-30).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(filteredTasks) { task ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            TaskCard(
                                task = task,
                                navController = navController,
                                onEditClick = { navController.navigate("task_editor/${task.id}") },
                                onDeleteClick = { taskViewModel.deleteTask(task) },
                                backgroundColor = colors.surface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}
