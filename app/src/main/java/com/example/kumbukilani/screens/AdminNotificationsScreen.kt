package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.PrimaryButton
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.model.Feedback
import com.example.kumbukilani.ui.theme.*

@Composable
fun AdminNotificationsScreen(
    feedbackList: List<Feedback>,
    onReplyFeedback: (Feedback, String) -> Unit = { _, _ -> },
    onClearAll: () -> Unit = {},
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFeedbackForReply by remember { mutableStateOf<Feedback?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val filteredList = feedbackList.filter { fb ->
        query.isBlank() ||
                fb.studentName.contains(query, ignoreCase = true) ||
                fb.studentEmail.contains(query, ignoreCase = true) ||
                fb.subject.contains(query, ignoreCase = true) ||
                fb.message.contains(query, ignoreCase = true)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        ScreenTopBar(
            "Student Inquiries (${feedbackList.size})",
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
                        .padding(bottom = 8.dp),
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
                            text = statusMessage!!,
                            color = UniBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { statusMessage = null },
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = UniBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Header summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UniBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Student Inquiry Center",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "${feedbackList.size} inquiries received",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    if (feedbackList.isNotEmpty()) {
                        TextButton(
                            onClick = onClearAll
                        ) {
                            Text("Clear All", fontSize = 10.sp, color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search by student name, subject, or message...", fontSize = 11.sp) },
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
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (filteredList.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = UniBlue,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No Student Inquiries Found",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                "Feedback submitted by students from the Help & Support screen will appear here for administrator response.",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    filteredList.forEach { fb ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(UniSky, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = UniBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            fb.studentName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            fb.studentEmail,
                                            fontSize = 9.sp,
                                            color = TextSecondary
                                        )
                                    }

                                    Surface(
                                        color = if (fb.isReplied) UniSky else Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            if (fb.isReplied) "Replied" else "Pending",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (fb.isReplied) UniBlue else Color(0xFFE65100),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = ScreenBackground)
                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Subject: ${fb.subject}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UniBlue
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    fb.message,
                                    fontSize = 10.sp,
                                    color = TextPrimary,
                                    lineHeight = 15.sp
                                )

                                if (fb.isReplied && !fb.adminReply.isNullOrBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = UniSky),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(
                                                "Admin Reply (${fb.replyTimestamp}):",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = UniBlue
                                            )
                                            Text(
                                                fb.adminReply,
                                                fontSize = 10.sp,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = { selectedFeedbackForReply = fb },
                                        colors = ButtonDefaults.buttonColors(containerColor = UniBlue),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Reply,
                                            contentDescription = "Reply",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            if (fb.isReplied) "Update Reply" else "Reply to Student",
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Admin Reply Dialog
    if (selectedFeedbackForReply != null) {
        var replyText by remember { mutableStateOf(selectedFeedbackForReply?.adminReply ?: "") }

        AlertDialog(
            onDismissRequest = { selectedFeedbackForReply = null },
            title = {
                Text(
                    "Reply to ${selectedFeedbackForReply?.studentName}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Subject: ${selectedFeedbackForReply?.subject}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = UniBlue
                    )

                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Write response message to student...", fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onReplyFeedback(selectedFeedbackForReply!!, replyText.trim())
                            statusMessage = "Response sent to ${selectedFeedbackForReply?.studentName}!"
                            selectedFeedbackForReply = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                ) {
                    Text("Send Reply", fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedFeedbackForReply = null }
                ) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }
}
