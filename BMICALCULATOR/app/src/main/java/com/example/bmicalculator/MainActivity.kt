package com.example.bmicalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bmicalculator.ui.theme.BMICALCULATORTheme
import com.example.bmicalculator.ui.theme.BmiNormal
import com.example.bmicalculator.ui.theme.BmiObese
import com.example.bmicalculator.ui.theme.BmiOverweight
import com.example.bmicalculator.ui.theme.BmiUnderweight
import kotlin.math.pow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BMICALCULATORTheme {
                BmiApp()
            }
        }
    }
}

@Composable
fun BmiApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen { navController.navigate("input") } }
        composable("input") {
            InputScreen(
                onBack = { navController.popBackStack() },
                onCalculate = { age, weight, height ->
                    navController.navigate("result/$age/$weight/$height")
                }
            )
        }
        composable(
            route = "result/{age}/{weight}/{height}",
            arguments = listOf(
                navArgument("age") { type = NavType.IntType },
                navArgument("weight") { type = NavType.FloatType },
                navArgument("height") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val age = backStackEntry.arguments?.getInt("age") ?: 0
            val weight = backStackEntry.arguments?.getFloat("weight") ?: 0f
            val height = backStackEntry.arguments?.getFloat("height") ?: 0f
            ResultScreen(age, weight, height) { navController.popBackStack("home", false) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onStart: () -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("BMI Calculator", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Track your health with precision.",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Calculate your Body Mass Index (BMI) based on your age, weight, and height.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("GET STARTED", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(onBack: () -> Unit, onCalculate: (Int, Float, Float) -> Unit) {
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enter Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BmiTextField(value = age, onValueChange = { age = it }, label = "Age (Years)", placeholder = "e.g. 25")
            BmiTextField(value = weight, onValueChange = { weight = it }, label = "Weight (kg)", placeholder = "e.g. 70")
            BmiTextField(value = height, onValueChange = { height = it }, label = "Height (cm)", placeholder = "e.g. 175")

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val a = age.toIntOrNull() ?: 0
                    val w = weight.toFloatOrNull() ?: 0f
                    val h = height.toFloatOrNull() ?: 0f
                    if (a > 0 && w > 0 && h > 0) {
                        onCalculate(a, w, h)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = age.isNotBlank() && weight.isNotBlank() && height.isNotBlank()
            ) {
                Text("CALCULATE BMI", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BmiTextField(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) onValueChange(it) },
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(age: Int, weight: Float, height: Float, onReset: () -> Unit) {
    val bmi = remember(weight, height) {
        val heightInMeters = height / 100
        weight / heightInMeters.pow(2)
    }

    val (category, color, advice) = when {
        bmi < 18.5 -> Triple("Underweight", BmiUnderweight, "You should eat a bit more.")
        bmi < 25.0 -> Triple("Normal", BmiNormal, "You are in good shape!")
        bmi < 30.0 -> Triple("Overweight", BmiOverweight, "You should exercise more.")
        else -> Triple("Obese", BmiObese, "Please consult a doctor.")
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Your Result") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Your BMI is", style = MaterialTheme.typography.titleLarge)
            Text(
                text = String.format("%.1f", bmi),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black,
                color = color
            )
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = category.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = advice,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("RE-CALCULATE", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
