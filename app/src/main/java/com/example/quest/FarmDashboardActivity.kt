package com.example.quest

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.quest.R

class FarmDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.marketing_activity)

        setupCategoryTabs()
        setupSearch()
        setupNavigation()
        
        findViewById<View>(R.id.btn_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Logic for the static cards could be added here if needed
        setupStaticCards()
    }

    private fun setupStaticCards() {
        // You can add click listeners to the static cards here
        findViewById<View>(R.id.card_tomato)?.setOnClickListener {
            openProductDetail("Tomato", "$3.50 / lb", "IN STOCK", "Vegetables", "tomato")
        }
        findViewById<View>(R.id.card_kale)?.setOnClickListener {
            openProductDetail("Organic kale", "$2.75 / bunch", "IN STOCK", "Vegetables", "organic_kale")
        }
        findViewById<View>(R.id.card_honey)?.setOnClickListener {
            openProductDetail("Honey", "$12.00 / jar", "LOW STOCK", "Fruits", "honey")
        }
        findViewById<View>(R.id.card_corn)?.setOnClickListener {
            openProductDetail("Sweet corn", "$0.85 / ear", "SOLD OUT", "Vegetables", "maize")
        }
    }

    private fun openProductDetail(name: String, price: String, status: String, category: String, image: String) {
        val intent = Intent(this, ProductDetailActivity::class.java).apply {
            putExtra("PRODUCT_NAME", name)
            putExtra("PRODUCT_PRICE", price)
            putExtra("PRODUCT_STATUS", status)
            putExtra("PRODUCT_CATEGORY", category)
            putExtra("PRODUCT_IMAGE", image)
        }
        startActivity(intent)
    }

    private fun setupCategoryTabs() {
        findViewById<TextView>(R.id.tab_all).setOnClickListener { 
            updateTabStyle(it as TextView)
        }
        findViewById<TextView>(R.id.tab_vegetables).setOnClickListener { 
            updateTabStyle(it as TextView)
        }
        findViewById<TextView>(R.id.tab_fruits).setOnClickListener { 
            updateTabStyle(it as TextView)
        }
    }
    
    private fun updateTabStyle(selectedTab: TextView) {
        val tabs = listOf(
            findViewById<TextView>(R.id.tab_all),
            findViewById<TextView>(R.id.tab_vegetables),
            findViewById<TextView>(R.id.tab_fruits)
        )
        tabs.forEach { tab ->
            if (tab == selectedTab) {
                tab.setTextColor(resources.getColor(R.color.green, theme))
                tab.setTypeface(null, android.graphics.Typeface.BOLD)
                tab.setBackgroundResource(R.drawable.edittext_border)
                tab.backgroundTintList = null // Clear any tint to show border correctly
            } else {
                tab.setTextColor(android.graphics.Color.parseColor("#757575"))
                tab.setTypeface(null, android.graphics.Typeface.NORMAL)
                tab.background = null
            }
        }
    }

    private fun setupSearch() {
        val searchBox = findViewById<EditText>(R.id.search_edit_text)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Since it's a static grid, you'd implement search logic here if needed
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupNavigation() {
        findViewById<LinearLayout>(R.id.bottom_inventory).setOnClickListener {
            startActivity(Intent(this, FarmInventoryActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.bottom_payment).setOnClickListener {
            val intent = Intent(this, CardPaymentsActivity::class.java)
            intent.putExtra("USER_ID", 1) 
            startActivity(intent)
        }
        // Add listeners for Prices if you have that activity
    }
}