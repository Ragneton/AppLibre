package com.example.applibre.viewmodels

import androidx.lifecycle.viewModelScope
import com.example.applibre.data.ComunidadRepository
import com.example.applibre.data.Perfil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.applibre.EstadoPerfil
import com.example.applibre.comprimirImagen
import com.example.applibre.mensajeDeError

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ComunidadRepository()

    private val _estado = MutableStateFlow<EstadoPerfil>(EstadoPerfil.Cargando)
    val estado: StateFlow<EstadoPerfil> = _estado

    private var perfilActual: Perfil? = null

    fun uidActual(): String? = repositorio.uidActual()

    fun cargar(uid: String) {
        if (perfilActual != null) return   // ya cargado (por ejemplo, al girar la pantalla)
        _estado.value = EstadoPerfil.Cargando
        viewModelScope.launch {
            try {
                val perfil = repositorio.obtenerPerfil(uid)
                if (perfil == null) {
                    _estado.value = EstadoPerfil.Error("No se ha encontrado el perfil")
                } else {
                    perfilActual = perfil
                    _estado.value = EstadoPerfil.Datos(perfil)
                }
            } catch (e: Exception) {
                _estado.value = EstadoPerfil.Error(mensajeDeError(e))
            }
        }
    }

    fun guardar(nombre: String, descripcion: String, foto: Uri?) {
        val anterior = perfilActual ?: return
        _estado.value = EstadoPerfil.Cargando
        viewModelScope.launch {
            try {
                val bytes = foto?.let { comprimirImagen(getApplication(), it) }
                val nuevaUrl = repositorio.guardarPerfil(nombre, descripcion, bytes)
                val nuevo = anterior.copy(
                    nombre = nombre,
                    descripcion = descripcion,
                    fotoUrl = nuevaUrl ?: anterior.fotoUrl
                )
                perfilActual = nuevo
                _estado.value = EstadoPerfil.Datos(nuevo, "Perfil guardado")
            } catch (e: Exception) {
                _estado.value = EstadoPerfil.Datos(anterior, mensajeDeError(e))
            }
        }
    }

    // Se llama tras enseñar el aviso, para no repetirlo
    fun limpiarAviso() {
        perfilActual?.let { _estado.value = EstadoPerfil.Datos(it) }
    }
}