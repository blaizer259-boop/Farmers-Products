package com.example.quest

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProductDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        val name = intent.getStringExtra("PRODUCT_NAME")
        val price = intent.getStringExtra("PRODUCT_PRICE")
        val status = intent.getStringExtra("PRODUCT_STATUS")
        val category = intent.getStringExtra("PRODUCT_CATEGORY")
        val imageKey = intent.getStringExtra("PRODUCT_IMAGE")

        findViewById<TextView>(R.id.detail_name).text = name
        findViewById<TextView>(R.id.detail_price).text = price
        findViewById<TextView>(R.id.detail_status).text = status
        findViewById<TextView>(R.id.detail_category).text = category

        val imageView = findViewById<ImageView>(R.id.detail_image)
        
        // Set dynamic image based on key
        if (!imageKey.isNullOrEmpty()) {
            val resourceId = resources.getIdentifier(imageKey, "drawable", packageName)
            if (resourceId != 0) {
                imageView.setImageResource(resourceId)
            } else {
                imageView.setImageResource(R.drawable.tomato) // fallback
            }
        } else {
            // Logic-based fallback if key is missing
            val nameLower = name?.lowercase() ?: ""
            when {
                nameLower.contains("honey") -> imageView.setImageResource(R.drawable.honey)
                nameLower.contains("maize") -> imageView.setImageResource(R.drawable.maize)
                nameLower.contains("kale") -> imageView.setImageResource(R.drawable.organic_kale)
                nameLower.contains("pepper") -> imageView.setImageResource(R.drawable.pepper)
                else -> imageView.setImageResource(R.drawable.tomato)
            }
        }

        findViewById<ImageView>(R.id.btn_back_detail).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btn_back_to_market).setOnClickListener {
            finish()
        }
    }
}