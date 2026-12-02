package com.example.applibre

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import com.google.firebase.auth.FirebaseAuth                 // NUEVO
import com.google.firebase.firestore.FirebaseFirestore       // NUEVO

class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // NUEVO: si no hay usuario (la sesión caducó), volvemos a Login
        val usuario = FirebaseAuth.getInstance().currentUser
        if (usuario == null) {
            irALogin()
            return
        }

        setContentView(R.layout.activity_main)

        // NUEVO: leer el perfil del usuario en Firestore y mostrar el saludo
        val tvSaludo = findViewById<TextView>(R.id.tvSaludo)
        tvSaludo.text = "Hola"
        FirebaseFirestore.getInstance().collection("usuarios").document(usuario.uid).get()
            .addOnSuccessListener { doc ->
                // La lectura va DENTRO de la respuesta, porque llega más tarde
                val nombre = doc.getString("nombre") ?: usuario.email ?: ""
                tvSaludo.text = "¡Hola, $nombre!"
            }
            .addOnFailureListener {
                tvSaludo.text = "¡Hola, ${usuario.email ?: ""}!"
            }

        // NUEVO: cerrar sesión
        findViewById<Button>(R.id.botonCerrarSesion).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            irALogin()
        }

        val editNombre = findViewById<EditText>(R.id.textoEditableNombre)
        val editHabilidad = findViewById<EditText>(R.id.textoEditableHabilidad)
        val listaTipos = findViewById<Spinner>(R.id.listaTipos)
        val btnPokedex = findViewById<Button>(R.id.botonPokedex)
        val btnHistorial = findViewById<Button>(R.id.botonHistorial)
        val btnExplorar = findViewById<Button>(R.id.botonExplorarPokedex)

        val prefs = getSharedPreferences("Nombres", MODE_PRIVATE)
        editNombre.setText(prefs.getString("Nombre_guardado", ""))

        btnPokedex.setOnClickListener {
            val nombre = editNombre.text.toString().trim()
            val habilidad = editHabilidad.text.toString().trim()
            val tipo = listaTipos.selectedItem.toString()

            if (nombre.isEmpty()) {
                Toast.makeText(this, "Escribe el nombre del pokemon para seguir", Toast.LENGTH_SHORT).show()
            } else if (habilidad.isEmpty()) {
                Toast.makeText(this, "Escribe la habilidad del pokemon", Toast.LENGTH_SHORT).show()
            } else {
                prefs.edit().putString("Nombre_guardado", nombre).apply()

                viewModel.guardar(nombre, tipo, habilidad)

                val intent = Intent(this, SecondActivity::class.java)
                intent.putExtra("Nombre", nombre)
                intent.putExtra("Tipo", tipo)
                intent.putExtra("Habilidad", habilidad)
                startActivity(intent)
            }
        }

        btnHistorial.setOnClickListener {
            startActivity(Intent(this, HistorialActivity::class.java))
        }

        btnExplorar.setOnClickListener {
            startActivity(Intent(this, PokedexActivity::class.java))
        }
    }

    // NUEVO: abre Login y borra el historial de pantallas
    private fun irALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}