package com.example.supperapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity

/**
 * Pantalla d'inici de sessió de l'aplicació MacroSuper.
 * Observa [LoginViewModel] per mostrar errors als camps i navegar a [MainActivity].
 */
class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etLoginEmail = findViewById<EditText>(R.id.etLoginEmail)
        val etLoginPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnLoginSubmit = findViewById<Button>(R.id.btnLoginSubmit)
        val btnLoginRegister = findViewById<Button>(R.id.btnLoginRegister)
        val btnLoginGuest = findViewById<Button>(R.id.btnLoginGuest)

        viewModel.errorEmail.observe(this) { mensajeError ->
            etLoginEmail.error = mensajeError
        }

        viewModel.errorPassword.observe(this) { mensajeError ->
            etLoginPassword.error = mensajeError
        }

        viewModel.loginExitoso.observe(this) { esCorrecto ->
            if (esCorrecto) {
                Toast.makeText(this, getString(R.string.msg_login_ok), Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }

        btnLoginSubmit.setOnClickListener {
            viewModel.validarLogin(
                etLoginEmail.text.toString().trim(),
                etLoginPassword.text.toString()
            )
        }

        btnLoginRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnLoginGuest.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}