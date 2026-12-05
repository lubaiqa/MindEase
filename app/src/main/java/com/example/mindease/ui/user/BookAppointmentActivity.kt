package com.example.mindease.ui.user

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BookAppointmentActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var tvCounselorName: TextView
    private lateinit var btnSelectDate: Button
    private lateinit var rgTimeSlots: RadioGroup
    private lateinit var rgSessionType: RadioGroup
    private lateinit var etBookingNote: EditText
    private lateinit var btnConfirmBooking: Button

    private var counselorId = ""
    private var counselorName = ""
    private var counselorFee = 0.0
    private var selectedDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_appointment)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        tvCounselorName = findViewById(R.id.tvBookingCounselorName)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        rgTimeSlots = findViewById(R.id.rgTimeSlots)
        rgSessionType = findViewById(R.id.rgSessionType)
        etBookingNote = findViewById(R.id.etBookingNote)
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking)

        counselorId = intent.getStringExtra("counselorId") ?: ""
        counselorName = intent.getStringExtra("counselorName") ?: "Counselor"
        counselorFee = intent.getDoubleExtra("counselorFee", 0.0)

        tvCounselorName.text = counselorName

        btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        btnConfirmBooking.setOnClickListener {
            confirmBooking()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val picker = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)

                selectedDate = SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.getDefault()
                ).format(calendar.time)

                btnSelectDate.text = selectedDate
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        picker.datePicker.minDate = System.currentTimeMillis()
        picker.show()
    }

    private fun confirmBooking() {
        val currentUser = auth.currentUser

        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        if (counselorId.isBlank()) {
            Toast.makeText(this, "Counselor information missing", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isBlank()) {
            Toast.makeText(this, "Please select appointment date", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedTimeId = rgTimeSlots.checkedRadioButtonId
        if (selectedTimeId == -1) {
            Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedTypeId = rgSessionType.checkedRadioButtonId
        if (selectedTypeId == -1) {
            Toast.makeText(this, "Please select session type", Toast.LENGTH_SHORT).show()
            return
        }

        val time = findViewById<android.widget.RadioButton>(selectedTimeId).text.toString()
        val sessionType = findViewById<android.widget.RadioButton>(selectedTypeId).text.toString()
        val note = etBookingNote.text.toString().trim()

        btnConfirmBooking.isEnabled = false

        val bookingRef = db.collection("bookings").document()

        val booking = hashMapOf(
            "bookingId" to bookingRef.id,
            "userId" to currentUser.uid,
            "counselorId" to counselorId,
            "counselorName" to counselorName,
            "date" to selectedDate,
            "time" to time,
            "sessionType" to sessionType,
            "fee" to counselorFee,
            "note" to note,
            "status" to "Pending",
            "createdAt" to FieldValue.serverTimestamp()
        )

        bookingRef.set(booking)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Appointment request submitted!",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
            .addOnFailureListener { error ->
                btnConfirmBooking.isEnabled = true
                Toast.makeText(
                    this,
                    "Booking failed: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
