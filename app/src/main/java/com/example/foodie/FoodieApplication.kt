package com.example.foodie

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

class FoodieApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            Log.d("FoodieApplication", "Firebase initialized successfully")

            // Configure Firestore settings
            val firestore = FirebaseFirestore.getInstance()
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)  // Enable offline persistence
                .build()
            firestore.firestoreSettings = settings

            Log.d("FoodieApplication", "Firestore configured successfully")

        } catch (e: Exception) {
            Log.e("FoodieApplication", "Firebase initialization error: ${e.message}", e)
        }
    }
}