package com.example.applibre

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class CrearPostActivity : AppCompatActivity() {

    private val viewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_post)

        val etTexto = findViewById<EditText>(R.id.etTextoPost)
        val btnPublicar = findViewById<Button>(R.id.btnPublicar)
        val progress = findViewById<ProgressBar>(R.id.progressCrearPost)

        findViewById<Button>(R.id.btnCancelarPost).setOnClickListener { finish() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.publicacion.collect { estado ->
                    when (estado) {
                        is EstadoOperacion.Reposo -> {}
                        is EstadoOperacion.Cargando -> {
                            progress.visibility = View.VISIBLE
                            btnPublicar.isEnabled = false
                        }
                        is EstadoOperacion.Exito -> {
                            viewModel.reiniciarPublicacion()
                            finish()   // vuelve al feed, que ya se actualiza solo
                        }
                        is EstadoOperacion.Error -> {
                            progress.visibility = View.GONE
                            btnPublicar.isEnabled = true
                            Toast.makeText(this@CrearPostActivity, estado.mensaje, Toast.LENGTH_LONG).show()
                            viewModel.reiniciarPublicacion()
                        }
                    }
                }
            }
        }

        btnPublicar.setOnClickListener {
            val texto = etTexto.text.toString().trim()
            if (texto.isEmpty()) {
                Toast.makeText(this, "Escribe algo para publicar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.publicar(texto)
        }
    }
}