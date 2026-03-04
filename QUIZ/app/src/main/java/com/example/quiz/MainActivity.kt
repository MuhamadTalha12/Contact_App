package com.example.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiz.ui.theme.QUIZTheme

/**
 * Data model for a Quiz Question.
 */
data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

val questions = listOf(
    Question("What is the capital of France?", listOf("Paris", "London", "Berlin", "Madrid"), 0),
    Question("Which planet is known as the Red Planet?", listOf("Mars", "Venus", "Jupiter", "Saturn"), 0),
    Question("Who wrote 'Romeo and Juliet'?", listOf("Shakespeare", "Dickens", "Austen", "Hemingway"), 0),
    Question("What is the largest ocean on Earth?", listOf("Pacific", "Atlantic", "Indian", "Arctic"), 0),
    Question("What is the chemical symbol for Gold?", listOf("Au", "Ag", "Fe", "Hg"), 0),
    Question("Which is the tallest mountain in the world?", listOf("Everest", "K2", "Kangchenjunga", "Lhotse"), 0),
    Question("What is the currency of Japan?", listOf("Yen", "Won", "Yuan", "Baht"), 0),
    Question("How many continents are there?", listOf("5", "6", "7", "8"), 2),
    Question("Which gas do plants absorb from the atmosphere?", listOf("CO2", "Oxygen", "Nitrogen", "Hydrogen"), 0),
    Question("What is the square root of 64?", listOf("6", "7", "8", "9"), 2)
)

sealed class Screen {
    object Start : Screen()
    object Quiz : Screen()
    data class Result(val score: Int) : Screen()
}

// Modern Color Palette
val GradientStart = Color(0xFF6A11CB)
val GradientEnd = Color(0xFF2575FC)
val SurfaceColor = Color(0xFFF5F7FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QUIZTheme {
                QuizApp()
            }
        }
    }
}

@Composable
fun QuizApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Start) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SurfaceColor
    ) {
        when (val screen = currentScreen) {
            is Screen.Start -> StartScreen(
                onStartClick = { currentScreen = Screen.Quiz }
            )
            is Screen.Quiz -> QuizScreen(
                onQuizComplete = { score -> currentScreen = Screen.Result(score) }
            )
            is Screen.Result -> ResultScreen(
                score = screen.score,
                onRestartClick = { currentScreen = Screen.Start }
            )
        }
    }
}

@Composable
fun AnimatedGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (enabled) listOf(GradientStart, GradientEnd) 
                            else listOf(Color.Gray, Color.LightGray)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(vertical = 16.dp, horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
fun StartScreen(onStartClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GradientStart.copy(alpha = 0.1f), Color.White)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Ultimate Quiz",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = GradientStart
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Test your knowledge across 10 levels",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(48.dp))
            AnimatedGradientButton(text = "Start Quiz", onClick = onStartClick)
        }
    }
}

@Composable
fun QuizScreen(onQuizComplete: (Int) -> Unit) {
    // State to track answers for all questions (initially null)
    val userAnswers = remember { mutableStateListOf<Int?>().apply { 
        repeat(questions.size) { add(null) } 
    } }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header with Gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(GradientStart, GradientEnd)))
                .padding(top = 48.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Text(
                text = "Quiz Challenge",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(questions) { index, question ->
                QuestionItem(
                    index = index,
                    question = question,
                    selectedOption = userAnswers[index],
                    onOptionSelected = { userAnswers[index] = it }
                )
            }

            item {
                val allAnswered = userAnswers.all { it != null }
                Spacer(modifier = Modifier.height(24.dp))
                AnimatedGradientButton(
                    text = "Submit Quiz",
                    enabled = allAnswered,
                    onClick = {
                        val score = questions.filterIndexed { index, q ->
                            userAnswers[index] == q.correctAnswerIndex
                        }.size
                        onQuizComplete(score)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (!allAnswered) {
                    Text(
                        text = "Please answer all questions to submit",
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun QuestionItem(
    index: Int,
    question: Question,
    selectedOption: Int?,
    onOptionSelected: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GradientStart.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = GradientStart,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = question.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(Modifier.selectableGroup()) {
                question.options.forEachIndexed { optionIndex, optionText ->
                    val isSelected = selectedOption == optionIndex
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) GradientStart.copy(alpha = 0.05f) else Color.Transparent)
                            .clickable(
                                onClick = { onOptionSelected(optionIndex) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = GradientStart)
                        )
                        Text(
                            text = optionText,
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResultScreen(score: Int, onRestartClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientStart, GradientEnd))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Quiz Result",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$score / ${questions.size}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = GradientStart
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (score >= 7) "Excellent Job!" else "Good Effort!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(32.dp))
                AnimatedGradientButton(
                    text = "Play Again",
                    onClick = onRestartClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewQuiz() {
    QUIZTheme {
        QuizApp()
    }
}
