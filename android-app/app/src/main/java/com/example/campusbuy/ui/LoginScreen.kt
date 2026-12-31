package com.example.campusbuy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusbuy.data.FirebaseManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var isRegisterMode by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("STUDENT") } // "STUDENT" or "TEACHER"

    // Form inputs
    var name by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("") } // Enrollment Number or Teacher ID
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedAddress by remember { mutableStateOf("Govind Guru Boys Hostel") }
    var addressDropdownExpanded by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var showResendButton by remember { mutableStateOf(false) }

    val addresses = listOf(
        "Govind Guru Boys Hostel",
        "Rani Durgawati Girls Hostel",
        "Sone Boys Hostel",
        "OBC Boys Hostel",
        "OBC Girls Hostel"
    )

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF1F2937),
        unfocusedTextColor = Color(0xFF1F2937),
        focusedLabelColor = Color(0xFF4B5563),
        unfocusedLabelColor = Color(0xFF4B5563),
        focusedBorderColor = Color(0xFF0066FF),
        unfocusedBorderColor = Color(0xFF9CA3AF),
        focusedPlaceholderColor = Color(0xFF4B5563),
        unfocusedPlaceholderColor = Color(0xFF4B5563)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0066FF), // Electric Blue
                        Color(0xFF0052CC), // Medium Blue
                        Color(0xFF1E3A8A)  // Deep Blue
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isRegisterMode) "Create Account" else "Welcome Back",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Text(
                    text = if (isRegisterMode) "Sign up to start trading items" else "Log in to access your campus store",
                    fontSize = 14.sp,
                    color = Color(0xFF4B5563),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Role Tab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                        .background(Color(0xFFF3F4F6), RoundedCornerShape(8.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val activeBg = Color.White
                    val inactiveBg = Color.Transparent
                    val activeText = Color.Black
                    val inactiveText = Color(0xFF4B5563)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selectedRole == "STUDENT") activeBg else inactiveBg, RoundedCornerShape(8.dp))
                            .clickable { selectedRole = "STUDENT"; if (!isRegisterMode) userId = "" }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Student", color = if (selectedRole == "STUDENT") activeText else inactiveText, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selectedRole == "TEACHER") activeBg else inactiveBg, RoundedCornerShape(8.dp))
                            .clickable { selectedRole = "TEACHER"; if (!isRegisterMode) userId = "" }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Teacher", color = if (selectedRole == "TEACHER") activeText else inactiveText, fontWeight = FontWeight.Bold)
                    }
                }

                // Inputs
                if (isRegisterMode) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = textFieldColors
                    )
                }

                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    label = { 
                        Text(
                            when {
                                isRegisterMode && selectedRole == "STUDENT" -> "Enrollment Number"
                                isRegisterMode -> "Teacher ID"
                                selectedRole == "STUDENT" -> "Enrollment Number or Email"
                                else -> "Teacher ID or Email"
                            }
                        ) 
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = textFieldColors
                )

                if (isRegisterMode) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("College Email ID") },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = textFieldColors
                    )

                    ExposedDropdownMenuBox(
                        expanded = addressDropdownExpanded,
                        onExpandedChange = { addressDropdownExpanded = !addressDropdownExpanded },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = selectedAddress,
                            onValueChange = {},
                            label = { Text("Select Hostel Address") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressDropdownExpanded) },
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = addressDropdownExpanded,
                            onDismissRequest = { addressDropdownExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            addresses.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption, color = Color.Black) },
                                    onClick = {
                                        selectedAddress = selectionOption
                                        addressDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    colors = textFieldColors
                )

                // Error Message
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Success Message
                successMessage?.let {
                    Text(
                        text = it,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Submit Button
                Button(
                    onClick = {
                        errorMessage = null
                        successMessage = null
                        showResendButton = false
                        if (userId.isBlank() || password.isBlank() || (isRegisterMode && (name.isBlank() || email.isBlank()))) {
                            errorMessage = "Please fill in all fields"
                            return@Button
                        }
                        if (isRegisterMode && password.length < 6) {
                            errorMessage = "Password must be at least 6 characters"
                            return@Button
                        }
                        if (!isRegisterMode && password.length < 4) {
                            errorMessage = "Password must be at least 4 characters"
                            return@Button
                        }

                        if (isRegisterMode) {
                            val cleanId = userId.trim()
                            // Enforce 10-digit ID rule
                            if (cleanId.length != 10 || !cleanId.all { it.isDigit() }) {
                                val label = if (selectedRole == "STUDENT") "Enrollment Number" else "Teacher ID"
                                errorMessage = "$label must be exactly 10 digits"
                                return@Button
                            }
                        }

                        isLoading = true
                        if (isRegisterMode) {
                            FirebaseManager.register(
                                name,
                                userId,
                                email,
                                password,
                                selectedRole,
                                selectedAddress,
                                {
                                    isLoading = false
                                    successMessage = "Registration successful! A verification link was sent to $email. Please verify your email before logging in."
                                    isRegisterMode = false
                                    name = ""
                                    password = ""
                                },
                                { error ->
                                    isLoading = false
                                    errorMessage = error
                                }
                            )
                        } else {
                            FirebaseManager.login(
                                userId,
                                password,
                                {
                                    isLoading = false
                                    onLoginSuccess()
                                },
                                { error ->
                                    isLoading = false
                                    if (error == "EMAIL_NOT_VERIFIED") {
                                        errorMessage = "Your email address is not verified. Please verify it before logging in."
                                        showResendButton = true
                                    } else {
                                        errorMessage = error
                                    }
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066FF)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (isRegisterMode) "Create Account" else "Log In",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (showResendButton) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            successMessage = null
                            FirebaseManager.resendVerificationEmail(
                                userId,
                                password,
                                {
                                    isLoading = false
                                    successMessage = "Verification email resent! Please check your inbox."
                                    showResendButton = false
                                },
                                { err ->
                                    isLoading = false
                                    errorMessage = err
                                }
                            )
                        }
                    ) {
                        Text(
                            text = "Resend Verification Email",
                            color = Color(0xFF0066FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mode Toggle Text
                Text(
                    text = if (isRegisterMode) "Already have an account? Log In" else "Don't have an account? Sign Up",
                    color = Color(0xFF0066FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable {
                            isRegisterMode = !isRegisterMode
                            errorMessage = null
                            successMessage = null
                            showResendButton = false
                            name = ""
                            userId = ""
                            email = ""
                            password = ""
                        }
                        .padding(8.dp)
                )
            }
        }
    }
}
