package com.example.sociallearningapp.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sociallearningapp.R
import com.example.sociallearningapp.ui.viewmodel.QuizViewModel
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(
    navController: NavController,
    viewModel: QuizViewModel
) {
    val quiz by viewModel.quiz.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val score by viewModel.score.collectAsState()
    val chosen by viewModel.chosenAnswers.collectAsState()
    val isFinished by viewModel.isFinished.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    val LatoFont = FontFamily(
        Font(R.font.lato_regular, weight = FontWeight.Normal),
        Font(R.font.lato_bold, weight = FontWeight.Bold)
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        color = colors.background
    ) {
        if (quiz == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading quiz...", color = colors.onBackground)
            }
            return@Surface
        }

        if (isFinished) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Quiz Finished", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = colors.onBackground)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Score: $score / ${quiz!!.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(onClick = { viewModel.retry() }) { Text("Retry") }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { navController.navigate("home") }) { Text("Back") }
            }
            return@Surface
        }

        val question = quiz!!.questions[currentIndex]

        Column(modifier = Modifier.fillMaxSize()) {

            // 🔹 Top info row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Q ${currentIndex + 1}/${quiz!!.questions.size}", fontWeight = FontWeight.SemiBold, color = colors.onBackground)
                Text("Time: $timeLeft s", fontWeight = FontWeight.SemiBold, color = colors.onBackground)
                Text("Score: $score", fontWeight = FontWeight.SemiBold, color = colors.onBackground)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 🔹 Question Image Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                question.imageRes?.let { resId ->
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = "Question Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Question text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question.question,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = LatoFont,
                    color = colors.onBackground,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Options
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                question.options.forEachIndexed { idx, opt ->
                    val selected = chosen.getOrNull(currentIndex) ?: -1
                    val isSelected = selected == idx
                    val enabled = selected == -1
                    val background = if (isSelected)
                        colors.primary.copy(alpha = 0.15f)
                    else
                        colors.surface

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable(enabled = enabled) { scope.launch { viewModel.selectAnswer(idx) } },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = background),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { if (enabled) scope.launch { viewModel.selectAnswer(idx) } },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = Color.White,
                                    unselectedColor = Color.LightGray
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = opt,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color =  Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 🔹 Bottom actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { viewModel.retry() }) { Text("Restart", color = colors.primary) }
                Button(onClick = { viewModel.startQuiz() }) { Text("Start Quiz", color = colors.onPrimary) }
                TextButton(onClick = { viewModel.selectAnswer(-1) }) { Text("Skip", color = colors.primary) }
            }

            if (loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = colors.primary)
        }
    }
}
