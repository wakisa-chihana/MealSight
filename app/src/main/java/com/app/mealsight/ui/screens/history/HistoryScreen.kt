package com.app.mealsight.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.mealsight.data.model.MealEntry
import com.app.mealsight.ui.components.*
import com.app.mealsight.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateToCapture: () -> Unit,
    contentPadding: PaddingValues
) {
    // Placeholder data - will be populated when meal tracking API is available
    val meals = remember { mutableStateListOf<MealEntry>() }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Today", "This Week", "This Month")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        // Header
        Surface(
            color = PrimaryGreen,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Meal History",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White
                )
                Text(
                    text = "Track your child's daily meals",
                    fontSize = 14.sp,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryGreen,
                        selectedLabelColor = androidx.compose.ui.graphics.Color.White
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        if (meals.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "📊", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "No meals recorded yet",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Start capturing meals to build your child's nutrition history and get personalized insights",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onNavigateToCapture,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Capture First Meal")
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Feature preview cards
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Coming Soon",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreenDark
                        )
                        FeaturePreviewItem(
                            icon = Icons.Outlined.Timeline,
                            title = "Nutrition Trends",
                            description = "Track nutritional patterns over time"
                        )
                        FeaturePreviewItem(
                            icon = Icons.Outlined.BarChart,
                            title = "Weekly Reports",
                            description = "Detailed weekly nutrition summaries"
                        )
                        FeaturePreviewItem(
                            icon = Icons.Outlined.Notifications,
                            title = "Smart Reminders",
                            description = "Get reminded to log meals"
                        )
                    }
                }
            }
        } else {
            // Meal list (ready for when data is populated)
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(meals) { meal ->
                    MealHistoryCard(meal = meal)
                }
            }
        }
    }
}

@Composable
private fun MealHistoryCard(meal: MealEntry) {
    Card(
        shape = RoundedCornerShape(14.dp),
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
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AccentOrangeLight)
                ) {
                    Text(
                        text = when (meal.mealType) {
                            "Breakfast" -> "🌅"
                            "Lunch" -> "☀️"
                            "Dinner" -> "🌙"
                            else -> "🍎"
                        },
                        fontSize = 22.sp
                    )
                }
                Column {
                    Text(
                        text = meal.mealType,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = meal.dateTime,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (meal.detectedFoods.isNotEmpty()) {
                        Text(
                            text = meal.detectedFoods.joinToString(", ") { it.name },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1
                        )
                    }
                }
            }
            NutritionScoreIndicator(score = meal.nutritionScore, size = 44)
        }
    }
}

@Composable
private fun FeaturePreviewItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PrimaryGreenLight)
        ) {
            Icon(icon, null, tint = PrimaryGreenDark, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(text = title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(
                text = description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
