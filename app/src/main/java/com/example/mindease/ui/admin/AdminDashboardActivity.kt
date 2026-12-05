package com.example.mindease.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.MainActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        auth = FirebaseAuth.getInstance()

        val btnPendingCounselors =
            findViewById<Button>(R.id.btnPendingCounselors)

        val btnApprovedCounselors =
            findViewById<Button>(R.id.btnApprovedCounselors)

        val btnManageUsers =
            findViewById<Button>(R.id.btnManageUsers)

        val btnAdminLogout =
            findViewById<Button>(R.id.btnAdminLogout)

        btnPendingCounselors.setOnClickListener {
            startActivity(
                Intent(this, PendingCounselorsActivity::class.java)
            )
        }

        btnApprovedCounselors.setOnClickListener {
            startActivity(
                Intent(this, ApprovedCounselorsActivity::class.java)
            )
        }

        btnManageUsers.setOnClickListener {
            startActivity(
                Intent(this, ManageUsersActivity::class.java)
            )
        }

        btnAdminLogout.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }
}
