package com.example.kumbukilani.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.ui.theme.*
import com.example.kumbukilani.utils.AppSharer
import com.example.kumbukilani.utils.PaperDownloader
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    paper: Paper,
    onBack: () -> Unit,
    onMissing: () -> Unit
) {
    val context = LocalContext.current

    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var isDownloaded by remember { mutableStateOf(false) }
    var isBookmarked by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFE9EEF3))
    ) {

        TopAppBar(

            title = {
                Text(
                    paper.fileName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            },

            navigationIcon = {

                IconButton(
                    onClick = onBack
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            },

            actions = {

                IconButton(
                    onClick = {
                        val ok = PaperDownloader.downloadPaperToPhoneStorage(context, paper)
                        isDownloaded = ok
                        statusMessage = if (ok) {
                            "Downloaded ${paper.fileName} to Downloads folder!"
                        } else {
                            "Unable to download paper to storage."
                        }
                    }
                ) {

                    Icon(
                        if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                        contentDescription = "Download",
                        tint = Color.White
                    )
                }

                Box {
                    IconButton(
                        onClick = { showMoreMenu = true }
                    ) {

                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isBookmarked) "Remove Bookmark" else "Bookmark Paper", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                isBookmarked = !isBookmarked
                                statusMessage = if (isBookmarked) "${paper.code} bookmarked!" else "Bookmark removed."
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Zoom In (+25%)", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.ZoomIn, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                if (zoomScale < 2.0f) {
                                    zoomScale += 0.25f
                                    statusMessage = "Zoom level: ${(zoomScale * 100).toInt()}%"
                                }
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Zoom Out (-25%)", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.ZoomOut, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                if (zoomScale > 0.75f) {
                                    zoomScale -= 0.25f
                                    statusMessage = "Zoom level: ${(zoomScale * 100).toInt()}%"
                                }
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Reset Zoom (100%)", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                zoomScale = 1.0f
                                statusMessage = "Zoom reset to 100%"
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Open in Native Office App", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.OpenInNew, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                openDocumentInExternalApp(context, paper)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Share Actual Document Paper", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                PaperDownloader.shareActualPaperPdf(context, paper)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Paper Information", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                showInfoDialog = true
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Report Missing / Corrupted Page", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.ReportProblem, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                onMissing()
                            }
                        )
                    }
                }
            },

            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = UniBlue
            )
        )

        // Status Banner
        if (statusMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = UniSky),
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = UniBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = statusMessage!!,
                        color = UniBlue,
                        fontSize = 10.sp,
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

        // In-App Document Content Viewer
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(9.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                    }
                    .background(Color.White)
                    .border(
                        1.dp,
                        DividerBlue
                    )
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Zoom: ${(zoomScale * 100).toInt()}%",
                        fontSize = 8.sp,
                        color = UniBlue,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "In-App Document Reader",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = UniBlue
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Render uploaded document (PDF, Word, PowerPoint, Excel, Text, Image) directly inside the app
                UniversalDocumentReaderView(
                    paper = paper,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))

                // Authentic In-App Document View Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = UniSky),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, UniBlue)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = UniBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    paper.fileName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    "${paper.size} • Document Opened In-App",
                                    fontSize = 10.sp,
                                    color = UniBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Course Code: ${paper.code} | Title: ${paper.title}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            "Programme: ${paper.programme} (${paper.year} ${paper.type})",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Paper Options Footer Bar
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C2D4A))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "Paper Options",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Open Native Office App
                PdfToolVertical(
                    text = "Open Native Office App",
                    icon = Icons.Default.OpenInNew,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        openDocumentInExternalApp(context, paper)
                    }
                )

                // Download Paper
                PdfToolVertical(
                    text = if (isDownloaded) "Downloaded" else "Download Paper",
                    icon = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val ok = PaperDownloader.downloadPaperToPhoneStorage(context, paper)
                        isDownloaded = ok
                        statusMessage = if (ok) "Downloaded ${paper.fileName} successfully!" else "Failed to download paper."
                    }
                )

                // Share Paper
                PdfToolVertical(
                    text = "Share Paper",
                    icon = Icons.Default.Share,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        showShareDialog = true
                    }
                )
            }
        }
    }

    // Share Options Dialog
    if (showShareDialog) {
        val shareText = "Reading Past Paper: ${paper.code} - ${paper.title} (${paper.year} ${paper.type})\nFile: ${paper.fileName} (${paper.size})"

        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = {
                Text(
                    "Share Past Paper",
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
                        "Share current paper document:",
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
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share Actual Paper File Anywhere", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share Paper Details")
                            context.startActivity(shareIntent)
                            statusMessage = "Opening share options..."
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

    // Paper Info Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    "Paper Information",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Course Code: ${paper.code}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Title: ${paper.title}", fontSize = 11.sp, color = TextPrimary)
                    Text("Programme: ${paper.programme}", fontSize = 11.sp, color = TextSecondary)
                    Text("Academic Year: ${paper.year}", fontSize = 11.sp, color = TextSecondary)
                    Text("Exam Type: ${paper.type}", fontSize = 11.sp, color = TextSecondary)
                    Text("File Name: ${paper.fileName}", fontSize = 11.sp, color = TextSecondary)
                    Text("File Size: ${paper.size}", fontSize = 11.sp, color = TextSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                ) {
                    Text("OK", fontSize = 11.sp)
                }
            }
        )
    }
}

fun openDocumentInExternalApp(context: Context, paper: Paper) {
    try {
        val fileName = paper.fileName
        val lower = fileName.lowercase()
        val mimeType = when {
            lower.endsWith(".docx") -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            lower.endsWith(".doc") -> "application/msword"
            lower.endsWith(".pptx") -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            lower.endsWith(".ppt") -> "application/vnd.ms-powerpoint"
            lower.endsWith(".xlsx") -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            lower.endsWith(".xls") -> "application/vnd.ms-excel"
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".txt") -> "text/plain"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            else -> "*/*"
        }

        val cacheDir = File(context.cacheDir, "opened_documents")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val targetFile = File(cacheDir, fileName)

        var hasFile = false

        if (!paper.pdfUriString.isNullOrBlank()) {
            try {
                val sourceUri = Uri.parse(paper.pdfUriString)
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                    hasFile = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!hasFile) {
            targetFile.writeText("KUMBUKILANI PAST PAPER DOCUMENT\n\nCourse Code: ${paper.code}\nTitle: ${paper.title}\nProgramme: ${paper.programme}\nYear: ${paper.year}\n\nDescription: ${paper.description}")
            hasFile = true
        }

        val contentUri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            targetFile
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(intent, "Open $fileName in Native Office App...")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Unable to launch Office app: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun UniversalDocumentReaderView(
    paper: Paper,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriString = paper.pdfUriString ?: ""
    val fileName = paper.fileName
    val lowerName = fileName.lowercase()

    val isImage = lowerName.endsWith(".png") || lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".webp") || lowerName.endsWith(".gif")
    val isText = lowerName.endsWith(".txt") || lowerName.endsWith(".csv") || lowerName.endsWith(".rtf") || lowerName.endsWith(".json") || lowerName.endsWith(".md")
    val isWord = lowerName.endsWith(".docx") || lowerName.endsWith(".doc")
    val isPowerPoint = lowerName.endsWith(".pptx") || lowerName.endsWith(".ppt")
    val isExcel = lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls")

    var imageBitmap by remember(uriString) { mutableStateOf<Bitmap?>(null) }
    var textContent by remember(uriString) { mutableStateOf<String?>(null) }

    LaunchedEffect(uriString) {
        if (uriString.isNotBlank()) {
            try {
                val uri = Uri.parse(uriString)
                if (isImage) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        imageBitmap = BitmapFactory.decodeStream(stream)
                    }
                } else if (isText) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        textContent = stream.bufferedReader().use { it.readText() }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    when {
        isImage && imageBitmap != null -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, UniBlue)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        "Image Document Reader ($fileName)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = UniBlue
                    )
                    Spacer(Modifier.height(8.dp))
                    Image(
                        bitmap = imageBitmap!!.asImageBitmap(),
                        contentDescription = fileName,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        isText && !textContent.isNullOrBlank() -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, UniBlue)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Text Document Reader ($fileName)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = UniBlue
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = DividerBlue)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = textContent!!,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        isWord || isPowerPoint || isExcel -> {
            val docType = when {
                isWord -> "Microsoft Word Document (.docx)"
                isPowerPoint -> "PowerPoint Presentation (.pptx)"
                else -> "Excel Spreadsheet (.xlsx)"
            }
            val docIcon = when {
                isWord -> Icons.Default.Description
                isPowerPoint -> Icons.Default.Slideshow
                else -> Icons.Default.TableChart
            }

            Card(
                modifier = modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UniSky),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, UniBlue)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            docIcon,
                            contentDescription = null,
                            tint = UniBlue,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                fileName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                docType,
                                fontSize = 10.sp,
                                color = UniBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "In-App Office Reader Mode Active. You can view paper details, download, share, or launch in native Office app.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = {
                            openDocumentInExternalApp(context, paper)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = UniBlue),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open File in Native Office App (Word / PowerPoint / Excel)", fontSize = 11.sp)
                    }
                }
            }
        }

        else -> {
            RealPdfRendererView(
                paper = paper,
                uriString = uriString,
                modifier = modifier
            )
        }
    }
}

@Composable
fun FormattedPdfDocumentView(
    paper: Paper,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, UniBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "PDF PAST EXAMINATION PAPER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                }

                Text(
                    "${paper.code} (${paper.year})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = UniBlue
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = DividerBlue)
            Spacer(Modifier.height(10.dp))

            Text(
                "Course: ${paper.code} - ${paper.title}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                "Programme: ${paper.programme} | Exam Type: ${paper.type}",
                fontSize = 10.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = ScreenBackground)
            Spacer(Modifier.height(12.dp))

            Text(
                text = paper.description,
                fontSize = 11.sp,
                color = TextPrimary,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun RealPdfRendererView(
    paper: Paper,
    uriString: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmaps by remember(uriString) { mutableStateOf<List<Bitmap>>(emptyList()) }

    LaunchedEffect(uriString) {
        if (uriString.isNotBlank()) {
            try {
                val uri = Uri.parse(uriString)
                val pfd: ParcelFileDescriptor? = context.contentResolver.openFileDescriptor(uri, "r")
                if (pfd != null) {
                    val renderer = PdfRenderer(pfd)
                    val list = mutableListOf<Bitmap>()
                    for (i in 0 until renderer.pageCount) {
                        val page = renderer.openPage(i)
                        val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()
                        list.add(bitmap)
                    }
                    renderer.close()
                    pfd.close()
                    bitmaps = list
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    if (bitmaps.isNotEmpty()) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            bitmaps.forEachIndexed { index, bitmap ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, DividerBlue)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Page ${index + 1} of ${bitmaps.size}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = UniBlue
                            )
                        }
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "PDF Page ${index + 1}",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    } else {
        FormattedPdfDocumentView(
            paper = paper,
            modifier = modifier
        )
    }
}

@Composable
private fun PdfToolVertical(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {

    Surface(
        onClick = onClick,
        enabled = enabled,
        color = Color.Transparent,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 4.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = if (enabled) Color.White else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.4f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
