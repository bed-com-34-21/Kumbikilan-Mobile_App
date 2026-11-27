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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.model.Feedback
import com.example.kumbukilani.model.User
import com.example.kumbukilani.ui.theme.*

@Composable
fun StudentNotificationsScreen(
    currentUser: User,
    feedbackList: List<Feedback>,
    onBack: () -> Unit
) {
    // Filter feedback submitted by current student
    val studentFeedback = feedbackList.filter {
        it.studentEmail.equals(currentUser.email, ignoreCase = true) ||
                it.studentName.equals(currentUser.name, ignoreCase = true)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        ScreenTopBar(
            "My Notifications (${studentFeedback.size})",
            onBack
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Header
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

                    Column {
                        Text(
                            "Admin Responses & Notifications",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "Replies from Administrators regarding your inquiries",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (studentFeedback.isEmpty()) {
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
                                "No Notifications Yet",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                "When you submit feedback or questions from Help & Support, Administrator replies will appear here.",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    studentFeedback.forEach { fb ->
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
                                    Icon(
                                        Icons.Default.QuestionAnswer,
                                        contentDescription = null,
                                        tint = UniBlue,
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text(
                                        "Subject: ${fb.subject}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Surface(
                                        color = if (fb.isReplied) UniSky else Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            if (fb.isReplied) "Replied / Resolved" else "Pending Response",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (fb.isReplied) UniBlue else Color(0xFFE65100),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    "Your Message: ${fb.message}",
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    lineHeight = 14.sp
                                )

                                Spacer(Modifier.height(8.dp))

                                // Admin reply box
                                if (fb.isReplied && !fb.adminReply.isNullOrBlank()) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = UniSky),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.AdminPanelSettings,
                                                        contentDescription = null,
                                                        tint = UniBlue,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        "Administrator Response",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = UniBlue
                                                    )
                                                }

                                                Text(
                                                    fb.replyTimestamp ?: "Recently",
                                                    fontSize = 8.sp,
                                                    color = TextSecondary
                                                )
                                            }

                                            Spacer(Modifier.height(4.dp))

                                            Text(
                                                fb.adminReply,
                                                fontSize = 10.sp,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Medium,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        "Administrator is reviewing your message.",
                                        fontSize = 9.sp,
                                        color = TextSecondary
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
