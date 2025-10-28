package com.example.vitalence

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class DashboardActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var tvGreeting: TextView
    private lateinit var tvPeso: TextView
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        sharedPreferences = getSharedPreferences("VitalencePrefs", MODE_PRIVATE)

        tvGreeting = findViewById(R.id.tvGreeting)
        tvPeso = findViewById(R.id.tvPeso)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Configurar greeting con el nombre del usuario
        val userName = sharedPreferences.getString("user_name", "Usuario") ?: "Usuario"
        tvGreeting.text = "Hola, $userName"

        // Mostrar peso del perfil
        val peso = sharedPreferences.getString("profile_peso", "70") ?: "70"
        tvPeso.text = "$peso kg"

        // Configurar botones de acción
        findViewById<MaterialButton>(R.id.btnMiSalud).setOnClickListener {
            startActivity(Intent(this, SettingsDataActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnPulso).setOnClickListener {
            startActivity(Intent(this, PulseActivity::class.java))
        }

        // Configurar Bottom Navigation
        bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_configuracion -> {
                    startActivity(Intent(this, SettingsDataActivity::class.java))
                    true
                }
                R.id.nav_perfil -> {
                    startActivity(Intent(this, UserProfileActivity::class.java))
                    true
                }
                R.id.nav_pulso -> {
                    startActivity(Intent(this, PulseActivity::class.java))
                    true
                }
                R.id.nav_logout -> {
                    showLogoutDialog()
                    false // No seleccionar el item
                }
                else -> false
            }
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                logout()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun logout() {
        // Limpiar sesión pero mantener TODOS los datos (registro y perfil)
        // La sesión ya está gestionada por el hecho de no tener Activity abierta
        // No es necesario limpiar nada, solo regresar al login
        
        // Mostrar mensaje
        val snack = Snackbar.make(findViewById(android.R.id.content),
            "Sesión cerrada 👋", Snackbar.LENGTH_SHORT)
        snack.show()

        // Regresar al Login
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onResume() {
        super.onResume()
        // Actualizar peso cuando se regresa de SettingsDataActivity
        val peso = sharedPreferences.getString("profile_peso", "70") ?: "70"
        tvPeso.text = "$peso kg"
        
        // Actualizar nombre si se cambió
        val userName = sharedPreferences.getString("user_name", "Usuario") ?: "Usuario"
        tvGreeting.text = "Hola, $userName"
    }
}

