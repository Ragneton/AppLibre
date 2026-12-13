package com.example.applibre.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.applibre.EstadoOperacion
import com.example.applibre.data.ComunidadRepository
import com.example.applibre.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repositorio = ComunidadRepository()

    private val _estado = MutableStateFlow<EstadoOperacion>(EstadoOperacion.Reposo)
    val estado: StateFlow<EstadoOperacion> = _estado

    fun haySesion(): Boolean = repositorio.haySesion()

    fun iniciarSesion(correo: String, password: String) {
        _estado.value = EstadoOperacion.Cargando
        viewModelScope.launch {
            try {
                repositorio.iniciarSesion(correo, password)
                _estado.value = EstadoOperacion.Exito()
            } catch (e: Exception) {
                _estado.value = EstadoOperacion.Error(mensajeDeError(e))
            }
        }
    }

    fun registrar(nombre: String, correo: String, password: String) {
        _estado.value = EstadoOperacion.Cargando
        viewModelScope.launch {
            try {
                val perfilGuardado = repositorio.registrar(nombre, correo, password)
                _estado.value = EstadoOperacion.Exito(
                    if (perfilGuardado) null else "Cuenta creada, pero no se pudo guardar tu perfil"
                )
            } catch (e: Exception) {
                _estado.value = EstadoOperacion.Error(mensajeDeError(e))
            }
        }
    }

    // Se llama tras mostrar un error, para no repetirlo al girar la pantalla
    fun reiniciar() {
        _estado.value = EstadoOperacion.Reposo
    }
}