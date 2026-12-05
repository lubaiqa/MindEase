package com.example.mindease.ui.user

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BookingDetailsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var tvCounselor: TextView
    private lateinit var tvSpecialization: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvType: TextView
    private lateinit var tvFee: TextView
    private lateinit var tvNote: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnCancel: Button

    private var bookingId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_details)

        tvCounselor = findViewById(R.id.tvBookingDetailCounselor)
        tvSpecialization = findViewById(R.id.tvBookingDetailSpecialization)
        tvDate = findViewById(R.id.tvBookingDetailDate)
        tvTime = findViewById(R.id.tvBookingDetailTime)
        tvType = findViewById(R.id.tvBookingDetailType)
        tvFee = findViewById(R.id.tvBookingDetailFee)
        tvNote = findViewById(R.id.tvBookingDetailNote)
        tvStatus = findViewById(R.id.tvBookingDetailStatus)
        btnCancel = findViewById(R.id.btnCancelBooking)

        bookingId = intent.getStringExtra("bookingId") ?: ""

        if (bookingId.isBlank()) {
            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadBookingDetails()

        btnCancel.setOnClickListener {
            cancelBooking()
        }
    }

    private fun loadBookingDetails() {
        db.collection("bookings")
            .document(bookingId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }

                if (document.getString("userId") != auth.currentUser?.uid) {
                    Toast.makeText(this, "Access denied", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }

                tvCounselor.text =
                    "Counselor: ${document.getString("counselorName") ?: "N/A"}"

                tvSpecialization.text =
                    "Specialization: ${document.getString("specialization") ?: "Not available"}"

                tvDate.text =
                    "Date: ${document.getString("date") ?: "N/A"}"

                tvTime.text =
                    "Time: ${document.getString("time") ?: "N/A"}"

                tvType.text =
                    "Session Type: ${document.getString("sessionType") ?: "N/A"}"

                tvFee.text =
                    "Fee: ${document.get("fee") ?: "N/A"}"

                tvNote.text =
                    "Note: ${document.getString("note") ?: "No note"}"

                val status = document.getString("status") ?: "Pending"
                tvStatus.text = "Status: $status"

                btnCancel.visibility =
                    if (status == "Pending" || status == "Confirmed") {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Unable to load booking", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cancelBooking() {
        val userId = auth.currentUser?.uid ?: return

        btnCancel.isEnabled = false

        db.collection("bookings")
            .document(bookingId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists() ||
                    document.getString("userId") != userId
                ) {
                    btnCancel.isEnabled = true
                    Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val status = document.getString("status")

                if (status != "Pending" && status != "Confirmed") {
                    btnCancel.isEnabled = true
                    Toast.makeText(this, "This booking cannot be cancelled", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                db.collection("bookings")
                    .document(bookingId)
                    .update("status", "Cancelled")
                    .addOnSuccessListener {
                        Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show()
                        loadBookingDetails()
                    }
                    .addOnFailureListener {
                        btnCancel.isEnabled = true
                        Toast.makeText(this, "Cancellation failed", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                btnCancel.isEnabled = true
                Toast.makeText(this, "Unable to cancel booking", Toast.LENGTH_SHORT).show()
            }
    }
}
