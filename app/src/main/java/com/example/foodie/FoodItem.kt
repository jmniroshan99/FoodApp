package com.example.foodie

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FoodItem(
    val itemName: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageResId: Int,        // <-- use this property in adapters
    val ingredients: List<String>
) : Parcelable
