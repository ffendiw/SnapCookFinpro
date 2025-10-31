package com.example.snapcook // Pastikan package Anda benar

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.snapcook.ui.theme.SnapcookTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Warna background gradien
    val lightYellow = Color(0xFFF0F4C3)
    val lightGreen = Color(0xFFE6EE9C)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("register", color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = lightYellow
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Background gradien dikembalikan
                .background(Brush.verticalGradient(listOf(lightYellow, lightGreen)))
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.snapcook_logo),
                contentDescription = "Snapcook Logo",
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .aspectRatio(1f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    // --- PERUBAHAN DI SINI ---
                    // Modifier .border(...) telah dihapus
                    // RoundedCornerShape dan BorderStroke juga tidak diperlukan lagi
                    .padding(24.dp), // Padding ini tetap ada di dalam Column form
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Form Username
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Form Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Form Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { /* TODO: Logika Lupa Password */ }) {
                    Text("Forgot password?")
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Tombol Register
                Button(
                    onClick = {
                        if (email.isNotBlank() && password.isNotBlank() && username.isNotBlank()) {
                            isLoading = true
                            scope.launch {
                                try {
                                    auth.createUserWithEmailAndPassword(email, password).await()
                                    isLoading = false
                                    Toast.makeText(context, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                                    navController.navigate("sign_in") {
                                        popUpTo("welcome")
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF37474F)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text("Register", color = Color.White)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    SnapcookTheme {
        // Menambahkan background gradien ke preview agar terlihat jelas
        Box(modifier = Modifier.background(Brush.verticalGradient(listOf(Color(0xFFF0F4C3), Color(0xFFE6EE9C))))) {
            RegisterScreen(navController = rememberNavController())
        }
    }
}