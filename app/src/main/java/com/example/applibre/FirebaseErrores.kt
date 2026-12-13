package com.example.applibre

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException

// Convierte el error técnico de Firebase en un mensaje claro en español
fun mensajeDeError(e: Throwable): String = when (e) {
    is FirebaseNetworkException -> "No hay conexión a internet"
    // Debe ir antes que InvalidCredentials, porque es una subclase suya
    is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres"
    is FirebaseAuthUserCollisionException -> "Ese correo ya tiene una cuenta"
    is FirebaseAuthInvalidUserException, is FirebaseAuthInvalidCredentialsException ->
        if ((e as FirebaseAuthException).errorCode == "ERROR_INVALID_EMAIL")
            "El correo no es válido"
        else
            "Correo o contraseña incorrectos"   // genérico a propósito, por seguridad
    is FirebaseTooManyRequestsException -> "Demasiados intentos. Prueba más tarde"
    is FirebaseFirestoreException -> when (e.code) {
        FirebaseFirestoreException.Code.UNAVAILABLE -> "No hay conexión a internet"
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "No tienes permiso para hacer eso"
        else -> "Algo ha fallado. Inténtalo de nuevo"
    }
    is TimeoutCancellationException -> "No hay conexión o es demasiado lenta"
    is java.io.IOException -> "No hay conexión a internet"
    is retrofit2.HttpException -> "No se ha podido subir la imagen"
    else -> "Algo ha fallado. Inténtalo de nuevo"
}