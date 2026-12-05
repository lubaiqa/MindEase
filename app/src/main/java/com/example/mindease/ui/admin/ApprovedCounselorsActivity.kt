package com.example.mindease.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.firestore.FirebaseFirestore

class ApprovedCounselorsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var container: LinearLayout
    private lateinit var message: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_approved_counselors)

        container = findViewById(R.id.approvedCounselorsContainer)
        message = findViewById(R.id.tvApprovedMessage)

        loadApprovedCounselors()
    }

    private fun loadApprovedCounselors() {
        db.collection("users")
            .whereEqualTo("role", "counselor")
            .whereEqualTo("verificationStatus", "approved")
            .get()
            .addOnSuccessListener { documents ->

                container.removeAllViews()

                if (documents.isEmpty) {
                    message.text = "No approved counselors found."
                    message.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                message.visibility = View.GONE

                for (document in documents) {
                    val uid = document.id
                    val name = document.getString("name") ?: "Unknown"
                    val email = document.getString("email") ?: "No email"

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(30, 30, 30, 30)
                        setBackgroundResource(R.drawable.input_background)
                        elevation = 4f
                    }

                    val details = TextView(this).apply {
                        text = "Counselor: $name\nEmail: $email\nStatus: Approved"
                        textSize = 16f
                        setTextColor(android.graphics.Color.DKGRAY)
                    }

                    val removeButton = Button(this).apply {
                        text = "Remove Approval"
                        setOnClickListener {
                            updateStatus(uid)
                        }
                    }

                    card.addView(details)
                    card.addView(removeButton)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 24)

                    container.addView(card, params)
                }
            }
            .addOnFailureListener {
                message.text = "Unable to load approved counselors."
                message.visibility = View.VISIBLE
            }
    }

    private fun updateStatus(uid: String) {
        db.collection("users")
            .document(uid)
            .update("verificationStatus", "rejected")
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Counselor approval removed",
                    Toast.LENGTH_SHORT
                ).show()
                loadApprovedCounselors()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Could not update counselor",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
