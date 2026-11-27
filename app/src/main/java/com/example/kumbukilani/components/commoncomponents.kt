package com.example.kumbukilani.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.model.Paper
import com.example.kumbukilani.ui.theme.*

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    large: Boolean = false
) {

    Box(
        modifier = modifier
            .size(if (large) 74.dp else 52.dp)
            .clip(
                RoundedCornerShape(
                    if (large) 16.dp else 12.dp
                )
            )
            .background(UniBlue),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = Icons.Default.School,
            contentDescription = "UniPastPapers logo",
            tint = Color.White,
            modifier = Modifier.size(
                if (large) 45.dp else 32.dp
            )
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {

    TopAppBar(

        title = {
            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        },

        navigationIcon = {

            if (onBack != null) {

                IconButton(
                    onClick = onBack
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },

        actions = {
            action?.invoke()
        },

        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = UniBlue,
            titleContentColor = Color.White
        )
    )
}


@Composable
fun AppBottomBar(
    current: String,
    onHome: () -> Unit,
    onPapers: () -> Unit,
    onProfile: () -> Unit
) {

    NavigationBar(
        containerColor = UniBlue
    ) {

        NavigationBarItem(

            selected = current == "home",

            onClick = onHome,

            icon = {
                Icon(
                    Icons.Default.Home,
                    contentDescription = "Home"
                )
            },

            label = {
                Text(
                    "Home",
                    fontSize = 10.sp
                )
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UniBlue,
                selectedTextColor = Color.White,
                indicatorColor = Color.White,
                unselectedIconColor = Color.White.copy(alpha = 0.7f),
                unselectedTextColor = Color.White.copy(alpha = 0.7f)
            )
        )

        NavigationBarItem(

            selected = current == "papers",

            onClick = onPapers,

            icon = {
                Icon(
                    Icons.Default.Description,
                    contentDescription = "My Papers"
                )
            },

            label = {
                Text(
                    "My Papers",
                    fontSize = 10.sp
                )
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UniBlue,
                selectedTextColor = Color.White,
                indicatorColor = Color.White,
                unselectedIconColor = Color.White.copy(alpha = 0.7f),
                unselectedTextColor = Color.White.copy(alpha = 0.7f)
            )
        )

        NavigationBarItem(

            selected = current == "profile",

            onClick = onProfile,

            icon = {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Profile"
                )
            },

            label = {
                Text(
                    "Profile",
                    fontSize = 10.sp
                )
            },

            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UniBlue,
                selectedTextColor = Color.White,
                indicatorColor = Color.White,
                unselectedIconColor = Color.White.copy(alpha = 0.7f),
                unselectedTextColor = Color.White.copy(alpha = 0.7f)
            )
        )
    }
}


@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {

    Button(

        onClick = onClick,

        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),

        shape = RoundedCornerShape(8.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = UniBlue
        )
    ) {

        if (icon != null) {

            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(
                Modifier.width(8.dp)
            )
        }

        Text(
            text,
            fontWeight = FontWeight.SemiBold
        )
    }
}


@Composable
fun OutlineActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {

    OutlinedButton(

        onClick = onClick,

        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),

        shape = RoundedCornerShape(7.dp),

        border = BorderStroke(
            1.dp,
            UniBlue
        ),

        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = UniBlue
        )
    ) {

        if (icon != null) {

            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )

            Spacer(
                Modifier.width(7.dp)
            )
        }

        Text(text)
    }
}


@Composable
fun PaperRow(
    paper: Paper,
    onClick: () -> Unit,
    showMore: Boolean = false
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(

            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(UniBlue),

            contentAlignment = Alignment.Center
        ) {

            Icon(
                Icons.Default.Description,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(
            Modifier.width(10.dp)
        )

        Column(
            Modifier.weight(1f)
        ) {

            Text(
                "${paper.code} - ${paper.title}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Text(
                "${paper.programme} • ${paper.year} • ${paper.type}",
                fontSize = 10.sp,
                color = TextSecondary
            )
        }

        if (showMore) {

            Icon(
                Icons.Default.MoreVert,
                contentDescription = "More",
                tint = TextSecondary
            )

        } else {

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Open",
                tint = UniBlue
            )
        }
    }
}


@Composable
fun FieldLabel(
    text: String
) {

    Text(
        text,
        fontSize = 11.sp,
        color = TextPrimary,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}


@Composable
fun SimpleDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column {

        FieldLabel(label)

        Box {

            OutlinedButton(

                onClick = {
                    expanded = true
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),

                shape = RoundedCornerShape(6.dp),

                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary
                )
            ) {

                Text(
                    value,
                    modifier = Modifier.weight(1f),
                    fontSize = 11.sp
                )

                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(

                expanded = expanded,

                onDismissRequest = {
                    expanded = false
                }
            ) {

                options.forEach { item ->

                    DropdownMenuItem(

                        text = {
                            Text(
                                item,
                                fontSize = 12.sp
                            )
                        },

                        onClick = {

                            onSelected(item)

                            expanded = false
                        }
                    )
                }
            }
        }
    }
}