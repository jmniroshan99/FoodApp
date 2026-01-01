package com.example.foodie

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

class CartActivity : AppCompatActivity() {

    private lateinit var cartRecyclerView: RecyclerView
    private lateinit var totalPriceTextView: TextView
    private lateinit var checkoutButton: Button
    private lateinit var cartAdapter: CartAdapter

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private val TAG = "CartActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        cartRecyclerView = findViewById(R.id.cartRecyclerView)
        totalPriceTextView = findViewById(R.id.totalPriceTextView)
        checkoutButton = findViewById(R.id.checkoutButton)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        cartRecyclerView.layoutManager = LinearLayoutManager(this)
        cartAdapter = CartAdapter(CartRepository.items) { updateTotalPrice() }
        cartRecyclerView.adapter = cartAdapter

        updateTotalPrice()

        checkoutButton.setOnClickListener {
            if (CartRepository.items.isNotEmpty()) {
                // Check internet connection first
                if (!isNetworkAvailable()) {
                    showNoInternetDialog()
                    return@setOnClickListener
                }
                placeOrder()
            } else {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    private fun showNoInternetDialog() {
        AlertDialog.Builder(this)
            .setTitle("No Internet Connection")
            .setMessage("Please check your internet connection and try again.")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .setNegativeButton("Retry") { dialog, _ ->
                dialog.dismiss()
                if (isNetworkAvailable()) {
                    placeOrder()
                } else {
                    Toast.makeText(this, "Still no internet connection", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun placeOrder() {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        // Show loading
        checkoutButton.isEnabled = false
        checkoutButton.text = "Processing..."

        Log.d(TAG, "Starting checkout process...")
        Log.d(TAG, "User ID: $userId")
        Log.d(TAG, "Network available: ${isNetworkAvailable()}")

        val userDocRef = firestore.collection("user_detail").document(userId)

        // Try to get from server first, fallback to cache
        userDocRef.get(Source.DEFAULT).addOnSuccessListener { document ->

            Log.d(TAG, "Document retrieved successfully")
            Log.d(TAG, "Document exists: ${document.exists()}")

            if (!document.exists()) {
                Log.w(TAG, "User profile doesn't exist")
                showAddressRequiredDialog()
                checkoutButton.isEnabled = true
                checkoutButton.text = "Checkout"
                return@addOnSuccessListener
            }

            val address = document.getString("address")
            Log.d(TAG, "Retrieved address: $address")

            if (address.isNullOrEmpty() || address == "Not set") {
                Log.w(TAG, "Address is empty or not set")
                showAddressRequiredDialog()
                checkoutButton.isEnabled = true
                checkoutButton.text = "Checkout"
                return@addOnSuccessListener
            }

            // Address is valid, proceed with order
            createOrder(userId, address)

        }.addOnFailureListener { e ->
            Log.e(TAG, "Failed to retrieve user profile", e)

            when {
                !isNetworkAvailable() -> {
                    showNoInternetDialog()
                }
                e.message?.contains("PERMISSION_DENIED") == true -> {
                    Toast.makeText(this, "Permission denied. Please check Firebase rules.", Toast.LENGTH_LONG).show()
                }
                else -> {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            checkoutButton.isEnabled = true
            checkoutButton.text = "Checkout"
        }
    }

    private fun createOrder(userId: String, address: String) {
        val orderId = firestore.collection("orders").document().id
        val totalAmount = CartRepository.getCartTotal()

        val order = Order(
            orderId = orderId,
            items = CartRepository.items.toList(),
            totalAmount = totalAmount,
            address = address,
            orderStatus = "Waiting to be accepted",
            userId = userId
        )

        Log.d(TAG, "Creating order: $orderId")

        firestore.collection("orders").document(orderId).set(order)
            .addOnSuccessListener {
                Log.d(TAG, "Order placed successfully")
                CartRepository.clearCart()
                cartAdapter.notifyDataSetChanged()
                updateTotalPrice()

                // Navigate to Order Success Activity
                val intent = Intent(this, OrderSuccessActivity::class.java)
                intent.putExtra("orderId", orderId)
                intent.putExtra("totalAmount", totalAmount)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to place order: ${e.message}", e)

                when {
                    !isNetworkAvailable() -> {
                        showNoInternetDialog()
                    }
                    else -> {
                        Toast.makeText(this, "Failed to place order: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }

                checkoutButton.isEnabled = true
                checkoutButton.text = "Checkout"
            }
    }

    private fun showAddressRequiredDialog() {
        AlertDialog.Builder(this)
            .setTitle("Address Required")
            .setMessage("Please add your delivery address in your profile before placing an order.")
            .setPositiveButton("Go to Profile") { _, _ ->
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        cartAdapter.notifyDataSetChanged()
        updateTotalPrice()
        checkoutButton.isEnabled = true
        checkoutButton.text = "Checkout"
    }

    private fun updateTotalPrice() {
        totalPriceTextView.text = String.format("Rs. %.2f", CartRepository.getCartTotal())
    }
}