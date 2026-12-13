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
import com.example.applibre.network.CloudinaryClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.firebase.firestore.SetOptions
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
    // Devuelve la URL de la foto nueva si se cambió, o null si no
    suspend fun guardarPerfil(nombre: String, descripcion: String, fotoBytes: ByteArray?): String? {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Sin sesión")

        val fotoUrl = fotoBytes?.let { subirImagen(it) }

        val cambios = mutableMapOf<String, Any>("nombre" to nombre, "descripcion" to descripcion)
        if (fotoUrl != null) cambios["fotoUrl"] = fotoUrl

        withTimeout(10_000.milliseconds) {
            db.collection("usuarios").document(uid).update(cambios).await()
        }
        return fotoUrl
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
        fecha = doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate(),
        pokemonId = (doc.getLong("pokemonId") ?: 0L).toInt(),
        pokemonNombre = doc.getString("pokemonNombre") ?: ""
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

    suspend fun crearPost(
        texto: String,
        imagenBytes: ByteArray?,
        pokemonId: Int,
        pokemonNombre: String
    ) {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Sin sesión")
        val nombre = obtenerPerfil(uid)?.nombre ?: "Usuario"

        val imagenUrl = if (imagenBytes != null) subirImagen(imagenBytes) else ""

        val post = hashMapOf<String, Any>(
            "autorUid" to uid,
            "autorNombre" to nombre,
            "texto" to texto,
            "imagenUrl" to imagenUrl,
            "pokemonId" to pokemonId,
            "pokemonNombre" to pokemonNombre,
            "fecha" to FieldValue.serverTimestamp()
        )
        withTimeout(10_000.milliseconds) { db.collection("posts").add(post).await() }
    }

    suspend fun borrarPost(id: String) {
        withTimeout(10_000.milliseconds) { db.collection("posts").document(id).delete().await() }
    }

    // Sube la imagen a Cloudinary y devuelve su URL segura (la que guardamos en Firestore)
    private suspend fun subirImagen(bytes: ByteArray): String {
        val cuerpo = bytes.toRequestBody("image/jpeg".toMediaType())
        val archivo = MultipartBody.Part.createFormData("file", "imagen.jpg", cuerpo)
        val preset = CloudinaryClient.PRESET.toRequestBody("text/plain".toMediaType())
        return withTimeout(30_000.milliseconds) {
            CloudinaryClient.api.subirImagen(CloudinaryClient.CLOUD_NAME, archivo, preset).url
        }
    }

    // Apartado de los mensajes:
    private fun aMensaje(doc: DocumentSnapshot) = Mensaje(
        id = doc.id,
        autorUid = doc.getString("autorUid") ?: "",
        texto = doc.getString("texto") ?: "",
        fecha = doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()
    )

    // Los dos uid ordenados y unidos con "_": A->B y B->A dan siempre el mismo id
    private fun idConversacion(otroUid: String): String {
        val miUid = auth.currentUser?.uid ?: throw IllegalStateException("Sin sesión")
        return listOf(miUid, otroUid).sorted().joinToString("_")
    }

    // TIEMPO REAL: emite la lista de mensajes cada vez que llega uno nuevo.
    // Se activa al recoger el Flow y se apaga al dejar de recogerlo (awaitClose).
    fun escucharMensajes(otroUid: String): Flow<List<Mensaje>> = callbackFlow {
        val escucha = db.collection("conversaciones").document(idConversacion(otroUid))
            .collection("mensajes")                          // subcolección
            .orderBy("fecha", Query.Direction.ASCENDING)     // del más antiguo al más nuevo
            .limitToLast(100)                                // solo los últimos 100
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.documents.map { aMensaje(it) })
                }
            }
        awaitClose { escucha.remove() }
    }

    suspend fun enviarMensaje(otroUid: String, texto: String) {
        val miUid = auth.currentUser?.uid ?: throw IllegalStateException("Sin sesión")
        val conversacion = db.collection("conversaciones").document(idConversacion(otroUid))

        withTimeout(10_000.milliseconds) {
            // 1. Crear la conversación si no existe, o actualizar el último mensaje si ya existe
            conversacion.set(
                mapOf(
                    "participantes" to listOf(miUid, otroUid),
                    "ultimoMensaje" to texto,
                    "fechaUltimo" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()

            // 2. Añadir el mensaje a la subcolección
            conversacion.collection("mensajes").add(
                mapOf(
                    "autorUid" to miUid,
                    "texto" to texto,
                    "fecha" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }
}