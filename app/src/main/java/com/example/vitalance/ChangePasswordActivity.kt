package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etNuevaPass = findViewById<TextInputEditText>(R.id.etNuevaPass)
        val etConfirmarPass = findViewById<TextInputEditText>(R.id.etConfirmarPass)
        val btnActualizar = findViewById<MaterialButton>(R.id.btnActualizarPass)

        btnActualizar.setOnClickListener {
            val nuevaPass = etNuevaPass.text.toString().trim()
            val confirmarPass = etConfirmarPass.text.toString().trim()

            if (nuevaPass.isEmpty() || confirmarPass.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (nuevaPass != confirmarPass) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (nuevaPass.length < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = auth.currentUser
            if (user == null) {
                Toast.makeText(this, "Error: Usuario no válido.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Cambiar contraseña en Firebase Auth
            user.updatePassword(nuevaPass)
                .addOnSuccessListener {
                    Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}