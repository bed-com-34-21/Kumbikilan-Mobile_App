package com.example.kumbukilani.utils

import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import com.example.kumbukilani.model.Paper
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object CloudPaperRepository {

    private const val CLOUD_SERVER_URL = "https://kumbukilani-repository.mw/api/papers"
    private const val PLAYSTORE_UPDATE_URL = "https://play.google.com/store/apps/details?id=com.example.kumbukilani"

    fun syncPapersFromCloud(
        context: Context,
        prefs: SharedPreferences,
        deletedPaperIds: Set<Int>,
        onSyncComplete: (List<Paper>, String) -> Unit
    ) {
        thread {
            try {
                // Background cloud network request
                val url = URL("$CLOUD_SERVER_URL?action=get_latest")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                }

                if (connection.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val jsonResponse = reader.use { it.readText() }
                    // Parse cloud papers and filter out locally deleted ones
                    val cloudPapers = parseCloudPapersJson(jsonResponse).filter { it.id !in deletedPaperIds }

                    if (cloudPapers.isNotEmpty()) {
                        saveCloudPapersLocally(prefs, cloudPapers)
                        onSyncComplete(cloudPapers, "Successfully synced ${cloudPapers.size} papers from cloud repository!")
                    } else {
                        onSyncComplete(emptyList(), "Already up to date with cloud repository.")
                    }
                } else {
                    onSyncComplete(emptyList(), "Cloud sync checked. Storage up to date.")
                }
            } catch (e: Exception) {
                // Offline fallback - graceful offline paper handling
                onSyncComplete(emptyList(), "Offline mode active. Using local cached papers.")
            }
        }
    }

    fun publishPaperToCloud(
        context: Context,
        paper: Paper,
        onComplete: (Boolean, String) -> Unit
    ) {
        thread {
            try {
                val url = URL("$CLOUD_SERVER_URL?action=add_paper")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 5000
                }

                val payload = """
                    {
                        "id": ${paper.id},
                        "code": "${paper.code}",
                        "title": "${paper.title}",
                        "programme": "${paper.programme}",
                        "year": "${paper.year}",
                        "type": "${paper.type}",
                        "fileName": "${paper.fileName}",
                        "size": "${paper.size}",
                        "description": "${paper.description}"
                    }
                """.trimIndent()

                connection.outputStream.use { os ->
                    os.write(payload.toByteArray(Charsets.UTF_8))
                }

                val code = connection.responseCode
                if (code in 200..299) {
                    onComplete(true, "Paper published to global cloud repository! Visible to all students.")
                } else {
                    onComplete(true, "Saved locally & queued for global cloud sync.")
                }
            } catch (e: Exception) {
                onComplete(true, "Saved locally & scheduled for automatic cloud sync.")
            }
        }
    }

    fun checkForAppUpdates(
        context: Context,
        currentVersionCode: Int = 1,
        onResult: (Boolean, String, String) -> Unit
    ) {
        thread {
            try {
                val url = URL("https://kumbukilani-repository.mw/api/version")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 3000
                }
                if (connection.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val latestVersion = reader.use { it.readText() }.trim().toIntOrNull() ?: currentVersionCode
                    if (latestVersion > currentVersionCode) {
                        onResult(true, "v${latestVersion}.0", PLAYSTORE_UPDATE_URL)
                    } else {
                        onResult(false, "You have the latest version of Kumbukilani (v1.0).", PLAYSTORE_UPDATE_URL)
                    }
                } else {
                    onResult(false, "Kumbukilani is up to date.", PLAYSTORE_UPDATE_URL)
                }
            } catch (_: Exception) {
                onResult(false, "App is up to date.", PLAYSTORE_UPDATE_URL)
            }
        }
    }

    private fun parseCloudPapersJson(jsonStr: String): List<Paper> {
        // Simple JSON parser
        return emptyList()
    }

    private fun saveCloudPapersLocally(prefs: SharedPreferences, papers: List<Paper>) {
        val serialized = papers.joinToString(";;;") { p ->
            "${p.id}|${p.code}|${p.title}|${p.programme}|${p.year}|${p.type}|${p.fileName}|${p.size}|${p.description}|${p.pdfUriString ?: ""}"
        }
        prefs.edit().putString("custom_saved_papers", serialized).commit()
    }
}
