package com.example.kumbukilani.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kumbukilani.components.BrandLogo
import com.example.kumbukilani.components.PrimaryButton
import com.example.kumbukilani.ui.theme.*

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(
            Modifier.height(32.dp)
        )

        BrandLogo()

        Spacer(
            Modifier.height(10.dp)
        )

        Text(
            "kumbukilani",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(
            Modifier.height(38.dp)
        )

        Text(
            "Welcome to kumbukilani",
            color = UniBlue,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )

        Spacer(
            Modifier.height(12.dp)
        )

        Text(
            "Find and access UNIMA past\nexamination papers easily.",
            textAlign = TextAlign.Center,
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )

        Spacer(
            Modifier.weight(1f)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {

            repeat(3) { index ->

                Box(

                    Modifier
                        .size(
                            if (index == 0) 7.dp else 6.dp
                        )
                        .background(
                            if (index == 0)
                                UniBlue
                            else
                                BorderBlue,
                            CircleShape
                        )
                )
            }
        }

        Spacer(
            Modifier.height(18.dp)
        )

        PrimaryButton(
            text = "Get Started",
            onClick = onGetStarted,
            modifier = Modifier.padding(bottom = 18.dp)
        )
    }
}