package com.example.kaushalyaapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onNext: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {

        // 1. THE BACKGROUND IMAGE
        Image(
            painter = painterResource(id = R.drawable.bg_welcome),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop // This ensures it fills the whole screen
        )

        // 2. THE DARK OVERLAY (Makes text pop)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)) // 50% dark overlay
        )

        // 3. YOUR ORIGINAL CONTENT (Buttons and Text)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to",
                fontSize = 24.sp,
                color = Color.White // Changed to White for better visibility
            )
            Text(
                text = "Kaushalya Karnataka",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE5A937), // Your signature Gold color
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Empowering skills, connecting hands. Find the best local workers or offer your expert services.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = Color.White.copy(alpha = 0.8f) // Light white
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937)) // Gold Button
            ) {
                Text("Get Started", fontSize = 18.sp, color = Color.Black)
            }
        }
    }
}