package com.example.vitalence

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val tvNombre = findViewById<TextView>(R.id.tvNombrePerfil)
        val tvCorreo = findViewById<TextView>(R.id.tvCorreoPerfil)
        val tvEdad = findViewById<TextView>(R.id.tvEdadPerfil)
        val tvGenero = findViewById<TextView>(R.id.tvGeneroPerfil)
        val tvPeso = findViewById<TextView>(R.id.tvPesoPerfil)
        val tvAltura = findViewById<TextView>(R.id.tvAlturaPerfil)
        val tvDiagnostico = findViewById<TextView>(R.id.tvDiagnosticoPerfil)

        val uid = auth.currentUser?.uid ?: return

        // datos básicos del usuario
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                val correo = doc.getString("email") ?: auth.currentUser?.email ?: ""
                tvCorreo.text = correo
            }

        // datos clínicos
        db.collection("pacientes").document(uid).get()
            .addOnSuccessListener { doc ->
                tvNombre.text = doc.getString("nombre") ?: "Usuario"
                tvEdad.text = "Edad: ${doc.getString("edad") ?: "--"}"
                tvGenero.text = "Género: ${doc.getString("genero") ?: "--"}"
                tvPeso.text = "Peso: ${doc.getString("peso") ?: "--"}"
                tvAltura.text = "Altura: ${doc.getString("altura") ?: "--"}"
                tvDiagnostico.text = "Diagnóstico: ${doc.getString("diagnostico") ?: "--"}"
            }
    }
}
