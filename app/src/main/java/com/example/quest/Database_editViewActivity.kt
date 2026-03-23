package com.example.quest

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ProductDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ProductDatabase.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_PRODUCTS = "products"

        // Column names
        private const val COLUMN_ID = "id"
        private const val COLUMN_PRODUCT_NAME = "product_name"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_PRICE = "price"
        private const val COLUMN_UNIT = "unit"
        private const val COLUMN_STOCK_QUANTITY = "stock_quantity"
        private const val COLUMN_IS_VISIBLE = "is_visible"
        private const val COLUMN_IMAGE_NAME = "image_name"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_LAST_UPDATED = "last_updated"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_PRODUCTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PRODUCT_NAME TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_PRICE REAL NOT NULL,
                $COLUMN_UNIT TEXT NOT NULL,
                $COLUMN_STOCK_QUANTITY INTEGER NOT NULL,
                $COLUMN_IS_VISIBLE INTEGER DEFAULT 1,
                $COLUMN_IMAGE_NAME TEXT DEFAULT 'edit',
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_LAST_UPDATED INTEGER
            )
        """.trimIndent()
        db?.execSQL(createTable)

        // Insert sample product for testing
        insertSampleProduct(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    private fun insertSampleProduct(db: SQLiteDatabase?) {
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_NAME, "Fresh Organic Kale")
            put(COLUMN_CATEGORY, "Leafy Greens")
            put(COLUMN_PRICE, 4.50)
            put(COLUMN_UNIT, "bunch")
            put(COLUMN_STOCK_QUANTITY, 48)
            put(COLUMN_IS_VISIBLE, 1)
            put(COLUMN_IMAGE_NAME, "edit")
            put(COLUMN_DESCRIPTION, "Fresh organic kale from local farm")
            put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
        }
        db?.insert(TABLE_PRODUCTS, null, values)
    }

    // Get all products
    fun getAllProducts(): List<ProductModel> {
        val products = mutableListOf<ProductModel>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PRODUCTS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_LAST_UPDATED DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val product = cursorToProduct(cursor)
                products.add(product)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return products
    }

    // Get single product by ID
    fun getProductById(productId: Int): ProductModel? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PRODUCTS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(productId.toString()),
            null,
            null,
            null
        )
        val product = if (cursor.moveToFirst()) {
            cursorToProduct(cursor)
        } else {
            null
        }
        cursor.close()
        db.close()
        return product
    }

    // Update product
    fun updateProduct(product: ProductModel): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_NAME, product.productName)
            put(COLUMN_CATEGORY, product.category)
            put(COLUMN_PRICE, product.price)
            put(COLUMN_UNIT, product.unit)
            put(COLUMN_STOCK_QUANTITY, product.stockQuantity)
            put(COLUMN_IS_VISIBLE, if (product.isVisible) 1 else 0)
            put(COLUMN_IMAGE_NAME, product.imageName)
            put(COLUMN_DESCRIPTION, product.description)
            put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
        }
        val rowsUpdated = db.update(
            TABLE_PRODUCTS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(product.id.toString())
        )
        db.close()
        return rowsUpdated > 0
    }

    // Update stock quantity
    fun updateStockQuantity(productId: Int, newQuantity: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STOCK_QUANTITY, newQuantity)
            put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
        }
        val rowsUpdated = db.update(
            TABLE_PRODUCTS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(productId.toString())
        )
        db.close()
        return rowsUpdated > 0
    }

    // Toggle product visibility
    fun toggleVisibility(productId: Int, isVisible: Boolean): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_IS_VISIBLE, if (isVisible) 1 else 0)
            put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
        }
        val rowsUpdated = db.update(
            TABLE_PRODUCTS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(productId.toString())
        )
        db.close()
        return rowsUpdated > 0
    }

    // Delete product
    fun deleteProduct(productId: Int): Boolean {
        val db = writableDatabase
        val rowsDeleted = db.delete(TABLE_PRODUCTS, "$COLUMN_ID = ?", arrayOf(productId.toString()))
        db.close()
        return rowsDeleted > 0
    }

    // Get products by category
    fun getProductsByCategory(category: String): List<ProductModel> {
        val products = mutableListOf<ProductModel>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PRODUCTS,
            null,
            "$COLUMN_CATEGORY = ?",
            arrayOf(category),
            null,
            null,
            "$COLUMN_LAST_UPDATED DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val product = cursorToProduct(cursor)
                products.add(product)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return products
    }

    // Get visible products only
    fun getVisibleProducts(): List<ProductModel> {
        val products = mutableListOf<ProductModel>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_PRODUCTS,
            null,
            "$COLUMN_IS_VISIBLE = 1",
            null,
            null,
            null,
            "$COLUMN_LAST_UPDATED DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val product = cursorToProduct(cursor)
                products.add(product)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return products
    }

    // Convert cursor to ProductModel
    private fun cursorToProduct(cursor: Cursor): ProductModel {
        return ProductModel(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
            productName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
            price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)),
            unit = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UNIT)),
            stockQuantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STOCK_QUANTITY)),
            isVisible = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_VISIBLE)) == 1,
            imageName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_NAME)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)) ?: "",
            lastUpdated = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_LAST_UPDATED))
        )
    }

    // Validate product data
    fun validateProduct(
        productName: String,
        category: String,
        price: String,
        unit: String,
        stockQuantity: String
    ): String? {
        return when {
            productName.isBlank() -> "Product name is required"
            category.isBlank() -> "Category is required"
            price.isBlank() -> "Price is required"
            price.toDoubleOrNull() == null -> "Invalid price format"
            price.toDouble() <= 0 -> "Price must be greater than 0"
            unit.isBlank() -> "Unit is required"
            stockQuantity.isBlank() -> "Stock quantity is required"
            stockQuantity.toIntOrNull() == null -> "Invalid stock quantity"
            stockQuantity.toInt() < 0 -> "Stock quantity cannot be negative"
            else -> null
        }
    }
}