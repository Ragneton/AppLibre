package com.example.applibre

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.applibre.adapters.MensajeAdapter
import com.example.applibre.viewmodels.ChatViewModel
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private val viewModel: ChatViewModel by viewModels()

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        // Del perfil nos llegan el uid y el nombre de la otra persona
        val otroUid = intent.getStringExtra("uid")
        if (otroUid == null) { finish(); return }
        val otroNombre = intent.getStringExtra("nombre") ?: "Chat"

        findViewById<TextView>(R.id.tvTituloChat).text = otroNombre
        val recycler = findViewById<RecyclerView>(R.id.recyclerChat)
        val progress = findViewById<ProgressBar>(R.id.progressChat)
        val tvMensaje = findViewById<TextView>(R.id.tvMensajeChat)
        val etMensaje = findViewById<EditText>(R.id.etMensajeChat)
        val btnEnviar = findViewById<Button>(R.id.btnEnviarChat)
        val btnVolver = findViewById<Button>(R.id.btnVolverChat)

        recycler.layoutManager = LinearLayoutManager(this)

        // Escucha en tiempo real: se activa al ver la pantalla y se apaga al dejar de verla
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.mensajes(otroUid).collect { estado ->
                    progress.visibility =
                        if (estado is EstadoChat.Cargando) View.VISIBLE else View.GONE

                    when (estado) {
                        is EstadoChat.Cargando -> tvMensaje.visibility = View.GONE
                        is EstadoChat.Error -> {
                            tvMensaje.text = estado.mensaje
                            tvMensaje.visibility = View.VISIBLE
                        }
                        is EstadoChat.Exito -> {
                            if (estado.mensajes.isEmpty()) {
                                tvMensaje.text = "Aún no hay mensajes. ¡Escribe el primero!"
                                tvMensaje.visibility = View.VISIBLE
                            } else {
                                tvMensaje.visibility = View.GONE
                            }
                            recycler.adapter =
                                MensajeAdapter(estado.mensajes, viewModel.uidActual())
                            // Al llegar un mensaje, la lista baja hasta el último
                            if (estado.mensajes.isNotEmpty()) {
                                recycler.scrollToPosition(estado.mensajes.size - 1)
                            }
                        }
                    }
                }
            }
        }

        // Errores al enviar
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.mensaje.collect { mensaje ->
                    if (mensaje != null) {
                        Toast.makeText(this@ChatActivity, mensaje, Toast.LENGTH_LONG).show()
                        viewModel.mensajeMostrado()
                    }
                }
            }
        }

        btnEnviar.setOnClickListener {
            val texto = etMensaje.text.toString().trim()
            if (texto.isEmpty()) {
                Toast.makeText(this, "Escribe un mensaje", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.enviar(otroUid, texto)
            etMensaje.text.clear()   // vaciamos el campo
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}