package com.example.kutirakone.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.kutirakone.databinding.ActivityLoginBinding
import com.example.kutirakone.ui.MainActivity
import com.example.kutirakone.util.FirebaseRefs

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (FirebaseRefs.auth.currentUser != null) {
            openMainScreen()
            return
        }

        binding.btnAuth.setOnClickListener { handleAuth() }
        binding.tvToggleMode.setOnClickListener {
            isLoginMode = !isLoginMode
            updateModeUI()
        }
        updateModeUI()
    }

    private fun updateModeUI() {
        if (isLoginMode) {
            binding.tvTitle.text = "Login"
            binding.btnAuth.text = "Login"
            binding.tvToggleMode.text = "No account? Sign up"
        } else {
            binding.tvTitle.text = "Create Account"
            binding.btnAuth.text = "Sign up"
            binding.tvToggleMode.text = "Already have an account? Login"
        }
    }

    private fun handleAuth() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isBlank() || password.isBlank()) {
            toast("Email and password are required")
            return
        }
        if (password.length < 6) {
            toast("Password should be at least 6 characters")
            return
        }

        binding.btnAuth.isEnabled = false
        if (isLoginMode) loginUser(email, password) else signUpUser(email, password)
    }

    private fun loginUser(email: String, password: String) {
        FirebaseRefs.auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                toast("Login successful")
                openMainScreen()
            }
            .addOnFailureListener { e ->
                binding.btnAuth.isEnabled = true
                toast(e.message ?: "Login failed")
            }
    }

    private fun signUpUser(email: String, password: String) {
        FirebaseRefs.auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                toast("Account created")
                openMainScreen()
            }
            .addOnFailureListener { e ->
                binding.btnAuth.isEnabled = true
                toast(e.message ?: "Sign up failed")
            }
    }

    private fun openMainScreen() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
