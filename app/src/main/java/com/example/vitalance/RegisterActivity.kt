package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import at.favre.lib.crypto.bcrypt.BCrypt
import java.util.Date

class RegisterActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirm: TextInputEditText
    private lateinit var btnRegister: Button
    private lateinit var tvIrALogin: TextView

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirm = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        tvIrALogin = findViewById(R.id.tvIrALogin)

        tvIrALogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnRegister.setOnClickListener {
            val email = etEmail.text?.toString()?.trim() ?: ""
            val pass = etPassword.text?.toString()?.trim() ?: ""
            val confirm = etConfirm.text?.toString()?.trim() ?: ""

            if (email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pass != confirm) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { res ->
                    val uid = res.user?.uid ?: return@addOnSuccessListener

                    val hash = BCrypt.withDefaults().hashToString(10, pass.toCharArray())

                    val usuario = hashMapOf(
                        "uid" to uid,
                        "email" to email,
                        "nombre" to email.substringBefore("@"),
                        "password" to hash,
                        "rol" to "user",
                        "fecha_registro" to Date()
                    )

                    // 🔹1. Guardar usuario en "usuarios"
                    db.collection("usuarios").document(uid)
                        .set(usuario)
                        .addOnSuccessListener {

                            // 🔹2. CREAR PERFIL EN "pacientes" PARA QUE EL DASHBOARD FUNCIONE
                            val paciente = hashMapOf(
                                "nombres" to email.substringBefore("@"),
                                "correo" to email,
                                "dispositivoId" to "1"  // Cambia si asignas otro
                            )

                            db.collection("pacientes").document(uid)
                                .set(paciente)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Cuenta creada. Inicia sesión.", Toast.LENGTH_SHORT).show()

                                    startActivity(Intent(this, LoginActivity::class.java))
                                    finish()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Error guardando paciente: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
