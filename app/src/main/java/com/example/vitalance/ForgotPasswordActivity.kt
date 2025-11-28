package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        db = FirebaseFirestore.getInstance()

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val btnContinuar = findViewById<MaterialButton>(R.id.btnPrimary)

        btnContinuar.setOnClickListener {
            val email = etEmail.text?.toString()?.trim() ?: ""

            if (email.isEmpty()) {
                Toast.makeText(this, "Ingresa tu correo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            buscarUsuarioEnFirestore(email)
        }
    }

    private fun buscarUsuarioEnFirestore(email: String) {
        // Busca en la colección "usuarios" un documento cuyo campo "email" sea igual al correo escrito
        db.collection("usuarios")
            .whereEqualTo("email", email)
            .limit(1)
            .get()
            .addOnSuccessListener { query ->
                if (!query.isEmpty) {
                    val doc = query.documents[0]
                    val uid = doc.id

                    // Ir directo a la pantalla para cambiar contraseña
                    val i = Intent(this, ChangePasswordActivity::class.java)
                    i.putExtra("uid", uid)
                    i.putExtra("email", email)
                    startActivity(i)
                    // no hacemos finish() por si quieres que pueda regresar
                } else {
                    Toast.makeText(this, "No se encontró ese correo", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al buscar usuario", Toast.LENGTH_LONG).show()
            }
    }
}
