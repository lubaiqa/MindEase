package com.example.mindease.ui.counselor

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ConfirmedAppointmentsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var appointmentsContainer: LinearLayout
    private lateinit var tvMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmed_appointments)

        appointmentsContainer = findViewById(R.id.confirmedAppointmentsContainer)
        tvMessage = findViewById(R.id.tvConfirmedMessage)

        loadAppointments()
    }

    private fun loadAppointments() {
        val counselorId = auth.currentUser?.uid

        if (counselorId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("bookings")
            .whereEqualTo("counselorId", counselorId)
            .whereEqualTo("status", "Confirmed")
            .get()
            .addOnSuccessListener { documents ->

                appointmentsContainer.removeAllViews()

                if (documents.isEmpty) {
                    tvMessage.text = "No confirmed appointments yet."
                    tvMessage.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                tvMessage.visibility = View.GONE

                for (document in documents) {
                    val date = document.getString("date") ?: "N/A"
                    val time = document.getString("time") ?: "N/A"
                    val type = document.getString("sessionType") ?: "N/A"
                    val note = document.getString("note") ?: "No note"

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(30, 30, 30, 30)
                        setBackgroundResource(R.drawable.input_background)
                        elevation = 4f
                    }

                    val details = TextView(this).apply {
                        text = "Confirmed Appointment\n\nDate: $date\nTime: $time\nSession: $type\nNote: $note"
                        textSize = 16f
                        setTextColor(android.graphics.Color.DKGRAY)
                    }

                    val meetingLink = document.getString("meetingLink")

                    val linkView = TextView(this).apply {
                        text = if (type.equals("Online", ignoreCase = true)) {
                            if (meetingLink.isNullOrBlank()) {
                                "Meeting link: Not added yet"
                            } else {
                                "Meeting link: $meetingLink"
                            }
                        } else {
                            "In-person appointment"
                        }
                        textSize = 14f
                        setTextColor(android.graphics.Color.rgb(35, 75, 62))
                        setPadding(0, 18, 0, 0)
                    }

                    card.addView(details)
                    card.addView(linkView)

                    if (type.equals("Online", ignoreCase = true)) {
                        val linkInput = android.widget.EditText(this).apply {
                            hint = "Enter meeting link"
                            setSingleLine(true)
                        }

                        val saveLink = android.widget.Button(this).apply {
                            text = "Save Meeting Link"
                            setOnClickListener {
                                val link = linkInput.text.toString().trim()

                                if (!link.startsWith("https://")) {
                                    linkInput.error = "Enter a valid HTTPS link"
                                    return@setOnClickListener
                                }

                                document.reference.update("meetingLink", link)
                                    .addOnSuccessListener {
                                        linkView.text = "Meeting link: $link"
                                        Toast.makeText(
                                            this@ConfirmedAppointmentsActivity,
                                            "Meeting link saved",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(
                                            this@ConfirmedAppointmentsActivity,
                                            "Could not save link",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            }
                        }

                        card.addView(linkInput)
                        card.addView(saveLink)
                    }

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 24)

                    appointmentsContainer.addView(card, params)
                }
            }
            .addOnFailureListener {
                tvMessage.text = "Unable to load confirmed appointments."
                tvMessage.visibility = View.VISIBLE
            }
    }
}
