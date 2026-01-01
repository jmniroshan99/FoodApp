package com.example.foodie

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CartItem(
    val itemName: String,
    val itemPrice: Double,
    var quantity: Int,
    val itemImage: Int  // must be Int for drawable resource
) : Parcelable
