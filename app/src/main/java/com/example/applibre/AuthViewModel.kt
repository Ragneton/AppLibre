package com.example.applibre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.applibre.data.ComunidadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repositorio = ComunidadRepository()

    private val _estado = MutableStateFlow<EstadoAuth>(EstadoAuth.Reposo)
    val estado: StateFlow<EstadoAuth> = _estado

    fun haySesion(): Boolean = repositorio.haySesion()

    fun iniciarSesion(correo: String, password: String) {
        _estado.value = EstadoAuth.Cargando
        viewModelScope.launch {
            try {
                repositorio.iniciarSesion(correo, password)
                _estado.value = EstadoAuth.Exito()
            } catch (e: Exception) {
                _estado.value = EstadoAuth.Error(mensajeDeError(e))
            }
        }
    }

    fun registrar(nombre: String, correo: String, password: String) {
        _estado.value = EstadoAuth.Cargando
        viewModelScope.launch {
            try {
                val perfilGuardado = repositorio.registrar(nombre, correo, password)
                _estado.value = EstadoAuth.Exito(
                    if (perfilGuardado) null else "Cuenta creada, pero no se pudo guardar tu perfil"
                )
            } catch (e: Exception) {
                _estado.value = EstadoAuth.Error(mensajeDeError(e))
            }
        }
    }

    // Se llama tras mostrar un error, para no repetirlo al girar la pantalla
    fun reiniciar() {
        _estado.value = EstadoAuth.Reposo
    }
}