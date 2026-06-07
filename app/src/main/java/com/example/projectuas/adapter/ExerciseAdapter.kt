package com.example.projectuas.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.model.ExerciseQuestion
import java.net.URL
import kotlin.concurrent.thread

class ExerciseAdapter(
    private var items: List<ExerciseQuestion>,
    private val onOptionSelected: (Int, String) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ViewHolder>() {

    private val selectedAnswers = mutableMapOf<Int, String>()

    fun updateData(newItems: List<ExerciseQuestion>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun getSelectedAnswers(): Map<Int, String> {
        return selectedAnswers
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvQuestionCounter: TextView = view.findViewById(R.id.tvQuestionCounter)
        val ivQuestionImage: ImageView = view.findViewById(R.id.ivQuestionImage)
        val tvQuestionText: TextView = view.findViewById(R.id.tvQuestionText)
        val rgOptions: RadioGroup = view.findViewById(R.id.rgOptions)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise_question, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvQuestionCounter.text = "Pertanyaan ${position + 1} / ${items.size}"
        holder.tvQuestionText.text = item.questionText

        // Load image (simple implementation)
        if (item.imageUrl.isNotEmpty()) {
            holder.ivQuestionImage.visibility = View.VISIBLE
            thread {
                try {
                    val url = URL(item.imageUrl)
                    val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())
                    holder.itemView.post {
                        holder.ivQuestionImage.setImageBitmap(bitmap)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            holder.ivQuestionImage.visibility = View.GONE
        }

        // Setup Options
        holder.rgOptions.removeAllViews()
        holder.rgOptions.setOnCheckedChangeListener(null) // Clear listener to prevent triggering during setup
        holder.rgOptions.clearCheck()

        item.options.forEach { optionText ->
            val radioButton = RadioButton(holder.itemView.context)
            radioButton.text = optionText
            radioButton.textSize = 16f
            radioButton.setPadding(16, 16, 16, 16)
            radioButton.id = View.generateViewId() // Generate unique ID
            holder.rgOptions.addView(radioButton)

            // Restore selection
            if (selectedAnswers[position] == optionText) {
                radioButton.isChecked = true
            }
        }
        
        // Listen for changes
        holder.rgOptions.setOnCheckedChangeListener { group, checkedId ->
            val radioButton = group.findViewById<RadioButton>(checkedId)
            if (radioButton != null && radioButton.isChecked) {
                val selectedText = radioButton.text.toString()
                selectedAnswers[position] = selectedText
                onOptionSelected(position, selectedText)
            }
        }
    }

    override fun getItemCount() = items.size
}
