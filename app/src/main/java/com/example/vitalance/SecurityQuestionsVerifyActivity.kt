package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SecurityQuestionsVerifyActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private var uid: String? = null
    private var email: String? = null

    // respuestas guardadas en Firestore
    private var colorGuardado = ""
    private var mascotaGuardada = ""
    private var cancionGuardada = ""
    private var mamaGuardada = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_security_questions_verify)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        uid = intent.getStringExtra("uid")
        email = intent.getStringExtra("email")

        val etColor   = findViewById<TextInputEditText>(R.id.etColorVerify)
        val etMascota = findViewById<TextInputEditText>(R.id.etMascotaVerify)
        val etCancion = findViewById<TextInputEditText>(R.id.etCancionVerify)
        val etMama    = findViewById<TextInputEditText>(R.id.etMamaVerify)
        val btnCambiar = findViewById<MaterialButton>(R.id.btnCambiarPassword)

        if (uid.isNullOrEmpty() || email.isNullOrEmpty()) {
            Toast.makeText(this, "Faltan datos del usuario", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Traer respuestas guardadas de Firestore
        db.collection("usuarios")
            .document(uid!!)
            .collection("preguntasSeguridad")
            .document("respuestas")
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    Toast.makeText(
                        this,
                        "No tienes preguntas de seguridad guardadas",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                    return@addOnSuccessListener
                }

                colorGuardado   = doc.getString("colorFavorito")   ?: ""
                mascotaGuardada = doc.getString("nombreMascota")   ?: ""
                cancionGuardada = doc.getString("cancionFavorita") ?: ""
                mamaGuardada    = doc.getString("nombreMama")      ?: ""
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al leer datos: ${it.message}", Toast.LENGTH_SHORT).show()
                finish()
            }

        btnCambiar.setOnClickListener {
            val color   = etColor.text?.toString()?.trim().orEmpty()
            val mascota = etMascota.text?.toString()?.trim().orEmpty()
            val cancion = etCancion.text?.toString()?.trim().orEmpty()
            val mama    = etMama.text?.toString()?.trim().orEmpty()

            if (color.isEmpty() || mascota.isEmpty() || cancion.isEmpty() || mama.isEmpty()) {
                Toast.makeText(this, "Responde todas las preguntas", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ok =
                color.equals(colorGuardado, ignoreCase = true) &&
                        mascota.equals(mascotaGuardada, ignoreCase = true) &&
                        cancion.equals(cancionGuardada, ignoreCase = true) &&
                        mama.equals(mamaGuardada, ignoreCase = true)

            if (!ok) {
                Toast.makeText(this, "Alguna respuesta no coincide", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // ✅ Aquí SÍ se manda el correo oficial de Firebase para cambiar la contraseña
            // (desde app cliente no se puede cambiar directamente sin ese paso).
            auth.sendPasswordResetEmail(email!!)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Te enviamos un correo para cambiar tu contraseña",
                        Toast.LENGTH_LONG
                    ).show()

                    // Regresar al Login
                    val i = Intent(this, LoginActivity::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(
                        this,
                        "Error al enviar correo: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}
