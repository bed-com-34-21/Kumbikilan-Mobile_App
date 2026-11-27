package com.example.kumbukilani.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.model.SampleData
import com.example.kumbukilani.ui.theme.*
import com.example.kumbukilani.utils.AppSharer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String = "Charles Msiska",
    isAdmin: Boolean = false,
    papers: List<Paper> = SampleData.papers,
    onSearch: () -> Unit,
    onFilter: () -> Unit,
    onPaper: (Int) -> Unit,
    onHome: () -> Unit,
    onPapers: () -> Unit,
    onProfile: () -> Unit,
    onManagePapers: () -> Unit = {},
    onAllPapers: () -> Unit = {},
    onHelpSupport: () -> Unit = {},
    onAdminNotifications: () -> Unit = {},
    onStudentNotifications: () -> Unit = {}
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        "kumbukilani",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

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

                            // Only show Manage Papers & Notifications to Administrator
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

                                DropdownMenuItem(
                                    text = { Text("Student Feedback Notifications", fontSize = 13.sp) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Notifications,
                                            contentDescription = "Notifications"
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onAdminNotifications()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("My Notifications", fontSize = 13.sp) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Notifications,
                                            contentDescription = "My Notifications"
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onStudentNotifications()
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
                                text = { Text("My Papers Screen", fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Description,
                                        contentDescription = "My Papers"
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onPapers()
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

                            DropdownMenuItem(
                                text = { Text("Help & Support Screen", fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.HelpOutline,
                                        contentDescription = "Help & Support"
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onHelpSupport()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Share App via SHAREit", fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = "Share App"
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    AppSharer.shareAppViaShareItOrApps(context)
                                }
                            )
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = UniBlue
                )
            )
        },

        bottomBar = {

            AppBottomBar(
                "home",
                onHome,
                onPapers,
                onProfile
            )
        },

        containerColor = ScreenBackground

    ) { pad ->

        Column(

            Modifier
                .padding(pad)
                .padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                )
        ) {

            // Display ONLY the user's name
            Text(
                "Hello, $userName",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Text(
                "Find your past papers",
                color = TextSecondary,
                fontSize = 10.sp
            )

            Spacer(
                Modifier.height(10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedButton(

                    onClick = onSearch,

                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),

                    shape = RoundedCornerShape(7.dp),

                    border = BorderStroke(
                        1.dp,
                        UniBlue
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = UniBlueLight,
                        contentColor = UniBlue
                    )
                ) {

                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        tint = UniBlue
                    )

                    Spacer(
                        Modifier.width(7.dp)
                    )

                    Text(
                        "Search by course name or code...",
                        modifier = Modifier.weight(1f),
                        fontSize = 10.sp,
                        color = TextPrimary
                    )
                }

                Spacer(
                    Modifier.width(8.dp)
                )

                FilledIconButton(
                    onClick = onFilter,
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(7.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = UniBlue,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Filter Options"
                    )
                }
            }

            Spacer(
                Modifier.height(13.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                HomeTile(
                    Icons.Default.MenuBook,
                    "All Courses",
                    modifier = Modifier.weight(1f)
                ) {
                    onSearch()
                }

                HomeTile(
                    Icons.Default.Groups,
                    "All Programs",
                    modifier = Modifier.weight(1f)
                ) {
                    onSearch()
                }
            }

            Spacer(
                Modifier.height(8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                HomeTile(
                    Icons.Default.CalendarMonth,
                    "All Years",
                    modifier = Modifier.weight(1f)
                ) {
                    onFilter()
                }

                HomeTile(
                    Icons.Default.Description,
                    "All Exam Types",
                    modifier = Modifier.weight(1f)
                ) {
                    onFilter()
                }
            }

            Spacer(
                Modifier.height(12.dp)
            )

            Text(
                "Recent Papers (${papers.size})",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )

            Spacer(
                Modifier.height(5.dp)
            )

            // Dynamic Recent Papers list uploaded by Admin or default
            if (papers.isEmpty()) {
                Text(
                    "No papers available.",
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            } else {
                papers.take(4).forEach { paper ->
                    PaperRow(
                        paper = paper,
                        onClick = {
                            onPaper(paper.id)
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}


@Composable
private fun HomeTile(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(

        onClick = onClick,

        modifier = modifier
            .height(68.dp),

        colors = CardDefaults.cardColors(
            containerColor = UniBlueLight
        ),

        border = BorderStroke(
            1.dp,
            UniBlue
        )
    ) {

        Column(

            Modifier
                .fillMaxSize()
                .padding(8.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = UniBlue,
                modifier = Modifier.size(22.dp)
            )

            Spacer(
                Modifier.height(3.dp)
            )

            Text(
                text,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
    }
}
