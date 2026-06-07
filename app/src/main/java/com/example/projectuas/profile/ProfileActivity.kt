package com.example.projectuas.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.projectuas.LoginActivity
import com.example.projectuas.databinding.ActivityProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        fetchUserData()
    }

    private var isEditing = false

    private fun setupUI() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSelesai.setOnClickListener {
            finish()
        }
        
        binding.btnEditSave.setOnClickListener {
            toggleEditMode()
        }

        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }
    
    private fun showChangePasswordDialog() {
        val input = android.widget.EditText(this)
        input.hint = "Password Baru"
        input.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        
        val container = android.widget.FrameLayout(this)
        val params = android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT, 
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(50, 0, 50, 0)
        input.layoutParams = params
        container.addView(input)

        AlertDialog.Builder(this)
            .setTitle("Ubah Password")
            .setMessage("Masukkan password baru Anda:")
            .setView(container)
            .setPositiveButton("Ubah") { _, _ ->
                val newPassword = input.text.toString()
                if (newPassword.length < 6) {
                    Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show()
                } else {
                    updatePassword(newPassword)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun updatePassword(password: String) {
        val user = auth.currentUser
        user?.updatePassword(password)
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Password berhasil diubah", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Gagal: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
    
    private fun toggleEditMode() {
        if (!isEditing) {
            // Enable Editing
            isEditing = true
            binding.btnEditSave.text = "SIMPAN"
            enableInputs(true)
        } else {
            // Save Changes
            saveChanges()
        }
    }

    private fun enableInputs(enable: Boolean) {
        binding.etChildName.isEnabled = enable
        binding.etStudentId.isEnabled = enable
        binding.etAcademicYear.isEnabled = enable
        binding.etMotherName.isEnabled = enable
        binding.etFatherName.isEnabled = enable
    }

    private fun saveChanges() {
        val currentUser = auth.currentUser ?: return
        
        val updates = hashMapOf<String, Any>(
            "name" to binding.etChildName.text.toString(),
            "studentId" to binding.etStudentId.text.toString(),
            "academicYear" to binding.etAcademicYear.text.toString(),
            "motherName" to binding.etMotherName.text.toString(),
            "fatherName" to binding.etFatherName.text.toString()
        )

        firestore.collection("users").document(currentUser.uid)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                isEditing = false
                binding.btnEditSave.text = "EDIT"
                enableInputs(false)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memperbarui: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fetchUserData() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Default Values (Placeholders)
            binding.tvChildDetails.text = "Umur: - | Nomor urut: -"
            binding.etStudentId.setText("-")
            binding.etAcademicYear.setText("-")
            binding.tvParentEmail.text = currentUser.email
            binding.etMotherName.setText("-")
            binding.etFatherName.setText("-")
            
            enableInputs(false) // Ensure disabled initially

            firestore.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("name") ?: "Nama Anak"
                        binding.etChildName.setText(name)
                        
                        // Fetch other fields if they exist (or keep placeholder)
                        val age = document.getString("childAge") ?: "5th"
                        val order = document.getString("childOrder") ?: "02"
                        binding.tvChildDetails.text = "Umur: $age | Nomor urut: $order"

                        val studentId = document.getString("studentId") ?: "1234 4325 4567 1234"
                        binding.etStudentId.setText(studentId)

                        val academicYear = document.getString("academicYear") ?: "2020-2021"
                        binding.etAcademicYear.setText(academicYear)

                        val motherName = document.getString("motherName") ?: "Monica Larson"
                        binding.etMotherName.setText(motherName)

                        val fatherName = document.getString("fatherName") ?: "Bernard Taylor"
                        binding.etFatherName.setText(fatherName)
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal memuat profil", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Keluar")
            .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
            .setPositiveButton("Ya") { _, _ ->
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
