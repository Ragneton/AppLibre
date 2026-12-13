package com.example.applibre.viewmodels

import androidx.lifecycle.viewModelScope
import com.example.applibre.data.ComunidadRepository
import com.example.applibre.data.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.applibre.EstadoFeed
import com.example.applibre.EstadoOperacion
import com.example.applibre.comprimirImagen
import com.example.applibre.mensajeDeError

// Toodo lo de publicaciones en un solo ViewModel: ver el feed, publicar y borrar
class FeedViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ComunidadRepository()

    // El feed. Es un Flow "frío": la escucha de Firestore se activa cuando la pantalla
    // empieza a recogerlo y se apaga cuando deja de recogerlo (ver FeedActivity).
    val estado: Flow<EstadoFeed> = repositorio.escucharPosts()
        .map<List<Post>, EstadoFeed> { EstadoFeed.Exito(it) }
        .onStart { emit(EstadoFeed.Cargando) }
        .catch { e -> emit(EstadoFeed.Error(mensajeDeError(e))) }

    // Resultado de publicar (reutilizamos el estado de Login/Registro)
    private val _publicacion = MutableStateFlow<EstadoOperacion>(EstadoOperacion.Reposo)
    val publicacion: StateFlow<EstadoOperacion> = _publicacion

    // Mensaje de error al borrar (null si no hay nada que avisar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    fun uidActual(): String? = repositorio.uidActual()

    fun publicar(texto: String, imagen: Uri?, pokemonId: Int = 0, pokemonNombre: String = "") {
        _publicacion.value = EstadoOperacion.Cargando
        viewModelScope.launch {
            try {
                val bytes = imagen?.let { comprimirImagen(getApplication(), it) }
                repositorio.crearPost(texto, bytes, pokemonId, pokemonNombre)
                _publicacion.value = EstadoOperacion.Exito()
            } catch (e: Exception) {
                _publicacion.value = EstadoOperacion.Error(mensajeDeError(e))
            }
        }
    }

    fun reiniciarPublicacion() {
        _publicacion.value = EstadoOperacion.Reposo
    }

    // Si va bien no hace falta avisar: la escucha en tiempo real quita el post de la lista sola
    fun borrar(id: String) {
        viewModelScope.launch {
            try {
                repositorio.borrarPost(id)
            } catch (e: Exception) {
                _mensaje.value = mensajeDeError(e)
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}