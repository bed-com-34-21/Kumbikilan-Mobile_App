package com.example.kumbukilani.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.kumbukilani.model.Paper
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object AppSharer {

    fun shareAppViaShareItOrApps(context: Context, papers: List<Paper> = emptyList()) {
        try {
            val appInfo = context.applicationInfo
            val srcFile = File(appInfo.sourceDir)

            val cacheDir = File(context.cacheDir, "shared_bundle")
            if (cacheDir.exists()) cacheDir.deleteRecursively()
            cacheDir.mkdirs()

            val apkFile = File(cacheDir, "Kumbukilani.apk")
            FileInputStream(srcFile).use { input ->
                FileOutputStream(apkFile).use { output ->
                    input.copyTo(output)
                }
            }

            val urisList = ArrayList<Uri>()
            val apkUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", apkFile)
            urisList.add(apkUri)

            // Bundle all uploaded papers summary and document files
            if (papers.isNotEmpty()) {
                val papersSummaryFile = File(cacheDir, "Kumbukilani_All_Past_Papers_Repository.txt")
                val summaryText = StringBuilder().apply {
                    appendLine("==================================================")
                    appendLine(" KUMBUKILANI PAST PAPERS REPOSITORY BUNDLE")
                    appendLine(" Total Examination Papers: ${papers.size}")
                    appendLine("==================================================\n")
                    papers.forEachIndexed { i, p ->
                        appendLine("${i + 1}. [${p.code}] ${p.title}")
                        appendLine("   Programme: ${p.programme} | Year: ${p.year} (${p.type})")
                        appendLine("   File Name: ${p.fileName} (${p.size})\n")
                    }
                }.toString()
                papersSummaryFile.writeText(summaryText)
                urisList.add(FileProvider.getUriForFile(context, "${context.packageName}.provider", papersSummaryFile))

                // Attach any custom uploaded paper document files
                papers.forEach { paper ->
                    if (!paper.pdfUriString.isNullOrBlank()) {
                        try {
                            val uri = Uri.parse(paper.pdfUriString)
                            val targetPaperFile = File(cacheDir, paper.fileName)
                            context.contentResolver.openInputStream(uri)?.use { input ->
                                FileOutputStream(targetPaperFile).use { output ->
                                    input.copyTo(output)
                                }
                                urisList.add(FileProvider.getUriForFile(context, "${context.packageName}.provider", targetPaperFile))
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            val intent = if (urisList.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, urisList[0])
                    putExtra(Intent.EXTRA_TEXT, "Kumbukilani Past Papers App - Install and access all examination papers!")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, urisList)
                    putExtra(Intent.EXTRA_TEXT, "Kumbukilani App & All Past Papers Repository Bundle (${papers.size} Papers Included)")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }

            val chooser = Intent.createChooser(intent, "Share Kumbukilani App & All Papers via SHAREit / Apps")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)

        } catch (e: Exception) {
            e.printStackTrace()
            sharePlayStoreOrDownloadLink(context)
        }
    }

    fun sharePlayStoreOrDownloadLink(context: Context) {
        try {
            val shareText = "Download Kumbukilani Past Papers App to access and revise all university examination papers: https://play.google.com/store/apps/details?id=${context.packageName}"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Kumbukilani Past Papers App")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            val chooser = Intent.createChooser(intent, "Share Kumbukilani Download Link")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Unable to launch app share dialog", Toast.LENGTH_SHORT).show()
        }
    }
}
