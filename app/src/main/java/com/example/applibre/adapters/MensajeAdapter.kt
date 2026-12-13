package com.example.applibre.adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.applibre.R
import com.example.applibre.data.Mensaje

class MensajeAdapter(
    private val mensajes: List<Mensaje>,
    private val miUid: String?
) : RecyclerView.Adapter<MensajeAdapter.MensajeViewHolder>() {

    class MensajeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val texto: TextView = view.findViewById(R.id.tvMensaje)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MensajeViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.fila_mensaje, parent, false)
        return MensajeViewHolder(vista)
    }

    override fun onBindViewHolder(holder: MensajeViewHolder, position: Int) {
        val mensaje = mensajes[position]
        val esMio = mensaje.autorUid == miUid   // comparamos el autor con el usuario actual

        holder.texto.text = mensaje.texto

        // Mío: a la derecha, índigo y letra blanca. Del otro: a la izquierda, blanco y letra negra.
        val params = holder.texto.layoutParams as FrameLayout.LayoutParams
        params.gravity = if (esMio) Gravity.END else Gravity.START
        holder.texto.layoutParams = params

        holder.texto.setTextColor(if (esMio) Color.WHITE else Color.BLACK)
        val color = ContextCompat.getColor(
            holder.itemView.context,
            if (esMio) R.color.pokedex_indigo else R.color.white
        )
        holder.texto.backgroundTintList = ColorStateList.valueOf(color)
    }

    override fun getItemCount(): Int = mensajes.size
}