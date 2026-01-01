package com.example.foodie

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.foodie.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class User(
    val name: String = "",
    val email: String = "",
    val address: String = "",
    val phone: String = ""
)

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        binding.loginText.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.button.setOnClickListener {
            val name = binding.editText.text.toString().trim()
            val email = binding.editTextTextEmailAddress.text.toString().trim()
            val password = binding.editTextTextPassword2.text.toString().trim()
            val address = binding.editTextText2.text.toString().trim()
            val phone = binding.editTextPhone.text.toString().trim()

            if (name.isEmpty()) {
                binding.editText.error = "Name is required"
                binding.editText.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                binding.editTextTextEmailAddress.error = "Email is required"
                binding.editTextTextEmailAddress.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.editTextTextPassword2.error = "Password is required"
                binding.editTextTextPassword2.requestFocus()
                return@setOnClickListener
            }

            if (password.length < 6) {
                binding.editTextTextPassword2.error = "Password must be at least 6 characters"
                binding.editTextTextPassword2.requestFocus()
                return@setOnClickListener
            }

            if (address.isEmpty()) {
                binding.editTextText2.error = "Address is required"
                binding.editTextText2.requestFocus()
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                binding.editTextPhone.error = "Phone is required"
                binding.editTextPhone.requestFocus()
                return@setOnClickListener
            }

            // Show loading
            binding.button.isEnabled = false
            binding.button.text = "Creating Account..."

            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val userId = firebaseAuth.currentUser!!.uid
                        val user = User(name, email, address, phone)

                        // Save to user_detail collection
                        firestore.collection("user_detail").document(userId)
                            .set(user)
                            .addOnSuccessListener {
                                Log.d("SignupActivity", "User profile created successfully for $userId")
                                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()

                                // Navigate to login
                                val intent = Intent(this, LoginActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Log.e("SignupActivity", "Error creating profile: ${e.message}")
                                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                binding.button.isEnabled = true
                                binding.button.text = "Sign Up"
                            }
                    } else {
                        Log.e("SignupActivity", "Auth error: ${task.exception?.message}")
                        Toast.makeText(this, "Signup failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                        binding.button.isEnabled = true
                        binding.button.text = "Sign Up"
                    }
                }
        }
    }
}