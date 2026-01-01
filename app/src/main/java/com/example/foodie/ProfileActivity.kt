package com.example.foodie

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.IOException
import java.io.InputStream

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var bottomNavigationView: BottomNavigationView

    private lateinit var profileRootLayout: ConstraintLayout
    private lateinit var profileImageView: ImageView
    private lateinit var userNameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var phoneTextView: TextView
    private lateinit var addressTextView: TextView

    private lateinit var userNameEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var addressEditText: EditText

    private lateinit var editProfileButton: Button
    private lateinit var saveProfileButton: Button
    private lateinit var logoutButton: Button

    private val TAG = "ProfileActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        initializeViews()
        loadProfileImage()
        loadUserProfile()
        setupBottomNavigation()

        editProfileButton.setOnClickListener {
            setEditMode(true)
        }

        saveProfileButton.setOnClickListener {
            saveUserProfile()
        }

        logoutButton.setOnClickListener {
            auth.signOut()
            val sharedPreferences = getSharedPreferences("FoodiePrefs", Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.putBoolean("isLoggedIn", false)
            editor.apply()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun initializeViews() {
        profileRootLayout = findViewById(R.id.profile_root_layout)
        profileImageView = findViewById(R.id.profileImageView)
        userNameTextView = findViewById(R.id.userNameTextView)
        emailTextView = findViewById(R.id.emailTextView)
        phoneTextView = findViewById(R.id.phoneTextView)
        addressTextView = findViewById(R.id.addressTextView)
        userNameEditText = findViewById(R.id.userNameEditText)
        phoneEditText = findViewById(R.id.phoneEditText)
        addressEditText = findViewById(R.id.addressEditText)
        editProfileButton = findViewById(R.id.editProfileButton)
        saveProfileButton = findViewById(R.id.saveProfileButton)
        logoutButton = findViewById(R.id.logoutButton)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.selectedItemId = R.id.navigation_profile
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navigation_orders -> {
                    startActivity(Intent(this, OrderHistoryActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navigation_profile -> true
                else -> false
            }
        }
    }

    private fun loadProfileImage() {
        try {
            val inputStream: InputStream = assets.open("profile_default.png")
            val drawable = Drawable.createFromStream(inputStream, null)
            profileImageView.setImageDrawable(drawable)
        } catch (e: IOException) {
            Log.e(TAG, "Error loading profile image: ${e.message}")
        }
    }

    private fun setEditMode(isEditing: Boolean) {
        userNameTextView.visibility = if (isEditing) View.GONE else View.VISIBLE
        phoneTextView.visibility = if (isEditing) View.GONE else View.VISIBLE
        addressTextView.visibility = if (isEditing) View.GONE else View.VISIBLE
        editProfileButton.visibility = if (isEditing) View.GONE else View.VISIBLE

        userNameEditText.visibility = if (isEditing) View.VISIBLE else View.GONE
        phoneEditText.visibility = if (isEditing) View.VISIBLE else View.GONE
        addressEditText.visibility = if (isEditing) View.VISIBLE else View.GONE
        saveProfileButton.visibility = if (isEditing) View.VISIBLE else View.GONE

        if (isEditing) {
            userNameEditText.setText(userNameTextView.text)
            phoneEditText.setText(phoneTextView.text)
            addressEditText.setText(addressTextView.text)
        }
    }

    private fun loadUserProfile() {
        val userId = auth.currentUser?.uid
        val currentEmail = auth.currentUser?.email

        if (userId == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
            return
        }

        val userDocRef = firestore.collection("user_detail").document(userId)
        userDocRef.get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val name = document.getString("name") ?: ""
                    val email = document.getString("email") ?: currentEmail ?: ""
                    val phone = document.getString("phone") ?: ""
                    val address = document.getString("address") ?: ""

                    userNameTextView.text = if (name.isNotEmpty()) name else "Not set"
                    emailTextView.text = email
                    phoneTextView.text = if (phone.isNotEmpty()) phone else "Not set"
                    addressTextView.text = if (address.isNotEmpty()) address else "Not set"
                } else {
                    // create default profile if missing
                    val defaultProfile: Map<String, Any> = mapOf(
                        "name" to "",
                        (("email" to currentEmail) ?: "") as Pair<String, String>,
                        "phone" to "",
                        "address" to ""
                    )
                    userDocRef.set(defaultProfile)
                        .addOnSuccessListener {
                            userNameTextView.text = "Not set"
                            emailTextView.text = currentEmail ?: ""
                            phoneTextView.text = "Not set"
                            addressTextView.text = "Not set"
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Error creating profile", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveUserProfile() {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val name = userNameEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val address = addressEditText.text.toString().trim()

        if (name.isEmpty()) {
            userNameEditText.error = "Name is required"
            userNameEditText.requestFocus()
            return
        }
        if (address.isEmpty()) {
            addressEditText.error = "Address is required"
            addressEditText.requestFocus()
            return
        }

        val userUpdates: Map<String, Any> = mapOf(
            "name" to name,
            "email" to (auth.currentUser?.email ?: ""),
            "phone" to phone,
            "address" to address
        )

        val userDocRef = firestore.collection("user_detail").document(userId)
        userDocRef.set(userUpdates)
            .addOnSuccessListener {
                userNameTextView.text = name
                phoneTextView.text = phone
                addressTextView.text = address
                setEditMode(false)

                // Snackbar notification
                Snackbar.make(profileRootLayout, "Profile saved successfully", Snackbar.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error saving profile", Toast.LENGTH_SHORT).show()
            }
    }
}
