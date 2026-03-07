package com.app.mealsight.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.mealsight.ui.components.*
import com.app.mealsight.ui.theme.*
import com.app.mealsight.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit,
    contentPadding: PaddingValues
) {
    val user by viewModel.user.collectAsState()
    val logoutEvent by viewModel.logoutEvent.collectAsState()
    val isLoading = viewModel.isLoading
    val hasError = !isLoading && viewModel.errorMessage != null && user == null

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(logoutEvent) {
        if (logoutEvent) {
            viewModel.consumeLogoutEvent()
            onLogout()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
    ) {
        // Profile Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkeletonCircle(size = 80.dp)
                    SkeletonBox(width = 160.dp, height = 22.dp, cornerRadius = 6.dp)
                    SkeletonBox(width = 200.dp, height = 14.dp, cornerRadius = 4.dp)
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    UserAvatar(
                        name = user?.fullName ?: "User",
                        size = 80
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = user?.fullName ?: "User",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = user?.email ?: "",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error / Success messages
            ErrorMessage(message = viewModel.errorMessage)
            SuccessMessage(message = viewModel.successMessage)

            // Network error state (when profile couldn't load at all)
            if (hasError) {
                NetworkErrorCard(
                    message = viewModel.errorMessage ?: "Could not load profile. Please check your connection.",
                    onRetry = { viewModel.loadProfile() }
                )
            }

            if (isLoading && !viewModel.isEditing) {
                // Skeleton for profile info card
                SkeletonCard(height = 200.dp, cornerRadius = 16.dp)
                SkeletonCard(height = 140.dp, cornerRadius = 16.dp)
            } else if (viewModel.isEditing) {
                // Edit Mode
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Edit Profile",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        MealSightTextField(
                            value = viewModel.editName,
                            onValueChange = { viewModel.editName = it },
                            label = "Full Name",
                            leadingIcon = Icons.Outlined.Person,
                            imeAction = ImeAction.Next
                        )

                        MealSightTextField(
                            value = viewModel.editEmail,
                            onValueChange = { viewModel.editEmail = it },
                            label = "Email",
                            leadingIcon = Icons.Outlined.Email,
                            imeAction = ImeAction.Done,
                            onImeAction = { viewModel.saveProfile() }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.cancelEditing() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Cancel")
                            }
                            MealSightButton(
                                text = "Save",
                                onClick = { viewModel.saveProfile() },
                                isLoading = viewModel.isLoading,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                // View Mode - Profile Info Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Personal Information",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(onClick = { viewModel.startEditing() }) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit")
                            }
                        }

                        ProfileInfoRow(
                            icon = Icons.Outlined.Person,
                            label = "Name",
                            value = user?.fullName ?: "--"
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        ProfileInfoRow(
                            icon = Icons.Outlined.Email,
                            label = "Email",
                            value = user?.email ?: "--"
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        ProfileInfoRow(
                            icon = Icons.Outlined.CheckCircle,
                            label = "Status",
                            value = if (user?.isActive == true) "Active" else "Inactive"
                        )
                    }
                }
            }

            // App Info Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "About MealSight",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryGreenDark
                    )
                    Text(
                        text = "MealSight uses AI to analyze photos of children's meals, helping parents and healthcare providers monitor nutrition and prevent malnutrition in low and middle-income countries.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = {},
                            label = { Text("v1.0.0", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Info,
                                    null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            // Logout Button
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { viewModel.logout() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ErrorRed
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = ErrorRed.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Logout",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PrimaryGreenLight.copy(alpha = 0.5f))
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = PrimaryGreenDark,
                modifier = Modifier.size(20.dp)
            )
        }
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
