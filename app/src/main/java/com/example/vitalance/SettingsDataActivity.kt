package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SettingsDataActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings_data)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // VISTAS DEL XML (ids del settings_data.xml que me mostraste)
        val tvNombrePerfil = findViewById<TextView>(R.id.tvNombrePerfil)
        val tvCorreoPerfil = findViewById<TextView>(R.id.tvCorreoPerfil)
        val tvVerificado = findViewById<TextView>(R.id.tvVerificado)
        val tvCorreoDetalle = findViewById<TextView>(R.id.tvCorreoDetalle)
        val btnRecuperar = findViewById<MaterialButton>(R.id.btnRecuperar)
        val btnCerrarSesion = findViewById<MaterialButton>(R.id.btnCerrarSesion)

        val user = auth.currentUser
        if (user == null) {
            // por si llega aquí sin sesión
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Correo y verificación desde FirebaseAuth
        val email = user.email ?: "sin correo"
        tvCorreoPerfil.text = email
        tvCorreoDetalle.text = email
        tvVerificado.text = if (user.isEmailVerified) "Verificado" else "No verificado"

        // Nombre desde colección "usuarios" (documento con uid)
        db.collection("usuarios")
            .document(user.uid)
            .get()
            .addOnSuccessListener { doc ->
                val nombre = doc.getString("nombre") ?: "Usuario"
                tvNombrePerfil.text = nombre
            }

        // BOTÓN: ir a preguntas de seguridad / recuperar contraseña
        btnRecuperar.setOnClickListener {
            // aquí llevas al usuario a la pantalla donde ve / edita sus preguntas
            val i = Intent(this, SecurityQuestionsActivity::class.java)
            startActivity(i)
        }

        // BOTÓN: Cerrar sesión
        btnCerrarSesion.setOnClickListener {
            auth.signOut()
            val i = Intent(this, LoginActivity::class.java)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
            finish()
        }
    }
}