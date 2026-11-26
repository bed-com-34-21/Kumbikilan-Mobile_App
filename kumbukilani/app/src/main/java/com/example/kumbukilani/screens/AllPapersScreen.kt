package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.SampleData
import com.example.kumbukilani.ui.theme.*

@Composable
fun AllPapersScreen(
    papers: List<Paper> = SampleData.papers,
    isAdmin: Boolean = false,
    onBack: () -> Unit,
    onPaper: (Int) -> Unit,
    onHome: () -> Unit,
    onPapers: () -> Unit,
    onProfile: () -> Unit,
    onSearch: () -> Unit = {},
    onFilter: () -> Unit = {},
    onManagePapers: () -> Unit = {},
    onHelpSupport: () -> Unit = {}
) {

    var query by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "All Papers (${papers.size})",
            null,
            action = {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true }
                    ) {
                        Icon(
                            Icons.Default.Menu,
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

                        if (isAdmin) {
                            DropdownMenuItem(
                                text = { Text("Manage Papers Screen", fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onManagePapers()
                                }
                            )
                        }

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

                        DropdownMenuItem(
                            text = { Text("Help & Support Screen", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.HelpOutline, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onHelpSupport()
                            }
                        )
                    }
                }
            }
        )

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .verticalScroll(rememberScrollState())
        ) {

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                singleLine = true,
                placeholder = {
                    Text(
                        "Search papers by code, title, or filename...",
                        fontSize = 10.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                }
            )

            Spacer(
                Modifier.height(8.dp)
            )

            val filtered = papers.filter {
                query.isBlank() ||
                        it.fileName.contains(query, true) ||
                        it.code.contains(query, true) ||
                        it.title.contains(query, true)
            }

            if (filtered.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        "No matching papers found. Administrators can upload papers in Manage Papers.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                filtered.forEach { paper ->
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

        AppBottomBar(
            "papers",
            onHome,
            onPapers,
            onProfile
        )
    }
}
