package com.example.kaushalyaapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun RoleSelectionScreen(onRoleSelected: (String) -> Unit, onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_role),
            contentDescription = "Role Selection Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)))

        // TOP BRANDING
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 50.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "KAUSHALYA",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00FF00),
                letterSpacing = 4.sp
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Choose Your Role",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Worker Card
            ElevatedCard(
                onClick = { onRoleSelected("Worker") },
                modifier = Modifier.fillMaxWidth().height(110.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF1E1E1E).copy(alpha = 0.9f))
            ) {
                Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, null, modifier = Modifier.size(40.dp), tint = Color(0xFF00FF00))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("I am a Worker", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Earn by sharing your skills.", color = Color.LightGray, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Customer Card
            ElevatedCard(
                onClick = { onRoleSelected("Customer") },
                modifier = Modifier.fillMaxWidth().height(110.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF1E1E1E).copy(alpha = 0.9f))
            ) {
                Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(40.dp), tint = Color(0xFF4DB6AC))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("I am a Customer", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Hire experts in your area.", color = Color.LightGray, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(60.dp))

            TextButton(onClick = { auth.signOut(); onLogout() }) {
                Text("Logout Account", color = Color(0xFFEF5350), fontWeight = FontWeight.Bold)
            }
        }
    }
}