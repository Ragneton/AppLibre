package com.example.applibre

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.applibre.adapters.PostAdapter
import com.example.applibre.data.Post
import com.example.applibre.viewmodels.FeedViewModel
import kotlinx.coroutines.launch

class FeedActivity : AppCompatActivity() {

    private val viewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)

        val recycler = findViewById<RecyclerView>(R.id.recyclerFeed)
        val progress = findViewById<ProgressBar>(R.id.progressFeed)
        val tvMensaje = findViewById<TextView>(R.id.tvMensajeFeed)

        recycler.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnNuevaPublicacion).setOnClickListener {
            startActivity(Intent(this, CrearPostActivity::class.java))
        }
        findViewById<Button>(R.id.btnVolverFeed).setOnClickListener { finish() }

        // repeatOnLifecycle(STARTED): el bloque se ejecuta cuando la pantalla se ve
        // y se CANCELA cuando deja de verse. Al cancelarse, el Flow del repositorio
        // llama a awaitClose y la escucha de Firestore se APAGA. Al volver, se ACTIVA otra vez.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    progress.visibility =
                        if (estado is EstadoFeed.Cargando) View.VISIBLE else View.GONE

                    when (estado) {
                        is EstadoFeed.Cargando -> tvMensaje.visibility = View.GONE
                        is EstadoFeed.Error -> {
                            tvMensaje.text = estado.mensaje
                            tvMensaje.visibility = View.VISIBLE
                        }
                        is EstadoFeed.Exito -> {
                            if (estado.posts.isEmpty()) {
                                tvMensaje.text = "Aún no hay publicaciones. ¡Sé el primero!"
                                tvMensaje.visibility = View.VISIBLE
                            } else {
                                tvMensaje.visibility = View.GONE
                            }
                            recycler.adapter = PostAdapter(
                                estado.posts,
                                viewModel.uidActual(),
                                { post -> confirmarBorrado(post) },
                                { idPokemon ->
                                    val intent = Intent(
                                        this@FeedActivity,
                                        PokemonDetalleActivity::class.java
                                    )
                                    intent.putExtra("idPokemon", idPokemon)
                                    startActivity(intent)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Errores al borrar
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.mensaje.collect { mensaje ->
                    if (mensaje != null) {
                        Toast.makeText(this@FeedActivity, mensaje, Toast.LENGTH_LONG).show()
                        viewModel.mensajeMostrado()
                    }
                }
            }
        }
    }

    private fun confirmarBorrado(post: Post) {
        AlertDialog.Builder(this)
            .setMessage("¿Borrar esta publicación?")
            .setPositiveButton("Borrar") { _, _ -> viewModel.borrar(post.id) }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}