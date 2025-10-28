package com.example.vitalence

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.*

class SettingsDataActivity : AppCompatActivity() {

    private lateinit var tilFecha: TextInputLayout
    private lateinit var etFecha: TextInputEditText
    private lateinit var actSexo: MaterialAutoCompleteTextView
    private lateinit var tilAltura: TextInputLayout
    private lateinit var tilPeso: TextInputLayout
    private lateinit var etEnfermedad: TextInputEditText
    private lateinit var btnGuardar: MaterialButton
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_data)

        tilFecha = findViewById(R.id.tilFecha)
        etFecha = findViewById(R.id.etFecha)
        actSexo = findViewById(R.id.actSexo)
        tilAltura = findViewById(R.id.tilAltura)
        tilPeso = findViewById(R.id.tilPeso)
        etEnfermedad = findViewById(R.id.etEnfermedad)
        btnGuardar = findViewById(R.id.btnGuardar)

        sharedPreferences = getSharedPreferences("VitalencePrefs", MODE_PRIVATE)

        // Configurar Spinner de sexo
        actSexo.setAdapter(ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            resources.getStringArray(R.array.sexo_options_complete)
        ))

        // Cargar datos existentes
        loadExistingData()

        // Configurar DatePicker para fecha de nacimiento
        etFecha.setOnClickListener { showDatePicker() }

        // Configurar botón guardar
        btnGuardar.setOnClickListener { guardar() }

        // Validación en tiempo real
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validate()
            }
        }
        tilAltura.editText?.addTextChangedListener(watcher)
        tilPeso.editText?.addTextChangedListener(watcher)
        etEnfermedad.addTextChangedListener(watcher)

        actSexo.addTextChangedListener(watcher)

        validate()
    }

    private fun loadExistingData() {
        etFecha.setText(sharedPreferences.getString("profile_fecha", ""))
        actSexo.setText(sharedPreferences.getString("profile_sexo", ""))
        tilAltura.editText?.setText(sharedPreferences.getString("profile_altura", ""))
        tilPeso.editText?.setText(sharedPreferences.getString("profile_peso", ""))
        etEnfermedad.setText(sharedPreferences.getString("profile_enfermedad", ""))
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Selecciona tu fecha de nacimiento")
            .setSelection(MaterialDatePicker.thisMonthInUtcMilliseconds())
            .build()

        picker.addOnPositiveButtonClickListener { utcMillis ->
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            etFecha.setText(sdf.format(Date(utcMillis)))
            validate()
        }
        picker.show(supportFragmentManager, "fecha_nac")
    }

    private fun validate() {
        val fechaOk = !etFecha.text.isNullOrBlank()
        val sexoOk = !actSexo.text.isNullOrBlank()
        val alturaOk = tilAltura.editText?.text?.toString()?.trim()?.toIntOrNull()?.let { it in 80..250 } == true
        val pesoOk = tilPeso.editText?.text?.toString()?.trim()?.toFloatOrNull()?.let { it in 20f..500f } == true
        val enfermedadOk = !etEnfermedad.text.isNullOrBlank()

        tilFecha.error = if (fechaOk) null else "Elige una fecha"
        findViewById<TextInputLayout>(R.id.tilSexo).error = if (sexoOk) null else "Selecciona el sexo"
        tilAltura.error = if (alturaOk) null else "Altura inválida (80-250 cm)"
        tilPeso.error = if (pesoOk) null else "Peso inválido (20-500 kg)"
        findViewById<TextInputLayout>(R.id.tilEnfermedad).error = if (enfermedadOk) null else "Ingresa una enfermedad"

        btnGuardar.isEnabled = fechaOk && sexoOk && alturaOk && pesoOk && enfermedadOk
        btnGuardar.alpha = if (btnGuardar.isEnabled) 1f else 0.5f
    }

    private fun guardar() {
        val fecha = etFecha.text.toString()
        val sexo = actSexo.text.toString()
        val altura = tilAltura.editText?.text.toString()
        val peso = tilPeso.editText?.text.toString()
        val enfermedad = etEnfermedad.text.toString()

        // Guardar datos del perfil
        with(sharedPreferences.edit()) {
            putString("profile_fecha", fecha)
            putString("profile_sexo", sexo)
            putString("profile_altura", altura)
            putString("profile_peso", peso)
            putString("profile_enfermedad", enfermedad)
            apply()
        }

        // Mostrar mensaje
        val snack = Snackbar.make(findViewById(android.R.id.content),
            "Datos actualizados correctamente ✅", Snackbar.LENGTH_LONG)
        snack.view.findViewById<android.widget.TextView>(
            com.google.android.material.R.id.snackbar_text
        )?.textSize = 18f
        snack.show()

        // Regresar al dashboard
        btnGuardar.postDelayed({
            finish()
        }, 1500)
    }
}

