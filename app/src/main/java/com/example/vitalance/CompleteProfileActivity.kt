package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class CompleteProfileActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_complete_profile)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // views
        val etEdad = findViewById<TextInputEditText>(R.id.etEdad)
        val actGenero = findViewById<MaterialAutoCompleteTextView>(R.id.actGenero)
        val etPeso = findViewById<TextInputEditText>(R.id.etPeso)
        val etAltura = findViewById<TextInputEditText>(R.id.etAltura)
        val etDiagnostico = findViewById<TextInputEditText>(R.id.etDiagnostico)
        val btnGuardar = findViewById<MaterialButton>(R.id.btnGuardar)

        // opciones del combo
        val generos = arrayOf("Femenino", "Masculino", "Otro")
        actGenero.setSimpleItems(generos)

        // uid que viene del intent o del usuario logueado
        val uidFromIntent = intent.getStringExtra("uid")
        val uid = uidFromIntent ?: auth.currentUser?.uid

        btnGuardar.setOnClickListener {
            if (uid == null) {
                Toast.makeText(this, "No se encontró el usuario.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val edad = etEdad.text?.toString()?.trim().orEmpty()
            val genero = actGenero.text?.toString()?.trim().orEmpty()
            val peso = etPeso.text?.toString()?.trim().orEmpty()
            val altura = etAltura.text?.toString()?.trim().orEmpty()
            val diagnostico = etDiagnostico.text?.toString()?.trim().orEmpty()

            if (edad.isEmpty() || genero.isEmpty()) {
                Toast.makeText(this, "Completa al menos edad y género", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // este es el doc que quieres en "pacientes"
            val pacienteData = hashMapOf(
                "edad" to edad,
                // en tu base lo tenías como "sexo"
                "sexo" to genero,
                // en tu base lo tenías como "estatura"
                "estatura" to altura,
                "peso" to peso,
                "diagnostico" to diagnostico,
                "usuario_id" to uid,
                "fecha_registro" to FieldValue.serverTimestamp()
            )

            // 1. guardar/actualizar paciente
            db.collection("pacientes")
                .document(uid)              // mismo id que el usuario
                .set(pacienteData)
                .addOnSuccessListener {
                    // 2. crear (o al menos dejar uno) en signos_vitales para el dashboard
                    val signosIniciales = hashMapOf(
                        "paciente_id" to uid,
                        "frecuencia_cardiaca" to 72,   // puedes cambiarlo luego
                        "oxigenacion" to 98,
                        "temperatura" to 36.6,
                        "fecha_registro" to FieldValue.serverTimestamp()
                    )

                    db.collection("signos_vitales")
                        .add(signosIniciales)
                        .addOnCompleteListener {
                            // ya con todo guardado lo mandamos al dashboard
                            Toast.makeText(
                                this,
                                "Perfil guardado correctamente",
                                Toast.LENGTH_SHORT
                            ).show()
                            val i = Intent(this, DashboardActivity::class.java)
                            i.putExtra("uid", uid)
                            startActivity(i)
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
