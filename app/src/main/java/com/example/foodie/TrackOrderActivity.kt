package com.example.foodie

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TrackOrderActivity : AppCompatActivity() {

    private lateinit var backButton: ImageButton
    private lateinit var invoiceTextView: TextView
    private lateinit var totalBillTextView: TextView
    private lateinit var addressTextView: TextView
    private lateinit var orderItemsRecyclerView: RecyclerView
    private lateinit var cartAdapter: CartAdapter

    // Timeline circles
    private lateinit var circle1: View
    private lateinit var circle2: View
    private lateinit var circle3: View
    private lateinit var circle4: View

    // Timeline lines
    private lateinit var line1: View
    private lateinit var line2: View
    private lateinit var line3: View

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private var currentOrderId: String? = null
    private val TAG = "TrackOrderActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_track_order)

        initializeViews()

        backButton.setOnClickListener {
            finish()
        }

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        orderItemsRecyclerView.layoutManager = LinearLayoutManager(this)
        cartAdapter = CartAdapter(mutableListOf()) {}
        cartAdapter.isQuantityChangeable = false
        orderItemsRecyclerView.adapter = cartAdapter

        loadOrderDetails()
    }

    private fun initializeViews() {
        backButton = findViewById(R.id.backButton)
        invoiceTextView = findViewById(R.id.invoiceTextView)
        totalBillTextView = findViewById(R.id.totalBillTextView)
        addressTextView = findViewById(R.id.addressTextView)
        orderItemsRecyclerView = findViewById(R.id.orderItemsRecyclerView)

        // Timeline elements
        circle1 = findViewById(R.id.circle1)
        circle2 = findViewById(R.id.circle2)
        circle3 = findViewById(R.id.circle3)
        circle4 = findViewById(R.id.circle4)

        line1 = findViewById(R.id.line1)
        line2 = findViewById(R.id.line2)
        line3 = findViewById(R.id.line3)
    }

    private fun loadOrderDetails() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection("orders")
            .whereEqualTo("userId", userId)
            .orderBy("orderId", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e(TAG, "Listen failed.", e)
                    Toast.makeText(this, "Error loading order: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    try {
                        val order = snapshots.documents[0].toObject(Order::class.java)
                        currentOrderId = snapshots.documents[0].id

                        order?.let {
                            Log.d(TAG, "Order status: ${it.orderStatus}")

                            invoiceTextView.text = "Invoice: ${it.orderId.take(6).uppercase()}"
                            totalBillTextView.text = String.format("Rs. %.2f", it.totalAmount)
                            addressTextView.text = it.address
                            cartAdapter.updateCartItems(it.items)

                            // Update timeline based on status
                            updateTimeline(it.orderStatus)
                        }
                    } catch (ex: Exception) {
                        Log.e(TAG, "Error processing order", ex)
                        Toast.makeText(this, "Error: ${ex.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    showNoActiveOrders()
                }
            }
    }

    private fun updateTimeline(status: String) {
        // Reset all to default
        resetTimeline()

        when (status.lowercase()) {
            "waiting to be accepted", "order received" -> {
                // Step 1 completed
                updateCircle(circle1, TimelineState.COMPLETED)
                updateLine(line1, TimelineState.PENDING)
                updateCircle(circle2, TimelineState.PENDING)
                updateLine(line2, TimelineState.PENDING)
                updateCircle(circle3, TimelineState.PENDING)
                updateLine(line3, TimelineState.PENDING)
                updateCircle(circle4, TimelineState.PENDING)
            }
            "preparing order", "preparing" -> {
                // Step 1 & 2 completed
                updateCircle(circle1, TimelineState.COMPLETED)
                updateLine(line1, TimelineState.COMPLETED)
                updateCircle(circle2, TimelineState.ACTIVE)
                updateLine(line2, TimelineState.PENDING)
                updateCircle(circle3, TimelineState.PENDING)
                updateLine(line3, TimelineState.PENDING)
                updateCircle(circle4, TimelineState.PENDING)
            }
            "on the way", "out for delivery" -> {
                // Step 1, 2, 3 completed
                updateCircle(circle1, TimelineState.COMPLETED)
                updateLine(line1, TimelineState.COMPLETED)
                updateCircle(circle2, TimelineState.COMPLETED)
                updateLine(line2, TimelineState.COMPLETED)
                updateCircle(circle3, TimelineState.ACTIVE)
                updateLine(line3, TimelineState.PENDING)
                updateCircle(circle4, TimelineState.PENDING)
            }
            "delivered", "completed" -> {
                // All completed
                updateCircle(circle1, TimelineState.COMPLETED)
                updateLine(line1, TimelineState.COMPLETED)
                updateCircle(circle2, TimelineState.COMPLETED)
                updateLine(line2, TimelineState.COMPLETED)
                updateCircle(circle3, TimelineState.COMPLETED)
                updateLine(line3, TimelineState.COMPLETED)
                updateCircle(circle4, TimelineState.COMPLETED)
            }
            else -> {
                // Default: Only first step
                updateCircle(circle1, TimelineState.ACTIVE)
            }
        }
    }

    private fun resetTimeline() {
        updateCircle(circle1, TimelineState.PENDING)
        updateCircle(circle2, TimelineState.PENDING)
        updateCircle(circle3, TimelineState.PENDING)
        updateCircle(circle4, TimelineState.PENDING)

        updateLine(line1, TimelineState.PENDING)
        updateLine(line2, TimelineState.PENDING)
        updateLine(line3, TimelineState.PENDING)
    }

    private fun updateCircle(circle: View, state: TimelineState) {
        circle.background = when (state) {
            TimelineState.COMPLETED -> ContextCompat.getDrawable(this, R.drawable.timeline_circle_completed)
            TimelineState.ACTIVE -> ContextCompat.getDrawable(this, R.drawable.timeline_circle_active)
            TimelineState.PENDING -> ContextCompat.getDrawable(this, R.drawable.timeline_circle_pending)
        }
    }

    private fun updateLine(line: View, state: TimelineState) {
        line.setBackgroundColor(
            when (state) {
                TimelineState.COMPLETED -> ContextCompat.getColor(this, R.color.green)
                TimelineState.ACTIVE -> ContextCompat.getColor(this, R.color.orange)
                TimelineState.PENDING -> ContextCompat.getColor(this, R.color.light_gray)
            }
        )
    }

    private fun showNoActiveOrders() {
        Toast.makeText(this, "No active orders", Toast.LENGTH_SHORT).show()
        finish()
    }

    enum class TimelineState {
        COMPLETED,
        ACTIVE,
        PENDING
    }
}