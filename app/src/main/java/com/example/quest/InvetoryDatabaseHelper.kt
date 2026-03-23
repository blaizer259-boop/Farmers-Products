package com.example.quest

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class InventoryDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Inventory.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_INVENTORY = "inventory"

        // Column names
        private const val COLUMN_ID = "id"
        private const val COLUMN_PRODUCT_NAME = "product_name"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_PRICE = "price"
        private const val COLUMN_UNIT = "unit"
        private const val COLUMN_STOCK_QUANTITY = "stock_quantity"
        private const val COLUMN_STATUS = "status"
        private const val COLUMN_IMAGE_NAME = "image_name"
        private const val COLUMN_IS_ACTIVE = "is_active"
        private const val COLUMN_LAST_UPDATED = "last_updated"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_INVENTORY (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PRODUCT_NAME TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_PRICE REAL NOT NULL,
                $COLUMN_UNIT TEXT NOT NULL,
                $COLUMN_STOCK_QUANTITY INTEGER NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL,
                $COLUMN_IMAGE_NAME TEXT,
                $COLUMN_IS_ACTIVE INTEGER DEFAULT 1,
                $COLUMN_LAST_UPDATED INTEGER
            )
        """.trimIndent()
        db?.execSQL(createTable)

        // Insert sample data
        insertSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_INVENTORY")
        onCreate(db)
    }

    private fun insertSampleData(db: SQLiteDatabase?) {
        val sampleProducts = listOf(
            InventoryModel(
                productName = "Organic Tomatoes",
                category = "Vegetables",
                price = 3.50,
                unit = "lb",
                stockQuantity = 150,
                status = "In Stock",
                imageName = "tomato"
            ),
            InventoryModel(
                productName = "Fresh Curly Kale",
                category = "Leafy Greens",
                price = 2.75,
                unit = "bunch",
                stockQuantity = 85,
                status = "In Stock",
                imageName = "organic_kale"
            ),
            InventoryModel(
                productName = "Bell Peppers Mix",
                category = "Vegetables",
                price = 4.20,
                unit = "lb",
                stockQuantity = 0,
                status = "Out of Stock",
                imageName = "pepper"
            ),
            InventoryModel(
                productName = "Strawberries",
                category = "Fruits",
                price = 5.50,
                unit = "lb",
                stockQuantity = 45,
                status = "In Stock",
                imageName = "strawberry"
            ),
            InventoryModel(
                productName = "Wildflower Honey",
                category = "Other",
                price = 12.00,
                unit = "16oz",
                stockQuantity = 12,
                status = "Low Stock",
                imageName = "honey"
            )
        )

        for (product in sampleProducts) {
            insertProduct(db, product)
        }
    }

    private fun insertProduct(db: SQLiteDatabase?, product: InventoryModel): Long {
        val values = ContentValues().apply {
            put(COLUMN_PRODUCT_NAME, product.productName)
            put(COLUMN_CATEGORY, product.category)
            put(COLUMN_PRICE, product.price)
            put(COLUMN_UNIT, product.unit)
            put(COLUMN_STOCK_QUANTITY, product.stockQuantity)
            put(COLUMN_STATUS, product.status)
            put(COLUMN_IMAGE_NAME, product.imageName)
            put(COLUMN_IS_ACTIVE, if (product.isActive) 1 else 0)
            put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
        }
        return db?.insert(TABLE_INVENTORY, null, values) ?: -1
    }

    // Get all inventory items
    fun getAllInventory(): List<InventoryModel> {
        val items = mutableListOf<InventoryModel>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_INVENTORY,
            null,
            "$COLUMN_IS_ACTIVE = 1",
            null,
            null,
            null,
            "$COLUMN_LAST_UPDATED DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val item = cursorToInventory(cursor)
                items.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return items
    }

    // Get inventory stats
    fun getInventoryStats(): InventoryStats {
        val db = readableDatabase

        // Get total products count
        val totalCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_INVENTORY WHERE $COLUMN_IS_ACTIVE = 1", null)
        totalCursor.moveToFirst()
        val totalProducts = totalCursor.getInt(0)
        totalCursor.close()

        // Get active listings count
        val activeCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_INVENTORY WHERE $COLUMN_STATUS = 'In Stock' AND $COLUMN_IS_ACTIVE = 1",
            null
        )
        activeCursor.moveToFirst()
        val activeListings = activeCursor.getInt(0)
        activeCursor.close()

        // Get growth percentage (mock data - in real app, compare with last month)
        val totalGrowth = 12 // Mock 12% growth
        val activeGrowth = 5  // Mock 5% growth

        db.close()
        return InventoryStats(totalProducts, activeListings, totalGrowth, activeGrowth)
    }

    // Search inventory
    fun searchInventory(query: String): List<InventoryModel> {
        val items = mutableListOf<InventoryModel>()
        val db = readableDatabase
        val searchQuery = """
            SELECT * FROM $TABLE_INVENTORY 
            WHERE ($COLUMN_PRODUCT_NAME LIKE ? OR $COLUMN_CATEGORY LIKE ?) 
            AND $COLUMN_IS_ACTIVE = 1
            ORDER BY $COLUMN_LAST_UPDATED DESC
        """.trimIndent()

        val cursor = db.rawQuery(searchQuery, arrayOf("%$query%", "%$query%"))

        if (cursor.moveToFirst()) {
            do {
                val item = cursorToInventory(cursor)
                items.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return items
    }

    // Update stock quantity
    fun updateStock(productId: Int, newQuantity: Int): Boolean {
        val db = writableDatabase
        val status = when {
            newQuantity <= 0 -> "Out of Stock"
            newQuantity < 20 -> "Low Stock"
            else -> "In Stock"
        }

        val values = ContentValues().apply {
            put(COLUMN_STOCK_QUANTITY, newQuantity)
            put(COLUMN_STATUS, status)
            put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
        }

        val rowsUpdated = db.update(
            TABLE_INVENTORY,
            values,
            "$COLUMN_ID = ?",
            arrayOf(productId.toString())
        )
        db.close()
        return rowsUpdated > 0
    }

    // Bulk update prices
    fun bulkUpdatePrice(percentage: Double): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            val cursor = db.query(TABLE_INVENTORY, arrayOf(COLUMN_ID, COLUMN_PRICE), "$COLUMN_IS_ACTIVE = 1", null, null, null, null)

            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val oldPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE))
                val newPrice = oldPrice * (1 + percentage / 100)

                val values = ContentValues().apply {
                    put(COLUMN_PRICE, newPrice)
                    put(COLUMN_LAST_UPDATED, System.currentTimeMillis())
                }
                db.update(TABLE_INVENTORY, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
            }
            cursor.close()
            db.setTransactionSuccessful()
            true
        } catch (e: Exception) {
            false
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    // Convert cursor to InventoryModel
    private fun cursorToInventory(cursor: Cursor): InventoryModel {
        return InventoryModel(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
            productName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
            price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)),
            unit = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UNIT)),
            stockQuantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STOCK_QUANTITY)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
            imageName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_NAME)) ?: "default",
            isActive = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_ACTIVE)) == 1,
            lastUpdated = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_LAST_UPDATED))
        )
    }

    // Close database
    fun closeDB() {
        close()
    }
}

// Data class for inventory stats
data class InventoryStats(
    val totalProducts: Int,
    val activeListings: Int,
    val totalGrowth: Int,
    val activeGrowth: Int
)