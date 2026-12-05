package com.example.mindease.ui.counselor

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mindease.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class UploadCredentialsActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private lateinit var rgDocumentType: RadioGroup
    private lateinit var tvSelectedDocument: TextView
    private lateinit var btnChooseDocument: Button
    private lateinit var btnUploadCredentials: Button
    private lateinit var tvCredentialStatus: TextView

    private var selectedFileUri: Uri? = null

    companion object {
        private const val PICK_DOCUMENT_REQUEST = 1001
        private const val MAX_FILE_SIZE = 10L * 1024 * 1024
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_credentials)

        rgDocumentType = findViewById(R.id.rgDocumentType)
        tvSelectedDocument = findViewById(R.id.tvSelectedDocument)
        btnChooseDocument = findViewById(R.id.btnChooseDocument)
        btnUploadCredentials = findViewById(R.id.btnUploadCredentials)
        tvCredentialStatus = findViewById(R.id.tvCredentialStatus)

        btnChooseDocument.setOnClickListener {
            chooseDocument()
        }

        btnUploadCredentials.setOnClickListener {
            uploadDocument()
        }
    }

    private fun chooseDocument() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
        }

        startActivityForResult(intent, PICK_DOCUMENT_REQUEST)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_DOCUMENT_REQUEST &&
            resultCode == Activity.RESULT_OK
        ) {
            selectedFileUri = data?.data

            if (selectedFileUri != null) {
                tvSelectedDocument.text = "PDF document selected"
            }
        }
    }

    private fun uploadDocument() {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val fileUri = selectedFileUri

        if (fileUri == null) {
            Toast.makeText(this, "Please select a PDF document", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedType = when (rgDocumentType.checkedRadioButtonId) {
            R.id.rbDegree -> "Degree"
            R.id.rbCertificate -> "Certificate"
            R.id.rbOther -> "Other"
            else -> ""
        }

        if (selectedType.isEmpty()) {
            Toast.makeText(this, "Please select document type", Toast.LENGTH_SHORT).show()
            return
        }

        val mimeType = contentResolver.getType(fileUri)

        if (mimeType != "application/pdf") {
            Toast.makeText(this, "Only PDF files are allowed", Toast.LENGTH_SHORT).show()
            return
        }

        val fileSize = try {
            contentResolver.openFileDescriptor(fileUri, "r")?.use {
                it.statSize
            } ?: -1L
        } catch (e: Exception) {
            -1L
        }

        if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
            Toast.makeText(
                this,
                "PDF must be smaller than 10 MB",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        btnUploadCredentials.isEnabled = false
        tvCredentialStatus.text = "Uploading document..."

        val fileName = "${System.currentTimeMillis()}.pdf"
        val storageRef = storage.reference
            .child("counselorCredentials/$uid/$fileName")

        storageRef.putFile(fileUri)
            .addOnSuccessListener {
                storageRef.downloadUrl
                    .addOnSuccessListener { downloadUri ->

                        val credential = hashMapOf(
                            "uid" to uid,
                            "documentType" to selectedType,
                            "fileUrl" to downloadUri.toString(),
                            "fileName" to fileName,
                            "status" to "Pending",
                            "uploadedAt" to FieldValue.serverTimestamp()
                        )

                        db.collection("counselorCredentials")
                            .add(credential)
                            .addOnSuccessListener {
                                btnUploadCredentials.isEnabled = true
                                tvCredentialStatus.text = "Document submitted for verification"
                                selectedFileUri = null
                                tvSelectedDocument.text = "No document selected"

                                Toast.makeText(
                                    this,
                                    "Document uploaded successfully",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            .addOnFailureListener {
                                btnUploadCredentials.isEnabled = true
                                tvCredentialStatus.text = "Could not save document details"
                                Toast.makeText(this, "Upload record failed", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener {
                        btnUploadCredentials.isEnabled = true
                        tvCredentialStatus.text = "Could not get document link"
                    }
            }
            .addOnFailureListener { error ->
                btnUploadCredentials.isEnabled = true
                tvCredentialStatus.text = "Upload failed"
                Toast.makeText(
                    this,
                    error.localizedMessage ?: "Upload failed",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
