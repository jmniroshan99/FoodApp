package com.example.foodie

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
data class Combo(
    val introText: String,
    val items: @RawValue List<FoodItem>, // @RawValue allows FoodItem list
    val totalPrice: Double
) : Parcelable
