package com.example.mindease

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mindease.ui.auth.SignupActivity
import com.example.mindease.ui.user.UserDashboardActivity
import com.example.mindease.ui.counselor.CounselorDashboardActivity
import com.example.mindease.ui.admin.AdminDashboardActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvSignup = findViewById<TextView>(R.id.tvSignup)

        tvSignup.setOnClickListener {
            startActivity(
                Intent(this, SignupActivity::class.java)
            )
        }

        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            when {
                email.isEmpty() -> {
                    etEmail.error = "Enter your email"
                }

                password.isEmpty() -> {
                    etPassword.error = "Enter your password"
                }

                else -> {
                    btnLogin.isEnabled = false
                    btnLogin.text = "Logging in..."

                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                val uid = auth.currentUser?.uid

                                if (uid == null) {
                                    resetLoginButton(btnLogin)
                                    showMessage("User information not found")
                                    return@addOnCompleteListener
                                }

                                loadUserProfile(uid, btnLogin)

                            } else {
                                resetLoginButton(btnLogin)

                                showMessage(
                                    task.exception?.localizedMessage
                                        ?: "Login failed"
                                )
                            }
                        }
                }
            }
        }
    }

    private fun loadUserProfile(
        uid: String,
        btnLogin: Button
    ) {

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                resetLoginButton(btnLogin)

                if (!document.exists()) {
                    auth.signOut()
                    showMessage("User profile not found")
                    return@addOnSuccessListener
                }

                when (document.getString("role")) {

                    "user" -> {
                        openDashboard(UserDashboardActivity::class.java)
                    }

                    "counselor" -> {
                        openDashboard(CounselorDashboardActivity::class.java)
                    }

                    "admin" -> {
                        openDashboard(AdminDashboardActivity::class.java)
                    }

                    else -> {
                        auth.signOut()
                        showMessage("Invalid account role")
                    }
                }
            }
            .addOnFailureListener { exception ->

                resetLoginButton(btnLogin)

                showMessage(
                    "Could not load profile: ${exception.localizedMessage}"
                )
            }
    }

    private fun openDashboard(activity: Class<*>) {

        val intent = Intent(this, activity)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun resetLoginButton(button: Button) {
        button.isEnabled = true
        button.text = "Login"
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
