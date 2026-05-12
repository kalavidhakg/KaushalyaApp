package com.example.kaushalyaapp

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(workerId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // --- STATES ---
    var worker by remember { mutableStateOf(WorkerProfile()) }
    var reviews by remember { mutableStateOf<List<Review>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var currentCustomerName by remember { mutableStateOf("") }
    var currentCustomerPhone by remember { mutableStateOf("") }

    // Rating & Feedback Input (Initial 0f makes them "Empty")
    var ratingInput by remember { mutableFloatStateOf(0f) }
    var feedbackInput by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // Full Screen Image
    var selectedImageUrl by remember { mutableStateOf<String?>(null) }

    // --- DATA FETCHING ---
    LaunchedEffect(workerId) {
        db.collection("workers").document(workerId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    worker = doc.toObject(WorkerProfile::class.java) ?: WorkerProfile()
                }
            }

        db.collection("users").document(currentUserId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    currentCustomerName = doc.getString("name") ?: "Customer"
                    currentCustomerPhone = doc.getString("phone") ?: ""
                }
            }

        db.collection("workers").document(workerId).collection("reviews")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    reviews = snapshot.documents.mapNotNull { it.toObject(Review::class.java) }
                }
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Worker Profile", color = Color(0xFFE5A937), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFE5A937)) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
            )
        },
        containerColor = Color(0xFF121212)
    ) { padding ->

        // 1. FULL SCREEN IMAGE DIALOG (Preserved Feature)
        if (selectedImageUrl != null) {
            Dialog(
                onDismissRequest = { selectedImageUrl = null },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black).clickable { selectedImageUrl = null },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = selectedImageUrl,
                        contentDescription = "Full Screen Portfolio",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    IconButton(
                        onClick = { selectedImageUrl = null },
                        modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.DarkGray.copy(0.5f), RoundedCornerShape(20.dp))
                    ) { Icon(Icons.Default.Close, null, tint = Color.White) }
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFE5A937))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

                // 2. HEADER SECTION (Preserved)
                item {
                    Text(worker.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(worker.category, color = Color(0xFFE5A937), fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Star, null, tint = Color(0xFFE5A937), modifier = Modifier.size(16.dp))
                        Text("${worker.averageRating} (${worker.totalReviews} reviews)", color = Color.Gray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 3. WORK PORTFOLIO (Preserved)
                if (worker.imageUrls.isNotEmpty()) {
                    item {
                        Text("Work Portfolio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(worker.imageUrls) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Work Photo",
                                    modifier = Modifier
                                        .width(300.dp).height(250.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF1E1E1E))
                                        .clickable { selectedImageUrl = url },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                // 4. HIRE ME SECTION (Preserved)
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, null, tint = Color.Gray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(worker.phone, color = Color.White, fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (currentCustomerPhone.isBlank()) {
                                Toast.makeText(context, "Please update your profile first!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val request = HireRequest(
                                requestId = UUID.randomUUID().toString(),
                                workerId = workerId,
                                workerName = worker.name,
                                customerId = currentUserId,
                                customerName = currentCustomerName,
                                customerPhone = currentCustomerPhone,
                                status = "Pending"
                            )
                            db.collection("hire_requests").document(request.requestId).set(request)
                                .addOnSuccessListener { Toast.makeText(context, "Request Sent!", Toast.LENGTH_SHORT).show() }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937)),
                        modifier = Modifier.fillMaxWidth().height(55.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("✔ Hire Me", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }

                // 5. SERVICES LIST (Preserved)
                item {
                    Text("Services Offered", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                items(worker.services) { service ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• ${service.serviceName}", color = Color.White, fontSize = 16.sp)
                        Text("₹${service.price}", color = Color(0xFFE5A937), fontWeight = FontWeight.Bold)
                    }
                }

                // 6. IMPROVED RATING INPUT (Play Store Style)
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("Rate this Worker", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (ratingInput == 0f) "Tap to rate" else "Rating: ${ratingInput.toInt()} / 5",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // STAR ROW: This logic fills icons up to the clicked point
                            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                                for (i in 1..5) {
                                    Icon(
                                        imageVector = if (i <= ratingInput) Icons.Filled.Star else Icons.Outlined.Star,
                                        contentDescription = "Star $i",
                                        tint = Color(0xFFE5A937),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { ratingInput = i.toFloat() } // Fill on touch
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = feedbackInput,
                                onValueChange = { feedbackInput = it },
                                placeholder = { Text("Feedback (Optional)", color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth().height(90.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                            Button(
                                onClick = {
                                    if (ratingInput == 0f) {
                                        Toast.makeText(context, "Please select stars first!", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    if (!isSubmitting) {
                                        isSubmitting = true
                                        val newTotal = worker.totalReviews + 1
                                        val newAvg = ((worker.averageRating * worker.totalReviews) + ratingInput) / newTotal
                                        val review = Review(
                                            currentUserId,
                                            currentCustomerName,
                                            ratingInput,
                                            feedbackInput.ifBlank { "No feedback text" },
                                            System.currentTimeMillis()
                                        )

                                        db.collection("workers").document(workerId).collection("reviews").add(review).addOnSuccessListener {
                                            db.collection("workers").document(workerId).update(
                                                "averageRating", String.format("%.1f", newAvg).toDouble(),
                                                "totalReviews", newTotal
                                            ).addOnSuccessListener {
                                                isSubmitting = false; feedbackInput = ""; ratingInput = 0f
                                                Toast.makeText(context, "Rating Submitted!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937)),
                                modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
                            ) {
                                if (isSubmitting) CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                                else Text("Submit", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Customer Feedback", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                // 7. REVIEWS LIST (Preserved)
                items(reviews) { review ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(review.customerName, color = Color(0xFFE5A937), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Row {
                                    repeat(review.rating.toInt()) {
                                        Icon(Icons.Default.Star, null, tint = Color(0xFFE5A937), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Text(review.feedback, color = Color.LightGray, fontSize = 14.sp)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(40.dp)) }
            }
        }
    }
}