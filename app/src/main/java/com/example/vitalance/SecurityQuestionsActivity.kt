package com.example.vitalence

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SecurityQuestionsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Usa tu layout de preguntas de seguridad
        setContentView(R.layout.activity_security_questions)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val etEmailQ  = findViewById<TextInputEditText>(R.id.etEmailQ)
        val etColor   = findViewById<TextInputEditText>(R.id.etColor)
        val etMascota = findViewById<TextInputEditText>(R.id.etMascota)
        val etCancion = findViewById<TextInputEditText>(R.id.etCancion)
        val etMama    = findViewById<TextInputEditText>(R.id.etMama)
        val btnGuardar = findViewById<MaterialButton>(R.id.btnGuardar)

        val user = auth.currentUser
        val uid  = user?.uid

        // Mostramos el correo y lo bloqueamos
        if (user != null) {
            etEmailQ.setText(user.email)
            etEmailQ.isEnabled = false
        }

        btnGuardar.setOnClickListener {
            if (uid == null) {
                Toast.makeText(this, "No se encontró el usuario", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val color   = etColor.text?.toString()?.trim().orEmpty()
            val mascota = etMascota.text?.toString()?.trim().orEmpty()
            val cancion = etCancion.text?.toString()?.trim().orEmpty()
            val mama    = etMama.text?.toString()?.trim().orEmpty()

            if (color.isEmpty() || mascota.isEmpty() || cancion.isEmpty() || mama.isEmpty()) {
                Toast.makeText(this, "Completa todas las preguntas", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = hashMapOf(
                "colorFavorito"    to color,
                "nombreMascota"    to mascota,
                "cancionFavorita"  to cancion,
                "nombreMama"       to mama,
                "fechaActualizacion" to Timestamp.now()
            )

            db.collection("usuarios")
                .document(uid)
                .collection("preguntasSeguridad")
                .document("respuestas")
                .set(data)
                .addOnSuccessListener {
                    Toast.makeText(this, "Preguntas guardadas correctamente", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
