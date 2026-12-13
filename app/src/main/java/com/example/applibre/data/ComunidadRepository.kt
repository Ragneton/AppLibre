package com.example.applibre.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.tasks.await
import kotlin.time.Duration.Companion.milliseconds
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.time.Duration.Companion.milliseconds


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

    // Convierte un documento de Firestore en un Perfil
    private fun aPerfil(doc: DocumentSnapshot) = Perfil(
        uid = doc.id,
        nombre = doc.getString("nombre") ?: "",
        descripcion = doc.getString("descripcion") ?: "",
        fotoUrl = doc.getString("fotoUrl") ?: ""
    )

    // null si el usuario no existe
    suspend fun obtenerPerfil(uid: String): Perfil? {
        val doc = db.collection("usuarios").document(uid).get().await()
        return if (doc.exists()) aPerfil(doc) else null
    }

    // update cambia solo estos campos y respeta el resto (por ejemplo fotoUrl).
    // Sin conexión Firestore se queda esperando, así que ponemos un límite de tiempo.
    suspend fun guardarPerfil(nombre: String, descripcion: String) {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Sin sesión")
        withTimeout(10_000.milliseconds) {
            db.collection("usuarios").document(uid)
                .update(mapOf("nombre" to nombre, "descripcion" to descripcion)).await()
        }
    }

    // Todos los usuarios menos yo, ordenados por nombre
    suspend fun obtenerUsuarios(): List<Perfil> {
        val miUid = auth.currentUser?.uid
        return db.collection("usuarios").get().await().documents
            .filter { it.id != miUid }
            .map { aPerfil(it) }
            .sortedBy { it.nombre.lowercase() }
    }

    private fun aPost(doc: DocumentSnapshot) = Post(
        id = doc.id,
        autorUid = doc.getString("autorUid") ?: "",
        autorNombre = doc.getString("autorNombre") ?: "",
        texto = doc.getString("texto") ?: "",
        imagenUrl = doc.getString("imagenUrl") ?: "",
        // ESTIMATE: mientras el servidor no ha puesto su hora, usa una aproximada
        fecha = doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()
    )

    // TIEMPO REAL: devuelve un Flow que emite la lista de posts cada vez que algo cambia.
    // Al empezar a recogerlo se ACTIVA la escucha; al dejar de recogerlo se APAGA (awaitClose).
    fun escucharPosts(): Flow<List<Post>> = callbackFlow {
        val escucha = db.collection("posts")
            .orderBy("fecha", Query.Direction.DESCENDING)   // de más nueva a más antigua
            .limit(50)                                      // solo las últimas 50
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents.map { aPost(it) })
                }
            }
        awaitClose { escucha.remove() }   // apagar la escucha
    }

    suspend fun crearPost(texto: String) {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Sin sesión")
        // Nombre desde el perfil (nunca el correo, que no debe hacerse público)
        val nombre = obtenerPerfil(uid)?.nombre ?: "Usuario"

        val post = hashMapOf<String, Any>(
            "autorUid" to uid,
            "autorNombre" to nombre,
            "texto" to texto,
            "imagenUrl" to "",
            "fecha" to FieldValue.serverTimestamp()   // hora del servidor, no la del móvil
        )
        withTimeout(10_000.milliseconds) { db.collection("posts").add(post).await() }
    }

    suspend fun borrarPost(id: String) {
        withTimeout(10_000.milliseconds) { db.collection("posts").document(id).delete().await() }
    }
}