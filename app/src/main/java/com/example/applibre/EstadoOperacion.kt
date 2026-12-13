package com.example.applibre

// Estados de las pantallas de Login y Registro
sealed class EstadoOperacion {
    object Reposo : EstadoOperacion()
    object Cargando : EstadoOperacion()
    data class Exito(val aviso: String? = null) : EstadoOperacion()
    data class Error(val mensaje: String) : EstadoOperacion()
}