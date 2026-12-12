package com.example.applibre.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ComunidadRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun haySesion(): Boolean = auth.currentUser != null

    fun uidActual(): String? = auth.currentUser?.uid

    // Si falla, lanza una excepción que el ViewModel traduce a mensaje
    suspend fun iniciarSesion(correo: String, password: String) {
        auth.signInWithEmailAndPassword(correo, password).await()
    }

    // Devuelve true si se creó la cuenta Y se guardó el perfil;
    // false si la cuenta se creó pero el perfil no se pudo guardar
    suspend fun registrar(nombre: String, correo: String, password: String): Boolean {
        val resultado = auth.createUserWithEmailAndPassword(correo, password).await()
        val uid = resultado.user?.uid ?: return false

        // El correo NO se guarda aquí: estos documentos los ven todos los usuarios
        val perfil = hashMapOf<String, Any>(
            "nombre" to nombre,
            "descripcion" to "",
            "fotoUrl" to "",
            "fechaRegistro" to Timestamp.now()
        )
        return try {
            db.collection("usuarios").document(uid).set(perfil).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    // Nombre del perfil del usuario actual (si falla, su correo)
    suspend fun obtenerNombreActual(): String {
        val usuario = auth.currentUser ?: return ""
        return try {
            db.collection("usuarios").document(usuario.uid).get().await().getString("nombre") ?: usuario.email ?: ""
        } catch (e: Exception) {
            usuario.email ?: ""
        }
    }

}