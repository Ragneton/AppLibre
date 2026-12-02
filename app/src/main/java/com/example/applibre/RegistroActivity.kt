package com.example.applibre

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val etNombre = findViewById<EditText>(R.id.etNombreRegistro)
        val etCorreo = findViewById<EditText>(R.id.etCorreoRegistro)
        val etPassword = findViewById<EditText>(R.id.etPasswordRegistro)
        val etRepetir = findViewById<EditText>(R.id.etRepetirPassword)
        val btnCrear = findViewById<Button>(R.id.btnCrearCuenta)
        val progress = findViewById<ProgressBar>(R.id.progressRegistro)
        val tvVolver = findViewById<TextView>(R.id.tvVolverLogin)
        val ivOjo = findViewById<ImageView>(R.id.ivOjoRegistro)

        // Mejora: Mostrar contraseña
        ivOjo.setOnClickListener {
            if (etPassword.transformationMethod is PasswordTransformationMethod) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                etRepetir.transformationMethod = HideReturnsTransformationMethod.getInstance()
                ivOjo.setImageResource(R.drawable.ic_visibility)
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                etRepetir.transformationMethod = PasswordTransformationMethod.getInstance()
                ivOjo.setImageResource(R.drawable.ic_visibility_off)
            }
        }

        btnCrear.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString()
            val repetir = etRepetir.text.toString()

            // 1. Validar en local (si algo falla, avisamos y NO seguimos)
            if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty() || repetir.isEmpty()) {
                aviso("Rellena todos los campos"); return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                aviso("El correo no es válido"); return@setOnClickListener
            }
            if (password.length < 6) {
                aviso("La contraseña debe tener al menos 6 caracteres"); return@setOnClickListener
            }
            if (password != repetir) {
                aviso("Las contraseñas no coinciden"); return@setOnClickListener
            }

            // 2. Mostrar carga y bloquear el botón
            progress.visibility = View.VISIBLE
            btnCrear.isEnabled = false

            // 3. Crear la cuenta en Authentication (asíncrono)
            auth.createUserWithEmailAndPassword(correo, password)
                .addOnSuccessListener { resultado ->
                    val uid = resultado.user?.uid
                    if (uid == null) {
                        progress.visibility = View.GONE
                        btnCrear.isEnabled = true
                        aviso("Algo ha fallado. Inténtalo de nuevo")
                        return@addOnSuccessListener
                    }

                    // 4. Guardar el perfil en Firestore: usuarios/{uid}
                    val perfil = hashMapOf<String, Any>(
                        "nombre" to nombre,
                        "email" to correo,
                        "fechaRegistro" to Timestamp.now()
                    )
                    db.collection("usuarios").document(uid).set(perfil)
                        .addOnSuccessListener { abrirPrincipal() }
                        .addOnFailureListener {
                            // La cuenta existe, pero el perfil no se guardó
                            aviso("Cuenta creada, pero no se pudo guardar tu perfil")
                            abrirPrincipal()
                        }
                }
                .addOnFailureListener { e ->
                    progress.visibility = View.GONE
                    btnCrear.isEnabled = true
                    Toast.makeText(this, mensajeDeError(e), Toast.LENGTH_LONG).show()
                }
        }

        tvVolver.setOnClickListener { finish() }
    }

    private fun aviso(texto: String) =
        Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()

    // Abre la principal y cierra login y registro (no se puede volver con atrás)
    private fun abrirPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}