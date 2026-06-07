package com.example.projectuas.anak

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projectuas.R
import com.example.projectuas.adapter.MateriAnakAdapter
import com.example.projectuas.databinding.ActivityDetailMateriAnakBinding
import com.example.projectuas.model.MateriAnakItem

class MateriAnakActivity : AppCompatActivity() {

    private lateinit var adapter: MateriAnakAdapter
    private lateinit var tvDays: List<TextView>
    private lateinit var materiMap: Map<String, List<MateriAnakItem>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_materi_anak)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Initialize Day TextViews
        tvDays = listOf(
            findViewById(R.id.tvDay1),
            findViewById(R.id.tvDay2),
            findViewById(R.id.tvDay3),
            findViewById(R.id.tvDay4),
            findViewById(R.id.tvDay5),
            findViewById(R.id.tvDay6)
        )

        // Define base items
        val itemHuruf = MateriAnakItem(
            title = "Mengenal Huruf A–Z",
            description = "Belajar mengenal huruf alfabet",
            imageResId = R.drawable.ic_huruf,
            content = """
                🔤 MENGENAL HURUF A–Z

                Anak akan belajar mengenal huruf alfabet dari A sampai Z dengan cara menyenangkan.

                Tujuan:
                • Mengenal bentuk huruf
                • Melatih membaca awal
                • Menambah kosakata

                Contoh:
                A untuk Ayam 🐔
                B untuk Bola ⚽
                C untuk Cicak 🦎

                Aktivitas:
                ✔ Mengucapkan huruf
                ✔ Menunjuk huruf
                ✔ Menebalkan huruf
            """.trimIndent()
        )

        val itemAngka = MateriAnakItem(
            title = "Belajar Angka 1–10",
            description = "Pengenalan angka dasar",
            imageResId = R.drawable.ic_angka,
            content = """
                🔢 BELAJAR ANGKA 1–10

                Materi mengenal angka dan menghitung sederhana.

                Tujuan:
                • Mengenal angka
                • Menghitung benda
                • Logika dasar

                Contoh:
                1 🍎
                2 🧸🧸
                3 🚗🚗🚗
            """.trimIndent()
        )

        val itemMewarnai = MateriAnakItem(
            title = "Mewarnai Gambar",
            description = "Melatih motorik halus",
            imageResId = R.drawable.ic_mewarnai,
            content = """
                🎨 MEWARNAI GAMBAR

                Mewarnai membantu kreativitas dan motorik anak.

                Manfaat:
                • Koordinasi tangan
                • Kreativitas
                • Mengenal warna
            """.trimIndent()
        )

        // Organize items by day
        materiMap = mapOf(
            "SEN" to listOf(itemHuruf, itemAngka),
            "SEL" to listOf(itemMewarnai),
            "RAB" to listOf(itemHuruf, itemMewarnai),
            "KAM" to listOf(itemAngka),
            "JUM" to listOf(itemAngka, itemMewarnai),
            "SAB" to listOf(itemHuruf)
        )

        val recyclerView = findViewById<RecyclerView>(R.id.rvSchedule)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initial setup for Monday (SEN)
        adapter = MateriAnakAdapter(materiMap["SEN"] ?: emptyList()) { materi ->
            openDetail(materi)
        }
        recyclerView.adapter = adapter

        // Set listeners for days
        tvDays.forEachIndexed { index, textView ->
            textView.setOnClickListener {
                updateSelectedDay(index)
                val dayKey = textView.text.toString()
                updateList(dayKey)
            }
        }
    }

    private fun updateSelectedDay(selectedIndex: Int) {
        tvDays.forEachIndexed { index, textView ->
            if (index == selectedIndex) {
                // Active style
                textView.setBackgroundResource(R.drawable.bg_pill_white)
                textView.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F0F0F0"))
            } else {
                // Inactive style
                textView.background = null
            }
        }
    }

    private fun updateList(dayKey: String) {
        val newList = materiMap[dayKey] ?: emptyList()
        adapter.updateData(newList)
    }

    private fun openDetail(materi: MateriAnakItem) {
        val intent = Intent(this, DetailMateriAnakActivity::class.java)
        intent.putExtra("title", materi.title)
        intent.putExtra("content", materi.content)
        intent.putExtra("image", materi.imageResId)
        startActivity(intent)
    }
}
