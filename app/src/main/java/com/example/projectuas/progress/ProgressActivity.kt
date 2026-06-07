package com.example.projectuas.progress

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projectuas.R
import com.google.firebase.auth.FirebaseAuth
import com.example.projectuas.databinding.ActivityProgressBinding
import com.google.firebase.firestore.FirebaseFirestore

class ProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgressBinding
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        fetchProgress()
    }

    private fun fetchProgress() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Populate User Name
        firestore.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val name = doc.getString("name") ?: "Kawan"
                    binding.tvUserName.text = "$name !!"
                }
            }

        // Populate Score
        firestore.collection("user_progress").document(currentUser.uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val score = document.getLong("totalScore")?.toInt() ?: 0
                    updateUI(score)
                } else {
                    updateUI(0)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load progress", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateUI(score: Int) {
        binding.tvScore.text = "$score%"
        
        // Calculate Grade
        val grade = when {
            score >= 90 -> "A"
            score >= 80 -> "B"
            score >= 70 -> "C"
            score >= 60 -> "D"
            else -> "E"
        }
        
        binding.tvGradeLabel.text = "GRADE $grade"
        binding.tvRowScore.text = "$score - $grade"
    }
}
