package com.example.mindease.ui.counselor

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ManageAvailabilityActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var dayCheckboxes: List<CheckBox>
    private lateinit var slotCheckboxes: List<CheckBox>
    private lateinit var btnSave: Button

    private val dayNames = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday",
        "Friday", "Saturday", "Sunday"
    )

    private val slotNames = listOf(
        "09:00 AM - 10:00 AM",
        "11:00 AM - 12:00 PM",
        "02:00 PM - 03:00 PM",
        "04:00 PM - 05:00 PM"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_availability)

        dayCheckboxes = listOf(
            findViewById(R.id.cbMonday),
            findViewById(R.id.cbTuesday),
            findViewById(R.id.cbWednesday),
            findViewById(R.id.cbThursday),
            findViewById(R.id.cbFriday),
            findViewById(R.id.cbSaturday),
            findViewById(R.id.cbSunday)
        )

        slotCheckboxes = listOf(
            findViewById(R.id.cbSlot1),
            findViewById(R.id.cbSlot2),
            findViewById(R.id.cbSlot3),
            findViewById(R.id.cbSlot4)
        )

        btnSave = findViewById(R.id.btnSaveAvailability)

        loadAvailability()

        btnSave.setOnClickListener {
            saveAvailability()
        }
    }

    private fun loadAvailability() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("counselorAvailability")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val savedDays =
                        document.get("days") as? List<*> ?: emptyList<Any>()

                    val savedSlots =
                        document.get("slots") as? List<*> ?: emptyList<Any>()

                    dayCheckboxes.forEachIndexed { index, checkbox ->
                        checkbox.isChecked =
                            savedDays.contains(dayNames[index])
                    }

                    slotCheckboxes.forEachIndexed { index, checkbox ->
                        checkbox.isChecked =
                            savedSlots.contains(slotNames[index])
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Could not load availability", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveAvailability() {
        val uid = auth.currentUser?.uid ?: return

        val selectedDays = dayCheckboxes
            .filter { it.isChecked }
            .map { dayNames[dayCheckboxes.indexOf(it)] }

        val selectedSlots = slotCheckboxes
            .filter { it.isChecked }
            .map { slotNames[slotCheckboxes.indexOf(it)] }

        if (selectedDays.isEmpty()) {
            Toast.makeText(this, "Select at least one day", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedSlots.isEmpty()) {
            Toast.makeText(this, "Select at least one time slot", Toast.LENGTH_SHORT).show()
            return
        }

        btnSave.isEnabled = false

        val availability = hashMapOf(
            "uid" to uid,
            "days" to selectedDays,
            "slots" to selectedSlots,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        db.collection("counselorAvailability")
            .document(uid)
            .set(availability)
            .addOnSuccessListener {
                btnSave.isEnabled = true
                Toast.makeText(this, "Availability saved!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                btnSave.isEnabled = true
                Toast.makeText(this, "Failed to save availability", Toast.LENGTH_SHORT).show()
            }
    }
}
