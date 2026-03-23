package com.example.quest

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class EditView_Activity : AppCompatActivity() {

    private lateinit var tvProductName: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvUnit: TextView
    private lateinit var tvStockQuantity: TextView
    private lateinit var visibilitySwitch: SwitchCompat
    private lateinit var btnUpdate: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_view_product)

        tvProductName = findViewById(R.id.tv_product_name)
        tvCategory = findViewById(R.id.tv_category)
        tvPrice = findViewById(R.id.tv_price)
        tvUnit = findViewById(R.id.tv_unit)
        tvStockQuantity = findViewById(R.id.tv_stock_quantity)
        visibilitySwitch = findViewById(R.id.visibility_switch)
        btnUpdate = findViewById(R.id.btn_update_product)
        btnBack = findViewById(R.id.btn_back)

        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnUpdate.setOnClickListener {
            // Editing Views -> Banking (CardPaymentsActivity)
            val intent = Intent(this, CardPaymentsActivity::class.java)
            intent.putExtra("USER_ID", 1) // Temporary ID to allow activity to run
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.btn_increase).setOnClickListener {
            val current = tvStockQuantity.text.toString().toIntOrNull() ?: 0
            tvStockQuantity.text = (current + 1).toString()
        }

        findViewById<LinearLayout>(R.id.btn_decrease).setOnClickListener {
            val current = tvStockQuantity.text.toString().toIntOrNull() ?: 0
            if (current > 0) {
                tvStockQuantity.text = (current - 1).toString()
            }
        }
    }
}