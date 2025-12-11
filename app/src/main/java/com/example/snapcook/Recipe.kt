package com.example.snapcook

data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val calories: String,
    val imageUrl: Int = R.drawable.snapcook_logo, // Default image
    val ingredients: List<String> = emptyList(), // <-- Tambahan baru ini wajib ada
    val category: String = "",
    val instructions: List<String> = emptyList()
)