//package com.example.snapcook
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.LazyRow
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.filled.Close
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.focus.FocusRequester
//import androidx.compose.ui.focus.focusRequester
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//
//@Composable
//fun RecipeListScreen(navController: NavController, autoFocusSearch: Boolean) {
//    var searchQuery by remember { mutableStateOf("") }
//    val focusRequester = remember { FocusRequester() }
//
//    // Warna Tema
//    val deepRed = Color(0xFF990000)
//    val searchBarBg = Color(0xFF752828)
//
//    LaunchedEffect(Unit) {
//        if (autoFocusSearch) {
//            focusRequester.requestFocus()
//        }
//    }
//
//    Scaffold(
//        containerColor = deepRed,
//        topBar = {
//            Column(modifier = Modifier.padding(16.dp)) {
//                // Tombol Kembali
//                IconButton(
//                    onClick = { navController.popBackStack() },
//                    modifier = Modifier.align(Alignment.Start)
//                ) {
//                    Icon(
//                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                        contentDescription = "Back",
//                        tint = Color.Black // Ikon hitam sesuai gambar
//                    )
//                }
//
//                Spacer(modifier = Modifier.height(8.dp))
//
//                // Search Bar dengan tombol Close (X)
//                TextField(
//                    value = searchQuery,
//                    onValueChange = { searchQuery = it },
//                    placeholder = { Text("Seacrh", color = Color.White) }, // Placeholder putih
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(50.dp)
//                        .clip(RoundedCornerShape(25.dp))
//                        .focusRequester(focusRequester),
//                    colors = TextFieldDefaults.colors(
//                        focusedContainerColor = searchBarBg,
//                        unfocusedContainerColor = searchBarBg,
//                        focusedIndicatorColor = Color.Transparent,
//                        unfocusedIndicatorColor = Color.Transparent,
//                        focusedTextColor = Color.White,
//                        unfocusedTextColor = Color.White
//                    ),
//                    trailingIcon = {
//                        if (searchQuery.isNotEmpty()) {
//                            IconButton(onClick = { searchQuery = "" }) {
//                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
//                            }
//                        } else {
//                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
//                        }
//                    }
//                )
//            }
//        }
//    ) { paddingValues ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//        ) {
//            // --- BAGIAN FILTER TOMBOL KUNING ---
//            LazyRow(
//                contentPadding = PaddingValues(horizontal = 16.dp),
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                val filters = listOf("Diet Food's", "Child Food's", "Pregnant Food's", "Elderly Food's")
//                items(filters) { filterName ->
//                    FilterChipButton(text = filterName)
//                }
//            }
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            // --- DAFTAR RESEP ---
//            LazyColumn(
//                contentPadding = PaddingValues(horizontal = 16.dp),
//                verticalArrangement = Arrangement.spacedBy(16.dp)
//            ) {
//                // Contoh Data Dummy
//                items(3) { index ->
//                    val titles = listOf("Capcay Udang", "Cah kangkung udang", "Brokoli udang saus tiram")
//                    val descs = listOf("Deskripsi singkat...", "Deskripsi singkat...", "Deskripsi singkat...")
//
//                    RecipeListItem(title = titles.getOrElse(index) { "Resep" })
//                }
//            }
//        }
//    }
//}
//
//// --- KOMPONEN TOMBOL FILTER (YANG BISA BERUBAH WARNA) ---
//@Composable
//fun FilterChipButton(text: String) {
//    // State: Apakah tombol sedang aktif (Kuning) atau tidak (Putih)?
//    // Default kita set true (Kuning) sesuai gambar, atau false jika mau putih duluan.
//    var isSelected by remember { mutableStateOf(true) }
//
//    val backgroundColor = if (isSelected) Color(0xFFFFC107) else Color.White // Kuning <-> Putih
//    val textColor = Color.Black
//
//    Box(
//        modifier = Modifier
//            .clip(RoundedCornerShape(50)) // Bentuk lonjong
//            .background(backgroundColor)
//            // Logika Klik: Ubah status isSelected (true jadi false, false jadi true)
//            .clickable { isSelected = !isSelected }
//            .padding(horizontal = 20.dp, vertical = 10.dp)
//    ) {
//        Text(
//            text = text,
//            color = textColor,
//            fontSize = 14.sp,
//            fontWeight = FontWeight.Medium
//        )
//    }
//}
//
//// --- KOMPONEN ITEM RESEP (GAMBAR KIRI, TEKS KANAN) ---
//@Composable
//fun RecipeListItem(title: String) {
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        // Gambar Bulat/Lonjong
//        Card(
//            shape = RoundedCornerShape(20.dp),
//            modifier = Modifier.size(100.dp)
//        ) {
//            Image(
//                painter = painterResource(id = R.drawable.snapcook_logo), // Ganti dengan gambar makanan
//                contentDescription = null,
//                contentScale = ContentScale.Crop,
//                modifier = Modifier.fillMaxSize()
//            )
//        }
//
//        Spacer(modifier = Modifier.width(16.dp))
//
//        // Teks Judul
//        Text(
//            text = title,
//            color = Color.White,
//            fontSize = 16.sp,
//            fontWeight = FontWeight.Normal
//        )
//    }
//}

package com.example.snapcook

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun RecipeListScreen(navController: NavController, autoFocusSearch: Boolean) {
    var searchQuery by remember { mutableStateOf("") }
    // State untuk menyimpan kategori yang dipilih
    var selectedCategory by remember { mutableStateOf("") }

    var allRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    val deepRed = Color(0xFF990000)
    val searchBarBg = Color(0xFF752828)

    // --- 1. AMBIL DATA DARI FIREBASE ---
    LaunchedEffect(Unit) {
        db.collection("recipes").get()
            .addOnSuccessListener { result ->
                val recipes = result.documents.map { doc ->
                    val imageName = doc.getString("imageUrl") ?: "snapcook_logo"
                    val imageResId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
                    val finalImageId = if (imageResId != 0) imageResId else R.drawable.snapcook_logo

                    Recipe(
                        id = doc.id,
                        title = doc.getString("title") ?: "Tanpa Judul",
                        description = doc.getString("description") ?: "",
                        calories = doc.getString("calories") ?: "0 kcal",
                        imageUrl = finalImageId,
                        ingredients = (doc.get("ingredients") as? List<String>) ?: emptyList(),
                        // Penting: Ambil instructions juga agar Detail Screen bekerja
                        instructions = (doc.get("instructions") as? List<String>) ?: emptyList(),
                        // BACA KATEGORI DARI DATABASE
                        category = doc.getString("category") ?: ""
                    )
                }
                allRecipes = recipes
                isLoading = false
                if (autoFocusSearch) focusRequester.requestFocus()
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            }
    }

    Scaffold(
        containerColor = deepRed,
        topBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.Start)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Recipe...", color = Color.White) },
                    modifier = Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(25.dp)).focusRequester(focusRequester),
                    colors = TextFieldDefaults.colors(focusedContainerColor = searchBarBg, unfocusedContainerColor = searchBarBg, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White) } }
                )
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            // --- BAGIAN TOMBOL KATEGORI ---
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val filters = listOf("Diet Food's", "Child Food's", "Pregnant Food's", "Elderly Food's")
                items(filters) { filterName ->
                    FilterChipButton(
                        text = filterName,
                        isSelected = selectedCategory == filterName,
                        onClick = {
                            selectedCategory = if (selectedCategory == filterName) "" else filterName
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else {
                // --- LOGIKA FILTER ---
                val filteredList = allRecipes.filter { recipe ->
                    // 1. Filter Pencarian Nama
                    val matchSearch = recipe.title.contains(searchQuery, ignoreCase = true)

                    // 2. Filter Kategori
                    val matchCategory = if (selectedCategory.isEmpty()) {
                        true
                    } else {
                        recipe.category.equals(selectedCategory, ignoreCase = true)
                    }

                    matchSearch && matchCategory
                }

                if (filteredList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Tidak ada resep ditemukan", color = Color.White)
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(filteredList) { recipe ->
                            // Perbaikan: Menambahkan onClick navigation
                            RecipeListItem(
                                recipe = recipe,
                                onClick = {
                                    navController.navigate("recipe_detail/${recipe.id}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) Color(0xFFFFC107) else Color.White

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(text = text, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun RecipeListItem(recipe: Recipe, onClick: () -> Unit) { // Sintaks diperbaiki di sini
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. GAMBAR
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.size(100.dp)
        ) {
            Image(
                painter = painterResource(id = recipe.imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 2. TEKS DI SEBELAH KANAN
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // JUDUL
            Text(
                text = recipe.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            // DESKRIPSI
            Text(
                text = recipe.description,
                color = Color.LightGray,
                fontSize = 12.sp,
                maxLines = 2,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // KALORI & KATEGORI
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = recipe.calories,
                    color = Color(0xFFFFC107), // Warna Kuning
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                if (recipe.category.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("|", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = recipe.category,
                        color = Color.Cyan,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}