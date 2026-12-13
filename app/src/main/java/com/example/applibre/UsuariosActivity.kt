package com.example.applibre

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.applibre.adapters.UsuarioAdapter
import com.example.applibre.viewmodels.UsuariosViewModel
import kotlinx.coroutines.launch

class UsuariosActivity : AppCompatActivity() {
    private val viewModel: UsuariosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_usuarios)

        val recycler = findViewById<RecyclerView>(R.id.recyclerUsuarios)
        val progress = findViewById<ProgressBar>(R.id.progressUsuarios)
        val tvMensaje = findViewById<TextView>(R.id.tvMensajeUsuarios)

        recycler.layoutManager = LinearLayoutManager(this)
        findViewById<Button>(R.id.btnVolverUsuarios).setOnClickListener { finish() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    progress.visibility =
                        if (estado is EstadoUsuarios.Cargando) View.VISIBLE else View.GONE

                    when (estado) {
                        is EstadoUsuarios.Cargando -> tvMensaje.visibility = View.GONE
                        is EstadoUsuarios.Error -> {
                            tvMensaje.text = estado.mensaje
                            tvMensaje.visibility = View.VISIBLE
                        }
                        is EstadoUsuarios.Exito -> {
                            if (estado.usuarios.isEmpty()) {
                                tvMensaje.text = "Todavía no hay más usuarios en la comunidad"
                                tvMensaje.visibility = View.VISIBLE
                            } else {
                                tvMensaje.visibility = View.GONE
                            }
                            recycler.adapter = UsuarioAdapter(estado.usuarios) { usuario ->
                                val intent =
                                    Intent(this@UsuariosActivity, PerfilActivity::class.java)
                                intent.putExtra("uid", usuario.uid)
                                startActivity(intent)
                            }
                        }
                    }
                }
            }
        }
    }
}