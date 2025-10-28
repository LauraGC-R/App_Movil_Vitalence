package com.example.vitalence

import android.content.Intent
import android.content.SharedPreferences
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

class RegisterActivity : AppCompatActivity() {

    private lateinit var tilName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPass: TextInputLayout
    private lateinit var tilPassConfirm: TextInputLayout
    private lateinit var btnRegister: MaterialButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        tilName = findViewById(R.id.tilName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPass = findViewById(R.id.tilPass)
        tilPassConfirm = findViewById(R.id.tilPassConfirm)
        btnRegister = findViewById(R.id.btnRegister)

        sharedPreferences = getSharedPreferences("VitalencePrefs", MODE_PRIVATE)

        findViewById<View>(R.id.tvHaveAccount).setOnClickListener {
            finish()
        }

        btnRegister.setOnClickListener { doRegister() }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validate()
            }
        }
        tilName.editText?.addTextChangedListener(watcher)
        tilEmail.editText?.addTextChangedListener(watcher)
        tilPass.editText?.addTextChangedListener(watcher)
        tilPassConfirm.editText?.addTextChangedListener(watcher)

        validate()
    }

    private fun validate() {
        val name = tilName.editText?.text?.toString()?.trim().orEmpty()
        val email = tilEmail.editText?.text?.toString()?.trim().orEmpty()
        val pass = tilPass.editText?.text?.toString().orEmpty()
        val passConfirm = tilPassConfirm.editText?.text?.toString().orEmpty()

        val okName = name.isNotEmpty()
        tilName.error = if (okName) null else "El nombre es obligatorio"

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

        val hasLen = pass.length >= 8
        val hasUp = pass.any { it.isUpperCase() }
        val hasLow = pass.any { it.isLowerCase() }
        val hasNum = pass.any { it.isDigit() }
        val hasSym = pass.any { "!@#\$%^&*()-_=+[]{};:'\",.<>?/\\|`~".contains(it) }
        val okPass = hasLen && hasUp && hasLow && hasNum && hasSym

        tilPass.error = null
        tilPass.helperText = when {
            pass.isEmpty() -> "Usa 8+ caracteres, mayúscula, número y símbolo"
            !hasLen -> "Añade más caracteres (mín. 8)"
            !hasUp -> "Agrega una MAYÚSCULA"
            !hasLow -> "Agrega una minúscula"
            !hasNum -> "Agrega un número"
            !hasSym -> "Agrega un símbolo (ej. @ # ! ?)"
            else -> "Contraseña segura ✅"
        }
        val passHelperColor = ContextCompat.getColor(this,
            if (okPass) R.color.vitalence_red else R.color.text_secondary)
        tilPass.setHelperTextColor(ColorStateList.valueOf(passHelperColor))

        val okPassMatch = pass == passConfirm && pass.isNotEmpty()
        tilPassConfirm.error = if (passConfirm.isEmpty() || okPassMatch) null else "Las contraseñas no coinciden"
        tilPassConfirm.helperText = when {
            passConfirm.isEmpty() -> "Confirma tu contraseña"
            okPassMatch -> "Las contraseñas coinciden ✅"
            else -> "Las contraseñas deben ser iguales"
        }
        val confirmHelperColor = ContextCompat.getColor(this,
            if (okPassMatch) R.color.vitalence_red else R.color.text_secondary)
        tilPassConfirm.setHelperTextColor(ColorStateList.valueOf(confirmHelperColor))

        btnRegister.isEnabled = okName && okEmail && okPass && okPassMatch
        btnRegister.alpha = if (btnRegister.isEnabled) 1f else 0.5f
    }

    private fun doRegister() {
        val name = tilName.editText?.text?.toString()?.trim()
        val email = tilEmail.editText?.text?.toString()?.trim()
        val pass = tilPass.editText?.text?.toString()

        // Guardar datos del usuario (localmente en SharedPreferences)
        with(sharedPreferences.edit()) {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_password", pass) // En producción debería ser encriptado
            putBoolean("profile_completed", false) // Por defecto no ha completado el perfil
            apply()
        }

        val snack = Snackbar.make(findViewById(android.R.id.content),
            "Registro exitoso 🎉\nAhora inicia sesión", Snackbar.LENGTH_LONG)
        snack.view.findViewById<android.widget.TextView>(
            com.google.android.material.R.id.snackbar_text
        )?.textSize = 18f
        snack.show()

        // Regresar al login después de un momento
        btnRegister.postDelayed({
            finish()
        }, 2000)
    }
}
