package com.example.mindease.ui.user

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.firestore.FirebaseFirestore

class CounselorListActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var counselorContainer: LinearLayout
    private lateinit var tvMessage: TextView
    private lateinit var etSearch: EditText

    private data class Counselor(
        val uid: String,
        val name: String,
        val email: String
    )

    private val counselors = mutableListOf<Counselor>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_counselor_list)

        counselorContainer = findViewById(R.id.counselorContainer)
        tvMessage = findViewById(R.id.tvCounselorMessage)
        etSearch = findViewById(R.id.etSearchCounselor)

        loadCounselors()

        etSearch.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                showCounselors(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCounselors() {
        tvMessage.visibility = View.VISIBLE
        tvMessage.text = "Loading counselors..."

        db.collection("users")
            .whereEqualTo("role", "counselor")
            .whereEqualTo("verificationStatus", "approved")
            .get()
            .addOnSuccessListener { documents ->

                counselors.clear()

                for (document in documents) {
                    counselors.add(
                        Counselor(
                            uid = document.id,
                            name = document.getString("name") ?: "Counselor",
                            email = document.getString("email") ?: ""
                        )
                    )
                }

                showCounselors(etSearch.text.toString())
            }
            .addOnFailureListener { error ->

                tvMessage.visibility = View.VISIBLE
                tvMessage.text = "Unable to load counselors."

                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Something went wrong",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun showCounselors(search: String) {
        counselorContainer.removeAllViews()

        val filtered = counselors.filter {
            it.name.contains(search.trim(), ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            tvMessage.visibility = View.VISIBLE

            tvMessage.text = if (search.isBlank()) {
                "No approved counselors available yet."
            } else {
                "No counselor found."
            }

            return
        }

        tvMessage.visibility = View.GONE

        for (counselor in filtered) {
            counselorContainer.addView(createCounselorCard(counselor))
        }
    }

    private fun createCounselorCard(counselor: Counselor): LinearLayout {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 18)
            setBackgroundResource(R.drawable.input_background)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
        }

        val name = TextView(this).apply {
            text = counselor.name
            textSize = 19f
            setTextColor(android.graphics.Color.rgb(38, 61, 52))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val email = TextView(this).apply {
            text = counselor.email
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(119, 115, 107))
            setPadding(0, 8, 0, 12)
        }

        val button = TextView(this).apply {
            text = "View Profile"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.WHITE)
            setPadding(16, 12, 16, 12)
            setBackgroundColor(android.graphics.Color.rgb(49, 91, 76))

            setOnClickListener {
                val intent = Intent(
                    this@CounselorListActivity,
                    CounselorDetailsActivity::class.java
                )

                intent.putExtra("counselorId", counselor.uid)
                intent.putExtra("counselorName", counselor.name)
                intent.putExtra("counselorEmail", counselor.email)

                startActivity(intent)
            }
        }

        card.addView(name)
        card.addView(email)
        card.addView(button)

        return card
    }
}
