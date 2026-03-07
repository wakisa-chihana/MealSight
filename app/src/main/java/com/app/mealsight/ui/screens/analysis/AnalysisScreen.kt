package com.app.mealsight.ui.screens.analysis

import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.app.mealsight.data.model.DetectedFood
import com.app.mealsight.ui.components.*
import com.app.mealsight.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    mealImageUri: String,
    onNavigateBack: () -> Unit
) {
    var isAnalyzing by remember { mutableStateOf(true) }
    var showResults by remember { mutableStateOf(false) }

    // Simulated analysis (replace with real API call when backend endpoint is ready)
    val mockFoods = remember {
        listOf(
            DetectedFood("Nsima (Maize Porridge)", 0.94f, 280, 5.2f, 62f, 1.2f, "Large portion"),
            DetectedFood("Beans", 0.87f, 120, 8.5f, 20f, 0.5f, "Medium portion"),
            DetectedFood("Vegetables (Greens)", 0.82f, 35, 2.8f, 6f, 0.4f, "Small portion"),
            DetectedFood("Tomato", 0.78f, 18, 0.9f, 3.9f, 0.2f, "Small portion")
        )
    }

    val totalCalories = mockFoods.sumOf { it.calories }
    val totalProtein = mockFoods.sumOf { it.protein.toDouble() }.toFloat()
    val totalCarbs = mockFoods.sumOf { it.carbs.toDouble() }.toFloat()
    val totalFat = mockFoods.sumOf { it.fat.toDouble() }.toFloat()
    val nutritionScore = 72

    // Simulate analysis delay
    LaunchedEffect(Unit) {
        delay(2500)
        isAnalyzing = false
        delay(300)
        showResults = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meal Analysis") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Meal Image
            val uri = try {
                Uri.parse(mealImageUri)
            } catch (_: Exception) {
                null
            }

            if (uri != null) {
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Meal photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }

            if (isAnalyzing) {
                // Loading State
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(60.dp)
                ) {
                    CircularProgressIndicator(
                        color = PrimaryGreen,
                        modifier = Modifier.size(56.dp),
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Analyzing meal...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryGreenDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Identifying foods and calculating nutrition",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            AnimatedVisibility(
                visible = showResults,
                enter = fadeIn() + slideInVertically { it / 2 }
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Overall Score
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Nutrition Score",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Good Balance",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NutritionGreen
                                )
                                Text(
                                    text = "$totalCalories kcal total",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            NutritionScoreIndicator(score = nutritionScore, size = 72)
                        }
                    }

                    // Macronutrients
                    SectionHeader(title = "Macronutrients")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MacroCard(
                            label = "Protein",
                            value = "${totalProtein.toInt()}g",
                            color = InfoBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MacroCard(
                            label = "Carbs",
                            value = "${totalCarbs.toInt()}g",
                            color = AccentOrange,
                            modifier = Modifier.weight(1f)
                        )
                        MacroCard(
                            label = "Fat",
                            value = "${totalFat.toInt()}g",
                            color = NutritionYellow,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Detected Foods
                    SectionHeader(title = "Detected Foods")

                    mockFoods.forEach { food ->
                        DetectedFoodCard(food)
                    }

                    // Recommendation
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = PrimaryGreenLight.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = PrimaryGreenDark
                                )
                                Text(
                                    text = "Recommendation",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryGreenDark
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "This meal provides a good base of energy from nsima and protein from beans. To improve nutritional diversity, consider adding a fruit portion (like banana or mango) and increasing the vegetable serving. The protein content is adequate for a growing child.",
                                fontSize = 14.sp,
                                color = PrimaryGreenDark.copy(alpha = 0.85f),
                                lineHeight = 21.sp
                            )
                        }
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNavigateBack,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.Home, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Home")
                        }
                        Button(
                            onClick = onNavigateBack,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Meal")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun MacroCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = color.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun DetectedFoodCard(food: DetectedFood) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AccentOrangeLight)
                ) {
                    Text(text = "🍲", fontSize = 18.sp)
                }
                Column {
                    Text(
                        text = food.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${food.portionSize} · ${food.calories} kcal",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "${(food.confidence * 100).toInt()}%",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (food.confidence > 0.8f) NutritionGreen else NutritionYellow
            )
        }
    }
}
