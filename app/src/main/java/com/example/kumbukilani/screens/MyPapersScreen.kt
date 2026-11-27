package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
fun MyPapersScreen(
    isAdmin: Boolean = false,
    papers: List<Paper> = SampleData.papers,
    onPaper: (Int) -> Unit,
    onHome: () -> Unit,
    onPapers: () -> Unit,
    onProfile: () -> Unit,
    onSearch: () -> Unit = {},
    onFilter: () -> Unit = {},
    onManagePapers: () -> Unit = {},
    onAllPapers: () -> Unit = {}
) {

    var tab by remember { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }

    val downloadedPapers = papers.take(3)
    val savedPapers = papers.takeLast(3)

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "My Papers",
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
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = "Home"
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onHome()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Profile Screen", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Profile"
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onProfile()
                            }
                        )

                        if (isAdmin) {
                            DropdownMenuItem(
                                text = { Text("Manage Papers Screen", fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.EditNote,
                                        contentDescription = "Manage Papers"
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onManagePapers()
                                }
                            )
                        }

                        DropdownMenuItem(
                            text = { Text("All Papers Screen", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.MenuBook,
                                    contentDescription = "All Papers"
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onAllPapers()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Search Screen", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search"
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onSearch()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Filter Screen", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Filter"
                                )
                            },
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
                onClick = { tab = 0 }
            ) {

                Text(
                    "Downloaded",
                    color = if (tab == 0) UniBlue else TextSecondary,
                    fontSize = 11.sp
                )
            }

            TextButton(
                onClick = { tab = 1 }
            ) {

                Text(
                    "Saved",
                    color = if (tab == 1) UniBlue else TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        HorizontalDivider(
            color = if (tab == 0) UniBlue else DividerBlue,
            thickness = 2.dp
        )

        Column(
            Modifier.padding(10.dp)
        ) {

            val currentList = if (tab == 0) downloadedPapers else savedPapers

            currentList.forEach { paper ->

                PaperRow(
                    paper,
                    {
                        onPaper(paper.id)
                    },
                    showMore = true
                )

                Spacer(
                    Modifier.height(6.dp)
                )
            }
        }

        Spacer(
            Modifier.weight(1f)
        )

        AppBottomBar(
            "papers",
            onHome,
            onPapers,
            onProfile
        )
    }
}
