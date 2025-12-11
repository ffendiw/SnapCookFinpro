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
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate // <--- IMPORT PENTING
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
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Locale

// Data Class ditaruh di paling luar agar terbaca oleh semua fungsi
data class HistoryItem(
    val recipeId: String,
    val title: String,
    val imageUrl: Int,
    val date: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController) {
    val deepRed = Color(0xFF990000)
    val db = FirebaseFirestore.getInstance()
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val context = LocalContext.current

    val historyList = remember { mutableStateListOf<HistoryItem>() }

    LaunchedEffect(uid) {
        if (uid != null) {
            db.collection("users").document(uid).collection("scan_history")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        historyList.clear()
                        for (doc in snapshot.documents) {
                            val recipeId = doc.getString("recipeId") ?: ""
                            val title = doc.getString("title") ?: "Resep"
                            val imageName = doc.getString("imageUrl") ?: "snapcook_logo"
                            val timestamp = doc.getTimestamp("timestamp")

                            val imageResId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
                            val finalImageId = if (imageResId != 0) imageResId else R.drawable.snapcook_logo

                            val dateString = if (timestamp != null) {
                                val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                                sdf.format(timestamp.toDate())
                            } else "Baru saja"

                            historyList.add(HistoryItem(recipeId, title, finalImageId, dateString))
                        }
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Dilihat", color = Color.White) },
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
            if (historyList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.History, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                        Text("Belum ada riwayat.", color = Color.White)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(historyList) { item ->
                        HistoryItemCard(item) {
                            navController.navigate("recipe_detail/${item.recipeId}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(item: HistoryItem, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = item.imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(90.dp)
                    .fillMaxHeight()
                    .background(Color.Gray)
            )
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Dilihat: ${item.date}", fontSize = 12.sp, color = Color.Gray)
            }

            // --- BAGIAN INI YANG DIPERBAIKI ---
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .rotate(180f) // Menggunakan fungsi rotate yang lebih standar
            )
        }
    }
}