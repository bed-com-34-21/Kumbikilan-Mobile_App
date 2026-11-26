package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.ui.theme.*

@Composable
fun SearchScreen(
    text: String,
    onTextChange: (String) -> Unit,
    onSearch: () -> Unit,
    onFilter: () -> Unit,
    onBack: () -> Unit,
    onResult: (Int) -> Unit
) {

    val requester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        requester.requestFocus()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Search",
            onBack,
            action = {
                IconButton(onClick = onFilter) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Filter",
                        tint = Color.White
                    )
                }
            }
        )

        Column(
            Modifier.padding(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedTextField(

                    value = text,

                    onValueChange = onTextChange,

                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .focusRequester(requester),

                    singleLine = true,

                    shape = RoundedCornerShape(7.dp),

                    placeholder = {
                        Text(
                            "Search by course name or code...",
                            fontSize = 10.sp
                        )
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = UniBlue
                        )
                    },

                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),

                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSearch()
                        }
                    )
                )

                Spacer(
                    Modifier.width(8.dp)
                )

                FilledIconButton(
                    onClick = onFilter,
                    modifier = Modifier.size(50.dp),
                    shape = RoundedCornerShape(7.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = UniBlue,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Filter"
                    )
                }
            }

            Spacer(
                Modifier.height(14.dp)
            )

            Text(
                "Popular Searches",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )

            Spacer(
                Modifier.height(8.dp)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                val tags = listOf(
                    "Computer Science",
                    "Programming",
                    "Education",
                    "Mathematics",
                    "2024",
                    "Final",
                    "CSC 101",
                    "BSc"
                )

                tags.forEach { tag ->

                    SuggestionChip(
                        onClick = {
                            onTextChange(tag)
                            onSearch()
                        },

                        label = {
                            Text(
                                tag,
                                fontSize = 10.sp
                            )
                        }
                    )
                }
            }
        }
    }
}
