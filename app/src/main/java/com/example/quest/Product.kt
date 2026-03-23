package com.example.quest

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Product(
    var id: String = "",
    var name: String = "",
    var price: String = "",
    var stockStatus: String = "",
    var category: String = "",
    var imageUrl: String = ""
)