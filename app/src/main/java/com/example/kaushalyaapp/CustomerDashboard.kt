package com.example.kaushalyaapp

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboard(onWorkerClick: (String) -> Unit, onLogout: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid ?: ""

    var allWorkers by remember { mutableStateOf<List<WorkerProfile>>(emptyList()) }
    var filteredWorkers by remember { mutableStateOf<List<WorkerProfile>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var showProfileDialog by remember { mutableStateOf(false) }

    var hireNotification by remember { mutableStateOf<HireRequest?>(null) }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            db.collection("users").document(currentUserId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        customerName = document.getString("name") ?: ""
                        customerPhone = document.getString("phone") ?: ""
                    }
                }
        }
    }

    LaunchedEffect(Unit) {
        db.collection("workers")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val workersList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(WorkerProfile::class.java)
                }
                allWorkers = workersList

                filteredWorkers = if (searchQuery.isBlank()) {
                    workersList
                } else {
                    workersList.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true)
                    }
                }
            }
    }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            db.collection("hire_requests")
                .whereEqualTo("customerId", currentUserId)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        for (doc in snapshot.documents) {
                            val request = doc.toObject(HireRequest::class.java)
                            if (request != null && (request.status == "Accepted" || request.status == "Rejected")) {
                                hireNotification = request
                                break
                            }
                        }
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Workers", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E)),
                actions = {
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "My Profile", tint = Color(0xFFE5A937))
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    searchQuery = query
                    filteredWorkers = if (query.isBlank()) { allWorkers } else {
                        allWorkers.filter { it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true) }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by name or category...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFE5A937), unfocusedBorderColor = Color.DarkGray, focusedTextColor = Color.White, unfocusedTextColor = Color.White, cursorColor = Color(0xFFE5A937)),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredWorkers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No workers found.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredWorkers) { worker ->
                        WorkerCard(worker = worker, onClick = { onWorkerClick(worker.uid) })
                    }
                }
            }
        }

        if (hireNotification != null) {
            val isAccepted = hireNotification!!.status == "Accepted"
            val workerName = hireNotification!!.workerName.ifEmpty { "The worker" } // NEW: Using worker name

            AlertDialog(
                onDismissRequest = { },
                containerColor = Color(0xFF1E1E1E),
                title = {
                    Text(
                        if (isAccepted) "Request Accepted by $workerName" else "Request Rejected by $workerName", // NEW
                        color = if (isAccepted) Color(0xFF4CAF50) else Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        if (isAccepted) "$workerName has accepted your request! They have received your mobile number and will contact you soon." // NEW
                        else "Sorry, $workerName is currently unavailable and rejected your request.", // NEW
                        color = Color.White
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            db.collection("hire_requests").document(hireNotification!!.requestId)
                                .update("status", "Seen")
                                .addOnSuccessListener { hireNotification = null }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937))
                    ) { Text("OK", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
            )
        }

        if (showProfileDialog) {
            AlertDialog(
                onDismissRequest = { showProfileDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("My Profile", color = Color(0xFFE5A937), fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Full Name", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = customerPhone, onValueChange = { customerPhone = it }, label = { Text("Mobile Number", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (customerName.isNotBlank() && customerPhone.isNotBlank()) {
                            db.collection("users").document(currentUserId).update(mapOf("name" to customerName, "phone" to customerPhone, "role" to "Customer"))
                                .addOnSuccessListener { showProfileDialog = false; Toast.makeText(context, "Profile Updated!", Toast.LENGTH_SHORT).show() }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937))) { Text("Save", color = Color.Black) }
                }
            )
        }
    }
}

@Composable
fun WorkerCard(worker: WorkerProfile, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = worker.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = worker.category, color = Color(0xFFE5A937), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "${worker.averageRating}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFE5A937), modifier = Modifier.size(16.dp).padding(horizontal = 2.dp))
                    Text(text = "(${worker.totalReviews} reviews)", color = Color.Gray, fontSize = 12.sp)
                }
            }
            Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937)), shape = RoundedCornerShape(20.dp)) { Text("View", color = Color.Black, fontWeight = FontWeight.Bold) }
        }
    }
}