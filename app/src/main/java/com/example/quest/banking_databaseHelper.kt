package com.example.quest

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CardDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "PaymentCards.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_CARDS = "saved_cards"

        private const val COLUMN_ID = "id"
        private const val COLUMN_CARD_HOLDER = "card_holder"
        private const val COLUMN_CARD_NUMBER = "card_number"
        private const val COLUMN_EXPIRY = "expiry_date"
        private const val COLUMN_CVV = "cvv"
        private const val COLUMN_IS_SAVED = "is_saved"
        private const val COLUMN_CARD_TYPE = "card_type"
        private const val COLUMN_BANK_NAME = "bank_name"
        private const val COLUMN_IS_DEFAULT = "is_default"
        private const val COLUMN_DATE_ADDED = "date_added"
        private const val COLUMN_LAST_FOUR = "last_four"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_CARDS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CARD_HOLDER TEXT NOT NULL,
                $COLUMN_CARD_NUMBER TEXT NOT NULL,
                $COLUMN_LAST_FOUR TEXT NOT NULL,
                $COLUMN_EXPIRY TEXT NOT NULL,
                $COLUMN_CVV TEXT NOT NULL,
                $COLUMN_IS_SAVED INTEGER DEFAULT 0,
                $COLUMN_CARD_TYPE TEXT DEFAULT 'DEBIT',
                $COLUMN_BANK_NAME TEXT DEFAULT 'FARM BANK',
                $COLUMN_IS_DEFAULT INTEGER DEFAULT 0,
                $COLUMN_DATE_ADDED INTEGER
            )
        """.trimIndent()
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CARDS")
        onCreate(db)
    }

    fun saveCard(card: CardModel): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CARD_HOLDER, card.cardHolderName.uppercase())
            put(COLUMN_CARD_NUMBER, card.cardNumber)
            put(COLUMN_LAST_FOUR, getLastFourDigits(card.cardNumber))
            put(COLUMN_EXPIRY, card.expiryDate)
            put(COLUMN_CVV, card.cvv)
            put(COLUMN_IS_SAVED, if (card.isSaved) 1 else 0)
            put(COLUMN_CARD_TYPE, card.cardType)
            put(COLUMN_BANK_NAME, card.bankName)
            put(COLUMN_DATE_ADDED, System.currentTimeMillis())
        }
        return db.insert(TABLE_CARDS, null, values)
    }

    fun getAllCards(): List<CardModel> {
        val cards = mutableListOf<CardModel>()
        val db = readableDatabase
        val cursor = db.query(TABLE_CARDS, null, null, null, null, null, "$COLUMN_IS_DEFAULT DESC, $COLUMN_DATE_ADDED DESC")

        if (cursor.moveToFirst()) {
            do {
                cards.add(cursorToCard(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return cards
    }

    fun getDefaultCard(): CardModel? {
        val db = readableDatabase
        val cursor = db.query(TABLE_CARDS, null, "$COLUMN_IS_DEFAULT = 1", null, null, null, null, "1")
        return if (cursor.moveToFirst()) {
            cursorToCard(cursor)
        } else {
            null
        }.also { cursor.close() }
    }

    private fun cursorToCard(cursor: Cursor): CardModel {
        return CardModel(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
            cardHolderName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_HOLDER)),
            cardNumber = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_NUMBER)),
            expiryDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY)),
            cvv = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CVV)),
            isSaved = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_SAVED)) == 1,
            cardType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_TYPE)),
            bankName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BANK_NAME)),
            isDefault = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_DEFAULT)) == 1,
            dateAdded = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DATE_ADDED))
        )
    }

    fun getLastFourDigits(cardNumber: String): String {
        val cleaned = cardNumber.replace(" ", "")
        return if (cleaned.length >= 4) "**** **** **** ${cleaned.takeLast(4)}" else cardNumber
    }
}