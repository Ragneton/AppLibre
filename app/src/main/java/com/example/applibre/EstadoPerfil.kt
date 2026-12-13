package com.example.applibre

import com.example.applibre.data.Perfil
import com.example.applibre.data.Post
import com.example.applibre.data.Mensaje

sealed class EstadoPerfil {
    object Cargando : EstadoPerfil()
    // aviso: mensaje opcional para enseñar (por ejemplo "Perfil guardado")
    data class Datos(val perfil: Perfil, val aviso: String? = null) : EstadoPerfil()
    data class Error(val mensaje: String) : EstadoPerfil()
}

sealed class EstadoUsuarios {
    object Cargando : EstadoUsuarios()
    data class Exito(val usuarios: List<Perfil>) : EstadoUsuarios()
    data class Error(val mensaje: String) : EstadoUsuarios()
}

sealed class EstadoFeed {
    object Cargando : EstadoFeed()
    data class Exito(val posts: List<Post>) : EstadoFeed()
    data class Error(val mensaje: String) : EstadoFeed()
}

sealed class EstadoChat {
    object Cargando : EstadoChat()
    data class Exito(val mensajes: List<Mensaje>) : EstadoChat()
    data class Error(val mensaje: String) : EstadoChat()
}