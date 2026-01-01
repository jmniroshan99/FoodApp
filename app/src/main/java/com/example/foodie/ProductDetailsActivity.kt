package com.example.foodie

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProductDetailsActivity : AppCompatActivity() {

    private lateinit var productImageView: ImageView
    private lateinit var productNameTextView: TextView
    private lateinit var productCostView: TextView
    private lateinit var productDescriptionTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_details)

        // assign views
        productImageView = findViewById(R.id.productImageView)
        productNameTextView = findViewById(R.id.productNameTextView)
        productCostView = findViewById(R.id.productCostView)
        productDescriptionTextView = findViewById(R.id.productDescriptionTextView)

        // Receive FoodItem from intent
        val foodItem = intent.getParcelableExtra<FoodItem>("foodItem")
        foodItem?.let {
            productNameTextView.text = it.itemName
            productCostView.text = "Rs. ${it.price}"  // <-- fixed
            productDescriptionTextView.text = it.description
            productImageView.setImageResource(it.imageResId)
        }
    }
}
