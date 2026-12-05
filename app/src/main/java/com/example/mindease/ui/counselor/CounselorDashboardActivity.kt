package com.example.mindease.ui.counselor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.MainActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CounselorDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_counselor_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val tvWelcomeCounselor =
            findViewById<TextView>(R.id.tvWelcomeCounselor)

        val btnViewRequests =
            findViewById<Button>(R.id.btnViewRequests)

        val btnManageAvailability =
            findViewById<Button>(R.id.btnManageAvailability)

        val btnCounselorProfile =
            findViewById<Button>(R.id.btnCounselorProfile)

        val btnCounselorLogout =
            findViewById<Button>(R.id.btnCounselorLogout)

        loadCounselorName(tvWelcomeCounselor)

        btnViewRequests.setOnClickListener {
            startActivity(
                Intent(this, BookingRequestsActivity::class.java)
            )
        }

        btnManageAvailability.setOnClickListener {
            startActivity(
                Intent(this, ManageAvailabilityActivity::class.java)
            )
        }

        btnCounselorProfile.setOnClickListener {
            startActivity(
                Intent(this, CounselorProfileActivity::class.java)
            )
        }

        btnCounselorLogout.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    private fun loadCounselorName(tvWelcomeCounselor: TextView) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            auth.signOut()
            finish()
            return
        }

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                val name = document.getString("name")

                tvWelcomeCounselor.text =
                    if (!name.isNullOrBlank()) {
                        "Welcome, $name!"
                    } else {
                        "Welcome, Counselor!"
                    }
            }
            .addOnFailureListener {
                tvWelcomeCounselor.text = "Welcome, Counselor!"
            }
    }
}
