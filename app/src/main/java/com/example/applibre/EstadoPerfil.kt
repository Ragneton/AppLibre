package com.example.applibre

import com.example.applibre.data.Perfil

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