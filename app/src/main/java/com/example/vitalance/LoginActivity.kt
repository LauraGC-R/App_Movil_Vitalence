package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val tvIrARegistro = findViewById<TextView>(R.id.tvIrARegistro)
        val tvOlvideContrasena = findViewById<TextView>(R.id.tvOlvideContrasena)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid
                    if (uid == null) {
                        Toast.makeText(this, "No se pudo obtener el usuario", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }

                    // Revisar si ya tiene perfil en "pacientes/{uid}"
                    db.collection("pacientes")
                        .document(uid)
                        .get()
                        .addOnSuccessListener { doc ->
                            if (doc.exists()) {
                                // YA tiene perfil → ir al dashboard
                                val i = Intent(this, DashboardActivity::class.java)
                                val nombre = doc.getString("nombres") ?: "Usuario"
                                i.putExtra("nombre_usuario", nombre)
                                startActivity(i)
                                finish()
                            } else {
                                // NO tiene perfil → completar perfil
                                val i = Intent(this, CompleteProfileActivity::class.java)
                                i.putExtra("uid", uid)
                                i.putExtra("email", email)
                                startActivity(i)
                                finish()
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.e("LOGIN", "Error leyendo perfil", e)
                            Toast.makeText(this, "Error leyendo perfil", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener { e ->
                    Log.e("LOGIN", "Error al iniciar sesión", e)
                    // MOSTRAR el mensaje real de Firebase:
                    val msg = e.localizedMessage ?: "Error al iniciar sesión"
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
        }

        tvIrARegistro.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvOlvideContrasena.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }
}
