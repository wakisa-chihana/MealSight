package com.app.mealsight.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

// Common country codes
private data class CountryCode(val flag: String, val code: String, val name: String)

private val countryCodes = listOf(
    CountryCode("🇺🇸", "+1", "US"),
    CountryCode("🇬🇧", "+44", "UK"),
    CountryCode("🇮🇳", "+91", "IN"),
    CountryCode("🇳🇬", "+234", "NG"),
    CountryCode("🇰🇪", "+254", "KE"),
    CountryCode("🇿🇦", "+27", "ZA"),
    CountryCode("🇬🇭", "+233", "GH"),
    CountryCode("🇪🇹", "+251", "ET"),
    CountryCode("🇹🇿", "+255", "TZ"),
    CountryCode("🇺🇬", "+256", "UG"),
    CountryCode("🇷🇼", "+250", "RW"),
    CountryCode("🇪🇬", "+20", "EG"),
    CountryCode("🇲🇦", "+212", "MA"),
    CountryCode("🇨🇦", "+1", "CA"),
    CountryCode("🇦🇺", "+61", "AU"),
    CountryCode("🇩🇪", "+49", "DE"),
    CountryCode("🇫🇷", "+33", "FR"),
    CountryCode("🇧🇷", "+55", "BR"),
    CountryCode("🇯🇵", "+81", "JP"),
    CountryCode("🇨🇳", "+86", "CN"),
    CountryCode("🇦🇪", "+971", "AE"),
    CountryCode("🇸🇦", "+966", "SA"),
    CountryCode("🇵🇰", "+92", "PK"),
    CountryCode("🇧🇩", "+880", "BD"),
    CountryCode("🇲🇽", "+52", "MX"),
    CountryCode("🇵🇭", "+63", "PH"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val navigationEvent by viewModel.navigationEvent.collectAsState()

    LaunchedEffect(navigationEvent) {
        if (navigationEvent is AuthViewModel.NavigationEvent.NavigateToHome) {
            viewModel.consumeNavigationEvent()
            onRegisterSuccess()
        }
    }

    var countryCodeExpanded by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf(countryCodes[0]) }

    // Keep ViewModel in sync with selected country code
    LaunchedEffect(selectedCountry) {
        viewModel.registerCountryCode = selectedCountry.code
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // ── Gradient header with back button ─────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryGreen, PrimaryGreenDark)
                    )
                )
        ) {
            // Back button
            IconButton(
                onClick = onNavigateToLogin,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 56.dp, bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Create Account",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Join MealSight to start monitoring\nyour child's nutrition",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }

        // ── Form card ────────────────────────────────────────────────
        Card(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .offset(y = (-20).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Error message
                ErrorMessage(message = viewModel.errorMessage)
                if (viewModel.errorMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Full Name
                MealSightTextField(
                    value = viewModel.registerName,
                    onValueChange = {
                        viewModel.registerName = it
                        viewModel.clearError()
                    },
                    label = "Full Name",
                    leadingIcon = Icons.Outlined.Person,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Email
                MealSightTextField(
                    value = viewModel.registerEmail,
                    onValueChange = {
                        viewModel.registerEmail = it
                        viewModel.clearError()
                    },
                    label = "Email",
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Phone Number with Country Code
                Text(
                    text = "Phone Number",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Country code dropdown
                    ExposedDropdownMenuBox(
                        expanded = countryCodeExpanded,
                        onExpandedChange = { countryCodeExpanded = it },
                        modifier = Modifier.width(120.dp)
                    ) {
                        OutlinedTextField(
                            value = "${selectedCountry.flag} ${selectedCountry.code}",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryCodeExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = countryCodeExpanded,
                            onDismissRequest = { countryCodeExpanded = false }
                        ) {
                            countryCodes.forEach { country ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${country.flag}  ${country.code}  ${country.name}",
                                            fontSize = 14.sp
                                        )
                                    },
                                    onClick = {
                                        selectedCountry = country
                                        countryCodeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Phone number field (9 digits)
                    OutlinedTextField(
                        value = viewModel.registerPhone,
                        onValueChange = { newValue ->
                            // Only allow digits, max 9
                            val digits = newValue.filter { it.isDigit() }.take(9)
                            viewModel.registerPhone = digits
                            viewModel.clearError()
                        },
                        placeholder = { Text("123456789") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Phone, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Password
                MealSightTextField(
                    value = viewModel.registerPassword,
                    onValueChange = {
                        viewModel.registerPassword = it
                        viewModel.clearError()
                    },
                    label = "Password",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    passwordVisible = viewModel.passwordVisible,
                    onTogglePasswordVisibility = {
                        viewModel.passwordVisible = !viewModel.passwordVisible
                    },
                    imeAction = ImeAction.Next
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Confirm Password
                MealSightTextField(
                    value = viewModel.registerConfirmPassword,
                    onValueChange = {
                        viewModel.registerConfirmPassword = it
                        viewModel.clearError()
                    },
                    label = "Confirm Password",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    passwordVisible = viewModel.confirmPasswordVisible,
                    onTogglePasswordVisibility = {
                        viewModel.confirmPasswordVisible = !viewModel.confirmPasswordVisible
                    },
                    imeAction = ImeAction.Done,
                    onImeAction = { viewModel.register() }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Register button
                MealSightButton(
                    text = "Create Account",
                    onClick = { viewModel.register() },
                    isLoading = viewModel.isLoading
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Login link
                val annotatedString = buildAnnotatedString {
                    append("Already have an account? ")
                    withStyle(
                        style = SpanStyle(
                            color = PrimaryGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append("Sign in")
                    }
                }

                Text(
                    text = annotatedString,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Privacy note
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardBackground
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "🔒", fontSize = 20.sp)
                        Text(
                            text = "Your data is encrypted and stored securely. We never share your child's information with third parties.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
