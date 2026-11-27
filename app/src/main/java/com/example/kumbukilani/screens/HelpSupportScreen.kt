package com.example.kumbukilani.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.PrimaryButton
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.model.Feedback
import com.example.kumbukilani.model.User
import com.example.kumbukilani.ui.theme.*
import com.example.kumbukilani.utils.AppSharer

@Composable
fun HelpSupportScreen(
    currentUser: User = User(),
    onSubmitFeedback: (Feedback) -> Unit = {},
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedFaqIndex by remember { mutableStateOf<Int?>(null) }

    var feedbackSubject by remember { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf("") }
    var feedbackSubmitted by remember { mutableStateOf(false) }

    val faqs = remember {
        listOf(
            "How do I view or download past papers?" to "Navigate to Search or My Papers screen, tap on any paper from the list, and select 'Open PDF' or 'Download' to access the file.",
            "How can I filter papers by year or course?" to "Tap 'Filter Screen' from the home menu or search bar to select your specific programme, academic year, semester, or examination type.",
            "What if a paper PDF is missing or broken?" to "Open the paper details page and click 'Report Issue' or send a quick message through the support form below so administrators can upload a working copy.",
            "How do I edit my profile or password?" to "Go to Profile screen, tap 'Edit Profile' to change your personal details or 'Change Password' to update your login credentials.",
            "Who can access Administrator feature?" to "Administrator rights are assigned during registration by selecting 'Administrator' or granted by school IT admins to upload and manage papers."
        )
    }

    Scaffold(
        topBar = {
            ScreenTopBar(
                title = "Help & Support",
                onBack = onBack
            )
        },
        containerColor = ScreenBackground
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            // Header card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UniBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.SupportAgent,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "How can we help you?",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                "Search help topics or send feedback to admin",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search help articles...",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = UniBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Contact Channels
            Text(
                "Contact Channels",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SupportChannelCard(
                    icon = Icons.Default.Email,
                    title = "Email Us",
                    subtitle = "support@kumbukilani.mw",
                    modifier = Modifier.weight(1f)
                )

                SupportChannelCard(
                    icon = Icons.Default.Phone,
                    title = "Helpline",
                    subtitle = "+265 888 123 456",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val context = LocalContext.current

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        AppSharer.shareAppViaShareItOrApps(context)
                    },
                colors = CardDefaults.cardColors(containerColor = UniSky),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = null,
                        tint = UniBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Share App APK via SHAREit / Apps",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = UniBlue
                        )
                        Text(
                            "Send app directly to other students' phones via SHAREit or Bluetooth",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = UniBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // FAQ Section
            Text(
                "Frequently Asked Questions",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            val filteredFaqs = remember(searchQuery) {
                if (searchQuery.isBlank()) {
                    faqs
                } else {
                    faqs.filter {
                        it.first.contains(searchQuery, ignoreCase = true) ||
                                it.second.contains(searchQuery, ignoreCase = true)
                    }
                }
            }

            if (filteredFaqs.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "No matching help topics found.",
                        modifier = Modifier.padding(14.dp),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            } else {
                filteredFaqs.forEachIndexed { index, faq ->
                    val isExpanded = expandedFaqIndex == index

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                expandedFaqIndex = if (isExpanded) null else index
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Help,
                                    contentDescription = null,
                                    tint = UniBlue,
                                    modifier = Modifier.size(18.dp)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    faq.first,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )

                                Icon(
                                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = ScreenBackground)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        faq.second,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Feedback/Inquiry Form to Administrator
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Send Feedback / Request to Admin",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )

                    Text(
                        "Send a message or request directly to system administrators.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (feedbackSubmitted) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(UniSky, RoundedCornerShape(6.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Thank you! Your feedback has been sent to the Administrator successfully.",
                                fontSize = 11.sp,
                                color = UniBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(
                            onClick = {
                                feedbackSubmitted = false
                                feedbackSubject = ""
                                feedbackMessage = ""
                            }
                        ) {
                            Text("Send another message", fontSize = 11.sp, color = UniBlue)
                        }
                    } else {
                        OutlinedTextField(
                            value = feedbackSubject,
                            onValueChange = { feedbackSubject = it },
                            label = { Text("Subject", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(6.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = feedbackMessage,
                            onValueChange = { feedbackMessage = it },
                            label = { Text("Feedback / Message Content", fontSize = 11.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            shape = RoundedCornerShape(6.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PrimaryButton(
                            text = "Submit Feedback to Administrator",
                            onClick = {
                                if (feedbackSubject.isNotBlank() && feedbackMessage.isNotBlank()) {
                                    val newFeedback = Feedback(
                                        id = (System.currentTimeMillis() % 10000).toInt(),
                                        studentName = currentUser.name,
                                        studentEmail = currentUser.email,
                                        subject = feedbackSubject.trim(),
                                        message = feedbackMessage.trim(),
                                        timestamp = "Today"
                                    )
                                    onSubmitFeedback(newFeedback)
                                    feedbackSubmitted = true
                                }
                            },
                            icon = Icons.AutoMirrored.Filled.Send
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // App details
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Kumbukilani Past Papers Portal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                    Text(
                        "Version 1.0.0 • Academic Repository",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportChannelCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, UniSky)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = UniBlue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                subtitle,
                fontSize = 9.sp,
                color = TextSecondary
            )
        }
    }
}
