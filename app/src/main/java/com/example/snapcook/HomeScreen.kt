//package com.example.snapcook
//
//import android.graphics.Bitmap
//import android.widget.Toast
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.LazyRow
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.automirrored.filled.ExitToApp
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material.icons.outlined.BookmarkBorder
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.vector.ImageVector
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.mlkit.vision.common.InputImage
//import com.google.mlkit.vision.label.ImageLabeling
//import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
//
//@Composable
//fun HomeScreen(navController: NavController) {
//    var showProfile by remember { mutableStateOf(false) }
//    val context = LocalContext.current
//
//    // --- STATE UNTUK HASIL FOTO & ML ---
//    var detectedIngredients by remember { mutableStateOf<List<String>>(emptyList()) }
//    var showIngredientResult by remember { mutableStateOf(false) }
//    var showRecipeRecommendations by remember { mutableStateOf(false) }
//    var recommendedRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
//    var isLoadingML by remember { mutableStateOf(false) }
//
//    // --- DATA DUMMY REKOMENDASI ---
//    val placeholderImg = android.R.drawable.ic_menu_gallery
//
//    val allRecipes = listOf(
//        Recipe("1", "Ayam Sayur", "Hidangan klasik hangat..", "350 kcal", placeholderImg,
//            listOf("Chicken", "Broccoli", "Carrot", "Spinach", "Garlic")),
//        Recipe("2", "Sup Krim Jagung", "Creamy dan lezat..", "400 kcal", placeholderImg,
//            listOf("Corn", "Cream", "Milk", "Onion", "Potato")),
//        Recipe("3", "Salad Buah Segar", "Segar dan sehat..", "200 kcal", placeholderImg,
//            listOf("Apple", "Banana", "Grape", "Strawberry", "Orange", "Mango")),
//        Recipe("4", "Udang Saus Padang", "Pedas gurih nikmat..", "300 kcal", placeholderImg,
//            listOf("Shrimp", "Prawn", "Chili", "Tomato", "Garlic", "Onion")),
//        Recipe("5", "Ikan Goreng", "Renyah enak..", "450 kcal", placeholderImg,
//            listOf("Fish", "Garlic", "Turmeric", "Lime")),
//        Recipe("6", "Telur Dadar Spesial", "Simpel dan enak..", "150 kcal", placeholderImg,
//            listOf("Egg", "Onion", "Chili", "Pepper")),
//        Recipe("7", "Tumis Kangkung", "Sehat hijau..", "100 kcal", placeholderImg,
//            listOf("Spinach", "Kale", "Garlic", "Chili", "Tomato"))
//    )
//
//    // --- FUNGSI ML KIT (SENSITIVITAS TINGGI UNTUK OBJEK KECIL) ---
//    fun analyzeImage(bitmap: Bitmap) {
//        isLoadingML = true
//        val image = InputImage.fromBitmap(bitmap, 0)
//
//        // 1. OPSI KHUSUS: Set Confidence Threshold sangat rendah (0.15f)
//        // Agar objek kecil/bg (tomat, bawang di pojok) tetap terdeteksi
//        val options = ImageLabelerOptions.Builder()
//            .setConfidenceThreshold(0.15f)
//            .build()
//
//        val labeler = ImageLabeling.getClient(options)
//
//        // --- DAFTAR PUTIH (DIPERLUAS LAGI) ---
//        val allowedIngredients = setOf(
//            // Kategori Umum
//            "food", "vegetable", "fruit", "dish", "meal", "breakfast", "lunch", "dinner",
//            "ingredient", "cuisine", "recipe", "whole food", "produce", "natural foods",
//
//            // Daging & Unggas
//            "chicken", "hen", "rooster", "poultry", "fowl",
//            "meat", "raw meat", "flesh", "animal product", "fillet", "steak", "red meat",
//            "beef", "pork", "lamb", "mutton", "seafood", "fish", "salmon", "tuna", "shrimp", "prawn",
//
//            // Sayuran & Bumbu (Tambahkan: Plant, Herb, Spice, Root)
//            "tomato", "potato", "onion", "garlic", "carrot", "broccoli", "spinach",
//            "cabbage", "lettuce", "cucumber", "pepper", "chili", "mushroom", "corn",
//            "eggplant", "bean", "kale", "ginger", "turmeric", "pumpkin", "squash",
//            "herb", "leaf", "plant", "root vegetable", "local food", "vegan nutrition",
//            "parsley", "basil", "rosemary", "coriander", "celery",
//
//            // Buah
//            "apple", "banana", "orange", "lemon", "lime", "citrus", "strawberry", "grape",
//            "mango", "pineapple", "watermelon", "melon", "avocado", "coconut", "berry",
//
//            // Lainnya
//            "rice", "noodle", "pasta", "bread", "cheese", "milk", "cream", "egg", "tofu", "tempeh", "oil", "sauce"
//        )
//
//        labeler.process(image)
//            .addOnSuccessListener { labels ->
//                // DEBUG LOG: Tampilkan SEMUA yang dilihat AI (termasuk yang confidence rendah)
//                val rawDebug = labels.joinToString { "${it.text} (${String.format("%.2f", it.confidence)})" }
//                // Uncomment baris di bawah ini jika ingin melihat hasil mentahnya di layar
//                // Toast.makeText(context, "Raw: $rawDebug", Toast.LENGTH_LONG).show()
//
//                val ingredients = labels
//                    // Tidak perlu filter confidence manual lagi karena sudah di-set di options
//                    .map { label ->
//                        val text = label.text.lowercase()
//                        // MAPPING: Ubah istilah teknis jadi istilah umum yang mudah dipahami user
//                        when {
//                            text.contains("poultry") || text.contains("fowl") || text.contains("galliformes") -> "Chicken"
//                            text.contains("flesh") || text.contains("raw meat") || text.contains("red meat") -> "Meat"
//                            text.contains("herb") || text.contains("leaf") || text.contains("plant") -> "Vegetable/Herb"
//                            text.contains("citrus") -> "Lemon/Lime"
//                            text.contains("root") || text.contains("allium") -> "Onion/Garlic"
//                            else -> label.text
//                        }
//                    }
//                    // FILTER: Cek whitelist
//                    .filter { detectedText ->
//                        allowedIngredients.any { allowed ->
//                            detectedText.contains(allowed, ignoreCase = true) ||
//                                    allowed.contains(detectedText, ignoreCase = true)
//                        }
//                    }
//                    .distinct()
//
//                detectedIngredients = ingredients
//                isLoadingML = false
//
//                if (ingredients.isNotEmpty()) {
//                    showIngredientResult = true
//                } else {
//                    Toast.makeText(context, "Objek terlalu kecil atau tidak dikenal.\nDeteksi: $rawDebug", Toast.LENGTH_LONG).show()
//                }
//            }
//            .addOnFailureListener { e ->
//                isLoadingML = false
//                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
//            }
//    }
//
//    // --- LAUNCHER KAMERA ---
//    val cameraLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.TakePicturePreview()
//    ) { bitmap ->
//        if (bitmap != null) {
//            analyzeImage(bitmap)
//        }
//    }
//
//    val deepRed = Color(0xFF990000)
//    val searchBarColor = Color(0xFF752828)
//    val iconYellow = Color(0xFFFFC107)
//
//    Box(modifier = Modifier.fillMaxSize()) {
//        Scaffold(containerColor = deepRed) { paddingValues ->
//            Column(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(paddingValues)
//                    .padding(horizontal = 24.dp)
//                    .verticalScroll(rememberScrollState())
//            ) {
//                Spacer(modifier = Modifier.height(16.dp))
//                // --- TOP BAR ---
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.SpaceBetween
//                ) {
//                    Box(modifier = Modifier.weight(1f).height(50.dp)) {
//                        TextField(
//                            value = "", onValueChange = {},
//                            placeholder = { Text("Search", color = Color.LightGray) },
//                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(25.dp)),
//                            colors = TextFieldDefaults.colors(
//                                focusedContainerColor = searchBarColor,
//                                unfocusedContainerColor = searchBarColor,
//                                focusedIndicatorColor = Color.Transparent,
//                                unfocusedIndicatorColor = Color.Transparent
//                            ),
//                            trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
//                            readOnly = true
//                        )
//                    }
//                    Spacer(modifier = Modifier.width(16.dp))
//                    Box(
//                        modifier = Modifier
//                            .size(50.dp)
//                            .clip(CircleShape)
//                            .background(Color.White)
//                            .clickable { showProfile = true },
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Black)
//                    }
//                }
//
//                Spacer(modifier = Modifier.height(24.dp))
//
//                // --- MENU SECTION ---
//                Text("Menu", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
//                Spacer(modifier = Modifier.height(16.dp))
//                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
//                    MenuButton(Icons.Default.Restaurant, iconYellow) { navController.navigate("recipe_list") }
//                    MenuButton(Icons.Outlined.BookmarkBorder, iconYellow) { navController.navigate("saved_recipes") }
//
//                    // TOMBOL KAMERA
//                    MenuButton(Icons.Default.CameraAlt, iconYellow) {
//                        try {
//                            cameraLauncher.launch(null)
//                        } catch (e: Exception) {
//                            Toast.makeText(context, "Gagal membuka kamera", Toast.LENGTH_SHORT).show()
//                        }
//                    }
//
//                    MenuButton(Icons.Default.AccessTime, iconYellow) {}
//                }
//
//                Spacer(modifier = Modifier.height(24.dp))
//
//                // --- LIST REKOMENDASI HOME ---
//                Text("Recommendation", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
//                Spacer(modifier = Modifier.height(16.dp))
//                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
//                    items(allRecipes.take(3)) { recipe -> FoodCard(recipe) }
//                }
//
//                Spacer(modifier = Modifier.height(24.dp))
//
//                // --- LIST VIRAL FOOD ---
//                Text("Viral Food", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
//                Spacer(modifier = Modifier.height(16.dp))
//                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
//                    items(allRecipes.takeLast(3)) { recipe -> FoodCard(recipe) }
//                }
//
//                Spacer(modifier = Modifier.height(100.dp))
//            }
//        }
//
//        // --- OVERLAYS ---
//
//        // 1. Loading Indicator
//        if (isLoadingML) {
//            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.5f)), contentAlignment = Alignment.Center) {
//                CircularProgressIndicator(color = iconYellow)
//            }
//        }
//
//        // 2. Ingredient Result Overlay (Tengah) - Hasil Scan
//        if (showIngredientResult) {
//            IngredientResultOverlay(
//                ingredients = detectedIngredients,
//                onDismiss = { showIngredientResult = false },
//                onGetRecommendation = {
//                    val results = allRecipes.filter { recipe ->
//                        recipe.ingredients.any { ingredientRecipe ->
//                            detectedIngredients.any { ingredientDetected ->
//                                ingredientRecipe.contains(ingredientDetected, ignoreCase = true)
//                            }
//                        }
//                    }
//                    recommendedRecipes = if (results.isNotEmpty()) results else allRecipes.take(2)
//                    showIngredientResult = false
//                    showRecipeRecommendations = true
//                }
//            )
//        }
//
//        // 3. Recipe Recommendation Overlay (Kanan)
//        if (showRecipeRecommendations) {
//            RecipeRecommendationOverlay(
//                recipes = recommendedRecipes,
//                onBack = {
//                    showRecipeRecommendations = false
//                    showIngredientResult = true
//                }
//            )
//        }
//
//        // 4. Profile Overlay
//        if (showProfile) {
//            ProfileOverlay(onDismiss = { showProfile = false }, onLogout = {
//                FirebaseAuth.getInstance().signOut()
//                navController.navigate("welcome") { popUpTo(0) }
//            })
//        }
//    }
//}
//
//// --- SUB-KOMPONEN UI ---
//
//@Composable
//fun IngredientResultOverlay(
//    ingredients: List<String>,
//    onDismiss: () -> Unit,
//    onGetRecommendation: () -> Unit
//) {
//    Box(
//        modifier = Modifier.fillMaxSize().background(Color(0xFF990000))
//    ) {
//        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
//            IconButton(onClick = onDismiss) {
//                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black, modifier = Modifier.size(32.dp))
//            }
//            Spacer(modifier = Modifier.height(24.dp))
//            Text("List Of Ingredients", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
//            Spacer(modifier = Modifier.height(24.dp))
//
//            // JIKA KOSONG -> Tampilkan Pesan "Tidak Ditemukan"
//            if (ingredients.isEmpty()) {
//                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
//                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Text(
//                            "Maaf, tidak ada bahan makanan\nyang terdeteksi dengan jelas.",
//                            color = Color.White,
//                            textAlign = TextAlign.Center,
//                            fontSize = 16.sp
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Text(
//                            "Coba foto lebih dekat atau pastikan cahaya cukup.",
//                            color = Color.LightGray,
//                            textAlign = TextAlign.Center,
//                            fontSize = 12.sp
//                        )
//                    }
//                }
//            } else {
//                // JIKA ADA -> Tampilkan List
//                LazyColumn(modifier = Modifier.weight(1f)) {
//                    items(ingredients) { item ->
//                        Box(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(vertical = 8.dp)
//                                .clip(RoundedCornerShape(20.dp))
//                                .background(Color(0xFFFFC107))
//                                .padding(16.dp)
//                        ) {
//                            Text(item, color = Color.Black, fontWeight = FontWeight.Bold)
//                        }
//                    }
//                }
//            }
//
//            // Tombol di bawah
//            Button(
//                onClick = {
//                    if (ingredients.isEmpty()) onDismiss() // Kalau kosong, tombol jadi "Coba Lagi" (Tutup)
//                    else onGetRecommendation()
//                },
//                modifier = Modifier.fillMaxWidth().height(56.dp),
//                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
//                shape = RoundedCornerShape(28.dp)
//            ) {
//                Text(
//                    if (ingredients.isEmpty()) "Coba Lagi" else "Recommendation",
//                    color = Color(0xFF990000),
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 16.sp
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun RecipeRecommendationOverlay(recipes: List<Recipe>, onBack: () -> Unit) {
//    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF990000))) {
//        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                IconButton(onClick = onBack) {
//                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black, modifier = Modifier.size(32.dp))
//                }
//                Text("Resep dari AI", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(start = 8.dp))
//            }
//            Spacer(modifier = Modifier.height(16.dp))
//
//            if (recipes.isEmpty()) {
//                Text("Belum ada resep yang cocok dengan bahan tersebut.", color = Color.White)
//            } else {
//                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
//                    items(recipes) { recipe ->
//                        Row(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .clip(RoundedCornerShape(16.dp))
//                                .padding(4.dp),
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            Image(
//                                painter = painterResource(id = recipe.imageUrl),
//                                contentDescription = null,
//                                contentScale = ContentScale.Crop,
//                                modifier = Modifier
//                                    .size(80.dp)
//                                    .clip(RoundedCornerShape(12.dp))
//                                    .background(Color.Gray)
//                            )
//                            Spacer(modifier = Modifier.width(16.dp))
//                            Column {
//                                Text(recipe.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                                Text(recipe.calories, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
//                                Text(recipe.ingredients.take(3).joinToString(", "), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1)
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun MenuButton(icon: ImageVector, color: Color, onClick: () -> Unit) {
//    Box(
//        modifier = Modifier
//            .size(60.dp)
//            .clip(RoundedCornerShape(16.dp))
//            .background(color)
//            .clickable { onClick() },
//        contentAlignment = Alignment.Center
//    ) {
//        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(30.dp), tint = Color.Black)
//    }
//}
//
//// --- FOOD CARD DENGAN TOMBOL SAVE ---
//@Composable
//fun FoodCard(recipe: Recipe) {
//    val context = LocalContext.current
//    val db = FirebaseFirestore.getInstance()
//    val auth = FirebaseAuth.getInstance()
//    val currentUser = auth.currentUser
//
//    var isSaved by remember { mutableStateOf(false) }
//
//    LaunchedEffect(currentUser, recipe.id) {
//        if (currentUser != null) {
//            db.collection("users").document(currentUser.uid)
//                .collection("saved_recipes")
//                .document(recipe.id)
//                .get()
//                .addOnSuccessListener { document ->
//                    if (document.exists()) {
//                        isSaved = true
//                    }
//                }
//        }
//    }
//
//    Card(
//        modifier = Modifier.width(160.dp).height(220.dp),
//        shape = RoundedCornerShape(16.dp),
//        colors = CardDefaults.cardColors(containerColor = Color.White)
//    ) {
//        Column {
//            Box(modifier = Modifier.height(120.dp).fillMaxWidth().background(Color.Gray)) {
//                Image(
//                    painter = painterResource(id = recipe.imageUrl),
//                    contentDescription = null,
//                    contentScale = ContentScale.Crop,
//                    modifier = Modifier.fillMaxSize()
//                )
//
//                IconButton(
//                    onClick = {
//                        if (currentUser != null) {
//                            val docRef = db.collection("users").document(currentUser.uid)
//                                .collection("saved_recipes").document(recipe.id)
//
//                            if (isSaved) {
//                                docRef.delete().addOnSuccessListener {
//                                    isSaved = false
//                                    Toast.makeText(context, "Dihapus dari simpanan", Toast.LENGTH_SHORT).show()
//                                }
//                            } else {
//                                val data = hashMapOf(
//                                    "id" to recipe.id,
//                                    "title" to recipe.title,
//                                    "calories" to recipe.calories,
//                                    "description" to recipe.description
//                                )
//                                docRef.set(data).addOnSuccessListener {
//                                    isSaved = true
//                                    Toast.makeText(context, "Disimpan!", Toast.LENGTH_SHORT).show()
//                                }
//                            }
//                        } else {
//                            Toast.makeText(context, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
//                        }
//                    },
//                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
//                ) {
//                    Icon(
//                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
//                        contentDescription = "Save",
//                        tint = if (isSaved) Color(0xFFFFC107) else Color.White
//                    )
//                }
//            }
//
//            Column(modifier = Modifier.padding(12.dp)) {
//                Text(recipe.title, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1)
//                Text(recipe.calories, fontSize = 12.sp, color = Color.Gray)
//            }
//        }
//    }
//}
//
//@Composable
//fun ProfileOverlay(
//    onDismiss: () -> Unit,
//    onLogout: () -> Unit
//) {
//    val auth = FirebaseAuth.getInstance()
//    val firestore = FirebaseFirestore.getInstance()
//    val currentUser = auth.currentUser
//    var username by remember { mutableStateOf("Loading...") }
//    var email by remember { mutableStateOf(currentUser?.email ?: "") }
//
//    LaunchedEffect(currentUser) {
//        currentUser?.uid?.let { uid ->
//            firestore.collection("users").document(uid).get().addOnSuccessListener { document ->
//                if (document != null && document.exists()) username = document.getString("username") ?: "User"
//            }
//        }
//    }
//
//    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onDismiss() }, contentAlignment = Alignment.TopCenter) {
//        Card(modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.6f).padding(top = 50.dp).clickable(enabled = false) {}, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF686868))) {
//            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
//                IconButton(onClick = { onDismiss() }, modifier = Modifier.align(Alignment.TopStart)) {
//                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
//                }
//                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
//                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(70.dp), tint = Color.Black)
//                    Spacer(modifier = Modifier.height(24.dp))
//                    Text(username, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
//                    Text(email, color = Color.White, fontSize = 14.sp)
//                }
//                Row(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).clickable { onLogout() }, verticalAlignment = Alignment.CenterVertically) {
//                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.White); Text("Log out", color = Color.White, fontWeight = FontWeight.Bold)
//                }
//            }
//        }
//    }
//}

package com.example.snapcook

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.snapcook.ml.ModelUnquant
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp

@Composable
fun HomeScreen(navController: NavController) {
    var showProfile by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    // --- STATE KERANJANG ---
    var basketIngredients by remember { mutableStateOf<List<String>>(emptyList()) }
    var currentDetectedItem by remember { mutableStateOf("") }

    var showScanOverlay by remember { mutableStateOf(false) }
    var showRecipeRecommendations by remember { mutableStateOf(false) }

    var allRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var recommendedRecipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }

    var isLoadingML by remember { mutableStateOf(false) }
    var isFetchingData by remember { mutableStateOf(true) }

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
                        instructions = (doc.get("instructions") as? List<String>) ?: emptyList(),
                        category = doc.getString("category") ?: ""
                    )
                }
                allRecipes = recipes
                isFetchingData = false
            }
    }

    // --- 2. FUNGSI KAMERA (TFLITE) ---
    fun analyzeImage(bitmap: Bitmap) {
        isLoadingML = true
        try {
            val model = ModelUnquant.newInstance(context)
            val imageProcessor = ImageProcessor.Builder()
                .add(ResizeOp(224, 224, ResizeOp.ResizeMethod.BILINEAR))
                .add(NormalizeOp(0f, 255f))
                .build()

            var tensorImage = TensorImage(DataType.FLOAT32)
            tensorImage.load(bitmap)
            tensorImage = imageProcessor.process(tensorImage)

            val outputs = model.process(tensorImage.tensorBuffer)
            val outputBuffer = outputs.outputFeature0AsTensorBuffer
            val scores = outputBuffer.floatArray

            // === DAFTAR LABEL ===
            val myLabels = listOf(
                "Telur", "Tomat", "Telur Kampung", "Cabai Merah Besar",
                "Buah Pir", "Ayam", "Selada", "Kosong"
            )

            var maxScore = 0f
            var maxIndex = -1
            for (i in scores.indices) {
                if (scores[i] > maxScore) { maxScore = scores[i]; maxIndex = i }
            }

            if (maxIndex != -1 && maxIndex < myLabels.size) {
                var label = myLabels[maxIndex]

                // TRIK: Jika AI deteksi Telur Kampung, anggap saja Telur
                if (label.equals("Telur Kampung", ignoreCase = true)) {
                    label = "Telur"
                }

                if (maxScore > 0.45f && !label.equals("Kosong", ignoreCase = true)) {
                    currentDetectedItem = label
                } else {
                    currentDetectedItem = "Tidak Dikenal"
                }
            } else {
                currentDetectedItem = "Gagal Deteksi"
            }

            model.close()
            isLoadingML = false
            showScanOverlay = true

        } catch (e: Exception) {
            isLoadingML = false
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) analyzeImage(bitmap)
    }

    val deepRed = Color(0xFF990000)
    val searchBarColor = Color(0xFF752828)
    val iconYellow = Color(0xFFFFC107)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(containerColor = deepRed) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // --- PERBAIKAN DI SINI ---
                    Box(modifier = Modifier.weight(1f).height(50.dp)) {
                        TextField(
                            value = "", onValueChange = {},
                            placeholder = { Text("Search", color = Color.LightGray) },
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(25.dp)),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = searchBarColor,
                                unfocusedContainerColor = searchBarColor,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledContainerColor = searchBarColor,
                                disabledTextColor = Color.White,
                                disabledPlaceholderColor = Color.LightGray
                            ),
                            trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                            readOnly = true,
                            enabled = false
                        )

                        // OVERLAY KLIK (Sekarang ada di dalam Box yang benar)
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { navController.navigate("recipe_list?autoFocus=true") }
                        )
                    }
                    // -------------------------

                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { showProfile = true },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Person, contentDescription = null, tint = Color.Black) }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Menu
                Text("Menu", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MenuButton(Icons.Default.Restaurant, iconYellow) { navController.navigate("recipe_list") }
                    MenuButton(Icons.Outlined.BookmarkBorder, iconYellow) { navController.navigate("saved_recipes") }
                    MenuButton(Icons.Default.CameraAlt, iconYellow) {
                        basketIngredients = emptyList() // Reset keranjang
                        try { cameraLauncher.launch(null) } catch (e: Exception) { }
                    }
                    MenuButton(Icons.Default.AccessTime, iconYellow) {
                        navController.navigate("history")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- REKOMENDASI (KLIK AKTIF) ---
                Text("Recommendation", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                if (isFetchingData) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(allRecipes.take(3)) { recipe ->
                            FoodCard(
                                recipe = recipe,
                                onClick = {
                                    addToHistory(recipe, context)
                                    navController.navigate("recipe_detail/${recipe.id}")
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- VIRAL FOOD (KLIK AKTIF) ---
                Text("Viral Food", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                if (!isFetchingData) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(allRecipes.takeLast(3)) { recipe ->
                            FoodCard(
                                recipe = recipe,
                                onClick = {
                                    addToHistory(recipe, context)
                                    navController.navigate("recipe_detail/${recipe.id}")
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // --- OVERLAYS ---
        if (isLoadingML) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.7f)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = iconYellow)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Sedang menganalisa...", color = Color.White)
                }
            }
        }

        if (showScanOverlay) {
            ScanResultOverlay(
                detectedItem = currentDetectedItem,
                currentBasket = basketIngredients,
                onAddItem = {
                    if (currentDetectedItem != "Tidak Dikenal" && currentDetectedItem != "Gagal Deteksi") {
                        if (!basketIngredients.contains(currentDetectedItem)) {
                            basketIngredients = basketIngredients + currentDetectedItem
                        }
                    }
                },
                onRemoveItem = { item -> basketIngredients = basketIngredients - item },
                onScanAgain = { try { cameraLauncher.launch(null) } catch (e: Exception) { } },
                onGetRecommendation = {
                    val translationMap = mapOf(
                        "ayam" to "chicken", "telur" to "egg", "telur kampung" to "egg",
                        "tomat" to "tomato", "wortel" to "carrot", "bayam" to "spinach",
                        "selada" to "lettuce", "buah pir" to "pear", "cabai merah besar" to "chili"
                    )

                    val results = allRecipes.map { recipe ->
                        val matchCount = basketIngredients.count { userItem ->
                            val keywordIndo = userItem.lowercase()
                            val keywordEng = translationMap[keywordIndo] ?: keywordIndo

                            val isIngredientMatch = recipe.ingredients.any { dbIngredient ->
                                dbIngredient.contains(keywordIndo, ignoreCase = true) ||
                                        dbIngredient.contains(keywordEng, ignoreCase = true)
                            }
                            val isTitleMatch = recipe.title.contains(keywordIndo, ignoreCase = true)
                            isIngredientMatch || isTitleMatch
                        }
                        Pair(recipe, matchCount)
                    }
                        .filter { it.second > 0 }
                        .sortedByDescending { it.second }
                        .map { it.first }

                    recommendedRecipes = results
                    showScanOverlay = false
                    showRecipeRecommendations = true
                },
                onDismiss = { showScanOverlay = false }
            )
        }

        if (showRecipeRecommendations) {
            RecipeRecommendationOverlay(
                recipes = recommendedRecipes,
                onBack = {
                    showRecipeRecommendations = false
                    showScanOverlay = true
                },
                onRecipeClick = { recipe ->
                    addToHistory(recipe, context)
                    navController.navigate("recipe_detail/${recipe.id}")
                }
            )
        }

        if (showProfile) {
            ProfileOverlay(onDismiss = { showProfile = false }, onLogout = {
                FirebaseAuth.getInstance().signOut()
                navController.navigate("welcome") { popUpTo(0) }
            })
        }
    }
}

// --- FUNGSI BANTUAN ---
fun addToHistory(recipe: Recipe, context: android.content.Context) {
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    if (currentUser != null) {
        val imageName = try {
            context.resources.getResourceEntryName(recipe.imageUrl)
        } catch (e: Exception) {
            "snapcook_logo"
        }

        val historyData = hashMapOf(
            "recipeId" to recipe.id,
            "title" to recipe.title,
            "calories" to recipe.calories,
            "imageUrl" to imageName,
            "timestamp" to com.google.firebase.Timestamp.now()
        )

        db.collection("users").document(currentUser.uid)
            .collection("scan_history")
            .add(historyData)
    }
}

// --- SCAN UI ---
@Composable
fun ScanResultOverlay(
    detectedItem: String,
    currentBasket: List<String>,
    onAddItem: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onScanAgain: () -> Unit,
    onGetRecommendation: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF990000))) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }
                Text("Hasil Scan", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("AI Mendeteksi:", fontSize = 14.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(detectedItem, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(modifier = Modifier.height(16.dp))
                    if (detectedItem != "Tidak Dikenal" && detectedItem != "Gagal Deteksi") {
                        Button(onClick = onAddItem, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107)), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Masukkan ke Keranjang", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("Coba foto ulang.", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Keranjang Bahan:", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(currentBasket) { item ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF752828))) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFFFFC107))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(item, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onRemoveItem(item) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus", tint = Color.Red)
                            }
                        }
                    }
                }
                if (currentBasket.isEmpty()) item { Text("Belum ada bahan.", color = Color.LightGray) }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = onScanAgain, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Foto Lagi", color = Color.White)
                }
                Button(onClick = onGetRecommendation, enabled = currentBasket.isNotEmpty(), modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                    Text("Cari Resep", color = Color(0xFF990000), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- RECOMMENDATION OVERLAY ---
@Composable
fun RecipeRecommendationOverlay(
    recipes: List<Recipe>,
    onBack: () -> Unit,
    onRecipeClick: (Recipe) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF990000))) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(32.dp)) }
                Text("Resep Cocok Untukmu", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(start = 8.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (recipes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Tidak ada resep yang cocok\ndengan kombinasi bahan ini.", color = Color.White, textAlign = TextAlign.Center, fontSize = 16.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(recipes) { recipe ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .clickable { onRecipeClick(recipe) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = recipe.imageUrl),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(Color.Gray)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(recipe.title, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(recipe.calories, color = Color.Gray, fontSize = 14.sp)
                                Text("Bahan cocok!", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ... (PROFILE OVERLAY & MENU BUTTON) ...
@Composable
fun MenuButton(icon: ImageVector, color: Color, onClick: () -> Unit) {
    Box(modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp)).background(color).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(30.dp), tint = Color.Black)
    }
}

@Composable
fun ProfileOverlay(onDismiss: () -> Unit, onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser
    var username by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    LaunchedEffect(currentUser) { currentUser?.uid?.let { uid -> firestore.collection("users").document(uid).get().addOnSuccessListener { document -> if (document != null && document.exists()) username = document.getString("username") ?: "User" } } }
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onDismiss() }, contentAlignment = Alignment.TopCenter) { Card(modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.6f).padding(top = 50.dp).clickable(enabled = false) {}, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF686868))) { Box(modifier = Modifier.fillMaxSize().padding(16.dp)) { IconButton(onClick = { onDismiss() }, modifier = Modifier.align(Alignment.TopStart)) { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) }; Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(70.dp), tint = Color.Black); Spacer(modifier = Modifier.height(24.dp)); Text(username, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White); Text(email, color = Color.White, fontSize = 14.sp) }; Row(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).clickable { onLogout() }, verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.White); Text("Log out", color = Color.White, fontWeight = FontWeight.Bold) } } } }
}

@Composable
fun FoodCard(recipe: Recipe, onClick: () -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    var isSaved by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser, recipe.id) { if (currentUser != null) { db.collection("users").document(currentUser.uid).collection("saved_recipes").document(recipe.id).get().addOnSuccessListener { if (it.exists()) isSaved = true } } }

    Card(
        modifier = Modifier
            .width(160.dp)
            .height(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Box(modifier = Modifier.height(120.dp).fillMaxWidth().background(Color.Gray)) {
                Image(painter = painterResource(id = recipe.imageUrl), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                IconButton(onClick = {
                    if (currentUser != null) {
                        val docRef = db.collection("users").document(currentUser.uid).collection("saved_recipes").document(recipe.id)
                        if (isSaved) {
                            docRef.delete().addOnSuccessListener { isSaved = false; Toast.makeText(context, "Dihapus", Toast.LENGTH_SHORT).show() }
                        } else {
                            val imageName = try { context.resources.getResourceEntryName(recipe.imageUrl) } catch (e: Exception) { "snapcook_logo" }
                            val data = hashMapOf("id" to recipe.id, "title" to recipe.title, "calories" to recipe.calories, "description" to recipe.description, "imageUrl" to imageName)
                            docRef.set(data).addOnSuccessListener { isSaved = true; Toast.makeText(context, "Disimpan!", Toast.LENGTH_SHORT).show() }
                        }
                    }
                }, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    Icon(imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = "Save", tint = if (isSaved) Color(0xFFFFC107) else Color.White)
                }
            }
            Column(modifier = Modifier.padding(12.dp)) { Text(recipe.title, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1, fontSize = 14.sp); Text(recipe.calories, fontSize = 12.sp, color = Color.Gray) }
        }
    }
}