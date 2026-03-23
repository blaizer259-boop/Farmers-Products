package com.example.quest

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.quest.R

class CardPaymentsActivity : AppCompatActivity() {

    // UI Elements
    private lateinit var btnBack: ImageView
    private lateinit var etCardHolder: EditText
    private lateinit var etCardNumber: EditText
    private lateinit var etExpiry: EditText
    private lateinit var etCvv: EditText
    private lateinit var cbSaveCard: CheckBox
    private lateinit var btnSaveCard: Button
    private lateinit var securityNoteLayout: LinearLayout
    private lateinit var cardPreview: CardView
    private lateinit var tvCardHolderPreview: TextView
    private lateinit var tvCardNumberPreview: TextView
    private lateinit var tvExpiryPreview: TextView

    // Database Helper
    private lateinit var dbHelper: CardDatabaseHelper

    // User ID from login
    private var userId: Int = -1

    private var isUpdating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_payments)

        dbHelper = CardDatabaseHelper(this)

        // Get user ID from intent (passed from login activity)
        userId = intent.getIntExtra("USER_ID", -1)
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initializeViews()
        setupListeners()
        setupTextWatchers()
        loadSavedCardData()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btn_back)
        etCardHolder = findViewById(R.id.et_cardholder)
        etCardNumber = findViewById(R.id.et_card_number)
        etExpiry = findViewById(R.id.et_expiry)
        etCvv = findViewById(R.id.et_cvv)
        cbSaveCard = findViewById(R.id.save_card_checkbox)
        btnSaveCard = findViewById(R.id.btn_save_card)
        securityNoteLayout = findViewById(R.id.security_note_layout)
        cardPreview = findViewById(R.id.card_preview)

        tvCardHolderPreview = findViewById(R.id.tv_card_holder_preview)
        tvCardNumberPreview = findViewById(R.id.tv_card_number_preview)
        tvExpiryPreview = findViewById(R.id.tv_expiry_preview)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { onBackPressed() }

        btnSaveCard.setOnClickListener { saveCard() }

        etCardHolder.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateCardPreview()
            }
        })

        etCardNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateCardPreview()
            }
        })

        etExpiry.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateCardPreview()
            }
        })

        cardPreview.setOnClickListener { showCardOptions() }
    }

    private fun setupTextWatchers() {
        // Auto-format card number
        etCardNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdating) return

                val original = s.toString().replace(" ", "")
                if (original.length > 16) {
                    s?.delete(16, s.length)
                    return
                }

                val formatted = StringBuilder()
                for (i in original.indices) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(' ')
                    }
                    formatted.append(original[i])
                }

                isUpdating = true
                s?.replace(0, s.length, formatted.toString())
                isUpdating = false
            }
        })

        // Auto-format expiry
        etExpiry.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdating) return

                val original = s.toString().replace("/", "")
                if (original.length > 4) {
                    s?.delete(4, s.length)
                    return
                }

                val formatted = if (original.length >= 2) {
                    original.substring(0, 2) + "/" + original.substring(2)
                } else {
                    original
                }

                isUpdating = true
                s?.replace(0, s.length, formatted)
                isUpdating = false
            }
        })
    }

    private fun updateCardPreview() {
        val cardHolder = etCardHolder.text.toString()
        val cardNumber = etCardNumber.text.toString()
        val expiry = etExpiry.text.toString()

        tvCardHolderPreview.text = if (cardHolder.isNotEmpty()) {
            cardHolder.uppercase()
        } else {
            "YOUR NAME HERE"
        }

        tvCardNumberPreview.text = if (cardNumber.isNotEmpty()) {
            val cleaned = cardNumber.replace(" ", "")
            if (cleaned.length >= 4) {
                "**** **** **** ${cleaned.takeLast(4)}"
            } else {
                "**** **** **** 1234"
            }
        } else {
            "**** **** **** 1234"
        }

        tvExpiryPreview.text = if (expiry.isNotEmpty()) {
            expiry
        } else {
            "00/00"
        }
    }

    private fun saveCard() {
        val cardHolder = etCardHolder.text.toString().trim()
        val cardNumber = etCardNumber.text.toString().trim().replace(" ", "")
        val expiry = etExpiry.text.toString().trim()
        val cvv = etCvv.text.toString().trim()
        val saveCard = cbSaveCard.isChecked

        // Simple validation
        if (cardHolder.isEmpty() || cardNumber.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (cardNumber.length != 16) {
            Toast.makeText(this, "Card number must be 16 digits", Toast.LENGTH_SHORT).show()
            return
        }

        if (cvv.length !in 3..4) {
            Toast.makeText(this, "CVV must be 3 or 4 digits", Toast.LENGTH_SHORT).show()
            return
        }

        // Save to Database
        if (saveCard) {
            val card = CardModel(
                cardHolderName = cardHolder,
                cardNumber = cardNumber,
                expiryDate = expiry,
                cvv = cvv,
                isSaved = true
            )
            dbHelper.saveCard(card)
        }

        Toast.makeText(this, "Card saved successfully!", Toast.LENGTH_SHORT).show()
        setResult(RESULT_OK)
        finish()
    }

    private fun loadSavedCardData() {
        val defaultCard = dbHelper.getDefaultCard()
        if (defaultCard != null) {
            etCardHolder.setText(defaultCard.cardHolderName)
            etCardNumber.setText(defaultCard.cardNumber)
            etExpiry.setText(defaultCard.expiryDate)
            cbSaveCard.isChecked = true
            btnSaveCard.text = "Update Card"
        }
    }

    private fun showCardOptions() {
        val cards = dbHelper.getAllCards()
        if (cards.isNotEmpty()) {
            val cardNumbers = cards.map { dbHelper.getLastFourDigits(it.cardNumber) }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Select Card")
                .setItems(cardNumbers) { _, which ->
                    val selected = cards[which]
                    etCardHolder.setText(selected.cardHolderName)
                    etCardNumber.setText(selected.cardNumber)
                    etExpiry.setText(selected.expiryDate)
                }
                .setPositiveButton("OK", null)
                .show()
        } else {
            Toast.makeText(this, "No saved cards", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}