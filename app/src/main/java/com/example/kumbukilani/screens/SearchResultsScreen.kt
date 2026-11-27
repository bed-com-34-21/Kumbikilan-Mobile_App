package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.PaperRow
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.SampleData
import com.example.kumbukilani.ui.theme.*

@Composable
fun SearchResultsScreen(
    query: String,
    papers: List<Paper> = SampleData.papers,
    onBack: () -> Unit,
    onPaper: (Int) -> Unit
) {
    val queryTokens = remember(query) {
        query.split("\\s+".toRegex()).filter { it.isNotBlank() }
    }

    val matching = remember(query, papers) {
        papers.filter { paper ->
            if (queryTokens.isEmpty()) return@filter true

            // For multi-input combination filtering (e.g. Course Code + Academic Year, Programme + Course Code, etc.)
            // Each query token must match at least one field of the paper
            queryTokens.all { token ->
                paper.code.contains(token, ignoreCase = true) ||
                        paper.title.contains(token, ignoreCase = true) ||
                        paper.programme.contains(token, ignoreCase = true) ||
                        paper.year.contains(token, ignoreCase = true) ||
                        paper.type.contains(token, ignoreCase = true) ||
                        paper.fileName.contains(token, ignoreCase = true) ||
                        paper.description.contains(token, ignoreCase = true)
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Search Results",
            onBack,
            action = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        )

        Column(
            Modifier.padding(12.dp)
        ) {

            Text(
                text = "${matching.size} results for \"${if (query.isBlank()) "All Papers" else query}\"",
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                Modifier.height(7.dp)
            )

            if (matching.isEmpty()) {
                Text(
                    "No matching papers found for '$query'. Try refining your course code, programme, or year search fields.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                matching.forEach { paper ->
                    PaperRow(
                        paper = paper,
                        onClick = {
                            onPaper(paper.id)
                        }
                    )

                    Spacer(
                        Modifier.height(4.dp)
                    )
                }
            }
        }
    }
}
