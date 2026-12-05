package com.example.mindease.ui.user

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.firestore.FirebaseFirestore

class CounselorDetailsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private var counselorId = ""
    private var counselorName = ""
    private var counselorFee = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_counselor_details)

        counselorId = intent.getStringExtra("counselorId") ?: ""
        counselorName = intent.getStringExtra("counselorName") ?: "Counselor"

        val tvName =
            findViewById<TextView>(R.id.tvDetailCounselorName)

        val tvSpecialization =
            findViewById<TextView>(R.id.tvDetailSpecialization)

        val tvExperience =
            findViewById<TextView>(R.id.tvDetailExperience)

        val tvQualification =
            findViewById<TextView>(R.id.tvDetailQualification)

        val tvFee =
            findViewById<TextView>(R.id.tvDetailFee)

        val tvAbout =
            findViewById<TextView>(R.id.tvDetailAbout)

        val btnBook =
            findViewById<Button>(R.id.btnBookAppointment)

        tvName.text = counselorName

        if (counselorId.isBlank()) {
            Toast.makeText(
                this,
                "Counselor information not found.",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        loadCounselorDetails(
            tvSpecialization,
            tvExperience,
            tvQualification,
            tvFee,
            tvAbout
        )

        btnBook.setOnClickListener {
            val intent = Intent(
                this,
                BookAppointmentActivity::class.java
            )

            intent.putExtra("counselorId", counselorId)
            intent.putExtra("counselorName", counselorName)
            intent.putExtra("counselorFee", counselorFee)

            startActivity(intent)
        }
    }

    private fun loadCounselorDetails(
        tvSpecialization: TextView,
        tvExperience: TextView,
        tvQualification: TextView,
        tvFee: TextView,
        tvAbout: TextView
    ) {

        db.collection("counselorProfiles")
            .document(counselorId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    tvSpecialization.text = "Not available"
                    tvExperience.text = "Not available"
                    tvQualification.text = "Not available"
                    tvFee.text = "Not available"
                    tvAbout.text = "Profile information not added yet."
                    return@addOnSuccessListener
                }

                val specialization =
                    document.getString("specialization") ?: "Not specified"

                val qualification =
                    document.getString("qualification") ?: "Not specified"

                val experience =
                    document.getLong("experience") ?: 0L

                counselorFee =
                    document.getDouble("fee") ?: 0.0

                val about =
                    document.getString("about") ?: "No description available."

                tvSpecialization.text = specialization

                tvExperience.text =
                    if (experience > 0) "$experience years"
                    else "Not specified"

                tvQualification.text = qualification

                tvFee.text =
                    if (counselorFee > 0) "Rs. ${counselorFee.toInt()}"
                    else "Not specified"

                tvAbout.text = about
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Unable to load profile",
                    Toast.LENGTH_LONG
                ).show()

                tvSpecialization.text = "Unable to load"
                tvExperience.text = "Unable to load"
                tvQualification.text = "Unable to load"
                tvFee.text = "Unable to load"
                tvAbout.text = "Please try again later."
            }
    }
}
