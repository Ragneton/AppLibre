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

class LoginActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sesión: si ya hay un usuario, vamos directos a la principal
        if (viewModel.haySesion()) {
            abrirPrincipal()
            return
        }

        setContentView(R.layout.activity_login)

        val etCorreo = findViewById<EditText>(R.id.etCorreoLogin)
        val etPassword = findViewById<EditText>(R.id.etPasswordLogin)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val progress = findViewById<ProgressBar>(R.id.progressLogin)
        val tvIrRegistro = findViewById<TextView>(R.id.tvIrRegistro)
        val ivOjo = findViewById<ImageView>(R.id.ivOjoLogin)

        // Mejora: mostrar contraseña
        ivOjo.setOnClickListener {
            if (etPassword.transformationMethod is PasswordTransformationMethod) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                ivOjo.setImageResource(R.drawable.ic_visibility)
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                ivOjo.setImageResource(R.drawable.ic_visibility_off)
            }
            etPassword.setSelection(etPassword.text.length)
        }

        // La Activity solo escucha el estado que le da el ViewModel
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    when (estado) {
                        is EstadoOperacion.Reposo -> {}
                        is EstadoOperacion.Cargando -> {
                            progress.visibility = View.VISIBLE
                            btnLogin.isEnabled = false
                        }
                        is EstadoOperacion.Exito -> abrirPrincipal()
                        is EstadoOperacion.Error -> {
                            progress.visibility = View.GONE
                            btnLogin.isEnabled = true
                            Toast.makeText(this@LoginActivity, estado.mensaje, Toast.LENGTH_LONG).show()
                            viewModel.reiniciar()
                        }
                    }
                }
            }
        }

        btnLogin.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString()

            // Validación en local: no molestamos a Firebase con datos malos
            if (correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Rellena el correo y la contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                Toast.makeText(this, "El correo no es válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.iniciarSesion(correo, password)
        }

        tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    // Abre la principal y borra el historial de pantallas (el botón atrás no vuelve)
    private fun abrirPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}