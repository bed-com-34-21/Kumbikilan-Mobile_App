package com.example.kumbukilani.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.ui.theme.*

@Composable
fun LoginScreen(
    onLogin: (String, String, Boolean, (String) -> Unit) -> Unit,
    onResetPassword: (String, String, (String) -> Unit, () -> Unit) -> Unit = { _, _, _, _ -> },
    onRegister: () -> Unit,
    onForgot: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("login_remember_prefs", Context.MODE_PRIVATE) }
    val mainPrefs = remember { context.getSharedPreferences("kumbukilani_prefs", Context.MODE_PRIVATE) }

    val savedRemember = remember { prefs.getBoolean("remember_me", true) }
    val savedId = remember {
        val remId = prefs.getString("remember_id", "") ?: ""
        if (remId.isNotBlank()) remId else (mainPrefs.getString("user_email", "") ?: "")
    }
    val savedPassword = remember { prefs.getString("remember_password", "") ?: "" }

    var rememberMe by remember { mutableStateOf(savedRemember) }
    var id by remember { mutableStateOf(savedId) }
    var password by remember { mutableStateOf(if (savedRemember) savedPassword else "") }
    var passwordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    var showForgotDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Login",
            onBack
        )

        Column(
            Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            BrandLogo()

            Spacer(Modifier.height(7.dp))

            Text(
                "kumbukilani",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(Modifier.height(18.dp))

            if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = errorMessage!!,
                            color = ErrorRed,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (successMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = UniSky),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = UniBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = successMessage!!,
                            color = UniBlue,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            val rememberedEmails = remember {
                val list = mutableListOf("charles@gmail.com", "admin@kumbukilani.mw", "student@kumbukilani.mw")
                val hist = mainPrefs.getStringSet("historical_registered_emails", emptySet()) ?: emptySet()
                list.addAll(hist)
                val remId = prefs.getString("remember_id", "") ?: ""
                if (remId.isNotBlank()) list.add(remId)
                val userEmail = mainPrefs.getString("user_email", "") ?: ""
                if (userEmail.isNotBlank()) list.add(userEmail)
                list.distinct().filter { it.isNotBlank() }
            }

            val matchingEmails = remember(id) {
                if (id.isBlank()) emptyList()
                else rememberedEmails.filter { it.contains(id, ignoreCase = true) && !it.equals(id, ignoreCase = true) }
            }

            OutlinedTextField(
                value = id,
                onValueChange = {
                    id = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = {
                    Text(
                        "Email Address",
                        fontSize = 11.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null
                    )
                }
            )

            if (matchingEmails.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Column {
                        matchingEmails.forEach { emailSuggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        id = emailSuggestion
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Email,
                                    contentDescription = null,
                                    tint = UniBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = emailSuggestion,
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            HorizontalDivider(color = ScreenBackground)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = {
                    Text(
                        "Password",
                        fontSize = 11.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null
                    )
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle password visibility"
                        )
                    }
                }
            )

            Spacer(Modifier.height(4.dp))

            // Remember Me checkbox & Forgot Password link
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { rememberMe = !rememberMe }
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(checkedColor = UniBlue)
                    )
                    Text(
                        "Remember Me",
                        fontSize = 10.sp,
                        color = TextPrimary
                    )
                }

                TextButton(
                    onClick = {
                        showForgotDialog = true
                        onForgot()
                    }
                ) {
                    Text(
                        "Forgot Password?",
                        fontSize = 10.sp,
                        color = UniBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            PrimaryButton(
                text = "Login",
                onClick = {
                    if (id.isBlank()) {
                        errorMessage = "Please enter your email address."
                    } else if (password.isBlank()) {
                        errorMessage = "Please enter your password."
                    } else {
                        errorMessage = null

                        // Save remember me credentials if checked
                        prefs.edit().apply {
                            putBoolean("remember_me", rememberMe)
                            if (rememberMe) {
                                putString("remember_id", id.trim())
                                putString("remember_password", password)
                            } else {
                                remove("remember_id")
                                remove("remember_password")
                            }
                            apply()
                        }

                        onLogin(id.trim(), password, rememberMe) { err ->
                            errorMessage = err
                        }
                    }
                }
            )

            Spacer(Modifier.height(9.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Don't have an account? ",
                    fontSize = 10.sp,
                    color = TextSecondary
                )

                TextButton(
                    onClick = onRegister,
                    contentPadding = PaddingValues(0.dp)
                ) {

                    Text(
                        "Register",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UniBlue
                    )
                }
            }
        }
    }

    // Direct New Password Reset Dialog
    if (showForgotDialog) {
        var resetId by remember { mutableStateOf(id) }
        var newPassword by remember { mutableStateOf("") }
        var confirmNewPassword by remember { mutableStateOf("") }
        var newPasswordVisible by remember { mutableStateOf(false) }

        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = {
                Text(
                    "Reset Password",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Enter your account details and new password below:",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    if (dialogError != null) {
                        Text(
                            dialogError!!,
                            color = ErrorRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedTextField(
                        value = resetId,
                        onValueChange = {
                            resetId = it
                            dialogError = null
                        },
                        label = { Text("Email Address or Student Number", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            dialogError = null
                        },
                        label = { Text("New Password", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                Icon(
                                    if (newPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        }
                    )

                    OutlinedTextField(
                        value = confirmNewPassword,
                        onValueChange = {
                            confirmNewPassword = it
                            dialogError = null
                        },
                        label = { Text("Confirm New Password", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resetId.isBlank()) {
                            dialogError = "Please enter your Email or Student Number."
                        } else if (newPassword.isBlank() || newPassword.length < 4) {
                            dialogError = "New password must be at least 4 characters long."
                        } else if (newPassword != confirmNewPassword) {
                            dialogError = "New passwords do not match."
                        } else {
                            onResetPassword(resetId.trim(), newPassword, { err ->
                                dialogError = err
                            }) {
                                id = resetId.trim()
                                password = newPassword
                                showForgotDialog = false
                                successMessage = "Password reset successfully! You can now log in."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                ) {
                    Text("Reset & Save Password", fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showForgotDialog = false }
                ) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }
}
