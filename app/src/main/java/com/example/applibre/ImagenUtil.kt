package com.example.applibre

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale

// Lee la imagen, la reduce (lado mayor máximo 1024 px) y la comprime a JPEG.
// Se hace en un hilo secundario (IO) para no bloquear la pantalla.
suspend fun comprimirImagen(context: Context, uri: Uri, maxLado: Int = 1024): ByteArray =
    withContext(Dispatchers.IO) {
        val original = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: throw IllegalArgumentException("No se ha podido leer la imagen")

        val escala = minOf(1f, maxLado.toFloat() / maxOf(original.width, original.height))
        val reducida = if (escala < 1f) {
            original.scale((original.width * escala).toInt(), (original.height * escala).toInt())
        } else original

        ByteArrayOutputStream().use { salida ->
            reducida.compress(Bitmap.CompressFormat.JPEG, 80, salida)
            salida.toByteArray()
        }
    }