package com.example.foodie

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FoodItemAdapter(
    private val context: Context,
    private var itemList: List<FoodItem>
) : RecyclerView.Adapter<FoodItemAdapter.FoodItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodItemViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_home, parent, false)
        return FoodItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodItemViewHolder, position: Int) {
        val item = itemList[position]
        holder.itemName.text = item.itemName
        holder.itemPrice.text = "Rs. ${String.format("%.2f", item.price)}"
        holder.itemImage.setImageResource(item.imageResId)

        holder.itemView.setOnClickListener {
            val intent = Intent(context, ProductDetailsActivity::class.java)
            intent.putExtra("foodItem", item) // ✅ Parcelable works now
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = itemList.size

    fun updateItems(newItems: List<FoodItem>) {
        itemList = newItems
        notifyDataSetChanged()
    }

    class FoodItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val itemImage: ImageView = view.findViewById(R.id.burgerImage)
        val itemName: TextView = view.findViewById(R.id.burgerName)
        val itemPrice: TextView = view.findViewById(R.id.burgerPrice)
    }
}
