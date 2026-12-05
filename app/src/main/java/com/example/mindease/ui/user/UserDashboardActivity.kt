package com.example.mindease.ui.user

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.MainActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val tvWelcomeUser = findViewById<TextView>(R.id.tvWelcomeUser)
        val btnFindCounselors = findViewById<Button>(R.id.btnFindCounselors)
        val btnMyBookings = findViewById<Button>(R.id.btnMyBookings)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        loadUserName(tvWelcomeUser)

        btnFindCounselors.setOnClickListener {
            startActivity(
                Intent(this, CounselorListActivity::class.java)
            )
        }

        btnMyBookings.setOnClickListener {
            startActivity(
                Intent(this, MyBookingsActivity::class.java)
            )
        }

        btnLogout.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    private fun loadUserName(tvWelcomeUser: TextView) {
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

                tvWelcomeUser.text = if (!name.isNullOrBlank()) {
                    "Welcome, $name!"
                } else {
                    "Welcome to MindEase!"
                }
            }
            .addOnFailureListener {
                tvWelcomeUser.text = "Welcome to MindEase!"
            }
    }
}
