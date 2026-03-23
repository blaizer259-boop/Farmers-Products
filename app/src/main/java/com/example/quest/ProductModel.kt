package com.example.quest

data class ProductModel(
    val id: Int = 0,
    val productName: String,
    val category: String,
    val price: Double,
    val unit: String,
    val stockQuantity: Int,
    val isVisible: Boolean = true,
    val imageName: String = "edit",
    val description: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)