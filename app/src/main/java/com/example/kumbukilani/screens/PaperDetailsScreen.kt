package com.example.kumbukilani.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.ui.theme.*
import com.example.kumbukilani.utils.AppSharer
import com.example.kumbukilani.utils.PaperDownloader

@Composable
fun PaperDetailsScreen(
    paper: Paper?,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onBack: () -> Unit
) {
    // "Paper Not Found / Deleted" Feedback Screen when paper is missing or deleted
    if (paper == null || paper.id == 0 || paper.isDeleted) {
        Column(
            Modifier
                .fillMaxSize()
                .background(ScreenBackground)
        ) {
            ScreenTopBar("Paper Details", onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Paper Deleted",
                    tint = ErrorRed,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Paper is Deleted / Not Found",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "This examination paper has been deleted by an administrator or is unavailable.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    text = "Return to Home Screen",
                    onClick = onBack
                )
            }
        }
        return
    }

    val context = LocalContext.current

    var isDownloaded by remember { mutableStateOf(false) }
    var isBookmarked by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var showSaveOptionsDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Paper Details",
            onBack
        )

        Column(
            Modifier.padding(14.dp)
        ) {

            // Status notification banner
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

            // Clickable Header Card to open paper
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    Modifier
                        .size(42.dp)
                        .background(
                            UniBlue,
                            RoundedCornerShape(5.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Spacer(
                    Modifier.width(10.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${paper.code} - ${paper.title}",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Click to open PDF",
                        color = UniBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(
                Modifier.height(8.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = UniBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Programme: ${paper.programme}",
                        fontSize = 10.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = UniBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Year: ${paper.year}",
                        fontSize = 10.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Folder,
                        contentDescription = null,
                        tint = UniBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Exam Type: ${paper.type}",
                        fontSize = 10.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalDivider(
                Modifier.padding(
                    vertical = 12.dp
                ),
                color = DividerBlue
            )

            Text(
                "Description",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )

            Spacer(
                Modifier.height(5.dp)
            )

            Text(
                paper.description,
                color = TextSecondary,
                fontSize = 10.sp,
                lineHeight = 15.sp
            )

            Spacer(
                Modifier.height(12.dp)
            )

            Text(
                "File",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )

            Spacer(
                Modifier.height(5.dp)
            )

            val lowerFileName = paper.fileName.lowercase()
            val (fileIcon, iconTint, fileTypeLabel) = when {
                lowerFileName.endsWith(".docx") || lowerFileName.endsWith(".doc") ->
                    Triple(Icons.Default.Description, UniBlue, "Microsoft Word Document")
                lowerFileName.endsWith(".pptx") || lowerFileName.endsWith(".ppt") ->
                    Triple(Icons.Default.Slideshow, Color(0xFFD24726), "PowerPoint Presentation")
                lowerFileName.endsWith(".xlsx") || lowerFileName.endsWith(".xls") ->
                    Triple(Icons.Default.TableChart, Color(0xFF217346), "Excel Spreadsheet")
                lowerFileName.endsWith(".png") || lowerFileName.endsWith(".jpg") || lowerFileName.endsWith(".jpeg") ->
                    Triple(Icons.Default.Image, UniBlue, "Image Document")
                lowerFileName.endsWith(".txt") || lowerFileName.endsWith(".csv") ->
                    Triple(Icons.Default.Article, UniBlue, "Text Document")
                else ->
                    Triple(Icons.Default.PictureAsPdf, ErrorRed, "PDF Document")
            }

            // Clickable File Card to open document directly in-app
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
                    .clickable(onClick = onOpen)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    fileIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(
                    Modifier.width(10.dp)
                )

                Column(
                    Modifier.weight(1f)
                ) {

                    Text(
                        paper.fileName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        "${paper.size} • $fileTypeLabel • Tap to open reader",
                        fontSize = 9.sp,
                        color = UniBlue,
                        fontWeight = FontWeight.Medium
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Open Document",
                    tint = UniBlue
                )
            }

            Spacer(
                Modifier.height(14.dp)
            )

            Text(
                "Options",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )

            Spacer(
                Modifier.height(6.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Download & Save Paper Choice Button
                    Button(
                        onClick = { showSaveOptionsDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(7.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Save / Download",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Quick Bookmark Button
                    OutlinedButton(
                        onClick = {
                            isBookmarked = !isBookmarked
                            statusMessage = if (isBookmarked) {
                                "${paper.code} saved inside App Repository!"
                            } else {
                                "${paper.code} removed from App Repository."
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, UniBlue)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = UniBlue
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isBookmarked) "In App Saved" else "Save in App",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = UniBlue
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Share Paper Button
                OutlineActionButton(
                    text = "Share Actual Paper PDF",
                    onClick = {
                        showShareDialog = true
                    },
                    icon = Icons.Default.Share
                )
            }
        }
    }

    // Save Options Modal Dialog (Choose where to save)
    if (showSaveOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showSaveOptionsDialog = false },
            title = {
                Text(
                    "Choose Save Location",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Where do you want to save ${paper.code} (${paper.fileName})?",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Button(
                        onClick = {
                            showSaveOptionsDialog = false
                            isBookmarked = true
                            statusMessage = "'${paper.code}' saved permanently inside App Repository (My Papers > Saved)!"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save inside App Permanently", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            showSaveOptionsDialog = false
                            val ok = PaperDownloader.downloadPaperToPhoneStorage(context, paper)
                            isDownloaded = ok
                            if (ok) {
                                statusMessage = "Saved '${paper.fileName}' permanently to Phone Downloads storage!"
                                onDownload()
                            } else {
                                statusMessage = "Unable to save paper to phone storage."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save to Phone Storage (Downloads)", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            showSaveOptionsDialog = false
                            isBookmarked = true
                            val ok = PaperDownloader.downloadPaperToPhoneStorage(context, paper)
                            isDownloaded = ok
                            statusMessage = "'${paper.code}' saved permanently in App AND Phone Storage Downloads!"
                            onDownload()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Both (In App & Phone Storage)", fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSaveOptionsDialog = false }) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }

    // Share Options Dialog
    if (showShareDialog) {
        val shareText = "Kumbukilani Past Paper: ${paper.code} - ${paper.title}\nProgramme: ${paper.programme}\nYear: ${paper.year} (${paper.type})\nFile: ${paper.fileName} (${paper.size})"

        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = {
                Text(
                    "Share Past Paper Document",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Share real PDF document or app installer:",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Button(
                        onClick = {
                            showShareDialog = false
                            PaperDownloader.shareActualPaperPdf(context, paper)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                    ) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Share Real PDF Paper File Anywhere", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            AppSharer.shareAppViaShareItOrApps(context)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Share App Installer via SHAREit / Apps", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share Past Paper Details")
                            context.startActivity(shareIntent)
                            statusMessage = "Opening share options..."
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Share Text Details Only", fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showShareDialog = false }
                ) {
                    Text("Close", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }
}
