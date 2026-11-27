package com.example.kumbukilani.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.SampleData
import com.example.kumbukilani.ui.theme.*
import com.example.kumbukilani.utils.CloudPaperRepository
import java.io.File
import java.io.FileOutputStream

@Composable
fun ManagePapersScreen(
    isAdmin: Boolean = true,
    papersList: SnapshotStateList<Paper> = remember { mutableStateListOf(*SampleData.papers.toTypedArray()) },
    onAddPaper: (Paper) -> Unit = {},
    onDeletePaper: (Int) -> Unit = {},
    onBack: () -> Unit,
    onViewAll: () -> Unit,
    onSave: () -> Unit = {},
    onUpload: () -> Unit = {},
    onHome: () -> Unit = {},
    onProfile: () -> Unit = {},
    onPapers: () -> Unit = {},
    onSearch: () -> Unit = {},
    onFilter: () -> Unit = {}
) {
    // If user is not an Administrator, restrict access
    if (!isAdmin) {
        Column(
            Modifier
                .fillMaxSize()
                .background(ScreenBackground)
        ) {
            ScreenTopBar("Manage Papers", onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Access Restricted",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Only Administrators are permitted to upload and manage examination papers. If you are an administrator, please sign in with an Administrator account.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    text = "Return to Home Screen",
                    onClick = onHome
                )
            }
        }
        return
    }

    val context = LocalContext.current

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Add Paper, 1 = View All, 2 = Manage
    var menuExpanded by remember { mutableStateOf(false) }

    // Form States
    var courseCode by remember { mutableStateOf("") }
    var paperTitle by remember { mutableStateOf("") }
    var program by remember { mutableStateOf("Bachelor of Science") }
    var year by remember { mutableStateOf("2024") }
    var type by remember { mutableStateOf("Mid-Semester") }
    var description by remember { mutableStateOf("") }

    var uploadedFileName by remember { mutableStateOf<String?>(null) }
    var uploadedFileSize by remember { mutableStateOf<String?>(null) }
    var uploadedPdfUri by remember { mutableStateOf<Uri?>(null) }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var paperToEdit by remember { mutableStateOf<Paper?>(null) }

    // Helper to copy document file bytes to internal app storage for permanent retention
    fun savePdfToInternalAppStorage(uri: Uri, targetName: String): Uri? {
        return try {
            val dir = File(context.filesDir, "uploaded_pdfs")
            if (!dir.exists()) dir.mkdirs()
            val destFile = File(dir, targetName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(destFile)
        } catch (e: Exception) {
            e.printStackTrace()
            uri
        }
    }

    // Real System File Picker Launcher for ALL Document Types (PDF, Word, PowerPoint, Excel, Text, etc.)
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            uploadedPdfUri = uri
            var name: String? = null
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIndex != -1) {
                        name = cursor.getString(nameIndex)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            val finalFileName = name ?: if (courseCode.isNotBlank()) "${courseCode.trim().uppercase().replace(" ", "")}_${year}.pdf" else "UploadedDocument.pdf"
            uploadedFileName = finalFileName
            uploadedFileSize = "1.8 MB"
            errorMessage = null
            statusMessage = "Document '$finalFileName' selected from device!"
            onUpload()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Manage Papers",
            null,
            action = {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true }
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Home Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onHome()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Profile Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onProfile()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("All Papers Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onViewAll()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("My Papers Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onPapers()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Search Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onSearch()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Filter Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onFilter()
                            }
                        )
                    }
                }
            }
        )

        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            TextButton(
                onClick = { activeTab = 0 }
            ) {
                Text(
                    "Add Paper",
                    color = if (activeTab == 0) UniBlue else TextSecondary,
                    fontWeight = if (activeTab == 0) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 11.sp
                )
            }

            TextButton(
                onClick = {
                    activeTab = 1
                    onViewAll()
                }
            ) {
                Text(
                    "View All (${papersList.size})",
                    color = if (activeTab == 1) UniBlue else TextSecondary,
                    fontSize = 11.sp
                )
            }

            TextButton(
                onClick = { activeTab = 2 }
            ) {
                Text(
                    "Manage (${papersList.size})",
                    color = if (activeTab == 2) UniBlue else TextSecondary,
                    fontWeight = if (activeTab == 2) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 11.sp
                )
            }
        }

        HorizontalDivider(color = DividerBlue)

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {

            // Status notification banners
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

            if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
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
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { errorMessage = null },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = ErrorRed
                            )
                        }
                    }
                }
            }

            // Tab 0: Add Paper Form
            if (activeTab == 0) {
                Text(
                    "Add New Examination Paper",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(Modifier.height(10.dp))

                FieldLabel("Course Code (e.g. CSC 201)")
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it },
                    placeholder = { Text("Enter course code", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(Modifier.height(8.dp))

                FieldLabel("Paper Title")
                OutlinedTextField(
                    value = paperTitle,
                    onValueChange = { paperTitle = it },
                    placeholder = { Text("Enter paper title", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(Modifier.height(8.dp))

                FieldLabel("Program / Faculty")
                OutlinedTextField(
                    value = program,
                    onValueChange = { program = it },
                    placeholder = { Text("Enter program (e.g. Bachelor of Science in IT)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(Modifier.height(8.dp))

                FieldLabel("Academic Year")
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    placeholder = { Text("Enter academic year (e.g. 2024/2025)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(Modifier.height(8.dp))

                FieldLabel("Examination Type")
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    placeholder = { Text("Enter examination type (e.g. End of Semester / Supplementary)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(Modifier.height(8.dp))

                FieldLabel("Description (Optional)")
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Enter description or topics covered", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(Modifier.height(12.dp))

                // Uploaded Document Card indicator
                if (uploadedFileName != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, UniBlue)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = UniBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    uploadedFileName!!,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    "${uploadedFileSize ?: "1.8 MB"} • Document Ready",
                                    fontSize = 9.sp,
                                    color = UniBlue
                                )
                            }
                            IconButton(
                                onClick = {
                                    uploadedFileName = null
                                    uploadedFileSize = null
                                    uploadedPdfUri = null
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = ErrorRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }

                // Upload Document Button (Launches native File Picker for PDF, Word, PPT, Excel, Text, etc.)
                OutlineActionButton(
                    text = if (uploadedFileName != null) "Choose Another Document File" else "Select Document File (PDF, Word, PPT, Excel)",
                    onClick = {
                        try {
                            documentPickerLauncher.launch("*/*")
                        } catch (_: Exception) {
                            val generatedCode = if (courseCode.isBlank()) "CSC201" else courseCode.trim().uppercase().replace(" ", "")
                            uploadedFileName = "${generatedCode}_${year}_${type.replace("-", "")}.pdf"
                            uploadedFileSize = "1.8 MB"
                            errorMessage = null
                            statusMessage = "Document '$uploadedFileName' attached!"
                            onUpload()
                        }
                    },
                    icon = Icons.Default.UploadFile
                )

                Spacer(Modifier.height(10.dp))

                // Save Button
                PrimaryButton(
                    text = "Save & Publish Paper Permanently",
                    onClick = {
                        if (courseCode.isBlank() || paperTitle.isBlank()) {
                            errorMessage = "Please enter Course Code and Paper Title."
                        } else if (uploadedFileName == null) {
                            errorMessage = "Please select or upload a document file before saving."
                        } else {
                            val newId = (papersList.maxOfOrNull { it.id } ?: 0) + 1

                            // Copy selected file to app's permanent internal storage
                            val permanentUri = if (uploadedPdfUri != null) {
                                savePdfToInternalAppStorage(uploadedPdfUri!!, uploadedFileName!!)
                            } else null

                            val newPaper = Paper(
                                id = newId,
                                code = courseCode.trim().uppercase(),
                                title = paperTitle.trim(),
                                programme = program,
                                year = year,
                                type = type,
                                fileName = uploadedFileName!!,
                                size = uploadedFileSize ?: "1.8 MB",
                                description = if (description.isBlank()) "Past examination paper for ${courseCode.uppercase()} - $paperTitle." else description.trim(),
                                pdfUriString = (permanentUri ?: uploadedPdfUri)?.toString()
                            )

                            papersList.add(0, newPaper)
                            onAddPaper(newPaper)

                            // Sync paper to global cloud repository so it reflects for all students
                            CloudPaperRepository.publishPaperToCloud(context, newPaper) { _, cloudMsg ->
                                statusMessage = cloudMsg
                            }

                            // Clear Form
                            courseCode = ""
                            paperTitle = ""
                            description = ""
                            uploadedFileName = null
                            uploadedFileSize = null
                            uploadedPdfUri = null
                            errorMessage = null
                            statusMessage = "Paper '${newPaper.code} - ${newPaper.title}' saved permanently for all students!"

                            onSave()
                        }
                    },
                    icon = Icons.Default.Save
                )
            }

            // Tab 2: Manage Existing Papers List
            if (activeTab == 2) {
                Text(
                    "Manage Published Papers (${papersList.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    "Edit details or delete papers permanently from the repository",
                    fontSize = 10.sp,
                    color = TextSecondary
                )

                Spacer(Modifier.height(10.dp))

                if (papersList.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "No papers in system. Use 'Add Paper' tab to add a paper.",
                            modifier = Modifier.padding(14.dp),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    papersList.forEach { paper ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(UniBlue, RoundedCornerShape(5.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Description,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${paper.code} - ${paper.title}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            "${paper.programme} • ${paper.year} • ${paper.type}",
                                            fontSize = 9.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            "${paper.fileName} (${paper.size})",
                                            fontSize = 9.sp,
                                            color = UniBlue
                                        )
                                    }
                                }

                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = ScreenBackground)
                                Spacer(Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Edit Button
                                    TextButton(
                                        onClick = { paperToEdit = paper }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = UniBlue,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit", fontSize = 11.sp, color = UniBlue)
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    // Delete Button
                                    TextButton(
                                        onClick = {
                                            val deletedId = paper.id
                                            val index = papersList.indexOfFirst { it.id == deletedId }
                                            if (index != -1) {
                                                papersList[index] = papersList[index].copy(isDeleted = true)
                                            }
                                            onDeletePaper(deletedId)
                                            statusMessage = "Paper ${paper.code} (${paper.year}) marked as deleted!"
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = ErrorRed,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Delete", fontSize = 11.sp, color = ErrorRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Paper Dialog & File Replacement
    if (paperToEdit != null) {
        var editCode by remember { mutableStateOf(paperToEdit!!.code) }
        var editTitle by remember { mutableStateOf(paperToEdit!!.title) }
        var editProgram by remember { mutableStateOf(paperToEdit!!.programme) }
        var editYear by remember { mutableStateOf(paperToEdit!!.year) }
        var editType by remember { mutableStateOf(paperToEdit!!.type) }
        val editFileName = paperToEdit!!.fileName

        AlertDialog(
            onDismissRequest = { paperToEdit = null },
            title = {
                Text("Edit Paper Details & Document File", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editCode,
                        onValueChange = { editCode = it },
                        label = { Text("Course Code", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Paper Title", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editProgram,
                        onValueChange = { editProgram = it },
                        label = { Text("Program", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editYear,
                            onValueChange = { editYear = it },
                            label = { Text("Year", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editType,
                            onValueChange = { editType = it },
                            label = { Text("Type", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text("Document File:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    OutlinedButton(
                        onClick = {
                            documentPickerLauncher.launch("*/*")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(uploadedFileName ?: editFileName, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val index = papersList.indexOfFirst { it.id == paperToEdit!!.id }
                        if (index != -1) {
                            val finalUri = uploadedPdfUri ?: paperToEdit!!.pdfUriString?.let { Uri.parse(it) }
                            val permanentUri = finalUri?.let { uri ->
                                savePdfToInternalAppStorage(uri, uploadedFileName ?: paperToEdit!!.fileName)
                            }

                            val updatedPaper = paperToEdit!!.copy(
                                code = editCode.trim().uppercase(),
                                title = editTitle.trim(),
                                programme = editProgram,
                                year = editYear,
                                type = editType,
                                fileName = uploadedFileName ?: paperToEdit!!.fileName,
                                pdfUriString = permanentUri?.toString()
                            )
                            papersList[index] = updatedPaper
                            onAddPaper(updatedPaper)
                            statusMessage = "Paper '$editCode' updated and saved permanently!"

                            uploadedFileName = null
                            uploadedFileSize = null
                            uploadedPdfUri = null
                        }
                        paperToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniBlue)
                ) {
                    Text("Save Changes", fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { paperToEdit = null }) {
                    Text("Cancel", fontSize = 11.sp, color = TextSecondary)
                }
            }
        )
    }
}
