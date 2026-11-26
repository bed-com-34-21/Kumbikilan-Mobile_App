package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.*
import com.example.kumbukilani.ui.theme.*

@Composable
fun FilterScreen(
    onApplyFilter: (code: String, program: String, year: String, type: String) -> Unit = { _, _, _, _ -> },
    onApply: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    var courseCode by remember { mutableStateOf("") }
    var program by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Filter Papers",
            onBack
        )

        Column(
            Modifier
                .padding(14.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                "Enter Exact Search Criteria",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                "Type your exact course code, programme, academic year, or exam type to filter papers.",
                fontSize = 10.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(12.dp))

            FieldLabel("Course Code (e.g. CSC 201)")
            OutlinedTextField(
                value = courseCode,
                onValueChange = { courseCode = it },
                placeholder = { Text("Type course code...", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(6.dp)
            )

            Spacer(Modifier.height(10.dp))

            FieldLabel("Programme (e.g. Bachelor of Science)")
            OutlinedTextField(
                value = program,
                onValueChange = { program = it },
                placeholder = { Text("Type programme name...", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(6.dp)
            )

            Spacer(Modifier.height(10.dp))

            FieldLabel("Academic Year (e.g. 2024)")
            OutlinedTextField(
                value = year,
                onValueChange = { year = it },
                placeholder = { Text("Type academic year...", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(6.dp)
            )

            Spacer(Modifier.height(10.dp))

            FieldLabel("Examination Type (e.g. Final / Mid-Semester)")
            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                placeholder = { Text("Type examination type...", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(6.dp)
            )

            Spacer(Modifier.height(20.dp))

            PrimaryButton(
                text = "Apply Filter",
                onClick = {
                    onApplyFilter(
                        courseCode.trim(),
                        program.trim(),
                        year.trim(),
                        type.trim()
                    )
                    onApply()
                }
            )

            Spacer(Modifier.height(8.dp))

            OutlineActionButton(
                text = "Reset Filter Fields",
                onClick = {
                    courseCode = ""
                    program = ""
                    year = ""
                    type = ""
                    onReset()
                }
            )
        }
    }
}
