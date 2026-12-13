package com.example.applibre.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.applibre.EstadoUsuarios
import com.example.applibre.data.ComunidadRepository
import com.example.applibre.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UsuariosViewModel : ViewModel() {

    private val repositorio = ComunidadRepository()

    private val _estado = MutableStateFlow<EstadoUsuarios>(EstadoUsuarios.Cargando)
    val estado: StateFlow<EstadoUsuarios> = _estado

    init { cargar() }

    fun cargar() {
        _estado.value = EstadoUsuarios.Cargando
        viewModelScope.launch {
            try {
                _estado.value = EstadoUsuarios.Exito(repositorio.obtenerUsuarios())
            } catch (e: Exception) {
                _estado.value = EstadoUsuarios.Error(mensajeDeError(e))
            }
        }
    }
}