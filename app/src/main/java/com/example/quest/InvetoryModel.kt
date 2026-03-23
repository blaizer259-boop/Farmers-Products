package com.example.quest

data class InventoryModel(
    val id: Int = 0,
    val productName: String,
    val category: String,
    val price: Double,
    val unit: String,
    val stockQuantity: Int,
    val status: String,
    val imageName: String,
    val isActive: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)