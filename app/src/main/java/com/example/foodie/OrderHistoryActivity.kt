package com.example.foodie

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var orderHistoryRecyclerView: RecyclerView
    private lateinit var orderHistoryAdapter: OrderHistoryAdapter
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        orderHistoryRecyclerView = findViewById(R.id.orderHistoryRecyclerView)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupRecyclerView()
        setupBottomNavigation()
        loadOrderHistory()
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.selectedItemId = R.id.navigation_orders

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navigation_orders -> {
                    true
                }
                R.id.navigation_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        orderHistoryAdapter = OrderHistoryAdapter(emptyList()) { orderId ->
            deleteOrder(orderId)
        }
        orderHistoryRecyclerView.layoutManager = LinearLayoutManager(this)
        orderHistoryRecyclerView.adapter = orderHistoryAdapter
    }

    private fun loadOrderHistory() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("orders")
            .whereEqualTo("userId", userId)
            .orderBy("orderId", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val orders = documents.toObjects(Order::class.java)
                orderHistoryAdapter.updateOrders(orders)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load order history.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteOrder(orderId: String) {
        firestore.collection("orders").document(orderId).delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Order deleted successfully.", Toast.LENGTH_SHORT).show()
                loadOrderHistory()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete order.", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        bottomNavigationView.selectedItemId = R.id.navigation_orders
    }
}