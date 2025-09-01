package com.example.sociallearningapp.tasks

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sociallearningapp.R
import com.example.sociallearningapp.data.model.Task
import com.example.sociallearningapp.data.model.TaskPriority
import com.example.sociallearningapp.data.model.TaskStatus
import com.example.sociallearningapp.ui.viewmodel.TaskViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorScreen(
    taskViewModel: TaskViewModel = viewModel(),
    existingTask: Task? = null,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val colors = MaterialTheme.colorScheme

    var title by remember { mutableStateOf(TextFieldValue("")) }
    var description by remember { mutableStateOf(TextFieldValue("")) }
    var date by remember { mutableStateOf(currentDate) }
    var priority by remember { mutableStateOf("Medium") }
    var status by remember { mutableStateOf("Pending") }
    val LattoItalic = FontFamily(
        Font(com.example.sociallearningapp.R.font.lato_blackitalic),
    )
    val Italic = FontFamily(
        Font(R.font.lato_italic)
    )
    LaunchedEffect(existingTask) {
        existingTask?.let {
            title = TextFieldValue(it.title)
            description = TextFieldValue(it.description)
            date = it.date
            priority = it.priority.name.lowercase().replaceFirstChar { c -> c.uppercase() }
            status = it.status.name.lowercase().replaceFirstChar { c -> c.uppercase() }
        }
    }

    val priorities = listOf("Low", "Medium", "High")
    val statuses = listOf("Pending", "Done")
    val showDatePicker = remember { mutableStateOf(false) }

    if (showDatePicker.value) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(context, { _, y, m, d ->
            date = "$y-${(m + 1).toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
        }, year, month, day).show()
        showDatePicker.value = false
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = if (existingTask != null) "Edit Task" else "Add Task",
                                fontSize = 32.sp,
                                fontFamily = LattoItalic,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onCancel) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = colors.onBackground)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color(0xFF122118),
                            titleContentColor = colors.onBackground
                        )
                    )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title", color = Color.White.copy(alpha = 0.7f)) },
                textStyle = LocalTextStyle.current.copy(color = Color.White.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            )

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description", color = Color.White.copy(alpha = 0.7f)) },
                textStyle = LocalTextStyle.current.copy(color = Color.White.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            )

            // Date
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker.value = true }
            ) {
                OutlinedTextField(
                    value = date,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Date", color = Color.White.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Date", tint = Color.White.copy(alpha = 0.7f)) },
                    textStyle = LocalTextStyle.current.copy(color = Color.White.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                )

            }

            // Priority & Status
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                var priorityExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = priorityExpanded, onExpandedChange = { priorityExpanded = !priorityExpanded }) {
                    OutlinedTextField(
                        value = priority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority", color = Color.White.copy(alpha = 0.7f)) },
                        textStyle = LocalTextStyle.current.copy(color = Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1f).menuAnchor()
                    )
                    DropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) {
                        priorities.forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = { priority = it; priorityExpanded = false })
                        }
                    }
                }

                var statusExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = !statusExpanded }) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status", color = Color.White.copy(alpha = 0.7f)) },
                        textStyle = LocalTextStyle.current.copy(color = Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1f).menuAnchor()
                    )
                    DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        statuses.forEach {
                            DropdownMenuItem(text = { Text(it) }, onClick = { status = it; statusExpanded = false })
                        }
                    }
                }
            }

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onCancel) { Text("Cancel") }

                if (existingTask != null) {
                    OutlinedButton(
                        onClick = {
                            taskViewModel.deleteTask(existingTask)
                            onSave()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFAF4343))
                    ) { Text("Delete") }
                }

                OutlinedButton(onClick = {
                    val task = Task(
                        id = existingTask?.id ?: UUID.randomUUID().toString(),
                        title = title.text,
                        description = description.text,
                        date = date,
                        priority = TaskPriority.valueOf(priority.uppercase()),
                        status = TaskStatus.valueOf(status.uppercase()),
                        userId = userId
                    )
                    if (existingTask == null) {
                        taskViewModel.addTask(task)
                    } else {
                        taskViewModel.updateTask(task)
                    }
                    onSave()
                }) { Text("Save") }
            }
        }
    }
}
