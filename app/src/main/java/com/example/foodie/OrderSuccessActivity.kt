package com.example.foodie

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OrderSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_success)

        val orderId = intent.getStringExtra("orderId") ?: "N/A"
        val totalAmount = intent.getDoubleExtra("totalAmount", 0.0)

        val orderIdTextView = findViewById<TextView>(R.id.orderIdTextView)
        val totalAmountTextView = findViewById<TextView>(R.id.totalAmountTextView)
        val trackOrderButton = findViewById<Button>(R.id.trackOrderButton)
        val continueShoppingButton = findViewById<Button>(R.id.continueShoppingButton)

        orderIdTextView.text = "Order #${orderId.take(8).uppercase()}"
        totalAmountTextView.text = "Rs. ${String.format("%.2f", totalAmount)}"

        trackOrderButton.setOnClickListener {
            val intent = Intent(this, TrackOrderActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        continueShoppingButton.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Prevent going back to cart
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}