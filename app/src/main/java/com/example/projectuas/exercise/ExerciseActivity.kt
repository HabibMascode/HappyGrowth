package com.example.projectuas.exercise

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.adapter.ExerciseAdapter
import com.example.projectuas.model.ExerciseQuestion
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ExerciseActivity : AppCompatActivity() {

    private lateinit var rvExercise: RecyclerView
    private lateinit var adapter: ExerciseAdapter
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise)

        // Setup Header Back Button
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        rvExercise = findViewById(R.id.rvExercise)
        rvExercise.layoutManager = LinearLayoutManager(this)
        
        adapter = ExerciseAdapter(emptyList()) { position, selectedAnswer ->
            // Callback doesn't need to do much since map is in adapter, 
            // but we could use it for realtime validation if wanted.
        }
        rvExercise.adapter = adapter

        findViewById<android.widget.Button>(R.id.btnSubmit).setOnClickListener {
            submitAnswers()
        }

        fetchQuestions()
    }

    private fun submitAnswers() {
        val selectedAnswers = adapter.getSelectedAnswers()
        if (selectedAnswers.size < adapter.itemCount) {
            Toast.makeText(this, "Harap jawab semua pertanyaan", Toast.LENGTH_SHORT).show()
            return
        }

        // Calculate Score
        // We need the original questions list. Since adapter has copy, we can rely on that or keep a local copy.
        // But adapter properties are private. Let's keep a local list.
        if (questionsList.isEmpty()) return

        var correctCount = 0
        for ((index, question) in questionsList.withIndex()) {
            val userAnswer = selectedAnswers[index]
            // Simple check: user answer text vs correct answer text.
            // CAUTION: Firestore data might have "C. A" format.
            if (userAnswer == question.correctAnswer) {
                correctCount++
            }
        }

        val totalScore = (correctCount.toDouble() / questionsList.size * 100).toInt()
        saveProgress(totalScore)
    }

    private fun saveProgress(score: Int) {
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (currentUser == null) return

        val progressData = hashMapOf(
            "userId" to currentUser.uid,
            "totalScore" to score,
            "lastUpdated" to com.google.firebase.Timestamp.now()
        )

        // Using UID as document ID for easier retrieval
        firestore.collection("user_progress").document(currentUser.uid)
            .set(progressData)
            .addOnSuccessListener {
                Toast.makeText(this, "Nilai berhasil disimpan!", Toast.LENGTH_SHORT).show()
                // Navigate to Progress Page
                val intent = android.content.Intent(this, com.example.projectuas.progress.ProgressActivity::class.java)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal menyimpan nilai: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private var questionsList: List<ExerciseQuestion> = emptyList()

    private fun fetchQuestions() {
        firestore.collection("exercise_questions")
            .orderBy("order", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { documents ->
                val questions = mutableListOf<ExerciseQuestion>()
                for (document in documents) {
                    try {
                        val question = document.toObject(ExerciseQuestion::class.java)
                        val questionWithId = question.copy(id = document.id)
                        questions.add(questionWithId)
                    } catch (e: Exception) {
                        Log.e("ExerciseActivity", "Error parsing document", e)
                    }
                }
                questionsList = questions
                adapter.updateData(questions)
            }
            .addOnFailureListener { exception ->
                Log.w("ExerciseActivity", "Error getting documents: ", exception)
                Toast.makeText(this, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            }
    }
}
