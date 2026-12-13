package com.example.applibre

// Estados de las pantallas de Login y Registro
sealed class EstadoAuth {
    object Reposo : EstadoAuth()
    object Cargando : EstadoAuth()
    data class Exito(val aviso: String? = null) : EstadoAuth()
    data class Error(val mensaje: String) : EstadoAuth()
}