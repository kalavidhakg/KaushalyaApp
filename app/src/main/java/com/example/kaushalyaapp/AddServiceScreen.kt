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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddServiceScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser

    // Preserved Features: Profile Data
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var servicesList by remember { mutableStateOf<List<WorkerService>>(emptyList()) }

    // NEW: Text fields for image links (100% Free)
    var imageLink1 by remember { mutableStateOf("") }
    var imageLink2 by remember { mutableStateOf("") }

    var newServiceName by remember { mutableStateOf("") }
    var newServicePrice by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // Fetch existing data
    LaunchedEffect(Unit) {
        if (currentUser != null) {
            db.collection("workers").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val profile = doc.toObject(WorkerProfile::class.java)
                        if (profile != null) {
                            name = profile.name
                            category = profile.category
                            phone = profile.phone
                            address = profile.address
                            servicesList = profile.services
                            imageLink1 = profile.imageUrls.getOrNull(0) ?: ""
                            imageLink2 = profile.imageUrls.getOrNull(1) ?: ""
                        }
                    }
                    isLoading = false
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile & Work", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
            )
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFE5A937))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                // Personal Info (Preserved)
                item {
                    Text("Information", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                }

                // FREE IMAGE LINKS SECTION
                item {
                    Divider(color = Color.DarkGray)
                    Text("Work Portfolio (Free)", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Paste direct image links from PostImages.org here.", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = imageLink1,
                        onValueChange = { imageLink1 = it },
                        label = { Text("Image URL 1") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://postimg.cc/direct-link.jpg") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = imageLink2,
                        onValueChange = { imageLink2 = it },
                        label = { Text("Image URL 2") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://postimg.cc/direct-link2.jpg") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }

                // Services (Preserved)
                item {
                    Text("Your Services", color = Color(0xFFE5A937), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = newServiceName, onValueChange = { newServiceName = it }, label = { Text("Service") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = newServicePrice, onValueChange = { newServicePrice = it }, label = { Text("Price") }, modifier = Modifier.weight(1f))
                            }
                            Button(onClick = {
                                if (newServiceName.isNotBlank() && newServicePrice.isNotBlank()) {
                                    servicesList = servicesList + WorkerService(newServiceName, newServicePrice)
                                    newServiceName = ""; newServicePrice = ""
                                }
                            }, modifier = Modifier.padding(top = 8.dp).fillMaxWidth()) { Text("Add Service") }
                        }
                    }
                }

                items(servicesList) { service ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${service.serviceName} - ₹${service.price}", color = Color.White)
                            IconButton(onClick = { servicesList = servicesList.filter { it != service } }) {
                                Icon(Icons.Default.Delete, null, tint = Color.Red)
                            }
                        }
                    }
                }

                // SAVE BUTTON
                item {
                    Button(
                        onClick = {
                            if (currentUser != null) {
                                isSaving = true
                                val finalImageUrls = listOfNotNull(
                                    imageLink1.ifBlank { null },
                                    imageLink2.ifBlank { null }
                                )
                                val data = mapOf(
                                    "uid" to currentUser.uid,
                                    "name" to name,
                                    "category" to category,
                                    "phone" to phone,
                                    "address" to address,
                                    "services" to servicesList,
                                    "imageUrls" to finalImageUrls
                                )
                                db.collection("workers").document(currentUser.uid)
                                    .set(data, com.google.firebase.firestore.SetOptions.merge())
                                    .addOnSuccessListener {
                                        isSaving = false
                                        onBack()
                                    }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A937)),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (isSaving) CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                        else Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}