package com.example.sociallearningapp.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sociallearningapp.R
import com.example.sociallearningapp.data.model.QuizResult
import com.example.sociallearningapp.ui.viewmodel.QuizViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun QuizHistoryScreen(
    viewModel: QuizViewModel,
    onBack: () -> Unit
) {
    val LattoItalic = FontFamily(Font(R.font.lato_blackitalic))
    val colors = MaterialTheme.colorScheme

    var history by remember { mutableStateOf<List<QuizResult>>(emptyList()) }
    var loadingState by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val res = viewModel.getHistory()
        res.onSuccess { history = it }
        loadingState = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp),
            contentAlignment = Alignment.Center
        ) {
            // Centered Title
            Text(
                "Quiz History",
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                fontFamily = LattoItalic,
                color = colors.onBackground
            )

            // Back Arrow
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onBackground
                )
            }
        }

        // 🔹 Content
        if (loadingState) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else if (history.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No quiz attempts yet", color = colors.onBackground)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history) { item ->
                    QuizResultRow(result = item)
                }
            }
        }
    }
}

@Composable
private fun QuizResultRow(result: QuizResult) {
    val colors = MaterialTheme.colorScheme
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val date = sdf.format(Date(result.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "Score: ${result.score} / ${result.total}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Taken on: $date",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface.copy(alpha = 0.8f)
            )
            if (result.chosenAnswers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Answers: ${result.chosenAnswers.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

