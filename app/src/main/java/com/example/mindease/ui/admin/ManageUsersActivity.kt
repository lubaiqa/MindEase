package com.example.mindease.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.firestore.FirebaseFirestore

class ManageUsersActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var usersContainer: LinearLayout
    private lateinit var tvMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_users)

        usersContainer = findViewById(R.id.usersContainer)
        tvMessage = findViewById(R.id.tvUsersMessage)

        loadUsers()
    }

    private fun loadUsers() {
        db.collection("users")
            .whereEqualTo("role", "user")
            .get()
            .addOnSuccessListener { documents ->

                usersContainer.removeAllViews()

                if (documents.isEmpty) {
                    tvMessage.text = "No users found."
                    tvMessage.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                tvMessage.visibility = View.GONE

                for (document in documents) {
                    val name = document.getString("name") ?: "Unknown"
                    val email = document.getString("email") ?: "No email"

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(30, 30, 30, 30)
                        setBackgroundResource(R.drawable.input_background)
                        elevation = 4f
                    }

                    val details = TextView(this).apply {
                        text = "User: $name\nEmail: $email"
                        textSize = 16f
                        setTextColor(android.graphics.Color.DKGRAY)
                    }

                    card.addView(details)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 24)

                    usersContainer.addView(card, params)
                }
            }
            .addOnFailureListener {
                tvMessage.text = "Unable to load users."
                tvMessage.visibility = View.VISIBLE
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
            }
    }
}
