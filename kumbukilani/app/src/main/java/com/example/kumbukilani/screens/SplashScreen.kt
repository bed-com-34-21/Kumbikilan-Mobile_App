package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.ui.theme.UniBlueDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {

    LaunchedEffect(Unit) {

        delay(1000)

        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UniBlueDark),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(
                Icons.Default.School,
                contentDescription = "kumbukilani logo",
                tint = Color.White,
                modifier = Modifier.size(82.dp)
            )

            Spacer(
                Modifier.height(14.dp)
            )

            Text(
                "kumbukilani",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                Modifier.height(5.dp)
            )

            Text(
                "University of Malawi",
                color = Color.White,
                fontSize = 11.sp
            )

            Text(
                "Past Examination Papers",
                color = Color.White,
                fontSize = 11.sp
            )

            Spacer(
                Modifier.height(105.dp)
            )

            Text(
                "Study Smarter",
                color = Color.White,
                fontSize = 10.sp
            )

            Text(
                "Succeed Faster",
                color = Color.White,
                fontSize = 10.sp
            )

            Spacer(
                Modifier.height(25.dp)
            )

            Box(
                Modifier
                    .width(55.dp)
                    .height(2.dp)
                    .background(Color.White)
            )
        }
    }
}