package com.example.kumbukilani.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.kumbukilani.model.Paper
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PaperDownloader {

    fun downloadPaperToPhoneStorage(context: Context, paper: Paper): Boolean {
        return try {
            val cleanCode = paper.code.replace(Regex("[^a-zA-Z0-9]"), "_")
            val cleanYear = paper.year.replace(Regex("[^a-zA-Z0-9]"), "_")
            val fileName = "Kumbukilani_${cleanCode}_${cleanYear}.pdf"

            var success = false

            // Try to copy from custom uploaded URI if present
            if (!paper.pdfUriString.isNullOrBlank()) {
                try {
                    val uri = Uri.parse(paper.pdfUriString)
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            val values = ContentValues().apply {
                                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                            }
                            val downloadUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            if (downloadUri != null) {
                                context.contentResolver.openOutputStream(downloadUri)?.use { outputStream ->
                                    inputStream.copyTo(outputStream)
                                }
                                success = true
                            }
                        } else {
                            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                            if (!downloadsDir.exists()) downloadsDir.mkdirs()
                            val destFile = File(downloadsDir, fileName)
                            FileOutputStream(destFile).use { outputStream ->
                                inputStream.copyTo(outputStream)
                            }
                            MediaScannerConnection.scanFile(context, arrayOf(destFile.absolutePath), arrayOf("application/pdf"), null)
                            success = true
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Fallback: Generate a high quality formatted PDF document directly into phone storage
            if (!success) {
                val pdfFile = generatePdfDocumentFile(paper, File(context.cacheDir, fileName))
                if (pdfFile != null && pdfFile.exists()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        }
                        val downloadUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        if (downloadUri != null) {
                            context.contentResolver.openOutputStream(downloadUri)?.use { out ->
                                pdfFile.inputStream().copyTo(out)
                            }
                            success = true
                        }
                    } else {
                        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        if (!downloadsDir.exists()) downloadsDir.mkdirs()
                        val destFile = File(downloadsDir, fileName)
                        pdfFile.copyTo(destFile, overwrite = true)
                        MediaScannerConnection.scanFile(context, arrayOf(destFile.absolutePath), arrayOf("application/pdf"), null)
                        success = true
                    }
                }
            }

            if (success) {
                Toast.makeText(
                    context,
                    "Saved to Downloads folder: $fileName",
                    Toast.LENGTH_LONG
                ).show()
            }
            success
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error saving paper: ${e.message}", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun shareActualPaperPdf(context: Context, paper: Paper) {
        try {
            val cleanCode = paper.code.replace(Regex("[^a-zA-Z0-9]"), "_")
            val cleanYear = paper.year.replace(Regex("[^a-zA-Z0-9]"), "_")
            val fileName = "Kumbukilani_${cleanCode}_${cleanYear}.pdf"

            val cacheDir = File(context.cacheDir, "shared_papers")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val targetFile = File(cacheDir, fileName)

            var copied = false

            // If user uploaded a custom PDF
            if (!paper.pdfUriString.isNullOrBlank()) {
                try {
                    val uri = Uri.parse(paper.pdfUriString)
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(targetFile).use { output ->
                            input.copyTo(output)
                        }
                        copied = true
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            if (!copied) {
                generatePdfDocumentFile(paper, targetFile)
            }

            if (targetFile.exists()) {
                val pdfUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    targetFile
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, pdfUri)
                    putExtra(Intent.EXTRA_SUBJECT, "${paper.code} - ${paper.title} Past Paper")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Kumbukilani Past Paper Document: ${paper.code} - ${paper.title} (${paper.year})"
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(intent, "Share Actual PDF Paper via...")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            } else {
                Toast.makeText(context, "Unable to generate PDF document for sharing.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error sharing PDF paper: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generatePdfDocumentFile(paper: Paper, targetFile: File): File? {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(18, 52, 86)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val subTitlePaint = Paint().apply {
                color = Color.rgb(60, 60, 60)
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            val bodyPaint = Paint().apply {
                color = Color.rgb(30, 30, 30)
                textSize = 10f
                typeface = Typeface.DEFAULT
            }

            val linePaint = Paint().apply {
                color = Color.rgb(200, 210, 225)
                strokeWidth = 1f
            }

            var y = 50f

            // Header
            canvas.drawText("KUMBUKILANI PAST PAPERS REPOSITORY", 50f, y, titlePaint)
            y += 24f
            canvas.drawText("${paper.code} - ${paper.title}", 50f, y, subTitlePaint)
            y += 16f
            canvas.drawLine(50f, y, 545f, y, linePaint)
            y += 20f

            // Metadata
            canvas.drawText("Programme: ${paper.programme}", 50f, y, bodyPaint)
            y += 16f
            canvas.drawText("Academic Year: ${paper.year}", 50f, y, bodyPaint)
            y += 16f
            canvas.drawText("Examination Type: ${paper.type}", 50f, y, bodyPaint)
            y += 16f
            canvas.drawText("File Name: ${paper.fileName} (${paper.size})", 50f, y, bodyPaint)
            y += 20f

            canvas.drawLine(50f, y, 545f, y, linePaint)
            y += 20f

            // Description
            canvas.drawText("PAPER DESCRIPTION & INSTRUCTIONS:", 50f, y, subTitlePaint)
            y += 18f

            val descLines = paper.description.chunked(70)
            for (line in descLines) {
                canvas.drawText(line, 50f, y, bodyPaint)
                y += 14f
            }

            y += 15f
            canvas.drawText("SAMPLE EXAMINATION QUESTIONS:", 50f, y, subTitlePaint)
            y += 18f

            val questions = listOf(
                "SECTION A: SHORT ANSWER QUESTIONS (40 MARKS)",
                "1. Define the fundamental concepts related to ${paper.title}.",
                "2. Explain three main principles applicable in ${paper.code}.",
                "3. Describe the methodology used in solving standard problems in this field.",
                "",
                "SECTION B: ESSAY AND COMPREHENSIVE QUESTIONS (60 MARKS)",
                "4. Critically analyze the core theories presented in this module with relevant examples.",
                "5. Discuss practical applications and practical implementations in real-world scenarios."
            )

            for (q in questions) {
                if (y > 780f) break
                if (q.startsWith("SECTION")) {
                    val sectionPaint = Paint(bodyPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
                    canvas.drawText(q, 50f, y, sectionPaint)
                } else {
                    canvas.drawText(q, 50f, y, bodyPaint)
                }
                y += 15f
            }

            // Footer
            y = 800f
            canvas.drawLine(50f, y, 545f, y, linePaint)
            y += 15f
            val timeStamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            val footerPaint = Paint().apply {
                color = Color.GRAY
                textSize = 8f
            }
            canvas.drawText("Exported via Kumbukilani App • Date: $timeStamp • Official Academic Document", 50f, y, footerPaint)

            pdfDocument.finishPage(page)

            FileOutputStream(targetFile).use { out ->
                pdfDocument.writeTo(out)
            }

            pdfDocument.close()
            targetFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
