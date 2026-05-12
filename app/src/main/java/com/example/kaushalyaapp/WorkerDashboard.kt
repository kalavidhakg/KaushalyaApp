package com.example.kaushalyaapp

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDashboard(onAddService: () -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser

    var profile by remember { mutableStateOf<WorkerProfile?>(null) }
    var reviewsList by remember { mutableStateOf<List<Review>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Hire Request States
    var pendingRequest by remember { mutableStateOf<HireRequest?>(null) }
    var showHireDialog by remember { mutableStateOf(false) }
    var isRequestAccepted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (currentUser != null) {
            // 1. Listen for Profile Changes (Updates average stars automatically)
            db.collection("workers").document(currentUser.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        profile = snapshot.toObject(WorkerProfile::class.java)
                    }
                }

            // 2. Listen for Reviews (Play Store style display)
            db.collection("workers").document(currentUser.uid).collection("reviews")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        reviewsList = snapshot.documents.mapNotNull { it.toObject(Review::class.java) }
                    }
                    isLoading = false
                }

            // 3. Listen for Incoming Hire Requests
            db.collection("hire_requests")
                .whereEqualTo("workerId", currentUser.uid)
                .whereEqualTo("status", "Pending")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        pendingRequest = snapshot.documents[0].toObject(HireRequest::class.java)
                        showHireDialog = true
                        isRequestAccepted = false
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Worker Dashboard", color = Color(0xFFE5A937), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E)),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFF121212)
    ) { padding ->

        // --- NOTIFICATION POP-UP (FOR HIRE REQUESTS) ---
        if (showHireDialog && pendingRequest != null) {
            AlertDialog(
                onDismissRequest = { if (!isRequestAccepted) showHireDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = {
                    Text(
                        if (isRequestAccepted) "Job Accepted!" else "New Hire Request!",
                        color = Color(0xFFE5A937),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text("${pendingRequest?.customerName} wants to hire you.", color = Color.White)
                        if (isRequestAccepted) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Customer Mobile Number:", color = Color.Gray, fontSize = 12.sp)
                            Text(
                                pendingRequest?.customerPhone ?: "N/A",
                                color = Color(0xFFE5A937),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    if (!isRequestAccepted) {
                        Button(
                            onClick = {
                                db.collection("hire_requests").document(pendingRequest!!.requestId)
                                    .update("status", "Accepted")
                                    .addOnSuccessListener { isRequestAccepted = true }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) { Text("Accept", color = Color.White) }
                    } else {
                        Button(
                            onClick = { showHireDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937))
                        ) { Text("Close", color = Color.Black) }
                    }
                },
                dismissButton = {
                    if (!isRequestAccepted) {
                        TextButton(onClick = {
                            db.collection("hire_requests").document(pendingRequest!!.requestId)
                                .update("status", "Rejected")
                                .addOnSuccessListener { showHireDialog = false }
                        }) { Text("Reject", color = Color.Red) }
                    }
                }
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFE5A937))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Worker Profile Summary
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, null, tint = Color(0xFFE5A937), modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(profile?.name ?: "Loading...", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, null, tint = Color(0xFFE5A937), modifier = Modifier.size(14.dp))
                                        Text(
                                            " ${profile?.averageRating ?: 0.0} Average Rating",
                                            color = Color.Gray,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Action Button
                item {
                    Button(
                        onClick = onAddService,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Profile & Photos", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }

                // 3. Customer Reviews Section (Play Store Style)
                item {
                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))
                    Text("Customer Reviews", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                if (reviewsList.isEmpty()) {
                    item { Text("No reviews yet.", color = Color.Gray, modifier = Modifier.padding(8.dp)) }
                } else {
                    items(reviewsList) { review ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(review.customerName, color = Color(0xFFE5A937), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Visual Stars
                                    Row {
                                        repeat(review.rating.toInt()) {
                                            Icon(Icons.Default.Star, null, tint = Color(0xFFE5A937), modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(review.feedback, color = Color.LightGray, fontSize = 14.sp)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(40.dp)) }
            }
        }
    }
}