package com.example.kaushalyaapp

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    val sharedPrefs = context.getSharedPreferences("KaushalyaPrefs", Context.MODE_PRIVATE)
    val savedAccountsSet = sharedPrefs.getStringSet("saved_accounts_list", emptySet()) ?: emptySet()
    val accountsList = savedAccountsSet.map { it.split("|||") }.filter { it.size == 2 }.map { Pair(it[0], it[1]) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    fun saveAccountToMemory(newEmail: String, newPass: String) {
        val currentSet = sharedPrefs.getStringSet("saved_accounts_list", mutableSetOf()) ?: mutableSetOf()
        val updatedSet = currentSet.toMutableSet()
        updatedSet.add("$newEmail|||$newPass")
        sharedPrefs.edit().putStringSet("saved_accounts_list", updatedSet).apply()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_login),
            contentDescription = "Login Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
        )

        // BRANDING AT THE TOP (Moved Higher)
        Column(
            modifier = Modifier.fillMaxSize().padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "KAUSHALYA",
                fontSize = 50.sp, // Larger size
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF00FF00), // Shining Vibrant Green
                letterSpacing = 4.sp
            )
            Text(
                text = "KARNATAKA",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 8.sp
            )
        }

        // FORM IN THE CENTER
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp)) // Offset for the top branding

            Text(
                text = if (isLogin) "Welcome Back" else "Create Account",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(32.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { if (accountsList.isNotEmpty()) expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    leadingIcon = { Icon(Icons.Default.Email, null, tint = Color.LightGray) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00FF00),
                        unfocusedBorderColor = Color.Gray
                    )
                )

                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    accountsList.forEach { account ->
                        DropdownMenuItem(
                            text = { Text(account.first) },
                            onClick = { email = account.first; password = account.second; expanded = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.LightGray) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00FF00),
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFF00FF00))
            } else {
                Button(
                    onClick = {
                        if (email.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isLoading = true
                        if (isLogin) {
                            auth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener { saveAccountToMemory(email, password); isLoading = false; onAuthSuccess() }
                                .addOnFailureListener { isLoading = false; Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show() }
                        } else {
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnSuccessListener { result ->
                                    val user = result.user
                                    if (user != null) {
                                        saveAccountToMemory(email, password)
                                        db.collection("users").document(user.uid).set(UserProfile(uid = user.uid, email = email))
                                            .addOnSuccessListener { isLoading = false; onAuthSuccess() }
                                    }
                                }
                                .addOnFailureListener { isLoading = false; Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF00)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(if (isLogin) "LOGIN" else "REGISTER", color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }

                TextButton(onClick = { isLogin = !isLogin }) {
                    Text(
                        text = if (isLogin) "New here? Register Now" else "Have an account? Login",
                        color = Color(0xFF00FF00),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}