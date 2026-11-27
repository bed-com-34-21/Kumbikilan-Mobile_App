package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.PrimaryButton
import com.example.kumbukilani.components.ScreenTopBar
import com.example.kumbukilani.ui.theme.*

@Composable
fun ErrorScreen(
    onBack: () -> Unit
) {

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {

        ScreenTopBar(
            "Error Information",
            onBack
        )

        Column(

            Modifier
                .fillMaxSize()
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center
        ) {

            Box(

                Modifier
                    .size(76.dp)
                    .background(
                        UniSky,
                        RoundedCornerShape(15.dp)
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = UniBlue,
                    modifier = Modifier.size(43.dp)
                )

                Icon(
                    Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier
                        .size(25.dp)
                        .align(Alignment.BottomEnd)
                )
            }

            Spacer(
                Modifier.height(18.dp)
            )

            Text(
                "Paper Not Found",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(
                Modifier.height(8.dp)
            )

            Text(
                "The requested paper could not be\nfound or accessed.",
                color = TextSecondary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                Modifier.height(25.dp)
            )

            PrimaryButton(
                "Go Back",
                onBack
            )
        }
    }
}