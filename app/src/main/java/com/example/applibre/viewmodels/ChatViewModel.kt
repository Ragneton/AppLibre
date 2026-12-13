package com.example.applibre.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.applibre.EstadoChat
import com.example.applibre.data.ComunidadRepository
import com.example.applibre.data.Mensaje
import com.example.applibre.mensajeDeError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val repositorio = ComunidadRepository()

    // Errores al enviar (null si no hay nada que avisar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun uidActual(): String? = repositorio.uidActual()

    // Flow "frío" como el del feed: la escucha vive mientras la pantalla se ve
    fun mensajes(otroUid: String): Flow<EstadoChat> = repositorio.escucharMensajes(otroUid)
        .map<List<Mensaje>, EstadoChat> { EstadoChat.Exito(it) }
        .onStart { emit(EstadoChat.Cargando) }
        .catch { e -> emit(EstadoChat.Error(mensajeDeError(e))) }

    // Si va bien no hace falta avisar: el mensaje llega solo por la escucha en tiempo real
    fun enviar(otroUid: String, texto: String) {
        viewModelScope.launch {
            try {
                repositorio.enviarMensaje(otroUid, texto)
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e)
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}