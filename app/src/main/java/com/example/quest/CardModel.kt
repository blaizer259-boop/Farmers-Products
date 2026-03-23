package com.example.quest

data class CardModel(
    val id: Int = 0,
    val cardHolderName: String,
    val cardNumber: String,
    val expiryDate: String,
    val cvv: String,
    val isSaved: Boolean = false,
    val cardType: String = "DEBIT",
    val bankName: String = "FARM BANK",
    val isDefault: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis()
)