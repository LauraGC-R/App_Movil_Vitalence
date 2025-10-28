package com.example.vitalence

import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class UserProfileActivity : AppCompatActivity() {

    private lateinit var tilName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassCurrent: TextInputLayout
    private lateinit var tilPassNew: TextInputLayout
    private lateinit var btnGuardar: MaterialButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        tilName = findViewById(R.id.tilName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassCurrent = findViewById(R.id.tilPassCurrent)
        tilPassNew = findViewById(R.id.tilPassNew)
        btnGuardar = findViewById(R.id.btnGuardar)

        sharedPreferences = getSharedPreferences("VitalencePrefs", MODE_PRIVATE)

        // Cargar datos existentes
        loadExistingData()

        btnGuardar.setOnClickListener { guardar() }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validate()
            }
        }

        tilName.editText?.addTextChangedListener(watcher)
        tilEmail.editText?.addTextChangedListener(watcher)

        validate()
    }

    private fun loadExistingData() {
        tilName.editText?.setText(sharedPreferences.getString("user_name", ""))
        tilEmail.editText?.setText(sharedPreferences.getString("user_email", ""))
    }

    private fun validate() {
        val name = tilName.editText?.text?.toString()?.trim().orEmpty()
        val email = tilEmail.editText?.text?.toString()?.trim().orEmpty()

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

        // Para contraseña, solo validar si se está cambiando
        val passCurrent = tilPassCurrent.editText?.text?.toString()
        val passNew = tilPassNew.editText?.text?.toString()

        val changingPassword = !passCurrent.isNullOrEmpty() || !passNew.isNullOrEmpty()
        val passValid = if (changingPassword) {
            val hasLen = passNew?.length ?: 0 >= 8
            val hasUp = passNew?.any { it.isUpperCase() } ?: false
            val hasLow = passNew?.any { it.isLowerCase() } ?: false
            val hasNum = passNew?.any { it.isDigit() } ?: false
            val hasSym = passNew?.any { "!@#\$%^&*()-_=+[]{};:'\",.<>?/\\|`~".contains(it) } ?: false
            hasLen && hasUp && hasLow && hasNum && hasSym
        } else true

        if (changingPassword) {
            tilPassNew.error = if (passValid) null else "Contraseña debe cumplir requisitos"
            tilPassNew.helperText = when {
                passNew.isNullOrEmpty() -> "Deja en blanco para no cambiar"
                passValid -> "Contraseña segura ✅"
                else -> "Usa 8+ caracteres, mayúscula, número y símbolo"
            }
        }

        btnGuardar.isEnabled = okName && okEmail && passValid
        btnGuardar.alpha = if (btnGuardar.isEnabled) 1f else 0.5f
    }

    private fun guardar() {
        val name = tilName.editText?.text?.toString()?.trim()
        val email = tilEmail.editText?.text?.toString()?.trim()
        val passNew = tilPassNew.editText?.text?.toString()

        // Guardar datos
        with(sharedPreferences.edit()) {
            putString("user_name", name)
            putString("user_email", email)
            if (!passNew.isNullOrEmpty()) {
                putString("user_password", passNew)
            }
            apply()
        }

        val snack = Snackbar.make(findViewById(android.R.id.content),
            "Perfil actualizado correctamente ✅", Snackbar.LENGTH_LONG)
        snack.view.findViewById<android.widget.TextView>(
            com.google.android.material.R.id.snackbar_text
        )?.textSize = 18f
        snack.show()

        btnGuardar.postDelayed({
            finish()
        }, 1500)
    }
}

