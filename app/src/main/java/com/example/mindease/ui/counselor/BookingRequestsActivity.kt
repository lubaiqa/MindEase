package com.example.mindease.ui.counselor

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BookingRequestsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var requestContainer: LinearLayout
    private lateinit var tvMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_requests)

        requestContainer = findViewById(R.id.bookingRequestsContainer)
        tvMessage = findViewById(R.id.tvRequestMessage)

        loadRequests()
    }

    private fun loadRequests() {
        val counselorId = auth.currentUser?.uid

        if (counselorId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("bookings")
            .whereEqualTo("counselorId", counselorId)
            .get()
            .addOnSuccessListener { documents ->

                requestContainer.removeAllViews()

                val pendingRequests = documents.filter {
                    it.getString("status") == "Pending"
                }

                if (pendingRequests.isEmpty()) {
                    tvMessage.text = "No pending booking requests."
                    tvMessage.visibility = TextView.VISIBLE
                    return@addOnSuccessListener
                }

                tvMessage.visibility = TextView.GONE

                for (document in pendingRequests) {
                    val bookingId = document.id
                    val userId = document.getString("userId") ?: ""
                    val date = document.getString("date") ?: ""
                    val time = document.getString("time") ?: ""
                    val type = document.getString("sessionType") ?: ""
                    val note = document.getString("note") ?: ""

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(30, 30, 30, 30)
                        setBackgroundResource(R.drawable.input_background)
                        elevation = 4f
                    }

                    val details = TextView(this).apply {
                        text = "Appointment Request\n\nDate: $date\nTime: $time\nSession: $type\nNote: $note"
                        textSize = 16f
                        setTextColor(android.graphics.Color.DKGRAY)
                    }

                    val buttons = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                    }

                    val acceptButton = Button(this).apply {
                        text = "Accept"
                        setOnClickListener {
                            updateRequest(bookingId, "Confirmed", userId)
                        }
                    }

                    val rejectButton = Button(this).apply {
                        text = "Reject"
                        setOnClickListener {
                            updateRequest(bookingId, "Cancelled", userId)
                        }
                    }

                    buttons.addView(acceptButton)
                    buttons.addView(rejectButton)

                    card.addView(details)
                    card.addView(buttons)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 24)

                    requestContainer.addView(card, params)
                }
            }
            .addOnFailureListener {
                tvMessage.text = "Unable to load booking requests."
                tvMessage.visibility = TextView.VISIBLE
            }
    }

    private fun updateRequest(
        bookingId: String,
        newStatus: String,
        userId: String
    ) {
        val counselorId = auth.currentUser?.uid ?: return

        db.collection("bookings")
            .document(bookingId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists() ||
                    document.getString("counselorId") != counselorId ||
                    document.getString("status") != "Pending"
                ) {
                    Toast.makeText(this, "Request is no longer available", Toast.LENGTH_SHORT).show()
                    loadRequests()
                    return@addOnSuccessListener
                }

                document.reference.update("status", newStatus)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            if (newStatus == "Confirmed") "Request accepted" else "Request rejected",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadRequests()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Could not update request", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Unable to verify request", Toast.LENGTH_SHORT).show()
            }
    }
}
