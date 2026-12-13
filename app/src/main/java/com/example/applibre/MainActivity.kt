package com.example.applibre

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.applibre.viewmodels.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si no hay usuario (la sesión caducó), volvemos a Login
        if (!viewModel.haySesion()) {
            irALogin()
            return
        }

        setContentView(R.layout.activity_main)

        // El saludo lo calcula el ViewModel; aquí solo se pinta
        val tvSaludo = findViewById<TextView>(R.id.tvSaludo)
        viewModel.cargarSaludo()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.saludo.collect { tvSaludo.text = it }
            }
        }

        findViewById<Button>(R.id.botonCerrarSesion).setOnClickListener {
            viewModel.cerrarSesion()
            irALogin()
        }

        val editNombre = findViewById<EditText>(R.id.textoEditableNombre)
        val editHabilidad = findViewById<EditText>(R.id.textoEditableHabilidad)
        val listaTipos = findViewById<Spinner>(R.id.listaTipos)
        val btnPokedex = findViewById<Button>(R.id.botonPokedex)
        val btnHistorial = findViewById<Button>(R.id.botonHistorial)
        val btnExplorar = findViewById<Button>(R.id.botonExplorarPokedex)
        val btnPerfil = findViewById<Button>(R.id.botonMiPerfil)
        val btnUsuarios = findViewById<Button>(R.id.botonUsuarios)
        val btnFeed = findViewById<Button>(R.id.botonFeed)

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

        btnPerfil.setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        btnUsuarios.setOnClickListener {
            startActivity(Intent(this, UsuariosActivity::class.java))
        }

        btnFeed.setOnClickListener {
            startActivity(Intent(this, FeedActivity::class.java))
        }
    }

    // Abre Login y borra el historial de pantallas
    private fun irALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}