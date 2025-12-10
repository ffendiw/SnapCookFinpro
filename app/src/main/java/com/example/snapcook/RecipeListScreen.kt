package com.example.snapcook

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun RecipeListScreen(navController: NavController, autoFocusSearch: Boolean) {
    var searchQuery by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    // Warna Tema
    val deepRed = Color(0xFF990000)
    val searchBarBg = Color(0xFF752828)

    LaunchedEffect(Unit) {
        if (autoFocusSearch) {
            focusRequester.requestFocus()
        }
    }

    Scaffold(
        containerColor = deepRed,
        topBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                // Tombol Kembali
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black // Ikon hitam sesuai gambar
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Bar dengan tombol Close (X)
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Seacrh", color = Color.White) }, // Placeholder putih
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .focusRequester(focusRequester),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = searchBarBg,
                        unfocusedContainerColor = searchBarBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                            }
                        } else {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // --- BAGIAN FILTER TOMBOL KUNING ---
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val filters = listOf("Diet Food's", "Child Food's", "Pregnant Food's", "Elderly Food's")
                items(filters) { filterName ->
                    FilterChipButton(text = filterName)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- DAFTAR RESEP ---
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Contoh Data Dummy
                items(3) { index ->
                    val titles = listOf("Capcay Udang", "Cah kangkung udang", "Brokoli udang saus tiram")
                    val descs = listOf("Deskripsi singkat...", "Deskripsi singkat...", "Deskripsi singkat...")

                    RecipeListItem(title = titles.getOrElse(index) { "Resep" })
                }
            }
        }
    }
}

// --- KOMPONEN TOMBOL FILTER (YANG BISA BERUBAH WARNA) ---
@Composable
fun FilterChipButton(text: String) {
    // State: Apakah tombol sedang aktif (Kuning) atau tidak (Putih)?
    // Default kita set true (Kuning) sesuai gambar, atau false jika mau putih duluan.
    var isSelected by remember { mutableStateOf(true) }

    val backgroundColor = if (isSelected) Color(0xFFFFC107) else Color.White // Kuning <-> Putih
    val textColor = Color.Black

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50)) // Bentuk lonjong
            .background(backgroundColor)
            // Logika Klik: Ubah status isSelected (true jadi false, false jadi true)
            .clickable { isSelected = !isSelected }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// --- KOMPONEN ITEM RESEP (GAMBAR KIRI, TEKS KANAN) ---
@Composable
fun RecipeListItem(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Gambar Bulat/Lonjong
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.size(100.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.snapcook_logo), // Ganti dengan gambar makanan
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Teks Judul
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )
    }
}