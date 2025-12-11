package com.example.snapcook

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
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

@Composable
fun RecipeDetailScreen(navController: NavController, recipeId: String) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    // State Data Resep
    var recipe by remember { mutableStateOf<Recipe?>(null) }
    var isSaved by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    // --- TAMBAHAN PENTING: Variabel untuk menyimpan NAMA file gambar (String) ---
    var currentImageName by remember { mutableStateOf("snapcook_logo") }

    val deepRed = Color(0xFF990000)
    val cardColor = Color.White
    val textDark = Color.Black

    // --- 1. AMBIL DATA ---
    LaunchedEffect(recipeId) {
        if (currentUser != null) {
            db.collection("users").document(currentUser.uid)
                .collection("saved_recipes").document(recipeId)
                .get().addOnSuccessListener { if (it.exists()) isSaved = true }
        }

        db.collection("recipes").document(recipeId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    // 1. Ambil nama string gambar (misal: "sup_krim")
                    val imageName = doc.getString("imageUrl") ?: "snapcook_logo"

                    // 2. Simpan ke variabel state agar bisa dipakai saat nge-SAVE nanti
                    currentImageName = imageName

                    // 3. Konversi ke ID Drawable agar bisa TAMPIL di layar ini
                    val imageResId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
                    val finalImageId = if (imageResId != 0) imageResId else R.drawable.snapcook_logo

                    recipe = Recipe(
                        id = doc.id,
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        calories = doc.getString("calories") ?: "",
                        imageUrl = finalImageId, // Ini Int (ID Gambar)
                        ingredients = (doc.get("ingredients") as? List<String>) ?: emptyList(),
                        instructions = (doc.get("instructions") as? List<String>) ?: emptyList(),
                        category = doc.getString("category") ?: ""
                    )
                }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    Scaffold(
        containerColor = deepRed,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(32.dp))
                }

                // --- TOMBOL SAVE (LOGIKA DIPERBAIKI) ---
                IconButton(onClick = {
                    if (currentUser == null) {
                        Toast.makeText(context, "Login dulu!", Toast.LENGTH_SHORT).show()
                        return@IconButton
                    }
                    val docRef = db.collection("users").document(currentUser.uid)
                        .collection("saved_recipes").document(recipeId)

                    if (isSaved) {
                        docRef.delete().addOnSuccessListener { isSaved = false }
                    } else {
                        recipe?.let { r ->
                            val data = hashMapOf(
                                "id" to r.id,
                                "title" to r.title,
                                "calories" to r.calories,
                                "description" to r.description,
                                // PERBAIKAN: Gunakan variabel currentImageName, JANGAN hardcode "snapcook_logo"
                                "imageUrl" to currentImageName
                            )
                            docRef.set(data).addOnSuccessListener { isSaved = true }
                        }
                    }
                }) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isSaved) Color(0xFFFFC107) else Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
        } else {
            recipe?.let { item ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = item.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

                    Image(
                        painter = painterResource(id = item.imageUrl),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(200.dp).clip(RoundedCornerShape(24.dp)).background(Color.Gray)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardColor)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Bahan-bahan:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = deepRed)
                            Spacer(modifier = Modifier.height(8.dp))
                            item.ingredients.forEach { ing -> Text("• $ing", fontSize = 14.sp, color = textDark) }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Cara Membuat:", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = deepRed)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (item.instructions.isNotEmpty()) {
                                item.instructions.forEachIndexed { index, step ->
                                    Text("${index + 1}. $step", fontSize = 14.sp, color = textDark, modifier = Modifier.padding(bottom = 4.dp))
                                }
                            } else {
                                Text("Belum ada instruksi.", fontSize = 14.sp, color = Color.Gray)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}