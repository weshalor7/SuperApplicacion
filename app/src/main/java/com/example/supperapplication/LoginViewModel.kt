package com.example.supperapplication

import android.app.Application
import android.content.Context
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * ViewModel encarregat de validar les credencials d'inici de sessió i comprovar-les
 * contra l'usuari desat prèviament a [android.content.SharedPreferences].
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _errorEmail = MutableLiveData<String?>()
    val errorEmail: LiveData<String?> get() = _errorEmail

    private val _errorPassword = MutableLiveData<String?>()
    val errorPassword: LiveData<String?> get() = _errorPassword

    private val _loginExitoso = MutableLiveData<Boolean>()
    val loginExitoso: LiveData<Boolean> get() = _loginExitoso

    /**
     * Valida el format del correu i la contrasenya, i verifica que coincideixin
     * amb les dades registrades a `MacroSuperPrefs`.
     */
    fun validarLogin(email: String, pass: String) {
        val context = getApplication<Application>()
        var formatoValido = true

        if (email.isBlank()) {
            _errorEmail.value = context.getString(R.string.err_email_buit)
            formatoValido = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _errorEmail.value = context.getString(R.string.err_email_invalid)
            formatoValido = false
        } else {
            _errorEmail.value = null
        }

        if (pass.length < 6) {
            _errorPassword.value = context.getString(R.string.err_pass_curta)
            formatoValido = false
        } else {
            _errorPassword.value = null
        }

        if (!formatoValido) {
            _loginExitoso.value = false
            return
        }

        // Comprovar contra l'usuari registrat a SharedPreferences
        val prefs = context.getSharedPreferences("MacroSuperPrefs", Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("USER_EMAIL", null)
        val savedPass = prefs.getString("USER_PASS", null)

        if (email == savedEmail && pass == savedPass) {
            _loginExitoso.value = true
        } else {
            _errorPassword.value = context.getString(R.string.err_credencials_incorrectes)
            _loginExitoso.value = false
        }
    }
}