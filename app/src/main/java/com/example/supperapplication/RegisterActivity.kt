package com.example.supperapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegisterActivity : AppCompatActivity() {

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register2) // Cambia a activity_register si ese es tu XML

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

        viewModel.errorUsername.observe(this) { error ->
            etUser.error = error
        }

        viewModel.errorEmail.observe(this) { error ->
            etEmail.error = error
        }

        viewModel.errorPassword.observe(this) { error ->
            etPassword.error = error
        }

        viewModel.errorConfirmPassword.observe(this) { error ->
            etConfirmPassword.error = error
        }

        viewModel.registroExitoso.observe(this) { esValido ->
            if (esValido) {
                Toast.makeText(this, "Registre completat correctament!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        }

        btnRegister.setOnClickListener {
            val username = etUser.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            viewModel.validarRegistro(username, email, password, confirmPassword)
        }
    }
}