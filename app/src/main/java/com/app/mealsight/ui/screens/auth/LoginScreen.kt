package com.app.mealsight.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.mealsight.ui.components.ErrorMessage
import com.app.mealsight.ui.components.MealSightButton
import com.app.mealsight.ui.components.MealSightTextField
import com.app.mealsight.ui.theme.*
import com.app.mealsight.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val navigationEvent by viewModel.navigationEvent.collectAsState()

    LaunchedEffect(navigationEvent) {
        if (navigationEvent is AuthViewModel.NavigationEvent.NavigateToHome) {
            viewModel.consumeNavigationEvent()
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Gradient header ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryGreen, PrimaryGreenDark)
                    )
                )
                .padding(top = 64.dp, bottom = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Logo badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Text(text = "🍽️", fontSize = 44.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MealSight",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Monitor your child's nutrition",
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // ── Form card ────────────────────────────────────────────────
        Card(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-20).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome Back",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Sign in to continue",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Error message
                ErrorMessage(message = viewModel.errorMessage)
                if (viewModel.errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Email field
                MealSightTextField(
                    value = viewModel.loginEmail,
                    onValueChange = {
                        viewModel.loginEmail = it
                        viewModel.clearError()
                    },
                    label = "Email",
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password field
                MealSightTextField(
                    value = viewModel.loginPassword,
                    onValueChange = {
                        viewModel.loginPassword = it
                        viewModel.clearError()
                    },
                    label = "Password",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    passwordVisible = viewModel.passwordVisible,
                    onTogglePasswordVisibility = {
                        viewModel.passwordVisible = !viewModel.passwordVisible
                    },
                    imeAction = ImeAction.Done,
                    onImeAction = { viewModel.login() }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Login button
                MealSightButton(
                    text = "Sign In",
                    onClick = { viewModel.login() },
                    isLoading = viewModel.isLoading
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Register link
                val annotatedString = buildAnnotatedString {
                    append("Don't have an account? ")
                    withStyle(
                        style = SpanStyle(
                            color = PrimaryGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append("Create one")
                    }
                }

                Text(
                    text = annotatedString,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToRegister() }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Info tip card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AccentOrangeLight.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "💡", fontSize = 20.sp)
                        Text(
                            text = "MealSight uses AI to analyze photos of your child's meals, helping you track nutrition and prevent malnutrition.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
