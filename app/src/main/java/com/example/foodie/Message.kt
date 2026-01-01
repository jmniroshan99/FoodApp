package com.example.foodie

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Message(
    val text: String? = null,
    val type: Int,
    val combo: Combo? = null
) : Parcelable {
    companion object {
        const val TYPE_USER = 0
        const val TYPE_BOT = 1
        const val TYPE_COMBO = 2
    }
}
