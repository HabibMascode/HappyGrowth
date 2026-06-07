package com.example.projectuas.parenting

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectuas.adapter.ParentingAdapter
import com.example.projectuas.databinding.ActivityParentingBinding
import com.example.projectuas.model.ParentingArticle
import com.google.firebase.firestore.FirebaseFirestore

class ParentingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityParentingBinding
    private val list = mutableListOf<ParentingArticle>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityParentingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Back Button
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.rvParenting.layoutManager = LinearLayoutManager(this)

        FirebaseFirestore.getInstance()
            .collection("parenting_articles")
            .get()
            .addOnSuccessListener { result ->
                list.clear()
                for (doc in result) {
                    list.add(doc.toObject(ParentingArticle::class.java))
                }
                binding.rvParenting.adapter = ParentingAdapter(list)
                
                android.util.Log.d("ParentingActivity", "Loaded ${list.size} items")
                if (list.isEmpty()) {
                    android.widget.Toast.makeText(this, "No data found for TK-B", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("ParentingActivity", "Error getting documents: ", exception)
                android.widget.Toast.makeText(this, "Error loading data: ${exception.message}", android.widget.Toast.LENGTH_LONG).show()
            }
    }
}
