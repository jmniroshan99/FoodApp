package com.example.foodie

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Load splash icon
        try {
            val splashIcon = findViewById<ImageView>(R.id.splashIcon)
            val inputStream: InputStream = assets.open("splash_icon.png")
            val drawable = Drawable.createFromStream(inputStream, null)
            splashIcon.setImageDrawable(drawable)
        } catch (e: IOException) {
            Log.e("MainActivity", "Error loading splash icon: ${e.message}")
        }

        CoroutineScope(Dispatchers.Main).launch {
            delay(2000)

            // Check if user is logged in
            val sharedPreferences = getSharedPreferences("FoodiePrefs", Context.MODE_PRIVATE)
            val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)

            val intent = if (isLoggedIn) {
                Intent(this@MainActivity, HomeActivity::class.java)
            } else {
                Intent(this@MainActivity, LoginActivity::class.java)
            }

            startActivity(intent)
            finish()
        }
    }
}