package com.example.mindease.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etSignupEmail: EditText
    private lateinit var etSignupPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var rgRole: RadioGroup
    private lateinit var btnCreateAccount: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        etFullName = findViewById(R.id.etFullName)
        etSignupEmail = findViewById(R.id.etSignupEmail)
        etSignupPassword = findViewById(R.id.etSignupPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        rgRole = findViewById(R.id.rgRole)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)

        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        tvLogin.setOnClickListener {
            finish()
        }

        btnCreateAccount.setOnClickListener {
            registerUser()
        }
    }

    private fun registerUser() {

        val name = etFullName.text.toString().trim()
        val email = etSignupEmail.text.toString().trim()
        val password = etSignupPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        val role = when (rgRole.checkedRadioButtonId) {
            R.id.rbCounselor -> "counselor"
            R.id.rbUser -> "user"
            else -> ""
        }

        when {
            name.isEmpty() -> {
                etFullName.error = "Please enter your name"
                return
            }

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                etSignupEmail.error = "Enter a valid email"
                return
            }

            password.length < 6 -> {
                etSignupPassword.error =
                    "Password must be at least 6 characters"
                return
            }

            password != confirmPassword -> {
                etConfirmPassword.error = "Passwords do not match"
                return
            }

            role.isEmpty() -> {
                Toast.makeText(
                    this,
                    "Please select your account type",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        btnCreateAccount.isEnabled = false
        btnCreateAccount.text = "Creating Account..."

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val uid = auth.currentUser?.uid

                    if (uid == null) {
                        resetButton()
                        showMessage("Account created, but user ID is missing")
                        return@addOnCompleteListener
                    }

                    saveUserProfile(uid, name, email, role)

                } else {
                    resetButton()

                    showMessage(
                        task.exception?.localizedMessage
                            ?: "Registration failed"
                    )
                }
            }
    }

    private fun saveUserProfile(
        uid: String,
        name: String,
        email: String,
        role: String
    ) {

        val userData = hashMapOf<String, Any>(
            "uid" to uid,
            "name" to name,
            "email" to email,
            "role" to role,
            "createdAt" to FieldValue.serverTimestamp()
        )

        if (role == "counselor") {
            userData["verificationStatus"] = "pending"
        }

        db.collection("users")
            .document(uid)
            .set(userData)
            .addOnSuccessListener {

                showMessage(
                    if (role == "counselor") {
                        "Account created! Your counselor profile is pending approval."
                    } else {
                        "Account created successfully!"
                    }
                )

                finish()
            }
            .addOnFailureListener { exception ->

                resetButton()

                showMessage(
                    "Account created, but profile save failed: " +
                            (exception.localizedMessage ?: "Unknown error")
                )
            }
    }

    private fun resetButton() {
        btnCreateAccount.isEnabled = true
        btnCreateAccount.text = "Create Account"
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
