package com.example.snapcook

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedRecipesScreen(navController: NavController) {
    val deepRed = Color(0xFF990000)
    val savedList = remember { mutableStateListOf<Recipe>() }
    val db = FirebaseFirestore.getInstance()
    val uid = FirebaseAuth.getInstance().currentUser?.uid

    // TAMBAHAN 1: Butuh Context untuk mengubah String ke Gambar
    val context = LocalContext.current

    // Load data saat layar dibuka
    LaunchedEffect(uid) {
        if (uid != null) {
            db.collection("users").document(uid).collection("saved_recipes")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        savedList.clear()
                        for (doc in snapshot.documents) {

                            // TAMBAHAN 2: Logika Konversi Gambar (String -> Drawable ID)
                            val imageName = doc.getString("imageUrl") ?: "snapcook_logo"
                            val imageResId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
                            val finalImageId = if (imageResId != 0) imageResId else R.drawable.snapcook_logo

                            savedList.add(
                                Recipe(
                                    id = doc.id,
                                    title = doc.getString("title") ?: "",
                                    description = doc.getString("description") ?: "",
                                    calories = doc.getString("calories") ?: "",
                                    imageUrl = finalImageId, // Masukkan ID gambar di sini
                                    instructions = (doc.get("instructions") as? List<String>) ?: emptyList(),
                                    category = doc.getString("category") ?: ""
                                )
                            )
                        }
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved Recipes", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = deepRed)
            )
        },
        containerColor = deepRed
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
            if (savedList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada resep yang disimpan", color = Color.White)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(savedList) { recipe ->
                        // Tambahkan onClick agar bisa masuk ke Detail saat diklik
                        SavedRecipeItem(
                            recipe = recipe,
                            onClick = {
                                navController.navigate("recipe_detail/${recipe.id}")
                            },
                            onDelete = {
                                if (uid != null) {
                                    db.collection("users").document(uid).collection("saved_recipes")
                                        .document(recipe.id).delete()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SavedRecipeItem(recipe: Recipe, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { onClick() } // Agar bisa diklik
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = recipe.imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp).background(Color.Gray)
            )
            Column(modifier = Modifier.weight(1f).padding(12.dp)) {
                Text(recipe.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black, maxLines = 1)
                Text(recipe.calories, fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
            }
        }
    }
}