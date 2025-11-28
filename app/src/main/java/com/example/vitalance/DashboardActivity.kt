package com.example.vitalence

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvSaludo: TextView
    private lateinit var tvBpm: TextView
    private lateinit var tvTempValor: TextView
    private lateinit var tvOxigenoValor: TextView
    private lateinit var bottomNavigation: BottomNavigationView

    // para saber qué dispositivo leer de Firestore
    private var dispositivoId: String? = null

    // handler para actualizar cada 5 segundos
    private val handler = Handler(Looper.getMainLooper())
    private val intervaloMs = 5000L

    private val tareaActualizar = object : Runnable {
        override fun run() {
            dispositivoId?.let { id ->
                cargarUltimaLectura(id)
            }
            // vuelve a ejecutar en 5 segundos
            handler.postDelayed(this, intervaloMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        tvSaludo = findViewById(R.id.tvSaludo)
        tvBpm = findViewById(R.id.tvBpm)
        tvTempValor = findViewById(R.id.tvTempValor)
        tvOxigenoValor = findViewById(R.id.tvOxigenoValor)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupBottomNav()
        cargarPacienteYEmpezarLoop()
    }

    override fun onDestroy() {
        super.onDestroy()
        // detenemos el loop cuando se cierra el dashboard
        handler.removeCallbacks(tareaActualizar)
    }

    private fun setupBottomNav() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                // AJUSTA ESTOS IDs a los de tu bottom_nav_menu.xml
                R.id.menu_settings -> {
                    startActivity(Intent(this, SettingsDataActivity::class.java))
                    true
                }
                R.id.menu_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Lee el documento del paciente (por UID):
     *   pacientes/{uid}
     * y obtiene:
     *   - nombres  -> para el saludo
     *   - dispositivoId -> para leer sus lecturas
     */
    private fun cargarPacienteYEmpezarLoop() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }

        val uid = user.uid

        db.collection("pacientes")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    Log.e("DASHBOARD", "No existe pacientes/$uid")
                    tvSaludo.text = "Hola, Usuario"
                    Toast.makeText(this, "No se encontró el perfil del paciente", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val nombre = doc.getString("nombres") ?: "Usuario"
                tvSaludo.text = "Hola, $nombre"

                val id = doc.getString("dispositivoId")
                if (id.isNullOrBlank()) {
                    Toast.makeText(this, "Este usuario no tiene dispositivo asignado", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                dispositivoId = id

                // hacemos una lectura inmediata
                cargarUltimaLectura(id)
                // y arrancamos el loop cada 5 segundos
                handler.postDelayed(tareaActualizar, intervaloMs)
            }
            .addOnFailureListener { e ->
                Log.e("DASHBOARD", "Error leyendo paciente", e)
                Toast.makeText(this, "Error al leer datos del paciente", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * Lee la última lectura de:
     *   dispositivos/{dispositivoId}/historial
     * ordenado por timestamp desc, limit 1
     */
    private fun cargarUltimaLectura(idDispositivo: String) {
        db.collection("dispositivos")
            .document(idDispositivo)
            .collection("historial")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    // sin lecturas aún, no pasa nada
                    return@addOnSuccessListener
                }

                val doc = snapshot.documents[0]

                val bpm = doc.getLong("bpm")?.toInt() ?: 0
                val spo2 = doc.getLong("spo2")?.toInt() ?: 0

                val tempAny = doc.get("temperatura")
                val temp = when (tempAny) {
                    is Double -> tempAny
                    is Long -> tempAny.toDouble()
                    else -> 0.0
                }

                Log.d("DASHBOARD", "Lectura -> bpm=$bpm spo2=$spo2 temp=$temp")

                tvBpm.text = "$bpm bpm"
                tvTempValor.text = "%.1f °C".format(temp)
                tvOxigenoValor.text = "$spo2 %"
            }
            .addOnFailureListener { e ->
                Log.e("DASHBOARD", "Error al cargar lectura", e)
            }
    }
}
