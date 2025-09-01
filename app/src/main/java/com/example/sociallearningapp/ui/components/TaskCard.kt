package com.example.sociallearningapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sociallearningapp.data.model.Task
import com.example.sociallearningapp.data.model.TaskStatus
import com.example.sociallearningapp.data.model.TaskPriority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: Task,
    navController: NavController,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    backgroundColor: Color = Color.White
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .widthIn(max = 420.dp)
            .padding(vertical = 6.dp)
            .clickable { onEditClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)) //
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left side (Title + Description)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    color= Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = task.description.take(80) + if (task.description.length > 80) "..." else "",
                   color=Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right side (Menu on top, Priority + Status below)
            Column(
                horizontalAlignment = Alignment.End

            ) {
                // Dropdown menu
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu"
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        containerColor = Color.White.copy(alpha = 0.7f),
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(backgroundColor)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit",color=Color.Gray) },
                            onClick = {
                                menuExpanded = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete",color=Color.Gray) },
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .background(getPriorityColor(task.priority), shape = MaterialTheme.shapes.small)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = task.priority.name,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }



                Spacer(modifier = Modifier.height(4.dp))

                // Status
                Text(
                    text = if (task.status == TaskStatus.DONE) "✔ Done" else "⏳ Pending",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }
    }
}

// Priority colors
fun getPriorityColor(priority: TaskPriority): Color {
    return when (priority) {
        TaskPriority.HIGH -> Color(0xFFAF4343)
        TaskPriority.MEDIUM -> Color(0xFFD9BA5E)
        TaskPriority.LOW -> Color(0xFF87D289)
    }
}
