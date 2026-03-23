package com.example.quest

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.quest.R

class ProductAdapter(
    private val productList: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.product_name)
        val price: TextView = view.findViewById(R.id.product_price)
        val status: TextView = view.findViewById(R.id.product_status)
        val image: ImageView = view.findViewById(R.id.product_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.name.text = product.name
        holder.price.text = product.price
        holder.status.text = product.stockStatus
        
        // Set image based on imageUrl string (resource name)
        if (product.imageUrl.isNotEmpty()) {
            val context = holder.image.context
            val resourceId = context.resources.getIdentifier(product.imageUrl, "drawable", context.packageName)
            if (resourceId != 0) {
                holder.image.setImageResource(resourceId)
            } else {
                holder.image.setImageResource(R.drawable.tomato) // fallback
            }
        } else {
            // Default based on name keywords if imageUrl is empty
            val nameLower = product.name.lowercase()
            when {
                nameLower.contains("honey") -> holder.image.setImageResource(R.drawable.honey)
                nameLower.contains("tomato") -> holder.image.setImageResource(R.drawable.tomato)
                nameLower.contains("kale") -> holder.image.setImageResource(R.drawable.organic_kale)
                nameLower.contains("pepper") -> holder.image.setImageResource(R.drawable.pepper)
                nameLower.contains("maize") -> holder.image.setImageResource(R.drawable.maize)
                else -> holder.image.setImageResource(R.drawable.tomato)
            }
        }
        
        holder.itemView.setOnClickListener {
            onItemClick(product)
        }
    }

    override fun getItemCount() = productList.size
}