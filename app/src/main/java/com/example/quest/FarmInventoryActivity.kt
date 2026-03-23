package com.example.quest

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FarmInventoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.farming_inventory)

        // Setup navigation to Edit View (Editing Views)
        // For demonstration, clicking "View All" or a product item could lead there.
        // The requirement is Inventory -> Editing Views
        findViewById<TextView>(R.id.tv_view_all).setOnClickListener {
            startActivity(Intent(this, EditView_Activity::class.java))
        }

        findViewById<LinearLayout>(R.id.bottom_market).setOnClickListener {
            startActivity(Intent(this, FarmDashboardActivity::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.bottom_reports).setOnClickListener {
            // Mapping Reports to Banking as an alternative entry point
            startActivity(Intent(this, CardPaymentsActivity::class.java))
        }
    }
}