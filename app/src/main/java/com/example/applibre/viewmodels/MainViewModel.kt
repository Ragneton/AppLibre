package com.example.applibre.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.applibre.data.AppDatabase
import com.example.applibre.data.ComunidadRepository
import com.example.applibre.data.PokemonEntity
import com.example.applibre.data.PokemonRepository
import com.example.applibre.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = PokemonRepository(
        AppDatabase.obtener(application).pokemonDao(),
        RetrofitClient.api
    )
    private val comunidad = ComunidadRepository()

    private val _saludo = MutableStateFlow("Hola")
    val saludo: StateFlow<String> = _saludo

    fun haySesion(): Boolean = comunidad.haySesion()

    fun cargarSaludo() {
        viewModelScope.launch {
            _saludo.value = "¡Hola, ${comunidad.obtenerNombreActual()}!"
        }
    }

    fun cerrarSesion() = comunidad.cerrarSesion()

    fun guardar(nombre: String, tipo: String, habilidad: String) {
        viewModelScope.launch {
            repositorio.guardarEnHistorial(
                PokemonEntity(nombre = nombre, tipo = tipo, habilidad = habilidad)
            )
        }
    }
}