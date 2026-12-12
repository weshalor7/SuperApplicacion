package com.example.supperapplication

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Pantalla de registre d'usuari. Desa les credencials en [android.content.SharedPreferences]
 * i torna a [LoginActivity] un cop completat el registre.
 */
class RegisterActivity : AppCompatActivity() {

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register2) // Comprova si layout es activity_register o activity_register2

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etUser = findViewById<EditText>(R.id.etRegUser)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etRegConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegisterSubmit)

        viewModel.errorUsername.observe(this) { error -> etUser.error = error }
        viewModel.errorEmail.observe(this) { error -> etEmail.error = error }
        viewModel.errorPassword.observe(this) { error -> etPassword.error = error }
        viewModel.errorConfirmPassword.observe(this) { error -> etConfirmPassword.error = error }

        viewModel.registroExitoso.observe(this) { esValido ->
            if (esValido) {
                val prefs = getSharedPreferences("MacroSuperPrefs", Context.MODE_PRIVATE)
                prefs.edit()
                    .putString("USER_NAME", etUser.text.toString().trim())
                    .putString("USER_EMAIL", etEmail.text.toString().trim())
                    .putString("USER_PASS", etPassword.text.toString())
                    .apply()

                Toast.makeText(this, getString(R.string.msg_registre_ok), Toast.LENGTH_SHORT).show()
                finish() // Vuelve atrás a LoginActivity
            }
        }

        btnRegister.setOnClickListener {
            viewModel.validarRegistro(
                etUser.text.toString().trim(),
                etEmail.text.toString().trim(),
                etPassword.text.toString(),
                etConfirmPassword.text.toString()
            )
        }
    }
}