package com.example.applibre

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import com.example.applibre.viewmodels.PerfilViewModel

class PerfilActivity : AppCompatActivity() {

    private val viewModel: PerfilViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        // Si no llega "uid" por el Intent, es mi propio perfil
        val uid = intent.getStringExtra("uid") ?: viewModel.uidActual()
        if (uid == null) { finish(); return }
        val esMiPerfil = uid == viewModel.uidActual()

        val tvTitulo = findViewById<TextView>(R.id.tvTituloPerfil)
        val ivFoto = findViewById<ImageView>(R.id.ivFotoPerfil)
        val etNombre = findViewById<EditText>(R.id.etNombrePerfil)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcionPerfil)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarPerfil)
        val btnEnviar = findViewById<Button>(R.id.btnEnviarMensaje)
        val progress = findViewById<ProgressBar>(R.id.progressPerfil)
        val btnCambiarFoto = findViewById<Button>(R.id.btnCambiarFoto)
        var fotoElegida: Uri? = null

        val selector = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                fotoElegida = uri
                Glide.with(this).load(uri).circleCrop().into(ivFoto)   // vista previa
            }
        }
        btnCambiarFoto.setOnClickListener { selector.launch("image/*") }


        findViewById<Button>(R.id.btnVolverPerfil).setOnClickListener { finish() }

        if (esMiPerfil) {
            tvTitulo.text = "Mi perfil"
            btnCambiarFoto.visibility = View.VISIBLE
        } else {
            // Perfil de otro usuario: solo lectura
            tvTitulo.text = "Perfil"
            soloLectura(etNombre)
            soloLectura(etDescripcion)
            btnGuardar.visibility = View.GONE
            btnEnviar.visibility = View.VISIBLE   // se activará en la Fase 4

            btnEnviar.setOnClickListener {
                val intent = Intent(this, ChatActivity::class.java)
                intent.putExtra("uid", uid)
                intent.putExtra("nombre", etNombre.text.toString())
                startActivity(intent)
            }
        }

        viewModel.cargar(uid)

        var rellenado = false   // los campos se rellenan una sola vez

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    when (estado) {
                        is EstadoPerfil.Cargando -> {
                            progress.visibility = View.VISIBLE
                            btnGuardar.isEnabled = false
                        }
                        is EstadoPerfil.Datos -> {
                            progress.visibility = View.GONE
                            btnGuardar.isEnabled = true
                            if (!rellenado) {
                                etNombre.setText(estado.perfil.nombre)
                                etDescripcion.setText(estado.perfil.descripcion)
                                rellenado = true
                            }
                            if (estado.perfil.fotoUrl.isNotEmpty()) {
                                Glide.with(this@PerfilActivity).load(estado.perfil.fotoUrl)
                                    .circleCrop().placeholder(R.drawable.ic_persona).into(ivFoto)
                            }
                            estado.aviso?.let {
                                Toast.makeText(this@PerfilActivity, it, Toast.LENGTH_SHORT).show()
                                viewModel.limpiarAviso()
                            }
                        }
                        is EstadoPerfil.Error -> {
                            progress.visibility = View.GONE
                            Toast.makeText(this@PerfilActivity, estado.mensaje, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val descripcion = etDescripcion.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.guardar(nombre, descripcion, fotoElegida)
            fotoElegida = null
        }
    }

    // Deja el campo visible pero sin poder editarse
    private fun soloLectura(campo: EditText) {
        campo.keyListener = null
        campo.isFocusable = false
        campo.isCursorVisible = false
    }
}