package com.example.applibre.data

import java.util.Date

data class Post(
    val id: String = "",
    val autorUid: String = "",
    val autorNombre: String = "",
    val texto: String = "",
    val imagenUrl: String = "",
    val fecha: Date? = null,
    val pokemonId: Int = 0,
    val pokemonNombre: String = ""
)