package com.example.kumbukilani.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.kumbukilani.components.*
import com.example.kumbukilani.model.User
import com.example.kumbukilani.ui.theme.*
import com.example.kumbukilani.utils.AppSharer
import com.example.kumbukilani.utils.CloudPaperRepository
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileScreen(
    currentUser: User = User(),
    onUpdateUser: (User) -> Unit = {},
    onBack: () -> Unit,
    onHome: () -> Unit,
    onPapers: () -> Unit,
    onProfile: () -> Unit,
    onManage: () -> Unit,
    showAdminAction: Boolean,
    onHelpSupport: () -> Unit = {},
    onLogout: () -> Unit = {},
    onAdminStudents: () -> Unit = {},
    onNotifications: () -> Unit = {}
) {
    val context = LocalContext.current

    var name by remember(currentUser) { mutableStateOf(currentUser.name) }
    var email by remember(currentUser) { mutableStateOf(currentUser.email) }
    var studentNumber by remember(currentUser) { mutableStateOf(currentUser.studentNumber) }
    var role by remember(currentUser) { mutableStateOf(currentUser.role) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showPhotoViewerDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Edit Profile States
    var editName by remember { mutableStateOf(currentUser.name) }
    var editEmail by remember { mutableStateOf(currentUser.email) }
    var editRegNum by remember { mutableStateOf(currentUser.studentNumber) }

    // Change Password States
    var currentPasswordInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmNewPasswordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var profileBitmap by remember(currentUser.photoUriString) {
        mutableStateOf<ImageBitmap?>(null)
    }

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
            val savedUri = saveProfilePhotoToInternalStorage(uri, currentUser.email)
            if (savedUri != null) {
                val updatedUser = currentUser.copy(photoUriString = savedUri)
                onUpdateUser(updatedUser)
                statusMessage = "Profile photo updated successfully!"
            }
        }
    }

    LaunchedEffect(currentUser.photoUriString) {
        if (!currentUser.photoUriString.isNullOrBlank()) {
            try {
                val uriStr = currentUser.photoUriString
                var bmp: Bitmap? = null
                if (uriStr.startsWith("content://") || uriStr.startsWith("file://")) {
                    val uri = Uri.parse(uriStr)
                    try {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            bmp = BitmapFactory.decodeStream(stream)
                        }
                    } catch (_: Exception) {}
                    if (bmp == null && uri.path != null) {
                        bmp = BitmapFactory.decodeFile(uri.path)
                    }
                } else {
                    bmp = BitmapFactory.decodeFile(uriStr)
                }
                val finalBmp = bmp
                if (finalBmp != null) {
                    profileBitmap = finalBmp.asImageBitmap()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            profileBitmap = null
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Profile",
            onBack
        )

        Column(
            Modifier.padding(14.dp)
        ) {

            if (statusMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = UniSky),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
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
                            text = statusMessage!!,
                            color = UniBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { statusMessage = null },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = UniBlue
                            )
                        }
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        RoundedCornerShape(7.dp)
                    )
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(UniSky, CircleShape)
                        .clickable { showPhotoViewerDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (profileBitmap != null) {
                        Image(
                            bitmap = profileBitmap!!,
                            contentDescription = "Profile Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = UniBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(UniBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = "View or change photo",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        role,
                        color = TextSecondary,
                        fontSize = 9.sp
                    )

                    Text(
                        "Tap photo to view or edit",
                        color = UniBlue,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(
                Modifier.height(8.dp)
            )

            ProfileInfo(
                Icons.Default.Badge,
                if (showAdminAction || currentUser.isAdmin) "Admin Number / ID" else "Student Number",
                studentNumber
            )

            ProfileInfo(
                Icons.Default.Email,
                "Email",
                email
            )

            Spacer(
                Modifier.height(7.dp)
            )

            ProfileAction(
                "Edit Profile",
                Icons.Default.Edit,
                onClick = {
                    editName = currentUser.name
                    editEmail = currentUser.email
                    editRegNum = currentUser.studentNumber
                    showEditProfileDialog = true
                }
            )

            ProfileAction(
                "Change Password",
                Icons.Default.LockReset,
                onClick = { showChangePasswordDialog = true }
            )

            ProfileAction(
                "Help & Support",
                Icons.Default.HelpOutline,
                onClick = onHelpSupport
            )

            ProfileAction(
                "Notifications",
                Icons.Default.Notifications,
                onClick = onNotifications
            )

            if (showAdminAction) {

                ProfileAction(
                    "Manage Papers",
                    Icons.Default.AdminPanelSettings,
                    onManage
                )

                ProfileAction(
                    "View Registered Students",
                    Icons.Default.Groups,
                    onClick = onAdminStudents
                )
            }

            ProfileAction(
                "Share App via SHAREit / Apps",
                Icons.Default.Share,
                onClick = { AppSharer.shareAppViaShareItOrApps(context) }
            )

            ProfileAction(
                "Logout",
                Icons.Default.Logout,
                onClick = onLogout,
                danger = true
            )
        }

        Spacer(
            Modifier.weight(1f)
        )

        AppBottomBar(
            "profile",
            onHome,
            onPapers,
            onProfile
        )
    }

    // Photo Viewer / Change Photo Dialog
    if (showPhotoViewerDialog) {
        Dialog(
            onDismissRequest = { showPhotoViewerDialog = false }
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Profile Photo",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        IconButton(
                            onClick = { showPhotoViewerDialog = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(UniSky),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                bitmap = profileBitmap!!,
                                contentDescription = "Enlarged Profile Photo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = UniBlue,
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "No profile photo uploaded",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch("image/*")
                                showPhotoViewerDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                        ) {
                            Icon(
                                Icons.Default.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (profileBitmap != null) "Change Photo" else "Upload Photo",
                                fontSize = 11.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { showPhotoViewerDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Close", fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text(
                    "Edit Profile Information",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                photoPickerLauncher.launch("image/*")
                            }
                            .background(UniSky, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileBitmap != null) {
                                Image(
                                    bitmap = profileBitmap!!,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = UniBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (profileBitmap != null) "Change Profile Photo" else "Upload Profile Photo",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = UniBlue
                            )
                            Text(
                                text = "Tap to select photo from gallery",
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("Email Address", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editRegNum,
                        onValueChange = { editRegNum = it },
                        label = { Text("Registration Number", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank() && editEmail.isNotBlank()) {
                            name = editName.trim()
                            email = editEmail.trim()
                            studentNumber = editRegNum.trim()

                            val updatedUser = currentUser.copy(
                                name = name,
                                email = email,
                                studentNumber = studentNumber
                            )
                            onUpdateUser(updatedUser)
                            statusMessage = "Profile updated successfully!"
                            showEditProfileDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                ) {
                    Text("Save Changes", fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditProfileDialog = false }
                ) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }

    // Change Password Dialog
    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showChangePasswordDialog = false
                passwordError = null
            },
            title = {
                Text(
                    "Change Password",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (passwordError != null) {
                        Text(
                            passwordError!!,
                            color = ErrorRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    OutlinedTextField(
                        value = currentPasswordInput,
                        onValueChange = {
                            currentPasswordInput = it
                            passwordError = null
                        },
                        label = { Text("Current Password", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )

                    OutlinedTextField(
                        value = newPasswordInput,
                        onValueChange = {
                            newPasswordInput = it
                            passwordError = null
                        },
                        label = { Text("New Password", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )

                    OutlinedTextField(
                        value = confirmNewPasswordInput,
                        onValueChange = {
                            confirmNewPasswordInput = it
                            passwordError = null
                        },
                        label = { Text("Confirm New Password", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentPasswordInput != currentUser.password) {
                            passwordError = "Incorrect current password."
                        } else if (newPasswordInput.isBlank() || newPasswordInput.length < 4) {
                            passwordError = "New password must be at least 4 characters long."
                        } else if (newPasswordInput != confirmNewPasswordInput) {
                            passwordError = "New passwords do not match."
                        } else {
                            val updatedUser = currentUser.copy(password = newPasswordInput)
                            onUpdateUser(updatedUser)
                            statusMessage = "Password changed successfully!"
                            showChangePasswordDialog = false
                            currentPasswordInput = ""
                            newPasswordInput = ""
                            confirmNewPasswordInput = ""
                            passwordError = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                ) {
                    Text("Update Password", fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showChangePasswordDialog = false
                        passwordError = null
                    }
                ) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun ProfileInfo(
    icon: ImageVector,
    label: String,
    value: String
) {

    Row(
        Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(6.dp)
            )
            .padding(10.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            icon,
            contentDescription = null,
            tint = UniBlue,
            modifier = Modifier.size(20.dp)
        )

        Spacer(
            Modifier.width(10.dp)
        )

        Column {

            Text(
                label,
                fontSize = 9.sp,
                color = TextSecondary
            )

            Text(
                value,
                fontSize = 11.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProfileAction(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    danger: Boolean = false
) {

    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {

        Row(
            Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = if (danger) ErrorRed else UniBlue,
                modifier = Modifier.size(20.dp)
            )

            Spacer(
                Modifier.width(10.dp)
            )

            Text(
                text,
                color = if (danger) ErrorRed else TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
