package com.example.kumbukilani.utils

import android.content.Context
import android.net.Uri
import com.example.kumbukilani.db.KumbukilaniDatabaseHelper
import com.example.kumbukilani.model.Paper
import java.io.File
import java.io.FileOutputStream

object AssetsPaperScanner {

    fun scanAndImportAssetsPapers(
        context: Context,
        existingPapers: MutableList<Paper>,
        dbHelper: KumbukilaniDatabaseHelper? = null,
        onPaperImported: (Paper) -> Unit = {}
    ) {
        try {
            val assetFiles = context.assets.list("papers") ?: return
            val uploadDir = File(context.filesDir, "uploaded_pdfs")
            if (!uploadDir.exists()) uploadDir.mkdirs()

            assetFiles.forEachIndexed { index, fileName ->
                if (fileName.isBlank() || fileName.startsWith(".")) return@forEachIndexed

                val destFile = File(uploadDir, fileName)
                if (!destFile.exists()) {
                    try {
                        context.assets.open("papers/$fileName").use { input ->
                            FileOutputStream(destFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val permanentUriStr = Uri.fromFile(destFile).toString()

                val cleanName = fileName.substringBeforeLast(".")
                val parts = cleanName.split("_")
                val code = parts.getOrNull(0)?.uppercase() ?: "PAPER-${index + 1}"
                val title = parts.getOrNull(1)?.replace("-", " ") ?: "Past Examination Paper"
                val year = parts.getOrNull(2) ?: "2024"

                val fileSizeKb = if (destFile.exists()) (destFile.length() / 1024) else 1200
                val formattedSize = if (fileSizeKb > 1024) "${String.format("%.1f", fileSizeKb / 1024.0)} MB" else "$fileSizeKb KB"

                val existingIndex = existingPapers.indexOfFirst {
                    it.fileName.equals(fileName, ignoreCase = true) || (it.code.equals(code, true) && it.year == year)
                }

                if (existingIndex == -1) {
                    val nextId = (existingPapers.maxOfOrNull { it.id } ?: 0) + 1
                    val newPaper = Paper(
                        id = nextId,
                        code = code,
                        title = title,
                        programme = "Bachelor of Science (BSc)",
                        year = year,
                        type = "Final Exam",
                        fileName = fileName,
                        size = formattedSize,
                        description = "Past examination paper uploaded from PC assets directory ($fileName).",
                        pdfUriString = permanentUriStr
                    )

                    existingPapers.add(0, newPaper)
                    try { dbHelper?.insertOrUpdatePaper(newPaper) } catch (_: Exception) {}
                    onPaperImported(newPaper)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
