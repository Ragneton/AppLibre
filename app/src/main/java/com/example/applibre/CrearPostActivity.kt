package com.example.applibre

import android.content.Intent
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
import android.net.Uri
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import com.bumptech.glide.Glide
import com.example.applibre.viewmodels.FeedViewModel

class CrearPostActivity : AppCompatActivity() {

    private val viewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_post)

        val etTexto = findViewById<EditText>(R.id.etTextoPost)
        val btnPublicar = findViewById<Button>(R.id.btnPublicar)
        val progress = findViewById<ProgressBar>(R.id.progressCrearPost)
        val btnImagen = findViewById<Button>(R.id.btnElegirImagen)
        val ivPrevia = findViewById<ImageView>(R.id.ivPrevia)
        val btnCancelarPost = findViewById<Button>(R.id.btnCancelarPost)
        var imagenElegida: Uri? = null
        val btnPokemon = findViewById<Button>(R.id.btnAdjuntarPokemon)
        val tvPokemon = findViewById<TextView>(R.id.tvPokemonElegido)
        var pokemonId = 0
        var pokemonNombre = ""


        // Selector de galería: devuelve la dirección (Uri) de la imagen elegida, o null si se cancela
        val selector = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                imagenElegida = uri
                ivPrevia.visibility = View.VISIBLE
                Glide.with(this).load(uri).into(ivPrevia)   // vista previa
            }
        }
        btnImagen.setOnClickListener { selector.launch("image/*") }

        // Abrimos la Pokédex en modo selección y esperamos su resultado
        val selectorPokemon = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { resultado ->
            if (resultado.resultCode == RESULT_OK) {
                pokemonId = resultado.data?.getIntExtra("idPokemon", 0) ?: 0
                pokemonNombre = resultado.data?.getStringExtra("nombrePokemon") ?: ""
                tvPokemon.text = "Pokémon adjunto: $pokemonNombre"
                tvPokemon.visibility = View.VISIBLE
            }
        }

        btnPokemon.setOnClickListener {
            val intent = Intent(this, PokedexActivity::class.java)
            intent.putExtra("modoSeleccion", true)
            selectorPokemon.launch(intent)
        }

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

        btnPokemon.setOnClickListener {
            val intent = Intent(this, PokedexActivity::class.java)
            intent.putExtra("modoSeleccion", true)
            selectorPokemon.launch(intent)
        }

        btnPublicar.setOnClickListener {
            val texto = etTexto.text.toString().trim()
            if (texto.isEmpty()) {
                Toast.makeText(this, "Escribe algo para publicar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.publicar(texto, imagenElegida, pokemonId, pokemonNombre)
        }

        btnCancelarPost.setOnClickListener {
            finish()
        }

    }
}