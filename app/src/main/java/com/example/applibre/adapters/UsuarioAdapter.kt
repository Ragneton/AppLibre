package com.example.applibre.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.applibre.R
import com.example.applibre.data.Perfil

class UsuarioAdapter(
    private val usuarios: List<Perfil>,
    private val alPulsar: (Perfil) -> Unit
) : RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder>() {

    class UsuarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val foto: ImageView = view.findViewById(R.id.ivFotoUsuario)
        val nombre: TextView = view.findViewById(R.id.tvNombreUsuario)
        val descripcion: TextView = view.findViewById(R.id.tvDescripcionUsuario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.fila_usuario, parent, false)
        return UsuarioViewHolder(vista)
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = usuarios[position]
        holder.nombre.text = usuario.nombre
        holder.descripcion.text = usuario.descripcion

        // Las filas se reciclan: hay que decidir la imagen en los dos casos
        if (usuario.fotoUrl.isNotEmpty()) {
            Glide.with(holder.itemView).load(usuario.fotoUrl)
                .circleCrop().placeholder(R.drawable.ic_persona).into(holder.foto)
        } else {
            holder.foto.setImageResource(R.drawable.ic_persona)
        }

        holder.itemView.setOnClickListener { alPulsar(usuario) }
    }

    override fun getItemCount(): Int = usuarios.size
}