package com.app.mealsight.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.mealsight.ui.components.*
import com.app.mealsight.ui.theme.*
import com.app.mealsight.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCapture: () -> Unit,
    contentPadding: PaddingValues
) {
    // Call GET /users/me on first load to fetch the parent's name from the backend
    LaunchedEffect(Unit) {
        viewModel.loadCurrentUser()
    }

    val user by viewModel.user.collectAsState()
    val userName = user?.fullName
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val hasError = !isLoading && errorMessage != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
    ) {
        // Welcome Header with gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryGreen, PrimaryGreenDark)
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SkeletonBox(width = 200.dp, height = 26.dp, cornerRadius = 6.dp)
                            SkeletonBox(width = 170.dp, height = 14.dp, cornerRadius = 4.dp)
                        }
                        SkeletonCircle(size = 48.dp)
                    } else {
                        Column {
                            Text(
                                text = "Hello, ${userName?.split(" ")?.firstOrNull() ?: "Parent"}! \uD83D\uDC4B",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Track your child's nutrition today",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        UserAvatar(
                            name = userName ?: "U",
                            size = 48
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Network error state
            if (hasError) {
                NetworkErrorCard(
                    message = errorMessage ?: "Something went wrong. Please try again.",
                    onRetry = { viewModel.loadCurrentUser() }
                )
            }

            // Quick Stats Row
            if (isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(3) {
                        SkeletonCard(
                            height = 100.dp,
                            cornerRadius = 16.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Today's Meals",
                        value = "0",
                        icon = Icons.Outlined.Restaurant,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "This Week",
                        value = "0",
                        icon = Icons.Outlined.CalendarMonth,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Score",
                        value = "--",
                        icon = Icons.Outlined.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Capture Meal Card - Primary CTA
            if (isLoading) {
                SkeletonCard(height = 100.dp, cornerRadius = 20.dp)
            } else Card(
                onClick = onNavigateToCapture,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AccentOrangeLight
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Capture a Meal",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentOrangeDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Take a photo of your child's plate to get instant nutrition analysis",
                            fontSize = 14.sp,
                            color = AccentOrangeDark.copy(alpha = 0.8f),
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(AccentOrange)
                    ) {
                        Icon(
                            Icons.Filled.CameraAlt,
                            contentDescription = "Capture",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            // How it Works Section
            if (isLoading) {
                SkeletonBox(width = 120.dp, height = 20.dp)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) {
                        SkeletonCard(height = 72.dp, cornerRadius = 12.dp)
                    }
                }
            } else {
                SectionHeader(title = "How It Works")

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HowItWorksItem(
                        step = "1",
                        title = "Photograph the Meal",
                        description = "Take a clear photo of your child's plate before they eat",
                        icon = Icons.Outlined.PhotoCamera
                    )
                    HowItWorksItem(
                        step = "2",
                        title = "AI Analyzes Nutrition",
                        description = "Our AI identifies foods and estimates nutritional content",
                        icon = Icons.Outlined.Psychology
                    )
                    HowItWorksItem(
                        step = "3",
                        title = "Get Recommendations",
                        description = "Receive instant feedback on dietary balance and suggestions",
                        icon = Icons.Outlined.Lightbulb
                    )
                }
            }

            // Nutrition Tips Card
            if (isLoading) {
                SkeletonCard(height = 120.dp, cornerRadius = 16.dp)
            } else {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "💡", fontSize = 20.sp)
                            Text(
                                text = "Nutrition Tip",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryGreenDark
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "A diverse diet is key! Try to include foods from at least 4 different food groups in each meal: grains, proteins, vegetables, and fruits.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // Recent Meals Section
            if (isLoading) {
                SkeletonBox(width = 130.dp, height = 20.dp)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) {
                        SkeletonCard(height = 80.dp, cornerRadius = 16.dp)
                    }
                }
            } else {
                SectionHeader(title = "Recent Meals")

                // Placeholder for when no meals are logged
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    ) {
                        Text(text = "🍽️", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No meals logged yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Start by capturing your child's next meal",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HowItWorksItem(
    step: String,
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PrimaryGreenLight)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = PrimaryGreenDark,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
