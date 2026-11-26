package com.example.kumbukilani.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.ui.theme.*
import java.io.File
import java.io.FileOutputStream

@Composable
fun RegisterScreen(
    onRegister: (name: String, email: String, pass: String, userType: String, photoUriString: String?) -> Unit,
    onLogin: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var firstName by remember { mutableStateOf("") }
    var surName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var userType by remember { mutableStateOf("Student") }

    var profilePhotoUri by remember { mutableStateOf<Uri?>(null) }
    var profilePhotoBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun saveProfilePhotoToInternalStorage(uri: Uri, userEmail: String): String? {
        return try {
            val dir = File(context.filesDir, "profile_photos")
            if (!dir.exists()) dir.mkdirs()
            val cleanEmail = userEmail.replace("@", "_").replace(".", "_")
            val destFile = File(dir, "profile_${cleanEmail}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(destFile).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            uri.toString()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            profilePhotoUri = uri
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        profilePhotoBitmap = bmp.asImageBitmap()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Register",
            onBack
        )

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Profile Photo Upload Avatar Box
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(UniSky)
                    .border(2.dp, UniBlue, CircleShape)
                    .clickable { photoPickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (profilePhotoBitmap != null) {
                    Image(
                        bitmap = profilePhotoBitmap!!,
                        contentDescription = "Profile Photo",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.AddAPhoto,
                            contentDescription = "Add Photo",
                            tint = UniBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                if (profilePhotoUri != null) "Change Profile Photo" else "Upload Profile Photo",
                fontSize = 10.sp,
                color = UniBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { photoPickerLauncher.launch("image/*") }
            )

            Spacer(Modifier.height(10.dp))

            if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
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

            OutlinedTextField(
                value = firstName,
                onValueChange = {
                    firstName = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("First Name", fontSize = 11.sp) }
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = surName,
                onValueChange = {
                    surName = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Surname", fontSize = 11.sp) }
            )

            Spacer(Modifier.height(8.dp))

            val mainPrefs = remember { context.getSharedPreferences("kumbukilani_prefs", Context.MODE_PRIVATE) }
            val rememberedEmails = remember {
                val list = mutableListOf("charles@gmail.com", "admin@kumbukilani.mw", "student@kumbukilani.mw")
                val hist = mainPrefs.getStringSet("historical_registered_emails", emptySet()) ?: emptySet()
                list.addAll(hist)
                list.distinct().filter { it.isNotBlank() }
            }

            val matchingEmails = remember(email) {
                if (email.isBlank()) emptyList()
                else rememberedEmails.filter { it.contains(email, ignoreCase = true) && !it.equals(email, ignoreCase = true) }
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Email Address", fontSize = 11.sp) }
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
                                        email = emailSuggestion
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

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Password", fontSize = 11.sp) },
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

            Spacer(Modifier.height(8.dp))

            // Confirm Password Field
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Confirm Password", fontSize = 11.sp) },
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle confirm password visibility"
                        )
                    }
                }
            )

            Spacer(Modifier.height(8.dp))

            SimpleDropdown(
                "User Type",
                userType,
                listOf(
                    "Student",
                    "Administrator"
                )
            ) {
                userType = it
            }

            Spacer(Modifier.height(14.dp))

            PrimaryButton(
                text = "Register Account",
                onClick = {
                    if (firstName.isBlank() || surName.isBlank()) {
                        errorMessage = "Please enter your First Name and Surname."
                    } else if (email.isBlank() || !email.contains("@")) {
                        errorMessage = "Please enter a valid Email address."
                    } else if (userType == "Administrator" && !email.trim().equals("admin@kumbukilani.mw", ignoreCase = true)) {
                        errorMessage = "Administrator registration is restricted. Only the master administrator account is permitted. Please select Student."
                        userType = "Student"
                    } else if (password.isBlank() || password.length < 4) {
                        errorMessage = "Password must be at least 4 characters long."
                    } else if (password != confirmPassword) {
                        errorMessage = "Passwords do not match. Please ensure both password fields are identical."
                    } else {
                        val fullName = "${firstName.trim()} ${surName.trim()}"
                        val photoUriStr = if (profilePhotoUri != null) {
                            saveProfilePhotoToInternalStorage(profilePhotoUri!!, email.trim())
                        } else null

                        onRegister(fullName, email.trim(), password, userType, photoUriStr)
                    }
                }
            )

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Already have an account? ",
                    fontSize = 10.sp,
                    color = TextSecondary
                )

                TextButton(
                    onClick = onLogin,
                    contentPadding = PaddingValues(0.dp)
                ) {

                    Text(
                        "Login",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = UniBlue
                    )
                }
            }
        }
    }
}
