package com.example.mindease.ui.user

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

class MyBookingsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var bookingContainer: LinearLayout
    private lateinit var tvNoBookings: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bookings)

        bookingContainer = findViewById(R.id.bookingListContainer)
        tvNoBookings = findViewById(R.id.tvNoBookings)

        loadBookings()
    }

    private fun loadBookings() {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("bookings")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->

                bookingContainer.removeAllViews()

                if (documents.isEmpty) {
                    tvNoBookings.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                tvNoBookings.visibility = View.GONE

                for (document in documents) {
                    val counselorName =
                        document.getString("counselorName") ?: "Counselor"

                    val date = document.getString("date") ?: ""
                    val time = document.getString("time") ?: ""
                    val status = document.getString("status") ?: "Pending"
                    val type = document.getString("sessionType") ?: ""

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(35, 30, 35, 30)
                        setBackgroundResource(R.drawable.input_background)
                        elevation = 4f
                    }

                    val title = TextView(this).apply {
                        text = counselorName
                        textSize = 20f
                        setTextColor(android.graphics.Color.rgb(35, 75, 62))
                    }

                    val details = TextView(this).apply {
                        text = "Date: $date\nTime: $time\nSession: $type\nStatus: $status"
                        textSize = 15f
                        setTextColor(android.graphics.Color.DKGRAY)
                        setPadding(0, 15, 0, 0)
                    }

                    val openButton = TextView(this).apply {
                        text = "View Booking Details"
                        textSize = 15f
                        gravity = Gravity.CENTER
                        setTextColor(android.graphics.Color.WHITE)
                        setPadding(20, 18, 20, 18)
                        setBackgroundColor(android.graphics.Color.rgb(35, 75, 62))

                        setOnClickListener {
                            val intent = android.content.Intent(
                                this@MyBookingsActivity,
                                BookingDetailsActivity::class.java
                            )
                            intent.putExtra("bookingId", document.id)
                            startActivity(intent)
                        }
                    }

                    card.addView(title)
                    card.addView(details)
                    card.addView(openButton)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 24)

                    bookingContainer.addView(card, params)
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Unable to load bookings",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
