package com.example.mindease.ui.counselor

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CounselorProfileActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var etSpecialization: EditText
    private lateinit var etQualification: EditText
    private lateinit var etExperience: EditText
    private lateinit var etFee: EditText
    private lateinit var etAbout: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_counselor_profile)

        etSpecialization = findViewById(R.id.etCounselorSpecialization)
        etQualification = findViewById(R.id.etCounselorQualification)
        etExperience = findViewById(R.id.etCounselorExperience)
        etFee = findViewById(R.id.etCounselorFee)
        etAbout = findViewById(R.id.etCounselorAbout)
        btnSave = findViewById(R.id.btnSaveCounselorProfile)

        loadProfile()

        btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun loadProfile() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("counselorProfiles")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    etSpecialization.setText(document.getString("specialization") ?: "")
                    etQualification.setText(document.getString("qualification") ?: "")
                    etExperience.setText(document.get("experience")?.toString() ?: "")
                    etFee.setText(document.get("fee")?.toString() ?: "")
                    etAbout.setText(document.getString("about") ?: "")
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Could not load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfile() {
        val uid = auth.currentUser?.uid ?: return

        val specialization = etSpecialization.text.toString().trim()
        val qualification = etQualification.text.toString().trim()
        val experienceText = etExperience.text.toString().trim()
        val feeText = etFee.text.toString().trim()
        val about = etAbout.text.toString().trim()

        if (specialization.isEmpty() || qualification.isEmpty() ||
            experienceText.isEmpty() || feeText.isEmpty() || about.isEmpty()
        ) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val experience = experienceText.toIntOrNull()
        val fee = feeText.toDoubleOrNull()

        if (experience == null || experience < 0) {
            etExperience.error = "Enter valid experience"
            return
        }

        if (fee == null || fee < 0) {
            etFee.error = "Enter valid fee"
            return
        }

        btnSave.isEnabled = false

        val profile = hashMapOf(
            "uid" to uid,
            "specialization" to specialization,
            "qualification" to qualification,
            "experience" to experience,
            "fee" to fee,
            "about" to about,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        db.collection("counselorProfiles")
            .document(uid)
            .set(profile, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                btnSave.isEnabled = true
                Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                btnSave.isEnabled = true
                Toast.makeText(this, "Profile save failed", Toast.LENGTH_SHORT).show()
            }
    }
}
