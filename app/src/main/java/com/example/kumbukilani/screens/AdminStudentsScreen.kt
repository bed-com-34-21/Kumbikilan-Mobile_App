package com.example.kumbukilani.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.model.User
import com.example.kumbukilani.ui.theme.*

@Composable
fun AdminStudentsScreen(
    registeredUsers: List<User>,
    onDeleteUser: (User) -> Unit = {},
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var userToDelete by remember { mutableStateOf<User?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val filteredUsers = registeredUsers.filter { user ->
        query.isBlank() ||
                user.name.contains(query, ignoreCase = true) ||
                user.email.contains(query, ignoreCase = true) ||
                user.studentNumber.contains(query, ignoreCase = true) ||
                user.role.contains(query, ignoreCase = true)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        ScreenTopBar(
            "Registered Students / Admins (${registeredUsers.size})",
            onBack
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {

            if (statusMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = UniSky),
                    shape = RoundedCornerShape(6.dp)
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
                            Icon(Icons.Default.Close, contentDescription = null, tint = UniBlue)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search account by name, email, or Reg ID...", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                singleLine = true,
                shape = RoundedCornerShape(6.dp)
            )

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (filteredUsers.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "No registered students or user accounts found.",
                            modifier = Modifier.padding(14.dp),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    filteredUsers.forEach { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(
                                            if (user.isAdmin) UniBlue else UniSky,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (user.isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                        contentDescription = null,
                                        tint = if (user.isAdmin) Color.White else UniBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            user.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )

                                        Spacer(Modifier.width(6.dp))

                                        Surface(
                                            color = if (user.isAdmin) UniBlue else UniSky,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                user.role,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (user.isAdmin) Color.White else UniBlue,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(2.dp))

                                    Text(
                                        if (user.isAdmin) "Admin ID: ${user.studentNumber}" else "Student Reg ID: ${user.studentNumber}",
                                        fontSize = 10.sp,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium
                                    )

                                    Text(
                                        "Email: ${user.email}",
                                        fontSize = 9.sp,
                                        color = TextSecondary
                                    )
                                }

                                IconButton(
                                    onClick = { userToDelete = user }
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete Account",
                                        tint = ErrorRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Account Confirmation Dialog
    if (userToDelete != null) {
        val target = userToDelete!!
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = {
                Text(
                    "Delete Registered Account",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    "Are you sure you want to delete ${target.name}'s account (${target.email})? This user will no longer be able to log in.",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target)
                        statusMessage = "Account '${target.name}' deleted successfully!"
                        userToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Delete Account", fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }
}
