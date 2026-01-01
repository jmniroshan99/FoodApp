package com.example.foodie

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var foodItemAdapter: FoodItemAdapter
    private lateinit var bottomNavigationView: BottomNavigationView

    private lateinit var btnAll: Button
    private lateinit var btnBurger: Button
    private lateinit var btnCombo: Button
    private lateinit var btnFries: Button
    private lateinit var btnDrinks: Button
    private lateinit var btnDessert: Button

    private var currentSelectedButton: Button? = null
    private val allItems = mutableListOf<FoodItem>()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        initializeViews()
        setupRecyclerView()
        setupCategoryButtons()
        setupBottomNavigation()
        seedMenu()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerView)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)

        btnAll = findViewById(R.id.btnAll)
        btnBurger = findViewById(R.id.btnBurger)
        btnCombo = findViewById(R.id.btnCombo)
        btnFries = findViewById(R.id.btnFries)
        btnDrinks = findViewById(R.id.btnDrinks)
        btnDessert = findViewById(R.id.btnDessert)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        foodItemAdapter = FoodItemAdapter(this, allItems)
        recyclerView.adapter = foodItemAdapter
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.selectedItemId = R.id.navigation_home
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> true
                R.id.navigation_orders -> {
                    startActivity(Intent(this, OrderHistoryActivity::class.java))
                    true
                }
                R.id.navigation_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun setupCategoryButtons() {
        currentSelectedButton = btnAll
        updateButtonAppearance(btnAll, true)

        val buttons = mapOf(
            btnAll to "All",
            btnBurger to "Burgers",
            btnCombo to "Combos",
            btnFries to "Appetizers",
            btnDrinks to "Drinks",
            btnDessert to "Desserts"
        )

        buttons.forEach { (button, category) ->
            button.setOnClickListener {
                selectButton(button)
                filterItems(category)
            }
        }
    }

    private fun selectButton(button: Button) {
        currentSelectedButton?.let { updateButtonAppearance(it, false) }
        currentSelectedButton = button
        updateButtonAppearance(button, true)
    }

    private fun updateButtonAppearance(button: Button, isSelected: Boolean) {
        if (isSelected) {
            button.setBackgroundResource(R.drawable.button_selected)
            button.setTextColor(resources.getColor(R.color.white, null))
        } else {
            button.setBackgroundResource(R.drawable.button_unselected)
            button.setTextColor(resources.getColor(R.color.gray, null))
        }
    }

    private fun filterItems(category: String) {
        val filtered = if (category == "All") allItems else allItems.filter { it.category.equals(category, true) }
        foodItemAdapter.updateItems(filtered)
    }

    private fun seedMenu() {
        val defaultMenu = listOf(
            FoodItem(
                "Classic Burger",
                950.0,
                "Beef burger with cheese & sauce",
                "Burgers",
                R.drawable.burger_classic,
                emptyList()
            ),
            FoodItem(
                "Chicken Burger",
                880.0,
                "Crispy chicken fillet with mayo",
                "Burgers",
                R.drawable.burger_chicken,
                emptyList()
            ),
            FoodItem(
                "Double Cheese Burger",
                1150.0,
                "Stacked double patty & cheese",
                "Burgers",
                R.drawable.burger_double,
                emptyList()
            ),
            FoodItem(
                "Spicy Burger",
                990.0,
                "Hot chili sauce & crispy patty",
                "Burgers",
                R.drawable.burger_spicy,
                emptyList()
            ),
            FoodItem(
                "Veg Burger",
                820.0,
                "Tasty vegetable patty",
                "Burgers",
                R.drawable.burger_veg,
                emptyList()
            ),
            FoodItem(
                "Burger Combo",
                1500.0,
                "Burger + Fries + Drink",
                "Combos",
                R.drawable.combo_burger,
                emptyList()
            ),
            FoodItem(
                "Family Combo",
                3200.0,
                "2 Burgers + Large Fries + Drinks",
                "Combos",
                R.drawable.combo_family,
                emptyList()
            ),
            FoodItem(
                "French Fries",
                650.0,
                "Crispy salted fries",
                "Appetizers",
                R.drawable.fries_plain,
                emptyList()
            ),
            FoodItem(
                "Cheese Fries",
                780.0,
                "Fries topped with cheese sauce",
                "Appetizers",
                R.drawable.fries_cheese,
                emptyList()
            ),
            FoodItem(
                "Coca-Cola",
                300.0,
                "Chilled soft drink",
                "Drinks",
                R.drawable.drink_coke,
                emptyList()
            ),
            FoodItem(
                "Pepsi",
                300.0,
                "Refreshing cola",
                "Drinks",
                R.drawable.drink_pepsi,
                emptyList()
            ),
            FoodItem(
                "Ice Cream Sundae",
                450.0,
                "Vanilla ice cream with toppings",
                "Desserts",
                R.drawable.dessert_icecream,
                emptyList()
            ),
            FoodItem(
                "Chocolate Brownie",
                550.0,
                "Warm brownie with ice cream",
                "Desserts",
                R.drawable.dessert_brownie,
                emptyList()
            )
        )

        allItems.addAll(defaultMenu)
        foodItemAdapter.updateItems(allItems)
    }
}
