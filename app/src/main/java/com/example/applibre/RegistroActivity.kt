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
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.applibre.viewmodels.AuthViewModel
import kotlinx.coroutines.launch

class RegistroActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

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

        // Mejora: mostrar contraseña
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

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    when (estado) {
                        is EstadoOperacion.Reposo -> {}
                        is EstadoOperacion.Cargando -> {
                            progress.visibility = View.VISIBLE
                            btnCrear.isEnabled = false
                        }
                        is EstadoOperacion.Exito -> {
                            estado.aviso?.let { aviso(it) }
                            abrirPrincipal()
                        }
                        is EstadoOperacion.Error -> {
                            progress.visibility = View.GONE
                            btnCrear.isEnabled = true
                            Toast.makeText(this@RegistroActivity, estado.mensaje, Toast.LENGTH_LONG).show()
                            viewModel.reiniciar()
                        }
                    }
                }
            }
        }

        btnCrear.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString()
            val repetir = etRepetir.text.toString()

            // Validar en local (si algo falla, avisamos y NO seguimos)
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

            viewModel.registrar(nombre, correo, password)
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