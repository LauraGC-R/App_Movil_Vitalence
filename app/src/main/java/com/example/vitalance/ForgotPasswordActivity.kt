package com.example.vitalence

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var tilEmail: TextInputLayout
    private lateinit var btnReset: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        tilEmail = findViewById(R.id.tilEmail)
        btnReset = findViewById(R.id.btnReset)

        findViewById<View>(R.id.tvBackToLogin).setOnClickListener {
            finish()
        }

        btnReset.setOnClickListener { doReset() }

        tilEmail.editText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validate()
            }
        })

        validate()
    }

    private fun validate() {
        val email = tilEmail.editText?.text?.toString()?.trim().orEmpty()

        val okEmail = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        tilEmail.error = if (email.isEmpty() || okEmail) null else "Correo inválido"
        tilEmail.helperText = when {
            email.isEmpty() -> null
            okEmail -> "Correo válido ✅"
            else -> "Ejemplo: usuario@dominio.com"
        }
        val helperColor = ContextCompat.getColor(this,
            if (okEmail) R.color.vitalence_red else R.color.text_secondary)
        tilEmail.setHelperTextColor(ColorStateList.valueOf(helperColor))

        btnReset.isEnabled = okEmail
        btnReset.alpha = if (btnReset.isEnabled) 1f else 0.5f
    }

    private fun doReset() {
        val snack = Snackbar.make(findViewById(android.R.id.content),
            "Se ha enviado un enlace de recuperación a tu correo 📧", Snackbar.LENGTH_LONG)
        snack.view.findViewById<android.widget.TextView>(
            com.google.android.material.R.id.snackbar_text
        )?.textSize = 18f
        snack.show()

        // Simular envío y regresar al login después de un momento
        btnReset.postDelayed({
            finish()
        }, 2000)
    }
}
