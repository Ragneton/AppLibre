package com.example.applibre.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.applibre.R
import com.example.applibre.data.Post
import java.text.SimpleDateFormat
import java.util.Locale

class PostAdapter(
    private val posts: List<Post>,
    private val miUid: String?,
    private val alBorrar: (Post) -> Unit,
    private val alPulsarPokemon: (Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val autor: TextView = view.findViewById(R.id.tvAutorPost)
        val fecha: TextView = view.findViewById(R.id.tvFechaPost)
        val texto: TextView = view.findViewById(R.id.tvTextoPost)
        val imagen: ImageView = view.findViewById(R.id.ivImagenPost)
        val borrar: TextView = view.findViewById(R.id.tvBorrarPost)
        val filaPokemon: LinearLayout = view.findViewById(R.id.llPokemonPost)
        val imagenPokemon: ImageView = view.findViewById(R.id.ivPokemonPost)
        val textoPokemon: TextView = view.findViewById(R.id.tvPokemonPost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.fila_post, parent, false)
        return PostViewHolder(vista)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.autor.text = post.autorNombre
        holder.fecha.text = post.fecha?.let { formatoFecha.format(it) } ?: ""
        holder.texto.text = post.texto

        // Las filas se reciclan: hay que decidir la imagen en los dos casos
        if (post.imagenUrl.isNotEmpty()) {
            holder.imagen.visibility = View.VISIBLE
            Glide.with(holder.itemView).load(post.imagenUrl).into(holder.imagen)
        } else {
            holder.imagen.visibility = View.GONE
        }

        // Pokémon adjunto (si lo hay). Como las filas se reciclan, hay que ocultarlo también si no hay.
        if (post.pokemonId > 0) {
            holder.filaPokemon.visibility = View.VISIBLE
            holder.textoPokemon.text = "Pokémon adjunto: ${post.pokemonNombre}"
            Glide.with(holder.itemView)
                .load("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${post.pokemonId}.png")
                .into(holder.imagenPokemon)
            holder.filaPokemon.setOnClickListener { alPulsarPokemon(post.pokemonId) }
        } else {
            holder.filaPokemon.visibility = View.GONE
        }

        // El botón de borrar solo se ve en mis publicaciones.
        // OJO: esto es solo estética; la seguridad real la dan las reglas de Firestore.
        if (post.autorUid == miUid) {
            holder.borrar.visibility = View.VISIBLE
            holder.borrar.setOnClickListener { alBorrar(post) }
        } else {
            holder.borrar.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = posts.size
}